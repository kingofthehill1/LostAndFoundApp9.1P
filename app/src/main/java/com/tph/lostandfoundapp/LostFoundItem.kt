package com.tph.lostandfoundapp

data class LostFoundItem(
    val id: Int,
    val postType: String,
    val name: String,
    val phone: String,
    val description: String,
    val itemDate: String,
    val location: String,
    val category: String,
    val imageUri: String,
    val createdAt: String,
    val latitude: Double,
    val longitude: Double
)