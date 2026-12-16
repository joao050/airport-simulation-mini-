package com.airport.simulation.domain

data class SimulationResult(
    val config: AirportConfig,
    val flights: List<FlightPlan>,
    val ticks: List<TickSnapshot>,
    val events: List<SimulationEvent>,
) {
    init {
        val knownFlightIds = extractUniqueFlightIds()
        val validGates = config.gateNames.toSet()
        validateTicks(knownFlightIds, validGates)
        validateEvents(knownFlightIds, validGates)
    }

    val totalMinutes: Int
        get() = ticks.size

    private fun extractUniqueFlightIds(): Set<String> {
        val ids = flights.map { it.flightId }
        val uniqueIds = ids.toSet()
        require(uniqueIds.size == ids.size) { "Flight plans must have unique flightId values." }
        return uniqueIds
    }

    private fun validateTicks(knownFlightIds: Set<String>, validGates: Set<String>) {
        require(ticks.size <= config.maxTicks) {
            "Tick count (${ticks.size}) cannot exceed config.maxTicks (${config.maxTicks})."
        }
        ticks.forEachIndexed { index, tick ->
            val expectedMinute = index + 1
            require(tick.minute == expectedMinute) {
                "Ticks must be sequential from 1 (expected $expectedMinute, got ${tick.minute})."
            }
            require(tick.occupiedGates <= config.gateCount) {
                "R3 violation: occupiedGates (${tick.occupiedGates}) exceeds ${config.gateCount}."
            }
            require(validGates.containsAll(tick.gateAssignments.keys)) {
                "Tick ${tick.minute} references unknown gate names."
            }
            validateTickFlightReferences(tick, knownFlightIds, validGates)
        }
    }

    private fun validateTickFlightReferences(
        tick: TickSnapshot,
        knownFlightIds: Set<String>,
        validGates: Set<String>,
    ) {
        require(knownFlightIds.containsAll(tick.runwayOccupants)) {
            "Tick ${tick.minute} runwayOccupants references an unknown flightId."
        }
        require(knownFlightIds.containsAll(tick.gateAssignments.values)) {
            "Tick ${tick.minute} gateAssignments references an unknown flightId."
        }
        require(knownFlightIds.containsAll(tick.waitingToLand)) {
            "Tick ${tick.minute} waitingToLand references an unknown flightId."
        }
        require(knownFlightIds.containsAll(tick.waitingToTakeoff)) {
            "Tick ${tick.minute} waitingToTakeoff references an unknown flightId."
        }
        tick.flights.forEach { snapshot ->
            require(snapshot.flightId in knownFlightIds) {
                "Tick ${tick.minute} FlightSnapshot references unknown flight ${snapshot.flightId}."
            }
            require(snapshot.assignedGate == null || snapshot.assignedGate in validGates) {
                "Tick ${tick.minute} snapshot references unknown gate ${snapshot.assignedGate}."
            }
        }
    }

    private fun validateEvents(knownFlightIds: Set<String>, validGates: Set<String>) {
        require(events.zipWithNext().all { (prev, next) -> prev.minute <= next.minute }) {
            "Simulation events must be ordered chronologically."
        }
        events.forEach { event ->
            require(event.flightId in knownFlightIds) {
                "Event references unknown flightId ${event.flightId}."
            }
            require(event.minute <= ticks.size) {
                "Event minute (${event.minute}) exceeds total ticks (${ticks.size})."
            }
            require(event.gateName == null || event.gateName in validGates) {
                "Event references unknown gateName ${event.gateName}."
            }
            require(event.runwayName == null || event.runwayName == config.runwayName) {
                "Event runwayName (${event.runwayName}) does not match ${config.runwayName}."
            }
        }
    }
}
