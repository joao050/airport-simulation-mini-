package com.airport.simulation.output

import com.airport.simulation.domain.FlightSnapshot
import com.airport.simulation.domain.FlightStatus
import com.airport.simulation.domain.SimulationEvent
import com.airport.simulation.domain.SimulationResult
import com.airport.simulation.domain.TickSnapshot

class ConsoleTimelineRenderer : SimulationRenderer {
    override fun render(result: SimulationResult): String = buildString {
        appendLine("=== Airport Simulation Mini ===")
        appendLine(
            "Pista: ${result.config.runwayName} | " +
                "Portoes (${result.config.gateCount}): " +
                "${result.config.gateNames.joinToString(", ")} | " +
                "Voos: ${result.flights.size} voos"
        )
        if (result.ticks.isEmpty()) {
            appendLine("Nenhum voo programado (duracao total: 0 min).")
        } else {
            val eventsByMinute = result.events.groupBy { it.minute }
            for (tick in result.ticks) {
                appendTick(result, tick, eventsByMinute[tick.minute].orEmpty())
            }
            appendSummary(result)
        }
    }

    private fun StringBuilder.appendTick(
        result: SimulationResult,
        tick: TickSnapshot,
        tickEvents: List<SimulationEvent>,
    ) {
        val minuteTag = tick.minute.toString().padStart(2, '0')
        val flightsById = tick.flights.associateBy { it.flightId }
        val runwaySummary = formatRunway(result.config.runwayName, tick, flightsById)
        val gatesSummary = formatGates(result.config.gateNames, tick, flightsById)

        appendLine()
        appendLine("[T+$minuteTag] $runwaySummary")
        appendLine("  Portoes -> $gatesSummary")
        appendLine(
            "  Filas   -> Orbita: ${formatQueue(tick.waitingToLand)} | " +
                "Decolagem: ${formatQueue(tick.waitingToTakeoff)}"
        )
        for (event in tickEvents) {
            appendLine("  * ${formatEvent(event)}")
        }
    }

    private fun formatRunway(
        runwayName: String,
        tick: TickSnapshot,
        flightsById: Map<String, FlightSnapshot>,
    ): String {
        val occupantId = tick.runwayOccupants.firstOrNull() ?: return "$runwayName: LIVRE"
        val status = flightsById[occupantId]?.status
        return "$runwayName: $occupantId ($status)"
    }

    private fun formatGates(
        gateNames: List<String>,
        tick: TickSnapshot,
        flightsById: Map<String, FlightSnapshot>,
    ): String =
        gateNames.joinToString(" | ") { gate ->
            val flightId = tick.gateAssignments[gate]
            if (flightId == null) {
                "$gate: LIVRE"
            } else {
                val snapshot = flightsById.getValue(flightId)
                if (snapshot.remainingStageMinutes > 0) {
                    "$gate: $flightId (${snapshot.status}, ${snapshot.remainingStageMinutes}m)"
                } else {
                    "$gate: $flightId (${snapshot.status})"
                }
            }
        }

    private fun formatQueue(flightIds: List<String>): String = "[${flightIds.joinToString(", ")}]"

    private fun formatEvent(event: SimulationEvent): String {
        val metadata =
            listOfNotNull(
                event.runwayName?.let { "pista=$it" },
                event.gateName?.let { "portao=$it" },
            )
        val suffix = if (metadata.isEmpty()) "" else " (${metadata.joinToString(", ")})"
        return "${event.type}: ${event.flightId}$suffix"
    }

    private fun StringBuilder.appendSummary(result: SimulationResult) {
        val completedFlights =
            result.ticks.lastOrNull()?.flights?.count { it.status == FlightStatus.COMPLETED } ?: 0
        val runwayCollisions = result.ticks.count { it.runwayOccupants.size > 1 }

        appendLine()
        appendLine("=== Resumo Final ===")
        appendLine("Duracao total: ${result.totalMinutes} min")
        appendLine("Voos concluidos: $completedFlights/${result.flights.size}")
        appendLine("Colisoes na pista: $runwayCollisions")
    }
}
