package com.unicauca.pacomer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Extra(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0
)