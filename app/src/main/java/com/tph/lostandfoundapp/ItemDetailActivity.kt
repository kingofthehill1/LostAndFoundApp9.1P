package com.tph.lostandfoundapp

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class ItemDetailActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var ivDetailImage: ImageView
    private lateinit var tvDetailPostTypeCategory: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var tvDetailName: TextView
    private lateinit var tvDetailPhone: TextView
    private lateinit var tvDetailItemDate: TextView
    private lateinit var tvDetailLocation: TextView
    private lateinit var tvDetailCreatedAt: TextView
    private lateinit var btnRemoveItem: Button

    private var itemId: Int = -1
    private var currentItem: LostFoundItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_detail)

        databaseHelper = DatabaseHelper(this)

        ivDetailImage = findViewById(R.id.ivDetailImage)
        tvDetailPostTypeCategory = findViewById(R.id.tvDetailPostTypeCategory)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        tvDetailName = findViewById(R.id.tvDetailName)
        tvDetailPhone = findViewById(R.id.tvDetailPhone)
        tvDetailItemDate = findViewById(R.id.tvDetailItemDate)
        tvDetailLocation = findViewById(R.id.tvDetailLocation)
        tvDetailCreatedAt = findViewById(R.id.tvDetailCreatedAt)
        btnRemoveItem = findViewById(R.id.btnRemoveItem)

        itemId = intent.getIntExtra("item_id", -1)

        if (itemId == -1) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadItemDetails()

        btnRemoveItem.setOnClickListener {
            confirmRemoveItem()
        }
    }

    private fun loadItemDetails() {
        currentItem = databaseHelper.getItemById(itemId)

        val item = currentItem

        if (item == null) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        tvDetailPostTypeCategory.text = "${item.postType} - ${item.category}"
        tvDetailDescription.text = item.description
        tvDetailName.text = "Name: ${item.name}"
        tvDetailPhone.text = "Phone: ${item.phone}"
        tvDetailItemDate.text = "Date lost/found: ${item.itemDate}"
        tvDetailLocation.text = "Location: ${item.location}"
        tvDetailCreatedAt.text = "Posted: ${item.createdAt}"

        try {
            ivDetailImage.setImageURI(Uri.parse(item.imageUri))
        } catch (e: Exception) {
            ivDetailImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun confirmRemoveItem() {
        AlertDialog.Builder(this)
            .setTitle("Remove Item")
            .setMessage("Remove this advert from the lost and found list?")
            .setPositiveButton("Remove") { _, _ ->
                removeItem()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun removeItem() {
        val success = databaseHelper.deleteItem(itemId)

        if (success) {
            Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Could not remove item", Toast.LENGTH_SHORT).show()
        }
    }
}