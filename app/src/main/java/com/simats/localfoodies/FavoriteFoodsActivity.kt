package com.simats.localfoodies

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.FavoriteFoodAdapter
import com.simats.localfoodies.models.CartManager
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.models.FavoriteRepository

class FavoriteFoodsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorite_foods)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvCount = findViewById<TextView>(R.id.tvFavoriteCount)
        val rvFavorites = findViewById<RecyclerView>(R.id.rvFavorites)

        btnBack.setOnClickListener { finish() }

        val favorites = FavoriteRepository.favorites.value
        tvCount.text = "${favorites.size} items in favorites"

        val adapter = FavoriteFoodAdapter(favorites) { dish ->
            DishDetailsHelper.showDishDetails(this, dish)
        }

        rvFavorites.layoutManager = GridLayoutManager(this, 2)
        rvFavorites.adapter = adapter
    }
}
