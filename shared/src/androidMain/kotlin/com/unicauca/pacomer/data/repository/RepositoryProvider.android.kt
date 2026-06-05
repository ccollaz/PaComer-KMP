package com.unicauca.pacomer.data.repository

import com.unicauca.pacomer.domain.model.Restaurant
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

actual fun provideRestaurantRepository(): RestaurantRepository = MobileFirebaseRepository()

class MobileFirebaseRepository : RestaurantRepository {
    private val firestore = Firebase.firestore

    override fun getRestaurantsFlow(): Flow<List<Restaurant>> {
        return firestore.collection("restaurants").snapshots.map { querySnapshot ->
            querySnapshot.documents.map { document ->

                // 1. GitLive mapea el restaurante automáticamente
                val restaurant = document.data<Restaurant>()

                // 2. Interceptamos y limpiamos las URLs de los espacios en blanco
                restaurant.copy(
                    imageUrl = restaurant.imageUrl.trim(),
                    menu = restaurant.menu.map { product ->
                        product.copy(
                            imageUrl = product.imageUrl.trim()
                        )
                    }
                )
            }
        }
    }
}