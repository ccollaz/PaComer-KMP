package com.unicauca.pacomer.data.repository

import com.unicauca.pacomer.domain.model.Extra
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.domain.model.Restaurant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object MockRestaurantRepository : RestaurantRepository{

    override fun getRestaurantsFlow(): Flow<List<Restaurant>> {
        return flowOf(getRestaurantsList())
    }

    private val mockMenu = listOf(
        Product("d1", "Empanaditas de Pipián", "Con ají de maní tradicional. Porción de 6 unidades.", 8500.0, "Entradas", "",
            extras = listOf(Extra("e1", "Porción extra de Ají de Maní", 1500.0), Extra("e2", "Limón extra", 500.0))),
        Product("d2", "Carantanta", "Plato típico a base de hojuela de maíz acompañado de hogao.", 15000.0, "Entradas", ""),
        Product("d3", "Patacones con Hogao", "4 patacones pisados crujientes con hogao de la casa.", 12000.0, "Entradas", ""),
        Product("d4", "Arepas de Choclo", "Porción de 3 mini arepas dulces con queso cuajada.", 10000.0, "Entradas", ""),
        Product("d5", "Chorizo Caucano", "Chorizo ahumado acompañado de arepa blanca y limón.", 14500.0, "Entradas", ""),
        Product("d6", "Cazuela de Mariscos", "Acompañada de arroz con coco y patacones.", 32000.0, "Platos Fuertes", "",
            extras = listOf(Extra("e3", "Extra Patacón (3 und)", 2500.0), Extra("e4", "Porción de Arroz con Coco", 4000.0), Extra("e5", "Queso Parmesano extra", 3000.0))),
        Product("d7", "Tamal de Pipián", "Masa de maíz añejo relleno de guiso de pipián, carne y tocino.", 18000.0, "Platos Fuertes", ""),
        Product("d8", "Sancocho de Gallina", "Sopa tradicional en leña, con arroz, aguacate y ensalada.", 28000.0, "Platos Fuertes", ""),
        Product("d9", "Bandeja Paisa", "Frijoles, arroz, chicharrón, carne molida, huevo, tajada y arepa.", 35000.0, "Platos Fuertes", ""),
        Product("d10", "Churrasco", "Corte grueso de res a la parrilla, con papas a la francesa y chimichurri.", 42000.0, "Platos Fuertes", ""),
        Product("d11", "Trucha Frita", "Trucha fresca frita con patacón y ensalada fresca.", 29000.0, "Platos Fuertes", ""),
        Product("d12", "Pollo a la Plancha", "Pechuga de pollo dorada con finas hierbas, arroz y puré.", 24000.0, "Platos Fuertes", ""),
        Product("d13", "Desamargado", "Dulce tradicional payanés de cáscaras de limón, naranja y brevas.", 12000.0, "Postres", ""),
        Product("d14", "Salpicón Payanés", "Mezcla de mora, lulo y guanábana con hielo raspado.", 9000.0, "Postres", ""),
        Product("d15", "Arroz con Leche", "Postre casero cremoso con canela y uvas pasas.", 8000.0, "Postres", ""),
        Product("d16", "Brevas con Arequipe", "Brevas caladas en almíbar rellenas de dulce de leche.", 11000.0, "Postres", ""),
        Product("d17", "Champús", "Bebida refrescante de maíz, lulo, piña y hojas de naranjo.", 7000.0, "Bebidas", ""),
        Product("d18", "Lulada", "Trozos de lulo macerados con limón, azúcar y mucho hielo.", 8500.0, "Bebidas", ""),
        Product("d19", "Jugo de Mora", "Jugo natural en agua o en leche.", 6000.0, "Bebidas", ""),
        Product("d20", "Cerveza Artesanal", "Cerveza rubia local, muy fría.", 12000.0, "Bebidas", ""),
        Product("d21", "ReCalentado", "Arroz con frijoles en Cazerola con un huevo frito, arepa, queso y café", 13000.0, "Desayunos", ""),
    )

    fun getRestaurantDetails(): Restaurant = Restaurant(
        id = "r1", name = "El Rincón Patojo", description = "Comida típica • Antojos tradicionales", rating = 4.8, deliveryTime = "15-25 min", menu = mockMenu
    )

     fun getRestaurantsList(): List<Restaurant> = listOf(
        Restaurant(id = "r1", name = "Mora Castilla", description = "Comida típica • Antojos tradicionales", rating = 4.8, deliveryTime = "15-25 min", menu = mockMenu, imageUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5", accountNumberNequi = "3124578900", accountNumberBreb = "9876543210"),
        Restaurant(id = "r2", name = "Pizzería El Taller", description = "Pizzas artesanales • Horno de leña", rating = 4.5, deliveryTime = "30-45 min", menu = emptyList(), imageUrl = "https://images.unsplash.com/photo-1574071318508", accountNumberNequi = "3258963012", accountNumberBreb = "9876543210")
    )
}