package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.onGoogleSignInClicked
import com.example.core.signOut
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.TaskyarLocalStore
import com.example.data.TaskyarRepository
import com.example.ui.DataState
import com.example.ui.TaskyarViewModel
import com.example.ui.components.FloatingBarTabItem
import com.example.ui.components.RoleSwitchTransitionBanner
import com.example.ui.components.WorkiBrandMark
import com.example.ui.components.WorkiCurvedFloatingBar
import com.example.ui.components.WorkiIcons
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateTaskScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EmployeeEarningsScreen
import com.example.ui.screens.HelpGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsAnalyticsFeed
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MyTasksScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.LocalHasFloatingDock
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

enum class TaskyarTab(val defaultLabel: String) {
    HOME("خانه"),
    MY_TASKS("کارهای من"),
    MESSAGES("پیام‌ها"),
    PROFILE("پروفایل"),
    DISCOVER("کشف کار"),
    CREATE("سپردن"),
    INSIGHTS("اقتصاد"),
    EARNINGS("درآمد")
}

private val PRIMARY_BAR_TABS = listOf(
    TaskyarTab.HOME,
    TaskyarTab.MY_TASKS,
    TaskyarTab.MESSAGES,
    TaskyarTab.PROFILE
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Firebase App Check wiring with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // Full edge-to-edge layout
        enableEdgeToEdge()

        setContent {
            TaskyarRoot()
        }
    }
}

@Composable
private fun TaskyarRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val localStore = remember(context) { TaskyarLocalStore(context.applicationContext) }
    val themeMode by localStore.themeMode.collectAsStateWithLifecycle()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authFeedbackMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val workspaceKey = currentUser?.uid ?: TaskyarLocalStore.LOCAL_UID
    val displayName = currentUser?.displayName ?: "مریم رضایی"

    TaskyarTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            key(workspaceKey) {
                val viewModel: TaskyarViewModel = viewModel(
                    key = workspaceKey,
                    factory = viewModelFactory {
                        initializer {
                            TaskyarViewModel(
                                userId = currentUser?.uid,
                                displayName = displayName,
                                localStore = localStore,
                                repository = if (currentUser != null) TaskyarRepository(context.applicationContext) else null
                            )
                        }
                    }
                )

                LaunchedEffect(authFeedbackMessage) {
                    if (!authFeedbackMessage.isNullOrBlank()) {
                        viewModel.showNotice(authFeedbackMessage!!)
                        authFeedbackMessage = null
                    }
                }

                TaskyarMainApp(
                    viewModel = viewModel,
                    themeMode = themeMode,
                    onConnectGoogleClick = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                currentUser = Firebase.auth.currentUser
                                authFeedbackMessage = "حساب گوگل متصل شد؛ همگام‌سازی ابری فعال است."
                            },
                            onAuthError = { msg ->
                                authFeedbackMessage = "اتصال گوگل انجام نشد: $msg (فضای کار محلی همچنان فعال است)"
                            },
                            scope = scope,
                            onAuthCancelled = {
                                authFeedbackMessage = "ورود گوگل لغو شد؛ ادامه در فضای کار محلی."
                            }
                        )
                    },
                    onSignOutClick = {
                        signOut(credentialManager, scope) {
                            currentUser = null
                            authFeedbackMessage = "از حساب گوگل خارج شدید؛ بازگشت به فضای کار محلی."
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TaskyarMainApp(
    viewModel: TaskyarViewModel,
    themeMode: ThemeMode,
    onConnectGoogleClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val systemDark = isSystemInDarkTheme()
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val disputesState by viewModel.disputesState.collectAsStateWithLifecycle()
    val feedbackList by viewModel.feedbackState.collectAsStateWithLifecycle()
    val selectedTaskId by viewModel.selectedTaskId.collectAsStateWithLifecycle()
    val selectedBranches by viewModel.selectedBranches.collectAsStateWithLifecycle()
    val selectedRevisions by viewModel.selectedRevisions.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBanner.collectAsStateWithLifecycle()
    val pendingChainDraft by viewModel.pendingChainDraft.collectAsStateWithLifecycle()
    val briefAiState by viewModel.briefAiState.collectAsStateWithLifecycle()
    val deliveryAiState by viewModel.deliveryAiState.collectAsStateWithLifecycle()
    val disputeAiState by viewModel.disputeAiState.collectAsStateWithLifecycle()
    val filterUntilHour by viewModel.filterUntilHour.collectAsStateWithLifecycle()
    val filterMode by viewModel.filterMode.collectAsStateWithLifecycle()
    val filterMinNet by viewModel.filterMinNet.collectAsStateWithLifecycle()
    val accountRole by viewModel.accountRole.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(TaskyarTab.HOME) }
    var showSettings by remember { mutableStateOf(false) }
    var showHelpGuide by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAuthPreview by remember { mutableStateOf(false) }
    var showRoleSwitchBanner by remember { mutableStateOf(false) }
    var previousRole by remember { mutableStateOf(accountRole) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(accountRole) {
        if (accountRole != previousRole) {
            previousRole = accountRole
            showRoleSwitchBanner = true
            delay(2000L)
            showRoleSwitchBanner = false
        }
    }

    // Back handling for secondary screens
    BackHandler(
        enabled = selectedTaskId == null && !showSettings && !showHelpGuide && !showNotifications && !showAuthPreview && currentTab != TaskyarTab.HOME
    ) {
        currentTab = TaskyarTab.HOME
    }

    LaunchedEffect(bannerMessage) {
        if (!bannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(bannerMessage!!)
            viewModel.clearBanner()
        }
    }

    val allTasks = remember(tasksState) { (tasksState as? DataState.Success)?.data ?: emptyList() }
    val selectedTask = remember(allTasks, selectedTaskId) {
        allTasks.firstOrNull { it.id == selectedTaskId }
    }
    val actionNeededCount = remember(allTasks) {
        allTasks.count {
            it.pendingChangeNote.isNotBlank() ||
                it.hasOpenDispute ||
                it.executionEnum == ExecutionStatus.DELIVERY_REVIEW ||
                it.paymentEnum == PaymentStatus.READY_TO_SETTLE
        }
    }

    val switchRoleWithFeedback: (AccountRole) -> Unit = { newRole ->
        if (newRole != accountRole) {
            viewModel.setAccountRole(newRole)
        }
    }

    val toggleTheme: () -> Unit = remember(themeMode, systemDark) {
        {
            val next = when (themeMode) {
                ThemeMode.SYSTEM -> if (systemDark) ThemeMode.LIGHT else ThemeMode.DARK
                ThemeMode.LIGHT -> ThemeMode.DARK
                ThemeMode.DARK -> ThemeMode.LIGHT
            }
            viewModel.setThemeMode(next)
        }
    }

    val showFloatingChrome = selectedTask == null &&
        !showSettings &&
        !showHelpGuide &&
        !showNotifications &&
        !showAuthPreview &&
        currentTab in PRIMARY_BAR_TABS

    val barItems = remember(actionNeededCount) {
        listOf(
            FloatingBarTabItem(
                id = TaskyarTab.HOME.name,
                label = "خانه",
                selectedIcon = WorkiIcons.HomeActive,
                idleIcon = WorkiIcons.HomeIdle
            ),
            FloatingBarTabItem(
                id = TaskyarTab.MY_TASKS.name,
                label = "کارهای من",
                selectedIcon = WorkiIcons.TasksActive,
                idleIcon = WorkiIcons.TasksIdle,
                badgeCount = actionNeededCount
            ),
            FloatingBarTabItem(
                id = TaskyarTab.MESSAGES.name,
                label = "پیام‌ها",
                selectedIcon = WorkiIcons.MessagesActive,
                idleIcon = WorkiIcons.MessagesIdle
            ),
            FloatingBarTabItem(
                id = TaskyarTab.PROFILE.name,
                label = "پروفایل",
                selectedIcon = WorkiIcons.ProfileActive,
                idleIcon = WorkiIcons.ProfileIdle
            )
        )
    }

    CompositionLocalProvider(
        LocalAppSettings provides appSettings,
        LocalAccountRole provides accountRole,
        LocalHasFloatingDock provides showFloatingChrome
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (!useRail && showFloatingChrome) 104.dp else 16.dp
                        )
                    ) { data ->
                        Surface(
                            shape = RoundedCornerShape(TaskyarRadius.pill),
                            color = c.brandInk,
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (c.isDark) c.accentSolid else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.brandInkInverse,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = if (!useRail && showFloatingChrome) 0.dp else innerPadding.calculateBottomPadding()
                        )
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail && showFloatingChrome) {
                            WorkiSideRail(
                                items = barItems,
                                selectedId = currentTab.name,
                                onSelect = { id ->
                                    TaskyarTab.entries.firstOrNull { it.name == id }?.let { currentTab = it }
                                },
                                onFabClick = { currentTab = TaskyarTab.CREATE }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = TaskyarSize.maxContentWidth)
                                    .fillMaxSize()
                            ) {
                                AnimatedContent(
                                    targetState = when {
                                        showAuthPreview -> "AUTH"
                                        selectedTask != null -> "DETAIL_${selectedTask.id}"
                                        showNotifications -> "NOTIFICATIONS"
                                        showHelpGuide -> "HELP"
                                        showSettings -> "SETTINGS"
                                        else -> "TAB_${currentTab.name}_${accountRole.name}"
                                    },
                                    transitionSpec = {
                                        if (appSettings.reduceMotion) {
                                            fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                                        } else {
                                            (fadeIn(tween(TaskyarMotion.durationMedium)) +
                                                scaleIn(initialScale = 0.985f, animationSpec = tween(TaskyarMotion.durationMedium))) togetherWith
                                                fadeOut(tween(TaskyarMotion.durationShort))
                                        }
                                    },
                                    label = "screen_transition"
                                ) { routeKey ->
                                    when {
                                        routeKey == "AUTH" -> AuthScreen(
                                            onAuthSuccess = { showAuthPreview = false },
                                            onOpenRules = {
                                                showAuthPreview = false
                                                showHelpGuide = true
                                            }
                                        )

                                        routeKey == "NOTIFICATIONS" -> NotificationsScreen(
                                            tasks = allTasks,
                                            onBack = { showNotifications = false },
                                            onOpenTask = { task ->
                                                showNotifications = false
                                                viewModel.selectTask(task.id)
                                            }
                                        )

                                        routeKey == "HELP" -> HelpGuideScreen(
                                            onBack = { showHelpGuide = false },
                                            onOpenSettings = {
                                                showHelpGuide = false
                                                showSettings = true
                                            }
                                        )

                                        routeKey == "SETTINGS" -> SettingsScreen(
                                            themeMode = themeMode,
                                            isCloudSynced = viewModel.isCloudSynced,
                                            feedbackCount = feedbackList.size,
                                            onBack = { showSettings = false },
                                            onThemeModeChange = viewModel::setThemeMode,
                                            onSwitchRole = switchRoleWithFeedback,
                                            onUpdateSettings = viewModel::updateAppSettings,
                                            onClearFeedback = viewModel::clearLocalFeedbackHistory,
                                            onResetLocalDemo = viewModel::resetLocalDemoWorkspace,
                                            onConnectGoogleClick = onConnectGoogleClick,
                                            onSignOutClick = onSignOutClick,
                                            onOpenHelp = {
                                                showSettings = false
                                                showHelpGuide = true
                                            }
                                        )

                                        routeKey.startsWith("DETAIL_") && selectedTask != null -> TaskDetailScreen(
                                            task = selectedTask,
                                            branches = selectedBranches,
                                            revisions = selectedRevisions,
                                            deliveryAiState = deliveryAiState,
                                            disputeAiState = disputeAiState,
                                            onBack = { viewModel.selectTask(null) },
                                            onCopiedNotice = {
                                                viewModel.showNotice("متن توافق‌نامه در حافظه کپی شد.")
                                            },
                                            onAdvanceStatus = { exec, pay, nextLbl, dNote, dCount ->
                                                viewModel.advanceTaskExecution(selectedTask, exec, pay, nextLbl, dNote, dCount)
                                            },
                                            onSelectProposal = { name, fee, mins ->
                                                viewModel.selectProposal(selectedTask, name, fee, mins)
                                            },
                                            onProposeChange = { note, fee, mins ->
                                                viewModel.proposeChange(selectedTask, note, fee, mins)
                                            },
                                            onResolveChange = { approve ->
                                                viewModel.resolveChange(selectedTask, approve)
                                            },
                                            onUpdateBranch = { branch, status, note, pay ->
                                                viewModel.updateBranch(selectedTask.id, branch, status, note, pay)
                                            },
                                            onAddBranch = { title, owner, fee ->
                                                viewModel.addBranch(selectedTask.id, title, owner, fee)
                                            },
                                            onChainNextTask = {
                                                viewModel.prepareChainedNextStage(selectedTask) {
                                                    viewModel.selectTask(null)
                                                    if (accountRole != AccountRole.EMPLOYER) {
                                                        viewModel.setAccountRole(AccountRole.EMPLOYER)
                                                    }
                                                    currentTab = TaskyarTab.CREATE
                                                }
                                            },
                                            onRunAiDeliveryCheck = { note, count ->
                                                viewModel.runAiDeliveryCheck(selectedTask, note, count)
                                            },
                                            onRunAiDisputeSummary = { scenario, evidence ->
                                                viewModel.runAiDisputeSummary(selectedTask, scenario, evidence)
                                            },
                                            onFileDispute = { scenario, urgent, evidence, aiSummary ->
                                                viewModel.fileDispute(selectedTask, scenario, urgent, evidence, aiSummary)
                                            },
                                            onDeleteTask = {
                                                viewModel.deleteTask(selectedTask.id) { viewModel.selectTask(null) }
                                            },
                                            onOpenHelp = { showHelpGuide = true }
                                        )

                                        else -> when (currentTab) {
                                            TaskyarTab.HOME -> HomeScreen(
                                                profile = profile,
                                                tasksState = tasksState,
                                                isBusy = isBusy,
                                                isCloudSynced = viewModel.isCloudSynced,
                                                onToggleTheme = toggleTheme,
                                                onSwitchRole = switchRoleWithFeedback,
                                                onOpenNotifications = { showNotifications = true },
                                                onOpenProfile = { currentTab = TaskyarTab.PROFILE },
                                                onOpenHelp = { showHelpGuide = true },
                                                onConnectGoogleClick = onConnectGoogleClick,
                                                onDelegateClick = {
                                                    if (accountRole != AccountRole.EMPLOYER) {
                                                        viewModel.setAccountRole(AccountRole.EMPLOYER)
                                                    }
                                                    currentTab = TaskyarTab.CREATE
                                                },
                                                onTakeTaskClick = {
                                                    if (accountRole != AccountRole.EMPLOYEE) {
                                                        viewModel.setAccountRole(AccountRole.EMPLOYEE)
                                                    }
                                                    currentTab = TaskyarTab.DISCOVER
                                                },
                                                onOpenEarningsClick = { currentTab = TaskyarTab.EARNINGS },
                                                onOpenInsightsClick = { currentTab = TaskyarTab.INSIGHTS },
                                                onTaskClick = { task -> viewModel.selectTask(task.id) },
                                                onSeedSamplesClick = { viewModel.seedSampleCases() },
                                                onNavigateDiscoverWithMode = { mode: ExecutionMode ->
                                                    viewModel.setFilterMode(mode)
                                                    if (accountRole != AccountRole.EMPLOYEE) {
                                                        viewModel.setAccountRole(AccountRole.EMPLOYEE)
                                                    }
                                                    currentTab = TaskyarTab.DISCOVER
                                                }
                                            )

                                            TaskyarTab.MY_TASKS -> MyTasksScreen(
                                                tasksState = tasksState,
                                                onTaskClick = { task -> viewModel.selectTask(task.id) },
                                                onDelegateClick = {
                                                    viewModel.setAccountRole(AccountRole.EMPLOYER)
                                                    currentTab = TaskyarTab.CREATE
                                                },
                                                onTakeTaskClick = {
                                                    viewModel.setAccountRole(AccountRole.EMPLOYEE)
                                                    currentTab = TaskyarTab.DISCOVER
                                                },
                                                onSeedSamplesClick = { viewModel.seedSampleCases() }
                                            )

                                            TaskyarTab.MESSAGES -> MessagesScreen(
                                                tasks = allTasks,
                                                onOpenTask = { task -> viewModel.selectTask(task.id) },
                                                onOpenNotifications = { showNotifications = true },
                                                onBack = { currentTab = TaskyarTab.HOME }
                                            )

                                            TaskyarTab.DISCOVER -> Column(modifier = Modifier.fillMaxSize()) {
                                                WorkiScreenHeader(
                                                    title = "کشف کار",
                                                    onBack = { currentTab = TaskyarTab.HOME }
                                                )
                                                DiscoverScreen(
                                                    minHourlyPreference = profile?.minHourlyToman ?: 100_000L,
                                                    untilHour = filterUntilHour,
                                                    selectedMode = filterMode,
                                                    minNetToman = filterMinNet,
                                                    onUntilHourChange = viewModel::setFilterUntilHour,
                                                    onModeChange = viewModel::setFilterMode,
                                                    onMinNetChange = viewModel::setFilterMinNet,
                                                    onSwitchToEmployee = { switchRoleWithFeedback(AccountRole.EMPLOYEE) },
                                                    onAcceptOpportunity = { opp ->
                                                        viewModel.logFeedback(opp.title, "PROPOSED", "پذیرش مستقیم", opp.grossFeeToman)
                                                        viewModel.acceptOpportunityAsTask(opp) { createdId ->
                                                            viewModel.selectTask(createdId)
                                                        }
                                                    },
                                                    onAskQuestion = { opp, question ->
                                                        viewModel.logFeedback(opp.title, "QUESTION", "سؤال پیش از پذیرش", opp.grossFeeToman, question)
                                                    },
                                                    onSkipWithReason = { opp, reason ->
                                                        viewModel.logFeedback(opp.title, "SKIPPED", reason, 0, "ثبت اختیاری از کارت کشف کار")
                                                    },
                                                    onOpenHelp = { showHelpGuide = true }
                                                )
                                            }

                                            TaskyarTab.CREATE -> Column(modifier = Modifier.fillMaxSize()) {
                                                CreateTaskScreen(
                                                    pendingChainDraft = pendingChainDraft,
                                                    aiState = briefAiState,
                                                    isBusy = isBusy,
                                                    onConsumeChainDraft = viewModel::consumeChainDraft,
                                                    onRunAiBrief = viewModel::runAiBriefDraft,
                                                    onSwitchToEmployer = { switchRoleWithFeedback(AccountRole.EMPLOYER) },
                                                    onSubmitTask = { record, branches ->
                                                        viewModel.createTask(record, branches) { id ->
                                                            viewModel.selectTask(id)
                                                            currentTab = TaskyarTab.HOME
                                                        }
                                                    },
                                                    onOpenHelp = { showHelpGuide = true },
                                                    onBack = { currentTab = TaskyarTab.HOME }
                                                )
                                            }

                                            TaskyarTab.INSIGHTS -> Column(modifier = Modifier.fillMaxSize()) {
                                                WorkiScreenHeader(
                                                    title = "اقتصاد و پایلوت",
                                                    subtitle = "ماشین‌حساب کارمزد و صف اختلاف‌ها",
                                                    onBack = { currentTab = TaskyarTab.HOME }
                                                )
                                                InsightsAnalyticsFeed(
                                                    tasksState = tasksState,
                                                    disputesState = disputesState,
                                                    feedbackList = feedbackList
                                                )
                                            }

                                            TaskyarTab.EARNINGS -> Column(modifier = Modifier.fillMaxSize()) {
                                                WorkiScreenHeader(
                                                    title = "درآمد و سابقه",
                                                    onBack = { currentTab = TaskyarTab.HOME }
                                                )
                                                EmployeeEarningsScreen(
                                                    profile = profile,
                                                    tasksState = tasksState,
                                                    feedbackList = feedbackList,
                                                    onTaskClick = { task -> viewModel.selectTask(task.id) },
                                                    onExploreClick = { currentTab = TaskyarTab.DISCOVER },
                                                    onEditFloorClick = { currentTab = TaskyarTab.PROFILE }
                                                )
                                            }

                                            TaskyarTab.PROFILE -> ProfileScreen(
                                                profile = profile,
                                                tasksState = tasksState,
                                                disputesState = disputesState,
                                                feedbackList = feedbackList,
                                                isCloudSynced = viewModel.isCloudSynced,
                                                onSwitchRole = switchRoleWithFeedback,
                                                onOpenSettings = { showSettings = true },
                                                onOpenHelp = { showHelpGuide = true },
                                                onConnectGoogleClick = onConnectGoogleClick,
                                                onSignOutClick = onSignOutClick,
                                                onSaveProfile = { name, untilHour, minHourly, skills, city, bio, phoneHint ->
                                                    viewModel.updatePreferences(name, untilHour, minHourly, skills)
                                                    viewModel.updateAppSettings(null) {
                                                        it.copy(
                                                            userCity = city,
                                                            userBio = bio,
                                                            userPhoneHint = phoneHint
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Signature curved floating bottom bar with centered deep-plum "+" FAB
                    if (!useRail && showFloatingChrome) {
                        WorkiCurvedFloatingBar(
                            items = barItems,
                            selectedId = currentTab.name,
                            onSelect = { id ->
                                TaskyarTab.entries.firstOrNull { it.name == id }?.let { currentTab = it }
                            },
                            onFabClick = {
                                if (accountRole != AccountRole.EMPLOYER) {
                                    viewModel.setAccountRole(AccountRole.EMPLOYER)
                                }
                                currentTab = TaskyarTab.CREATE
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    // Calm workspace switch feedback banner
                    RoleSwitchTransitionBanner(
                        visible = showRoleSwitchBanner,
                        role = accountRole,
                        onDismiss = { showRoleSwitchBanner = false },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkiSideRail(
    items: List<FloatingBarTabItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onFabClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .background(c.dockSurface)
            .windowInsetsPadding(WindowInsets(0))
    ) {
        Column(
            modifier = Modifier
                .width(92.dp)
                .fillMaxHeight()
                .padding(vertical = 20.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkiBrandMark(size = 44.dp)
            Spacer(Modifier.height(6.dp))
            items.forEach { item ->
                val selected = item.id == selectedId
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(TaskyarRadius.md))
                        .background(if (selected) c.dockActiveBg else Color.Transparent)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onSelect(item.id) }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("nav_tab_${item.id.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.idleIcon,
                        contentDescription = item.label,
                        tint = if (selected) c.dockActiveFg else c.textMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) c.dockActiveFg else c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.accentSolid)
                    .clickable(onClick = onFabClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = WorkiIcons.Plus,
                    contentDescription = "ثبت درخواست تازه",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(c.dockBorder)
        )
    }
}
