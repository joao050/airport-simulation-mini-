package com.airport.simulation.output

import com.airport.simulation.domain.AirportConfig
import com.airport.simulation.domain.FlightPlan
import com.airport.simulation.domain.FlightStatus
import com.airport.simulation.domain.SimulationEvent
import com.airport.simulation.domain.SimulationResult
import com.airport.simulation.domain.TickSnapshot
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

class JsonReportExporter : SimulationRenderer {
    fun exportWebBundle(result: SimulationResult, outputDir: Path): Path {
        Files.createDirectories(outputDir)
        val json = render(result)
        val jsonPath = outputDir.resolve(DEFAULT_JSON_FILE)
        val jsPath = outputDir.resolve(DEFAULT_JS_FILE)
        Files.writeString(jsonPath, "$json\n", StandardCharsets.UTF_8)
        Files.writeString(
            jsPath,
            "window.AIRPORT_SIMULATION_REPORT = $json;\n",
            StandardCharsets.UTF_8,
        )
        return jsonPath
    }

    override fun render(result: SimulationResult): String = buildString {
        appendLine("{")
        appendConfig(result.config)
        appendSummary(result)
        appendFlights(result.flights)
        appendTicks(result.ticks)
        appendEvents(result.events)
        append("}")
    }

    private fun StringBuilder.appendConfig(config: AirportConfig) {
        appendLine("  \"config\": {")
        appendLine("    \"runwayName\": ${quote(config.runwayName)},")
        appendLine("    \"gateCount\": ${config.gateCount},")
        appendLine("    \"gateNames\": ${formatStringList(config.gateNames)},")
        appendLine("    \"maxTicks\": ${config.maxTicks}")
        appendLine("  },")
    }

    private fun StringBuilder.appendSummary(result: SimulationResult) {
        val completed =
            result.ticks.lastOrNull()?.flights?.count { it.status == FlightStatus.COMPLETED } ?: 0
        val collisions = result.ticks.count { it.runwayOccupants.size > 1 }
        appendLine("  \"summary\": {")
        appendLine("    \"totalMinutes\": ${result.totalMinutes},")
        appendLine("    \"totalFlights\": ${result.flights.size},")
        appendLine("    \"completedFlights\": $completed,")
        appendLine("    \"runwayCollisions\": $collisions")
        appendLine("  },")
    }

    private fun StringBuilder.appendFlights(flights: List<FlightPlan>) {
        if (flights.isEmpty()) {
            appendLine("  \"flights\": [],")
            return
        }
        appendLine("  \"flights\": [")
        flights.forEachIndexed { index, flight ->
            val comma = if (index < flights.lastIndex) "," else ""
            appendLine("    {")
            appendLine("      \"flightId\": ${quote(flight.flightId)},")
            appendLine("      \"arrivalMinute\": ${flight.arrivalMinute},")
            appendLine("      \"deboardingMinutes\": ${flight.deboardingMinutes},")
            appendLine("      \"boardingMinutes\": ${flight.boardingMinutes}")
            appendLine("    }$comma")
        }
        appendLine("  ],")
    }

    private fun StringBuilder.appendTicks(ticks: List<TickSnapshot>) {
        if (ticks.isEmpty()) {
            appendLine("  \"ticks\": [],")
            return
        }
        appendLine("  \"ticks\": [")
        ticks.forEachIndexed { index, tick ->
            val comma = if (index < ticks.lastIndex) "," else ""
            appendTick(tick, comma)
        }
        appendLine("  ],")
    }

    private fun StringBuilder.appendTick(tick: TickSnapshot, trailingComma: String) {
        val gateEntries =
            tick.gateAssignments.entries.joinToString(
                prefix = "{",
                postfix = "}",
                separator = ", ",
            ) { (k, v) ->
                "${quote(k)}: ${quote(v)}"
            }
        appendLine("    {")
        appendLine("      \"minute\": ${tick.minute},")
        appendLine("      \"runwayOccupants\": ${formatStringList(tick.runwayOccupants)},")
        appendLine("      \"gateAssignments\": $gateEntries,")
        appendLine("      \"waitingToLand\": ${formatStringList(tick.waitingToLand)},")
        appendLine("      \"waitingToTakeoff\": ${formatStringList(tick.waitingToTakeoff)},")
        appendLine("      \"flights\": [")
        tick.flights.forEachIndexed { index, flight ->
            val comma = if (index < tick.flights.lastIndex) "," else ""
            val gate = flight.assignedGate?.let(::quote) ?: "null"
            appendLine(
                "        {\"flightId\": ${quote(flight.flightId)}, " +
                    "\"status\": ${quote(flight.status.name)}, " +
                    "\"assignedGate\": $gate, " +
                    "\"remainingStageMinutes\": ${flight.remainingStageMinutes}}$comma"
            )
        }
        appendLine("      ]")
        appendLine("    }$trailingComma")
    }

    private fun StringBuilder.appendEvents(events: List<SimulationEvent>) {
        if (events.isEmpty()) {
            appendLine("  \"events\": []")
            return
        }
        appendLine("  \"events\": [")
        events.forEachIndexed { index, event ->
            val comma = if (index < events.lastIndex) "," else ""
            val gate = event.gateName?.let(::quote) ?: "null"
            val runway = event.runwayName?.let(::quote) ?: "null"
            appendLine(
                "    {\"minute\": ${event.minute}, " +
                    "\"type\": ${quote(event.type.name)}, " +
                    "\"flightId\": ${quote(event.flightId)}, " +
                    "\"gateName\": $gate, " +
                    "\"runwayName\": $runway}$comma"
            )
        }
        appendLine("  ]")
    }

    private fun formatStringList(items: List<String>): String =
        items.joinToString(prefix = "[", postfix = "]", separator = ", ") { quote(it) }

    private fun quote(value: String): String = buildString {
        append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
        append('"')
    }

    companion object {
        const val DEFAULT_JSON_FILE: String = "simulation-report.json"
        const val DEFAULT_JS_FILE: String = "simulation-report.js"
    }
}
