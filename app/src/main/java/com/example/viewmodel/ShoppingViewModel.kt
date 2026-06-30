package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ShoppingItem
import com.example.data.ShoppingList
import com.example.data.ShoppingRepository
import com.example.ui.theme.*
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class GlowThemePreset(
    val id: String,
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color
) {
    CYAN("cyan", "Neon Cyberpunk", NeonCyan, NeonBlue, NeonCyan),
    PURPLE("purple", "Ametista Real", NeonPurple, NeonPink, NeonPurple),
    EMERALD("emerald", "Matrix Verde", NeonGreen, NeonCyan, NeonGreen),
    SUNSET("sunset", "Cosmic Gold", NeonGold, NeonPink, NeonGold),
    ROSE("rose", "Infra Red", NeonPink, NeonPurple, NeonPink)
}

class ShoppingViewModel(private val repository: ShoppingRepository) : ViewModel() {

    // Dynamic Premium Custom Theme Switcher
    private val _currentTheme = MutableStateFlow(GlowThemePreset.CYAN)
    val currentTheme: StateFlow<GlowThemePreset> = _currentTheme.asStateFlow()

    fun selectTheme(preset: GlowThemePreset) {
        _currentTheme.value = preset
    }

    // All monthly/general shopping lists
    val allLists: StateFlow<List<ShoppingList>> = repository.allLists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected list ID
    private val _selectedListId = MutableStateFlow<Int?>(null)
    val selectedListId: StateFlow<Int?> = _selectedListId.asStateFlow()

    // Title of current selected list
    private val _selectedListTitle = MutableStateFlow("")
    val selectedListTitle: StateFlow<String> = _selectedListTitle.asStateFlow()

    // Live list of items for the selected list (natively sorts completed items last and alphabetically)
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeItems: StateFlow<List<ShoppingItem>> = _selectedListId
        .flatMapLatest { listId ->
            if (listId != null) {
                repository.getItemsForList(listId)
            } else {
                flowOf(emptyList())
            }
        }
        .map { items ->
            items.sortedWith(
                compareBy<ShoppingItem> { it.isCompleted }
                    .thenBy { it.name.lowercase(Locale.getDefault()) }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Automatic sums calculated reactively
    val totalAmount: StateFlow<Double> = activeItems
        .map { items ->
            items.sumOf { it.price * it.quantity }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val completedAmount: StateFlow<Double> = activeItems
        .map { items ->
            items.filter { it.isCompleted }.sumOf { it.price * it.quantity }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val pendingAmount: StateFlow<Double> = activeItems
        .map { items ->
            items.filter { !it.isCompleted }.sumOf { it.price * it.quantity }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    // Set active list and fetch its title
    fun selectList(listId: Int) {
        _selectedListId.value = listId
        viewModelScope.launch {
            val list = repository.getListById(listId)
            _selectedListTitle.value = list?.title ?: "Lista Desconhecida"
        }
    }

    fun deselectList() {
        _selectedListId.value = null
        _selectedListTitle.value = ""
    }

    // Shopping List management
    fun addNewList(title: String, onComplete: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifEmpty { "Minha Compra" }
            val newListId = repository.insertList(ShoppingList(title = cleanTitle))
            onComplete(newListId.toInt())
        }
    }

    fun deleteList(listId: Int) {
        viewModelScope.launch {
            repository.deleteListById(listId)
            if (_selectedListId.value == listId) {
                deselectList()
            }
        }
    }

    fun updateListTitle(listId: Int, newTitle: String) {
        viewModelScope.launch {
            val list = repository.getListById(listId)
            if (list != null) {
                val cleanTitle = newTitle.trim().ifEmpty { "Minha Compra" }
                repository.updateList(list.copy(title = cleanTitle))
                if (_selectedListId.value == listId) {
                    _selectedListTitle.value = cleanTitle
                }
            }
        }
    }

    // Shopping Items management
    fun addItemToSelectedList(
        name: String,
        priceText: String,
        quantity: Int,
        category: String
    ) {
        val listId = _selectedListId.value ?: return
        val cleanName = name.trim().ifEmpty { "Item Sem Nome" }
        val cleanPrice = parseBRLToDouble(priceText)

        viewModelScope.launch {
            val item = ShoppingItem(
                listId = listId,
                name = cleanName,
                price = cleanPrice,
                quantity = quantity,
                category = category
            )
            repository.insertItem(item)
        }
    }

    fun updateItemQuantity(item: ShoppingItem, newQuantity: Int) {
        if (newQuantity < 1) return
        viewModelScope.launch {
            repository.updateItem(item.copy(quantity = newQuantity))
        }
    }

    fun updateShoppingItem(
        itemId: Int,
        name: String,
        priceText: String,
        quantity: Int,
        category: String
    ) {
        val cleanName = name.trim().ifEmpty { "Item Sem Nome" }
        val cleanPrice = parseBRLToDouble(priceText)
        viewModelScope.launch {
            val existingItem = activeItems.value.firstOrNull { it.id == itemId }
            if (existingItem != null) {
                val updated = existingItem.copy(
                    name = cleanName,
                    price = cleanPrice,
                    quantity = quantity,
                    category = category
                )
                repository.updateItem(updated)
            }
        }
    }

    fun updateItemPrice(item: ShoppingItem, priceText: String) {
        val cleanPrice = parseBRLToDouble(priceText)
        viewModelScope.launch {
            repository.updateItem(item.copy(price = cleanPrice))
        }
    }

    private fun parseBRLToDouble(formatted: String): Double {
        var clean = formatted.replace("R$", "").replace(" ", "").replace(".", "")
        clean = clean.replace(",", ".")
        return clean.toDoubleOrNull() ?: 0.0
    }

    fun toggleItemCompletion(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateItem(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteItemById(item.id)
        }
    }

    // Factory to instantiate ViewModel safely
    class Factory(private val repository: ShoppingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ShoppingViewModel::class.java)) {
                return ShoppingViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
