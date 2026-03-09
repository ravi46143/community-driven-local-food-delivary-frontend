package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.network.RetrofitClient

class MenuAdapter(private var dishes: List<Dish>) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivDishImage: ImageView = view.findViewById(R.id.ivDishImage)
        val tvDishName: TextView = view.findViewById(R.id.tvDishName)
        val ivFoodType: ImageView = view.findViewById(R.id.ivFoodType)
        val tvTag: TextView = view.findViewById(R.id.tvTag)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvPrepTime: TextView = view.findViewById(R.id.tvPrepTime)
        val tvInfoLabel: TextView = view.findViewById(R.id.tvInfoLabel)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvCategoryLabel: TextView = view.findViewById(R.id.tvCategoryLabel)
        val tvOrdersToday: TextView = view.findViewById(R.id.tvOrdersToday)
        val ivMoreMenu: ImageView = view.findViewById(R.id.ivMoreMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu_dish, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val dish = dishes[position]
        
        holder.tvDishName.text = dish.name
        holder.tvDescription.text = dish.description ?: "Special homemade ${dish.name} prepared with love and hygiene."
        holder.tvPrice.text = "₹${dish.price.toInt()}"
        holder.tvCategoryLabel.text = "· ${dish.category ?: "Main Course"}"
        holder.tvRating.text = String.format("%.1f", dish.rating)
        
        holder.tvPrepTime.text = dish.prepTime ?: "15m"
        holder.tvInfoLabel.text = (100..500).random().toString() // Random calories for UI feel
        holder.tvOrdersToday.text = "${(0..10).random()} today"
        
        val typeIcon = if (dish.isVeg) R.drawable.ic_veg else R.drawable.ic_non_veg
        holder.ivFoodType.setImageResource(typeIcon)

        if (dish.tag != null) {
            holder.tvTag.text = dish.tag
            holder.tvTag.visibility = View.VISIBLE
        } else {
            holder.tvTag.visibility = View.GONE
        }

        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(dish.imageUrl)
            .placeholder(R.drawable.food_idli)
            .into(holder.ivDishImage)

        // Click listeners
        holder.ivMoreMenu.setOnClickListener {
            // Show popup menu (Edit/Delete)
        }
    }

    override fun getItemCount() = dishes.size

    fun updateList(newList: List<Dish>) {
        this.dishes = newList
        notifyDataSetChanged()
    }
}
