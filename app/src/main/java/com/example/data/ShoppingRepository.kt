package com.example.data

import kotlinx.coroutines.flow.Flow

class ShoppingRepository(private val shoppingDao: ShoppingDao) {

    val allLists: Flow<List<ShoppingList>> = shoppingDao.getAllLists()

    fun getItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return shoppingDao.getItemsForList(listId)
    }

    suspend fun getListById(listId: Int): ShoppingList? {
        return shoppingDao.getListById(listId)
    }

    suspend fun insertList(shoppingList: ShoppingList): Long {
        return shoppingDao.insertList(shoppingList)
    }

    suspend fun updateList(shoppingList: ShoppingList) {
        shoppingDao.updateList(shoppingList)
    }

    suspend fun deleteListById(listId: Int) {
        shoppingDao.deleteListById(listId)
    }

    suspend fun insertItem(item: ShoppingItem): Long {
        return shoppingDao.insertItem(item)
    }

    suspend fun updateItem(item: ShoppingItem) {
        shoppingDao.updateItem(item)
    }

    suspend fun deleteItemById(itemId: Int) {
        shoppingDao.deleteItemById(itemId)
    }
}
