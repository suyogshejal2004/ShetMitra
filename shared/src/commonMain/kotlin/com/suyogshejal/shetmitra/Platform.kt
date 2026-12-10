package com.suyogshejal.shetmitra

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
