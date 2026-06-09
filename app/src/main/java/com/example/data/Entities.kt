package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "geospatial_reports")
data class GeospatialReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val threatLevel: String, // LOW, MEDIUM, HIGH, CRITICAL
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "field_messages")
data class FieldMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val encryptedPayload: String, // AES-CBC encrypted ciphertext in Hex
    val ivHex: String,           // AES CBC IV in Hex
    val decryptedCache: String,   // Plaintext representation (decrypted dynamically or cached locally)
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "security_assessments")
data class SecurityAssessment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val areaName: String,
    val threatProbability: Float, // 0.0f to 1.0f
    val mainRiskFactor: String,
    val assessmentOverview: String,
    val aiInsightDetails: String,
    val timestamp: Long = System.currentTimeMillis()
)
