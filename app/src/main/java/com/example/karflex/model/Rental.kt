package com.example.karflex.model

data class Rental(
    val rentalId: Int = 0,
    val vehicleId: Int,
    val userId: Int,
    val duration: Int,
    val startDate: String,
    val status: String
)
