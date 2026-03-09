package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.net.Uri
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.localfoodies.models.*
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.FileUtils
import com.simats.localfoodies.utils.PasswordUtils
import com.simats.localfoodies.utils.PincodeUtils
import com.google.android.material.progressindicator.LinearProgressIndicator
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeCookRegistrationActivity : AppCompatActivity() {

    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0
    private lateinit var btnSelectOnMap: View

    private val mapResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            currentLat = data?.getDoubleExtra("lat", 0.0) ?: 0.0
            currentLng = data?.getDoubleExtra("lng", 0.0) ?: 0.0
            Toast.makeText(this, "Location selected!", Toast.LENGTH_SHORT).show()
        }
    }

    private var currentStep = 1
    private var selectedImageUri: Uri? = null
    private var uploadedImageUrl: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivProfilePhoto.setImageURI(it)
            ivProfilePhoto.imageTintList = null // Clear camera icon tint
            ivProfilePhoto.scaleType = ImageView.ScaleType.CENTER_CROP
            
            // Ensure size is correct (overriding the 24dp from XML)
            val params = ivProfilePhoto.layoutParams
            params.width = FrameLayout.LayoutParams.MATCH_PARENT
            params.height = FrameLayout.LayoutParams.MATCH_PARENT
            ivProfilePhoto.layoutParams = params
        }
    }

    private lateinit var step1Container: LinearLayout
    private lateinit var step2Container: LinearLayout
    private lateinit var tvHeaderStep: TextView
    private lateinit var progressBar: LinearProgressIndicator
    
    private lateinit var step1Indicator: FrameLayout
    private lateinit var step2Indicator: FrameLayout
    private lateinit var step1Icon: ImageView
    private lateinit var step2Icon: ImageView
    private lateinit var tvStep1: TextView
    private lateinit var tvStep2: TextView

    private lateinit var tvCompleteBtnText: TextView

    private lateinit var etFullName: android.widget.EditText
    private lateinit var etEmail: android.widget.EditText
    private lateinit var etHouse: android.widget.EditText
    private lateinit var etArea: android.widget.EditText
    private lateinit var etCity: android.widget.EditText
    private lateinit var etState: android.widget.EditText
    private lateinit var etPincode: android.widget.EditText
    private lateinit var etKitchenName: android.widget.EditText
    private lateinit var etExperience: android.widget.EditText
    private lateinit var etDailyMeals: android.widget.EditText
    private lateinit var glFoodCategory: GridLayout
    private lateinit var glCuisineType: GridLayout
    private lateinit var btnComplete: View
    private lateinit var btnUploadPhoto: View
    private lateinit var ivProfilePhoto: ImageView

    private lateinit var etPhone: android.widget.EditText
    private lateinit var etPassword: android.widget.EditText
    private lateinit var etConfirmPassword: android.widget.EditText
    private lateinit var ivPasswordToggle: ImageView
    private lateinit var ivConfirmPasswordToggle: ImageView
    private lateinit var llPasswordFields: android.view.View
    private lateinit var tvLoginLink: android.widget.TextView

    private var selectedFoodCategory = "Both"
    private var selectedCuisineType = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home_cook_registration)
        initViews()
        
        checkSessionAndPreFill()
        
        setupListeners()
        updateUI()
    }

    private fun checkSessionAndPreFill() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = sharedPrefs.getInt("user_id", -1)
        
        if (userId != -1) {
            // Already logged in
            llPasswordFields.visibility = View.GONE
            tvLoginLink.visibility = View.GONE
            
            // Pre-fill if available
            val userName = sharedPrefs.getString("user_name", "")
            val userEmail = sharedPrefs.getString("user_email", "")
            
            if (!userName.isNullOrEmpty()) etFullName.setText(userName)
            if (!userEmail.isNullOrEmpty()) etEmail.setText(userEmail)
        } else {
            // Not logged in
            llPasswordFields.visibility = View.VISIBLE
            tvLoginLink.visibility = View.VISIBLE
        }
    }

    private fun initViews() {
        step1Container = findViewById(R.id.step1Container)
        step2Container = findViewById(R.id.step2Container)
        tvHeaderStep = findViewById(R.id.tvStep)
        progressBar = findViewById(R.id.registrationProgress)
        
        step1Indicator = findViewById(R.id.step1Indicator)
        step2Indicator = findViewById(R.id.step2Indicator)
        step1Icon = findViewById(R.id.step1Icon)
        step2Icon = findViewById(R.id.step2Icon)
        tvStep1 = findViewById(R.id.tvStep1)
        tvStep2 = findViewById(R.id.tvStep2)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etHouse = findViewById(R.id.etHouse)
        etArea = findViewById(R.id.etArea)
        etCity = findViewById(R.id.etCity)
        etState = findViewById(R.id.etState)
        etPincode = findViewById(R.id.etPincode)
        etKitchenName = findViewById(R.id.etKitchenName)
        etExperience = findViewById(R.id.etExperience)
        etDailyMeals = findViewById(R.id.etDailyMeals)
        glFoodCategory = findViewById(R.id.glFoodCategory)
        glCuisineType = findViewById(R.id.glCuisineType)
        btnComplete = findViewById(R.id.btnComplete)
        tvCompleteBtnText = findViewById(R.id.tvCompleteBtnText)
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto)
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto)
        btnSelectOnMap = findViewById(R.id.btnSelectOnMap)

        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        ivPasswordToggle = findViewById(R.id.ivPasswordToggle)
        ivConfirmPasswordToggle = findViewById(R.id.ivConfirmPasswordToggle)
        llPasswordFields = findViewById(R.id.llPasswordFields)
        tvLoginLink = findViewById(R.id.tvLoginLink)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupListeners() {
        findViewById<ImageView>(R.id.btnBack)?.setOnClickListener {
            if (currentStep == 2) {
                currentStep = 1
                updateUI()
            } else {
                onBackPressedDispatcher.onBackPressed()
            }
        }

        findViewById<View>(R.id.btnNext)?.setOnClickListener {
            if (validateStep1()) {
                currentStep = 2
                updateUI()
            }
        }

        findViewById<View>(R.id.btnPrevious)?.setOnClickListener {
            currentStep = 1
            updateUI()
        }

        btnComplete.setOnClickListener {
            if (validateStep2()) {
                if (selectedImageUri != null && uploadedImageUrl == null) {
                    uploadImageAndComplete()
                } else {
                    completeRegistration()
                }
            }
        }

        btnUploadPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnSelectOnMap.setOnClickListener {
            val intent = Intent(this, MapSelectionActivity::class.java)
            mapResultLauncher.launch(intent)
        }

        tvLoginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("TARGET_DESTINATION", "HOME_COOK_REGISTRATION")
            startActivity(intent)
        }

        setupChipSelection()
        setupAvailabilityGrid()

        PasswordUtils.setupPasswordToggle(etPassword, ivPasswordToggle)
        PasswordUtils.setupPasswordToggle(etConfirmPassword, ivConfirmPasswordToggle)

        PincodeUtils.setupPincodeWatcher(etPincode, etCity, etState, etArea)
    }

    private fun uploadImageAndComplete() {
        val uri = selectedImageUri ?: return
        val multipartBody = FileUtils.getMultipartBody(this, uri, "image") ?: return

        btnComplete.isEnabled = false
        tvCompleteBtnText.text = "Uploading Image..."

        RetrofitClient.instance.uploadImage(multipartBody).enqueue(object : Callback<com.simats.localfoodies.models.ImageResponse> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.ImageResponse>, response: Response<com.simats.localfoodies.models.ImageResponse>) {
                if (response.isSuccessful) {
                    uploadedImageUrl = response.body()?.imageUrl
                    completeRegistration()
                } else {
                    btnComplete.isEnabled = true
                    tvCompleteBtnText.text = "Complete Registration"
                    android.widget.Toast.makeText(this@HomeCookRegistrationActivity, "Image upload failed", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.ImageResponse>, t: Throwable) {
                btnComplete.isEnabled = true
                tvCompleteBtnText.text = "Complete Registration"
                android.widget.Toast.makeText(this@HomeCookRegistrationActivity, "Network error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun validateStep1(): Boolean {
        val name = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val house = etHouse.text.toString().trim()
        val area = etArea.text.toString().trim()
        val city = etCity.text.toString().trim()
        val state = etState.text.toString().trim()
        val pincode = etPincode.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || house.isEmpty() || area.isEmpty() || city.isEmpty() || state.isEmpty() || pincode.isEmpty()) {
            android.widget.Toast.makeText(this, "Please fill all required fields", android.widget.Toast.LENGTH_SHORT).show()
            return false
        }

        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = sharedPrefs.getInt("user_id", -1)
        if (userId == -1) {
            val pass = etPassword.text.toString()
            val conf = etConfirmPassword.text.toString()
            if (pass.isEmpty() || conf.isEmpty()) {
                android.widget.Toast.makeText(this, "Please set a password", android.widget.Toast.LENGTH_SHORT).show()
                return false
            }
            if (pass != conf) {
                android.widget.Toast.makeText(this, "Passwords do not match", android.widget.Toast.LENGTH_SHORT).show()
                return false
            }
        }

        return true
    }

    private fun validateStep2(): Boolean {
        val kitchen = etKitchenName.text.toString().trim()
        val exp = etExperience.text.toString().trim()
        val meals = etDailyMeals.text.toString().trim()

        if (kitchen.isEmpty() || exp.isEmpty() || meals.isEmpty()) {
            android.widget.Toast.makeText(this, "Please fill all kitchen details", android.widget.Toast.LENGTH_SHORT).show()
            return false
        }

        if (selectedCuisineType.isEmpty()) {
            android.widget.Toast.makeText(this, "Please select at least one cuisine type", android.widget.Toast.LENGTH_SHORT).show()
            return false
        }

        if (currentLat == 0.0 && currentLng == 0.0) {
            android.widget.Toast.makeText(this, "Please select your location on the map", android.widget.Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun completeRegistration() {
        // Collect all data for independent Chef registration
        val name = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val pass = etPassword.text.toString()
        val conf = etConfirmPassword.text.toString()

        // The validation for empty fields and password match is already done in validateStep1()
        // and validateStep2(), so we can remove redundant checks here if this function is only
        // called after successful validation.
        // However, if this function can be called directly, these checks are necessary.
        // For now, assuming it's called after validation.

        val onboard = com.simats.localfoodies.models.ChefOnboard(
            full_name = name,
            email = email,
            phone = phone,
            password = pass,
            confirm_password = conf,
            kitchenName = etKitchenName.text.toString().trim(),
            foodCategory = selectedFoodCategory,
            cuisineType = selectedCuisineType,
            experience = etExperience.text.toString().trim(),
            dailyMeals = etDailyMeals.text.toString().trim(),
            address = "${etHouse.text}, ${etArea.text}, ${etCity.text}, ${etState.text} - ${etPincode.text}",
            latitude = currentLat,
            longitude = currentLng,
            imageUrl = uploadedImageUrl
        )

        tvCompleteBtnText.text = "Registering Chef..."
        btnComplete.isEnabled = false

        com.simats.localfoodies.network.RetrofitClient.instance.onboardChef(onboard)
            .enqueue(object : retrofit2.Callback<com.simats.localfoodies.models.Chef> {
                override fun onResponse(call: retrofit2.Call<com.simats.localfoodies.models.Chef>, response: retrofit2.Response<com.simats.localfoodies.models.Chef>) {
                    if (response.isSuccessful) {
                        val chef = response.body()
                        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
                        sharedPrefs.edit().apply {
                            putBoolean("is_chef_logged_in", true)
                            putInt("chef_id", chef?.id ?: -1)
                            putString("kitchen_name", etKitchenName.text.toString().trim())
                            putString("user_email", email)
                            putString("user_phone", phone)
                            putString("user_address", onboard.address)
                            if (!uploadedImageUrl.isNullOrEmpty()) {
                                putString("chef_image_url", uploadedImageUrl)
                            }
                            apply()
                        }
                        
                        android.widget.Toast.makeText(this@HomeCookRegistrationActivity, "Welcome, ${etKitchenName.text}! Registration successful!", android.widget.Toast.LENGTH_SHORT).show()
                        val intent = android.content.Intent(this@HomeCookRegistrationActivity, ChefDashboardActivity::class.java)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        btnComplete.isEnabled = true
                        tvCompleteBtnText.text = "Complete Registration"
                        val err = response.errorBody()?.string() ?: "Registration failed"
                        android.widget.Toast.makeText(this@HomeCookRegistrationActivity, "Error: $err", android.widget.Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.localfoodies.models.Chef>, t: Throwable) {
                    btnComplete.isEnabled = true
                    tvCompleteBtnText.text = "Complete Registration"
                    android.widget.Toast.makeText(this@HomeCookRegistrationActivity, "Network error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            })
    }



    private fun setupChipSelection() {
        // Food Category selection
        for (i in 0 until glFoodCategory.childCount) {
            val chip = glFoodCategory.getChildAt(i) as? TextView
            chip?.setOnClickListener {
                selectedFoodCategory = chip.text.toString()
                toggleChipSelection(glFoodCategory, chip)
            }
        }

        // Cuisine Type selection (simplified to single selection for now)
        for (i in 0 until glCuisineType.childCount) {
            val chip = glCuisineType.getChildAt(i) as? TextView
            chip?.setOnClickListener {
                selectedCuisineType = chip.text.toString()
                toggleChipSelection(glCuisineType, chip)
            }
        }
    }

    private fun toggleChipSelection(parent: GridLayout, selectedChip: TextView) {
        for (i in 0 until parent.childCount) {
            val chip = parent.getChildAt(i) as? TextView
            chip?.setBackgroundResource(R.drawable.bg_chip_unselected)
            chip?.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        }
        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected)
        selectedChip.setTextColor(ContextCompat.getColor(this, R.color.white))
    }

    private fun setupAvailabilityGrid() {
        val tableLayout = findViewById<TableLayout>(R.id.tlAvailability)
        tableLayout?.let { table ->
            for (i in 1 until table.childCount) { // Skip header row
                val row = table.getChildAt(i) as? TableRow
                row?.let {
                    for (j in 1 until it.childCount) { // Skip day label
                        val cell = it.getChildAt(j)
                        cell.setOnClickListener {
                            toggleAvailabilityCell(cell)
                        }
                    }
                }
            }
        }
    }

    private fun toggleAvailabilityCell(cell: View) {
        val isSelected = cell.tag == "selected"
        if (isSelected) {
            cell.setBackgroundResource(R.drawable.bg_availability_cell)
            cell.tag = "unselected"
        } else {
            cell.setBackgroundResource(R.drawable.bg_button_primary) 
            cell.tag = "selected"
        }
    }

    private fun updateUI() {
        try {
            if (currentStep == 1) {
                step1Container.visibility = View.VISIBLE
                step2Container.visibility = View.GONE
                tvHeaderStep.text = "Step 1 of 2"
                progressBar.progress = 50

                step1Indicator.setBackgroundResource(R.drawable.bg_circle_orange)
                step1Icon.setImageResource(R.drawable.ic_customer)
                step1Icon.setColorFilter(ContextCompat.getColor(this, R.color.white))
                tvStep1.setTextColor(ContextCompat.getColor(this, R.color.text_primary))

                step2Indicator.setBackgroundResource(R.drawable.bg_circle_grey)
                step2Icon.setImageResource(R.drawable.ic_chef_hat)
                step2Icon.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary))
                tvStep2.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))

            } else {
                step1Container.visibility = View.GONE
                step2Container.visibility = View.VISIBLE
                tvHeaderStep.text = "Step 2 of 2"
                progressBar.progress = 100

                step1Indicator.setBackgroundResource(R.drawable.bg_circle_orange)
                step1Icon.setImageResource(R.drawable.ic_check_circle)
                step1Icon.setColorFilter(ContextCompat.getColor(this, R.color.white))
                tvStep1.setTextColor(ContextCompat.getColor(this, R.color.text_primary))

                step2Indicator.setBackgroundResource(R.drawable.bg_circle_orange)
                step2Icon.setImageResource(R.drawable.ic_chef_hat)
                step2Icon.setColorFilter(ContextCompat.getColor(this, R.color.white))
                tvStep2.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
