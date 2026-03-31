package com.quickpick.app.data

data class Platform(
    val id: String,
    val name: String,
    val url: String,
    val color: Long,
    val bgColor: Long,
    val emoji: String,
)

data class ETAResult(
    val platformId: String,
    val eta: String?,       // "8 min", "34 min", null = loading
    val available: Boolean,  // false = unserviceable
)

val PLATFORMS = listOf(
    Platform(
        id = "zepto",
        name = "Zepto",
        url = "https://www.zepto.com",
        color = 0xFF8B5CF6,
        bgColor = 0xFF1A0533,
        emoji = "🟣",
    ),
    Platform(
        id = "blinkit",
        name = "Blinkit",
        url = "https://blinkit.com",
        color = 0xFFF59E0B,
        bgColor = 0xFF1A1000,
        emoji = "🟡",
    ),
    Platform(
        id = "bigbasket",
        name = "BigBasket",
        url = "https://www.bigbasket.com",
        color = 0xFF84CC16,
        bgColor = 0xFF0A1A00,
        emoji = "🟢",
    ),
)
