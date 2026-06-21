package com.app.wealthdigest.data.models

enum class Interest(val label: String, val description: String) {
    TRADING("Trading", "Equities, indices & derivatives"),
    CRYPTO("Crypto", "Digital assets & blockchain"),
    REAL_ESTATE("Real Estate", "Direct & listed property"),
    TRAVEL("Travel", "Luxury & experiential"),
    SUSTAINABILITY("Sustainability", "ESG & green finance"),
    TECHNOLOGY("Technology", "Innovation & growth equities"),
    ART("Art & Collectibles", "Alternative & passion assets"),
    PHILANTHROPY("Philanthropy", "Impact & legacy giving"),
}
