package com.unicauca.pacomer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform