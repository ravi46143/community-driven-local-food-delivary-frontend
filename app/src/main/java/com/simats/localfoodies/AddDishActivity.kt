package com.simats.localfoodies

import android.os.Bundle
import android.net.Uri
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.localfoodies.data.DishRepository
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.FileUtils
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.UUID

class AddDishActivity : AppCompatActivity() {

    private lateinit var etDishName: EditText
    private lateinit var etDishDesc: EditText
    private lateinit var etPrice: EditText
    private lateinit var etDiscountPrice: EditText
    private lateinit var etPrepTime: EditText
    private lateinit var etServingSize: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerCuisine: Spinner
    private lateinit var btnAddDish: Button
    
    private lateinit var cardUploadImage: View
    private lateinit var llUploadPlaceholder: View
    private lateinit var ivDishPreview: ImageView

    private var selectedImageUri: Uri? = null
    private var uploadedImageUrl: String? = null
    private var selectedFoodType = "Veg"

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivDishPreview.setImageURI(it)
            ivDishPreview.visibility = View.VISIBLE
            llUploadPlaceholder.visibility = View.GONE
            ivDishPreview.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_dish)

        initViews()
        setupListeners()
        setupSpinners()
    }

    private fun initViews() {
        etDishName = findViewById(R.id.etDishName)
        etDishDesc = findViewById(R.id.etDishDesc)
        etPrice = findViewById(R.id.etPrice)
        etDiscountPrice = findViewById(R.id.etDiscountPrice)
        etPrepTime = findViewById(R.id.etPrepTime)
        etServingSize = findViewById(R.id.etServingSize)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerCuisine = findViewById(R.id.spinnerCuisine)
        btnAddDish = findViewById(R.id.btnAddDish)
        
        cardUploadImage = findViewById(R.id.cardUploadImage)
        llUploadPlaceholder = findViewById(R.id.llUploadPlaceholder)
        ivDishPreview = findViewById(R.id.ivDishPreview)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupSpinners() {
        val categories = arrayOf("Main Course", "Starters", "Breakfast", "Desserts", "Beverages")
        val cuisines = arrayOf("South Indian", "North Indian", "Chinese", "Continental", "Other")

        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = catAdapter

        val cuiAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cuisines)
        spinnerCuisine.adapter = cuiAdapter
    }

    private fun setupListeners() {
        btnAddDish.setOnClickListener {
            if (selectedImageUri != null && uploadedImageUrl == null) {
                uploadImageAndSave()
            } else {
                saveDish()
            }
        }

        cardUploadImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        findViewById<TextView>(R.id.chipVeg).setOnClickListener { 
            selectedFoodType = "Veg"
            updateFoodTypeUI()
        }
        findViewById<TextView>(R.id.chipNonVeg).setOnClickListener { 
            selectedFoodType = "Non-Veg"
            updateFoodTypeUI()
        }
        findViewById<TextView>(R.id.chipBoth).setOnClickListener { 
            selectedFoodType = "Both"
            updateFoodTypeUI()
        }
    }

    private fun uploadImageAndSave() {
        val uri = selectedImageUri ?: return
        val multipartBody = FileUtils.getMultipartBody(this, uri, "image") ?: return

        btnAddDish.isEnabled = false
        btnAddDish.text = "Uploading Image..."

        RetrofitClient.instance.uploadImage(multipartBody).enqueue(object : Callback<com.simats.localfoodies.models.ImageResponse> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.ImageResponse>, response: Response<com.simats.localfoodies.models.ImageResponse>) {
                if (response.isSuccessful) {
                    uploadedImageUrl = response.body()?.imageUrl
                    saveDish()
                } else {
                    btnAddDish.isEnabled = true
                    btnAddDish.text = "Save Dish"
                    Toast.makeText(this@AddDishActivity, "Image upload failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.ImageResponse>, t: Throwable) {
                btnAddDish.isEnabled = true
                btnAddDish.text = "Save Dish"
                Toast.makeText(this@AddDishActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateFoodTypeUI() {
        val chipVeg = findViewById<android.widget.TextView>(R.id.chipVeg)
        val chipNonVeg = findViewById<android.widget.TextView>(R.id.chipNonVeg)
        val chipBoth = findViewById<android.widget.TextView>(R.id.chipBoth)

        // Reset
        listOf(chipVeg, chipNonVeg, chipBoth).forEach {
            it.setBackgroundResource(R.drawable.bg_chip_unselected)
            it.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.text_primary))
        }

        // Selected
        when (selectedFoodType) {
            "Veg" -> {
                chipVeg.setBackgroundResource(R.drawable.bg_chip_selected)
                chipVeg.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.primary_green))
            }
            "Non-Veg" -> {
                chipNonVeg.setBackgroundResource(R.drawable.bg_chip_selected)
                chipNonVeg.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.accent_orange))
            }
            "Both" -> {
                chipBoth.setBackgroundResource(R.drawable.bg_chip_selected)
                chipBoth.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.dot_active))
            }
        }
    }

    private fun saveDish() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val actualChefId = sharedPrefs.getInt("chef_id", -1)

        if (actualChefId == -1) {
            Toast.makeText(this, "Chef profile not found. Please register/login.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val name = etDishName.text.toString().trim()
        val desc = etDishDesc.text.toString().trim()
        val priceStr = etPrice.text.toString().trim()
        val prepTime = etPrepTime.text.toString().trim()
        val servingSize = etServingSize.text.toString().trim()

        if (name.isEmpty() || desc.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields (*)", Toast.LENGTH_SHORT).show()
            return
        }

        val dishPrice = priceStr.toDoubleOrNull() ?: 0.0
        val category = spinnerCategory.selectedItem.toString()
        val cuisine = spinnerCuisine.selectedItem.toString()

        val dish = com.simats.localfoodies.models.Dish(
            id = 0,
            chefId = actualChefId,
            name = name,
            price = dishPrice,
            rating = 0.0,
            isVeg = selectedFoodType == "Veg" || selectedFoodType == "Both",
            category = category,
            imageUrl = uploadedImageUrl ?: "https://images.unsplash.com/photo-1546069901-ba9599a7e63c",
            tag = if(selectedFoodType == "Both") "Bestseller" else null,
            description = desc,
            cuisine = cuisine,
            foodType = selectedFoodType,
            prepTime = prepTime,
            isAvailable = true
        )

        btnAddDish.isEnabled = false
        btnAddDish.text = "Saving..."

        RetrofitClient.instance.addDish(dish).enqueue(object : Callback<com.simats.localfoodies.models.Dish> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.Dish>, response: Response<com.simats.localfoodies.models.Dish>) {
                btnAddDish.isEnabled = true
                btnAddDish.text = "Save Dish"
                if (response.isSuccessful) {
                    Toast.makeText(this@AddDishActivity, "Dish added successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    val err = response.errorBody()?.string() ?: "Failed to add dish"
                    Toast.makeText(this@AddDishActivity, "Error: $err", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.Dish>, t: Throwable) {
                btnAddDish.isEnabled = true
                btnAddDish.text = "Save Dish"
                Toast.makeText(this@AddDishActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
