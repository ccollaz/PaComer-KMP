package com.unicauca.pacomer.data.local

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.UserProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DatabaseManager {
    // Instancia multiplataforma (SharedPreferences en Android / UserDefaults en iOS)
    private val settings: Settings = Settings()

    // Llaves para guardar la información
    private const val KEY_PROFILE = "user_profile"
    private const val KEY_CART = "user_cart"

    // --- PERFIL DE USUARIO ---
    fun saveUserProfile(profile: UserProfile) {
        // Convertimos el objeto a un texto JSON
        val jsonString = Json.encodeToString(profile)
        settings[KEY_PROFILE] = jsonString // Lo guardamos
    }

    fun getUserProfile(): UserProfile? {
        val jsonString = settings.getStringOrNull(KEY_PROFILE) ?: return null
        return try {
            // Convertimos el texto JSON de vuelta a nuestro objeto
            Json.decodeFromString<UserProfile>(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    // --- CARRITO DE COMPRAS ---
    fun saveCart(cartItems: List<CartItem>) {
        val jsonString = Json.encodeToString(cartItems)
        settings[KEY_CART] = jsonString
    }

    fun getCart(): List<CartItem> {
        val jsonString = settings.getStringOrNull(KEY_CART) ?: return emptyList()
        return try {
            Json.decodeFromString<List<CartItem>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun clearCart() {
        settings.remove(KEY_CART)
    }
}