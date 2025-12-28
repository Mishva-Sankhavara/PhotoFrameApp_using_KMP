package com.example.babyframes.util

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform