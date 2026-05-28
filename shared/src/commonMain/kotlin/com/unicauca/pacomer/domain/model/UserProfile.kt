package com.unicauca.pacomer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    var name: String = "",
    var whatsapp: String = "",
    var address: String = "",
    var neighborhood: String = "",
    var details: String = ""
)