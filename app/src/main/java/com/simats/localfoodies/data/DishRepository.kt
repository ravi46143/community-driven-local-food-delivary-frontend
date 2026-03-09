package com.simats.localfoodies.data

import com.simats.localfoodies.models.Dish

object DishRepository {
    private val dishes = mutableListOf<Dish>()

    fun addDish(dish: Dish) {
        dishes.add(dish)
    }

    fun getAllDishes(): List<Dish> {
        return dishes
    }
}
