package com.simats.localfoodies

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.simats.localfoodies.models.Address
import com.simats.localfoodies.models.AddressRequest
import com.simats.localfoodies.models.AddressResponse
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.PincodeUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddAddressBottomSheet : BottomSheetDialogFragment() {

    var onAddressSaved: ((Address) -> Unit)? = null

    private var selectedType = "Home"

    // Chips
    private lateinit var chipHome: LinearLayout
    private lateinit var chipWork: LinearLayout
    private lateinit var chipOther: LinearLayout

    // Chip icons & labels
    private lateinit var ivChipHomeIcon: ImageView
    private lateinit var ivChipWorkIcon: ImageView
    private lateinit var ivChipOtherIcon: ImageView
    private lateinit var tvChipHome: TextView
    private lateinit var tvChipWork: TextView
    private lateinit var tvChipOther: TextView

    // Form fields
    private lateinit var etCompleteAddress: EditText
    private lateinit var etLandmark: EditText
    private lateinit var etArea: EditText
    private lateinit var etCity: EditText
    private lateinit var etState: EditText
    private lateinit var etPincode: EditText

    private lateinit var btnSaveAddress: AppCompatButton
    private lateinit var btnSelectOnMap: View
    private var selectedLat: Double? = null
    private var selectedLng: Double? = null

    private val mapResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            selectedLat = data?.getDoubleExtra("lat", 0.0)
            selectedLng = data?.getDoubleExtra("lng", 0.0)
            val fullAddress = data?.getStringExtra("address") ?: ""
            val areaFromMap = data?.getStringExtra("area") ?: ""
            val cityFromMap = data?.getStringExtra("city") ?: ""

            android.util.Log.d("AddAddressSheet", "Map Result: $fullAddress, Lat: $selectedLat, Lng: $selectedLng")

            if (fullAddress.isNotEmpty()) {
                etCompleteAddress.setText(fullAddress)
            }
            if (areaFromMap.isNotEmpty()) {
                etArea.setText(areaFromMap)
            }
            if (cityFromMap.isNotEmpty()) {
                etCity.setText(cityFromMap)
            }
            
            Toast.makeText(context, "Location details updated from map", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.bottom_sheet_add_address, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Close button
        view.findViewById<ImageButton>(R.id.btnClose).setOnClickListener { dismiss() }

        // Bind chips
        chipHome  = view.findViewById(R.id.chipHome)
        chipWork  = view.findViewById(R.id.chipWork)
        chipOther = view.findViewById(R.id.chipOther)

        ivChipHomeIcon  = view.findViewById(R.id.ivChipHomeIcon)
        ivChipWorkIcon  = view.findViewById(R.id.ivChipWorkIcon)
        ivChipOtherIcon = view.findViewById(R.id.ivChipOtherIcon)
        tvChipHome  = view.findViewById(R.id.tvChipHome)
        tvChipWork  = view.findViewById(R.id.tvChipWork)
        tvChipOther = view.findViewById(R.id.tvChipOther)

        // Bind form fields
        etCompleteAddress = view.findViewById(R.id.etCompleteAddress)
        etLandmark        = view.findViewById(R.id.etLandmark)
        etArea            = view.findViewById(R.id.etArea)
        etCity            = view.findViewById(R.id.etCity)
        etState           = view.findViewById(R.id.etState)
        etPincode         = view.findViewById(R.id.etPincode)
        btnSaveAddress    = view.findViewById(R.id.btnSaveAddress)
        btnSelectOnMap    = view.findViewById(R.id.btnSelectOnMap)

        // Default chip state
        selectChip("Home")

        chipHome.setOnClickListener  { selectChip("Home") }
        chipWork.setOnClickListener  { selectChip("Work") }
        chipOther.setOnClickListener { selectChip("Other") }

        PincodeUtils.setupPincodeWatcher(etPincode, etCity, etState, etArea)

        btnSelectOnMap.setOnClickListener {
            val intent = Intent(requireContext(), MapSelectionActivity::class.java)
            mapResultLauncher.launch(intent)
        }

        btnSaveAddress.setOnClickListener { validateAndSave() }
    }

    private fun selectChip(type: String) {
        selectedType = type

        val green = requireContext().getColor(R.color.primary_green)
        val grey  = 0xFF888888.toInt()

        // Reset all to unselected
        chipHome.setBackgroundResource(R.drawable.bg_address_chip_unselected)
        chipWork.setBackgroundResource(R.drawable.bg_address_chip_unselected)
        chipOther.setBackgroundResource(R.drawable.bg_address_chip_unselected)

        ivChipHomeIcon.imageTintList  = ColorStateList.valueOf(grey)
        ivChipWorkIcon.imageTintList  = ColorStateList.valueOf(grey)
        ivChipOtherIcon.imageTintList = ColorStateList.valueOf(grey)

        tvChipHome.setTextColor(grey)
        tvChipWork.setTextColor(grey)
        tvChipOther.setTextColor(grey)

        // Highlight selected
        val selectedChip = when (type) {
            "Home"  -> Triple(chipHome, ivChipHomeIcon, tvChipHome)
            "Work"  -> Triple(chipWork, ivChipWorkIcon, tvChipWork)
            else    -> Triple(chipOther, ivChipOtherIcon, tvChipOther)
        }
        selectedChip.first.setBackgroundResource(R.drawable.bg_address_chip_selected)
        selectedChip.second.imageTintList = ColorStateList.valueOf(green)
        selectedChip.third.setTextColor(green)
    }

    private fun validateAndSave() {
        val addressLine = etCompleteAddress.text.toString().trim()
        val landmark    = etLandmark.text.toString().trim()
        val area        = etArea.text.toString().trim()
        val city        = etCity.text.toString().trim()
        val state       = etState.text.toString().trim()
        val pincode     = etPincode.text.toString().trim()

        android.util.Log.d("AddAddressSheet", "Saving Address: Line=$addressLine, City=$city, Pincode=$pincode, Area=$area")

        if (addressLine.isEmpty()) { etCompleteAddress.error = "Required"; return }
        if (city.isEmpty())        { etCity.error = "Required"; return }
        if (pincode.length != 6)   { etPincode.error = "Enter a valid 6-digit pincode"; return }

        val userId = requireContext()
            .getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            .getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(requireContext(), "Please log in first", Toast.LENGTH_SHORT).show()
            return
        }

        btnSaveAddress.isEnabled = false
        btnSaveAddress.text = "Saving..."

        val request = AddressRequest(
            user_id      = userId,
            label        = selectedType,
            address_line = addressLine,
            landmark     = landmark,
            area         = area,
            city         = city,
            state        = state,
            pincode      = pincode,
            is_default   = false,
            latitude     = selectedLat,
            longitude    = selectedLng
        )

        RetrofitClient.instance.addAddress(request).enqueue(object : Callback<AddressResponse> {
            override fun onResponse(call: Call<AddressResponse>, response: Response<AddressResponse>) {
                btnSaveAddress.isEnabled = true
                btnSaveAddress.text = "✓  Save Address"
                if (response.isSuccessful) {
                    val resp = response.body()
                    android.util.Log.d("AddAddressSheet", "Address saved to DB: ${resp?.id}")
                    if (resp != null) {
                        val saved = Address(
                            id = resp.id,
                            label = resp.label,
                            address_line = resp.address_line,
                            landmark = resp.landmark,
                            area = resp.area,
                            city = resp.city,
                            state = resp.state,
                            pincode = resp.pincode,
                            latitude = resp.latitude,
                            longitude = resp.longitude,
                            isDefault = false
                        )
                        Toast.makeText(requireContext(), "${saved.label} address saved!", Toast.LENGTH_SHORT).show()
                        onAddressSaved?.invoke(saved)
                        dismiss()
                    }
                } else {
                    android.util.Log.e("AddAddressSheet", "DB Save Failed: ${response.code()} ${response.errorBody()?.string()}")
                    saveLocallyFallback(selectedType, addressLine, landmark, area, city, state, pincode)
                }
            }

            override fun onFailure(call: Call<AddressResponse>, t: Throwable) {
                android.util.Log.e("AddAddressSheet", "Network Exception: ${t.message}")
                btnSaveAddress.isEnabled = true
                btnSaveAddress.text = "✓  Save Address"
                saveLocallyFallback(selectedType, addressLine, landmark, area, city, state, pincode)
            }
        })
    }

    private fun saveLocallyFallback(label: String, line: String, landmark: String, area: String, city: String, state: String, pincode: String) {
        val fallback = Address(
            id           = System.currentTimeMillis().toInt(),
            label        = label,
            address_line = line,
            landmark     = landmark,
            area         = area,
            city         = city,
            state        = state,
            pincode      = pincode,
            latitude     = selectedLat ?: 0.0,
            longitude    = selectedLng ?: 0.0,
            isDefault    = false
        )
        Toast.makeText(requireContext(), "$label address saved (offline)!", Toast.LENGTH_SHORT).show()
        onAddressSaved?.invoke(fallback)
        dismiss()
    }
}
