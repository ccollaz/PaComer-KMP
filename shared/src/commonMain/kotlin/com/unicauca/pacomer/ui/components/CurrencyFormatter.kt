package com.unicauca.pacomer.ui.components

// Función KMP pura para evitar java.text.NumberFormat
fun formatCurrency(amount: Double): String {
    val intAmount = amount.toInt()
    val formatted = intAmount.toString().reversed().chunked(3).joinToString(".").reversed()
    return "$ $formatted"
}