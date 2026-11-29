package com.fatimachari.listadecompra.models


data class Product (
    val id: String = "",
    val name: String = "",
    val categoryId: String = "",
    val quantity: Double = 1.0,
    val unit: String = "unidad",
    val completed: Boolean = false
)
