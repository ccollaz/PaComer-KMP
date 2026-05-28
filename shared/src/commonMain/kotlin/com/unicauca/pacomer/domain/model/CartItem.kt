package com.unicauca.pacomer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val product: Product,
    var quantity: Int,
    val notes: String = "",
    val selectedExtras: List<Extra> = emptyList()
) {
    val totalPrice: Double
        get() = (product.price + selectedExtras.sumOf { it.price }) * quantity
}