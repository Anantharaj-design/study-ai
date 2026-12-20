package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EduMitraDao {
    @Query("SELECT * FROM offline_lessons ORDER BY downloadedAtMillis DESC")
    fun observeOfflineLessons(): Flow<List<OfflineLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineLesson(lesson: OfflineLessonEntity)

    @Query("UPDATE offline_lessons SET completed = :completed WHERE lessonId = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, completed: Boolean)

    @Query("DELETE FROM offline_lessons WHERE lessonId = :lessonId")
    suspend fun deleteOfflineLesson(lessonId: String)

    @Query("SELECT * FROM cached_progress WHERE studentId = :studentId ORDER BY recordedAtMillis DESC")
    fun observeCachedProgress(studentId: String): Flow<List<CachedProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedProgress(entry: CachedProgressEntity)

    @Query("DELETE FROM cached_progress WHERE studentId = :studentId")
    suspend fun clearStudentCache(studentId: String)

    @Query("DELETE FROM offline_lessons")
    suspend fun clearAllLessons()
}
