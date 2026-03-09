package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Dish
import com.bumptech.glide.Glide

class FoodGridAdapter(
    private val items: List<com.simats.localfoodies.models.Dish>,
    private val onDishClick: (com.simats.localfoodies.models.Dish) -> Unit
) : RecyclerView.Adapter<FoodGridAdapter.FoodViewHolder>() {

    class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoodImage: ImageView = view.findViewById(R.id.ivFoodImage)
        val tvFoodName: TextView = view.findViewById(R.id.tvFoodName)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvDeliveryTime: TextView = view.findViewById(R.id.tvDeliveryTime)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTag: TextView = view.findViewById(R.id.tvTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food_grid, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val dish = items[position]
        holder.tvFoodName.text = dish.name
        holder.tvRating.text = dish.rating.toString()
        holder.tvDeliveryTime.text = "25-30 min" // Fallback if not in dish model
        holder.tvPrice.text = "₹${dish.price}"
        
        Glide.with(holder.itemView.context)
            .load(dish.imageUrl)
            .placeholder(R.drawable.ic_food_plate)
            .error(R.drawable.ic_food_plate)
            .centerCrop()
            .into(holder.ivFoodImage)

        if (dish.tag != null) {
            holder.tvTag.text = dish.tag
            holder.tvTag.visibility = View.VISIBLE
        } else {
            holder.tvTag.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onDishClick(dish)
        }
    }

    override fun getItemCount() = items.size
}
