package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.localfoodies.data.ProfileRepository
import com.simats.localfoodies.models.ChefProfile
import com.simats.localfoodies.models.UpdateChefProfileRequest
import com.simats.localfoodies.models.UpdateCustomerProfileRequest
import com.simats.localfoodies.models.UpdateProfileResponse
import com.simats.localfoodies.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var etAddress: EditText
    private lateinit var btnSaveChanges: Button
    private lateinit var btnSaveHeader: Button
    private lateinit var btnCancel: Button
    private lateinit var llBottomButtons: LinearLayout

    // Tab Buttons
    private lateinit var btnProfileTab: MaterialButton
    private lateinit var btnAddressTab: MaterialButton
    private lateinit var btnKitchenTab: MaterialButton
    private lateinit var btnHoursTab: MaterialButton
    private lateinit var ivProfileImage: android.widget.ImageView
    private lateinit var tvProfileInitials: TextView
    private lateinit var btnChangePhoto: Button

    private var isEditMode = false
    private var selectedImageUri: android.net.Uri? = null
    private var isChef = false

    private val pickImageLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            ivProfileImage.setImageURI(it)
            ivProfileImage.visibility = View.VISIBLE
            tvProfileInitials.visibility = View.GONE
            uploadImage(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        isChef = sharedPrefs.getBoolean("is_chef_logged_in", false)

        initViews()
        applyRoleSpecificUI()
        loadProfileData()
        setupListeners()
        updateEditModeUI()
    }

    private fun applyRoleSpecificUI() {
        if (!isChef) {
            // Customer: hide chef tabs, adjust labels
            findViewById<TextView>(R.id.tvToolbarTitle)?.text = "Edit Profile"
            findViewById<TextView>(R.id.tvAddressLabel)?.text = "Home Address"
            etAddress.hint = "Home Address"
            etFullName.hint = "Full Name"
            findViewById<View>(R.id.llTabs)?.visibility = View.GONE
        } else {
            // Chef: show kitchen-specific labels
            findViewById<TextView>(R.id.tvToolbarTitle)?.text = "Edit Kitchen Profile"
            findViewById<TextView>(R.id.tvAddressLabel)?.text = "Kitchen Address"
            etAddress.hint = "Kitchen Address"
            etFullName.hint = "Kitchen / Full Name"
        }
    }

    private fun initViews() {
        etFullName = findViewById(R.id.etFullName)
        etPhone = findViewById(R.id.etPhone)
        etEmail = findViewById(R.id.etEmail)
        etAddress = findViewById(R.id.etAddress)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)
        btnSaveHeader = findViewById(R.id.btnSaveHeader)
        btnCancel = findViewById(R.id.btnCancel)
        llBottomButtons = findViewById(R.id.llBottomButtons)

        btnProfileTab = findViewById(R.id.btnProfileTab)
        btnAddressTab = findViewById(R.id.btnAddressTab)
        btnKitchenTab = findViewById(R.id.btnKitchenTab)
        btnHoursTab = findViewById(R.id.btnHoursTab)

        ivProfileImage = findViewById(R.id.ivProfileImage)
        tvProfileInitials = findViewById(R.id.tvProfileInitials)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun loadProfileData() {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)

        // For chefs, prefer kitchen_name as the displayed/editable name
        val displayName = if (isChef) {
            sharedPrefs.getString("kitchen_name", null)
                ?: sharedPrefs.getString("user_name", "")
                ?: ""
        } else {
            sharedPrefs.getString("user_name", "") ?: ""
        }

        etFullName.setText(displayName)
        etPhone.setText(sharedPrefs.getString("user_phone", "") ?: "")
        etEmail.setText(sharedPrefs.getString("user_email", "") ?: "")
        etAddress.setText(sharedPrefs.getString("user_address", "") ?: "")

        val profileImage = sharedPrefs.getString("user_image", "") ?: ""
        val fullImageUrl = com.simats.localfoodies.utils.ImageUtils.getFullUrl(profileImage)
        
        if (!fullImageUrl.isNullOrEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(fullImageUrl)
                .placeholder(R.drawable.ic_user_profile)
                .circleCrop()
                .into(ivProfileImage)
            ivProfileImage.visibility = View.VISIBLE
            tvProfileInitials.visibility = View.GONE
        } else {
            tvProfileInitials.text = displayName.take(1).uppercase()
            ivProfileImage.visibility = View.GONE
            tvProfileInitials.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        btnSaveHeader.setOnClickListener {
            if (!isEditMode) {
                isEditMode = true
                updateEditModeUI()
            } else {
                saveProfile()
            }
        }

        btnSaveChanges.setOnClickListener { saveProfile() }

        btnCancel.setOnClickListener {
            isEditMode = false
            loadProfileData() // Revert changes
            updateEditModeUI()
        }

        btnChangePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Tab Navigation
        btnAddressTab.setOnClickListener {
            startActivity(android.content.Intent(this, SavedAddressesActivity::class.java))
        }

        btnKitchenTab.setOnClickListener {
            Toast.makeText(this, "Kitchen Settings Coming Soon", Toast.LENGTH_SHORT).show()
        }

        btnHoursTab.setOnClickListener {
            Toast.makeText(this, "Operating Hours Coming Soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uploadImage(uri: android.net.Uri) {
        Toast.makeText(this, "Uploading profile photo…", Toast.LENGTH_SHORT).show()

        // Convert the URI to a multipart file for the server
        val inputStream = contentResolver.openInputStream(uri) ?: run {
            Toast.makeText(this, "Cannot read selected image", Toast.LENGTH_SHORT).show()
            return
        }
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val extension = when (mimeType) {
            "image/png"  -> "png"
            "image/jpg", "image/jpeg" -> "jpg"
            else         -> "jpg"
        }
        val bytes = inputStream.readBytes()
        inputStream.close()

        val requestBody = bytes.toRequestBody(mimeType.toMediaType())
        val multipartBody = okhttp3.MultipartBody.Part.createFormData(
            "image", "profile_${System.currentTimeMillis()}.$extension", requestBody
        )

        RetrofitClient.instance.uploadImage(multipartBody)
            .enqueue(object : retrofit2.Callback<com.simats.localfoodies.models.ImageResponse> {
                override fun onResponse(
                    call: retrofit2.Call<com.simats.localfoodies.models.ImageResponse>,
                    response: retrofit2.Response<com.simats.localfoodies.models.ImageResponse>
                ) {
                    if (response.isSuccessful) {
                        val imageUrl = response.body()?.imageUrl ?: ""
                        if (imageUrl.isNotEmpty()) {
                            val fullImageUrl = com.simats.localfoodies.utils.ImageUtils.getFullUrl(imageUrl)
                            
                            // Save RAW imageUrl to SharedPreferences
                            getSharedPreferences("user_prefs", MODE_PRIVATE)
                                .edit().putString("user_image", imageUrl).apply()

                            // Show via Glide right away
                            com.bumptech.glide.Glide.with(this@EditProfileActivity)
                                .load(fullImageUrl)
                                .placeholder(R.drawable.ic_user_profile)
                                .circleCrop()
                                .into(ivProfileImage)
                            ivProfileImage.visibility = android.view.View.VISIBLE
                            tvProfileInitials.visibility = android.view.View.GONE

                            // Sync to server immediately so it's not lost if user doesn't click Save
                            val currentName = etFullName.text.toString().trim()
                            val currentPhone = etPhone.text.toString().trim()
                            val currentEmail = etEmail.text.toString().trim()
                            val currentAddress = etAddress.text.toString().trim()
                            syncProfileToServer(currentName, currentPhone, currentEmail, currentAddress)

                            Toast.makeText(this@EditProfileActivity, "Profile photo updated! ✅", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@EditProfileActivity, "Upload succeeded but no URL returned", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@EditProfileActivity, "Upload failed: ${response.code()}", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.localfoodies.models.ImageResponse>, t: Throwable) {
                    Toast.makeText(this@EditProfileActivity, "Upload error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateEditModeUI() {
        val editability = isEditMode
        etFullName.run { isFocusableInTouchMode = editability; isClickable = editability; isFocusable = editability }
        etPhone.run { isFocusableInTouchMode = editability; isClickable = editability; isFocusable = editability }
        etEmail.run { isFocusableInTouchMode = editability; isClickable = editability; isFocusable = editability }
        etAddress.run { isFocusableInTouchMode = editability; isClickable = editability; isFocusable = editability }
        btnChangePhoto.isEnabled = isEditMode

        llBottomButtons.visibility = if (isEditMode) View.VISIBLE else View.GONE
        btnSaveHeader.text = if (isEditMode) "Save" else "Edit"
    }

    private fun saveProfile() {
        val name = etFullName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val address = etAddress.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Save locally first (immediate UI update)
        val profileImage = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("user_image", null)
        val updatedProfile = ChefProfile(
            fullName = name,
            phoneNumber = phone,
            email = email,
            address = address,
            profileImage = profileImage,
            isPhoneVerified = true
        )
        ProfileRepository.updateProfile(this, updatedProfile)

        isEditMode = false
        updateEditModeUI()
        loadProfileData()
        Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show()

        // Also persist to server in background
        syncProfileToServer(name, phone, email, address)
    }

    private fun syncProfileToServer(name: String, phone: String, email: String, address: String) {
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)

        if (isChef) {
            val chefId = sharedPrefs.getInt("chef_id", -1)
            if (chefId == -1) return

            val request = UpdateChefProfileRequest(
                chefId = chefId,
                fullName = name,
                phone = phone,
                email = email,
                kitchenName = name, // For chefs, fullName field maps to kitchen name
                address = address,
                imageUrl = sharedPrefs.getString("user_image", null)
            )
            RetrofitClient.instance.updateChefProfile(request).enqueue(object : Callback<UpdateProfileResponse> {
                override fun onResponse(call: Call<UpdateProfileResponse>, response: Response<UpdateProfileResponse>) {
                    if (response.isSuccessful) {
                        android.util.Log.d("EditProfile", "Chef profile synced to server")
                    }
                }
                override fun onFailure(call: Call<UpdateProfileResponse>, t: Throwable) {
                    android.util.Log.w("EditProfile", "Server sync failed (offline?): ${t.message}")
                }
            })
        } else {
            val userId = sharedPrefs.getInt("user_id", -1)
            if (userId == -1) return

            val request = UpdateCustomerProfileRequest(
                userId = userId,
                fullName = name,
                phone = phone,
                email = email,
                imageUrl = sharedPrefs.getString("user_image", null)
            )
            RetrofitClient.instance.updateCustomerProfile(request).enqueue(object : Callback<UpdateProfileResponse> {
                override fun onResponse(call: Call<UpdateProfileResponse>, response: Response<UpdateProfileResponse>) {
                    if (response.isSuccessful) {
                        android.util.Log.d("EditProfile", "Customer profile synced to server")
                    }
                }
                override fun onFailure(call: Call<UpdateProfileResponse>, t: Throwable) {
                    android.util.Log.w("EditProfile", "Server sync failed (offline?): ${t.message}")
                }
            })
        }
    }
}
