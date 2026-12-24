package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiDeliveryCheckResult
import com.example.data.AgreementRevision
import com.example.data.BranchStatus
import com.example.data.DisputeScenario
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.TaskBranch
import com.example.data.TaskRecord
import com.example.ui.AiTaskState
import com.example.ui.components.AnimatedConfirmedBadge
import com.example.ui.components.HelpInfoButton
import com.example.ui.components.IndependentStatusStrip
import com.example.ui.components.InteractiveWorkflowTimeline
import com.example.ui.components.ModeThumbnail
import com.example.ui.components.RiskPill
import com.example.ui.components.StatusPill
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTabBar
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.TransparentEconomicsCard
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.WaitingActionExperiencePanel
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

private data class SampleProposal(
    val id: String,
    val name: String,
    val evidence: String,
    val durationMinutes: Int,
    val priceToman: Int,
    val tag: String
)

private enum class DetailWorkspaceTab(val labelFa: String) {
    EXECUTION("اجرا و مراحل"),
    FINANCE("مالی و پیشنهادها"),
    CONTRACT("قرارداد و تاریخچه")
}

@Composable
fun TaskDetailScreen(
    task: TaskRecord,
    branches: List<TaskBranch>,
    revisions: List<AgreementRevision>,
    deliveryAiState: AiTaskState<AiDeliveryCheckResult>,
    disputeAiState: AiTaskState<String>,
    onBack: () -> Unit,
    onCopiedNotice: () -> Unit,
    onAdvanceStatus: (ExecutionStatus, PaymentStatus, String, String?, Int?) -> Unit,
    onSelectProposal: (String, Int, Int) -> Unit,
    onProposeChange: (String, Int, Int) -> Unit,
    onResolveChange: (Boolean) -> Unit,
    onUpdateBranch: (TaskBranch, BranchStatus, String, PaymentStatus) -> Unit,
    onAddBranch: (String, String, Int) -> Unit,
    onChainNextTask: () -> Unit,
    onRunAiDeliveryCheck: (String, Int) -> Unit,
    onRunAiDisputeSummary: (DisputeScenario, String) -> Unit,
    onFileDispute: (DisputeScenario, Boolean, String, String) -> Unit,
    onDeleteTask: () -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val c = TaskyarTheme.colors
    val activeRole = LocalAccountRole.current
    val settings = LocalAppSettings.current
    val roleAccent = if (activeRole == AccountRole.EMPLOYER) c.copperSolid else c.accentSolid

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var activeTab by remember { mutableStateOf(DetailWorkspaceTab.EXECUTION) }
    var showChangeDialog by remember { mutableStateOf(false) }
    var showDeliveryDialog by remember { mutableStateOf(false) }
    var showDisputeDialog by remember { mutableStateOf(false) }
    var showAgreementDialog by remember { mutableStateOf(false) }
    var showAddBranchDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editingBranch by remember { mutableStateOf<TaskBranch?>(null) }

    val comparableProposals = remember(task.id, task.grossFeeToman, task.estimatedMinutes) {
        listOf(
            SampleProposal("p1", "سینا کریمی", "۹ تحویل به‌موقع از ۱۰ · ۲ مشتری تکراری", task.estimatedMinutes, task.grossFeeToman, "متوازن"),
            SampleProposal("p2", "الهام موسوی", "تازه‌وارد واجد شرایط · آزمون عملی تأییدشده", (task.estimatedMinutes * 1.15f).toInt(), (task.grossFeeToman * 0.92f).toInt(), "سهمیهٔ تازه‌وارد"),
            SampleProposal("p3", "آرش نادری", "۱۸ تحویل مرتبط · پاسخ زیر ۲ ساعت", (task.estimatedMinutes * 0.85f).toInt().coerceAtLeast(30), (task.grossFeeToman * 1.12f).toInt(), "سریع‌ترین")
        )
    }

    val branchSums = remember(branches) {
        var confirmed = 0
        var ready = 0
        var disputed = 0
        var total = 0
        branches.forEach { b ->
            total += b.feeToman
            when (b.paymentEnum) {
                PaymentStatus.CONFIRMED -> confirmed += b.feeToman
                PaymentStatus.READY_TO_SETTLE -> ready += b.feeToman
                PaymentStatus.DISPUTED -> disputed += b.feeToman
                else -> {}
            }
        }
        arrayOf(confirmed, ready, disputed, total.coerceAtLeast(1))
    }
    val branchConfirmedSum = branchSums[0]
    val branchReadySum = branchSums[1]
    val branchDisputedSum = branchSums[2]
    val branchTotalSum = branchSums[3]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Flat Sticky Top Navigation Header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(roleAccent)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("detail_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "پرونده و توافق‌نامه",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())} · ${activeRole.labelFa}",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = c.textMuted,
                        maxLines = 1
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HelpInfoButton(
                        dialogTitle = "وضعیت‌های مستقل و تغییرات نسخه‌دار",
                        dialogSubtitle = "شفافیت توافق‌نامه در طول اجرا",
                        body = "در صفحهٔ پرونده می‌توانید پیشرفت اجرا، وضعیت پول، تغییر نسخه و شعب را مستقل مدیریت کنید.",
                        bullets = listOf(
                            "تغییر نسخه (v1 → v2): تا پیش از تأیید دوطرفه، نسخهٔ قبلی همچنان معتبر می‌ماند.",
                            "محدودهٔ تقریبی: اگر در تنظیمات فعال باشد، نشانی تا پیش از «آمادهٔ شروع» محافظت می‌شود.",
                            "توقف ایمنی یا اختلاف: گزارش‌های حساس در صف فوری ثبت می‌شوند و سایر شعب سالم را مسدود نمی‌کنند."
                        ),
                        onOpenFullGuide = onOpenHelp,
                        testTag = "detail_help_button"
                    )
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(48.dp).testTag("detail_delete_button")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف پرونده", tint = c.dangerFg, modifier = Modifier.size(20.dp))
                    }
                }
            }
            TaskyarDivider()
        }

        // ── Main Scrollable Dossier Content ──
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // ── 1. Case Dossier Masthead ──
            item(key = "case_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = TaskyarSpace.lg, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        ModeThumbnail(mode = task.modeEnum, size = 48.dp, cornerRadius = TaskyarRadius.sm)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${task.modeEnum.labelFa} · ${task.commitmentEnum.labelFa}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                                RiskPill(task.riskEnum)
                            }
                        }
                    }

                    Text(
                        text = task.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Tonal Dual-Axis Progress Strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaskyarRadius.sm))
                            .background(c.surfaceMuted.copy(alpha = 0.7f))
                            .padding(12.dp)
                    ) {
                        IndependentStatusStrip(
                            executionStatus = task.executionEnum,
                            paymentStatus = task.paymentEnum,
                            hasOpenDispute = task.hasOpenDispute,
                            darkSurface = false
                        )
                    }

                    InteractiveWorkflowTimeline(
                        currentStatus = task.executionEnum,
                        paymentStatus = task.paymentEnum
                    )

                    if (task.parentTaskId.isNotBlank()) {
                        Text(
                            text = "متصل به خروجی تأییدشدهٔ پروندهٔ قبلی",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.accentFg
                        )
                    }

                    // Contextual Waiting / Confirmed Experience Panels
                    when {
                        task.paymentEnum == PaymentStatus.CONFIRMED -> AnimatedConfirmedBadge(
                            label = "تسویه و واریز تأیید شده است",
                            subtitle = "وضعیت پول به‌صورت مستقل از اجرا تأیید و نهایی شده است."
                        )
                        task.executionEnum == ExecutionStatus.PUBLISHED -> WaitingActionExperiencePanel(
                            title = "در انتظار دریافت پیشنهاد",
                            happened = "سفارش منتشر شده و آمادهٔ مقایسهٔ پیشنهادها در تب مالی است.",
                            nextStep = "پیشنهاد مناسب را انتخاب کنید تا وارد مرحلهٔ «آمادهٔ شروع» شود.",
                            accentColor = c.accentFg
                        )
                        task.executionEnum == ExecutionStatus.DELIVERY_REVIEW -> WaitingActionExperiencePanel(
                            title = "تحویل ثبت شده — منتظر بررسی مستقل",
                            happened = "خروجی توسط مجری ثبت شده؛ واریز هنوز تأیید نشده است.",
                            nextStep = "کیفیت تحویل را بررسی کرده و پذیرش یا درخواست بازنگری را ثبت کنید.",
                            accentColor = c.warningFg
                        )
                        task.paymentEnum == PaymentStatus.READY_TO_SETTLE -> WaitingActionExperiencePanel(
                            title = "آمادهٔ تأیید تسویه",
                            happened = "کیفیت کار پذیرفته شده است و نوبت تأیید پرداخت مستقل است.",
                            nextStep = "پس از واریز وجه، دکمهٔ تأیید واریز و بستن پرونده را بزنید.",
                            accentColor = c.successFg
                        )
                    }
                }
            }

            // ── 2. Flat Underline Workspace Tabs ──
            item(key = "workspace_tabs") {
                TaskyarTabBar(
                    tabs = DetailWorkspaceTab.entries,
                    selected = activeTab,
                    labelOf = { it.labelFa },
                    onSelect = { activeTab = it },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface),
                    testTagPrefix = "detail_tab"
                )
            }

            // ── 3. Tab-Scoped Open Workspace Content ──
            when (activeTab) {
                DetailWorkspaceTab.EXECUTION -> {
                    // 3-Tile Compact Utility Strip
                    item(key = "utility_actions") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TaskyarSpace.lg, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DossierUtilityTile(
                                icon = Icons.Rounded.ContentCopy,
                                label = "متن توافق",
                                tint = MaterialTheme.colorScheme.onSurface,
                                bg = MaterialTheme.colorScheme.surface,
                                onClick = { showAgreementDialog = true },
                                testTag = "detail_copy_agreement_button",
                                modifier = Modifier.weight(1f)
                            )
                            DossierUtilityTile(
                                icon = Icons.Rounded.EditNote,
                                label = "تغییر نسخه",
                                tint = c.copperFg,
                                bg = MaterialTheme.colorScheme.surface,
                                onClick = { showChangeDialog = true },
                                testTag = "detail_propose_change_button",
                                modifier = Modifier.weight(1f)
                            )
                            DossierUtilityTile(
                                icon = Icons.Rounded.Gavel,
                                label = "اختلاف و ایمنی",
                                tint = c.dangerFg,
                                bg = c.dangerBg.copy(alpha = 0.7f),
                                onClick = { showDisputeDialog = true },
                                testTag = "detail_dispute_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Pending agreement revision ticket
                    if (task.pendingChangeNote.isNotBlank()) {
                        item(key = "pending_change") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, bottom = 14.dp)
                                    .clip(RoundedCornerShape(TaskyarRadius.md))
                                    .background(c.copperBg.copy(alpha = 0.75f))
                                    .padding(end = 14.dp, top = 14.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(86.dp)
                                        .background(c.copperSolid)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "درخواست تغییر در انتظار تأیید (نسخهٔ ${settings.toDisplayDigits((task.versionNumber + 1).toString())})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(task.pendingChangeNote, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "مبلغ پیشنهادی: ${settings.formatMoney(task.pendingChangeFeeToman)} · زمان: ${settings.toDisplayDigits(task.pendingChangeMinutes.toString())} دقیقه",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabularNums(),
                                        color = c.copperFg
                                    )
                                    Text(
                                        text = "تا تأیید دوطرفه، تعهد نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())} (${settings.formatMoney(task.grossFeeToman)}) معتبر است.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TaskyarPrimaryButton(
                                            text = "تأیید نسخهٔ جدید",
                                            onClick = { onResolveChange(true) },
                                            height = 48.dp,
                                            testTag = "detail_approve_change_button",
                                            modifier = Modifier.weight(1f)
                                        )
                                        TaskyarSecondaryButton(
                                            text = "رد و حفظ قبلی",
                                            onClick = { onResolveChange(false) },
                                            testTag = "detail_reject_change_button",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Chained next stage
                    if (task.executionEnum == ExecutionStatus.ACCEPTED || task.executionEnum == ExecutionStatus.CLOSED || task.templateKey == "HYBRID_CATALOG") {
                        item(key = "chain_next") {
                            Box(modifier = Modifier.padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, bottom = 14.dp)) {
                                TaskyarSecondaryButton(
                                    text = "با این خروجی یک کار تازه بساز",
                                    icon = Icons.AutoMirrored.Rounded.CallSplit,
                                    testTag = "detail_chain_next_task_button",
                                    onClick = onChainNextTask,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Multi-branch / Multi-stage Open Settlement Board
                    item(key = "branches_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TaskyarSpace.lg, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (branches.isEmpty()) "مراحل و شعب مستقل" else "مراحل / شعب (${settings.toDisplayDigits(branches.size.toString())})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TaskyarSecondaryButton(
                                    text = "افزودن بخش",
                                    icon = Icons.Rounded.Add,
                                    onClick = { showAddBranchDialog = true },
                                    testTag = "detail_add_branch_button"
                                )
                            }

                            if (branches.isEmpty()) {
                                TaskyarCalloutCard(
                                    title = "تقسیم کار به چند شعبه یا مرحله",
                                    body = "برای پرداخت مستقل هر بخش (تا اختلاف یک شعبه بقیه را معطل نکند)، همین‌جا مرحله یا شعبهٔ تازه اضافه کنید."
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(c.divider),
                                    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                                ) {
                                    if (branchConfirmedSum > 0) Box(Modifier.weight(branchConfirmedSum.toFloat() / branchTotalSum).height(5.dp).background(c.successSolid))
                                    if (branchReadySum > 0) Box(Modifier.weight(branchReadySum.toFloat() / branchTotalSum).height(5.dp).background(c.warningSolid))
                                    if (branchDisputedSum > 0) Box(Modifier.weight(branchDisputedSum.toFloat() / branchTotalSum).height(5.dp).background(c.dangerSolid))
                                    val rest = (branchTotalSum - branchConfirmedSum - branchReadySum - branchDisputedSum).coerceAtLeast(0)
                                    if (rest > 0) Box(Modifier.weight(rest.toFloat() / branchTotalSum).height(5.dp).background(c.divider))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("تسویه: ${settings.formatMoney(branchConfirmedSum)}", style = MaterialTheme.typography.labelSmall.tabularNums(), color = c.successFg)
                                    Text("قابل تسویه: ${settings.formatMoney(branchReadySum)}", style = MaterialTheme.typography.labelSmall.tabularNums(), color = c.warningFg)
                                    Text("اختلاف: ${settings.formatMoney(branchDisputedSum)}", style = MaterialTheme.typography.labelSmall.tabularNums(), color = c.dangerFg)
                                }
                            }
                        }
                    }

                    if (branches.isNotEmpty()) {
                        item(key = "branches_top_rule") {
                            Spacer(Modifier.height(6.dp))
                            TaskyarDivider()
                        }
                        items(
                            count = branches.size,
                            key = { idx -> branches[idx].id },
                            contentType = { "branch_row" }
                        ) { idx ->
                            val branch = branches[idx]
                            OpenBranchRow(
                                branch = branch,
                                onUpdate = { st, note, pay -> onUpdateBranch(branch, st, note, pay) },
                                onEditNote = { editingBranch = branch }
                            )
                            TaskyarDivider()
                        }
                    }
                }

                DetailWorkspaceTab.FINANCE -> {
                    // Open 4-column KPI Rule Strip directly on surface
                    item(key = "quick_stats") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                QuickStatCell("زمان تخمینی", "${settings.toDisplayDigits(task.estimatedMinutes.toString())} د", Modifier.weight(1f))
                                Box(Modifier.width(1.dp).height(30.dp).background(c.hairline))
                                QuickStatCell("خروجی", settings.toDisplayDigits(task.expectedCount.toString()), Modifier.weight(0.75f))
                                Box(Modifier.width(1.dp).height(30.dp).background(c.hairline))
                                QuickStatCell("اصلاح", settings.toDisplayDigits(task.revisionRounds.toString()), Modifier.weight(0.7f))
                                Box(Modifier.width(1.dp).height(30.dp).background(c.hairline))
                                QuickStatCell("خالص مجری", settings.formatMoney(task.executorNetToman), Modifier.weight(1.3f), accent = c.successFg)
                            }
                            TaskyarDivider()
                        }
                    }

                    item(key = "economics") {
                        Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 16.dp)) {
                            TransparentEconomicsCard(
                                grossFeeToman = task.grossFeeToman,
                                commissionPercent = task.commissionPercent,
                                passThroughExpenseToman = task.passThroughExpenseToman,
                                personalExpenseToman = task.personalExpenseToman,
                                estimatedMinutes = task.estimatedMinutes
                            )
                        }
                    }

                    if (task.executionEnum == ExecutionStatus.DRAFT || task.executionEnum == ExecutionStatus.PUBLISHED) {
                        item(key = "proposals_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = TaskyarSpace.lg, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text("مقایسهٔ ۳ پیشنهاد هم‌تراز", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "انتخاب هر پیشنهاد مبلغ، زمان و تاریخچهٔ توافق پرونده را به‌طور واقعی به‌روزرسانی می‌کند (۱ جایگاه تازه‌وارد).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            TaskyarDivider()
                        }
                        items(
                            count = comparableProposals.size,
                            key = { idx -> comparableProposals[idx].id },
                            contentType = { "proposal_row" }
                        ) { idx ->
                            val prop = comparableProposals[idx]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = TaskyarSpace.lg, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatarBadge(displayName = prop.name, size = 40.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(prop.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        StatusPill(
                                            label = prop.tag,
                                            containerColor = if (prop.tag == "متوازن") c.successBg else c.surfaceMuted,
                                            contentColor = if (prop.tag == "متوازن") c.successFg else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(13.dp))
                                        Text(prop.evidence, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = "${settings.formatMoney(prop.priceToman)} · ${settings.toDisplayDigits(prop.durationMinutes.toString())} دقیقه",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
                                        color = c.successFg
                                    )
                                }
                                TaskyarSecondaryButton(
                                    text = "انتخاب",
                                    testTag = "select_proposal_${prop.id}",
                                    onClick = { onSelectProposal(prop.name, prop.priceToman, prop.durationMinutes) }
                                )
                            }
                            TaskyarDivider()
                        }
                    }
                }

                DetailWorkspaceTab.CONTRACT -> {
                    // Numbered Legal Document Sheet directly on surface
                    item(key = "contract_clauses") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = TaskyarSpace.lg, vertical = 4.dp)
                        ) {
                            NumberedContractRow("۰۱", "ورودی‌ها", task.inputsProvided)
                            TaskyarDivider()
                            NumberedContractRow("۰۲", "معیار پذیرش", task.acceptanceCriteria)
                            TaskyarDivider()
                            NumberedContractRow("۰۳", "خارج از تعهد", task.outOfScope)
                            TaskyarDivider()
                            NumberedContractRow("۰۴", "مهلت و اصلاح", "${task.deadlineText} · ${settings.toDisplayDigits(task.revisionRounds.toString())} نوبت اصلاح")
                            TaskyarDivider()
                            NumberedContractRow("۰۵", "حقوق و دسترسی", task.accessRights)
                            TaskyarDivider()
                            NumberedContractRow("۰۶", "استثنا و توقف", task.exceptionPolicy)
                            if (task.locationArea.isNotBlank()) {
                                TaskyarDivider()
                                NumberedContractRow("۰۷", "محدودهٔ حضور", settings.displayLocation(task.locationArea, task.executionEnum))
                            }
                            if (task.deliveryNote.isNotBlank()) {
                                TaskyarDivider()
                                NumberedContractRow(
                                    "۰۸",
                                    "آخرین گزارش تحویل",
                                    "${task.deliveryNote} (تعداد: ${settings.toDisplayDigits(task.deliveryCount.toString())}/${settings.toDisplayDigits(task.expectedCount.toString())})"
                                )
                            }
                        }
                        TaskyarDivider()
                    }

                    // Vertical Version Revision Timeline
                    if (revisions.isNotEmpty()) {
                        item(key = "revisions_history") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = TaskyarSpace.lg, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    "تاریخچهٔ نسخه‌های توافق (${settings.toDisplayDigits(revisions.size.toString())})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                revisions.forEachIndexed { idx, rev ->
                                    val (bg, fg, lbl) = when (rev.status) {
                                        "ACTIVE" -> Triple(c.successBg, c.successFg, "فعال")
                                        "PENDING_APPROVAL" -> Triple(c.warningBg, c.warningFg, "در انتظار")
                                        "REJECTED" -> Triple(c.dangerBg, c.dangerFg, "رد شده")
                                        else -> Triple(c.surfaceMuted, MaterialTheme.colorScheme.onSurfaceVariant, "قبلی")
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(fg)
                                            )
                                            if (idx < revisions.lastIndex) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(1.5.dp)
                                                        .height(42.dp)
                                                        .background(c.divider)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(bottom = if (idx < revisions.lastIndex) 10.dp else 0.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "نسخهٔ ${settings.toDisplayDigits(rev.versionNumber.toString())} — ${settings.formatMoney(rev.feeToman)}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold).tabularNums()
                                                )
                                                Text(rev.changeReason, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                                            }
                                            StatusPill(lbl, bg, fg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Sticky Grounded Bottom Stage Action Dock ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            TaskyarDivider()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TaskyarSpace.lg, vertical = 10.dp)
            ) {
                when (task.executionEnum) {
                    ExecutionStatus.DRAFT, ExecutionStatus.PUBLISHED -> TaskyarPrimaryButton(
                        text = "تأیید و آماده‌سازی شروع",
                        testTag = "detail_confirm_start_button",
                        height = 48.dp,
                        onClick = { onAdvanceStatus(ExecutionStatus.READY_TO_START, PaymentStatus.FUNDED, "شروع اجرا", null, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExecutionStatus.READY_TO_START -> TaskyarPrimaryButton(
                        text = "شروع اجرا",
                        testTag = "detail_begin_work_button",
                        height = 48.dp,
                        onClick = { onAdvanceStatus(ExecutionStatus.IN_PROGRESS, task.paymentEnum, "تحویل را ثبت کن", null, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExecutionStatus.IN_PROGRESS -> TaskyarPrimaryButton(
                        text = "ثبت تحویل",
                        testTag = "detail_submit_delivery_button",
                        height = 48.dp,
                        onClick = { showDeliveryDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExecutionStatus.DELIVERY_REVIEW -> TaskyarPrimaryButton(
                        text = "پذیرش کار (آمادهٔ تسویه)",
                        testTag = "detail_accept_delivery_button",
                        height = 48.dp,
                        onClick = { onAdvanceStatus(ExecutionStatus.ACCEPTED, PaymentStatus.READY_TO_SETTLE, "ثبت تسویه", null, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExecutionStatus.ACCEPTED -> TaskyarPrimaryButton(
                        text = "تأیید واریز و بستن پرونده",
                        containerColor = c.successSolid,
                        contentColor = Color.White,
                        testTag = "detail_confirm_payment_button",
                        height = 48.dp,
                        onClick = { onAdvanceStatus(ExecutionStatus.CLOSED, PaymentStatus.CONFIRMED, "تکمیل و بسته‌شده", null, null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExecutionStatus.CLOSED -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaskyarRadius.sm))
                            .background(c.successBg)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = c.successFg, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "پرونده بسته و تسویه تأیید شده است",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = c.successFg
                        )
                    }
                }
            }
        }
    }

    // ── ALL 7 MODALS PRESERVED 100% ──
    if (showDeleteConfirm) {
        TaskyarDialog(
            title = "حذف پرونده",
            subtitle = "این عمل قابل بازگشت نیست.",
            icon = Icons.Rounded.DeleteOutline,
            accentColor = c.dangerFg,
            onDismiss = { showDeleteConfirm = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بله، حذف شود",
                    containerColor = c.dangerSolid,
                    contentColor = Color.White,
                    onClick = { showDeleteConfirm = false; onDeleteTask() },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showDeleteConfirm = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Text("آیا از حذف «${task.title}» مطمئن هستید؟", style = MaterialTheme.typography.bodySmall)
        }
    }

    editingBranch?.let { target ->
        var noteText by remember(target.id) { mutableStateOf(target.evidenceNote) }
        TaskyarDialog(
            title = "ویرایش گزارش بخش",
            subtitle = target.title,
            icon = Icons.Rounded.Edit,
            onDismiss = { editingBranch = null },
            actions = {
                TaskyarPrimaryButton(
                    text = "ذخیرهٔ گزارش",
                    onClick = {
                        onUpdateBranch(target, target.statusEnum, noteText.trim(), target.paymentEnum)
                        editingBranch = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { editingBranch = null }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            TaskyarTextField(value = noteText, onValueChange = { noteText = it }, label = "شاهد، ساعت یا کد تأیید", singleLine = false, minLines = 3)
        }
    }

    if (showAddBranchDialog) {
        var bTitle by remember { mutableStateOf("") }
        var bOwner by remember { mutableStateOf("") }
        var bFee by remember { mutableStateOf("120000") }
        TaskyarDialog(
            title = "افزودن مرحله یا شعبهٔ مستقل",
            subtitle = "هر بخش پرداخت و گزارش مستقل خودش را دارد.",
            icon = Icons.Rounded.Add,
            onDismiss = { showAddBranchDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "افزودن بخش",
                    enabled = bTitle.isNotBlank(),
                    onClick = {
                        onAddBranch(bTitle, bOwner, bFee.toIntOrNull() ?: 0)
                        showAddBranchDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showAddBranchDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            TaskyarTextField(value = bTitle, onValueChange = { bTitle = it }, label = "عنوان (مثلاً: شعبهٔ ۴ — شرق)")
            TaskyarTextField(value = bOwner, onValueChange = { bOwner = it }, label = "نام مسئول")
            TaskyarTextField(value = bFee, onValueChange = { bFee = it.filter(Char::isDigit) }, label = "اجرت مستقل (تومان)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
    }

    if (showAgreementDialog) {
        val text = task.toAgreementCopyText()
        TaskyarDialog(
            title = "متن قابل کپی توافق‌نامه",
            subtitle = "نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())} — آماده برای اشتراک‌گذاری",
            icon = Icons.Rounded.ContentCopy,
            onDismiss = { showAgreementDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "کپی متن",
                    icon = Icons.Rounded.ContentCopy,
                    onClick = {
                        clipboard.setText(AnnotatedString(text))
                        onCopiedNotice()
                        showAgreementDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "بستن", onClick = { showAgreementDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    if (showChangeDialog) {
        var note by remember { mutableStateOf("افزودن توضیح کوتاه فروش برای محصولات") }
        var fee by remember { mutableStateOf((task.grossFeeToman + 150_000).toString()) }
        var mins by remember { mutableStateOf((task.estimatedMinutes + 30).toString()) }
        TaskyarDialog(
            title = "درخواست تغییر (نسخهٔ بعدی)",
            subtitle = "نسخهٔ قبلی تا تأیید دوطرفه معتبر می‌ماند.",
            icon = Icons.Rounded.EditNote,
            accentColor = c.copperFg,
            onDismiss = { showChangeDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "ثبت درخواست تغییر",
                    onClick = {
                        onProposeChange(note, fee.toIntOrNull() ?: task.grossFeeToman, mins.toIntOrNull() ?: task.estimatedMinutes)
                        showChangeDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showChangeDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            TaskyarTextField(value = note, onValueChange = { note = it }, label = "علت و شرح تغییر", singleLine = false, minLines = 2)
            TaskyarTextField(value = fee, onValueChange = { fee = it.filter(Char::isDigit) }, label = "دستمزد جدید (تومان)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            TaskyarTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit) }, label = "زمان جدید (دقیقه)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
    }

    if (showDeliveryDialog) {
        var dNote by remember { mutableStateOf(task.deliveryNote.ifBlank { "فایل مطابق قالب تحویل داده شد." }) }
        var dCount by remember { mutableStateOf(task.expectedCount.toString()) }
        TaskyarDialog(
            title = "ثبت تحویل و بررسی هوشمند",
            subtitle = "ثبت تحویل به‌معنای تسویهٔ خودکار نیست.",
            icon = Icons.Rounded.CheckCircle,
            onDismiss = { showDeliveryDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "ثبت تحویل",
                    onClick = {
                        onAdvanceStatus(ExecutionStatus.DELIVERY_REVIEW, task.paymentEnum, "تحویل را بررسی کن", dNote, dCount.toIntOrNull() ?: 0)
                        showDeliveryDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "بستن", onClick = { showDeliveryDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            TaskyarTextField(value = dNote, onValueChange = { dNote = it }, label = "شرح تحویل", singleLine = false, minLines = 2)
            TaskyarTextField(value = dCount, onValueChange = { dCount = it.filter(Char::isDigit) }, label = "تعداد اقلام تحویل‌شده", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            TaskyarSecondaryButton(
                text = if (deliveryAiState is AiTaskState.Loading) "در حال بررسی هوشمند…" else "بررسی مغایرت تعداد با AI",
                icon = Icons.Rounded.AutoAwesome,
                enabled = deliveryAiState !is AiTaskState.Loading,
                onClick = { onRunAiDeliveryCheck(dNote, dCount.toIntOrNull() ?: 0) },
                modifier = Modifier.fillMaxWidth()
            )
            when (deliveryAiState) {
                is AiTaskState.Success -> {
                    val r = deliveryAiState.data
                    TaskyarCalloutCard(
                        title = r.statusLabel,
                        body = buildString {
                            if (r.mismatches.isNotEmpty()) appendLine("• " + r.mismatches.joinToString("\n• "))
                            append(r.reminderNote)
                        },
                        isWarning = r.mismatches.isNotEmpty()
                    )
                }
                is AiTaskState.Error -> TaskyarCalloutCard("خطا", deliveryAiState.message, isWarning = true)
                else -> Unit
            }
        }
    }

    if (showDisputeDialog) {
        var scenario by remember { mutableStateOf(DisputeScenario.PARTIAL_WORK) }
        var urgent by remember { mutableStateOf(false) }
        var evidence by remember { mutableStateOf("") }
        TaskyarDialog(
            title = "اختلاف یا توقف ایمنی",
            subtitle = "به‌صورت مستقل از سایر مراحل بررسی می‌شود.",
            icon = Icons.Rounded.Gavel,
            accentColor = c.dangerFg,
            onDismiss = { showDisputeDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "ثبت گزارش",
                    containerColor = c.dangerSolid,
                    contentColor = Color.White,
                    onClick = {
                        val aiText = (disputeAiState as? AiTaskState.Success)?.data ?: ""
                        onFileDispute(scenario, urgent, evidence.ifBlank { scenario.requiredProofFa }, aiText)
                        showDisputeDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showDisputeDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DisputeScenario.entries.forEach { s ->
                    TaskyarFilterPill(
                        label = s.labelFa,
                        selected = scenario == s,
                        selectedBg = c.dangerBg,
                        selectedFg = c.dangerFg,
                        onClick = {
                            scenario = s
                            if (s == DisputeScenario.UNSAFE_BEHAVIOR) urgent = true
                        }
                    )
                }
            }
            Text("مدرک لازم: ${scenario.requiredProofFa}", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            TaskyarTextField(value = evidence, onValueChange = { evidence = it }, label = "توضیح و شواهد", singleLine = false, minLines = 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .background(c.dangerBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = c.dangerFg, modifier = Modifier.size(16.dp))
                    Text("توقف فوری ایمنی", style = MaterialTheme.typography.labelMedium, color = c.dangerFg)
                }
                Switch(
                    checked = urgent,
                    onCheckedChange = { urgent = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = c.dangerSolid)
                )
            }
            TaskyarSecondaryButton(
                text = if (disputeAiState is AiTaskState.Loading) "در حال خلاصه‌سازی…" else "خلاصهٔ بی‌طرف خط زمانی با AI",
                icon = Icons.Rounded.AutoAwesome,
                enabled = disputeAiState !is AiTaskState.Loading,
                onClick = { onRunAiDisputeSummary(scenario, evidence.ifBlank { "بررسی مدارک اولیه" }) },
                modifier = Modifier.fillMaxWidth()
            )
            if (disputeAiState is AiTaskState.Success) {
                TaskyarCalloutCard("خلاصهٔ کمکی (بدون رأی قطعی)", disputeAiState.data)
            }
        }
    }
}

@Composable
private fun DossierUtilityTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .background(bg)
            .border(1.dp, c.hairline, RoundedCornerShape(TaskyarRadius.md))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickStatCell(label: String, value: String, modifier: Modifier = Modifier, accent: Color? = null) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = accent ?: MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = TaskyarTheme.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OpenBranchRow(
    branch: TaskBranch,
    onUpdate: (BranchStatus, String, PaymentStatus) -> Unit,
    onEditNote: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val accent = when (branch.paymentEnum) {
        PaymentStatus.CONFIRMED -> c.successSolid
        PaymentStatus.DISPUTED -> c.dangerSolid
        else -> c.warningSolid
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(end = TaskyarSpace.lg, top = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(44.dp)
                .background(accent)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(branch.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                    Text(
                        text = "${branch.responsibleName} · ${settings.formatMoney(branch.feeToman)}",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = c.textMuted
                    )
                }
                StatusPill(
                    label = branch.paymentEnum.labelFa,
                    containerColor = when (branch.paymentEnum) {
                        PaymentStatus.CONFIRMED -> c.successBg
                        PaymentStatus.DISPUTED -> c.dangerBg
                        else -> c.warningBg
                    },
                    contentColor = when (branch.paymentEnum) {
                        PaymentStatus.CONFIRMED -> c.successFg
                        PaymentStatus.DISPUTED -> c.dangerFg
                        else -> c.warningFg
                    }
                )
                IconButton(onClick = onEditNote, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "ویرایش گزارش شعبه", tint = c.textMuted, modifier = Modifier.size(17.dp))
                }
            }
            if (branch.evidenceNote.isNotBlank()) {
                Text(
                    text = branch.evidenceNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TaskyarFilterPill(
                    label = "موجود",
                    selected = branch.statusEnum == BranchStatus.AVAILABLE,
                    selectedBg = c.accentBg,
                    selectedFg = c.accentFg,
                    onClick = { onUpdate(BranchStatus.AVAILABLE, "کد مدل و تأیید مسئول ثبت شد — موجود.", PaymentStatus.READY_TO_SETTLE) }
                )
                TaskyarFilterPill(
                    label = "ناموجود (معتبر)",
                    selected = branch.statusEnum == BranchStatus.UNAVAILABLE,
                    selectedBg = c.warningBg,
                    selectedFg = c.warningFg,
                    onClick = { onUpdate(BranchStatus.UNAVAILABLE, "گزارش ثبت شد — ناموجود (تحویل معتبر).", PaymentStatus.READY_TO_SETTLE) }
                )
                TaskyarFilterPill(
                    label = "تأیید و تسویه",
                    selected = branch.statusEnum == BranchStatus.ACCEPTED,
                    selectedBg = c.successBg,
                    selectedFg = c.successFg,
                    onClick = { onUpdate(BranchStatus.ACCEPTED, "این مرحله مستقل تأیید و تسویه شد.", PaymentStatus.CONFIRMED) }
                )
                TaskyarFilterPill(
                    label = "اختلاف",
                    selected = branch.statusEnum == BranchStatus.DISPUTED,
                    selectedBg = c.dangerBg,
                    selectedFg = c.dangerFg,
                    onClick = { onUpdate(BranchStatus.DISPUTED, "اختلاف فقط برای همین شعبه باز است.", PaymentStatus.DISPUTED) }
                )
            }
        }
    }
}

@Composable
private fun NumberedContractRow(index: String, label: String, value: String) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = index,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = c.accentFg,
            modifier = Modifier.padding(top = 2.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.textMuted
            )
            Text(
                text = value.ifBlank { "ثبت نشده" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
