package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CareerLevel(
    val id: String,
    val title: String,
    val subtitle: String,
    val themeSummary: String,
    val orderIndex: Int
) {
    COOK_HELPER(
        id = "cook_helper",
        title = "Cook Helper",
        subtitle = "Level 1 • Fundamental Kitchen & Food Safety",
        themeSummary = "Higiene personal, cuci tangan 6 langkah, APD, sanitasi, penyimpanan FIFO/FEFO, dan pencegahan kontaminasi silang.",
        orderIndex = 1
    ),
    COOK(
        id = "cook",
        title = "Cook",
        subtitle = "Level 2 • Produksi Makanan & Implementasi HACCP",
        themeSummary = "Mise en place, 7 prinsip HACCP, CCP, kontrol suhu masak-dingin-panas, thawing, alergen, dan konsistensi resep.",
        orderIndex = 2
    ),
    LEADER_COOK(
        id = "leader_cook",
        title = "Leader Cook",
        subtitle = "Level 3 • Kepemimpinan Keamanan Pangan & Kinerja Dapur",
        themeSummary = "Supervisi HACCP, tindakan korektif, inspeksi audit internal, kepatuhan BPOM, coaching tim, dan root cause analysis.",
        orderIndex = 3
    );

    companion object {
        fun fromId(id: String): CareerLevel =
            entries.firstOrNull { it.id == id } ?: COOK_HELPER
    }
}

enum class TestType(val id: String, val label: String) {
    PRE_TEST("PRE_TEST", "Pre-Test Awal"),
    POST_TEST("POST_TEST", "Post-Test Evaluasi");

    companion object {
        fun fromId(id: String): TestType =
            entries.firstOrNull { it.id == id } ?: PRE_TEST
    }
}

enum class QuestionFormat(val label: String) {
    MULTIPLE_CHOICE("Pilihan Ganda"),
    TRUE_FALSE("Benar / Salah"),
    IMAGE_VISUAL("Visual Benda Dapur"),
    IDENTIFY_HAZARD("Identifikasi Hazard"),
    SCENARIO_DECISION("Keputusan Operasional"),
    SEQUENCE_ORDER("Urutan Prosedur / FIFO")
}

enum class CompetencyDomain(val label: String) {
    FOOD_SAFETY("Food Safety"),
    HACCP("HACCP"),
    FAT_TOM("FAT TOM"),
    HAZARD_ID("Identifikasi Hazard"),
    DECISION_MAKING("Pengambilan Keputusan")
}

data class AssessmentQuestion(
    val id: String,
    val level: CareerLevel,
    val testType: TestType,
    val format: QuestionFormat,
    val domain: CompetencyDomain,
    val topicTag: String,
    val visualCue: String?,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val sequenceTarget: List<String> = emptyList(),
    val explanation: String,
    val foodSafetyPrinciple: String
)

data class KitchenObjectItem(
    val id: String,
    val name: String,
    val category: String,
    val visualType: String,
    val colorBadge: String,
    val functionDesc: String,
    val whyMatters: String,
    val customerRisk: String,
    val correctPractice: String,
    val minLevel: CareerLevel
)

data class LearningTopic(
    val id: String,
    val level: CareerLevel,
    val moduleCode: String,
    val title: String,
    val summary: String,
    val whyItMatters: String,
    val howToDoIt: List<String>,
    val riskIfWrong: String,
    val bpomOrSkkniRef: String
)

data class HaccpFlowStage(
    val stepOrder: Int,
    val id: String,
    val stageName: String,
    val biologicalHazard: String,
    val chemicalHazard: String,
    val physicalHazard: String,
    val crossContamRisk: String,
    val controlMeasure: String,
    val isCcp: Boolean,
    val ccpReason: String,
    val criticalLimit: String,
    val monitoringProcedure: String,
    val correctiveAction: String
)

data class BnspCompetencyMap(
    val level: CareerLevel,
    val unitTitle: String,
    val skkniContext: String,
    val elements: List<String>,
    val performanceCriteria: List<String>,
    val requiredKnowledge: List<String>,
    val requiredSkills: List<String>,
    val workAttitude: List<String>,
    val evidenceTypes: List<String>
)

data class BpomGuideline(
    val id: String,
    val title: String,
    val pillar: String,
    val keyRequirement: String,
    val practicalExample: String,
    val sourceReference: String,
    val statusNote: String
)

data class BranchingOption(
    val id: String,
    val actionLabel: String,
    val actionCategory: String,
    val isBestChoice: Boolean,
    val scoreImpact: Int,
    val consequence: String,
    val feedbackTitle: String,
    val whyRightOrWrong: String,
    val bestPractice: String
)

data class KitchenCaseScenario(
    val id: String,
    val level: CareerLevel,
    val title: String,
    val station: String,
    val visualSceneTag: String,
    val situation: String,
    val problemToIdentify: String,
    val options: List<BranchingOption>,
    val foodSafetyPrinciple: String,
    val competencyMapping: String
)

// --- Firestore Persisted Models ---

@Keep
@IgnoreExtraProperties
data class StaffProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Staf Dapur",
    val email: String = "",
    val role: String = "STAFF",
    val outletId: String = "outlet_pusat",
    val department: String = "Kitchen",
    val positionTitle: String = "Cook Helper",
    val activeLevelId: String = CareerLevel.COOK_HELPER.id,
    val passingScore: Long = 80L,
    val xpPoints: Long = 0L,
    val trainerModeEnabled: Boolean = false,
    val accountStatus: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LevelProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val preTestScore: Long = -1L,
    val postTestScore: Long = -1L,
    val hazardScore: Long = 0L,
    val decisionScore: Long = 0L,
    val simulationScore: Long = 0L,
    val foodSafetyScore: Long = 0L,
    val haccpScore: Long = 0L,
    val fatTomScore: Long = 0L,
    val completedModules: List<String> = emptyList(),
    val completedSimulations: List<String> = emptyList(),
    val weakCompetencies: List<String> = emptyList(),
    val certificateIssued: Boolean = false,
    val readinessStatus: String = "BELUM_SIAP",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val testType: String = TestType.PRE_TEST.id,
    val scorePercent: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 15L,
    val hazardScore: Long = 0L,
    val decisionScore: Long = 0L,
    val passed: Boolean = false,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SimulationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val levelId: String = CareerLevel.COOK_HELPER.id,
    val simulationId: String = "",
    val title: String = "",
    val scorePercent: Long = 0L,
    val decisionQuality: String = "TEPAT",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrainerAssessment(
    @DocumentId val id: String = "",
    val assessorUid: String = "",
    val candidateName: String = "",
    val candidatePosition: String = "Cook Helper",
    val targetLevelId: String = CareerLevel.COOK_HELPER.id,
    val knowledgeScore: Long = 80L,
    val skillScore: Long = 80L,
    val attitudeScore: Long = 85L,
    val complianceScore: Long = 80L,
    val foodSafetyBehaviorScore: Long = 85L,
    val accuracyScore: Long = 80L,
    val consistencyScore: Long = 80L,
    val decisionMakingScore: Long = 80L,
    val overallScore: Long = 81L,
    val recommendation: String = "PERLU_COACHING",
    val coachingNotes: String = "",
    val remedialModules: List<String> = emptyList(),
    val passedCriteria: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomAssessment(
    @DocumentId val id: String = "",
    val creatorUid: String = "",
    val title: String = "",
    val targetLevelId: String = CareerLevel.COOK_HELPER.id,
    val competencyUnit: String = "",
    val focusArea: String = "FOOD_SAFETY",
    val passingScore: Long = 80L,
    val criteriaList: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
