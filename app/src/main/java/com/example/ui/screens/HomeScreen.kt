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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.ReferenceOpportunities
import com.example.data.TaskRecord
import com.example.data.UserProfile
import com.example.ui.DataState
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarHeroSurface
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarSegmentedControl
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.WorkiCircleIconButton
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.pressScale
import com.example.ui.components.workiCardBorder
import com.example.ui.components.workiSoftShadow
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

/**
 * Exact visual implementation of PDF Pages 2, 3, 4 (Light) & Pages 20, 21, 22 (Dark).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    isBusy: Boolean,
    isCloudSynced: Boolean,
    onToggleTheme: () -> Unit,
    onSwitchRole: (AccountRole) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenHelp: () -> Unit,
    onConnectGoogleClick: () -> Unit,
    onDelegateClick: () -> Unit,
    onTakeTaskClick: () -> Unit,
    onOpenEarningsClick: () -> Unit,
    onOpenInsightsClick: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onSeedSamplesClick: () -> Unit,
    onNavigateDiscoverWithMode: (ExecutionMode) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val activeRole = LocalAccountRole.current
    val allTasks = (tasksState as? DataState.Success)?.data.orEmpty()
    val firstName = remember(profile?.displayName) {
        (profile?.displayName ?: "مریم").trim().split(" ").firstOrNull().orEmpty().ifBlank { "مریم" }
    }
    val hasAlert = allTasks.any {
        it.executionEnum == ExecutionStatus.DELIVERY_REVIEW ||
            it.pendingChangeNote.isNotBlank() ||
            it.hasOpenDispute
    }

    var showFinderSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = TaskyarSpace.lg,
            end = TaskyarSpace.lg,
            top = 12.dp,
            bottom = TaskyarSpace.dockClearance + 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Shared Top Header (pp. 2, 3, 20, 21) ──
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(TaskyarRadius.pill))
                        .clickable(onClick = onOpenProfile)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatarBadge(
                        displayName = firstName,
                        size = 46.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "سلام $firstName",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            ),
                            color = c.plumHeadline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "فضای کار: شخصی",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                            maxLines = 1
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkiCircleIconButton(
                        icon = Icons.Outlined.Shield,
                        contentDescription = "راهنما و ایمنی",
                        onClick = onOpenHelp,
                        testTag = "home_help_button"
                    )
                    WorkiCircleIconButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = "اعلان‌ها",
                        onClick = onOpenNotifications,
                        badgeDot = hasAlert,
                        testTag = "home_notifications_button"
                    )
                }
            }
        }

        // ── Full-Width Role Segmented Control ("کار می‌سپارم" / "کار می‌گیرم") ──
        item(key = "role_toggle") {
            TaskyarSegmentedControl(
                options = listOf(AccountRole.EMPLOYER, AccountRole.EMPLOYEE),
                selected = activeRole,
                labelOf = { if (it == AccountRole.EMPLOYER) "کار می‌سپارم" else "کار می‌گیرم" },
                onSelect = onSwitchRole,
                testTagPrefix = "role_switch"
            )
        }

        // ── Distinct Role Workspace Content ──
        item(key = "role_workspace") {
            AnimatedContent(
                targetState = activeRole,
                transitionSpec = {
                    if (settings.reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    else fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                },
                label = "home_role_content"
            ) { role ->
                if (role == AccountRole.EMPLOYER) {
                    EmployerHomeContent(
                        allTasks = allTasks,
                        onOpenFinderSheet = { showFinderSheet = true },
                        onDelegateClick = onDelegateClick,
                        onTaskClick = onTaskClick,
                        onSeedSamplesClick = onSeedSamplesClick
                    )
                } else {
                    EmployeeHomeContent(
                        allTasks = allTasks,
                        onTakeTaskClick = onTakeTaskClick,
                        onOpenEarningsClick = onOpenEarningsClick,
                        onOpenProfile = onOpenProfile,
                        onTaskClick = onTaskClick,
                        onNavigateDiscoverWithMode = onNavigateDiscoverWithMode
                    )
                }
            }
        }
    }

    // ── PDF Pages 4 & 22: "چطور فرد را پیدا کنیم؟" Modal Bottom Sheet ──
    if (showFinderSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFinderSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.background,
            scrimColor = Color.Black.copy(alpha = 0.45f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TaskyarSpace.lg)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "چطور فرد را پیدا کنیم؟",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp
                    ),
                    color = c.plumHeadline,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                WorkiListRowCard(
                    title = "قیمت ثابت",
                    subtitle = "اولین فرد واجد شرایط",
                    icon = Icons.Outlined.Description,
                    onClick = { showFinderSheet = false; onDelegateClick() }
                )
                WorkiListRowCard(
                    title = "پیشنهاد بگیر",
                    subtitle = "قیمت، زمان و تجربه",
                    icon = Icons.Outlined.Description,
                    onClick = { showFinderSheet = false; onDelegateClick() }
                )
                WorkiListRowCard(
                    title = "دعوت مستقیم",
                    subtitle = "همکاران قبلی",
                    icon = Icons.Outlined.Description,
                    onClick = { showFinderSheet = false; onDelegateClick() }
                )
                WorkiListRowCard(
                    title = "مرحلهٔ شناخت",
                    subtitle = "برای کار مبهم، پولی و کوچک",
                    icon = Icons.Outlined.Description,
                    onClick = { showFinderSheet = false; onDelegateClick() }
                )
            }
        }
    }
}

@Composable
private fun EmployerHomeContent(
    allTasks: List<TaskRecord>,
    onOpenFinderSheet: () -> Unit,
    onDelegateClick: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onSeedSamplesClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var promptText by remember { mutableStateOf("") }
    var activeChip by remember { mutableIntStateOf(0) } // 0=نمونه‌ها, 1=دوباره بسپار, 2=دسته‌ها

    val urgentTask = remember(allTasks) {
        allTasks.firstOrNull { it.executionEnum == ExecutionStatus.DELIVERY_REVIEW }
            ?: allTasks.firstOrNull { it.roleContext == "REQUESTER" }
            ?: allTasks.firstOrNull()
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // ── Hero Deep Plum Gradient Card (pp. 2 & 20) ──
        TaskyarHeroSurface(
            shape = RoundedCornerShape(TaskyarRadius.xxl),
            contentPadding = 20.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "چه نتیجه‌ای می‌خوای؟",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = Color.White
                )

                // White / dark rounded prompt box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 78.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (c.isDark) Color(0xFF21181D) else Color.White)
                        .border(
                            width = if (c.isDark) 1.dp else 0.dp,
                            color = if (c.isDark) Color.White.copy(alpha = 0.08f) else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (promptText.isEmpty()) {
                        Text(
                            text = "تا جمعه ۲۰ محصولم آمادهٔ انتشار بشه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }
                    BasicTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(c.accentSolid),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // RTL start (right): Circular white-outlined Mic button (PDF pp. 2 & 20)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(52.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.78f), CircleShape)
                            .clickable(onClick = onDelegateClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "ثبت صوتی یا دستیار هوشمند",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // RTL end (left): Wide white "ادامه" pill button (PDF pp. 2 & 20)
                    Surface(
                        onClick = onOpenFinderSheet,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = if (c.isDark) 0.dp else 4.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("home_hero_continue_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "ادامه",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (c.isDark) Color(0xFF4B032C) else c.accentSolid
                            )
                        }
                    }
                }
            }
        }

        // ── Urgent Alert Banner Row (pp. 2 & 20) ──
        WorkiListRowCard(
            title = urgentTask?.title ?: "عکس ۱۰ محصول تحویل شد",
            subtitle = when {
                urgentTask == null -> "${settings.toDisplayDigits("18")} ساعت برای بررسی"
                urgentTask.executionEnum == ExecutionStatus.DELIVERY_REVIEW ->
                    "${settings.toDisplayDigits("18")} ساعت برای بررسی"
                else -> "${urgentTask.executionEnum.labelFa} · ${urgentTask.paymentEnum.labelFa}"
            },
            icon = Icons.Outlined.Notifications,
            onClick = { if (urgentTask != null) onTaskClick(urgentTask) else onSeedSamplesClick() }
        )

        // ── 3 Filter Pills Row ("نمونه‌ها" / "دوباره بسپار" / "دسته‌ها") ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskyarFilterPill(
                label = "نمونه‌ها",
                selected = activeChip == 0,
                onClick = { activeChip = 0 },
                modifier = Modifier.weight(1f)
            )
            TaskyarFilterPill(
                label = "دوباره بسپار",
                selected = activeChip == 1,
                onClick = { activeChip = 1 },
                modifier = Modifier.weight(1f)
            )
            TaskyarFilterPill(
                label = "دسته‌ها",
                selected = activeChip == 2,
                onClick = { activeChip = 2 },
                modifier = Modifier.weight(1f)
            )
        }

        // ── 2×2 Bento Template Grid (solid plum featured card!) ──
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TemplateBentoCard(
                    title = "فایل فروش",
                    subtitle = "${settings.toDisplayDigits("20")} محصول، ${settings.toDisplayDigits("350")} هزار",
                    icon = Icons.Outlined.Description,
                    featuredPlum = true,
                    onClick = onDelegateClick,
                    modifier = Modifier.weight(1f)
                )
                TemplateBentoCard(
                    title = "عکس محصول",
                    subtitle = "${settings.toDisplayDigits("20")} عکس، ${settings.toDisplayDigits("600")} هزار",
                    icon = Icons.Rounded.PhotoCamera,
                    featuredPlum = false,
                    onClick = onDelegateClick,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TemplateBentoCard(
                    title = "زیرنویس ویدئو",
                    subtitle = "قیمت با پیشنهاد",
                    icon = Icons.Outlined.Videocam,
                    featuredPlum = false,
                    onClick = onDelegateClick,
                    modifier = Modifier.weight(1f)
                )
                TemplateBentoCard(
                    title = "تمرین مصاحبه",
                    subtitle = "جلسهٔ آنلاین",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    featuredPlum = false,
                    onClick = onDelegateClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmployeeHomeContent(
    allTasks: List<TaskRecord>,
    onTakeTaskClick: () -> Unit,
    onOpenEarningsClick: () -> Unit,
    onOpenProfile: () -> Unit,
    onTaskClick: (TaskRecord) -> Unit,
    onNavigateDiscoverWithMode: (ExecutionMode) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var selectedHour by remember { mutableIntStateOf(20) }
    var activeFilter by remember { mutableIntStateOf(0) } // 0=کارهای مناسب, 1=اعتبار من, 2=پول من
    val primaryOpp = ReferenceOpportunities.first()
    val secondaryOpp = ReferenceOpportunities.getOrNull(1)
    val acceptedPendingTask = remember(allTasks) {
        allTasks.firstOrNull {
            it.executionEnum == ExecutionStatus.ACCEPTED && it.paymentEnum != PaymentStatus.CONFIRMED
        } ?: allTasks.firstOrNull { it.roleContext == "EXECUTOR" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // ── Espresso Obsidian Hero Card ("امروز تا کی وقت داری؟" — pp. 3 & 21) ──
        val empShape = RoundedCornerShape(TaskyarRadius.xxl)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .workiSoftShadow(empShape, elevation = 16.dp)
                .clip(empShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(c.employeeHeroTop, c.employeeHeroBottom)
                    )
                )
                .border(
                    width = if (c.isDark) 1.dp else 0.75.dp,
                    color = if (c.isDark) c.hairline else Color.White.copy(alpha = 0.06f),
                    shape = empShape
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "امروز تا کی وقت داری؟",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = if (c.isDark) c.plumHeadline else Color(0xFFF3CFE2)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroTimeChip(
                        label = "تا ${settings.toDisplayDigits("20:00")}",
                        selected = selectedHour == 20,
                        onClick = { selectedHour = 20 },
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeChip(
                        label = "تا ${settings.toDisplayDigits("22:00")}",
                        selected = selectedHour == 22,
                        onClick = { selectedHour = 22 },
                        modifier = Modifier.weight(1f)
                    )
                    HeroTimeChip(
                        label = "فیلترها",
                        selected = false,
                        onClick = onTakeTaskClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ── Alert Strip Card (pp. 3 & 21) ──
        WorkiListRowCard(
            title = acceptedPendingTask?.title ?: "فایل قیمت پذیرفته شد",
            subtitle = "واریز هنوز تأیید نشده",
            icon = Icons.Outlined.Notifications,
            onClick = {
                if (acceptedPendingTask != null) onTaskClick(acceptedPendingTask)
                else onOpenEarningsClick()
            }
        )

        // ── 3 Filter Pills Row ("کارهای مناسب" / "اعتبار من" / "پول من") ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskyarFilterPill(
                label = "کارهای مناسب",
                selected = activeFilter == 0,
                onClick = { activeFilter = 0 },
                modifier = Modifier.weight(1f)
            )
            TaskyarFilterPill(
                label = "اعتبار من",
                selected = activeFilter == 1,
                onClick = { activeFilter = 1; onOpenProfile() },
                modifier = Modifier.weight(1f)
            )
            TaskyarFilterPill(
                label = "پول من",
                selected = activeFilter == 2,
                onClick = { activeFilter = 2; onOpenEarningsClick() },
                modifier = Modifier.weight(1f)
            )
        }

        // ── Primary Opportunity Card with Huge "۳۰۸" Net Payout (pp. 3 & 21) ──
        val cardShape = RoundedCornerShape(TaskyarRadius.xl)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .workiSoftShadow(cardShape, elevation = 12.dp),
            shape = cardShape,
            color = MaterialTheme.colorScheme.surface,
            border = workiCardBorder()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = primaryOpp.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "دورکاری، حدود ${settings.toDisplayDigits(primaryOpp.estimatedMinutes.toString())} دقیقه، تا ${settings.toDisplayDigits("20:00")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = settings.toDisplayDigits((primaryOpp.netReceiveToman / 1000).toString()),
                            style = MaterialTheme.typography.displayLarge.tabularNums().copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = c.plumHeadline
                        )
                        Text(
                            text = "هزار به تو",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                    }
                }

                Text(
                    text = "دستمزد ${settings.toDisplayDigits("350")}، کارمزد ${settings.toDisplayDigits("42")}. سفارش‌دهنده: ${settings.toDisplayDigits("7")} تسویه از ${settings.toDisplayDigits("8")} در مهلت",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskyarPrimaryButton(
                        text = "پیشنهاد می‌دم",
                        onClick = onTakeTaskClick,
                        height = 48.dp,
                        modifier = Modifier.weight(1.35f)
                    )
                    TaskyarSecondaryButton(
                        text = "سؤال دارم",
                        onClick = onTakeTaskClick,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "رد",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = c.textMuted,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(TaskyarRadius.pill))
                            .clickable(onClick = onTakeTaskClick)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // ── Secondary Opportunity Row Card (pp. 3 & 21) ──
        if (secondaryOpp != null) {
            WorkiListRowCard(
                title = secondaryOpp.title,
                subtitle = "${secondaryOpp.mode.labelFa}، تا ${settings.toDisplayDigits((secondaryOpp.grossFeeToman / 1000).toString())} هزار دستمزد",
                icon = Icons.Outlined.Description,
                onClick = { onNavigateDiscoverWithMode(secondaryOpp.mode) }
            )
        }
    }
}

@Composable
private fun HeroTimeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(TaskyarRadius.pill)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) Color.White else Color.Transparent)
            .border(
                width = if (selected) 0.dp else 1.2.dp,
                color = if (selected) Color.Transparent else Color.White.copy(alpha = 0.55f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color(0xFF1D171A) else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TemplateBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    featuredPlum: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(TaskyarRadius.xl)

    Box(
        modifier = modifier
            .heightIn(min = 132.dp)
            .pressScale(interactionSource, 0.97f)
            .let {
                if (featuredPlum) it.shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = c.accentSolid.copy(alpha = 0.28f),
                    spotColor = c.accentSolid.copy(alpha = 0.36f)
                ) else it.workiSoftShadow(shape, elevation = 12.dp)
            }
            .clip(shape)
            .background(
                if (featuredPlum) Brush.verticalGradient(
                    colors = listOf(c.primaryButtonTop, c.primaryButtonBottom)
                ) else Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
                )
            )
            .border(
                width = if (!featuredPlum) (if (c.isDark) 1.dp else 0.75.dp) else if (c.isDark) 1.dp else 0.dp,
                color = if (!featuredPlum) (if (c.isDark) c.hairline else c.cardBorderLight) else if (c.isDark) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (featuredPlum) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (featuredPlum) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (featuredPlum) Color.White.copy(alpha = 0.85f) else c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
