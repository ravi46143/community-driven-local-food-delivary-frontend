package com.simats.localfoodies.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import android.widget.RatingBar
import com.simats.localfoodies.R
import com.simats.localfoodies.models.*

class ChefAdapter(private val chefs: List<Chef>) : RecyclerView.Adapter<ChefAdapter.ChefViewHolder>() {
    class ChefViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvChefName)
        val rating: TextView = view.findViewById(R.id.tvRating)
        val image: ImageView = view.findViewById(R.id.ivChefImage)
        val tvStatus: TextView = view.findViewById(R.id.tvOnlineStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChefViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chef_card, parent, false)
        return ChefViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChefViewHolder, position: Int) {
        val chef = chefs[position]
        holder.name.text = chef.name
        holder.rating.text = chef.rating.toString()
        
        Glide.with(holder.itemView.context)
            .load(chef.imageUrl)
            .placeholder(R.drawable.ic_chef)
            .error(R.drawable.ic_chef)
            .centerCrop()
            .into(holder.image)

        if (chef.isOnline) {
            holder.tvStatus.text = "Online"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.primary_green))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_online_badge)
        } else {
            holder.tvStatus.text = "Offline"
            holder.tvStatus.setTextColor(android.graphics.Color.GRAY)
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_unselected_premium)
        }

        // Navigate to this chef's menu when tapped
        holder.itemView.setOnClickListener {
            val ctx = holder.itemView.context
            val intent = android.content.Intent(ctx, com.simats.localfoodies.ChefDetailActivity::class.java)
            intent.putExtra("chef_id", chef.id)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount() = chefs.size
}

class DishAdapter(
    private val dishes: List<com.simats.localfoodies.models.Dish>, 
    private val isHorizontal: Boolean = true,
    private val onItemClick: ((com.simats.localfoodies.models.Dish) -> Unit)? = null
) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {
    
    class DishViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvMealName)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val image: ImageView = view.findViewById(R.id.ivMealImage)
        val rating: TextView = view.findViewById(R.id.tvMealRating)
        val btnAdd: View = view.findViewById(R.id.btnAdd)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_meal_card, parent, false)
        if (!isHorizontal) {
            view.layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
        }
        return DishViewHolder(view)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        val dish = dishes[position]
        holder.name.text = dish.name
        holder.price.text = "₹${dish.price}"
        holder.rating.text = dish.rating.toString()

        holder.btnAdd.setOnClickListener { 
            CartManager.addItem(dish)
            android.widget.Toast.makeText(holder.itemView.context, "${dish.name} added to cart", android.widget.Toast.LENGTH_SHORT).show()
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(dish)
        }

        Glide.with(holder.itemView.context)
            .load(dish.imageUrl)
            .placeholder(R.drawable.ic_food_plate)
            .error(R.drawable.ic_food_plate)
            .centerCrop()
            .into(holder.image)
    }

    override fun getItemCount() = dishes.size
}

class ReviewAdapter(private val reviews: List<Review>) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {
    class ReviewViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvReviewerName)
        val comment: TextView = view.findViewById(R.id.tvComment)
        val rating: TextView = view.findViewById(R.id.tvReviewRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.name.text = review.fullName
        holder.comment.text = review.comment
        holder.rating.text = review.rating.toString()
    }

    override fun getItemCount() = reviews.size
}

class ChefDetailedReviewAdapter(private var reviews: MutableList<Review>) : 
    RecyclerView.Adapter<ChefDetailedReviewAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatarText: TextView = view.findViewById(R.id.tvAvatarText)
        val avatarContainer: View = view.findViewById(R.id.flAvatarContainer)
        val name: TextView = view.findViewById(R.id.tvReviewerName)
        val rating: RatingBar = view.findViewById(R.id.rbReviewStars)
        val dish: TextView = view.findViewById(R.id.tvForDish)
        val date: TextView = view.findViewById(R.id.tvReviewDate)
        val comment: TextView = view.findViewById(R.id.tvComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chef_review_detailed, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = reviews[position]
        holder.name.text = review.fullName
        holder.rating.rating = review.rating.toFloat()
        holder.comment.text = "\"${review.comment}\""
        holder.dish.text = if (!review.dishName.isNullOrEmpty()) "for ${review.dishName}" else ""
        holder.date.text = getRelativeTime(review.createdAt)
        
        // Avatar setup
        val initial = if (review.fullName.isNotEmpty()) review.fullName[0].uppercaseChar().toString() else "U"
        holder.avatarText.text = initial
        
        // Color based on initial
        val colors = listOf("#F3E5F5", "#E1F5FE", "#E8F5E9", "#FFF3E0", "#FCE4EC")
        val textColors = listOf("#9C27B0", "#0288D1", "#4CAF50", "#FF9800", "#E91E63")
        val colorIndex = Math.abs(initial[0].code % colors.size)
        holder.avatarContainer.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(colors[colorIndex]))
        holder.avatarText.setTextColor(android.graphics.Color.parseColor(textColors[colorIndex]))
    }

    private fun getRelativeTime(dateString: String?): String {
        if (dateString == null) return "Just now"
        return try {
            // FastAPI default format is typically ISO-8601
            val formats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSS",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm:ss"
            )
            var date: java.util.Date? = null
            for (format in formats) {
                try {
                    val sdf = java.text.SimpleDateFormat(format, java.util.Locale.getDefault())
                    sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                    date = sdf.parse(dateString)
                    if (date != null) break
                } catch (e: Exception) {}
            }

            if (date != null) {
                val now = System.currentTimeMillis()
                val relative = android.text.format.DateUtils.getRelativeTimeSpanString(
                    date.time,
                    now,
                    android.text.format.DateUtils.MINUTE_IN_MILLIS,
                    android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE
                ).toString()
                
                // Clean up format to match design "Today", "Yesterday"
                when {
                    relative.lowercase() == "0 minutes ago" -> "Just now"
                    else -> relative
                }
            } else "Just now"
        } catch (e: Exception) {
            "Just now"
        }
    }

    override fun getItemCount() = reviews.size

    fun updateReviews(newReviews: List<Review>) {
        reviews.clear()
        reviews.addAll(newReviews)
        notifyDataSetChanged()
    }
}

class HomeAdapter(
    private val sections: List<Section>,
    private val onDishClick: (Dish) -> Unit,
    private val onViewAllClick: (Section) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_SECTION = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position % 2 == 0) TYPE_HEADER else TYPE_SECTION
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_section_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val recyclerView = RecyclerView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                setPadding(16, 0, 16, 24)
                isNestedScrollingEnabled = false
                clipToPadding = false
            }
            SectionViewHolder(recyclerView)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val sectionIndex = position / 2
        val section = sections[sectionIndex]

        if (holder is HeaderViewHolder) {
            holder.title.text = section.title
            holder.viewAll.setOnClickListener { onViewAllClick(section) }
        } else if (holder is SectionViewHolder) {
            val rv = holder.recyclerView
            when (section.type) {
                SectionType.CHEFS -> {
                    rv.layoutManager = LinearLayoutManager(rv.context, LinearLayoutManager.HORIZONTAL, false)
                    rv.adapter = ChefAdapter(section.items as List<Chef>)
                }
                SectionType.MEALS_HORIZONTAL -> {
                    rv.layoutManager = LinearLayoutManager(rv.context, LinearLayoutManager.HORIZONTAL, false)
                    rv.adapter = DishAdapter(section.items as List<Dish>, true, onDishClick)
                }
                SectionType.MEALS_GRID -> {
                    rv.layoutManager = androidx.recyclerview.widget.GridLayoutManager(rv.context, 2)
                    rv.adapter = DishAdapter(section.items as List<com.simats.localfoodies.models.Dish>, false, onDishClick)
                }
            }
        }
    }

    override fun getItemCount() = sections.size * 2

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvSectionTitle)
        val viewAll: TextView = view.findViewById(R.id.tvViewAll)
    }

    class SectionViewHolder(val recyclerView: RecyclerView) : RecyclerView.ViewHolder(recyclerView)
}

class OrderAdapter(
    private val orders: List<com.simats.localfoodies.models.Order>,
    private val onOrderClick: (com.simats.localfoodies.models.Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val statusBg: View = view.findViewById(R.id.llStatusBackground)
        val statusIcon: ImageView = view.findViewById(R.id.ivStatusIcon)
        val statusText: TextView = view.findViewById(R.id.tvStatus)
        val orderID: TextView = view.findViewById(R.id.tvOrderID)
        val kitchenName: TextView = view.findViewById(R.id.tvKitchenName)
        val itemsSummary: TextView = view.findViewById(R.id.tvItemsSummary)
        val dateTime: TextView = view.findViewById(R.id.tvDateTime)
        val totalAmount: TextView = view.findViewById(R.id.tvTotalAmount)
        val paymentMethod: TextView = view.findViewById(R.id.tvPaymentMethod)
        val btnRate: AppCompatButton = view.findViewById(R.id.btnRate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order_detailed, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.kitchenName.text = order.kitchenName
        holder.itemsSummary.text = order.itemsSummary
        holder.orderID.text = "#${order.id}"
        holder.dateTime.text = order.dateTime
        holder.totalAmount.text = "₹${order.totalAmount}"
        
        holder.paymentMethod.text = when {
            order.paymentMethod?.startsWith("Razorpay") == true -> "via Razorpay"
            order.paymentMethod == "Wallet" -> "via Wallet"
            else -> "Cash on Delivery"
        }

        when (order.status) {
            com.simats.localfoodies.models.OrderStatus.DELIVERED -> {
                holder.statusBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9")))
                holder.statusIcon.setImageResource(R.drawable.ic_status_check)
                holder.statusIcon.setColorFilter(Color.parseColor("#4CAF50"))
                holder.statusText.text = "Delivered"
                holder.statusText.setTextColor(Color.parseColor("#4CAF50"))
                holder.btnRate.visibility = View.VISIBLE
            }
            com.simats.localfoodies.models.OrderStatus.CANCELLED -> {
                holder.statusBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFEBEE")))
                holder.statusIcon.setImageResource(R.drawable.ic_status_check)
                holder.statusIcon.setColorFilter(Color.parseColor("#F44336"))
                holder.statusText.text = "Cancelled"
                holder.statusText.setTextColor(Color.parseColor("#F44336"))
                holder.btnRate.visibility = View.GONE
            }
            com.simats.localfoodies.models.OrderStatus.ACTIVE -> {
                holder.statusBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E3F2FD")))
                holder.statusIcon.setImageResource(R.drawable.ic_status_way)
                holder.statusIcon.setColorFilter(Color.parseColor("#2196F3"))
                holder.statusText.text = "Preparing"
                holder.statusText.setTextColor(Color.parseColor("#2196F3"))
                holder.btnRate.visibility = View.GONE
            }
        }

        holder.btnRate.setOnClickListener { 
            val context = holder.itemView.context
            val intent = android.content.Intent(context, com.simats.localfoodies.RateOrderActivity::class.java)
            intent.putExtra("order_id", order.id)
            context.startActivity(intent)
        }

        holder.itemView.setOnClickListener {
            onOrderClick(order)
        }
    }

    override fun getItemCount() = orders.size
}

class CartAdapter(
    private var items: List<com.simats.localfoodies.models.CartItem>,
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvMealName)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val image: ImageView = view.findViewById(R.id.ivMealImage)
        val quantity: TextView = view.findViewById(R.id.tvQuantity)
        val btnPlus: View = view.findViewById(R.id.btnPlus)
        val btnMinus: View = view.findViewById(R.id.btnMinus)
        val btnRemove: View = view.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart_item, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = items[position]
        holder.name.text = cartItem.dish.name
        holder.price.text = "₹${cartItem.dish.price}"
        holder.quantity.text = cartItem.quantity.toString()

        Glide.with(holder.itemView.context)
            .load(cartItem.dish.imageUrl)
            .placeholder(R.drawable.ic_food_plate)
            .centerCrop()
            .into(holder.image)

        holder.btnPlus.setOnClickListener { 
            CartManager.updateQuantity(cartItem.dish.id, 1)
            onQuantityChanged()
        }

        holder.btnMinus.setOnClickListener { 
            CartManager.updateQuantity(cartItem.dish.id, -1)
            onQuantityChanged()
        }

        holder.btnRemove.setOnClickListener { 
            CartManager.removeItem(cartItem.dish.id)
            onQuantityChanged()
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<com.simats.localfoodies.models.CartItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
class ChefGridAdapter(private val chefs: List<Chef>) : RecyclerView.Adapter<ChefGridAdapter.ChefGridViewHolder>() {
    class ChefGridViewHolder(view: android.view.View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
        val name: android.widget.TextView = view.findViewById(R.id.tvChefName)
        val rating: android.widget.TextView = view.findViewById(R.id.tvRating)
        val image: android.widget.ImageView = view.findViewById(R.id.ivChefImage)
        val cuisines: android.widget.TextView = view.findViewById(R.id.tvCuisines)
        val tvStatus: android.widget.TextView = view.findViewById(R.id.tvOnlineStatus)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ChefGridViewHolder {
        val view = android.view.LayoutInflater.from(parent.context).inflate(R.layout.item_chef_grid, parent, false)
        return ChefGridViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChefGridViewHolder, position: Int) {
        val chef = chefs[position]
        holder.name.text = chef.name
        holder.rating.text = chef.rating.toString()
        holder.cuisines.text = chef.cuisines

        com.bumptech.glide.Glide.with(holder.itemView.context)
            .load(chef.imageUrl)
            .placeholder(R.drawable.ic_chef)
            .error(R.drawable.ic_chef)
            .centerCrop()
            .into(holder.image)

        if (chef.isOnline) {
            holder.tvStatus.text = "Online"
            holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.primary_green))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_online_badge)
        } else {
            holder.tvStatus.text = "Offline"
            holder.tvStatus.setTextColor(android.graphics.Color.GRAY)
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_unselected_premium)
        }

        // Navigate to this chef's menu when tapped
        holder.itemView.setOnClickListener {
            val ctx = holder.itemView.context
            val intent = android.content.Intent(ctx, com.simats.localfoodies.ChefDetailActivity::class.java)
            intent.putExtra("chef_id", chef.id)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount() = chefs.size
}
