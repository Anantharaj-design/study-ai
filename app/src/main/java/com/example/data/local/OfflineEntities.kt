package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_lessons")
data class OfflineLessonEntity(
    @PrimaryKey val lessonId: String,
    val gradeBand: String,
    val subject: String,
    val title: String,
    val summary: String,
    val explanation: String,
    val realWorldExample: String,
    val revisionNotes: String,
    val completed: Boolean = false,
    val downloadedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_progress")
data class CachedProgressEntity(
    @PrimaryKey val cacheKey: String,
    val studentId: String,
    val recordType: String,
    val subject: String,
    val topic: String,
    val score: Int,
    val maxScore: Int,
    val syncedToCloud: Boolean = false,
    val recordedAtMillis: Long = System.currentTimeMillis()
)
