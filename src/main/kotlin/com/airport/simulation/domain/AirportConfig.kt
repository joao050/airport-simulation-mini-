package com.airport.simulation.domain

data class AirportConfig(
    val runwayName: String = DEFAULT_RUNWAY_NAME,
    val gateCount: Int = DEFAULT_GATE_COUNT,
    val maxTicks: Int = DEFAULT_MAX_TICKS,
) {
    init {
        require(runwayName.isNotBlank()) { "runwayName must not be blank." }
        require(gateCount >= 1) { "gateCount must be at least 1." }
        require(maxTicks >= 1) { "maxTicks must be at least 1." }
    }

    val gateNames: List<String> = (1..gateCount).map { "G$it" }

    companion object {
        const val DEFAULT_RUNWAY_NAME: String = "Pista 09L"
        const val DEFAULT_GATE_COUNT: Int = 3
        const val DEFAULT_MAX_TICKS: Int = 1_000
    }
}
