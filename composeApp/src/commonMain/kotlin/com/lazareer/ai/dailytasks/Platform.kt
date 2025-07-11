package com.lazareer.ai.dailytasks

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform