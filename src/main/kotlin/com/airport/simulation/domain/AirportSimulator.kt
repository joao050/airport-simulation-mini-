package com.airport.simulation.domain

class AirportSimulator {
    private class MutableFlightState(val plan: FlightPlan) {
        var status: FlightStatus = FlightStatus.SCHEDULED
        var assignedGate: String? = null
        var remainingStageMinutes: Int = 0
        var landedAtMinute: Int = Int.MAX_VALUE
    }

    private class SimulationContext(
        val config: AirportConfig,
        val states: List<MutableFlightState>,
    ) {
        val landingQueue: ArrayDeque<MutableFlightState> = ArrayDeque()
        val takeoffQueue: ArrayDeque<MutableFlightState> = ArrayDeque()
        val ticks: MutableList<TickSnapshot> = mutableListOf()
        val events: MutableList<SimulationEvent> = mutableListOf()
    }

    fun run(config: AirportConfig = AirportConfig(), flights: List<FlightPlan>): SimulationResult {
        val ids = flights.map { it.flightId }
        require(ids.toSet().size == ids.size) { "Flight plans must have unique flightId values." }

        if (flights.isEmpty()) {
            return SimulationResult(
                config = config,
                flights = emptyList(),
                ticks = emptyList(),
                events = emptyList(),
            )
        }

        val ctx =
            SimulationContext(config = config, states = flights.map { MutableFlightState(it) })

        for (minute in 1..config.maxTicks) {
            advanceGroundOperations(minute, ctx)
            completeRunwayOperations(minute, ctx)
            registerArrivals(minute, ctx)
            allocateRunway(minute, ctx)
            ctx.ticks += buildTickSnapshot(minute, ctx)

            if (ctx.states.all { it.status == FlightStatus.COMPLETED }) {
                return SimulationResult(
                    config = config,
                    flights = flights,
                    ticks = ctx.ticks,
                    events = ctx.events,
                )
            }
        }

        error("Simulation exceeded maxTicks (${config.maxTicks}) before completing all flights.")
    }

    private fun advanceGroundOperations(minute: Int, ctx: SimulationContext) {
        for (state in ctx.states.sortedBy { it.landedAtMinute }) {
            when (state.status) {
                FlightStatus.DEBOARDING -> {
                    state.remainingStageMinutes -= 1
                    if (state.remainingStageMinutes == 0) {
                        state.status = FlightStatus.BOARDING
                        state.remainingStageMinutes = state.plan.boardingMinutes
                        ctx.events +=
                            SimulationEvent(
                                minute = minute,
                                type = EventType.BOARDING_STARTED,
                                flightId = state.plan.flightId,
                                gateName = state.assignedGate,
                            )
                    }
                }
                FlightStatus.BOARDING -> {
                    state.remainingStageMinutes -= 1
                    if (state.remainingStageMinutes == 0) {
                        state.status = FlightStatus.WAITING_TO_TAKEOFF
                        ctx.takeoffQueue.addLast(state)
                        ctx.events +=
                            SimulationEvent(
                                minute = minute,
                                type = EventType.READY_FOR_TAKEOFF,
                                flightId = state.plan.flightId,
                                gateName = state.assignedGate,
                            )
                    }
                }
                else -> Unit
            }
        }
    }

    private fun completeRunwayOperations(minute: Int, ctx: SimulationContext) {
        for (state in ctx.states) {
            when (state.status) {
                FlightStatus.LANDING -> {
                    state.status = FlightStatus.DEBOARDING
                    state.remainingStageMinutes = state.plan.deboardingMinutes
                    ctx.events +=
                        SimulationEvent(
                            minute = minute,
                            type = EventType.DEBOARDING_STARTED,
                            flightId = state.plan.flightId,
                            gateName = state.assignedGate,
                        )
                }
                FlightStatus.TAKING_OFF -> {
                    state.status = FlightStatus.COMPLETED
                    ctx.events +=
                        SimulationEvent(
                            minute = minute,
                            type = EventType.FLIGHT_COMPLETED,
                            flightId = state.plan.flightId,
                        )
                }
                else -> Unit
            }
        }
    }

    private fun registerArrivals(minute: Int, ctx: SimulationContext) {
        for (state in ctx.states) {
            if (state.status == FlightStatus.SCHEDULED && state.plan.arrivalMinute == minute) {
                state.status = FlightStatus.WAITING_TO_LAND
                ctx.landingQueue.addLast(state)
                ctx.events +=
                    SimulationEvent(
                        minute = minute,
                        type = EventType.ARRIVED_IN_ORBIT,
                        flightId = state.plan.flightId,
                    )
            }
        }
    }

    private fun allocateRunway(minute: Int, ctx: SimulationContext) {
        val occupiedGates = ctx.states.mapNotNull { it.assignedGate }.toSet()
        val nextFreeGate = ctx.config.gateNames.firstOrNull { it !in occupiedGates }

        if (ctx.landingQueue.isNotEmpty() && nextFreeGate != null) {
            val state = ctx.landingQueue.removeFirst()
            state.status = FlightStatus.LANDING
            state.assignedGate = nextFreeGate
            state.landedAtMinute = minute
            ctx.events +=
                SimulationEvent(
                    minute = minute,
                    type = EventType.LANDING_STARTED,
                    flightId = state.plan.flightId,
                    gateName = nextFreeGate,
                    runwayName = ctx.config.runwayName,
                )
        } else if (ctx.takeoffQueue.isNotEmpty()) {
            val state = ctx.takeoffQueue.removeFirst()
            state.status = FlightStatus.TAKING_OFF
            state.assignedGate = null
            ctx.events +=
                SimulationEvent(
                    minute = minute,
                    type = EventType.TAKEOFF_STARTED,
                    flightId = state.plan.flightId,
                    runwayName = ctx.config.runwayName,
                )
        }
    }

    private fun buildTickSnapshot(minute: Int, ctx: SimulationContext): TickSnapshot {
        val runwayOccupants =
            ctx.states
                .filter {
                    it.status == FlightStatus.LANDING || it.status == FlightStatus.TAKING_OFF
                }
                .map { it.plan.flightId }
        val rawGateMap =
            ctx.states
                .mapNotNull { state ->
                    state.assignedGate?.let { gate -> gate to state.plan.flightId }
                }
                .toMap()
        val gateAssignments =
            ctx.config.gateNames
                .mapNotNull { gate -> rawGateMap[gate]?.let { flightId -> gate to flightId } }
                .toMap()
        val flightSnapshots =
            ctx.states.map { state ->
                FlightSnapshot(
                    flightId = state.plan.flightId,
                    status = state.status,
                    assignedGate = state.assignedGate,
                    remainingStageMinutes = state.remainingStageMinutes,
                )
            }
        return TickSnapshot(
            minute = minute,
            runwayOccupants = runwayOccupants,
            gateAssignments = gateAssignments,
            waitingToLand = ctx.landingQueue.map { it.plan.flightId },
            waitingToTakeoff = ctx.takeoffQueue.map { it.plan.flightId },
            flights = flightSnapshots,
        )
    }

    companion object {
        fun defaultFlights(): List<FlightPlan> =
            listOf(
                FlightPlan(
                    flightId = "LA3001",
                    arrivalMinute = 1,
                    deboardingMinutes = 2,
                    boardingMinutes = 2,
                ),
                FlightPlan(
                    flightId = "G31002",
                    arrivalMinute = 1,
                    deboardingMinutes = 2,
                    boardingMinutes = 3,
                ),
                FlightPlan(
                    flightId = "AD4003",
                    arrivalMinute = 2,
                    deboardingMinutes = 2,
                    boardingMinutes = 2,
                ),
                FlightPlan(
                    flightId = "LA3004",
                    arrivalMinute = 4,
                    deboardingMinutes = 1,
                    boardingMinutes = 2,
                ),
                FlightPlan(
                    flightId = "G31005",
                    arrivalMinute = 5,
                    deboardingMinutes = 2,
                    boardingMinutes = 1,
                ),
                FlightPlan(
                    flightId = "AD4006",
                    arrivalMinute = 9,
                    deboardingMinutes = 1,
                    boardingMinutes = 2,
                ),
            )
    }
}
