package com.airport.simulation.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class DomainModelInvariantsTest {
    @Test
    fun `AirportConfig exposes deterministic gate names and rejects invalid parameters`() {
        val defaultConfig = AirportConfig()
        assertEquals("Pista 09L", defaultConfig.runwayName)
        assertEquals(3, defaultConfig.gateCount)
        assertEquals(1_000, defaultConfig.maxTicks)
        assertEquals(listOf("G1", "G2", "G3"), defaultConfig.gateNames)

        assertThrows<IllegalArgumentException> { AirportConfig(runwayName = "   ") }
        assertThrows<IllegalArgumentException> { AirportConfig(gateCount = 0) }
        assertThrows<IllegalArgumentException> { AirportConfig(maxTicks = 0) }
    }

    @Test
    fun `FlightPlan accepts valid schedules and rejects blank id or non-positive durations`() {
        val plan =
            FlightPlan(
                flightId = "LA3001",
                arrivalMinute = 1,
                deboardingMinutes = 2,
                boardingMinutes = 3,
            )
        assertEquals("LA3001", plan.flightId)
        assertEquals(1, plan.arrivalMinute)
        assertEquals(2, plan.deboardingMinutes)
        assertEquals(3, plan.boardingMinutes)

        assertThrows<IllegalArgumentException> {
            FlightPlan(
                flightId = " ",
                arrivalMinute = 1,
                deboardingMinutes = 2,
                boardingMinutes = 2,
            )
        }
        assertThrows<IllegalArgumentException> {
            FlightPlan(
                flightId = "LA3001",
                arrivalMinute = 0,
                deboardingMinutes = 2,
                boardingMinutes = 2,
            )
        }
        assertThrows<IllegalArgumentException> {
            FlightPlan(
                flightId = "LA3001",
                arrivalMinute = 1,
                deboardingMinutes = 0,
                boardingMinutes = 2,
            )
        }
        assertThrows<IllegalArgumentException> {
            FlightPlan(
                flightId = "LA3001",
                arrivalMinute = 1,
                deboardingMinutes = 2,
                boardingMinutes = -1,
            )
        }
    }

    @Test
    fun `SimulationEvent enforces positive minute, flight id, and contextual runway or gate`() {
        val landing =
            SimulationEvent(
                minute = 1,
                type = EventType.LANDING_STARTED,
                flightId = "LA3001",
                gateName = "G1",
                runwayName = "Pista 09L",
            )
        assertEquals(EventType.LANDING_STARTED, landing.type)
        assertEquals("G1", landing.gateName)
        assertEquals("Pista 09L", landing.runwayName)

        assertThrows<IllegalArgumentException> {
            SimulationEvent(minute = 0, type = EventType.ARRIVED_IN_ORBIT, flightId = "LA3001")
        }
        assertThrows<IllegalArgumentException> {
            SimulationEvent(minute = 1, type = EventType.ARRIVED_IN_ORBIT, flightId = " ")
        }
        assertThrows<IllegalArgumentException> {
            SimulationEvent(
                minute = 1,
                type = EventType.LANDING_STARTED,
                flightId = "LA3001",
                gateName = "G1",
                runwayName = null,
            )
        }
        assertThrows<IllegalArgumentException> {
            SimulationEvent(
                minute = 1,
                type = EventType.LANDING_STARTED,
                flightId = "LA3001",
                gateName = null,
                runwayName = "Pista 09L",
            )
        }
        assertThrows<IllegalArgumentException> {
            SimulationEvent(minute = 2, type = EventType.BOARDING_STARTED, flightId = "LA3001")
        }
        assertThrows<IllegalArgumentException> {
            SimulationEvent(minute = 5, type = EventType.TAKEOFF_STARTED, flightId = "LA3001")
        }
    }

    @Test
    fun `TickSnapshot enforces R1 runway exclusivity and unique gate assignments`() {
        val validTick =
            TickSnapshot(
                minute = 1,
                runwayOccupants = listOf("LA3001"),
                gateAssignments = mapOf("G1" to "LA3001"),
                waitingToLand = listOf("G31002"),
                waitingToTakeoff = emptyList(),
                flights =
                    listOf(
                        FlightSnapshot(
                            flightId = "LA3001",
                            status = FlightStatus.LANDING,
                            assignedGate = "G1",
                        ),
                        FlightSnapshot(flightId = "G31002", status = FlightStatus.WAITING_TO_LAND),
                    ),
            )
        assertEquals(1, validTick.occupiedGates)

        assertThrows<IllegalArgumentException> { validTick.copy(minute = 0) }
        assertThrows<IllegalArgumentException> {
            validTick.copy(runwayOccupants = listOf("LA3001", "G31002"))
        }
        assertThrows<IllegalArgumentException> {
            validTick.copy(gateAssignments = mapOf("G1" to "LA3001", "G2" to "LA3001"))
        }
        assertThrows<IllegalArgumentException> {
            FlightSnapshot(
                flightId = "LA3001",
                status = FlightStatus.DEBOARDING,
                assignedGate = "G1",
                remainingStageMinutes = -1,
            )
        }
    }

    @Test
    fun `SimulationResult enforces unique flights, sequential ticks, and references`() {
        val validResult = sampleSimulationResult()
        val flightA = validResult.flights.first()
        val tick1 = validResult.ticks.first()
        assertEquals(1, validResult.totalMinutes)

        assertThrows<IllegalArgumentException> {
            validResult.copy(flights = listOf(flightA, flightA.copy(arrivalMinute = 2)))
        }
        assertThrows<IllegalArgumentException> {
            validResult.copy(ticks = listOf(tick1.copy(minute = 2)))
        }
        assertThrows<IllegalArgumentException> {
            val overflowTick =
                tick1.copy(gateAssignments = mapOf("G1" to "LA3001", "G2" to "G31002"))
            validResult.copy(ticks = listOf(overflowTick))
        }
        assertThrows<IllegalArgumentException> {
            val orphanEvent = SimulationEvent(1, EventType.ARRIVED_IN_ORBIT, flightId = "AD9999")
            validResult.copy(events = listOf(orphanEvent))
        }
    }

    private fun sampleSimulationResult(): SimulationResult {
        val singleGateConfig = AirportConfig(runwayName = "Pista 09L", gateCount = 1, maxTicks = 50)
        val flightA =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val flightB =
            FlightPlan("G31002", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val tick1 =
            TickSnapshot(
                minute = 1,
                runwayOccupants = listOf("LA3001"),
                gateAssignments = mapOf("G1" to "LA3001"),
                waitingToLand = listOf("G31002"),
                waitingToTakeoff = emptyList(),
                flights =
                    listOf(
                        FlightSnapshot("LA3001", FlightStatus.LANDING, assignedGate = "G1"),
                        FlightSnapshot("G31002", FlightStatus.WAITING_TO_LAND),
                    ),
            )
        val event1 =
            SimulationEvent(
                minute = 1,
                type = EventType.LANDING_STARTED,
                flightId = "LA3001",
                gateName = "G1",
                runwayName = "Pista 09L",
            )
        return SimulationResult(
            config = singleGateConfig,
            flights = listOf(flightA, flightB),
            ticks = listOf(tick1),
            events = listOf(event1),
        )
    }
}
