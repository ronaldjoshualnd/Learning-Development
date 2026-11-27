package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CareerLevel
import com.example.data.model.CustomAssessment
import com.example.data.model.LessonItem
import com.example.data.model.LevelProgress
import com.example.data.model.QuizConfig
import com.example.data.model.QuizQuestionConfig
import com.example.data.model.RolePermissions
import com.example.data.model.SimulationLog
import com.example.data.model.StaffProfile
import com.example.data.model.SystemSettingDocument
import com.example.data.model.TestAttempt
import com.example.data.model.TrainerAssessment
import com.example.data.model.TrainingLevelConfig
import com.example.data.model.TrainingModuleConfig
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

class DapurSiapRepository(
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
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses data.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<StaffProfile?> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(StaffProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeLevelProgress(userId: String): Flow<List<LevelProgress>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/level_progress"
        emitAll(
            userDoc(userId).collection("level_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LevelProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/test_attempts"
        emitAll(
            userDoc(userId).collection("test_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeSimulationLogs(userId: String): Flow<List<SimulationLog>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/simulation_logs"
        emitAll(
            userDoc(userId).collection("simulation_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SimulationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeTrainerAssessments(userId: String): Flow<List<TrainerAssessment>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/trainer_assessments"
        emitAll(
            userDoc(userId).collection("trainer_assessments")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TrainerAssessment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeCustomAssessments(userId: String): Flow<List<CustomAssessment>> = flow {
        require(userId.isNotBlank()) { "userId tidak boleh kosong" }
        val path = "users/$userId/custom_assessments"
        emitAll(
            userDoc(userId).collection("custom_assessments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomAssessment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeRolePermissions(roleKey: String): Flow<RolePermissions> = flow {
        val normalized = roleKey.ifBlank { "STAFF" }
        if (normalized == "OWNER") {
            emit(RolePermissions.fullOwner())
            return@flow
        }
        val path = "permissions/$normalized"
        emitAll(
            db.collection("permissions").document(normalized)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(RolePermissions::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: RolePermissions.defaultForRole(normalized)
                    } else {
                        RolePermissions.defaultForRole(normalized)
                    }
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.GET, path)
                    emit(RolePermissions.defaultForRole(normalized))
                }
        )
    }

    fun observeSystemSettingsPair(): Flow<Pair<SystemSettingDocument, SystemSettingDocument>> = flow {
        val path = "system_settings"
        emitAll(
            db.collection("system_settings")
                .snapshots()
                .map { snap ->
                    val docs = snap.toObjects(
                        SystemSettingDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val theme = docs.firstOrNull { it.id == "theme_config" }
                        ?: SystemSettingDocument(id = "theme_config", settingType = "THEME_CONFIG")
                    val app = docs.firstOrNull { it.id == "app_config" }
                        ?: SystemSettingDocument(id = "app_config", settingType = "APP_CONFIG")
                    theme to app
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, path)
                    emit(
                        SystemSettingDocument(id = "theme_config", settingType = "THEME_CONFIG") to
                            SystemSettingDocument(id = "app_config", settingType = "APP_CONFIG")
                    )
                }
        )
    }

    fun observePublishedModules(): Flow<List<TrainingModuleConfig>> = flow {
        emitAll(
            db.collection("modules")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TrainingModuleConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.status == "PUBLISHED" }.sortedBy { it.orderIndex }
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, "modules")
                    emit(emptyList())
                }
        )
    }

    fun observePublishedLessons(): Flow<List<LessonItem>> = flow {
        emitAll(
            db.collection("lessons")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LessonItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.orderIndex }
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, "lessons")
                    emit(emptyList())
                }
        )
    }

    fun observeActiveQuizzes(): Flow<List<QuizConfig>> = flow {
        emitAll(
            db.collection("quizzes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        QuizConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.status == "ACTIVE" }
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, "quizzes")
                    emit(emptyList())
                }
        )
    }

    fun observeDynamicQuestions(): Flow<List<QuizQuestionConfig>> = flow {
        emitAll(
            db.collection("questions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        QuizQuestionConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, "questions")
                    emit(emptyList())
                }
        )
    }

    fun observeTrainingLevels(): Flow<List<TrainingLevelConfig>> = flow {
        emitAll(
            db.collection("training_levels")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TrainingLevelConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.orderIndex }
                }
                .catch { error ->
                    unwrapNonFatal(error, OperationType.LIST, "training_levels")
                    emit(emptyList())
                }
        )
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    private fun unwrapNonFatal(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureUserInitialized(defaultName: String, email: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val currentEmail = email.ifBlank { auth.currentUser?.email.orEmpty() }.trim().take(120)
            val isBootstrappedOwner = currentEmail.equals(BOOTSTRAPPED_OWNER_EMAIL, ignoreCase = true)
            val docRef = userDoc(uid)
            val existing = docRef.get().await()
            val safeName = defaultName.trim().ifBlank { "Staf Dapur" }.take(80)

            if (!existing.exists()) {
                val initialRole = if (isBootstrappedOwner) "OWNER" else "STAFF"
                val initialPos = if (isBootstrappedOwner) "Owner Super Admin" else "Cook Helper"
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to currentEmail,
                    "role" to initialRole,
                    "outletId" to "outlet_pusat",
                    "department" to "Kitchen",
                    "positionTitle" to initialPos,
                    "activeLevelId" to CareerLevel.COOK_HELPER.id,
                    "passingScore" to 80L,
                    "xpPoints" to 50L,
                    "trainerModeEnabled" to isBootstrappedOwner,
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(profilePayload).await()
            } else if (isBootstrappedOwner && existing.getString("role") != "OWNER") {
                docRef.update(
                    mapOf(
                        "role" to "OWNER",
                        "email" to currentEmail,
                        "trainerModeEnabled" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            CareerLevel.entries.forEach { level ->
                val lpRef = docRef.collection("level_progress").document(level.id)
                if (!lpRef.get().await().exists()) {
                    lpRef.set(
                        mapOf(
                            "userId" to uid,
                            "levelId" to level.id,
                            "preTestScore" to -1L,
                            "postTestScore" to -1L,
                            "hazardScore" to 0L,
                            "decisionScore" to 0L,
                            "simulationScore" to 0L,
                            "foodSafetyScore" to 0L,
                            "haccpScore" to 0L,
                            "fatTomScore" to 0L,
                            "completedModules" to emptyList<String>(),
                            "completedSimulations" to emptyList<String>(),
                            "weakCompetencies" to emptyList<String>(),
                            "certificateIssued" to false,
                            "readinessStatus" to "BELUM_SIAP",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileSettings(
        displayName: String? = null,
        positionTitle: String? = null,
        activeLevelId: String? = null,
        passingScore: Long? = null,
        trainerModeEnabled: Boolean? = null,
        addXp: Long = 0L
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (displayName != null && displayName.isNotBlank()) {
                updates["displayName"] = displayName.trim().take(80)
            }
            if (positionTitle != null && positionTitle.isNotBlank()) {
                updates["positionTitle"] = positionTitle.trim().take(60)
            }
            if (activeLevelId != null && activeLevelId.isNotBlank()) {
                updates["activeLevelId"] = activeLevelId.take(64)
            }
            if (passingScore != null) {
                updates["passingScore"] = passingScore.coerceIn(50L, 100L)
            }
            if (trainerModeEnabled != null) {
                updates["trainerModeEnabled"] = trainerModeEnabled
            }
            if (addXp > 0L) {
                updates["xpPoints"] = FieldValue.increment(addXp)
            }
            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordTestAttemptAndProgress(
        profile: StaffProfile,
        attempt: TestAttempt,
        updatedProgress: LevelProgress,
        xpEarned: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/test_attempts"
        return try {
            val uid = requireUserId()
            val attemptRef = userDoc(uid).collection("test_attempts").document()
            path = attemptRef.path
            val safeCorrect = attempt.correctCount.coerceIn(0L, 50L)
            val safeTotal = attempt.totalQuestions.coerceIn(1L, 50L)
            val safeScore = attempt.scorePercent.coerceIn(0L, 100L)

            attemptRef.set(
                mapOf(
                    "userId" to uid,
                    "levelId" to attempt.levelId,
                    "testType" to attempt.testType,
                    "scorePercent" to safeScore,
                    "correctCount" to safeCorrect,
                    "totalQuestions" to safeTotal,
                    "hazardScore" to attempt.hazardScore.coerceIn(0L, 100L),
                    "decisionScore" to attempt.decisionScore.coerceIn(0L, 100L),
                    "passed" to attempt.passed,
                    "weakTopics" to attempt.weakTopics.take(20),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Mirror to top-level quiz_results for Owner Analytics
            db.collection("quiz_results").document(attemptRef.id).set(
                mapOf(
                    "userId" to uid,
                    "userName" to profile.displayName.ifBlank { "Staf Dapur" }.take(80),
                    "outletId" to profile.outletId.ifBlank { "outlet_pusat" }.take(64),
                    "department" to profile.department.ifBlank { "Kitchen" }.take(50),
                    "levelId" to attempt.levelId,
                    "testType" to attempt.testType,
                    "scorePercent" to safeScore,
                    "correctCount" to safeCorrect,
                    "totalQuestions" to safeTotal,
                    "passed" to attempt.passed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            updateLevelProgress(uid, profile, updatedProgress)
            if (xpEarned > 0L) {
                userDoc(uid).update(
                    mapOf(
                        "xpPoints" to FieldValue.increment(xpEarned),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordSimulationAndProgress(
        profile: StaffProfile,
        simLog: SimulationLog,
        updatedProgress: LevelProgress,
        xpEarned: Long
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/simulation_logs"
        return try {
            val uid = requireUserId()
            val simRef = userDoc(uid).collection("simulation_logs").document()
            path = simRef.path
            simRef.set(
                mapOf(
                    "userId" to uid,
                    "levelId" to simLog.levelId,
                    "simulationId" to simLog.simulationId.take(80),
                    "title" to simLog.title.take(140),
                    "scorePercent" to simLog.scorePercent.coerceIn(0L, 100L),
                    "decisionQuality" to simLog.decisionQuality,
                    "notes" to simLog.notes.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            updateLevelProgress(uid, profile, updatedProgress)
            if (xpEarned > 0L) {
                userDoc(uid).update(
                    mapOf(
                        "xpPoints" to FieldValue.increment(xpEarned),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLevelProgressDirect(
        profile: StaffProfile,
        updatedProgress: LevelProgress,
        xpEarned: Long = 0L
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/level_progress/${updatedProgress.levelId}"
        return try {
            val uid = requireUserId()
            path = "users/$uid/level_progress/${updatedProgress.levelId}"
            updateLevelProgress(uid, profile, updatedProgress)
            if (xpEarned > 0L) {
                userDoc(uid).update(
                    mapOf(
                        "xpPoints" to FieldValue.increment(xpEarned),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun updateLevelProgress(uid: String, profile: StaffProfile, progress: LevelProgress) {
        val ref = userDoc(uid).collection("level_progress").document(progress.levelId)
        val snap = ref.get().await()
        val modules = progress.completedModules.distinct().take(30)
        val sims = progress.completedSimulations.distinct().take(30)
        val weak = progress.weakCompetencies.distinct().take(30)

        if (snap.exists()) {
            ref.update(
                mapOf(
                    "preTestScore" to progress.preTestScore.coerceIn(-1L, 100L),
                    "postTestScore" to progress.postTestScore.coerceIn(-1L, 100L),
                    "hazardScore" to progress.hazardScore.coerceIn(0L, 100L),
                    "decisionScore" to progress.decisionScore.coerceIn(0L, 100L),
                    "simulationScore" to progress.simulationScore.coerceIn(0L, 100L),
                    "foodSafetyScore" to progress.foodSafetyScore.coerceIn(0L, 100L),
                    "haccpScore" to progress.haccpScore.coerceIn(0L, 100L),
                    "fatTomScore" to progress.fatTomScore.coerceIn(0L, 100L),
                    "completedModules" to modules,
                    "completedSimulations" to sims,
                    "weakCompetencies" to weak,
                    "certificateIssued" to progress.certificateIssued,
                    "readinessStatus" to progress.readinessStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "levelId" to progress.levelId,
                    "preTestScore" to progress.preTestScore.coerceIn(-1L, 100L),
                    "postTestScore" to progress.postTestScore.coerceIn(-1L, 100L),
                    "hazardScore" to progress.hazardScore.coerceIn(0L, 100L),
                    "decisionScore" to progress.decisionScore.coerceIn(0L, 100L),
                    "simulationScore" to progress.simulationScore.coerceIn(0L, 100L),
                    "foodSafetyScore" to progress.foodSafetyScore.coerceIn(0L, 100L),
                    "haccpScore" to progress.haccpScore.coerceIn(0L, 100L),
                    "fatTomScore" to progress.fatTomScore.coerceIn(0L, 100L),
                    "completedModules" to modules,
                    "completedSimulations" to sims,
                    "weakCompetencies" to weak,
                    "certificateIssued" to progress.certificateIssued,
                    "readinessStatus" to progress.readinessStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        // Mirror summary into top-level learning_progress for Owner cross-outlet analytics
        val summaryDocId = "${uid}_${progress.levelId}".take(128)
        db.collection("learning_progress").document(summaryDocId).set(
            mapOf(
                "userId" to uid,
                "userName" to profile.displayName.ifBlank { "Staf Dapur" }.take(80),
                "outletId" to profile.outletId.ifBlank { "outlet_pusat" }.take(64),
                "department" to profile.department.ifBlank { "Kitchen" }.take(50),
                "levelId" to progress.levelId,
                "completedModulesCount" to modules.size.toLong().coerceIn(0L, 200L),
                "completedSimulationsCount" to sims.size.toLong().coerceIn(0L, 200L),
                "preTestScore" to progress.preTestScore.coerceIn(-1L, 100L),
                "postTestScore" to progress.postTestScore.coerceIn(-1L, 100L),
                "readinessStatus" to progress.readinessStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun saveTrainerAssessment(assessment: TrainerAssessment): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trainer_assessments"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("trainer_assessments")
            if (assessment.id.isBlank()) {
                val docRef = col.document()
                path = docRef.path
                docRef.set(
                    mapOf(
                        "assessorUid" to uid,
                        "candidateName" to assessment.candidateName.trim().take(80),
                        "candidatePosition" to assessment.candidatePosition.trim().take(60),
                        "targetLevelId" to assessment.targetLevelId,
                        "knowledgeScore" to assessment.knowledgeScore.coerceIn(0L, 100L),
                        "skillScore" to assessment.skillScore.coerceIn(0L, 100L),
                        "attitudeScore" to assessment.attitudeScore.coerceIn(0L, 100L),
                        "complianceScore" to assessment.complianceScore.coerceIn(0L, 100L),
                        "foodSafetyBehaviorScore" to assessment.foodSafetyBehaviorScore.coerceIn(0L, 100L),
                        "accuracyScore" to assessment.accuracyScore.coerceIn(0L, 100L),
                        "consistencyScore" to assessment.consistencyScore.coerceIn(0L, 100L),
                        "decisionMakingScore" to assessment.decisionMakingScore.coerceIn(0L, 100L),
                        "overallScore" to assessment.overallScore.coerceIn(0L, 100L),
                        "recommendation" to assessment.recommendation,
                        "coachingNotes" to assessment.coachingNotes.trim().take(1000),
                        "remedialModules" to assessment.remedialModules.take(20),
                        "passedCriteria" to assessment.passedCriteria.take(20),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = col.document(assessment.id)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "candidateName" to assessment.candidateName.trim().take(80),
                        "candidatePosition" to assessment.candidatePosition.trim().take(60),
                        "targetLevelId" to assessment.targetLevelId,
                        "knowledgeScore" to assessment.knowledgeScore.coerceIn(0L, 100L),
                        "skillScore" to assessment.skillScore.coerceIn(0L, 100L),
                        "attitudeScore" to assessment.attitudeScore.coerceIn(0L, 100L),
                        "complianceScore" to assessment.complianceScore.coerceIn(0L, 100L),
                        "foodSafetyBehaviorScore" to assessment.foodSafetyBehaviorScore.coerceIn(0L, 100L),
                        "accuracyScore" to assessment.accuracyScore.coerceIn(0L, 100L),
                        "consistencyScore" to assessment.consistencyScore.coerceIn(0L, 100L),
                        "decisionMakingScore" to assessment.decisionMakingScore.coerceIn(0L, 100L),
                        "overallScore" to assessment.overallScore.coerceIn(0L, 100L),
                        "recommendation" to assessment.recommendation,
                        "coachingNotes" to assessment.coachingNotes.trim().take(1000),
                        "remedialModules" to assessment.remedialModules.take(20),
                        "passedCriteria" to assessment.passedCriteria.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createCustomAssessment(assessment: CustomAssessment): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_assessments"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("custom_assessments").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "creatorUid" to uid,
                    "title" to assessment.title.trim().take(120),
                    "targetLevelId" to assessment.targetLevelId,
                    "competencyUnit" to assessment.competencyUnit.trim().take(140),
                    "focusArea" to assessment.focusArea,
                    "passingScore" to assessment.passingScore.coerceIn(50L, 100L),
                    "criteriaList" to assessment.criteriaList.take(15),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAPPED_OWNER_EMAIL = "ronaldjoshualnd@gmail.com"
    }
}
