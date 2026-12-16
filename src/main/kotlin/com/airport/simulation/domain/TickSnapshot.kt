package com.airport.simulation.domain

enum class FlightStatus {
    SCHEDULED,
    WAITING_TO_LAND,
    LANDING,
    DEBOARDING,
    BOARDING,
    WAITING_TO_TAKEOFF,
    TAKING_OFF,
    COMPLETED,
}

data class FlightSnapshot(
    val flightId: String,
    val status: FlightStatus,
    val assignedGate: String? = null,
    val remainingStageMinutes: Int = 0,
) {
    init {
        require(flightId.isNotBlank()) { "flightId must not be blank." }
        require(assignedGate == null || assignedGate.isNotBlank()) {
            "assignedGate must not be blank."
        }
        require(remainingStageMinutes >= 0) { "remainingStageMinutes must be non-negative." }
    }
}

data class TickSnapshot(
    val minute: Int,
    val runwayOccupants: List<String>,
    val gateAssignments: Map<String, String>,
    val waitingToLand: List<String>,
    val waitingToTakeoff: List<String>,
    val flights: List<FlightSnapshot>,
) {
    init {
        require(minute >= 1) { "minute must be at least 1." }
        validateRunway()
        validateGateAssignments()
        validateDistinctFlightIds(waitingToLand, "waitingToLand")
        validateDistinctFlightIds(waitingToTakeoff, "waitingToTakeoff")
        val snapshotIds = flights.map { it.flightId }
        require(snapshotIds.toSet().size == snapshotIds.size) {
            "flights must not contain duplicate flightId entries."
        }
    }

    val occupiedGates: Int
        get() = gateAssignments.size

    private fun validateRunway() {
        require(runwayOccupants.size <= 1) {
            "R1 violation: runway cannot have more than 1 occupant in a single minute."
        }
        require(runwayOccupants.all { it.isNotBlank() }) {
            "runwayOccupants must not contain blank flight IDs."
        }
    }

    private fun validateGateAssignments() {
        require(gateAssignments.keys.all { it.isNotBlank() }) {
            "gateAssignments keys must not be blank."
        }
        require(gateAssignments.values.all { it.isNotBlank() }) {
            "gateAssignments values must not be blank."
        }
        require(gateAssignments.values.toSet().size == gateAssignments.size) {
            "R3 violation: a flight cannot occupy multiple gates simultaneously."
        }
    }

    private fun validateDistinctFlightIds(ids: List<String>, label: String) {
        require(ids.all { it.isNotBlank() }) { "$label must not contain blank flight IDs." }
        require(ids.toSet().size == ids.size) { "$label must not contain duplicate flight IDs." }
    }
}
