package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.OwnerControlRepository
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OwnerControlUiState(
    val actor: StaffProfile = StaffProfile(),
    val permissions: RolePermissions = RolePermissions(),
    val users: List<StaffProfile> = emptyList(),
    val roles: List<RoleDefinition> = emptyList(),
    val rolePermissionsList: List<RolePermissions> = emptyList(),
    val outlets: List<Outlet> = emptyList(),
    val departments: List<Department> = emptyList(),
    val trainingLevels: List<TrainingLevelConfig> = emptyList(),
    val modules: List<TrainingModuleConfig> = emptyList(),
    val lessons: List<LessonItem> = emptyList(),
    val quizzes: List<QuizConfig> = emptyList(),
    val questions: List<QuizQuestionConfig> = emptyList(),
    val quizResults: List<QuizResultRecord> = emptyList(),
    val learningProgressRecords: List<LearningProgressRecord> = emptyList(),
    val auditLogs: List<AuditLogEntry> = emptyList(),
    val backups: List<DatabaseBackup> = emptyList(),
    val themeConfig: SystemSettingDocument = SystemSettingDocument(id = "theme_config", settingType = "THEME_CONFIG"),
    val appConfig: SystemSettingDocument = SystemSettingDocument(id = "app_config", settingType = "APP_CONFIG")
)

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerControlViewModel(
    private val ownerRepo: OwnerControlRepository,
    actorProfileFlow: StateFlow<StaffProfile?>,
    permissionsFlow: StateFlow<RolePermissions>,
    themeConfigFlow: StateFlow<SystemSettingDocument>,
    appConfigFlow: StateFlow<SystemSettingDocument>
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var didAutoSeed = false

    private val usersFlow: Flow<List<StaffProfile>> = permissionsFlow.flatMapLatest { perms ->
        if (perms.usersCrud || perms.reportsView) ownerRepo.observeUsers() else flowOf(emptyList())
    }

    private val quizResultsFlow: Flow<List<QuizResultRecord>> = permissionsFlow.flatMapLatest { perms ->
        if (perms.reportsView) ownerRepo.observeQuizResults() else flowOf(emptyList())
    }

    private val progressRecordsFlow: Flow<List<LearningProgressRecord>> = permissionsFlow.flatMapLatest { perms ->
        if (perms.reportsView) ownerRepo.observeLearningProgressRecords() else flowOf(emptyList())
    }

    private val auditLogsFlow: Flow<List<AuditLogEntry>> = permissionsFlow.flatMapLatest { perms ->
        if (perms.auditLogView) ownerRepo.observeAuditLogs() else flowOf(emptyList())
    }

    private val backupsFlow: Flow<List<DatabaseBackup>> = permissionsFlow.flatMapLatest { perms ->
        if (perms.backupRestore) ownerRepo.observeBackups() else flowOf(emptyList())
    }

    private val catalogFlow = combine(
        ownerRepo.observeRoles(),
        ownerRepo.observePermissions(),
        ownerRepo.observeOutlets(),
        ownerRepo.observeDepartments(),
        ownerRepo.observeTrainingLevels(),
        ownerRepo.observeModules(),
        ownerRepo.observeLessons(),
        ownerRepo.observeQuizzes(),
        ownerRepo.observeQuestions()
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        CatalogSlice(
            roles = arr[0] as List<RoleDefinition>,
            perms = arr[1] as List<RolePermissions>,
            outlets = arr[2] as List<Outlet>,
            departments = arr[3] as List<Department>,
            levels = arr[4] as List<TrainingLevelConfig>,
            modules = arr[5] as List<TrainingModuleConfig>,
            lessons = arr[6] as List<LessonItem>,
            quizzes = arr[7] as List<QuizConfig>,
            questions = arr[8] as List<QuizQuestionConfig>
        )
    }

    private val governanceFlow = combine(
        usersFlow,
        quizResultsFlow,
        progressRecordsFlow,
        auditLogsFlow,
        backupsFlow
    ) { users, results, progress, logs, backups ->
        GovernanceSlice(users, results, progress, logs, backups)
    }

    val uiState: StateFlow<OwnerControlUiState> = combine(
        actorProfileFlow,
        permissionsFlow,
        themeConfigFlow,
        appConfigFlow,
        catalogFlow,
        governanceFlow
    ) { arr ->
        val actor = (arr[0] as? StaffProfile) ?: StaffProfile()
        val perms = arr[1] as RolePermissions
        val theme = arr[2] as SystemSettingDocument
        val app = arr[3] as SystemSettingDocument
        val cat = arr[4] as CatalogSlice
        val gov = arr[5] as GovernanceSlice

        if (!didAutoSeed && actor.role == "OWNER" && (cat.roles.isEmpty() || cat.outlets.isEmpty())) {
            didAutoSeed = true
            seedInitialCatalog(actor, silent = true)
        }

        OwnerControlUiState(
            actor = actor,
            permissions = perms,
            users = gov.users,
            roles = cat.roles,
            rolePermissionsList = cat.perms,
            outlets = cat.outlets,
            departments = cat.departments,
            trainingLevels = cat.levels,
            modules = cat.modules,
            lessons = cat.lessons,
            quizzes = cat.quizzes,
            questions = cat.questions,
            quizResults = gov.results,
            learningProgressRecords = gov.progress,
            auditLogs = gov.logs,
            backups = gov.backups,
            themeConfig = theme,
            appConfig = app
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = OwnerControlUiState()
    )

    fun clearMessage() {
        _actionMessage.value = null
    }

    private fun seedInitialCatalog(actor: StaffProfile, silent: Boolean = false) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = ownerRepo.seedInitialCatalogIfEmpty(actor)
            _isBusy.value = false
            if (!silent || res.isFailure) {
                _actionMessage.value = if (res.isSuccess) {
                    "Katalog awal Resto Learning Center berhasil disinkronkan"
                } else {
                    res.exceptionOrNull()?.message ?: "Gagal menyinkronkan katalog awal"
                }
            }
        }
    }

    fun triggerSeedCatalog() {
        seedInitialCatalog(uiState.value.actor, silent = false)
    }

    fun saveUser(target: StaffProfile, isNew: Boolean) = runAction(
        successMsg = if (isNew) "User '${target.displayName}' ditambahkan" else "Data user '${target.displayName}' diperbarui"
    ) {
        ownerRepo.saveUser(uiState.value.actor, target, isNew)
    }

    fun deleteUser(target: StaffProfile) = runAction(
        successMsg = "User '${target.displayName}' berhasil dihapus & dicatat di Audit Log"
    ) {
        ownerRepo.deleteUser(
            actor = uiState.value.actor,
            target = target,
            autoBackupBeforeDelete = uiState.value.appConfig.autoBackupBeforeDelete
        )
    }

    fun saveOutlet(outlet: Outlet) = runAction("Outlet '${outlet.name}' tersimpan") {
        ownerRepo.saveOutlet(uiState.value.actor, outlet)
    }

    fun deleteOutlet(outlet: Outlet) = runAction("Outlet '${outlet.name}' dihapus") {
        ownerRepo.deleteOutlet(uiState.value.actor, outlet)
    }

    fun saveDepartment(dept: Department) = runAction("Departemen '${dept.name}' tersimpan") {
        ownerRepo.saveDepartment(uiState.value.actor, dept)
    }

    fun deleteDepartment(dept: Department) = runAction("Departemen '${dept.name}' dihapus") {
        ownerRepo.deleteDepartment(uiState.value.actor, dept)
    }

    fun saveTrainingLevel(level: TrainingLevelConfig) = runAction("Jenjang '${level.title}' tersimpan") {
        ownerRepo.saveTrainingLevel(uiState.value.actor, level)
    }

    fun deleteTrainingLevel(level: TrainingLevelConfig) = runAction("Jenjang '${level.title}' dihapus") {
        ownerRepo.deleteTrainingLevel(uiState.value.actor, level)
    }

    fun saveModule(module: TrainingModuleConfig) = runAction("Modul '${module.title}' tersimpan") {
        ownerRepo.saveModule(uiState.value.actor, module)
    }

    fun deleteModule(module: TrainingModuleConfig) = runAction("Modul '${module.title}' dihapus") {
        ownerRepo.deleteModule(
            actor = uiState.value.actor,
            module = module,
            autoBackup = uiState.value.appConfig.autoBackupBeforeDelete
        )
    }

    fun saveLesson(lesson: LessonItem) = runAction("Lesson '${lesson.title}' tersimpan") {
        ownerRepo.saveLesson(uiState.value.actor, lesson)
    }

    fun deleteLesson(lesson: LessonItem) = runAction("Lesson '${lesson.title}' dihapus") {
        ownerRepo.deleteLesson(uiState.value.actor, lesson)
    }

    fun saveQuiz(quiz: QuizConfig) = runAction("Ujian '${quiz.title}' tersimpan") {
        ownerRepo.saveQuiz(uiState.value.actor, quiz)
    }

    fun deleteQuiz(quiz: QuizConfig) = runAction("Ujian '${quiz.title}' dihapus") {
        ownerRepo.deleteQuiz(
            actor = uiState.value.actor,
            quiz = quiz,
            autoBackup = uiState.value.appConfig.autoBackupBeforeDelete
        )
    }

    fun saveQuestion(question: QuizQuestionConfig) = runAction("Soal ujian berhasil disimpan") {
        ownerRepo.saveQuestion(uiState.value.actor, question)
    }

    fun deleteQuestion(question: QuizQuestionConfig) = runAction("Soal ujian berhasil dihapus") {
        ownerRepo.deleteQuestion(uiState.value.actor, question)
    }

    fun syncBuiltinQuestions(level: CareerLevel, testType: TestType, quizId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = ownerRepo.syncBuiltinQuestionsForLevel(uiState.value.actor, level, testType, quizId)
            _isBusy.value = false
            _actionMessage.value = res.fold(
                onSuccess = { count -> "$count soal bawaan ${level.title} (${testType.label}) disinkronkan" },
                onFailure = { err -> err.message ?: "Gagal menyinkronkan soal" }
            )
        }
    }

    fun saveRoleAndPermissions(roleDef: RoleDefinition, perms: RolePermissions) = runAction(
        "Role '${roleDef.roleKey}' & izin akses diperbarui"
    ) {
        ownerRepo.saveRoleAndPermissions(uiState.value.actor, roleDef, perms)
    }

    fun deleteRole(roleDef: RoleDefinition) = runAction("Role '${roleDef.roleKey}' dihapus") {
        ownerRepo.deleteRole(uiState.value.actor, roleDef)
    }

    fun saveThemeConfig(config: SystemSettingDocument) = runAction("Desain & tampilan aplikasi diperbarui") {
        ownerRepo.saveThemeConfig(uiState.value.actor, config)
    }

    fun saveAppConfig(config: SystemSettingDocument) = runAction("Pengaturan sistem diperbarui") {
        ownerRepo.saveAppConfig(uiState.value.actor, config)
    }

    fun createBackup(reason: String) = runAction("Snapshot backup database berhasil dibuat") {
        ownerRepo.createBackup(uiState.value.actor, reason)
    }

    fun restoreBackup(backup: DatabaseBackup) = runAction("Database berhasil dipulihkan dari '${backup.reason}'") {
        ownerRepo.restoreBackup(uiState.value.actor, backup)
    }

    private fun runAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            _actionMessage.value = if (res.isSuccess) {
                successMsg
            } else {
                res.exceptionOrNull()?.message ?: "Terjadi kesalahan saat menyimpan ke server"
            }
        }
    }

    private data class CatalogSlice(
        val roles: List<RoleDefinition>,
        val perms: List<RolePermissions>,
        val outlets: List<Outlet>,
        val departments: List<Department>,
        val levels: List<TrainingLevelConfig>,
        val modules: List<TrainingModuleConfig>,
        val lessons: List<LessonItem>,
        val quizzes: List<QuizConfig>,
        val questions: List<QuizQuestionConfig>
    )

    private data class GovernanceSlice(
        val users: List<StaffProfile>,
        val results: List<QuizResultRecord>,
        val progress: List<LearningProgressRecord>,
        val logs: List<AuditLogEntry>,
        val backups: List<DatabaseBackup>
    )
}
