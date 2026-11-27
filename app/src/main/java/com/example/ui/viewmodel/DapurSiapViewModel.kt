package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.AssessmentBankCook
import com.example.data.content.AssessmentBankHelper
import com.example.data.content.AssessmentBankLeader
import com.example.data.firebase.DapurSiapRepository
import com.example.data.model.AssessmentQuestion
import com.example.data.model.CareerLevel
import com.example.data.model.CompetencyDomain
import com.example.data.model.CustomAssessment
import com.example.data.model.LessonItem
import com.example.data.model.LevelProgress
import com.example.data.model.QuestionFormat
import com.example.data.model.QuizConfig
import com.example.data.model.QuizQuestionConfig
import com.example.data.model.RolePermissions
import com.example.data.model.SimulationLog
import com.example.data.model.StaffProfile
import com.example.data.model.SystemSettingDocument
import com.example.data.model.TestAttempt
import com.example.data.model.TestType
import com.example.data.model.TrainerAssessment
import com.example.data.model.TrainingLevelConfig
import com.example.data.model.TrainingModuleConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DashboardAggregate(
    val profile: StaffProfile,
    val progressByLevel: Map<String, LevelProgress>,
    val testAttempts: List<TestAttempt>,
    val simulationLogs: List<SimulationLog>,
    val trainerAssessments: List<TrainerAssessment>,
    val customAssessments: List<CustomAssessment>
)

@OptIn(ExperimentalCoroutinesApi::class)
class DapurSiapViewModel(
    private val repository: DapurSiapRepository,
    private val currentUserId: String,
    defaultDisplayName: String,
    userEmail: String
) : ViewModel() {

    private val _selectedLevel = MutableStateFlow(CareerLevel.COOK_HELPER)
    val selectedLevel: StateFlow<CareerLevel> = _selectedLevel.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(defaultDisplayName, userEmail)
        }
    }

    val dashboardState: StateFlow<UiState<DashboardAggregate>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeLevelProgress(currentUserId),
        repository.observeTestAttempts(currentUserId),
        repository.observeSimulationLogs(currentUserId),
        repository.observeTrainerAssessments(currentUserId),
        repository.observeCustomAssessments(currentUserId)
    ) { array ->
        val profile = (array[0] as? StaffProfile) ?: StaffProfile(
            userId = currentUserId,
            displayName = "Staf Dapur"
        )
        @Suppress("UNCHECKED_CAST")
        val progressList = array[1] as List<LevelProgress>
        @Suppress("UNCHECKED_CAST")
        val attempts = array[2] as List<TestAttempt>
        @Suppress("UNCHECKED_CAST")
        val simLogs = array[3] as List<SimulationLog>
        @Suppress("UNCHECKED_CAST")
        val trainerList = array[4] as List<TrainerAssessment>
        @Suppress("UNCHECKED_CAST")
        val customList = array[5] as List<CustomAssessment>

        val map = CareerLevel.entries.associate { lvl ->
            lvl.id to (progressList.firstOrNull { it.levelId == lvl.id }
                ?: LevelProgress(userId = currentUserId, levelId = lvl.id))
        }
        DashboardAggregate(
            profile = profile,
            progressByLevel = map,
            testAttempts = attempts,
            simulationLogs = simLogs,
            trainerAssessments = trainerList,
            customAssessments = customList
        )
    }
        .map<DashboardAggregate, UiState<DashboardAggregate>> { agg ->
            UiState.Success(agg)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Gagal memuat data DapurSiap", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat data dari server"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val currentProfileFlow: StateFlow<StaffProfile?> = dashboardState
        .map { (it as? UiState.Success)?.data?.profile }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val rolePermissions: StateFlow<RolePermissions> = currentProfileFlow
        .map { it?.role ?: "STAFF" }
        .distinctUntilChanged()
        .flatMapLatest { roleKey ->
            repository.observeRolePermissions(roleKey)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = RolePermissions.defaultForRole("STAFF")
        )

    private val settingsPair = repository.observeSystemSettingsPair()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SystemSettingDocument(id = "theme_config", settingType = "THEME_CONFIG") to
                SystemSettingDocument(id = "app_config", settingType = "APP_CONFIG")
        )

    val themeConfig: StateFlow<SystemSettingDocument> = settingsPair
        .map { it.first }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            SystemSettingDocument(id = "theme_config", settingType = "THEME_CONFIG")
        )

    val appConfig: StateFlow<SystemSettingDocument> = settingsPair
        .map { it.second }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            SystemSettingDocument(id = "app_config", settingType = "APP_CONFIG")
        )

    val dynamicModules: StateFlow<List<TrainingModuleConfig>> = repository.observePublishedModules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dynamicLessons: StateFlow<List<LessonItem>> = repository.observePublishedLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeQuizzes: StateFlow<List<QuizConfig>> = repository.observeActiveQuizzes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dynamicQuestions: StateFlow<List<QuizQuestionConfig>> = repository.observeDynamicQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val trainingLevels: StateFlow<List<TrainingLevelConfig>> = repository.observeTrainingLevels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun selectLevel(level: CareerLevel) {
        _selectedLevel.value = level
        viewModelScope.launch {
            repository.updateProfileSettings(activeLevelId = level.id)
        }
    }

    fun updateProfile(displayName: String, positionTitle: String, passingScore: Long, trainerMode: Boolean) {
        viewModelScope.launch {
            val res = repository.updateProfileSettings(
                displayName = displayName,
                positionTitle = positionTitle,
                passingScore = passingScore,
                trainerModeEnabled = trainerMode
            )
            _actionMessage.value = if (res.isSuccess) {
                "Profil & pengaturan berhasil disimpan"
            } else {
                res.exceptionOrNull()?.message ?: "Gagal memperbarui profil"
            }
        }
    }

    fun questionsFor(level: CareerLevel, testType: TestType): List<AssessmentQuestion> {
        val builtin = when (level) {
            CareerLevel.COOK_HELPER -> if (testType == TestType.PRE_TEST) AssessmentBankHelper.preTest else AssessmentBankHelper.postTest
            CareerLevel.COOK -> if (testType == TestType.PRE_TEST) AssessmentBankCook.preTest else AssessmentBankCook.postTest
            CareerLevel.LEADER_COOK -> if (testType == TestType.PRE_TEST) AssessmentBankLeader.preTest else AssessmentBankLeader.postTest
        }
        val customFromDb = dynamicQuestions.value
            .filter { it.levelId == level.id && it.testType == testType.id && it.options.size >= 2 }
            .map { q ->
                AssessmentQuestion(
                    id = q.id,
                    level = CareerLevel.fromId(q.levelId),
                    testType = TestType.fromId(q.testType),
                    format = QuestionFormat.entries.firstOrNull { it.name == q.format } ?: QuestionFormat.MULTIPLE_CHOICE,
                    domain = CompetencyDomain.entries.firstOrNull { it.name == q.domain } ?: CompetencyDomain.FOOD_SAFETY,
                    topicTag = q.topicTag.ifBlank { "Umum" },
                    visualCue = q.visualCue.ifBlank { null },
                    prompt = q.prompt,
                    options = q.options,
                    correctIndex = q.correctIndex.toInt().coerceIn(0, (q.options.size - 1).coerceAtLeast(0)),
                    explanation = q.explanation.ifBlank { "Ikuti standar food safety dan SOP restoran." },
                    foodSafetyPrinciple = q.foodSafetyPrinciple.ifBlank { "Keamanan Pangan & HACCP" }
                )
            }
        if (customFromDb.isEmpty()) return builtin

        val byId = LinkedHashMap<String, AssessmentQuestion>()
        builtin.forEach { byId[it.id] = it }
        customFromDb.forEach { byId[it.id] = it }
        return byId.values.toList()
    }

    fun markModuleCompleted(level: CareerLevel, topicId: String, domainTag: String) {
        val agg = (dashboardState.value as? UiState.Success)?.data ?: return
        val current = agg.progressByLevel[level.id] ?: LevelProgress(userId = currentUserId, levelId = level.id)
        if (topicId in current.completedModules) return

        val updatedModules = (current.completedModules + topicId).distinct()
        val fsBoost = if (domainTag.contains("FOOD", true) || domainTag.contains("MODUL A", true) || domainTag.contains("MOD", true)) 15L else 0L
        val haccpBoost = if (domainTag.contains("HACCP", true) || domainTag.contains("MODUL B", true)) 15L else 0L
        val fatTomBoost = if (domainTag.contains("FAT TOM", true) || domainTag.contains("MODUL C", true)) 15L else 0L

        val updated = current.copy(
            completedModules = updatedModules,
            foodSafetyScore = (current.foodSafetyScore + fsBoost).coerceIn(0L, 100L),
            haccpScore = (current.haccpScore + haccpBoost).coerceIn(0L, 100L),
            fatTomScore = (current.fatTomScore + fatTomBoost).coerceIn(0L, 100L),
            readinessStatus = computeReadiness(
                current.postTestScore,
                current.simulationScore,
                agg.profile.passingScore,
                updatedModules.size,
                current.completedSimulations.size
            )
        )
        viewModelScope.launch {
            val res = repository.saveLevelProgressDirect(agg.profile, updated, xpEarned = 25L)
            if (res.isSuccess) {
                _actionMessage.value = "Materi selesai! +25 XP"
            }
        }
    }

    fun recordFatTomLabPractice(level: CareerLevel) {
        val agg = (dashboardState.value as? UiState.Success)?.data ?: return
        val current = agg.progressByLevel[level.id] ?: LevelProgress(userId = currentUserId, levelId = level.id)
        val newScore = maxOf(current.fatTomScore, 88L)
        val updatedModules = (current.completedModules + "lab_fattom_${level.id}").distinct()
        val updated = current.copy(
            fatTomScore = newScore,
            completedModules = updatedModules
        )
        viewModelScope.launch {
            repository.saveLevelProgressDirect(agg.profile, updated, xpEarned = 30L)
            _actionMessage.value = "Simulasi FAT TOM tercatat! +30 XP"
        }
    }

    fun submitTestAttempt(
        level: CareerLevel,
        testType: TestType,
        questions: List<AssessmentQuestion>,
        selectedIndices: Map<Int, Int>
    ): TestAttempt {
        val agg = (dashboardState.value as? UiState.Success)?.data
        val profile = agg?.profile ?: StaffProfile(userId = currentUserId)
        val passingThreshold = profile.passingScore
        val current = agg?.progressByLevel?.get(level.id) ?: LevelProgress(userId = currentUserId, levelId = level.id)

        var correctTotal = 0
        var hazardCorrect = 0
        var hazardTotal = 0
        var decisionCorrect = 0
        var decisionTotal = 0
        var fsCorrect = 0
        var fsTotal = 0
        var haccpCorrect = 0
        var haccpTotal = 0
        var fatTomCorrect = 0
        var fatTomTotal = 0
        val weakTopics = mutableListOf<String>()

        questions.forEachIndexed { idx, q ->
            val isCorrect = selectedIndices[idx] == q.correctIndex
            if (isCorrect) correctTotal++ else weakTopics.add(q.topicTag)

            when (q.domain) {
                CompetencyDomain.HAZARD_ID -> {
                    hazardTotal++
                    if (isCorrect) hazardCorrect++
                }
                CompetencyDomain.DECISION_MAKING -> {
                    decisionTotal++
                    if (isCorrect) decisionCorrect++
                }
                CompetencyDomain.FOOD_SAFETY -> {
                    fsTotal++
                    if (isCorrect) fsCorrect++
                }
                CompetencyDomain.HACCP -> {
                    haccpTotal++
                    if (isCorrect) haccpCorrect++
                }
                CompetencyDomain.FAT_TOM -> {
                    fatTomTotal++
                    if (isCorrect) fatTomCorrect++
                }
            }
        }

        val scorePercent = ((correctTotal * 100.0) / questions.size.coerceAtLeast(1)).toLong().coerceIn(0L, 100L)
        val hazardScore = if (hazardTotal > 0) ((hazardCorrect * 100.0) / hazardTotal).toLong() else scorePercent
        val decisionScore = if (decisionTotal > 0) ((decisionCorrect * 100.0) / decisionTotal).toLong() else scorePercent
        val fsScore = if (fsTotal > 0) ((fsCorrect * 100.0) / fsTotal).toLong() else current.foodSafetyScore
        val haccpScore = if (haccpTotal > 0) ((haccpCorrect * 100.0) / haccpTotal).toLong() else current.haccpScore
        val fatTomScore = if (fatTomTotal > 0) ((fatTomCorrect * 100.0) / fatTomTotal).toLong() else current.fatTomScore
        val passed = scorePercent >= passingThreshold

        val attempt = TestAttempt(
            userId = currentUserId,
            levelId = level.id,
            testType = testType.id,
            scorePercent = scorePercent,
            correctCount = correctTotal.toLong(),
            totalQuestions = questions.size.toLong(),
            hazardScore = hazardScore.coerceIn(0L, 100L),
            decisionScore = decisionScore.coerceIn(0L, 100L),
            passed = passed,
            weakTopics = weakTopics.distinct().take(15)
        )

        val newPre = if (testType == TestType.PRE_TEST) scorePercent else current.preTestScore
        val newPost = if (testType == TestType.POST_TEST) scorePercent else current.postTestScore
        val newReadiness = computeReadiness(
            postScore = newPost,
            simScore = current.simulationScore,
            passing = passingThreshold,
            modulesCount = current.completedModules.size,
            simsCount = current.completedSimulations.size
        )
        val certEligible = newPost >= passingThreshold && current.simulationScore >= passingThreshold && current.completedSimulations.size >= 2

        val updatedProgress = current.copy(
            preTestScore = newPre,
            postTestScore = newPost,
            hazardScore = maxOf(current.hazardScore, hazardScore).coerceIn(0L, 100L),
            decisionScore = maxOf(current.decisionScore, decisionScore).coerceIn(0L, 100L),
            foodSafetyScore = maxOf(current.foodSafetyScore, fsScore).coerceIn(0L, 100L),
            haccpScore = maxOf(current.haccpScore, haccpScore).coerceIn(0L, 100L),
            fatTomScore = maxOf(current.fatTomScore, fatTomScore).coerceIn(0L, 100L),
            weakCompetencies = weakTopics.distinct().take(12),
            certificateIssued = current.certificateIssued || certEligible,
            readinessStatus = newReadiness
        )

        viewModelScope.launch {
            val xp = if (passed) 100L else 40L
            val res = repository.recordTestAttemptAndProgress(profile, attempt, updatedProgress, xp)
            _actionMessage.value = if (res.isSuccess) {
                "Hasil ${testType.label} disimpan ($scorePercent%)"
            } else {
                res.exceptionOrNull()?.message ?: "Gagal menyimpan hasil tes"
            }
        }
        return attempt
    }

    fun recordSimulationResult(
        level: CareerLevel,
        simulationId: String,
        title: String,
        scorePercent: Long,
        decisionQuality: String,
        notes: String
    ) {
        val agg = (dashboardState.value as? UiState.Success)?.data ?: return
        val current = agg.progressByLevel[level.id] ?: LevelProgress(userId = currentUserId, levelId = level.id)
        val completedSims = (current.completedSimulations + simulationId).distinct()
        val blendedSimScore = if (current.simulationScore == 0L) {
            scorePercent
        } else {
            ((current.simulationScore + scorePercent) / 2L).coerceIn(0L, 100L)
        }
        val passing = agg.profile.passingScore
        val newReadiness = computeReadiness(
            postScore = current.postTestScore,
            simScore = blendedSimScore,
            passing = passing,
            modulesCount = current.completedModules.size,
            simsCount = completedSims.size
        )
        val certEligible = current.postTestScore >= passing && blendedSimScore >= passing && completedSims.size >= 2

        val updatedProgress = current.copy(
            simulationScore = blendedSimScore,
            decisionScore = maxOf(current.decisionScore, scorePercent).coerceIn(0L, 100L),
            completedSimulations = completedSims,
            certificateIssued = current.certificateIssued || certEligible,
            readinessStatus = newReadiness
        )

        val log = SimulationLog(
            userId = currentUserId,
            levelId = level.id,
            simulationId = simulationId,
            title = title,
            scorePercent = scorePercent.coerceIn(0L, 100L),
            decisionQuality = decisionQuality,
            notes = notes
        )

        viewModelScope.launch {
            val xp = if (scorePercent >= 80L) 60L else 25L
            val res = repository.recordSimulationAndProgress(agg.profile, log, updatedProgress, xp)
            _actionMessage.value = if (res.isSuccess) {
                "Simulasi '$title' disimpan ($scorePercent%) • +$xp XP"
            } else {
                res.exceptionOrNull()?.message ?: "Gagal menyimpan log simulasi"
            }
        }
    }

    fun saveTrainerAssessment(assessment: TrainerAssessment) {
        viewModelScope.launch {
            val res = repository.saveTrainerAssessment(assessment)
            _actionMessage.value = if (res.isSuccess) {
                "Observasi kompetensi untuk ${assessment.candidateName} tersimpan"
            } else {
                res.exceptionOrNull()?.message ?: "Gagal menyimpan asesmen"
            }
        }
    }

    fun createCustomAssessment(assessment: CustomAssessment) {
        viewModelScope.launch {
            val res = repository.createCustomAssessment(assessment)
            _actionMessage.value = if (res.isSuccess) {
                "Instrumen asesmen '${assessment.title}' berhasil dibuat"
            } else {
                res.exceptionOrNull()?.message ?: "Gagal membuat asesmen"
            }
        }
    }

    private fun computeReadiness(
        postScore: Long,
        simScore: Long,
        passing: Long,
        modulesCount: Int,
        simsCount: Int
    ): String {
        return when {
            postScore >= passing && simScore >= passing && simsCount >= 2 && modulesCount >= 2 -> "DIREKOMENDASIKAN"
            postScore >= passing || (simScore >= passing && simsCount >= 2) -> "SIAP_OBSERVASI"
            postScore in 0 until passing || modulesCount >= 1 || simsCount >= 1 -> "PERLU_COACHING"
            else -> "BELUM_SIAP"
        }
    }

    private companion object {
        const val TAG = "DapurSiapVM"
    }
}
