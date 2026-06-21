package com.app.wealthdigest.data.models

data class Synthesis(
    val clientSummary: String,
    val managerNotes: String = "",
    val releasedAt: Long = System.currentTimeMillis(),
    val interests: List<Interest> = emptyList(),
)
