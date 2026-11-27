package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.content.AssessmentBankCook
import com.example.data.content.AssessmentBankHelper
import com.example.data.content.AssessmentBankLeader
import com.example.data.content.CurriculumRepository
import com.example.data.model.AuditLogEntry
import com.example.data.model.CareerLevel
import com.example.data.model.DatabaseBackup
import com.example.data.model.Department
import com.example.data.model.LessonItem
import com.example.data.model.LearningProgressRecord
import com.example.data.model.Outlet
import com.example.data.model.QuizConfig
import com.example.data.model.QuizQuestionConfig
import com.example.data.model.QuizResultRecord
import com.example.data.model.RoleDefinition
import com.example.data.model.RolePermissions
import com.example.data.model.StaffProfile
import com.example.data.model.SystemSettingDocument
import com.example.data.model.TestType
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class OwnerControlRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireActorUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk sebelum melakukan aksi kontrol.")
    }

    private fun cleanId(raw: String, prefix: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").trim('_')
        return (if (cleaned.isNotBlank()) cleaned else "${prefix}_${UUID.randomUUID().toString().take(8)}")
            .take(64)
    }

    private fun <T> observeCollection(
        collectionPath: String,
        clazz: Class<T>,
        orderByField: String? = null,
        descending: Boolean = false
    ): Flow<List<T>> = flow {
        val base = db.collection(collectionPath)
        val query = if (orderByField != null) {
            base.orderBy(
                orderByField,
                if (descending) Query.Direction.DESCENDING else Query.Direction.ASCENDING
            )
        } else {
            base
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser != null) {
                        handleFirestoreError(ex, OperationType.LIST, collectionPath)
                    }
                    emit(emptyList())
                }
        )
    }

    fun observeUsers(): Flow<List<StaffProfile>> =
        observeCollection("users", StaffProfile::class.java)

    fun observeRoles(): Flow<List<RoleDefinition>> =
        observeCollection("roles", RoleDefinition::class.java)

    fun observePermissions(): Flow<List<RolePermissions>> =
        observeCollection("permissions", RolePermissions::class.java)

    fun observeOutlets(): Flow<List<Outlet>> =
        observeCollection("outlets", Outlet::class.java)

    fun observeDepartments(): Flow<List<Department>> =
        observeCollection("departments", Department::class.java)

    fun observeTrainingLevels(): Flow<List<TrainingLevelConfig>> =
        observeCollection("training_levels", TrainingLevelConfig::class.java)

    fun observeModules(): Flow<List<TrainingModuleConfig>> =
        observeCollection("modules", TrainingModuleConfig::class.java)

    fun observeLessons(): Flow<List<LessonItem>> =
        observeCollection("lessons", LessonItem::class.java)

    fun observeQuizzes(): Flow<List<QuizConfig>> =
        observeCollection("quizzes", QuizConfig::class.java)

    fun observeQuestions(): Flow<List<QuizQuestionConfig>> =
        observeCollection("questions", QuizQuestionConfig::class.java)

    fun observeQuizResults(): Flow<List<QuizResultRecord>> =
        observeCollection("quiz_results", QuizResultRecord::class.java, "createdAt", descending = true)

    fun observeLearningProgressRecords(): Flow<List<LearningProgressRecord>> =
        observeCollection("learning_progress", LearningProgressRecord::class.java, "updatedAt", descending = true)

    fun observeAuditLogs(): Flow<List<AuditLogEntry>> =
        observeCollection("audit_logs", AuditLogEntry::class.java, "createdAt", descending = true)

    fun observeBackups(): Flow<List<DatabaseBackup>> =
        observeCollection("backups", DatabaseBackup::class.java, "createdAt", descending = true)

    // --- Audit Trail Helper ---
    suspend fun logAudit(
        actor: StaffProfile,
        actionType: String,
        targetCollection: String,
        targetId: String,
        targetLabel: String,
        riskLevel: String,
        details: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorName" to actor.displayName.ifBlank { "Owner" }.take(80),
                    "actorRole" to actor.role.ifBlank { "OWNER" }.take(40),
                    "actionType" to actionType.take(40),
                    "targetCollection" to targetCollection.take(50),
                    "targetId" to targetId.ifBlank { "system" }.take(128),
                    "targetLabel" to targetLabel.take(140),
                    "riskLevel" to riskLevel,
                    "details" to details.take(600),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "audit_logs")
        }
    }

    // --- User Management CRUD ---
    suspend fun saveUser(actor: StaffProfile, target: StaffProfile, isNew: Boolean): Result<Unit> {
        var path = "users"
        return try {
            requireActorUid()
            val targetId = if (isNew) {
                cleanId(target.userId.ifBlank { "usr_${UUID.randomUUID().toString().take(8)}" }, "usr")
            } else {
                cleanId(target.userId.ifBlank { target.id }, "usr")
            }
            path = "users/$targetId"
            val docRef = db.collection("users").document(targetId)
            val snap = docRef.get().await()

            if (snap.exists()) {
                val existingRole = snap.getString("role") ?: "STAFF"
                if (existingRole == "OWNER" && actor.role != "OWNER") {
                    return Result.failure(IllegalStateException("Admin biasa tidak boleh mengubah akun OWNER."))
                }
                if (existingRole == "OWNER" && target.role != "OWNER") {
                    return Result.failure(IllegalStateException("Role OWNER utama tidak dapat diturunkan."))
                }
                docRef.update(
                    mapOf(
                        "displayName" to target.displayName.trim().ifBlank { "Staf" }.take(80),
                        "email" to target.email.trim().take(120),
                        "role" to target.role.ifBlank { "STAFF" }.take(40),
                        "outletId" to target.outletId.ifBlank { "outlet_pusat" }.take(64),
                        "department" to target.department.ifBlank { "Kitchen" }.take(50),
                        "positionTitle" to target.positionTitle.trim().ifBlank { "Staff" }.take(60),
                        "activeLevelId" to target.activeLevelId.ifBlank { CareerLevel.COOK_HELPER.id }.take(64),
                        "passingScore" to target.passingScore.coerceIn(50L, 100L),
                        "xpPoints" to target.xpPoints.coerceIn(0L, 1_000_000L),
                        "trainerModeEnabled" to target.trainerModeEnabled,
                        "accountStatus" to if (target.accountStatus == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                logAudit(
                    actor,
                    "UPDATE_USER",
                    "users",
                    targetId,
                    target.displayName,
                    if (existingRole != target.role) "HIGH" else "MEDIUM",
                    "Memperbarui user ${target.displayName} (Role: ${target.role}, Outlet: ${target.outletId}, Dept: ${target.department})."
                )
            } else {
                docRef.set(
                    mapOf(
                        "userId" to targetId,
                        "displayName" to target.displayName.trim().ifBlank { "Staf Baru" }.take(80),
                        "email" to target.email.trim().take(120),
                        "role" to target.role.ifBlank { "STAFF" }.take(40),
                        "outletId" to target.outletId.ifBlank { "outlet_pusat" }.take(64),
                        "department" to target.department.ifBlank { "Kitchen" }.take(50),
                        "positionTitle" to target.positionTitle.trim().ifBlank { "Staff" }.take(60),
                        "activeLevelId" to target.activeLevelId.ifBlank { CareerLevel.COOK_HELPER.id }.take(64),
                        "passingScore" to target.passingScore.coerceIn(50L, 100L),
                        "xpPoints" to target.xpPoints.coerceIn(0L, 1_000_000L),
                        "trainerModeEnabled" to target.trainerModeEnabled,
                        "accountStatus" to if (target.accountStatus == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                logAudit(
                    actor,
                    "CREATE_USER",
                    "users",
                    targetId,
                    target.displayName,
                    "MEDIUM",
                    "Menambahkan user baru ${target.displayName} dengan role ${target.role} di ${target.department}."
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUser(
        actor: StaffProfile,
        target: StaffProfile,
        autoBackupBeforeDelete: Boolean
    ): Result<Unit> {
        val targetId = target.userId.ifBlank { target.id }
        val path = "users/$targetId"
        return try {
            val uid = requireActorUid()
            if (target.role == "OWNER") {
                return Result.failure(IllegalStateException("Keamanan wajib: Akun OWNER tidak dapat dihapus."))
            }
            if (targetId == uid) {
                return Result.failure(IllegalStateException("Anda tidak dapat menghapus akun sendiri."))
            }
            if (autoBackupBeforeDelete) {
                createBackupInternal(actor, "Auto-backup sebelum hapus user ${target.displayName}")
            }
            db.collection("users").document(targetId).delete().await()
            logAudit(
                actor,
                "DELETE_USER",
                "users",
                targetId,
                target.displayName,
                "CRITICAL",
                "Menghapus akun user ${target.displayName} (${target.role}, ${target.email})."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Outlet & Department Management ---
    suspend fun saveOutlet(actor: StaffProfile, outlet: Outlet): Result<Unit> {
        val docId = if (outlet.id.isNotBlank()) outlet.id else cleanId(outlet.code.ifBlank { outlet.name }, "outlet")
        val path = "outlets/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("outlets").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "code" to outlet.code.trim().ifBlank { docId.uppercase() }.take(24),
                        "name" to outlet.name.trim().ifBlank { "Outlet" }.take(100),
                        "city" to outlet.city.trim().ifBlank { "Jakarta" }.take(60),
                        "region" to outlet.region.trim().take(60),
                        "managerTitle" to outlet.managerTitle.trim().take(80),
                        "status" to if (outlet.status == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "code" to outlet.code.trim().ifBlank { docId.uppercase() }.take(24),
                        "name" to outlet.name.trim().ifBlank { "Outlet" }.take(100),
                        "city" to outlet.city.trim().ifBlank { "Jakarta" }.take(60),
                        "region" to outlet.region.trim().take(60),
                        "managerTitle" to outlet.managerTitle.trim().take(80),
                        "status" to if (outlet.status == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_OUTLET" else "CREATE_OUTLET", "outlets", docId, outlet.name, "MEDIUM", "Outlet ${outlet.name} (${outlet.city}) disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOutlet(actor: StaffProfile, outlet: Outlet): Result<Unit> {
        val path = "outlets/${outlet.id}"
        return try {
            requireActorUid()
            db.collection("outlets").document(outlet.id).delete().await()
            logAudit(actor, "DELETE_OUTLET", "outlets", outlet.id, outlet.name, "HIGH", "Menghapus outlet ${outlet.name}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDepartment(actor: StaffProfile, dept: Department): Result<Unit> {
        val docId = if (dept.id.isNotBlank()) dept.id else cleanId("dept_${dept.name}", "dept")
        val path = "departments/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("departments").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "code" to dept.code.trim().ifBlank { dept.name.take(4).uppercase() }.take(24),
                        "name" to dept.name.trim().take(60),
                        "description" to dept.description.trim().take(200),
                        "status" to if (dept.status == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "code" to dept.code.trim().ifBlank { dept.name.take(4).uppercase() }.take(24),
                        "name" to dept.name.trim().take(60),
                        "description" to dept.description.trim().take(200),
                        "status" to if (dept.status == "INACTIVE") "INACTIVE" else "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_DEPARTMENT" else "CREATE_DEPARTMENT", "departments", docId, dept.name, "LOW", "Departemen ${dept.name} disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(actor: StaffProfile, dept: Department): Result<Unit> {
        val path = "departments/${dept.id}"
        return try {
            requireActorUid()
            db.collection("departments").document(dept.id).delete().await()
            logAudit(actor, "DELETE_DEPARTMENT", "departments", dept.id, dept.name, "HIGH", "Menghapus departemen ${dept.name}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Training Levels CRUD ---
    suspend fun saveTrainingLevel(actor: StaffProfile, level: TrainingLevelConfig): Result<Unit> {
        val key = cleanId(level.levelKey.ifBlank { level.id.ifBlank { level.title.lowercase() } }, "lvl")
        val path = "training_levels/$key"
        return try {
            requireActorUid()
            val ref = db.collection("training_levels").document(key)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "orderIndex" to level.orderIndex.coerceIn(1L, 50L),
                        "title" to level.title.trim().take(80),
                        "subtitle" to level.subtitle.trim().take(140),
                        "themeSummary" to level.themeSummary.trim().take(300),
                        "passingScore" to level.passingScore.coerceIn(50L, 100L),
                        "status" to if (level.status == "ARCHIVED") "ARCHIVED" else "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "levelKey" to key,
                        "orderIndex" to level.orderIndex.coerceIn(1L, 50L),
                        "title" to level.title.trim().take(80),
                        "subtitle" to level.subtitle.trim().take(140),
                        "themeSummary" to level.themeSummary.trim().take(300),
                        "passingScore" to level.passingScore.coerceIn(50L, 100L),
                        "status" to if (level.status == "ARCHIVED") "ARCHIVED" else "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_LEVEL" else "CREATE_LEVEL", "training_levels", key, level.title, "MEDIUM", "Jenjang ${level.title} disimpan (passing ${level.passingScore}%).")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTrainingLevel(actor: StaffProfile, level: TrainingLevelConfig): Result<Unit> {
        val key = level.levelKey.ifBlank { level.id }
        val path = "training_levels/$key"
        return try {
            requireActorUid()
            db.collection("training_levels").document(key).delete().await()
            logAudit(actor, "DELETE_LEVEL", "training_levels", key, level.title, "HIGH", "Menghapus jenjang training ${level.title}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Modules & Lessons CRUD ---
    suspend fun saveModule(actor: StaffProfile, module: TrainingModuleConfig): Result<Unit> {
        val docId = if (module.id.isNotBlank()) module.id else cleanId("mod_${module.moduleCode.ifBlank { module.title.lowercase() }}", "mod")
        val path = "modules/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("modules").document(docId)
            val snap = ref.get().await()
            val steps = module.howToDoIt.filter { it.isNotBlank() }.take(20)
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "levelId" to module.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "department" to module.department.ifBlank { "Kitchen" }.take(50),
                        "moduleCode" to module.moduleCode.trim().ifBlank { "MOD-NEW" }.take(60),
                        "title" to module.title.trim().take(140),
                        "summary" to module.summary.trim().take(600),
                        "whyItMatters" to module.whyItMatters.trim().take(800),
                        "howToDoIt" to steps,
                        "riskIfWrong" to module.riskIfWrong.trim().take(600),
                        "bpomOrSkkniRef" to module.bpomOrSkkniRef.trim().take(200),
                        "status" to if (module.status == "DRAFT") "DRAFT" else "PUBLISHED",
                        "orderIndex" to module.orderIndex.coerceIn(0L, 200L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "levelId" to module.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "department" to module.department.ifBlank { "Kitchen" }.take(50),
                        "moduleCode" to module.moduleCode.trim().ifBlank { "MOD-NEW" }.take(60),
                        "title" to module.title.trim().take(140),
                        "summary" to module.summary.trim().take(600),
                        "whyItMatters" to module.whyItMatters.trim().take(800),
                        "howToDoIt" to steps,
                        "riskIfWrong" to module.riskIfWrong.trim().take(600),
                        "bpomOrSkkniRef" to module.bpomOrSkkniRef.trim().take(200),
                        "status" to if (module.status == "DRAFT") "DRAFT" else "PUBLISHED",
                        "orderIndex" to module.orderIndex.coerceIn(0L, 200L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_MODULE" else "CREATE_MODULE", "modules", docId, module.title, "MEDIUM", "Modul ${module.title} (${module.status}) disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteModule(actor: StaffProfile, module: TrainingModuleConfig, autoBackup: Boolean): Result<Unit> {
        val path = "modules/${module.id}"
        return try {
            requireActorUid()
            if (autoBackup) {
                createBackupInternal(actor, "Auto-backup sebelum hapus modul ${module.title}")
            }
            db.collection("modules").document(module.id).delete().await()
            logAudit(actor, "DELETE_MODULE", "modules", module.id, module.title, "HIGH", "Menghapus modul training ${module.title}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLesson(actor: StaffProfile, lesson: LessonItem): Result<Unit> {
        val docId = if (lesson.id.isNotBlank()) lesson.id else cleanId("les_${UUID.randomUUID().toString().take(8)}", "les")
        val path = "lessons/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("lessons").document(docId)
            val snap = ref.get().await()
            val type = if (lesson.contentType in listOf("TEXT", "VIDEO", "IMAGE", "SIMULATION")) lesson.contentType else "TEXT"
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "moduleId" to lesson.moduleId,
                        "title" to lesson.title.trim().take(140),
                        "contentType" to type,
                        "contentBody" to lesson.contentBody.trim().take(3000),
                        "mediaUrl" to lesson.mediaUrl.trim().take(500),
                        "durationMinutes" to lesson.durationMinutes.coerceIn(1L, 300L),
                        "orderIndex" to lesson.orderIndex.coerceIn(0L, 200L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "moduleId" to lesson.moduleId,
                        "title" to lesson.title.trim().take(140),
                        "contentType" to type,
                        "contentBody" to lesson.contentBody.trim().take(3000),
                        "mediaUrl" to lesson.mediaUrl.trim().take(500),
                        "durationMinutes" to lesson.durationMinutes.coerceIn(1L, 300L),
                        "orderIndex" to lesson.orderIndex.coerceIn(0L, 200L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_LESSON" else "CREATE_LESSON", "lessons", docId, lesson.title, "LOW", "Lesson ${lesson.title} ($type) disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLesson(actor: StaffProfile, lesson: LessonItem): Result<Unit> {
        val path = "lessons/${lesson.id}"
        return try {
            requireActorUid()
            db.collection("lessons").document(lesson.id).delete().await()
            logAudit(actor, "DELETE_LESSON", "lessons", lesson.id, lesson.title, "MEDIUM", "Menghapus lesson ${lesson.title}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Quizzes & Questions CRUD ---
    suspend fun saveQuiz(actor: StaffProfile, quiz: QuizConfig): Result<Unit> {
        val docId = if (quiz.id.isNotBlank()) quiz.id else cleanId("quiz_${quiz.levelId}_${quiz.testType.lowercase()}_${UUID.randomUUID().toString().take(4)}", "quiz")
        val path = "quizzes/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("quizzes").document(docId)
            val snap = ref.get().await()
            val tt = if (quiz.testType == "POST_TEST") "POST_TEST" else "PRE_TEST"
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "title" to quiz.title.trim().take(140),
                        "levelId" to quiz.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "moduleId" to quiz.moduleId.take(128),
                        "testType" to tt,
                        "passingScore" to quiz.passingScore.coerceIn(50L, 100L),
                        "timeLimitMinutes" to quiz.timeLimitMinutes.coerceIn(5L, 180L),
                        "status" to if (quiz.status == "DRAFT") "DRAFT" else "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "title" to quiz.title.trim().take(140),
                        "levelId" to quiz.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "moduleId" to quiz.moduleId.take(128),
                        "testType" to tt,
                        "passingScore" to quiz.passingScore.coerceIn(50L, 100L),
                        "timeLimitMinutes" to quiz.timeLimitMinutes.coerceIn(5L, 180L),
                        "status" to if (quiz.status == "DRAFT") "DRAFT" else "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_QUIZ" else "CREATE_QUIZ", "quizzes", docId, quiz.title, "MEDIUM", "Ujian ${quiz.title} ($tt) disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuiz(actor: StaffProfile, quiz: QuizConfig, autoBackup: Boolean): Result<Unit> {
        val path = "quizzes/${quiz.id}"
        return try {
            requireActorUid()
            if (autoBackup) {
                createBackupInternal(actor, "Auto-backup sebelum hapus ujian ${quiz.title}")
            }
            db.collection("quizzes").document(quiz.id).delete().await()
            logAudit(actor, "DELETE_QUIZ", "quizzes", quiz.id, quiz.title, "HIGH", "Menghapus ujian ${quiz.title}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuestion(actor: StaffProfile, question: QuizQuestionConfig): Result<Unit> {
        val docId = if (question.id.isNotBlank()) question.id else cleanId("q_${UUID.randomUUID().toString().take(8)}", "q")
        val path = "questions/$docId"
        return try {
            requireActorUid()
            val ref = db.collection("questions").document(docId)
            val snap = ref.get().await()
            val safeOptions = question.options.filter { it.isNotBlank() }.take(6).let {
                if (it.size >= 2) it else listOf("Opsi A", "Opsi B")
            }
            val safeCorrect = question.correctIndex.coerceIn(0L, (safeOptions.size - 1).toLong())
            val tt = if (question.testType == "POST_TEST") "POST_TEST" else "PRE_TEST"

            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "quizId" to question.quizId.take(128),
                        "levelId" to question.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "testType" to tt,
                        "format" to question.format.ifBlank { "MULTIPLE_CHOICE" }.take(40),
                        "domain" to question.domain.ifBlank { "FOOD_SAFETY" }.take(40),
                        "topicTag" to question.topicTag.ifBlank { "Umum" }.take(80),
                        "visualCue" to question.visualCue.take(200),
                        "prompt" to question.prompt.trim().take(600),
                        "options" to safeOptions,
                        "correctIndex" to safeCorrect,
                        "explanation" to question.explanation.trim().take(600),
                        "foodSafetyPrinciple" to question.foodSafetyPrinciple.trim().take(240),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "quizId" to question.quizId.take(128),
                        "levelId" to question.levelId.ifBlank { CareerLevel.COOK_HELPER.id },
                        "testType" to tt,
                        "format" to question.format.ifBlank { "MULTIPLE_CHOICE" }.take(40),
                        "domain" to question.domain.ifBlank { "FOOD_SAFETY" }.take(40),
                        "topicTag" to question.topicTag.ifBlank { "Umum" }.take(80),
                        "visualCue" to question.visualCue.take(200),
                        "prompt" to question.prompt.trim().take(600),
                        "options" to safeOptions,
                        "correctIndex" to safeCorrect,
                        "explanation" to question.explanation.trim().take(600),
                        "foodSafetyPrinciple" to question.foodSafetyPrinciple.trim().take(240),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit(actor, if (snap.exists()) "UPDATE_QUESTION" else "CREATE_QUESTION", "questions", docId, question.topicTag, "MEDIUM", "Soal '${question.prompt.take(50)}' disimpan.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(actor: StaffProfile, question: QuizQuestionConfig): Result<Unit> {
        val path = "questions/${question.id}"
        return try {
            requireActorUid()
            db.collection("questions").document(question.id).delete().await()
            logAudit(actor, "DELETE_QUESTION", "questions", question.id, question.topicTag, "HIGH", "Menghapus soal '${question.prompt.take(60)}'.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun syncBuiltinQuestionsForLevel(
        actor: StaffProfile,
        level: CareerLevel,
        testType: TestType,
        quizId: String
    ): Result<Int> {
        return try {
            requireActorUid()
            val bank = when (level) {
                CareerLevel.COOK_HELPER -> if (testType == TestType.PRE_TEST) AssessmentBankHelper.preTest else AssessmentBankHelper.postTest
                CareerLevel.COOK -> if (testType == TestType.PRE_TEST) AssessmentBankCook.preTest else AssessmentBankCook.postTest
                CareerLevel.LEADER_COOK -> if (testType == TestType.PRE_TEST) AssessmentBankLeader.preTest else AssessmentBankLeader.postTest
            }
            var count = 0
            bank.forEach { q ->
                val docId = cleanId(q.id, "q")
                val ref = db.collection("questions").document(docId)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "quizId" to quizId,
                            "levelId" to level.id,
                            "testType" to testType.id,
                            "format" to q.format.name,
                            "domain" to q.domain.name,
                            "topicTag" to q.topicTag.take(80),
                            "visualCue" to (q.visualCue ?: "").take(200),
                            "prompt" to q.prompt.take(600),
                            "options" to q.options.take(6),
                            "correctIndex" to q.correctIndex.toLong().coerceIn(0L, (q.options.size - 1).coerceAtLeast(0).toLong()),
                            "explanation" to q.explanation.take(600),
                            "foodSafetyPrinciple" to q.foodSafetyPrinciple.take(240),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    count++
                }
            }
            logAudit(actor, "SYNC_QUESTION_BANK", "questions", "${level.id}_${testType.id}", "${level.title} ${testType.label}", "MEDIUM", "Sinkronisasi $count soal bawaan ke Firestore.")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "questions")
            Result.failure(e)
        }
    }

    // --- Roles & Permissions CRUD ---
    suspend fun saveRoleAndPermissions(
        actor: StaffProfile,
        roleDef: RoleDefinition,
        perms: RolePermissions
    ): Result<Unit> {
        val roleKey = cleanId(roleDef.roleKey.uppercase(), "ROLE")
        return try {
            requireActorUid()
            if (roleKey == "OWNER") {
                return Result.failure(IllegalStateException("Role OWNER selalu memiliki seluruh hak akses penuh dan dilindungi sistem."))
            }
            val roleRef = db.collection("roles").document(roleKey)
            val roleSnap = roleRef.get().await()
            if (roleSnap.exists()) {
                roleRef.update(
                    mapOf(
                        "name" to roleDef.name.trim().ifBlank { roleKey }.take(60),
                        "description" to roleDef.description.trim().take(240),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                roleRef.set(
                    mapOf(
                        "roleKey" to roleKey,
                        "name" to roleDef.name.trim().ifBlank { roleKey }.take(60),
                        "description" to roleDef.description.trim().take(240),
                        "systemProtected" to (roleKey in listOf("OWNER", "ADMIN", "MANAGER", "STAFF")),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val permRef = db.collection("permissions").document(roleKey)
            val permSnap = permRef.get().await()
            val payload = mapOf(
                "roleKey" to roleKey,
                "usersCrud" to perms.usersCrud,
                "outletsCrud" to perms.outletsCrud,
                "modulesCrud" to perms.modulesCrud,
                "quizzesCrud" to perms.quizzesCrud,
                "designConfig" to perms.designConfig,
                "rolesCrud" to perms.rolesCrud,
                "permissionsConfig" to perms.permissionsConfig,
                "reportsView" to perms.reportsView,
                "backupRestore" to perms.backupRestore,
                "systemSettings" to perms.systemSettings,
                "auditLogView" to perms.auditLogView,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (permSnap.exists()) permRef.update(payload).await() else permRef.set(payload).await()

            logAudit(actor, "UPDATE_ROLE_PERM", "roles", roleKey, roleDef.name, "HIGH", "Mengatur role $roleKey dan matriks izin akses.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "roles/$roleKey")
            Result.failure(e)
        }
    }

    suspend fun deleteRole(actor: StaffProfile, roleDef: RoleDefinition): Result<Unit> {
        val roleKey = roleDef.roleKey.ifBlank { roleDef.id }
        return try {
            requireActorUid()
            if (roleKey in listOf("OWNER", "ADMIN", "MANAGER", "STAFF") || roleDef.systemProtected) {
                return Result.failure(IllegalStateException("Role inti sistem ($roleKey) tidak dapat dihapus."))
            }
            db.collection("roles").document(roleKey).delete().await()
            db.collection("permissions").document(roleKey).delete().await()
            logAudit(actor, "DELETE_ROLE", "roles", roleKey, roleDef.name, "CRITICAL", "Menghapus role kustom $roleKey.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "roles/$roleKey")
            Result.failure(e)
        }
    }

    // --- System Settings & Design ---
    suspend fun saveThemeConfig(actor: StaffProfile, config: SystemSettingDocument): Result<Unit> {
        val path = "system_settings/theme_config"
        return try {
            requireActorUid()
            val palette = if (config.primaryPalette in listOf("MINT", "OCEAN", "TERRACOTTA", "INDIGO", "SLATE")) config.primaryPalette else "MINT"
            db.collection("system_settings").document("theme_config").set(
                mapOf(
                    "settingType" to "THEME_CONFIG",
                    "brandName" to config.brandName.trim().ifBlank { "RESTO LEARNING CENTER" }.take(60),
                    "controlCenterTitle" to config.controlCenterTitle.trim().ifBlank { "OWNER CONTROL CENTER" }.take(80),
                    "heroTitle" to config.heroTitle.trim().take(100),
                    "heroSubtitle" to config.heroSubtitle.trim().take(160),
                    "primaryPalette" to palette,
                    "cardRadiusDp" to config.cardRadiusDp.coerceIn(8L, 32L),
                    "darkModeDefault" to config.darkModeDefault,
                    "updatedBy" to actor.displayName.ifBlank { "Owner" }.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit(actor, "UPDATE_DESIGN", "system_settings", "theme_config", palette, "MEDIUM", "Mengubah desain aplikasi: palet $palette, radius ${config.cardRadiusDp}dp, brand ${config.brandName}.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfig(actor: StaffProfile, config: SystemSettingDocument): Result<Unit> {
        val path = "system_settings/app_config"
        return try {
            requireActorUid()
            db.collection("system_settings").document("app_config").set(
                mapOf(
                    "settingType" to "APP_CONFIG",
                    "maintenanceMode" to config.maintenanceMode,
                    "defaultPassingScore" to config.defaultPassingScore.coerceIn(50L, 100L),
                    "autoBackupBeforeDelete" to config.autoBackupBeforeDelete,
                    "simulationEnabled" to config.simulationEnabled,
                    "trainerModeDefault" to config.trainerModeDefault,
                    "updatedBy" to actor.displayName.ifBlank { "Owner" }.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit(actor, "UPDATE_SETTINGS", "system_settings", "app_config", "App Config", "HIGH", "Mengubah konfigurasi sistem: maintenance=${config.maintenanceMode}, passing=${config.defaultPassingScore}%.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Backup & Restore ---
    suspend fun createBackup(actor: StaffProfile, reason: String): Result<Unit> {
        return try {
            requireActorUid()
            val backupId = createBackupInternal(actor, reason)
            logAudit(actor, "CREATE_BACKUP", "backups", backupId, reason, "HIGH", "Membuat snapshot backup database: $reason")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "backups")
            Result.failure(e)
        }
    }

    private suspend fun createBackupInternal(actor: StaffProfile, reason: String): String {
        val uid = requireActorUid()
        val collectionsToDump = listOf(
            "roles", "permissions", "outlets", "departments",
            "training_levels", "modules", "lessons", "quizzes", "questions", "system_settings"
        )
        val rootJson = JSONObject()
        val counts = mutableListOf<String>()
        collectionsToDump.forEach { colName ->
            val snap = db.collection(colName).get().await()
            val arr = JSONArray()
            snap.documents.forEach { doc ->
                val obj = JSONObject()
                obj.put("_docId", doc.id)
                val fields = JSONObject()
                doc.data?.forEach { (k, v) ->
                    if (k != "createdAt" && k != "updatedAt") {
                        fields.put(k, toJsonValue(v))
                    }
                }
                obj.put("data", fields)
                arr.put(obj)
            }
            rootJson.put(colName, arr)
            counts.add("$colName:${arr.length()}")
        }
        val payload = rootJson.toString().take(395000)
        val docRef = db.collection("backups").document()
        docRef.set(
            mapOf(
                "createdByUid" to uid,
                "createdByName" to actor.displayName.ifBlank { "Owner" }.take(80),
                "reason" to reason.trim().ifBlank { "Backup Manual" }.take(200),
                "summaryCounts" to counts.joinToString(", ").take(300),
                "payloadJson" to payload,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        return docRef.id
    }

    suspend fun restoreBackup(actor: StaffProfile, backup: DatabaseBackup): Result<Unit> {
        return try {
            requireActorUid()
            // Safety snapshot of current state before overwriting
            createBackupInternal(actor, "Pre-restore safety snapshot sebelum restore '${backup.reason}'")

            val rootJson = JSONObject(backup.payloadJson)
            val cols = rootJson.keys()
            var restoredDocs = 0
            while (cols.hasNext()) {
                val colName = cols.next()
                val arr = rootJson.optJSONArray(colName) ?: continue
                for (i in 0 until arr.length()) {
                    val entry = arr.optJSONObject(i) ?: continue
                    val docId = entry.optString("_docId")
                    val dataJson = entry.optJSONObject("data") ?: continue
                    if (docId.isBlank()) continue
                    if ((colName == "roles" || colName == "permissions") && docId == "OWNER") continue

                    val map = mutableMapOf<String, Any>()
                    val keys = dataJson.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = dataJson.get(k)
                        if (v is JSONArray) {
                            val list = mutableListOf<String>()
                            for (j in 0 until v.length()) {
                                list.add(v.optString(j))
                            }
                            map[k] = list
                        } else if (v is Number) {
                            map[k] = v.toLong()
                        } else if (v is Boolean) {
                            map[k] = v
                        } else {
                            map[k] = v.toString()
                        }
                    }
                    val docRef = db.collection(colName).document(docId)
                    val existingSnap = docRef.get().await()
                    map["updatedAt"] = FieldValue.serverTimestamp()
                    if (existingSnap.exists()) {
                        map.remove("createdAt")
                        if (colName == "roles") {
                            map.remove("roleKey")
                            map.remove("systemProtected")
                        }
                        if (colName == "training_levels") {
                            map.remove("levelKey")
                        }
                        docRef.update(map).await()
                    } else {
                        if (colName in listOf("roles", "outlets", "departments", "training_levels", "modules", "lessons", "quizzes", "questions")) {
                            map["createdAt"] = FieldValue.serverTimestamp()
                        }
                        docRef.set(map).await()
                    }
                    restoredDocs++
                }
            }
            logAudit(
                actor,
                "RESTORE_DATABASE",
                "backups",
                backup.id,
                backup.reason,
                "CRITICAL",
                "Berhasil memulihkan $restoredDocs dokumen dari backup '${backup.reason}'."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "backups/${backup.id}")
            Result.failure(e)
        }
    }

    private fun toJsonValue(value: Any?): Any {
        return when (value) {
            is List<*> -> JSONArray(value.map { it?.toString().orEmpty() })
            is Number, is Boolean, is String -> value
            else -> value?.toString().orEmpty()
        }
    }

    // --- Initial Seeding ---
    suspend fun seedInitialCatalogIfEmpty(actor: StaffProfile): Result<Unit> {
        return try {
            requireActorUid()
            // 1. Roles & Permissions
            val defaultRoles = listOf(
                RoleDefinition(roleKey = "OWNER", name = "Owner Super Admin", description = "Kendali penuh seluruh sistem, user, outlet, materi, desain, role & backup", systemProtected = true),
                RoleDefinition(roleKey = "ADMIN", name = "Administrator LMS", description = "Mengelola user non-owner, outlet, materi, ujian & laporan", systemProtected = true),
                RoleDefinition(roleKey = "MANAGER", name = "Outlet / Kitchen Manager", description = "Mengelola materi, ujian dan memantau laporan performa tim", systemProtected = true),
                RoleDefinition(roleKey = "STAFF", name = "Karyawan Restoran", description = "Mengikuti pembelajaran, simulasi dan ujian Pre/Post-Test", systemProtected = true)
            )
            defaultRoles.forEach { role ->
                val ref = db.collection("roles").document(role.roleKey)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "roleKey" to role.roleKey,
                            "name" to role.name,
                            "description" to role.description,
                            "systemProtected" to role.systemProtected,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                val permRef = db.collection("permissions").document(role.roleKey)
                if (!permRef.get().await().exists()) {
                    val p = RolePermissions.defaultForRole(role.roleKey)
                    permRef.set(
                        mapOf(
                            "roleKey" to p.roleKey,
                            "usersCrud" to p.usersCrud,
                            "outletsCrud" to p.outletsCrud,
                            "modulesCrud" to p.modulesCrud,
                            "quizzesCrud" to p.quizzesCrud,
                            "designConfig" to p.designConfig,
                            "rolesCrud" to p.rolesCrud,
                            "permissionsConfig" to p.permissionsConfig,
                            "reportsView" to p.reportsView,
                            "backupRestore" to p.backupRestore,
                            "systemSettings" to p.systemSettings,
                            "auditLogView" to p.auditLogView,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 2. Outlets
            val defaultOutlets = listOf(
                Outlet(id = "outlet_pusat", code = "HQ-01", name = "Outlet Pusat Jakarta", city = "Jakarta Pusat", region = "Jabodetabek", managerTitle = "Head Chef & Area Manager", status = "ACTIVE"),
                Outlet(id = "outlet_jkt_selatan", code = "JKS-02", name = "Outlet Kemang Flagship", city = "Jakarta Selatan", region = "Jabodetabek", managerTitle = "Store Manager", status = "ACTIVE"),
                Outlet(id = "outlet_bandung", code = "BDG-03", name = "Outlet Dago Bandung", city = "Bandung", region = "Jawa Barat", managerTitle = "Outlet Supervisor", status = "ACTIVE")
            )
            defaultOutlets.forEach { o ->
                val ref = db.collection("outlets").document(o.id)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "code" to o.code,
                            "name" to o.name,
                            "city" to o.city,
                            "region" to o.region,
                            "managerTitle" to o.managerTitle,
                            "status" to o.status,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 3. Departments
            val defaultDepts = listOf(
                Department(id = "dept_kitchen", code = "KIT", name = "Kitchen", description = "Produksi makanan, food safety, HACCP & CCP", status = "ACTIVE"),
                Department(id = "dept_service", code = "SRV", name = "Service", description = "Pelayanan tamu, food handling & alergen meja", status = "ACTIVE"),
                Department(id = "dept_cashier", code = "CSH", name = "Cashier", description = "Transaksi POS, kebersihan area depan & hospitality", status = "ACTIVE"),
                Department(id = "dept_bar", code = "BAR", name = "Bar", description = "Beverage prep, ice hygiene, garnish & sanitasi bar", status = "ACTIVE")
            )
            defaultDepts.forEach { d ->
                val ref = db.collection("departments").document(d.id)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "code" to d.code,
                            "name" to d.name,
                            "description" to d.description,
                            "status" to d.status,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 4. Training Levels
            CareerLevel.entries.forEach { lvl ->
                val ref = db.collection("training_levels").document(lvl.id)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "levelKey" to lvl.id,
                            "orderIndex" to lvl.orderIndex.toLong(),
                            "title" to lvl.title,
                            "subtitle" to lvl.subtitle,
                            "themeSummary" to lvl.themeSummary,
                            "passingScore" to 80L,
                            "status" to "ACTIVE",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 5. Modules & sample lessons from CurriculumRepository
            val existingModules = db.collection("modules").limit(1).get().await()
            if (existingModules.isEmpty) {
                CurriculumRepository.learningTopics.forEachIndexed { index, topic ->
                    val modId = cleanId(topic.id, "mod")
                    db.collection("modules").document(modId).set(
                        mapOf(
                            "levelId" to topic.level.id,
                            "department" to "Kitchen",
                            "moduleCode" to topic.moduleCode,
                            "title" to topic.title,
                            "summary" to topic.summary,
                            "whyItMatters" to topic.whyItMatters,
                            "howToDoIt" to topic.howToDoIt,
                            "riskIfWrong" to topic.riskIfWrong,
                            "bpomOrSkkniRef" to topic.bpomOrSkkniRef,
                            "status" to "PUBLISHED",
                            "orderIndex" to index.toLong(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    db.collection("lessons").document("les_$modId").set(
                        mapOf(
                            "moduleId" to modId,
                            "title" to "Panduan Praktis: ${topic.title}",
                            "contentType" to "TEXT",
                            "contentBody" to "${topic.whyItMatters}\n\nLangkah:\n${topic.howToDoIt.joinToString("\n• ", prefix = "• ")}",
                            "mediaUrl" to "",
                            "durationMinutes" to 10L,
                            "orderIndex" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 6. Quizzes
            val existingQuizzes = db.collection("quizzes").limit(1).get().await()
            if (existingQuizzes.isEmpty) {
                CareerLevel.entries.forEach { lvl ->
                    TestType.entries.forEach { tt ->
                        val qId = "quiz_${lvl.id}_${tt.id.lowercase()}"
                        db.collection("quizzes").document(qId).set(
                            mapOf(
                                "title" to "${tt.label} — ${lvl.title}",
                                "levelId" to lvl.id,
                                "moduleId" to "",
                                "testType" to tt.id,
                                "passingScore" to 80L,
                                "timeLimitMinutes" to 20L,
                                "status" to "ACTIVE",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            // 7. System Settings
            val themeRef = db.collection("system_settings").document("theme_config")
            if (!themeRef.get().await().exists()) {
                themeRef.set(
                    mapOf(
                        "settingType" to "THEME_CONFIG",
                        "brandName" to "RESTO LEARNING CENTER",
                        "controlCenterTitle" to "OWNER CONTROL CENTER",
                        "heroTitle" to "Kuasai Food Safety, HACCP & FAT TOM",
                        "heroSubtitle" to "Pusat kendali seluruh sistem training restoran",
                        "primaryPalette" to "MINT",
                        "cardRadiusDp" to 20L,
                        "darkModeDefault" to false,
                        "updatedBy" to actor.displayName.ifBlank { "Owner" }.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val appRef = db.collection("system_settings").document("app_config")
            if (!appRef.get().await().exists()) {
                appRef.set(
                    mapOf(
                        "settingType" to "APP_CONFIG",
                        "maintenanceMode" to false,
                        "defaultPassingScore" to 80L,
                        "autoBackupBeforeDelete" to true,
                        "simulationEnabled" to true,
                        "trainerModeDefault" to false,
                        "updatedBy" to actor.displayName.ifBlank { "Owner" }.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            logAudit(actor, "SEED_INITIAL_SYSTEM", "system_settings", "init", "Resto Learning Center", "MEDIUM", "Inisialisasi data awal Owner Control Center (roles, outlets, departments, levels, modules, quizzes, settings).")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "system_settings")
            Result.failure(e)
        }
    }
}
