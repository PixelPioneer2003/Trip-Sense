package com.example.tripsense.model

data class Location(
    val id: String = "",
    val name: String = ""
) {
    override fun toString(): String = name
}