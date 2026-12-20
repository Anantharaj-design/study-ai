package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.ConsentMethod
import com.example.model.LearningRecord
import com.example.model.MasteryLevel
import com.example.model.ParentAccount
import com.example.model.StudentProfile
import com.example.model.TutorMessageRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Parent must be signed in with Google before accessing Firestore.")
    }

    fun observeParentAccount(userId: String): Flow<ParentAccount?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val docRef = db.collection("users").document(userId).collection("private").document("account")
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(ParentAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, docRef.path, userId)
                    throw error
                }
        )
    }

    fun observeStudents(userId: String): Flow<List<StudentProfile>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/students"
        emitAll(
            db.collection("users").document(userId).collection("students")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeLearningRecords(userId: String): Flow<List<LearningRecord>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/learning_records"
        emitAll(
            db.collection("users").document(userId).collection("learning_records")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LearningRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTutorMessages(userId: String): Flow<List<TutorMessageRecord>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/tutor_messages"
        emitAll(
            db.collection("users").document(userId).collection("tutor_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(80)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TutorMessageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun handleFlowError(error: Throwable, operationType: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun saveOrUpdateParentConsent(
        parentName: String,
        parentEmail: String,
        pinCode: String,
        dailyLimitMinutes: Long,
        micEnabled: Boolean,
        cameraEnabled: Boolean,
        voicePlaybackEnabled: Boolean,
        floatingAssistantEnabled: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated/private/account"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("private").document("account")
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            val pinHash = if (pinCode.isNotBlank()) hashPin(pinCode) else existingSnap.getString("parentPinHash").orEmpty()
            val nowMillis = System.currentTimeMillis()
            if (!existingSnap.exists()) {
                val account = ParentAccount(
                    userId = uid,
                    parentName = parentName.trim().take(80).ifBlank { "Parent" },
                    parentEmail = parentEmail.trim().take(120),
                    consentGranted = true,
                    consentMethod = ConsentMethod.GOOGLE_ACCOUNT_VERIFICATION.name,
                    consentTimestampMillis = nowMillis,
                    dailyLearningLimitMinutes = dailyLimitMinutes.coerceIn(15L, 240L),
                    micEnabled = micEnabled,
                    cameraEnabled = cameraEnabled,
                    voicePlaybackEnabled = voicePlaybackEnabled,
                    floatingAssistantEnabled = floatingAssistantEnabled,
                    demoModeAcknowledged = true,
                    parentPinHash = pinHash,
                    activeStudentId = ""
                )
                docRef.set(account.toCreateMap()).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "parentName" to parentName.trim().take(80).ifBlank { "Parent" },
                    "consentGranted" to true,
                    "consentMethod" to ConsentMethod.GOOGLE_ACCOUNT_VERIFICATION.name,
                    "consentTimestampMillis" to nowMillis,
                    "dailyLearningLimitMinutes" to dailyLimitMinutes.coerceIn(15L, 240L),
                    "micEnabled" to micEnabled,
                    "cameraEnabled" to cameraEnabled,
                    "voicePlaybackEnabled" to voicePlaybackEnabled,
                    "floatingAssistantEnabled" to floatingAssistantEnabled,
                    "demoModeAcknowledged" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (pinHash.isNotBlank()) {
                    updates["parentPinHash"] = pinHash
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateParentSettings(
        dailyLearningLimitMinutes: Long? = null,
        micEnabled: Boolean? = null,
        cameraEnabled: Boolean? = null,
        voicePlaybackEnabled: Boolean? = null,
        floatingAssistantEnabled: Boolean? = null,
        activeStudentId: String? = null,
        consentGranted: Boolean? = null
    ): Result<Unit> {
        var docPath = "users/unauthenticated/private/account"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("private").document("account")
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            dailyLearningLimitMinutes?.let { updates["dailyLearningLimitMinutes"] = it.coerceIn(15L, 240L) }
            micEnabled?.let { updates["micEnabled"] = it }
            cameraEnabled?.let { updates["cameraEnabled"] = it }
            voicePlaybackEnabled?.let { updates["voicePlaybackEnabled"] = it }
            floatingAssistantEnabled?.let { updates["floatingAssistantEnabled"] = it }
            activeStudentId?.let { updates["activeStudentId"] = it.take(128) }
            consentGranted?.let { updates["consentGranted"] = it }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateStudent(student: StudentProfile, existingId: String? = null): Result<String> {
        var docPath = "users/unauthenticated/students"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("students")
            val docRef = if (existingId.isNullOrBlank()) collection.document() else collection.document(existingId)
            docPath = docRef.path
            if (existingId.isNullOrBlank()) {
                val payload = student.copy(userId = uid).toCreateMap()
                docRef.set(payload).await()
                val accountRef = db.collection("users").document(uid).collection("private").document("account")
                val accountSnap = accountRef.get().await()
                if (accountSnap.exists()) {
                    accountRef.update(
                        mapOf(
                            "activeStudentId" to docRef.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                docRef.update(
                    mapOf(
                        "studentName" to student.studentName.trim().take(60).ifBlank { "Student" },
                        "gradeBand" to student.gradeBandEnum().name,
                        "gradeLabel" to student.gradeLabel.trim().take(30).ifBlank { "Grade 4" },
                        "board" to student.boardEnum().name,
                        "preferredLanguage" to student.languageEnum().name,
                        "learningLevel" to student.levelEnum().name,
                        "subjectsOfInterest" to student.subjectsOfInterest.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun awardStudentProgress(studentId: String, xpDelta: Long, lessonIncrement: Long): Result<Unit> {
        var docPath = "users/unauthenticated/students/$studentId"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank()) { "Student ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("students").document(studentId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "totalXp" to FieldValue.increment(xpDelta.coerceIn(0L, 1000L)),
                    "lessonsCompleted" to FieldValue.increment(lessonIncrement.coerceIn(0L, 100L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudentProfile(studentId: String): Result<Unit> {
        var docPath = "users/unauthenticated/students/$studentId"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank()) { "Student ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("students").document(studentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordLearningActivity(record: LearningRecord): Result<Unit> {
        var docPath = "users/unauthenticated/learning_records"
        return try {
            val uid = requireUserId()
            require(record.studentId.isNotBlank()) { "Student ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("learning_records").document()
            docPath = docRef.path
            val mastery = when {
                record.score >= 80L -> MasteryLevel.MASTERED.name
                record.score >= 50L -> MasteryLevel.PRACTICING.name
                else -> MasteryLevel.EXPLORING.name
            }
            docRef.set(record.copy(userId = uid, masteryLevel = mastery).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTutorMessage(message: TutorMessageRecord): Result<Unit> {
        var docPath = "users/unauthenticated/tutor_messages"
        return try {
            val uid = requireUserId()
            require(message.studentId.isNotBlank()) { "Student ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("tutor_messages").document()
            docPath = docRef.path
            docRef.set(message.copy(userId = uid).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllStudentHistory(studentId: String? = null): Result<Unit> {
        var path = "users/unauthenticated/learning_records"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            val recordsQuery = if (studentId.isNullOrBlank()) {
                userDoc.collection("learning_records").get().await()
            } else {
                userDoc.collection("learning_records").whereEqualTo("studentId", studentId).get().await()
            }
            for (doc in recordsQuery.documents) {
                path = doc.reference.path
                doc.reference.delete().await()
            }
            val msgQuery = if (studentId.isNullOrBlank()) {
                userDoc.collection("tutor_messages").get().await()
            } else {
                userDoc.collection("tutor_messages").whereEqualTo("studentId", studentId).get().await()
            }
            for (doc in msgQuery.documents) {
                path = doc.reference.path
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            val collections = listOf("learning_records", "tutor_messages", "students", "private")
            for (col in collections) {
                val snap = userDoc.collection(col).get().await()
                for (doc in snap.documents) {
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun hashPin(pin: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(pin.trim().toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
