package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.slider.RangeSlider

class FilterBottomSheetFragment(
    private val onApply: (FilterCriteria) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_filter_meals, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivClose = view.findViewById<ImageView>(R.id.ivClose)
        val btnReset = view.findViewById<AppCompatButton>(R.id.btnReset)
        val btnApply = view.findViewById<AppCompatButton>(R.id.btnApply)
        val rsPrice = view.findViewById<RangeSlider>(R.id.rsPrice)
        val cbVeg = view.findViewById<CheckBox>(R.id.cbVeg)
        val cbNonVeg = view.findViewById<CheckBox>(R.id.cbNonVeg)
        val cbEgg = view.findViewById<CheckBox>(R.id.cbEgg)
        val cgCuisine = view.findViewById<ChipGroup>(R.id.cgCuisine)

        ivClose.setOnClickListener { dismiss() }

        btnReset.setOnClickListener {
            // Reset all selections
            cbVeg.isChecked = false
            cbNonVeg.isChecked = false
            cbEgg.isChecked = false
            cgCuisine.clearCheck()
            rsPrice.setValues(40f, 200f)
        }

        btnApply.setOnClickListener {
            val selectedCuisines = mutableListOf<String>()
            for (i in 0 until cgCuisine.childCount) {
                val chip = cgCuisine.getChildAt(i) as Chip
                if (chip.isChecked) {
                    selectedCuisines.add(chip.text.toString())
                }
            }

            val criteria = FilterCriteria(
                isVeg = cbVeg.isChecked,
                isNonVeg = cbNonVeg.isChecked,
                isEgg = cbEgg.isChecked,
                cuisines = selectedCuisines,
                minPrice = rsPrice.values[0],
                maxPrice = rsPrice.values[1]
            )
            onApply(criteria)
            dismiss()
        }
    }
}

data class FilterCriteria(
    val isVeg: Boolean = false,
    val isNonVeg: Boolean = false,
    val isEgg: Boolean = false,
    val cuisines: List<String> = emptyList(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 1000f
)
