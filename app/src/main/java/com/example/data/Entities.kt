package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consultations")
data class LegalConsultation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String,
    val answer: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_templates")
data class SavedTemplate(
    @PrimaryKey val templateKey: String, // e.g. "contract_sale_apartment"
    val title: String,
    val category: String, // "عقود", "مذكرات", "دعاوى"
    val content: String,
    val isCustomized: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
