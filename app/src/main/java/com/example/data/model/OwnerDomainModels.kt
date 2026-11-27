package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OwnerMenuSection(
    val title: String,
    val subtitle: String,
    val permKey: String
) {
    OVERVIEW("Overview", "Ringkasan KPI & Kontrol Owner", "reportsView"),
    USERS("User Management", "Kelola akun, role & outlet karyawan", "usersCrud"),
    MODULES("Materi Training", "Kelola modul & lesson pembelajaran", "modulesCrud"),
    QUIZZES("Pre-test & Post-test", "Kelola ujian & bank soal", "quizzesCrud"),
    OUTLETS("Outlet Management", "Kelola cabang restoran & departemen", "outletsCrud"),
    LEVELS("Jenjang Training", "Kelola level karier & passing score", "modulesCrud"),
    ANALYTICS("Laporan & Analitik", "Performa outlet, departemen & ujian", "reportsView"),
    DESIGN("Desain & Tampilan", "Tema warna, branding & radius kartu", "designConfig"),
    ROLES("Role & Permissions", "Buat role baru & atur izin akses", "rolesCrud"),
    SETTINGS("System Settings", "Konfigurasi sistem, backup & restore", "systemSettings"),
    AUDIT_LOG("Audit Log", "Riwayat perubahan data & aksi berisiko", "auditLogView")
}

@Keep
@IgnoreExtraProperties
data class RoleDefinition(
    @DocumentId val id: String = "",
    val roleKey: String = "",
    val name: String = "",
    val description: String = "",
    val systemProtected: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RolePermissions(
    @DocumentId val id: String = "",
    val roleKey: String = "STAFF",
    val usersCrud: Boolean = false,
    val outletsCrud: Boolean = false,
    val modulesCrud: Boolean = false,
    val quizzesCrud: Boolean = false,
    val designConfig: Boolean = false,
    val rolesCrud: Boolean = false,
    val permissionsConfig: Boolean = false,
    val reportsView: Boolean = false,
    val backupRestore: Boolean = false,
    val systemSettings: Boolean = false,
    val auditLogView: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasPermission(permKey: String): Boolean {
        if (roleKey == "OWNER") return true
        return when (permKey) {
            "usersCrud" -> usersCrud
            "outletsCrud" -> outletsCrud
            "modulesCrud" -> modulesCrud
            "quizzesCrud" -> quizzesCrud
            "designConfig" -> designConfig
            "rolesCrud" -> rolesCrud
            "permissionsConfig" -> permissionsConfig
            "reportsView" -> reportsView
            "backupRestore" -> backupRestore
            "systemSettings" -> systemSettings
            "auditLogView" -> auditLogView
            else -> false
        }
    }

    fun hasAnyControlAccess(): Boolean {
        return roleKey == "OWNER" ||
            usersCrud || outletsCrud || modulesCrud || quizzesCrud ||
            designConfig || rolesCrud || permissionsConfig ||
            reportsView || backupRestore || systemSettings || auditLogView
    }

    companion object {
        fun fullOwner(): RolePermissions = RolePermissions(
            id = "OWNER",
            roleKey = "OWNER",
            usersCrud = true,
            outletsCrud = true,
            modulesCrud = true,
            quizzesCrud = true,
            designConfig = true,
            rolesCrud = true,
            permissionsConfig = true,
            reportsView = true,
            backupRestore = true,
            systemSettings = true,
            auditLogView = true
        )

        fun defaultForRole(roleKey: String): RolePermissions = when (roleKey.uppercase()) {
            "OWNER" -> fullOwner()
            "ADMIN" -> RolePermissions(
                id = "ADMIN",
                roleKey = "ADMIN",
                usersCrud = true,
                outletsCrud = true,
                modulesCrud = true,
                quizzesCrud = true,
                designConfig = false,
                rolesCrud = false,
                permissionsConfig = false,
                reportsView = true,
                backupRestore = false,
                systemSettings = false,
                auditLogView = true
            )
            "MANAGER" -> RolePermissions(
                id = "MANAGER",
                roleKey = "MANAGER",
                usersCrud = false,
                outletsCrud = false,
                modulesCrud = true,
                quizzesCrud = true,
                reportsView = true,
                auditLogView = false
            )
            else -> RolePermissions(id = roleKey, roleKey = roleKey)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class Outlet(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val city: String = "",
    val region: String = "",
    val managerTitle: String = "Outlet Manager",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Department(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrainingLevelConfig(
    @DocumentId val id: String = "",
    val levelKey: String = "",
    val orderIndex: Long = 1L,
    val title: String = "",
    val subtitle: String = "",
    val themeSummary: String = "",
    val passingScore: Long = 80L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrainingModuleConfig(
    @DocumentId val id: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val department: String = "Kitchen",
    val moduleCode: String = "",
    val title: String = "",
    val summary: String = "",
    val whyItMatters: String = "",
    val howToDoIt: List<String> = emptyList(),
    val riskIfWrong: String = "",
    val bpomOrSkkniRef: String = "",
    val status: String = "PUBLISHED",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonItem(
    @DocumentId val id: String = "",
    val moduleId: String = "",
    val title: String = "",
    val contentType: String = "TEXT", // TEXT, VIDEO, IMAGE, SIMULATION
    val contentBody: String = "",
    val mediaUrl: String = "",
    val durationMinutes: Long = 10L,
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizConfig(
    @DocumentId val id: String = "",
    val title: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val moduleId: String = "",
    val testType: String = TestType.PRE_TEST.id,
    val passingScore: Long = 80L,
    val timeLimitMinutes: Long = 20L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestionConfig(
    @DocumentId val id: String = "",
    val quizId: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val testType: String = TestType.PRE_TEST.id,
    val format: String = QuestionFormat.MULTIPLE_CHOICE.name,
    val domain: String = CompetencyDomain.FOOD_SAFETY.name,
    val topicTag: String = "",
    val visualCue: String = "",
    val prompt: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val foodSafetyPrinciple: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val outletId: String = "outlet_pusat",
    val department: String = "Kitchen",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val testType: String = TestType.PRE_TEST.id,
    val scorePercent: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 15L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningProgressRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val outletId: String = "outlet_pusat",
    val department: String = "Kitchen",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val completedModulesCount: Long = 0L,
    val completedSimulationsCount: Long = 0L,
    val preTestScore: Long = -1L,
    val postTestScore: Long = -1L,
    val readinessStatus: String = "BELUM_SIAP",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorRole: String = "OWNER",
    val actionType: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val targetLabel: String = "",
    val riskLevel: String = "LOW", // LOW, MEDIUM, HIGH, CRITICAL
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SystemSettingDocument(
    @DocumentId val id: String = "",
    val settingType: String = "THEME_CONFIG",
    val brandName: String = "RESTO LEARNING CENTER",
    val controlCenterTitle: String = "OWNER CONTROL CENTER",
    val heroTitle: String = "Kuasai Food Safety, HACCP & FAT TOM",
    val heroSubtitle: String = "Pusat kendali seluruh sistem training restoran",
    val primaryPalette: String = "MINT", // MINT, OCEAN, TERRACOTTA, INDIGO, SLATE
    val cardRadiusDp: Long = 20L,
    val darkModeDefault: Boolean = false,
    val maintenanceMode: Boolean = false,
    val defaultPassingScore: Long = 80L,
    val autoBackupBeforeDelete: Boolean = true,
    val simulationEnabled: Boolean = true,
    val trainerModeDefault: Boolean = false,
    val updatedBy: String = "System",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DatabaseBackup(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    val reason: String = "",
    val summaryCounts: String = "",
    val payloadJson: String = "{}",
    @ServerTimestamp val createdAt: Timestamp? = null
)
