package com.airport.simulation.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AirportSimulatorTest {
    private val simulator = AirportSimulator()

    @Test
    fun `run handles empty schedule, rejects duplicate IDs, and enforces maxTicks`() {
        val emptyResult = simulator.run(flights = emptyList())
        assertEquals(0, emptyResult.totalMinutes)
        assertTrue(emptyResult.ticks.isEmpty())
        assertTrue(emptyResult.events.isEmpty())

        val flightA =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val duplicateA =
            FlightPlan("LA3001", arrivalMinute = 2, deboardingMinutes = 1, boardingMinutes = 1)
        assertThrows<IllegalArgumentException> {
            simulator.run(flights = listOf(flightA, duplicateA))
        }

        val tightConfig = AirportConfig(maxTicks = 2)
        assertThrows<IllegalStateException> {
            simulator.run(config = tightConfig, flights = listOf(flightA))
        }
    }

    @Test
    fun `run completes single flight respecting exact R4 deboarding and boarding durations`() {
        val flight =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 2, boardingMinutes = 3)
        val result = simulator.run(flights = listOf(flight))

        assertEquals(8, result.totalMinutes)
        assertEquals(
            listOf(
                FlightStatus.LANDING,
                FlightStatus.DEBOARDING,
                FlightStatus.DEBOARDING,
                FlightStatus.BOARDING,
                FlightStatus.BOARDING,
                FlightStatus.BOARDING,
                FlightStatus.TAKING_OFF,
                FlightStatus.COMPLETED,
            ),
            result.ticks.map { it.flights.single().status },
        )
        assertEquals(mapOf("G1" to "LA3001"), result.ticks[0].gateAssignments)
        assertEquals(emptyMap<String, String>(), result.ticks[6].gateAssignments)
        assertEquals(
            listOf(
                EventType.ARRIVED_IN_ORBIT,
                EventType.LANDING_STARTED,
                EventType.DEBOARDING_STARTED,
                EventType.BOARDING_STARTED,
                EventType.READY_FOR_TAKEOFF,
                EventType.TAKEOFF_STARTED,
                EventType.FLIGHT_COMPLETED,
            ),
            result.events.map { it.type },
        )
    }

    @Test
    fun `run enforces R1 runway exclusivity on simultaneous arrivals and takeoffs`() {
        val flight1 =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 2, boardingMinutes = 1)
        val flight2 =
            FlightPlan("G31002", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)

        val result = simulator.run(flights = listOf(flight1, flight2))

        assertEquals(7, result.totalMinutes)
        assertTrue(result.ticks.all { it.runwayOccupants.size <= 1 })
        assertEquals(listOf("LA3001"), result.ticks[0].runwayOccupants)
        assertEquals(listOf("G31002"), result.ticks[0].waitingToLand)
        assertEquals(listOf("G31002"), result.ticks[1].runwayOccupants)
        assertEquals(mapOf("G1" to "LA3001", "G2" to "G31002"), result.ticks[1].gateAssignments)
        assertEquals(listOf("LA3001"), result.ticks[4].runwayOccupants)
        assertEquals(listOf("G31002"), result.ticks[4].waitingToTakeoff)
        assertEquals(listOf("G31002"), result.ticks[5].runwayOccupants)
    }

    @Test
    fun `run prioritizes R2 landing over takeoff when a gate is available`() {
        val departing =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val arriving =
            FlightPlan("AD4003", arrivalMinute = 4, deboardingMinutes = 1, boardingMinutes = 1)

        val result =
            simulator.run(
                config = AirportConfig(gateCount = 2),
                flights = listOf(departing, arriving),
            )

        val tick4 = result.ticks[3]
        assertEquals(listOf("AD4003"), tick4.runwayOccupants)
        assertEquals(listOf("LA3001"), tick4.waitingToTakeoff)
        assertEquals(mapOf("G1" to "LA3001", "G2" to "AD4003"), tick4.gateAssignments)
        assertEquals(listOf("LA3001"), result.ticks[4].runwayOccupants)
    }

    @Test
    fun `run holds arriving flights when gates are full and resolves R3 deadlock via takeoff`() {
        val flight1 =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val flight2 =
            FlightPlan("G31002", arrivalMinute = 2, deboardingMinutes = 1, boardingMinutes = 1)

        val result =
            simulator.run(config = AirportConfig(gateCount = 1), flights = listOf(flight1, flight2))

        assertEquals(9, result.totalMinutes)
        assertTrue(result.ticks[1].runwayOccupants.isEmpty())
        assertEquals(listOf("G31002"), result.ticks[1].waitingToLand)
        assertEquals(listOf("LA3001"), result.ticks[3].runwayOccupants)
        assertTrue(result.ticks[3].gateAssignments.isEmpty())
        assertEquals(listOf("G31002"), result.ticks[4].runwayOccupants)
        assertEquals(mapOf("G1" to "G31002"), result.ticks[4].gateAssignments)
    }

    @Test
    fun `run completes standard 6-flight scenario obeying R1 through R4`() {
        val flights = AirportSimulator.defaultFlights()
        assertEquals(6, flights.size)

        val result = simulator.run(config = AirportConfig(), flights = flights)

        assertEquals(16, result.totalMinutes)
        assertTrue(result.ticks.all { it.runwayOccupants.size <= 1 })
        assertTrue(result.ticks.all { it.occupiedGates <= 3 })
        assertTrue(result.ticks.last().flights.all { it.status == FlightStatus.COMPLETED })

        for (plan in flights) {
            val states =
                result.ticks.map { tick ->
                    tick.flights.first { it.flightId == plan.flightId }.status
                }
            assertEquals(plan.deboardingMinutes, states.count { it == FlightStatus.DEBOARDING })
            assertEquals(plan.boardingMinutes, states.count { it == FlightStatus.BOARDING })
        }
    }

    @Test
    fun `run preserves FIFO takeoff precedence by landing order when input schedule is unsorted`() {
        val lateInSchedule =
            FlightPlan("G31002", arrivalMinute = 2, deboardingMinutes = 1, boardingMinutes = 1)
        val earlyInSchedule =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 2, boardingMinutes = 1)

        val result = simulator.run(flights = listOf(lateInSchedule, earlyInSchedule))

        assertEquals(listOf("G1", "G2"), result.ticks[2].gateAssignments.keys.toList())
        assertEquals(listOf("LA3001"), result.ticks[4].runwayOccupants)
        assertEquals(listOf("G31002"), result.ticks[4].waitingToTakeoff)
        assertEquals(listOf("G31002"), result.ticks[5].runwayOccupants)
    }

    @Test
    fun `run survives 8-flight simultaneous burst without R1 collision or R3 deadlock`() {
        val burstFlights =
            (1..8).map { index ->
                FlightPlan(
                    flightId = "FL0$index",
                    arrivalMinute = 1,
                    deboardingMinutes = 2,
                    boardingMinutes = 2,
                )
            }

        val result = simulator.run(config = AirportConfig(gateCount = 3), flights = burstFlights)

        assertEquals(7, result.ticks[0].waitingToLand.size)
        assertEquals(3, result.ticks[2].occupiedGates)
        assertEquals(5, result.ticks[2].waitingToLand.size)
        assertTrue(result.ticks.all { it.runwayOccupants.size <= 1 })
        assertTrue(result.ticks.all { it.occupiedGates <= 3 })
        assertTrue(result.ticks.last().flights.all { it.status == FlightStatus.COMPLETED })

        val landingOrder =
            result.events.filter { it.type == EventType.LANDING_STARTED }.map { it.flightId }
        assertEquals(burstFlights.map { it.flightId }, landingOrder)
    }

    @Test
    fun `run advances across idle gaps between waves and preserves exact R4 stage counts`() {
        val wave1 =
            FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1)
        val wave2 =
            FlightPlan("AD4002", arrivalMinute = 8, deboardingMinutes = 3, boardingMinutes = 2)
        val flights = listOf(wave1, wave2)

        val result = simulator.run(flights = flights)

        assertEquals(15, result.totalMinutes)
        assertTrue(result.ticks[5].runwayOccupants.isEmpty())
        assertEquals(0, result.ticks[5].occupiedGates)
        assertEquals(FlightStatus.SCHEDULED, result.ticks[6].flights[1].status)

        for (plan in flights) {
            val statuses =
                result.ticks.map { tick ->
                    tick.flights.first { it.flightId == plan.flightId }.status
                }
            assertEquals(1, statuses.count { it == FlightStatus.LANDING })
            assertEquals(plan.deboardingMinutes, statuses.count { it == FlightStatus.DEBOARDING })
            assertEquals(plan.boardingMinutes, statuses.count { it == FlightStatus.BOARDING })
            assertEquals(1, statuses.count { it == FlightStatus.TAKING_OFF })
        }
    }
}
