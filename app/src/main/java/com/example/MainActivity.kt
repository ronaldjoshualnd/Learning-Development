package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.DapurSiapRepository
import com.example.data.firebase.OwnerControlRepository
import com.example.data.model.CareerLevel
import com.example.data.model.LevelProgress
import com.example.data.model.TestType
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AssessmentTestScreen
import com.example.ui.screens.CompetencyDashboardScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.OwnerControlCenterScreen
import com.example.ui.screens.SimulationHubScreen
import com.example.ui.screens.TrainerModeScreen
import com.example.ui.theme.DapurSiapTheme
import com.example.ui.theme.MintPrimary
import com.example.ui.viewmodel.DapurSiapViewModel
import com.example.ui.viewmodel.DashboardAggregate
import com.example.ui.viewmodel.OwnerControlViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class MainNavTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("Beranda", Icons.Rounded.Home, "nav_home"),
    LEARN("Belajar", Icons.Rounded.MenuBook, "nav_learn"),
    SIMULATE("Simulasi", Icons.Rounded.Science, "nav_simulate"),
    REPORT("Rapor", Icons.Rounded.AutoGraph, "nav_report"),
    TRAINER("Trainer", Icons.Rounded.SupervisorAccount, "nav_trainer"),
    OWNER("Owner", Icons.Rounded.AdminPanelSettings, "nav_owner")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        DapurSiapTheme {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedDapurSiapShell(
                uid = user.uid,
                defaultDisplayName = user.displayName ?: "Staf Dapur",
                userEmail = user.email.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedDapurSiapShell(
    uid: String,
    defaultDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val repository = remember(context) { DapurSiapRepository(context) }
    val ownerRepository = remember(context) { OwnerControlRepository(context) }

    val viewModel: DapurSiapViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                DapurSiapViewModel(
                    repository = repository,
                    currentUserId = uid,
                    defaultDisplayName = defaultDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val ownerViewModel: OwnerControlViewModel = viewModel(
        key = "owner_$uid",
        factory = viewModelFactory {
            initializer {
                OwnerControlViewModel(
                    ownerRepo = ownerRepository,
                    actorProfileFlow = viewModel.currentProfileFlow,
                    permissionsFlow = viewModel.rolePermissions,
                    themeConfigFlow = viewModel.themeConfig,
                    appConfigFlow = viewModel.appConfig
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val selectedLevel by viewModel.selectedLevel.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val rolePermissions by viewModel.rolePermissions.collectAsStateWithLifecycle()
    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val dynamicModules by viewModel.dynamicModules.collectAsStateWithLifecycle()
    val dynamicLessons by viewModel.dynamicLessons.collectAsStateWithLifecycle()

    val ownerState by ownerViewModel.uiState.collectAsStateWithLifecycle()
    val isOwnerBusy by ownerViewModel.isBusy.collectAsStateWithLifecycle()
    val ownerMessage by ownerViewModel.actionMessage.collectAsStateWithLifecycle()

    var currentTab by remember(uid) { mutableStateOf(MainNavTab.HOME) }
    var learningSubTab by remember(uid) { mutableIntStateOf(0) }
    var showAssessmentScreen by remember(uid) { mutableStateOf(false) }
    var assessmentInitialType by remember(uid) { mutableStateOf(TestType.PRE_TEST) }
    var syncedInitialLevel by remember(uid) { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(ownerMessage) {
        val msg = ownerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            ownerViewModel.clearMessage()
        }
    }

    LaunchedEffect(dashboardState) {
        val success = dashboardState as? UiState.Success<DashboardAggregate> ?: return@LaunchedEffect
        if (!syncedInitialLevel) {
            syncedInitialLevel = true
            val savedLevel = CareerLevel.fromId(success.data.profile.activeLevelId)
            if (savedLevel != selectedLevel) {
                viewModel.selectLevel(savedLevel)
            }
        }
    }

    val hasControlAccess = rolePermissions.hasAnyControlAccess()
    val navBarTabs = remember(hasControlAccess) {
        if (hasControlAccess) {
            listOf(MainNavTab.HOME, MainNavTab.LEARN, MainNavTab.SIMULATE, MainNavTab.REPORT, MainNavTab.OWNER)
        } else {
            listOf(MainNavTab.HOME, MainNavTab.LEARN, MainNavTab.SIMULATE, MainNavTab.REPORT, MainNavTab.TRAINER)
        }
    }
    val navRailTabs = remember(hasControlAccess) {
        if (hasControlAccess) MainNavTab.entries else MainNavTab.entries.filter { it != MainNavTab.OWNER }
    }

    if (showAssessmentScreen) {
        BackHandler { showAssessmentScreen = false }
    } else if (currentTab != MainNavTab.HOME) {
        BackHandler { currentTab = MainNavTab.HOME }
    }

    val handleSignOut: () -> Unit = {
        signOutUser(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    DapurSiapTheme(
        darkTheme = themeConfig.darkModeDefault,
        paletteKey = themeConfig.primaryPalette,
        cardRadiusDp = themeConfig.cardRadiusDp.toInt()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !showAssessmentScreen && currentTab != MainNavTab.OWNER) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            navBarTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && !showAssessmentScreen) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(Modifier.height(12.dp))
                            navRailTabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("${tab.testTag}_rail")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (appConfig.maintenanceMode && !hasControlAccess) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.widthIn(max = 460.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(Icons.Rounded.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text("Sistem Sedang Pemeliharaan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Owner sedang memperbarui materi dan konfigurasi Resto Learning Center. Silakan coba kembali sebentar lagi.",
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(onClick = handleSignOut) { Text("Keluar") }
                                    }
                                }
                            }
                        } else {
                            when (val state = dashboardState) {
                                is UiState.Loading -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(color = MintPrimary)
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "Menyiapkan ruang belajar ${themeConfig.brandName}...",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                is UiState.Error -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            modifier = Modifier.widthIn(max = 460.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = "Koneksi Data Terkendala",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                                Text(
                                                    text = state.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    textAlign = TextAlign.Center
                                                )
                                                Button(
                                                    onClick = handleSignOut,
                                                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                                                ) {
                                                    Text("Keluar & Masuk Ulang")
                                                }
                                            }
                                        }
                                    }
                                }

                                is UiState.Success -> {
                                    val agg = state.data
                                    val activeProgress = agg.progressByLevel[selectedLevel.id]
                                        ?: LevelProgress(userId = uid, levelId = selectedLevel.id)

                                    if (showAssessmentScreen) {
                                        AssessmentTestScreen(
                                            selectedLevel = selectedLevel,
                                            initialTestType = assessmentInitialType,
                                            passingScore = agg.profile.passingScore,
                                            levelProgress = activeProgress,
                                            questionsProvider = { lvl, type -> viewModel.questionsFor(lvl, type) },
                                            onSelectLevel = { viewModel.selectLevel(it) },
                                            onSubmitTest = { lvl, type, qs, answers ->
                                                viewModel.submitTestAttempt(lvl, type, qs, answers)
                                            },
                                            onOpenLearning = {
                                                showAssessmentScreen = false
                                                learningSubTab = 0
                                                currentTab = MainNavTab.LEARN
                                            },
                                            onBackToReport = {
                                                showAssessmentScreen = false
                                                currentTab = MainNavTab.REPORT
                                            }
                                        )
                                    } else {
                                        when (currentTab) {
                                            MainNavTab.HOME -> {
                                                DashboardScreen(
                                                    data = agg,
                                                    selectedLevel = selectedLevel,
                                                    rolePermissions = rolePermissions,
                                                    themeConfig = themeConfig,
                                                    onSelectLevel = { viewModel.selectLevel(it) },
                                                    onOpenLearning = { subTab ->
                                                        learningSubTab = subTab
                                                        currentTab = MainNavTab.LEARN
                                                    },
                                                    onOpenSimulation = { currentTab = MainNavTab.SIMULATE },
                                                    onOpenTest = { testType ->
                                                        assessmentInitialType = testType
                                                        showAssessmentScreen = true
                                                    },
                                                    onOpenReport = { currentTab = MainNavTab.REPORT },
                                                    onOpenTrainer = { currentTab = MainNavTab.TRAINER },
                                                    onOpenOwnerControl = { currentTab = MainNavTab.OWNER },
                                                    onUpdateProfile = { name, pos, pass, trainer ->
                                                        viewModel.updateProfile(name, pos, pass, trainer)
                                                    },
                                                    onSignOut = handleSignOut
                                                )
                                            }

                                            MainNavTab.LEARN -> {
                                                LearningHubScreen(
                                                    selectedLevel = selectedLevel,
                                                    initialSubTab = learningSubTab,
                                                    levelProgress = activeProgress,
                                                    dynamicModules = dynamicModules,
                                                    dynamicLessons = dynamicLessons,
                                                    onSelectLevel = { viewModel.selectLevel(it) },
                                                    onMarkTopicDone = { lvl, topicId, domainTag ->
                                                        viewModel.markModuleCompleted(lvl, topicId, domainTag)
                                                    },
                                                    onRecordFatTomLab = { lvl ->
                                                        viewModel.recordFatTomLabPractice(lvl)
                                                    }
                                                )
                                            }

                                            MainNavTab.SIMULATE -> {
                                                SimulationHubScreen(
                                                    selectedLevel = selectedLevel,
                                                    levelProgress = activeProgress,
                                                    onSelectLevel = { viewModel.selectLevel(it) },
                                                    onSaveSimulation = { lvl, simId, title, score, quality, notes ->
                                                        viewModel.recordSimulationResult(lvl, simId, title, score, quality, notes)
                                                    }
                                                )
                                            }

                                            MainNavTab.REPORT -> {
                                                CompetencyDashboardScreen(
                                                    data = agg,
                                                    selectedLevel = selectedLevel,
                                                    onSelectLevel = { viewModel.selectLevel(it) },
                                                    onOpenTest = { testType ->
                                                        assessmentInitialType = testType
                                                        showAssessmentScreen = true
                                                    },
                                                    onOpenLearning = {
                                                        learningSubTab = 0
                                                        currentTab = MainNavTab.LEARN
                                                    },
                                                    onOpenSimulation = { currentTab = MainNavTab.SIMULATE }
                                                )
                                            }

                                            MainNavTab.TRAINER -> {
                                                TrainerModeScreen(
                                                    data = agg,
                                                    selectedLevel = selectedLevel,
                                                    onSaveTrainerAssessment = { eval ->
                                                        viewModel.saveTrainerAssessment(eval)
                                                    },
                                                    onCreateCustomAssessment = { custom ->
                                                        viewModel.createCustomAssessment(custom)
                                                    }
                                                )
                                            }

                                            MainNavTab.OWNER -> {
                                                if (hasControlAccess) {
                                                    OwnerControlCenterScreen(
                                                        state = ownerState,
                                                        isBusy = isOwnerBusy,
                                                        viewModel = ownerViewModel,
                                                        onBackToDashboard = { currentTab = MainNavTab.HOME }
                                                    )
                                                } else {
                                                    currentTab = MainNavTab.HOME
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
