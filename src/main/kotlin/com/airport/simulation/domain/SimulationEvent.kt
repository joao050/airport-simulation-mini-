package com.airport.simulation.domain

enum class EventType {
    ARRIVED_IN_ORBIT,
    LANDING_STARTED,
    DEBOARDING_STARTED,
    BOARDING_STARTED,
    READY_FOR_TAKEOFF,
    TAKEOFF_STARTED,
    FLIGHT_COMPLETED,
}

data class SimulationEvent(
    val minute: Int,
    val type: EventType,
    val flightId: String,
    val gateName: String? = null,
    val runwayName: String? = null,
) {
    init {
        require(minute >= 1) { "minute must be at least 1." }
        require(flightId.isNotBlank()) { "flightId must not be blank." }
        require(gateName == null || gateName.isNotBlank()) { "gateName must not be blank." }
        require(runwayName == null || runwayName.isNotBlank()) { "runwayName must not be blank." }

        when (type) {
            EventType.LANDING_STARTED -> {
                require(runwayName != null) { "LANDING_STARTED requires runwayName." }
                require(gateName != null) { "LANDING_STARTED requires gateName." }
            }
            EventType.DEBOARDING_STARTED,
            EventType.BOARDING_STARTED,
            EventType.READY_FOR_TAKEOFF -> {
                require(gateName != null) { "$type requires gateName." }
            }
            EventType.TAKEOFF_STARTED -> {
                require(runwayName != null) { "TAKEOFF_STARTED requires runwayName." }
            }
            EventType.ARRIVED_IN_ORBIT,
            EventType.FLIGHT_COMPLETED -> Unit
        }
    }
}
