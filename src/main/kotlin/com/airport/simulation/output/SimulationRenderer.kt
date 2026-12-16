package com.airport.simulation.output

import com.airport.simulation.domain.SimulationResult

fun interface SimulationRenderer {
    fun render(result: SimulationResult): String
}
