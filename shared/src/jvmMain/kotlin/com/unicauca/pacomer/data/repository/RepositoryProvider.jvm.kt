package com.unicauca.pacomer.data.repository

import com.google.auth.oauth2.GoogleCredentials
// 👇 Importamos directamente el motor de Google Cloud, cero conflictos con Android
import com.google.cloud.firestore.FirestoreOptions
import com.unicauca.pacomer.domain.model.Extra
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.domain.model.Restaurant
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.InputStream

actual fun provideRestaurantRepository(): RestaurantRepository = JvmFirebaseRepository()

class JvmFirebaseRepository : RestaurantRepository {

    // Inicializamos la base de datos solo cuando se necesite (Lazy) y esquivamos FirebaseApp
    private val db by lazy {
        val serviceAccount: InputStream? = this::class.java.classLoader.getResourceAsStream("firebase-key.json")
        requireNotNull(serviceAccount) { "No se encontró el archivo firebase-key.json en resources" }

        val firestoreOptions = FirestoreOptions.getDefaultInstance().toBuilder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            // .setProjectId("TU_PROJECT_ID") // 👈 Descomenta y pon tu ID solo si te da un error pidiéndolo
            .build()

        firestoreOptions.service
    }

    override fun getRestaurantsFlow(): Flow<List<Restaurant>> = callbackFlow {
        // Usamos la instancia 'db' que ya se configuró arriba
        val listenerRegistration = db.collection("restaurants").addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val restaurants = snapshot.documents.mapNotNull { doc ->
                    try {
                        // 1. Extraemos el arreglo principal (asumo que en Firestore se llama "menu" o "products")
                        val menuArray = doc.get("menu") as? List<Map<String, Any>> ?: emptyList()

                        // 2. Convertimos a tu clase Product
                        val parsedMenu = menuArray.map { item ->

                            // 2.1 Extraemos y convertimos la sub-lista de 'extras'
                            val extrasArray = item["extras"] as? List<Map<String, Any>> ?: emptyList()
                            val parsedExtras = extrasArray.map { extraItem ->
                                Extra(
                                    id = extraItem["id"] as? String ?: "",
                                    name = extraItem["name"] as? String ?: "",
                                    price = (extraItem["price"] as? Number)?.toDouble() ?: 0.0
                                )
                            }

                            // 2.2 Construimos el Product completo
                            Product(
                                id = item["id"] as? String ?: "",
                                name = item["name"] as? String ?: "",
                                description = item["description"] as? String ?: "",
                                price = (item["price"] as? Number)?.toDouble() ?: 0.0,
                                category = item["category"] as? String ?: "",
                                imageUrl = item["imageUrl"] as? String ?: "",
                                extras = parsedExtras // 👈 Inyectamos la sub-lista mapeada
                            )
                        }

                        // 3. Ensamblamos el Restaurante final
                        Restaurant(
                            id = doc.getString("id") ?: doc.id,
                            name = doc.getString("name") ?: "",
                            description = doc.getString("description") ?: "",
                            rating = doc.getDouble("rating") ?: 0.0,
                            deliveryTime = doc.getString("deliveryTime") ?: "",
                            menu = parsedMenu, // 👈 Aquí inyectamos el menú completo
                            accountNumberNequi = doc.getString("accountNumberNequi") ?: "",
                            accountNumberBreb = doc.getString("accountNumberBreb") ?: "", // Listo para las transferencias Bre-B
                            imageUrl = doc.getString("imageUrl") ?: "",
                            whatsappNumber = doc.getString("whatsappNumber") ?: ""
                        )
                    } catch (e: Exception) {
                        println("Error mapeando restaurante ${doc.id}: ${e.message}")
                        e.printStackTrace() // Te ayudará a ver en consola si algún campo falla al mapearse
                        null
                    }
                }
                trySend(restaurants)
            }
        }

        awaitClose { listenerRegistration.remove() }
    }
}