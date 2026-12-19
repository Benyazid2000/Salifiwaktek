package com.example.data.model

data class MorningDhikr(
    val id: String,
    val title: String,
    val arabicText: String,
    val repetitions: Int,
    val currentCount: Int = 0,
    val reward: String = "",
    val reference: String = ""
) {
    val isCompleted: Boolean
        get() = currentCount >= repetitions
}
