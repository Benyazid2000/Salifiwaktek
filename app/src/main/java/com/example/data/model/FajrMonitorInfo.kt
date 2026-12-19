package com.example.data.model

data class FajrMonitorInfo(
    val fajrTimeFormatted: String, // e.g. "05:46"
    val remainingFormatted: String, // e.g. "04:32:15"
    val remainingMillis: Long,
    val isTomorrow: Boolean,
    val imsakTimeFormatted: String, // 15 mins before Fajr for Suhoor / Imsak
    val isAlarmActive: Boolean = true
)
