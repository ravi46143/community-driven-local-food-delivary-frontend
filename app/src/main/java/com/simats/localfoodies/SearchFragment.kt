package com.simats.localfoodies

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.FoodGridAdapter
import com.simats.localfoodies.models.Dish
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchFragment : Fragment() {
    private lateinit var etSearch: EditText
    private lateinit var rvResults: RecyclerView
    private lateinit var pbSearch: ProgressBar
    private lateinit var tvPopularLabel: TextView
    
    private var allDishes: List<Dish> = emptyList()
    private val apiService = RetrofitClient.instance

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)
        
        etSearch = view.findViewById(R.id.etSearch)
        rvResults = view.findViewById(R.id.rvSearchResults)
        pbSearch = view.findViewById(R.id.pbSearch)
        tvPopularLabel = view.findViewById(R.id.tvPopularLabel)
        
        rvResults.layoutManager = GridLayoutManager(requireContext(), 2)
        
        fetchAllDishes()
        setupSearchLogic()
        
        return view
    }

    private fun fetchAllDishes() {
        pbSearch.visibility = View.VISIBLE
        apiService.getDishes().enqueue(object : Callback<List<Dish>> {
            override fun onResponse(call: Call<List<Dish>>, response: Response<List<Dish>>) {
                pbSearch.visibility = View.GONE
                if (response.isSuccessful) {
                    allDishes = response.body() ?: emptyList()
                }
            }
            override fun onFailure(call: Call<List<Dish>>, t: Throwable) {
                pbSearch.visibility = View.GONE
            }
        })
    }

    private fun setupSearchLogic() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()
                filterDishes(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterDishes(query: String) {
        if (query.isEmpty()) {
            rvResults.visibility = View.GONE
            tvPopularLabel.visibility = View.VISIBLE
        } else {
            val filtered = allDishes.filter { 
                it.name.lowercase().contains(query) || 
                (it.category?.lowercase()?.contains(query) ?: false) ||
                (it.tag?.lowercase()?.contains(query) ?: false)
            }
            
            rvResults.visibility = View.VISIBLE
            tvPopularLabel.visibility = View.GONE
            rvResults.adapter = FoodGridAdapter(filtered) { dish ->
                DishDetailsHelper.showDishDetails(requireContext(), dish)
            }
        }
    }
}
