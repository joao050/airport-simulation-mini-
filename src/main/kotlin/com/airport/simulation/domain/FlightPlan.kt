package com.airport.simulation.domain

data class FlightPlan(
    val flightId: String,
    val arrivalMinute: Int,
    val deboardingMinutes: Int,
    val boardingMinutes: Int,
) {
    init {
        require(flightId.isNotBlank()) { "flightId must not be blank." }
        require(arrivalMinute >= 1) { "arrivalMinute must be at least 1." }
        require(deboardingMinutes >= 1) { "deboardingMinutes must be at least 1." }
        require(boardingMinutes >= 1) { "boardingMinutes must be at least 1." }
    }
}
