package com.tph.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ItemListActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var spinnerFilterCategory: Spinner
    private lateinit var rvItems: RecyclerView
    private lateinit var tvEmptyList: TextView
    private lateinit var adapter: LostFoundAdapter

    private val categories = arrayOf(
        "All",
        "Electronics",
        "Pets",
        "Wallets",
        "Keys",
        "Bags",
        "Documents",
        "Other"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_list)

        databaseHelper = DatabaseHelper(this)

        spinnerFilterCategory = findViewById(R.id.spinnerFilterCategory)
        rvItems = findViewById(R.id.rvItems)
        tvEmptyList = findViewById(R.id.tvEmptyList)

        setupRecyclerView()
        setupFilterSpinner()
        loadItems("All")
    }

    override fun onResume() {
        super.onResume()

        if (::spinnerFilterCategory.isInitialized) {
            loadItems(spinnerFilterCategory.selectedItem.toString())
        }
    }

    private fun setupRecyclerView() {
        adapter = LostFoundAdapter(ArrayList()) { selectedItem ->
            val intent = Intent(this, ItemDetailActivity::class.java)
            intent.putExtra("item_id", selectedItem.id)
            startActivity(intent)
        }

        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = adapter
    }

    private fun setupFilterSpinner() {
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        spinnerFilterCategory.adapter = spinnerAdapter

        spinnerFilterCategory.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedCategory = categories[position]
                    loadItems(selectedCategory)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }

    private fun loadItems(category: String) {
        val items = databaseHelper.getItemsByCategory(category)

        adapter.updateItems(items)

        if (items.isEmpty()) {
            tvEmptyList.visibility = View.VISIBLE
            rvItems.visibility = View.GONE
        } else {
            tvEmptyList.visibility = View.GONE
            rvItems.visibility = View.VISIBLE
        }
    }
}