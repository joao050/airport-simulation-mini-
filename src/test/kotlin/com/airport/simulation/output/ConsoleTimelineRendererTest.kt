package com.airport.simulation.output

import com.airport.simulation.domain.AirportConfig
import com.airport.simulation.domain.AirportSimulator
import com.airport.simulation.domain.FlightPlan
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ConsoleTimelineRendererTest {
    private val simulator = AirportSimulator()
    private val renderer: SimulationRenderer = ConsoleTimelineRenderer()

    @Test
    fun `render includes airport header and handles empty simulation deterministically`() {
        val result = simulator.run(flights = emptyList())

        val output = renderer.render(result)
        assertEquals(output, renderer.render(result))
        assertTrue(output.contains("Pista 09L"))
        assertTrue(output.contains("G1, G2, G3"))
        assertTrue(output.contains("0 voos"))
        assertTrue(output.contains("0 min"))
    }

    @Test
    fun `render formats ticks, runway state, gate progress, waiting queues, and events`() {
        val flights =
            listOf(
                FlightPlan("LA3001", arrivalMinute = 1, deboardingMinutes = 2, boardingMinutes = 1),
                FlightPlan("G31002", arrivalMinute = 1, deboardingMinutes = 1, boardingMinutes = 1),
            )
        val result = simulator.run(config = AirportConfig(gateCount = 2), flights = flights)

        val output = renderer.render(result)
        assertTrue(output.contains("[T+01]"))
        assertTrue(output.contains("[T+07]"))
        assertTrue(output.contains("Pista 09L: LA3001 (LANDING)"))
        assertTrue(output.contains("Pista 09L: LIVRE"))
        assertTrue(output.contains("G1: LA3001 (DEBOARDING, 2m)"))
        assertTrue(output.contains("G1: LA3001 (BOARDING, 1m)"))
        assertTrue(output.contains("Orbita: [G31002]"))
        assertTrue(output.contains("Decolagem: [G31002]"))
        assertTrue(output.contains("LANDING_STARTED"))
        assertTrue(output.contains("FLIGHT_COMPLETED"))
    }

    @Test
    fun `render appends final summary for standard 6-flight scenario`() {
        val flights = AirportSimulator.defaultFlights()
        val result = simulator.run(config = AirportConfig(), flights = flights)

        val output = renderer.render(result)
        assertTrue(output.contains("=== Resumo Final ==="))
        assertTrue(output.contains("Duracao total: 16 min"))
        assertTrue(output.contains("Voos concluidos: 6/6"))
        assertTrue(output.contains("Colisoes na pista: 0"))
        for (plan in flights) {
            assertTrue(output.contains(plan.flightId))
        }
    }
}
