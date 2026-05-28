package com.example.tripsense.model

data class Outage(
    val id: String = "",
    val locationId: String = "",
    val locationName: String = "",
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val description: String = ""
)