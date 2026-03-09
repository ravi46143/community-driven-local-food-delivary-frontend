package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Dish
class FavoriteFoodAdapter(
    private val favoriteItems: List<Dish>,
    private val onItemClick: (Dish) -> Unit
) : RecyclerView.Adapter<FavoriteFoodAdapter.FavoriteViewHolder>() {

    class FavoriteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.ivMealImage)
        val name: TextView = view.findViewById(R.id.tvMealName)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val rating: TextView = view.findViewById(R.id.tvMealRating)
        val btnAdd: View = view.findViewById(R.id.btnAdd)
        val tag: TextView = view.findViewById(R.id.tvTag)
        val indicator: View = view.findViewById(R.id.ivVegIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_meal_card, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        val dish = favoriteItems[position]
        
        holder.name.text = dish.name
        holder.price.text = "₹${dish.price}"
        holder.rating.text = dish.rating.toString()
        
        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(dish.imageUrl)
            .placeholder(R.drawable.ic_food_plate)
            .error(R.drawable.ic_food_plate)
            .centerCrop()
            .into(holder.image)
        
        holder.tag.visibility = if (dish.tag != null) View.VISIBLE else View.GONE
        holder.tag.text = dish.tag
        
        holder.indicator.setBackgroundColor(
            if (dish.isVeg) android.graphics.Color.parseColor("#4CAF50") 
            else android.graphics.Color.parseColor("#F44336")
        )

        holder.btnAdd.setOnClickListener { onItemClick(dish) }
        holder.itemView.setOnClickListener { onItemClick(dish) }
    }

    override fun getItemCount() = favoriteItems.size
}
