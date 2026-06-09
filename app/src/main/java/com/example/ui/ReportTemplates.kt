package com.example.ui

data class ReportTemplate(
    val id: Int,
    val title: String,
    val locationName: String,
    val description: String,
    val threatLevel: String
)

object ReportTemplates {
    val templates = listOf(
        ReportTemplate(
            id = 1,
            title = "Logistics Corridor Delay Alert",
            locationName = "Addis Ababa Corridor West",
            description = "Transportation flow congestion reported adjacent to primary railway cargo terminals. Secondary off-loading routines activated.",
            threatLevel = "MEDIUM"
        ),
        ReportTemplate(
            id = 2,
            title = "Cyber Node Scanning Event",
            locationName = "Bole Cyber Zone",
            description = "Routine automated port scanning and unauthorized network enumeration flags detected near telecommunication uplink nodes.",
            threatLevel = "HIGH"
        ),
        ReportTemplate(
            id = 3,
            title = "Defense Outpost Boundary Relocation",
            locationName = "Moyale Frontier Sector",
            description = "Strategic realignment and unscheduled movement of checkpoint defenses along the western perimeter.",
            threatLevel = "LOW"
        ),
        ReportTemplate(
            id = 4,
            title = "Critical SCADA Voltage Oscillations",
            locationName = "East Water Reservoir G3",
            description = "Unexpected digital telemetry waves flagged on water channel regulation valves. Disconnecting secondary workstations.",
            threatLevel = "CRITICAL"
        )
    )
}
