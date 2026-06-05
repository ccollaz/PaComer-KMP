package com.unicauca.pacomer.data.repository

import com.unicauca.pacomer.domain.model.Restaurant
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FirebaseRestaurantRepository {
    // Instancia multiplataforma automática (Firestore nativo en Android / iOS)
    private val firestore = Firebase.firestore

    fun getRestaurantsFlow(): Flow<List<Restaurant>> {
        return firestore.collection("restaurants")
            .snapshots // Devuelve un Flow nativo de Firebase
            .map { querySnapshot ->
                // Mapeamos los documentos de la colección usando la serialización de KMP
                querySnapshot.documents.map { document ->
                    document.data<Restaurant>()
                }
            }
    }
}