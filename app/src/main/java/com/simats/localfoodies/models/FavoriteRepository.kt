package com.simats.localfoodies.models

import com.simats.localfoodies.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FavoriteRepository {
    private val favoriteItemsList = mutableListOf<Dish>()

    private val _favorites = MutableStateFlow<List<Dish>>(favoriteItemsList)
    val favorites: StateFlow<List<Dish>> = _favorites.asStateFlow()

    fun getFavoriteCount() = favorites.value.size
    
    fun clear() {
        favoriteItemsList.clear()
        _favorites.value = emptyList()
    }
    
    fun toggleFavorite(dish: Dish) {
        val currentList = _favorites.value.toMutableList()
        if (currentList.any { it.id == dish.id }) {
            currentList.removeAll { it.id == dish.id }
        } else {
            currentList.add(dish)
        }
        _favorites.value = currentList
    }
}
