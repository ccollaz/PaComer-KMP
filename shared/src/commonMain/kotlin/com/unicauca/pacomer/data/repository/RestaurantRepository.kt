package com.unicauca.pacomer.data.repository

import com.unicauca.pacomer.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow

interface RestaurantRepository {
    fun getRestaurantsFlow(): Flow<List<Restaurant>>
}

expect fun provideRestaurantRepository(): RestaurantRepository