package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ShoppingItem
import com.example.data.ShoppingList
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ShoppingViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen {
    LISTS,
    DETAIL
}

@Composable
fun MainAppScreen(
    viewModel: ShoppingViewModel,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf(AppScreen.LISTS) }
    val selectedListId by viewModel.selectedListId.collectAsStateWithLifecycle()

    // Dynamic Navigation State Controller
    LaunchedEffect(selectedListId) {
        currentScreen = if (selectedListId != null) {
            AppScreen.DETAIL
        } else {
            AppScreen.LISTS
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBackground,
                            Color(0xFF0C0F1A)
                        )
                    )
                )
        ) {
            // Screen transition layout
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (targetState == AppScreen.DETAIL) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width } + fadeOut()
                        )
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> width } + fadeOut()
                        )
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    AppScreen.LISTS -> ShoppingListsScreen(
                        viewModel = viewModel,
                        onListClick = { listId ->
                            viewModel.selectList(listId)
                        }
                    )
                    AppScreen.DETAIL -> ShoppingDetailScreen(
                        viewModel = viewModel,
                        onBackClick = {
                            viewModel.deselectList()
                        }
                    )
                }
            }
        }
    }
}

/**
 * 1. Shopping Lists Screen (Compras do Mês)
 */
@Composable
fun ShoppingListsScreen(
    viewModel: ShoppingViewModel,
    onListClick: (Int) -> Unit
) {
    val lists by viewModel.allLists.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<com.example.data.ShoppingList?>(null) }
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Premium Luxury Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mercado Fácil",
                        style = Typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Suas Compras do Mês",
                        style = Typography.bodyMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Neon Shopping Basket glowing indicator
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .glowShadow(currentTheme.glowColor.copy(alpha = 0.4f), borderRadius = 14.dp, blurRadius = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeepSpaceCardLight)
                        .clickable {},
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cesta",
                        tint = currentTheme.primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Empty state illustration
            if (lists.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .glowShadow(NeonPurple.copy(alpha = 0.3f), borderRadius = 42.dp, blurRadius = 16.dp)
                                .clip(CircleShape)
                                .background(DeepSpaceCardLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingCart,
                                contentDescription = "Sem compras",
                                tint = NeonPurple,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Nenhuma compra criada",
                            style = Typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toque no botão abaixo para planejar sua primeira compra do mês.",
                            style = Typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.width(260.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(lists, key = { it.id }) { list ->
                        val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
                        val dateString = dateFormat.format(Date(list.createdAt))

                        PremiumInteractiveCard(
                            onClick = { onListClick(list.id) },
                            glowColor = currentTheme.glowColor,
                            cornerRadius = 18.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = list.title,
                                        style = Typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.List,
                                            contentDescription = "Data",
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = dateString,
                                            style = Typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    // Edit list title button
                                    IconButton(
                                        onClick = { listToEdit = list },
                                        modifier = Modifier
                                            .testTag("edit_list_${list.id}")
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.05f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar Lista",
                                            tint = currentTheme.primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Delete list button with small premium accent
                                    IconButton(
                                        onClick = { viewModel.deleteList(list.id) },
                                        modifier = Modifier
                                            .testTag("delete_list_${list.id}")
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.05f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Excluir Lista",
                                            tint = ErrorDark.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Entrar",
                                        tint = currentTheme.primaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Premium Luxury Floating Action Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .testTag("add_list_fab")
                    .size(64.dp)
                    .glowShadow(currentTheme.glowColor.copy(alpha = 0.6f), borderRadius = 20.dp, blurRadius = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(currentTheme.primaryColor, currentTheme.secondaryColor)
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = Color.White.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { showAddDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Criar Lista",
                        modifier = Modifier.size(28.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }

    // Dialog to add monthly shopping list
    if (showAddDialog) {
        AddListDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title ->
                viewModel.addNewList(title) { newListId ->
                    viewModel.selectList(newListId)
                }
                showAddDialog = false
            }
        )
    }

    // Dialog to edit monthly shopping list
    if (listToEdit != null) {
        EditListTitleDialog(
            initialTitle = listToEdit!!.title,
            onDismiss = { listToEdit = null },
            onConfirm = { title ->
                viewModel.updateListTitle(listToEdit!!.id, title)
                listToEdit = null
            }
        )
    }
}

/**
 * 2. Shopping Detail Screen (Itens da Lista)
 */
@Composable
fun ShoppingDetailScreen(
    viewModel: ShoppingViewModel,
    onBackClick: () -> Unit
) {
    val listTitle by viewModel.selectedListTitle.collectAsStateWithLifecycle()
    val items by viewModel.activeItems.collectAsStateWithLifecycle()
    val totalAmount by viewModel.totalAmount.collectAsStateWithLifecycle()
    val completedAmount by viewModel.completedAmount.collectAsStateWithLifecycle()
    val pendingAmount by viewModel.pendingAmount.collectAsStateWithLifecycle()

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showEditListDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<com.example.data.ShoppingItem?>(null) }
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val currentListId by viewModel.selectedListId.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .testTag("back_button")
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DeepSpaceCardLight)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = listTitle,
                        style = Typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { showEditListDialog = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar Nome",
                            tint = currentTheme.primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "Acompanhamento Automático",
                    style = Typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Premium Glowing Dashboard with Automatic Sums
        PremiumGlowCard(glowColor = NeonGold) {
            Text(
                text = "VALOR TOTAL DA COMPRA",
                style = Typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format(Locale("pt", "BR"), "R$ %.2f", totalAmount),
                style = Typography.displayLarge,
                color = NeonGold,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MetallicBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "No Carrinho",
                            style = Typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = String.format(Locale("pt", "BR"), "R$ %.2f", completedAmount),
                        style = Typography.titleMedium,
                        color = NeonGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonPink)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pendente",
                            style = Typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = String.format(Locale("pt", "BR"), "R$ %.2f", pendingAmount),
                        style = Typography.titleMedium,
                        color = NeonPink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active List Items Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Itens da Lista (${items.size})",
                style = Typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .glowShadow(currentTheme.glowColor.copy(alpha = 0.4f), borderRadius = 14.dp, blurRadius = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(currentTheme.primaryColor, currentTheme.secondaryColor)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { showAddItemDialog = true }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Adicionar",
                        style = Typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Lista vazia",
                        style = Typography.titleMedium,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Adicione produtos acima para preencher sua lista.",
                        style = Typography.bodyMedium,
                        color = TextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val categoryStyle = CategoryRegistry.getStyle(item.category)
                    val focusManager = LocalFocusManager.current
                    var isFocused by remember { mutableStateOf(false) }
                    var textFieldValue by remember(item.id) {
                        val formatted = formatDoubleToBRL(item.price)
                        mutableStateOf(TextFieldValue(text = formatted, selection = TextRange(formatted.length)))
                    }

                    // Synchronize from DB only when NOT focused to avoid cursor jumping
                    LaunchedEffect(item.price) {
                        if (!isFocused) {
                            val formatted = formatDoubleToBRL(item.price)
                            textFieldValue = TextFieldValue(text = formatted, selection = TextRange(formatted.length))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .glowShadow(
                                color = if (item.isCompleted) NeonGreen.copy(alpha = 0.05f) else categoryStyle.glowColor.copy(alpha = 0.08f),
                                borderRadius = 18.dp,
                                blurRadius = 8.dp,
                                offsetY = 4.dp
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        if (item.isCompleted) NeonGreen.copy(alpha = 0.3f) else categoryStyle.glowColor.copy(alpha = 0.3f),
                                        MetallicBorder.copy(alpha = 0.3f)
                                    )
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (item.isCompleted) Color(0xFF0D1C12) else DeepSpaceCard)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Left side: Checkbox and Price Field
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.Top)
                                    .padding(top = 4.dp)
                            ) {
                                // Checked State Box (Standard toggle but styled beautifully)
                                Box(
                                    modifier = Modifier
                                        .testTag("check_item_${item.id}")
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.isCompleted) NeonGreen.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            color = if (item.isCompleted) NeonGreen else MetallicBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.toggleItemCompletion(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Concluído",
                                            tint = NeonGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Price input field aligned on the left
                                BasicTextField(
                                    value = textFieldValue,
                                    onValueChange = { newValue ->
                                        val formatted = formatBRLAsYouType(newValue.text)
                                        textFieldValue = TextFieldValue(
                                            text = formatted,
                                            selection = TextRange(formatted.length)
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            viewModel.updateItemPrice(item, textFieldValue.text)
                                        }
                                    ),
                                    textStyle = Typography.bodyLarge.copy(
                                        color = if (item.isCompleted) TextSecondary else Color.White,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(currentTheme.primaryColor),
                                    modifier = Modifier
                                        .width(95.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .onFocusChanged { focusState ->
                                            isFocused = focusState.isFocused
                                            if (!focusState.isFocused) {
                                                viewModel.updateItemPrice(item, textFieldValue.text)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (textFieldValue.text.isEmpty()) {
                                                Text("R$ 0,00", style = Typography.bodyMedium, color = TextMuted)
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Middle Column: Product Name, Category and Quantity Selector
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .align(Alignment.Top)
                            ) {
                                Text(
                                    text = item.name,
                                    style = Typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isCompleted) TextSecondary else Color.White,
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                // Colored Category Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(categoryStyle.glowColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = categoryStyle.name,
                                        style = Typography.labelMedium,
                                        color = categoryStyle.glowColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Compact Add/Remove buttons (Quantity Selector) at the bottom
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .padding(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    // Decrement Button
                                    Box(
                                        modifier = Modifier
                                            .testTag("dec_item_${item.id}")
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(
                                                if (item.quantity > 1) Color.White.copy(alpha = 0.08f) else Color.Transparent
                                            )
                                            .clickable(enabled = item.quantity > 1) {
                                                viewModel.updateItemQuantity(item, item.quantity - 1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "−",
                                            color = if (item.quantity > 1) Color.White else TextMuted,
                                            style = Typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = item.quantity.toString(),
                                        style = Typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )

                                    // Increment Button
                                    Box(
                                        modifier = Modifier
                                            .testTag("inc_item_${item.id}")
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .clickable {
                                                viewModel.updateItemQuantity(item, item.quantity + 1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Aumentar",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Right Side: Edit and Delete buttons (aligned top right of the card)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.Top)
                                    .padding(top = 4.dp)
                            ) {
                                IconButton(
                                    onClick = { itemToEdit = item },
                                    modifier = Modifier
                                        .testTag("edit_item_${item.id}")
                                        .size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar Item",
                                        tint = currentTheme.primaryColor.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { viewModel.deleteItem(item) },
                                    modifier = Modifier
                                        .testTag("delete_item_${item.id}")
                                        .size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Excluir",
                                        tint = ErrorDark.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddItemDialog) {
        AddItemDialog(
            onDismiss = { showAddItemDialog = false },
            onConfirm = { name, priceText, quantity, category ->
                viewModel.addItemToSelectedList(name, priceText, quantity, category)
                showAddItemDialog = false
            }
        )
    }

    if (showEditListDialog && currentListId != null) {
        EditListTitleDialog(
            initialTitle = listTitle,
            onDismiss = { showEditListDialog = false },
            onConfirm = { title ->
                viewModel.updateListTitle(currentListId!!, title)
                showEditListDialog = false
            }
        )
    }

    if (itemToEdit != null) {
        EditItemDialog(
            item = itemToEdit!!,
            onDismiss = { itemToEdit = null },
            onConfirm = { name, priceText, quantity, category ->
                viewModel.updateShoppingItem(itemToEdit!!.id, name, priceText, quantity, category)
                itemToEdit = null
            }
        )
    }
}

/**
 * Custom High-Fidelity Dialog for Creating Shopping Lists
 */
@Composable
fun AddListDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .glowShadow(NeonCyan.copy(alpha = 0.25f), borderRadius = 24.dp, blurRadius = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepSpaceCard)
                .border(1.dp, HighlightBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Nova Compra do Mês",
                    style = Typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Dê um título especial para planejar os gastos com mercado.",
                    style = Typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Premium Text Field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título da compra (ex: Compras de Julho)") },
                    placeholder = { Text("Insira o nome...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = NeonCyan,
                        unfocusedIndicatorColor = MetallicBorder,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("CANCELAR", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlowingButton(
                        text = "PLANEJAR",
                        onClick = { onConfirm(title) },
                        modifier = Modifier
                            .testTag("list_confirm_button")
                            .width(130.dp),
                        glowColor = NeonCyan
                    )
                }
            }
        }
    }
}

/**
 * Custom High-Fidelity Dialog for Adding Items
 */
@Composable
fun AddItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, priceText: String, quantity: Int, category: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Alimentos") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .glowShadow(NeonPurple.copy(alpha = 0.25f), borderRadius = 24.dp, blurRadius = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepSpaceCard)
                .border(1.dp, HighlightBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Adicionar Produto",
                        style = Typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Insira o nome e a categoria do item. O valor e a quantidade podem ser definidos diretamente na lista.",
                        style = Typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Produto") },
                        placeholder = { Text("Ex: Arroz 5kg, Leite...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("item_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = ObsidianBackground,
                            unfocusedContainerColor = ObsidianBackground,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = NeonPurple,
                            unfocusedIndicatorColor = MetallicBorder,
                            focusedLabelColor = NeonPurple,
                            unfocusedLabelColor = TextSecondary
                        ),
                        singleLine = true
                    )
                }

                item {
                    Text(
                        text = "Categoria",
                        style = Typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryRegistry.categories.forEach { cat ->
                            val isSelected = selectedCategory == cat.name
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) cat.glowColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.03f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) cat.glowColor else MetallicBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedCategory = cat.name }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val catIcon = when (cat.name) {
                                        "Alimentos" -> Icons.Default.ShoppingCart
                                        "Higiene" -> Icons.Default.Favorite
                                        "Limpeza" -> Icons.Default.Star
                                        "Bebidas" -> Icons.Default.Info
                                        else -> Icons.Default.List
                                    }
                                    Icon(
                                        imageVector = catIcon,
                                        contentDescription = cat.name,
                                        tint = if (isSelected) cat.glowColor else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = cat.name,
                                        style = Typography.bodyMedium,
                                        color = if (isSelected) cat.glowColor else TextSecondary,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                        ) {
                            Text("CANCELAR", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        GlowingButton(
                            text = "ADICIONAR",
                            onClick = {
                                if (name.isNotBlank()) {
                                    onConfirm(name, "0", 1, selectedCategory)
                                }
                            },
                            modifier = Modifier
                                .testTag("item_confirm_button")
                                .width(130.dp),
                            glowColor = NeonPurple,
                            colors = listOf(NeonPurple, NeonPink)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Custom High-Fidelity Dialog for Renaming Shopping Lists
 */
@Composable
fun EditListTitleDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .glowShadow(NeonCyan.copy(alpha = 0.25f), borderRadius = 24.dp, blurRadius = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepSpaceCard)
                .border(1.dp, HighlightBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Editar Nome da Compra",
                    style = Typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Altere o título para organizar sua lista de compras.",
                    style = Typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome da Compra") },
                    placeholder = { Text("Ex: Supermercado Semanal") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_list_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = ObsidianBackground,
                        unfocusedContainerColor = ObsidianBackground,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = NeonCyan,
                        unfocusedIndicatorColor = MetallicBorder,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("CANCELAR", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlowingButton(
                        text = "SALVAR",
                        onClick = { onConfirm(title) },
                        modifier = Modifier
                            .testTag("edit_list_confirm_button")
                            .width(130.dp),
                        glowColor = NeonCyan
                    )
                }
            }
        }
    }
}

/**
 * Custom High-Fidelity Dialog for Editing Items
 */
@Composable
fun EditItemDialog(
    item: com.example.data.ShoppingItem,
    onDismiss: () -> Unit,
    onConfirm: (name: String, priceText: String, quantity: Int, category: String) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var priceText by remember {
        mutableStateOf(
            formatDoubleToBRL(item.price)
        )
    }
    var quantity by remember { mutableStateOf(item.quantity) }
    var selectedCategory by remember { mutableStateOf(item.category) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .glowShadow(NeonPurple.copy(alpha = 0.25f), borderRadius = 24.dp, blurRadius = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepSpaceCard)
                .border(1.dp, HighlightBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Editar Produto",
                        style = Typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Altere os dados do item conforme necessário.",
                        style = Typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Produto") },
                        placeholder = { Text("Ex: Arroz 5kg, Leite...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_item_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = ObsidianBackground,
                            unfocusedContainerColor = ObsidianBackground,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = NeonPurple,
                            unfocusedIndicatorColor = MetallicBorder,
                            focusedLabelColor = NeonPurple,
                            unfocusedLabelColor = TextSecondary
                        ),
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { newValue ->
                                priceText = formatBRLAsYouType(newValue)
                            },
                            label = { Text("Preço Unitário") },
                            placeholder = { Text("R$ 0,00") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_item_price_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = ObsidianBackground,
                                unfocusedContainerColor = ObsidianBackground,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = NeonPurple,
                                unfocusedIndicatorColor = MetallicBorder,
                                focusedLabelColor = NeonPurple,
                                unfocusedLabelColor = TextSecondary
                            ),
                            singleLine = true
                        )

                        // Quantity selector through icons inside dialog
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Quantidade",
                                style = Typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .border(1.dp, MetallicBorder, RoundedCornerShape(12.dp))
                                    .background(ObsidianBackground)
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier
                                        .testTag("edit_dialog_dec_button")
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                ) {
                                    Text(
                                        text = "−",
                                        color = if (quantity > 1) Color.White else TextMuted,
                                        style = Typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = quantity.toString(),
                                    style = Typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                IconButton(
                                    onClick = { quantity++ },
                                    modifier = Modifier
                                        .testTag("edit_dialog_inc_button")
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Mais",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Categoria",
                        style = Typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryRegistry.categories.forEach { cat ->
                            val isSelected = selectedCategory == cat.name
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) cat.glowColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.03f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) cat.glowColor else MetallicBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedCategory = cat.name }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val catIcon = when (cat.name) {
                                        "Alimentos" -> Icons.Default.ShoppingCart
                                        "Higiene" -> Icons.Default.Favorite
                                        "Limpeza" -> Icons.Default.Star
                                        "Bebidas" -> Icons.Default.Info
                                        else -> Icons.Default.List
                                    }
                                    Icon(
                                        imageVector = catIcon,
                                        contentDescription = cat.name,
                                        tint = if (isSelected) cat.glowColor else TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = cat.name,
                                        style = Typography.bodyMedium,
                                        color = if (isSelected) cat.glowColor else TextSecondary,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                        ) {
                            Text("CANCELAR", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        GlowingButton(
                            text = "SALVAR",
                            onClick = {
                                if (name.isNotBlank()) {
                                    onConfirm(name, cleanBRLToDoubleString(priceText), quantity, selectedCategory)
                                }
                            },
                            modifier = Modifier
                                .testTag("edit_item_confirm_button")
                                .width(130.dp),
                            glowColor = NeonPurple,
                            colors = listOf(NeonPurple, NeonPink)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helper to dynamically format raw numeric digit inputs into Portuguese BRL currency
 */
fun formatDoubleToBRL(value: Double): String {
    if (value <= 0.0) return ""
    return String.format(Locale("pt", "BR"), "R$ %,.2f", value)
}

/**
 * Helper to dynamically format BRL currency as the user types naturally (digit by digit, no shift-from-cents)
 */
fun formatBRLAsYouType(input: String): String {
    val lastSeparatorIndex = input.lastIndexOfAny(charArrayOf('.', ','))
    val hasSeparator = lastSeparatorIndex != -1
    val cleanInteger: String
    val cleanDecimal: String

    if (hasSeparator) {
        val beforeSep = input.substring(0, lastSeparatorIndex).filter { it.isDigit() }
        val afterSep = input.substring(lastSeparatorIndex + 1).filter { it.isDigit() }
        cleanInteger = beforeSep
        cleanDecimal = afterSep.take(2)
    } else {
        cleanInteger = input.filter { it.isDigit() }
        cleanDecimal = ""
    }

    if (cleanInteger.isEmpty() && cleanDecimal.isEmpty()) {
        return ""
    }

    val integerVal = cleanInteger.toLongOrNull()
    val formattedInteger = if (integerVal != null) {
        String.format(Locale("pt", "BR"), "%,d", integerVal)
    } else {
        cleanInteger
    }

    return if (hasSeparator) {
        "R$ $formattedInteger,$cleanDecimal"
    } else {
        "R$ $formattedInteger"
    }
}

/**
 * Helper to parse BRL formatted string back to a clean Double string representation
 */
fun cleanBRLToDoubleString(formatted: String): String {
    var clean = formatted.replace("R$", "").replace(" ", "").replace(".", "")
    clean = clean.replace(",", ".")
    val doubleVal = clean.toDoubleOrNull() ?: 0.0
    return doubleVal.toString()
}
