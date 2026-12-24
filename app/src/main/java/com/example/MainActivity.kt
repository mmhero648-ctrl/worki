package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.RoleSwitchTransitionBanner
import com.example.ui.components.TaskyarIconSize
import com.example.ui.components.WorkiBrandMark
import com.example.ui.components.WorkiIcons
import com.example.ui.screens.CreateTaskScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EmployeeEarningsScreen
import com.example.ui.screens.HelpGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsAnalyticsFeed
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarCopper
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

enum class TaskyarTab(
    val defaultLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("خانه", WorkiIcons.EmployerHomeActive, WorkiIcons.EmployerHomeIdle),
    DISCOVER("کشف کار", WorkiIcons.DiscoverActive, WorkiIcons.DiscoverIdle),
    CREATE("سپردن", WorkiIcons.CreateActive, WorkiIcons.CreateIdle),
    INSIGHTS("اقتصاد", WorkiIcons.InsightsActive, WorkiIcons.InsightsIdle),
    EARNINGS("درآمد", WorkiIcons.EarningsActive, WorkiIcons.EarningsIdle),
    PROFILE("پروفایل", WorkiIcons.ProfileActive, WorkiIcons.ProfileIdle)
}

private fun tabsForRole(role: AccountRole): List<TaskyarTab> = when (role) {
    AccountRole.EMPLOYER -> listOf(
        TaskyarTab.HOME,
        TaskyarTab.CREATE,
        TaskyarTab.INSIGHTS,
        TaskyarTab.PROFILE
    )
    AccountRole.EMPLOYEE -> listOf(
        TaskyarTab.HOME,
        TaskyarTab.DISCOVER,
        TaskyarTab.EARNINGS,
        TaskyarTab.PROFILE
    )
}

private fun labelForTab(tab: TaskyarTab, role: AccountRole): String = when {
    tab == TaskyarTab.HOME && role == AccountRole.EMPLOYER -> "میز کار"
    tab == TaskyarTab.HOME && role == AccountRole.EMPLOYEE -> "کارهای من"
    else -> tab.defaultLabel
}

private fun iconForTab(tab: TaskyarTab, role: AccountRole, selected: Boolean): ImageVector = when {
    tab == TaskyarTab.HOME && role == AccountRole.EMPLOYEE ->
        if (selected) WorkiIcons.EmployeeHomeActive else WorkiIcons.EmployeeHomeIdle
    else -> if (selected) tab.selectedIcon else tab.unselectedIcon
}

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
    var showRoleSwitchBanner by remember { mutableStateOf(false) }
    var previousRole by remember { mutableStateOf(accountRole) }
    val snackbarHostState = remember { SnackbarHostState() }

    val activeTabs = remember(accountRole) { tabsForRole(accountRole) }

    // Switch role gracefully: land on a valid tab for the new role & show calm transition banner
    LaunchedEffect(accountRole) {
        if (accountRole != previousRole) {
            previousRole = accountRole
            if (currentTab !in activeTabs) {
                currentTab = TaskyarTab.HOME
            }
            showRoleSwitchBanner = true
            delay(2400L)
            showRoleSwitchBanner = false
        }
    }

    // Graceful Back handling across secondary tabs (sub-screens handle their own BackHandler)
    BackHandler(enabled = selectedTaskId == null && !showSettings && !showHelpGuide && currentTab != TaskyarTab.HOME) {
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
    val actionNeededCount = remember(allTasks, accountRole) {
        allTasks.count {
            it.roleContext == accountRole.roleContext && (
                it.pendingChangeNote.isNotBlank() ||
                    it.hasOpenDispute ||
                    it.executionEnum == ExecutionStatus.DELIVERY_REVIEW ||
                    it.paymentEnum == PaymentStatus.READY_TO_SETTLE
                )
        }
    }

    val switchRoleWithFeedback: (AccountRole) -> Unit = { newRole ->
        if (newRole != accountRole) {
            viewModel.setAccountRole(newRole)
            if (currentTab !in tabsForRole(newRole)) {
                currentTab = TaskyarTab.HOME
            }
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

    val showChrome = selectedTask == null && !showSettings && !showHelpGuide

    CompositionLocalProvider(
        LocalAppSettings provides appSettings,
        LocalAccountRole provides accountRole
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
                            bottom = if (!useRail && showChrome) 88.dp else 16.dp
                        )
                    ) { data ->
                        Surface(
                            shape = RoundedCornerShape(TaskyarRadius.pill),
                            color = MaterialTheme.colorScheme.inverseSurface,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.inversePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.inverseOnSurface,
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
                        .padding(innerPadding)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (useRail && showChrome) {
                                FloatingSideRail(
                                    tabs = activeTabs,
                                    currentTab = currentTab,
                                    activeRole = accountRole,
                                    actionNeededCount = actionNeededCount,
                                    onSelectTab = { currentTab = it }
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
                                            selectedTask != null -> "DETAIL_${selectedTask.id}"
                                            showHelpGuide -> "HELP"
                                            showSettings -> "SETTINGS"
                                            else -> "ROLE_${accountRole.name}_TAB_${currentTab.name}"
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
                                        if (routeKey == "HELP") {
                                            HelpGuideScreen(
                                                onBack = { showHelpGuide = false },
                                                onOpenSettings = {
                                                    showHelpGuide = false
                                                    showSettings = true
                                                }
                                            )
                                        } else if (routeKey == "SETTINGS") {
                                            SettingsScreen(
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
                                        } else if (routeKey.startsWith("DETAIL_") && selectedTask != null) {
                                            TaskDetailScreen(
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
                                        } else {
                                            when (currentTab) {
                                                TaskyarTab.HOME -> HomeScreen(
                                                    profile = profile,
                                                    tasksState = tasksState,
                                                    isBusy = isBusy,
                                                    isCloudSynced = viewModel.isCloudSynced,
                                                    onToggleTheme = toggleTheme,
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
                                                    onTaskClick = { task -> viewModel.selectTask(task.id) },
                                                    onSeedSamplesClick = { viewModel.seedSampleCases() },
                                                    onNavigateDiscoverWithMode = { mode: ExecutionMode ->
                                                        viewModel.setFilterMode(mode)
                                                        if (accountRole == AccountRole.EMPLOYEE) {
                                                            currentTab = TaskyarTab.DISCOVER
                                                        } else {
                                                            viewModel.setAccountRole(AccountRole.EMPLOYEE)
                                                            currentTab = TaskyarTab.DISCOVER
                                                        }
                                                    }
                                                )

                                                TaskyarTab.DISCOVER -> DiscoverScreen(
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

                                                TaskyarTab.CREATE -> CompositionLocalProvider(
                                                    com.example.ui.theme.LocalHasFloatingDock provides false
                                                ) {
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
                                                        onOpenHelp = { showHelpGuide = true }
                                                    )
                                                }

                                                TaskyarTab.INSIGHTS -> Column(modifier = Modifier.fillMaxSize()) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = "اقتصاد و پایلوت کارفرما",
                                                            style = MaterialTheme.typography.headlineSmall,
                                                            color = MaterialTheme.colorScheme.onBackground
                                                        )
                                                        Text(
                                                            text = "ماشین‌حساب کارمزد، تابلوی تصمیم ۶ هفته‌ای و صف اختلاف‌ها",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = c.textMuted
                                                        )
                                                    }
                                                    InsightsAnalyticsFeed(
                                                        tasksState = tasksState,
                                                        disputesState = disputesState,
                                                        feedbackList = feedbackList
                                                    )
                                                }

                                                TaskyarTab.EARNINGS -> EmployeeEarningsScreen(
                                                    profile = profile,
                                                    tasksState = tasksState,
                                                    feedbackList = feedbackList,
                                                    onTaskClick = { task -> viewModel.selectTask(task.id) },
                                                    onExploreClick = { currentTab = TaskyarTab.DISCOVER },
                                                    onEditFloorClick = { currentTab = TaskyarTab.PROFILE }
                                                )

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

                        // Flat architectural role-specific bottom bar
                        if (!useRail && showChrome) {
                            FloatingBottomDock(
                                tabs = activeTabs,
                                currentTab = currentTab,
                                activeRole = accountRole,
                                actionNeededCount = actionNeededCount,
                                onSelectTab = { currentTab = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Calm, non-blocking workspace switch orientation banner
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
private fun FloatingBottomDock(
    tabs: List<TaskyarTab>,
    currentTab: TaskyarTab,
    activeRole: AccountRole,
    actionNeededCount: Int,
    onSelectTab: (TaskyarTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val roleAccent = if (activeRole == AccountRole.EMPLOYER) TaskyarCopper else c.accentFg
    val roleSoftBg = if (activeRole == AccountRole.EMPLOYER) c.copperBg else c.dockActiveBg

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(c.dockSurface)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(c.dockBorder)
        )
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentTab == tab
                val label = labelForTab(tab, activeRole)
                val interactionSource = remember { MutableInteractionSource() }
                val fg by animateColorAsState(
                    targetValue = if (selected) roleAccent else c.textMuted,
                    animationSpec = tween(if (settings.reduceMotion) 1 else TaskyarMotion.durationShort),
                    label = "dock_item_fg"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(TaskyarRadius.xs))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Precision 2dp top indicator bar (Linear / Vercel style)
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) roleAccent else Color.Transparent)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)
                    ) {
                        Box {
                            Icon(
                                imageVector = iconForTab(tab, activeRole, selected),
                                contentDescription = label,
                                tint = fg,
                                modifier = Modifier.size(TaskyarIconSize.lg)
                            )
                            if (tab == TaskyarTab.HOME && actionNeededCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = (-8).dp, y = (-5).dp)
                                        .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                        .clip(CircleShape)
                                        .background(if (activeRole == AccountRole.EMPLOYER) c.copperSolid else c.accentSolid)
                                        .padding(horizontal = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = settings.toDisplayDigits(actionNeededCount.coerceAtMost(9).toString()),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            } else if (tab == TaskyarTab.PROFILE) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = (-3).dp, y = (-2).dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(roleAccent)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingSideRail(
    tabs: List<TaskyarTab>,
    currentTab: TaskyarTab,
    activeRole: AccountRole,
    actionNeededCount: Int,
    onSelectTab: (TaskyarTab) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val roleAccent = if (activeRole == AccountRole.EMPLOYER) TaskyarCopper else c.accentFg
    val roleSoftBg = if (activeRole == AccountRole.EMPLOYER) c.copperBg else c.dockActiveBg

    Row(
        modifier = Modifier
            .fillMaxHeight()
            .background(c.dockSurface)
            .windowInsetsPadding(WindowInsets(0))
    ) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkiBrandMark(size = 36.dp)
            Text(
                text = if (activeRole == AccountRole.EMPLOYER) "کارفرما" else "مجری",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = roleAccent
            )
            Spacer(Modifier.height(6.dp))
            tabs.forEach { tab ->
                val selected = currentTab == tab
                val label = labelForTab(tab, activeRole)
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(TaskyarRadius.sm))
                        .background(if (selected) roleSoftBg else Color.Transparent)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onSelectTab(tab) }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box {
                        Icon(
                            imageVector = iconForTab(tab, activeRole, selected),
                            contentDescription = label,
                            tint = if (selected) roleAccent else c.textMuted,
                            modifier = Modifier.size(21.dp)
                        )
                        if (tab == TaskyarTab.HOME && actionNeededCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = (-8).dp, y = (-5).dp)
                                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                    .clip(CircleShape)
                                    .background(if (activeRole == AccountRole.EMPLOYER) c.copperSolid else c.accentSolid)
                                    .padding(horizontal = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.toDisplayDigits(actionNeededCount.coerceAtMost(9).toString()),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        } else if (tab == TaskyarTab.PROFILE) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(x = (-3).dp, y = (-2).dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(roleAccent)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) roleAccent else c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
