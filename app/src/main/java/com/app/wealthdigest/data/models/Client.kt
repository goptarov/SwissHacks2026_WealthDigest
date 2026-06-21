package com.app.wealthdigest.data.models

data class Client(
    val id: String,
    val name: String,
    val avatarUrl: String = "",
    val interests: List<Interest> = emptyList(),
    val recentChanges: List<Interest> = emptyList() // interests changed in the last 7 days
)
