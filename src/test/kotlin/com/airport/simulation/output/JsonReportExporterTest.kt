package com.airport.simulation.output

import com.airport.simulation.domain.AirportConfig
import com.airport.simulation.domain.AirportSimulator
import com.airport.simulation.domain.FlightPlan
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class JsonReportExporterTest {
    private val exporter = JsonReportExporter()

    @Test
    fun `render outputs valid JSON structure with escaped strings for empty simulation`() {
        val result =
            AirportSimulator()
                .run(
                    config = AirportConfig(runwayName = "Pista \"09L\"", gateCount = 2),
                    flights = emptyList(),
                )

        val json = exporter.render(result)

        val expected =
            """
            {
              "config": {
                "runwayName": "Pista \"09L\"",
                "gateCount": 2,
                "gateNames": ["G1", "G2"],
                "maxTicks": 1000
              },
              "summary": {
                "totalMinutes": 0,
                "totalFlights": 0,
                "completedFlights": 0,
                "runwayCollisions": 0
              },
              "flights": [],
              "ticks": [],
              "events": []
            }
            """
                .trimIndent()

        assertEquals(expected, json)
    }

    @Test
    fun `render serializes flights, ticks, events, and summary for active simulation`() {
        val result =
            AirportSimulator()
                .run(
                    config = AirportConfig(runwayName = "Pista 09L", gateCount = 2),
                    flights =
                        listOf(
                            FlightPlan(
                                flightId = "LA3001",
                                arrivalMinute = 1,
                                deboardingMinutes = 1,
                                boardingMinutes = 1,
                            )
                        ),
                )

        val json = exporter.render(result)

        assertTrue(json.contains("\"flightId\": \"LA3001\""))
        assertTrue(json.contains("\"arrivalMinute\": 1"))
        assertTrue(json.contains("\"deboardingMinutes\": 1"))
        assertTrue(json.contains("\"boardingMinutes\": 1"))
        assertTrue(json.contains("\"totalMinutes\": 5"))
        assertTrue(json.contains("\"completedFlights\": 1"))
        assertTrue(json.contains("\"runwayOccupants\": [\"LA3001\"]"))
        assertTrue(json.contains("\"gateAssignments\": {\"G1\": \"LA3001\"}"))
        assertTrue(json.contains("\"status\": \"DEBOARDING\""))
        assertTrue(json.contains("\"assignedGate\": \"G1\""))
        assertTrue(json.contains("\"remainingStageMinutes\": 1"))
        assertTrue(json.contains("\"type\": \"LANDING_STARTED\""))
        assertTrue(json.contains("\"runwayName\": \"Pista 09L\""))
        assertTrue(json.contains("\"gateName\": null"))
    }

    @Test
    fun `exportWebBundle writes JSON report and file-friendly JS wrapper`(@TempDir tempDir: Path) {
        val result =
            AirportSimulator()
                .run(config = AirportConfig(), flights = AirportSimulator.defaultFlights())
        val nestedDir = tempDir.resolve("web/data")

        val jsonPath = exporter.exportWebBundle(result, nestedDir)
        val jsPath = nestedDir.resolve(JsonReportExporter.DEFAULT_JS_FILE)

        assertTrue(Files.exists(jsonPath))
        assertTrue(Files.exists(jsPath))

        val expectedJson = exporter.render(result)
        assertEquals(expectedJson + "\n", Files.readString(jsonPath))
        assertEquals(
            "window.AIRPORT_SIMULATION_REPORT = $expectedJson;\n",
            Files.readString(jsPath),
        )
    }
}
