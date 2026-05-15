package com.tph.lostandfoundapp

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LostFoundAdapter(
    private var itemList: ArrayList<LostFoundItem>,
    private val onItemClick: (LostFoundItem) -> Unit
) : RecyclerView.Adapter<LostFoundAdapter.LostFoundViewHolder>() {

    class LostFoundViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val tvPostTypeCategory: TextView = itemView.findViewById(R.id.tvPostTypeCategory)
        val tvItemDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        val tvItemLocation: TextView = itemView.findViewById(R.id.tvItemLocation)
        val tvCreatedAt: TextView = itemView.findViewById(R.id.tvCreatedAt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LostFoundViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lost_found, parent, false)

        return LostFoundViewHolder(view)
    }

    override fun onBindViewHolder(holder: LostFoundViewHolder, position: Int) {
        val item = itemList[position]

        holder.tvPostTypeCategory.text = "${item.postType} - ${item.category}"
        holder.tvItemDescription.text = item.description
        holder.tvItemLocation.text = "Location: ${item.location}"
        holder.tvCreatedAt.text = "Posted: ${item.createdAt}"

        try {
            holder.ivItemImage.setImageURI(Uri.parse(item.imageUri))
        } catch (e: Exception) {
            holder.ivItemImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    fun updateItems(newItems: ArrayList<LostFoundItem>) {
        itemList = newItems
        notifyDataSetChanged()
    }
}