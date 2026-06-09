package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GeospatialReportDao {
    @Query("SELECT * FROM geospatial_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<GeospatialReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: GeospatialReport): Long

    @Query("UPDATE geospatial_reports SET isSynced = 1 WHERE id = :id")
    suspend fun markReportAsSynced(id: Int)

    @Query("UPDATE geospatial_reports SET isSynced = 1")
    suspend fun markAllReportsAsSynced()

    @Delete
    suspend fun deleteReport(report: GeospatialReport)

    @Query("DELETE FROM geospatial_reports")
    suspend fun deleteAllReports()
}

@Dao
interface FieldMessageDao {
    @Query("SELECT * FROM field_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<FieldMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: FieldMessage): Long

    @Query("UPDATE field_messages SET isSynced = 1 WHERE id = :id")
    suspend fun markMessageAsSynced(id: Int)

    @Query("UPDATE field_messages SET isSynced = 1")
    suspend fun markAllMessagesAsSynced()

    @Query("DELETE FROM field_messages")
    suspend fun deleteAllMessages()
}

@Dao
interface SecurityAssessmentDao {
    @Query("SELECT * FROM security_assessments ORDER BY timestamp DESC")
    fun getAllAssessments(): Flow<List<SecurityAssessment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: SecurityAssessment): Long

    @Query("DELETE FROM security_assessments")
    suspend fun deleteAllAssessments()
}
