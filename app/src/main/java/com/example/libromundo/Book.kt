package com.example.libromundo

data class Book(
    val id: Int,
    val title: String,
    val price: Double,
    val quantity: Int,
    val category: String,
    val subtotal: Double
)