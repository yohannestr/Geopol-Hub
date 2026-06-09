package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class IntelligenceScenario(
    val title: String,
    val likelihood: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val probability: Int, // e.g. 85 for 85%
    val timeline: String, // e.g., "Next 24-48 Hours" or "Immediate"
    val narrative: String,
    val securityImplications: List<String>,
    val riskMitigations: List<String>
)

@JsonClass(generateAdapter = true)
data class ScenarioProjectionList(
    val scenarios: List<IntelligenceScenario>
)
