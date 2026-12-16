package com.airport.simulation

import com.airport.simulation.domain.AirportConfig
import com.airport.simulation.domain.AirportSimulator
import com.airport.simulation.output.ConsoleTimelineRenderer

fun main() {
    val simulator = AirportSimulator()
    val renderer = ConsoleTimelineRenderer()
    val result =
        simulator.run(config = AirportConfig(), flights = AirportSimulator.defaultFlights())
    print(renderer.render(result))
}
