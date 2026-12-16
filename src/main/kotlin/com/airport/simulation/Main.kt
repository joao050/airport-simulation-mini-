package com.airport.simulation

import com.airport.simulation.domain.AirportConfig
import com.airport.simulation.domain.AirportSimulator
import com.airport.simulation.output.ConsoleTimelineRenderer
import com.airport.simulation.output.JsonReportExporter
import java.nio.file.Path

fun main() {
    val simulator = AirportSimulator()
    val consoleRenderer = ConsoleTimelineRenderer()
    val jsonExporter = JsonReportExporter()
    val result =
        simulator.run(config = AirportConfig(), flights = AirportSimulator.defaultFlights())
    print(consoleRenderer.render(result))
    val reportPath = jsonExporter.exportWebBundle(result, Path.of("web", "data"))
    println("\nRelatorio JSON exportado em: $reportPath")
}
