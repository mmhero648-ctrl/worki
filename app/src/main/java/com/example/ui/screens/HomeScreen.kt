package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.TaskRecord
import com.example.data.UserProfile
import com.example.ui.DataState
import com.example.ui.components.AnimatedMoneyCounter
import com.example.ui.components.EmployeeShiftDialCard
import com.example.ui.components.EmployerPipelineCanvas
import com.example.ui.components.EmployerPipelineStage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HelpInfoButton
import com.example.ui.components.IndependentStatusStrip
import com.example.ui.components.ModeThumbnail
import com.example.ui.components.ShimmerBox
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.WaitingActionExperiencePanel
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

private enum class HomeFilter(val labelFa: String) {
    ALL("همه"),
    ACTION_NEEDED("نیازمند اقدام"),
    ONLINE("آنلاین"),
    IN_PERSON("حضوری"),
    HYBRID("ترکیبی")
}

private enum class HomeSort(val labelFa: String) {
    ACTION_FIRST("اولویت اقدام"),
    HIGHEST_NET("بیشترین مبلغ"),
    NEWEST("جدیدترین")
}

private fun TaskRecord.needsImmediateAction(): Boolean =
    pendingChangeNote.isNotBlank() ||
        hasOpenDispute ||
        executionEnum == ExecutionStatus.DELIVERY_REVIEW ||
        paymentEnum == PaymentStatus.READY_TO_SETTLE

private fun TaskRecord.pipelineStage(): EmployerPipelineStage = when {
    paymentEnum == PaymentStatus.CONFIRMED -> EmployerPipelineStage.SETTLED
    needsImmediateAction() -> EmployerPipelineStage.REVIEW
    executionEnum == ExecutionStatus.DRAFT || executionEnum == ExecutionStatus.PUBLISHED -> EmployerPipelineStage.OPEN
    else -> EmployerPipelineStage.ACTIVE
}

@Composable
fun HomeScreen(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    isBusy: Boolean,
    isCloudSynced: Boolean,
    onToggleTheme: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHelp: () -> Unit = {},
    onConnectGoogleClick: () -> Unit,
    onDelegateClick: () -> Unit,
    onTakeTaskClick: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onSeedSamplesClick: () -> Unit,
    onNavigateDiscoverWithMode: (ExecutionMode) -> Unit
) {
    val activeRole = LocalAccountRole.current
    val settings = LocalAppSettings.current
    val allTasks = remember(tasksState) { (tasksState as? DataState.Success)?.data ?: emptyList() }

    AnimatedContent(
        targetState = activeRole,
        transitionSpec = {
            if (settings.reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            else fadeIn(tween(220)) togetherWith fadeOut(tween(150))
        },
        label = "home_role_workspace"
    ) { role ->
        if (role == AccountRole.EMPLOYER) {
            EmployerHomeWorkspace(
                profile = profile,
                tasksState = tasksState,
                allTasks = allTasks,
                isBusy = isBusy,
                isCloudSynced = isCloudSynced,
                onToggleTheme = onToggleTheme,
                onOpenProfile = onOpenProfile,
                onOpenHelp = onOpenHelp,
                onConnectGoogleClick = onConnectGoogleClick,
                onDelegateClick = onDelegateClick,
                onTaskClick = onTaskClick,
                onSeedSamplesClick = onSeedSamplesClick
            )
        } else {
            EmployeeHomeWorkspace(
                profile = profile,
                tasksState = tasksState,
                allTasks = allTasks,
                isBusy = isBusy,
                isCloudSynced = isCloudSynced,
                onToggleTheme = onToggleTheme,
                onOpenProfile = onOpenProfile,
                onOpenHelp = onOpenHelp,
                onConnectGoogleClick = onConnectGoogleClick,
                onTakeTaskClick = onTakeTaskClick,
                onTaskClick = onTaskClick,
                onSeedSamplesClick = onSeedSamplesClick,
                onNavigateDiscoverWithMode = onNavigateDiscoverWithMode
            )
        }
    }
}

@Composable
private fun HomeTopBar(
    profile: UserProfile?,
    activeRole: AccountRole,
    isCloudSynced: Boolean,
    onOpenProfile: () -> Unit,
    onOpenHelp: () -> Unit,
    onToggleTheme: () -> Unit,
    onConnectGoogleClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val isEmployer = activeRole == AccountRole.EMPLOYER
    val roleAccent = if (isEmployer) c.copperFg else c.accentFg

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = TaskyarSpace.lg, end = 6.dp, top = 12.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(TaskyarRadius.sm))
                .clickable(onClick = onOpenProfile)
                .padding(vertical = 4.dp)
                .testTag("home_profile_shortcut")
        ) {
            UserAvatarBadge(
                displayName = profile?.displayName ?: "مریم رضایی",
                size = 38.dp,
                showVerifiedDot = isCloudSynced,
                ringAccent = roleAccent
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = profile?.displayName ?: "همراه ورکی",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(roleAccent)
                    )
                    Text(
                        text = if (isEmployer) "میز کار کارفرما" else "فضای کار مجری",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = roleAccent,
                        maxLines = 1
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenHelp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_help_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "راهنمای ورکی",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (c.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (c.isDark) "حالت روشن" else "حالت تیره",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = { if (!isCloudSynced) onConnectGoogleClick() },
                enabled = !isCloudSynced,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("cloud_sync_pill")
            ) {
                Icon(
                    imageVector = if (isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = if (isCloudSynced) "همگام‌سازی ابری فعال" else "اتصال گوگل",
                    tint = if (isCloudSynced) c.successFg else c.warningFg,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * ── EMPLOYER EXPERIENCE: Asymmetric Executive Command Desk ──
 * Warm bronze-ochre header ledger, 2-column Bento action strip, interactive pipeline,
 * urgent review spotlight, and open hairline-divided order ledger (no outer card box).
 */
@Composable
private fun EmployerHomeWorkspace(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    allTasks: List<TaskRecord>,
    isBusy: Boolean,
    isCloudSynced: Boolean,
    onToggleTheme: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHelp: () -> Unit,
    onConnectGoogleClick: () -> Unit,
    onDelegateClick: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onSeedSamplesClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStage by remember { mutableStateOf<EmployerPipelineStage?>(null) }
    var activeFilter by remember { mutableStateOf(HomeFilter.ALL) }
    var sortMode by remember { mutableStateOf(HomeSort.ACTION_FIRST) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val employerTasks = remember(allTasks) {
        allTasks.filter { it.roleContext == "REQUESTER" }
    }
    val stageCounts = remember(employerTasks) {
        EmployerPipelineStage.entries.associateWith { stage ->
            employerTasks.count { it.pipelineStage() == stage }
        }
    }
    val activeCommitment = remember(employerTasks) {
        employerTasks
            .filter { it.executionEnum != ExecutionStatus.CLOSED && it.paymentEnum != PaymentStatus.CONFIRMED }
            .sumOf { it.buyerTotalPayToman }
    }
    val settledSum = remember(employerTasks) {
        employerTasks
            .filter { it.paymentEnum == PaymentStatus.CONFIRMED }
            .sumOf { it.buyerTotalPayToman }
    }
    val reviewCount = stageCounts[EmployerPipelineStage.REVIEW] ?: 0
    val firstUrgent = remember(employerTasks) {
        employerTasks.firstOrNull { it.needsImmediateAction() }
    }

    val filteredTasks = remember(employerTasks, searchQuery, selectedStage, activeFilter, sortMode) {
        val q = searchQuery.trim()
        val base = employerTasks.filter { task ->
            val matchQ = q.isBlank() ||
                task.title.contains(q, ignoreCase = true) ||
                task.category.contains(q, ignoreCase = true)
            val matchStage = selectedStage == null || task.pipelineStage() == selectedStage
            val matchFilter = when (activeFilter) {
                HomeFilter.ALL -> true
                HomeFilter.ACTION_NEEDED -> task.needsImmediateAction()
                HomeFilter.ONLINE -> task.modeEnum == ExecutionMode.ONLINE
                HomeFilter.IN_PERSON -> task.modeEnum == ExecutionMode.IN_PERSON
                HomeFilter.HYBRID -> task.modeEnum == ExecutionMode.HYBRID
            }
            matchQ && matchStage && matchFilter
        }
        when (sortMode) {
            HomeSort.ACTION_FIRST -> base.sortedWith(
                compareByDescending<TaskRecord> { it.needsImmediateAction() }
                    .thenByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            )
            HomeSort.HIGHEST_NET -> base.sortedByDescending { it.buyerTotalPayToman }
            HomeSort.NEWEST -> base.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = TaskyarSpace.dockClearance)
    ) {
        // ── Full-bleed Command Header Band ──
        item(key = "emp_header_band") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(c.copperSolid)
                )
                HomeTopBar(
                    profile = profile,
                    activeRole = AccountRole.EMPLOYER,
                    isCloudSynced = isCloudSynced,
                    onOpenProfile = onOpenProfile,
                    onOpenHelp = onOpenHelp,
                    onToggleTheme = onToggleTheme,
                    onConnectGoogleClick = onConnectGoogleClick
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Editorial Commitment Readout (open, zero box wrapping!)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "تعهد مالی فعال سفارش‌ها",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.textMuted
                        )
                        AnimatedMoneyCounter(
                            amount = activeCommitment,
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تسویه‌شده تاکنون: ${settings.formatMoney(settledSum)}  ·  ${settings.toDisplayDigits(employerTasks.size.toString())} پرونده",
                            style = MaterialTheme.typography.bodySmall.tabularNums(),
                            color = c.textMuted
                        )
                    }

                    // Asymmetric 2-Column Bento Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Primary Launch Tile (Copper solid accent)
                        Surface(
                            onClick = onDelegateClick,
                            shape = RoundedCornerShape(TaskyarRadius.md),
                            color = c.copperSolid,
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 84.dp)
                                .testTag("home_delegate_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddTask,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "سپردن کار جدید",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "ویزارد ۳ مرحله‌ای و AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        // Review Queue Metric Tile (tappable quick filter!)
                        Surface(
                            onClick = {
                                selectedStage = if (selectedStage == EmployerPipelineStage.REVIEW) null
                                else EmployerPipelineStage.REVIEW
                            },
                            shape = RoundedCornerShape(TaskyarRadius.md),
                            color = if (reviewCount > 0) c.copperBg else c.surfaceMuted,
                            border = if (selectedStage == EmployerPipelineStage.REVIEW) BorderStroke(1.5.dp, c.copperSolid) else null,
                            modifier = Modifier
                                .weight(0.85f)
                                .heightIn(min = 84.dp)
                                .testTag("employer_review_shortcut")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = settings.toDisplayDigits(reviewCount.toString()),
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
                                        color = if (reviewCount > 0) c.copperFg else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (reviewCount > 0) {
                                        Icon(
                                            imageVector = Icons.Rounded.PriorityHigh,
                                            contentDescription = null,
                                            tint = c.copperFg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "منتظر بررسی شما",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (reviewCount > 0) c.copperFg else c.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                TaskyarDivider()
            }
        }

        // ── Interactive Employer Pipeline Section ──
        item(key = "emp_pipeline") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmployerPipelineCanvas(
                    stageCounts = stageCounts,
                    selectedStage = selectedStage,
                    onSelectStage = { selectedStage = it }
                )

                if (firstUrgent != null) {
                    WaitingActionExperiencePanel(
                        title = "اقدام فوری: ${firstUrgent.title}",
                        happened = when {
                            firstUrgent.hasOpenDispute -> "اختلاف باز نیازمند بررسی بی‌طرفانه است."
                            firstUrgent.pendingChangeNote.isNotBlank() -> "پیشنهاد تغییر نسخه ثبت شده است."
                            firstUrgent.executionEnum == ExecutionStatus.DELIVERY_REVIEW -> "تحویل ثبت شده و در انتظار تأیید کیفیت شماست."
                            else -> "آمادهٔ تأیید تسویهٔ مستقل است."
                        },
                        nextStep = firstUrgent.nextActionLabel.ifBlank { "مشاهده و تصمیم‌گیری داخل پرونده" },
                        accentColor = c.copperSolid,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.md))
                            .clickable { onTaskClick(firstUrgent) }
                    )
                }
            }
        }

        // ── Controls Bar directly on canvas ──
        item(key = "emp_controls") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "سفارش‌های کارفرما",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = settings.toDisplayDigits(filteredTasks.size.toString()),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
                            color = c.copperFg,
                            modifier = Modifier
                                .clip(RoundedCornerShape(TaskyarRadius.xs))
                                .background(c.copperBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HelpInfoButton(
                            dialogTitle = "سه وضعیت مستقل در هر سفارش",
                            dialogSubtitle = "اجرا · پول · اختلاف",
                            body = "در ورکی تحویل کار، تأیید واریز و رسیدگی به اختلاف کاملاً مستقل ثبت می‌شوند.",
                            bullets = listOf(
                                "روی مراحل خط جریان بالا بزنید تا سفارش‌ها فوراً فیلتر شوند.",
                                "تغییرات مبلغ یا زمان تا پیش از تأیید دوطرفه نسخهٔ قبلی را تغییر نمی‌دهند."
                            ),
                            onOpenFullGuide = onOpenHelp,
                            testTag = "home_status_help_button"
                        )
                        Box {
                            IconButton(
                                onClick = { sortMenuExpanded = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "مرتب‌سازی: ${sortMode.labelFa}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                HomeSort.entries.forEach { s ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                s.labelFa,
                                                color = if (sortMode == s) c.copperFg else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (sortMode == s) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            sortMode = s
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = onSeedSamplesClick,
                            enabled = !isBusy,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_seed_samples_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = c.copperFg)
                            Spacer(Modifier.width(4.dp))
                            Text("۳ نمونه", style = MaterialTheme.typography.labelMedium, color = c.copperFg)
                        }
                    }
                }

                TaskyarTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جست‌وجو در سفارش‌های سپرده‌شده…",
                    leadingIcon = Icons.Rounded.Search,
                    trailing = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جست‌وجو")
                            }
                        }
                    } else null,
                    testTag = "home_search_input"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    HomeFilter.entries.forEach { filter ->
                        val label = if (filter == HomeFilter.ACTION_NEEDED && reviewCount > 0)
                            "${filter.labelFa} (${settings.toDisplayDigits(reviewCount.toString())})"
                        else filter.labelFa
                        TaskyarFilterPill(
                            label = label,
                            selected = activeFilter == filter,
                            selectedBg = c.copperBg,
                            selectedFg = c.copperFg,
                            onClick = { activeFilter = filter },
                            testTag = "home_filter_${filter.name.lowercase()}"
                        )
                    }
                }
            }
        }

        // Open Borderless Editorial Order Ledger
        OpenTaskLedgerSection(
            tasksState = tasksState,
            filteredTasks = filteredTasks,
            isEmptySource = employerTasks.isEmpty(),
            isEmployer = true,
            onTaskClick = onTaskClick,
            onEmptyAction = {
                if (employerTasks.isEmpty()) onDelegateClick()
                else {
                    searchQuery = ""
                    selectedStage = null
                    activeFilter = HomeFilter.ALL
                }
            },
            onSeedSamples = onSeedSamplesClick
        )
    }
}

/**
 * ── EMPLOYEE EXPERIENCE: Shift Clock Studio & Open Mission Feed ──
 * Indigo-slate top accent band with live arc dial beside net-in-flight readout,
 * 3-column tonal mode launchers, active mission ticket, and open borderless mission list.
 */
@Composable
private fun EmployeeHomeWorkspace(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    allTasks: List<TaskRecord>,
    isBusy: Boolean,
    isCloudSynced: Boolean,
    onToggleTheme: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHelp: () -> Unit,
    onConnectGoogleClick: () -> Unit,
    onTakeTaskClick: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onSeedSamplesClick: () -> Unit,
    onNavigateDiscoverWithMode: (ExecutionMode) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(HomeFilter.ALL) }

    val executorTasks = remember(allTasks) {
        allTasks.filter { it.roleContext == "EXECUTOR" }
    }
    val openExecutorTasks = remember(executorTasks) {
        executorTasks.filter { it.executionEnum != ExecutionStatus.CLOSED }
    }
    val netInFlight = remember(openExecutorTasks) {
        openExecutorTasks.filter { it.paymentEnum != PaymentStatus.CONFIRMED }.sumOf { it.executorNetToman }
    }
    val actionCount = remember(executorTasks) { executorTasks.count { it.needsImmediateAction() } }
    val activeMission = remember(executorTasks) {
        executorTasks.firstOrNull {
            it.executionEnum == ExecutionStatus.IN_PROGRESS ||
                it.executionEnum == ExecutionStatus.DELIVERY_REVIEW ||
                it.paymentEnum == PaymentStatus.READY_TO_SETTLE
        }
    }

    val filteredTasks = remember(executorTasks, searchQuery, activeFilter) {
        val q = searchQuery.trim()
        executorTasks.filter { task ->
            val matchQ = q.isBlank() ||
                task.title.contains(q, ignoreCase = true) ||
                task.category.contains(q, ignoreCase = true)
            val matchFilter = when (activeFilter) {
                HomeFilter.ALL -> true
                HomeFilter.ACTION_NEEDED -> task.needsImmediateAction()
                HomeFilter.ONLINE -> task.modeEnum == ExecutionMode.ONLINE
                HomeFilter.IN_PERSON -> task.modeEnum == ExecutionMode.IN_PERSON
                HomeFilter.HYBRID -> task.modeEnum == ExecutionMode.HYBRID
            }
            matchQ && matchFilter
        }.sortedWith(
            compareByDescending<TaskRecord> { it.needsImmediateAction() }
                .thenByDescending { it.updatedAt?.toDate()?.time ?: 0L }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = TaskyarSpace.dockClearance)
    ) {
        // ── Full-bleed Shift Studio Header Band ──
        item(key = "ee_header_band") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(c.accentSolid)
                )
                HomeTopBar(
                    profile = profile,
                    activeRole = AccountRole.EMPLOYEE,
                    isCloudSynced = isCloudSynced,
                    onOpenProfile = onOpenProfile,
                    onOpenHelp = onOpenHelp,
                    onToggleTheme = onToggleTheme,
                    onConnectGoogleClick = onConnectGoogleClick
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "درآمد خالص در جریان",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.textMuted
                            )
                            AnimatedMoneyCounter(
                                amount = netInFlight,
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${settings.toDisplayDigits(openExecutorTasks.size.toString())} مأموریت فعال · ${settings.toDisplayDigits(actionCount.toString())} نیازمند پیگیری",
                                style = MaterialTheme.typography.bodySmall.tabularNums(),
                                color = c.textMuted
                            )
                        }
                        TaskyarPrimaryButton(
                            text = "کشف کار",
                            icon = Icons.Rounded.Explore,
                            onClick = onTakeTaskClick,
                            height = 48.dp,
                            testTag = "home_take_task_button"
                        )
                    }

                    // Shift Capacity Dial embedded directly inside studio header
                    EmployeeShiftDialCard(
                        availableUntilHour = profile?.availableUntilHour ?: 21,
                        activeTasksCount = openExecutorTasks.size,
                        netInFlightToman = netInFlight,
                        minHourlyToman = profile?.minHourlyToman ?: 120_000L,
                        onAdjustUntilClick = onOpenProfile
                    )
                }
                TaskyarDivider()
            }
        }

        // ── Quick Mode Discovery Tiles + Active Mission Spotlight ──
        item(key = "ee_launchers") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExecutionMode.entries.forEach { mode ->
                        val (icon, tint, bg) = when (mode) {
                            ExecutionMode.ONLINE -> Triple(Icons.Rounded.LaptopMac, c.successFg, c.successBg.copy(alpha = 0.65f))
                            ExecutionMode.IN_PERSON -> Triple(Icons.Rounded.LocationOn, c.copperFg, c.copperBg.copy(alpha = 0.65f))
                            ExecutionMode.HYBRID -> Triple(Icons.Rounded.Layers, c.accentFg, c.accentBg.copy(alpha = 0.65f))
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                                .clip(RoundedCornerShape(TaskyarRadius.md))
                                .background(bg)
                                .clickable { onNavigateDiscoverWithMode(mode) }
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                                .testTag("home_mode_card_${mode.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            Text(
                                text = mode.labelFa,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (activeMission != null) {
                    WaitingActionExperiencePanel(
                        title = activeMission.title,
                        happened = when {
                            activeMission.paymentEnum == PaymentStatus.READY_TO_SETTLE -> "تحویل پذیرفته شده و منتظر تسویهٔ نهایی است."
                            activeMission.executionEnum == ExecutionStatus.DELIVERY_REVIEW -> "تحویل ارسال شده و منتظر بررسی کارفرماست."
                            else -> "مأموریت در حال اجرا است؛ جزئیات تحویل را تکمیل کنید."
                        },
                        nextStep = activeMission.nextActionLabel.ifBlank { "باز کردن جزئیات مأموریت" },
                        accentColor = if (activeMission.paymentEnum == PaymentStatus.READY_TO_SETTLE) c.successFg else c.accentFg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.md))
                            .clickable { onTaskClick(activeMission) }
                    )
                }
            }
        }

        // ── Employee Missions Controls directly on canvas ──
        item(key = "ee_controls") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "کارهای من (مجری)",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = settings.toDisplayDigits(filteredTasks.size.toString()),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
                            color = c.accentFg,
                            modifier = Modifier
                                .clip(RoundedCornerShape(TaskyarRadius.xs))
                                .background(c.accentBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    TextButton(
                        onClick = onSeedSamplesClick,
                        enabled = !isBusy,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_seed_samples_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = c.accentFg)
                        Spacer(Modifier.width(4.dp))
                        Text("۳ نمونه", style = MaterialTheme.typography.labelMedium, color = c.accentFg)
                    }
                }

                TaskyarTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جست‌وجو در کارهای من…",
                    leadingIcon = Icons.Rounded.Search,
                    trailing = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جست‌وجو")
                            }
                        }
                    } else null,
                    testTag = "home_search_input"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    HomeFilter.entries.forEach { filter ->
                        TaskyarFilterPill(
                            label = filter.labelFa,
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            testTag = "home_filter_${filter.name.lowercase()}"
                        )
                    }
                }
            }
        }

        OpenTaskLedgerSection(
            tasksState = tasksState,
            filteredTasks = filteredTasks,
            isEmptySource = executorTasks.isEmpty(),
            isEmployer = false,
            onTaskClick = onTaskClick,
            onEmptyAction = {
                if (executorTasks.isEmpty()) onTakeTaskClick()
                else {
                    searchQuery = ""
                    activeFilter = HomeFilter.ALL
                }
            },
            onSeedSamples = onSeedSamplesClick
        )
    }
}

private fun LazyListScope.OpenTaskLedgerSection(
    tasksState: DataState<List<TaskRecord>>,
    filteredTasks: List<TaskRecord>,
    isEmptySource: Boolean,
    isEmployer: Boolean,
    onTaskClick: (TaskRecord) -> Unit,
    onEmptyAction: () -> Unit,
    onSeedSamples: () -> Unit
) {
    when (tasksState) {
        is DataState.Loading -> {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    repeat(3) { idx ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShimmerBox(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(TaskyarRadius.sm))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                ShimmerBox(modifier = Modifier.fillMaxWidth(0.72f).height(14.dp))
                                ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(11.dp))
                            }
                        }
                        if (idx < 2) TaskyarDivider()
                    }
                }
            }
        }

        is DataState.Error -> {
            item {
                Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 8.dp)) {
                    TaskyarCalloutCard(
                        title = "خطا در دریافت پرونده‌ها",
                        body = tasksState.message,
                        isDanger = true
                    )
                }
            }
        }

        is DataState.Success -> {
            if (filteredTasks.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = if (isEmployer) Icons.Rounded.Inbox else Icons.Rounded.Explore,
                        title = when {
                            isEmptySource && isEmployer -> "هنوز سفارشی ثبت نکرده‌اید"
                            isEmptySource -> "هنوز کار اجرایی ندارید"
                            else -> "موردی با این فیلتر پیدا نشد"
                        },
                        body = when {
                            isEmptySource && isEmployer -> "اولین کار خود را با توافق‌نامهٔ شفاف بسپارید یا ۳ نمونهٔ ورکی را بارگذاری کنید."
                            isEmptySource -> "از تب «کشف کار» فرصتی متناسب با کف درآمد ساعتی خود انتخاب کنید."
                            else -> "فیلتر یا عبارت جست‌وجو را پاک کنید تا همهٔ موارد نمایش داده شوند."
                        },
                        action = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TaskyarSecondaryButton(
                                    text = when {
                                        isEmptySource && isEmployer -> "سپردن اولین کار"
                                        isEmptySource -> "کشف فرصت‌ها"
                                        else -> "نمایش همه"
                                    },
                                    onClick = onEmptyAction
                                )
                                if (isEmptySource) {
                                    TaskyarSecondaryButton(
                                        text = "۳ نمونه",
                                        onClick = onSeedSamples
                                    )
                                }
                            }
                        }
                    )
                }
            } else {
                item(key = "open_task_top_rule") {
                    TaskyarDivider()
                }
                items(
                    count = filteredTasks.size,
                    key = { idx -> filteredTasks[idx].id },
                    contentType = { "task_row" }
                ) { index ->
                    val task = filteredTasks[index]
                    HomeTaskRow(
                        task = task,
                        onClick = { onTaskClick(task) }
                    )
                    TaskyarDivider(modifier = Modifier.padding(horizontal = TaskyarSpace.lg))
                }
            }
        }
    }

    item(key = "footnote") {
        val c = TaskyarTheme.colors
        Text(
            text = "وعدهٔ ورکی: اجرا، پول و اختلاف سه وضعیت مستقل هستند. تحویل فایل هرگز به‌تنهایی به معنی «واریز تأییدشده» نیست.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 16.dp)
        )
    }
}

@Composable
private fun HomeTaskRow(
    task: TaskRecord,
    onClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val needsAction = remember(task.pendingChangeNote, task.hasOpenDispute, task.executionStatus, task.paymentStatus) {
        task.needsImmediateAction()
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isRequesterTask = task.roleContext == "REQUESTER"
    val moneyValue = settings.formatMoney(if (isRequesterTask) task.buyerTotalPayToman else task.executorNetToman)
    val accent = if (isRequesterTask) c.copperSolid else c.accentSolid
    val accentFg = if (isRequesterTask) c.copperFg else c.accentFg

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (needsAction) accent.copy(alpha = 0.04f) else MaterialTheme.colorScheme.surface)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("task_card_${task.id}")
            .padding(end = TaskyarSpace.lg, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(48.dp)
                .background(if (needsAction) accent else Color.Transparent)
        )
        Spacer(Modifier.width(13.dp))

        ModeThumbnail(
            mode = task.modeEnum,
            size = 44.dp,
            cornerRadius = TaskyarRadius.sm
        )
        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = moneyValue,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabularNums(),
                        color = if (isRequesterTask) MaterialTheme.colorScheme.onSurface else c.successFg,
                        maxLines = 1
                    )
                    Text(
                        text = if (isRequesterTask) "جمع سفارش" else "خالص مجری",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
            }

            Text(
                text = "${task.modeEnum.labelFa} · ${task.category} · ${task.deadlineText}",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            IndependentStatusStrip(
                executionStatus = task.executionEnum,
                paymentStatus = task.paymentEnum,
                hasOpenDispute = task.hasOpenDispute,
                compact = true
            )

            if (needsAction && task.nextActionLabel.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = task.nextActionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
