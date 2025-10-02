package com.quz.myquizy.model

// models/Service.kt
data class Service(
    val id: String,
    val name: String,
    val category: String,
    val price: String,
    val rating: Float,
    val reviewCount: Int,
    val imageUrl: String,
    val duration: String,
    val description: String
)

data class ServiceCategory(
    val id: String,
    val name: String,
    val icon: String
)

data class Booking(
    val id: String,
    val serviceName: String,
    val date: String,
    val time: String,
    val professionalName: String,
    val status: String,
    val price: String
)