package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MizanDao {
    // Consultations Q&A History
    @Query("SELECT * FROM consultations ORDER BY timestamp DESC")
    fun getAllConsultations(): Flow<List<LegalConsultation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: LegalConsultation)

    @Query("DELETE FROM consultations")
    suspend fun clearAllConsultations()

    // Saved Templates / Contract Drafts
    @Query("SELECT * FROM saved_templates ORDER BY lastUpdated DESC")
    fun getAllSavedTemplates(): Flow<List<SavedTemplate>>

    @Query("SELECT * FROM saved_templates WHERE templateKey = :key LIMIT 1")
    suspend fun getTemplateByKey(key: String): SavedTemplate?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTemplate(template: SavedTemplate)

    @Query("DELETE FROM saved_templates WHERE templateKey = :key")
    suspend fun deleteTemplateByKey(key: String)
}
