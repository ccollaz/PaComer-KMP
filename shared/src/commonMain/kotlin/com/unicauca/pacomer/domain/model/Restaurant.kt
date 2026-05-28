package com.unicauca.pacomer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Restaurant(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val rating: Double = 0.0,
    val deliveryTime: String = "",
    val menu: List<Product> = emptyList(),
    val accountNumberNequi: String = "",
    val accountNumberBreb: String = "",
    val imageUrl: String = "",
    val whatsappNumber: String = ""
)