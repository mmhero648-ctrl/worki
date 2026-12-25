package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.WorkiBottomActionDock
import com.example.ui.components.WorkiKvCard
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.components.WorkiTitleCard
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

private data class PdfProposal(
    val id: String,
    val name: String,
    val evidence: String,
    val durationMinutes: Int,
    val priceToman: Int
)

private enum class DetailSection(val labelFa: String) {
    DETAILS("جزئیات"),
    PROPOSALS("پیشنهادها"),
    AGREEMENT("توافق"),
    DELIVERY("تحویل"),
    MONEY("وضعیت پول"),
    DISPUTE("اختلاف")
}

/**
 * Unified PDF-exact Task Detail workspace faithfully matching:
 * - Page 7 / 25: "۳ پیشنهاد"
 * - Page 8 / 26: "توافق، نسخهٔ ۱"
 * - Page 9 / 27: "بررسی تحویل"
 * - Page 10 / 28: "جزئیات کار"
 * - Page 11 / 29: "وضعیت پول"
 * - Page 12 / 30: "ثبت اختلاف"
 * - Page 16 / 34: "تغییر توافق، نسخهٔ ۲" modal
 * - Page 17 / 35: "تحویل پذیرفته شد" modal
 */
@OptIn(ExperimentalLayoutApi::class)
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
    val settings = LocalAppSettings.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var activeSection by remember(task.id) {
        mutableStateOf(
            when {
                task.hasOpenDispute -> DetailSection.DISPUTE
                task.executionEnum == ExecutionStatus.DELIVERY_REVIEW -> DetailSection.DELIVERY
                task.executionEnum == ExecutionStatus.ACCEPTED -> DetailSection.MONEY
                task.executionEnum == ExecutionStatus.PUBLISHED -> DetailSection.PROPOSALS
                else -> DetailSection.DETAILS
            }
        )
    }

    var proposalSort by remember { mutableIntStateOf(0) } // 0=همه, 1=سریع‌ترین, 2=ارزان‌ترین
    var receiptRef by remember { mutableStateOf("") }
    var disputeScenario by remember { mutableStateOf(DisputeScenario.PARTIAL_WORK) }
    var disputeClause by remember { mutableStateOf("تطابق قیمت") }
    var disputeExplain by remember { mutableStateOf("") }

    var showChangeModal by remember { mutableStateOf(false) }
    var showAcceptedModal by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAddBranchDialog by remember { mutableStateOf(false) }
    var changeNote by remember { mutableStateOf("+ توضیح کوتاه") }
    var changeFeeText by remember { mutableStateOf((task.grossFeeToman + 150_000).toString()) }
    var changeMinsText by remember { mutableStateOf((task.estimatedMinutes + 60).toString()) }
    var newBranchTitle by remember { mutableStateOf("") }
    var newBranchOwner by remember { mutableStateOf("") }
    var newBranchFee by remember { mutableStateOf("120000") }

    val proposals = remember(task.grossFeeToman, proposalSort) {
        val base = listOf(
            PdfProposal("p1", "سینا", "امروز ۲۰:۰۰، ۹ از ۱۰ به‌موقع", 90, task.grossFeeToman),
            PdfProposal("p2", "امیر", "امروز ۱۹:۰۰، ۵ تحویل مرتبط", 60, task.grossFeeToman + 30_000),
            PdfProposal("p3", "نرگس", "فردا ۱۰:۰۰، سابقهٔ محدود", 120, (task.grossFeeToman - 30_000).coerceAtLeast(100_000))
        )
        when (proposalSort) {
            1 -> base.sortedBy { it.durationMinutes }
            2 -> base.sortedBy { it.priceToman }
            else -> base
        }
    }

    val screenTitle = when (activeSection) {
        DetailSection.DETAILS -> "جزئیات کار"
        DetailSection.PROPOSALS -> "${settings.toDisplayDigits(proposals.size.toString())} پیشنهاد"
        DetailSection.AGREEMENT -> "توافق، نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())}"
        DetailSection.DELIVERY -> "بررسی تحویل"
        DetailSection.MONEY -> "وضعیت پول"
        DetailSection.DISPUTE -> "ثبت اختلاف"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Exact PDF header with circular back button & bold plum title
        WorkiScreenHeader(
            title = screenTitle,
            onBack = onBack,
            backTestTag = "detail_back_button",
            trailingAction = {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(task.toAgreementCopyText()))
                            onCopiedNotice()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "کپی متن توافق",
                            tint = c.plumHeadline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف پرونده",
                            tint = c.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        // Pill section switcher giving instant access to all 6 PDF views
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = TaskyarSpace.lg, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailSection.entries.forEach { section ->
                TaskyarFilterPill(
                    label = section.labelFa,
                    selected = activeSection == section,
                    selectedBg = c.accentSolid,
                    selectedFg = Color.White,
                    onClick = { activeSection = section },
                    testTag = "detail_tab_${section.name.lowercase()}"
                )
            }
        }

        // Main Scrollable Body layered under fading bottom action dock (PDF pp. 8, 9, 12, 26, 27, 30)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = TaskyarSpace.lg,
                    end = TaskyarSpace.lg,
                    top = 10.dp,
                    bottom = if (activeSection == DetailSection.PROPOSALS) 104.dp else 156.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Pending version change ticket (opens Page 16/34 modal!)
            if (task.pendingChangeNote.isNotBlank()) {
                item(key = "pending_change") {
                    WorkiListRowCard(
                        title = "تغییر توافق منتظر تأیید",
                        subtitle = task.pendingChangeNote,
                        icon = Icons.Outlined.Description,
                        onClick = { showChangeModal = true }
                    )
                }
            }

            when (activeSection) {
                // ── PDF Page 10 / 28: "جزئیات کار" ──
                DetailSection.DETAILS -> {
                    item {
                        WorkiTitleCard(
                            title = task.title,
                            subtitle = "فایل اصلی بعد از توافق باز می‌شود"
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "زمان" to "حدود ${settings.toDisplayDigits(task.estimatedMinutes.toString())} دقیقه",
                                "تحویل" to task.deadlineText,
                                "دریافتی تو" to settings.formatMoney(task.executorNetToman)
                            )
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "نمونهٔ بی‌نام",
                            subtitle = "سه ردیف",
                            icon = Icons.Outlined.Description,
                            onClick = { activeSection = DetailSection.AGREEMENT }
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "سفارش‌دهنده",
                            subtitle = "${settings.toDisplayDigits("7")} تسویه از ${settings.toDisplayDigits("8")} در مهلت",
                            icon = Icons.Outlined.PersonOutline,
                            onClick = { activeSection = DetailSection.MONEY }
                        )
                    }
                    item {
                        Text(
                            text = "شرح و مرز",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "ورودی" to task.inputsProvided,
                                "بیرون از کار" to task.outOfScope,
                                "بررسی" to "${settings.toDisplayDigits("24")} ساعت",
                                "کارمزد" to settings.formatMoney(task.commissionToman)
                            )
                        )
                    }
                    if (branches.isNotEmpty()) {
                        item {
                            Text(
                                text = "شعب و مراحل مستقل",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.plumHeadline,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(branches.size) { idx ->
                            val b = branches[idx]
                            WorkiListRowCard(
                                title = b.title,
                                subtitle = "${b.statusEnum.labelFa} · ${settings.formatMoney(b.feeToman)}",
                                icon = Icons.Outlined.Description,
                                onClick = {
                                    onUpdateBranch(b, BranchStatus.ACCEPTED, "تأیید‌شده", PaymentStatus.READY_TO_SETTLE)
                                }
                            )
                        }
                        item {
                            TaskyarSecondaryButton(
                                text = "افزودن شعبه جدید",
                                icon = Icons.Rounded.Add,
                                onClick = { showAddBranchDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // ── PDF Page 7 / 25: "۳ پیشنهاد" ──
                DetailSection.PROPOSALS -> {
                    proposals.forEach { p ->
                        item(key = p.id) {
                            WorkiListRowCard(
                                title = "${p.name}، ${settings.toDisplayDigits((p.priceToman / 1000).toString())} هزار",
                                subtitle = p.evidence,
                                icon = Icons.Outlined.PersonOutline,
                                onClick = {
                                    onSelectProposal(p.name, p.priceToman, p.durationMinutes)
                                    activeSection = DetailSection.AGREEMENT
                                }
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TaskyarFilterPill(
                                label = "همه",
                                selected = proposalSort == 0,
                                selectedBg = c.accentSolid,
                                selectedFg = Color.White,
                                onClick = { proposalSort = 0 }
                            )
                            TaskyarFilterPill(
                                label = "سریع‌ترین",
                                selected = proposalSort == 1,
                                selectedBg = c.accentSolid,
                                selectedFg = Color.White,
                                onClick = { proposalSort = 1 }
                            )
                            TaskyarFilterPill(
                                label = "ارزان‌ترین",
                                selected = proposalSort == 2,
                                selectedBg = c.accentSolid,
                                selectedFg = Color.White,
                                onClick = { proposalSort = 2 }
                            )
                        }
                    }
                    item {
                        Text(
                            text = "شرایط مشترک",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "خروجی" to "${settings.toDisplayDigits(task.expectedCount.toString())} ردیف",
                                "اصلاح" to "یک نوبت",
                                "کارمزد" to "${settings.toDisplayDigits(task.commissionPercent.toString())}٪ از دستمزد"
                            )
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "دعوت فرد قبلی",
                            subtitle = "از همکاری‌های گذشته",
                            icon = Icons.Outlined.PersonOutline,
                            onClick = { activeSection = DetailSection.AGREEMENT }
                        )
                    }
                }

                // ── PDF Page 8 / 26: "توافق، نسخهٔ ۱" ──
                DetailSection.AGREEMENT -> {
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "خروجی" to task.title,
                                "ورودی" to task.inputsProvided,
                                "تحویل" to task.deadlineText,
                                "اصلاح" to "یک نوبت",
                                "بررسی" to "${settings.toDisplayDigits("24")} ساعت"
                            )
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "اجرت" to settings.formatMoney(task.grossFeeToman),
                                "کارمزد" to settings.formatMoney(task.commissionToman),
                                "دریافتی مجری" to settings.formatMoney(task.executorNetToman)
                            )
                        )
                    }
                    item {
                        Text(
                            text = "مرز و استثنا",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "بیرون از کار" to task.outOfScope,
                                "ورودی دیر برسد" to "بخش وابسته متوقف",
                                "حذف فایل" to "طبق توافق"
                            )
                        )
                    }
                    item {
                        Text(
                            text = "طرف‌ها",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "سینا، مجری",
                            subtitle = "توافق‌نامه نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())}",
                            icon = Icons.Outlined.PersonOutline,
                            onClick = { showChangeModal = true }
                        )
                    }
                    if (revisions.isNotEmpty()) {
                        item {
                            Text(
                                text = "تاریخچهٔ نسخه‌ها",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.plumHeadline,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        item {
                            WorkiKvCard(
                                rows = revisions.map { rev ->
                                    "نسخهٔ ${settings.toDisplayDigits(rev.versionNumber.toString())}" to settings.formatMoney(rev.feeToman)
                                }
                            )
                        }
                    }
                }

                // ── PDF Page 9 / 27: "بررسی تحویل" ──
                DetailSection.DELIVERY -> {
                    item {
                        WorkiListRowCard(
                            title = "products.xlsx",
                            subtitle = "${settings.toDisplayDigits(task.expectedCount.toString())} ردیف و فهرست ابهام",
                            icon = Icons.Outlined.Description,
                            onClick = { onRunAiDeliveryCheck(task.deliveryNote.ifBlank { "تحویل فایل کامل" }, task.expectedCount) }
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "شناسهٔ تکراری" to settings.toDisplayDigits("0"),
                                "دسته‌ها" to "مجاز",
                                "تطابق قیمت" to "${settings.toDisplayDigits("18")} از ${settings.toDisplayDigits("20")}"
                            )
                        )
                    }
                    if (deliveryAiState is AiTaskState.Success) {
                        item {
                            TaskyarCalloutCard(
                                title = "یادداشت بررسی هوشمند (${deliveryAiState.data.statusLabel})",
                                body = deliveryAiState.data.reminderNote
                            )
                        }
                    }
                    item {
                        WorkiListRowCard(
                            title = "درخواست تازه",
                            subtitle = "تغییر خارج از توافق، نسخهٔ ۲",
                            icon = Icons.Rounded.Add,
                            onClick = { showChangeModal = true }
                        )
                    }
                    item {
                        Text(
                            text = "مهلت و سابقه",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "زمان باقی‌مانده" to "${settings.toDisplayDigits("18")} ساعت",
                                "نوبت اصلاح" to "${settings.toDisplayDigits("1")} از ${settings.toDisplayDigits("1")}"
                            )
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "نسخهٔ توافق",
                            subtitle = "معیارهای پذیرش",
                            icon = Icons.Outlined.Shield,
                            onClick = { activeSection = DetailSection.AGREEMENT }
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "گفت‌وگو با مجری",
                            subtitle = "پاسخ سریع در پیام‌ها",
                            icon = Icons.Outlined.ChatBubbleOutline,
                            onClick = { activeSection = DetailSection.DETAILS }
                        )
                    }
                }

                // ── PDF Page 11 / 29: "وضعیت پول" ──
                DetailSection.MONEY -> {
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "۱. تحویل پذیرفته" to if (task.executionEnum.stepIndex >= 5) "انجام شد" else "در انتظار",
                                "۲. ارسال برای تسویه" to if (task.paymentEnum == PaymentStatus.READY_TO_SETTLE || task.paymentEnum == PaymentStatus.SUBMITTED || task.paymentEnum == PaymentStatus.CONFIRMED) "انجام شد" else "در انتظار",
                                "۳. واریز تأییدشده" to if (task.paymentEnum == PaymentStatus.CONFIRMED) "تأیید شد" else "در انتظار"
                            )
                        )
                    }
                    item {
                        TaskyarTextField(
                            value = receiptRef,
                            onValueChange = { receiptRef = it },
                            label = "شمارهٔ پیگیری رسید",
                            placeholder = "از رسید بانک",
                            testTag = "money_receipt_input"
                        )
                    }
                    item {
                        Text(
                            text = "پرداخت مستقیم است و تضمین بازپرداخت ندارد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    item {
                        Text(
                            text = "ریز مبلغ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "اجرت" to settings.formatMoney(task.grossFeeToman),
                                "کارمزد" to settings.formatMoney(task.commissionToman),
                                "دریافتی" to settings.formatMoney(task.executorNetToman)
                            )
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "تاریخچهٔ رسیدها",
                            subtitle = "هر تراکنش یک بار ثبت می‌شود",
                            icon = Icons.Outlined.Payments,
                            onClick = { onCopiedNotice() }
                        )
                    }
                }

                // ── PDF Page 12 / 30: "ثبت اختلاف" ──
                DetailSection.DISPUTE -> {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                DisputeScenario.PARTIAL_WORK to "بخشی ناقص است",
                                DisputeScenario.EXECUTOR_NO_SHOW to "مجری نیامد",
                                DisputeScenario.MIDWAY_CANCEL to "لغو کار",
                                DisputeScenario.UNSAFE_BEHAVIOR to "رفتار ناامن"
                            ).forEach { (sc, label) ->
                                TaskyarFilterPill(
                                    label = label,
                                    selected = disputeScenario == sc,
                                    selectedBg = c.accentSolid,
                                    selectedFg = Color.White,
                                    onClick = { disputeScenario = sc }
                                )
                            }
                        }
                    }
                    item {
                        TaskyarTextField(
                            value = disputeClause,
                            onValueChange = { disputeClause = it },
                            label = "کدام بند توافق؟",
                            placeholder = "تطابق قیمت"
                        )
                    }
                    item {
                        TaskyarTextField(
                            value = disputeExplain,
                            onValueChange = { disputeExplain = it },
                            label = "توضیح",
                            placeholder = "دو ردیف مغایرت دارد",
                            singleLine = false,
                            minLines = 2
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                "مبلغ مورد اعتراض" to settings.formatMoney(35_000),
                                "بخش سالم" to "جدا تسویه می‌شود"
                            )
                        )
                    }
                    if (disputeAiState is AiTaskState.Success) {
                        item {
                            TaskyarCalloutCard(
                                title = "خلاصهٔ بی‌طرفانهٔ هوشمند",
                                body = disputeAiState.data
                            )
                        }
                    }
                    item {
                        Text(
                            text = "بعد از ارسال",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        WorkiKvCard(
                            rows = listOf(
                                settings.toDisplayDigits("1") to "بخش سالم جدا می‌شود",
                                settings.toDisplayDigits("2") to "پاسخ طرف مقابل",
                                settings.toDisplayDigits("3") to "رأی با دلیل",
                                settings.toDisplayDigits("4") to "امکان بازبینی"
                            )
                        )
                    }
                    item {
                        WorkiListRowCard(
                            title = "پیوست مدرک",
                            subtitle = "خلاصهٔ بی‌طرفانه با AI",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = { onRunAiDisputeSummary(disputeScenario, disputeExplain.ifBlank { disputeClause }) }
                        )
                    }
                }
            }
        }

        // ── Grounded Stacked Bottom Action Buttons with soft fade scrim (PDF pp. 7–12 & 25–30) ──
        WorkiBottomActionDock(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            when (activeSection) {
                DetailSection.DETAILS -> {
                    TaskyarPrimaryButton(
                        text = "پیشنهاد می‌دم",
                        onClick = { activeSection = DetailSection.AGREEMENT },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TaskyarSecondaryButton(
                        text = "به من نمی‌خوره",
                        height = 52.dp,
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DetailSection.PROPOSALS -> {
                    TaskyarPrimaryButton(
                        text = "مقایسهٔ کنار هم",
                        onClick = { activeSection = DetailSection.AGREEMENT },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DetailSection.AGREEMENT -> {
                    TaskyarPrimaryButton(
                        text = "تأیید توافق",
                        onClick = {
                            onAdvanceStatus(ExecutionStatus.READY_TO_START, PaymentStatus.FUNDED, "شروع اجرا", null, null)
                            activeSection = DetailSection.DELIVERY
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TaskyarSecondaryButton(
                        text = "سؤال دارم",
                        height = 52.dp,
                        onClick = { activeSection = DetailSection.DETAILS },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DetailSection.DELIVERY -> {
                    TaskyarPrimaryButton(
                        text = "می‌پذیرم",
                        onClick = {
                            onAdvanceStatus(ExecutionStatus.ACCEPTED, PaymentStatus.READY_TO_SETTLE, "ارسال برای تسویه", null, null)
                            showAcceptedModal = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TaskyarSecondaryButton(
                        text = "ایراد مطابق توافق",
                        height = 52.dp,
                        onClick = { activeSection = DetailSection.DISPUTE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DetailSection.MONEY -> {
                    TaskyarPrimaryButton(
                        text = "ثبت رسید",
                        onClick = {
                            onAdvanceStatus(ExecutionStatus.CLOSED, PaymentStatus.CONFIRMED, "تسویه کامل شد", null, null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TaskyarSecondaryButton(
                        text = "مبلغ نرسیده",
                        height = 52.dp,
                        onClick = { activeSection = DetailSection.DISPUTE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DetailSection.DISPUTE -> {
                    TaskyarPrimaryButton(
                        text = "ارسال برای بررسی انسانی",
                        onClick = {
                            val summary = (disputeAiState as? AiTaskState.Success)?.data.orEmpty()
                            onFileDispute(disputeScenario, false, disputeExplain.ifBlank { disputeClause }, summary)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TaskyarSecondaryButton(
                        text = "توقف کار",
                        height = 52.dp,
                        onClick = {
                            onFileDispute(DisputeScenario.UNSAFE_BEHAVIOR, true, "توقف فوری ایمنی", "")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }
    }

    // ── PDF Pages 16 & 34: "تغییر توافق، نسخهٔ ۲" Modal Dialog ──
    if (showChangeModal) {
        val nextFee = changeFeeText.toIntOrNull() ?: (task.grossFeeToman + 150_000)
        TaskyarDialog(
            title = "تغییر توافق، نسخهٔ ${settings.toDisplayDigits((task.versionNumber + 1).toString())}",
            onDismiss = { showChangeModal = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "تأیید نسخهٔ ${settings.toDisplayDigits((task.versionNumber + 1).toString())}",
                    onClick = {
                        if (task.pendingChangeNote.isNotBlank()) {
                            onResolveChange(true)
                        } else {
                            onProposeChange(changeNote, nextFee, changeMinsText.toIntOrNull() ?: task.estimatedMinutes)
                        }
                        showChangeModal = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "همان نسخهٔ ${settings.toDisplayDigits(task.versionNumber.toString())}",
                    height = 52.dp,
                    onClick = {
                        if (task.pendingChangeNote.isNotBlank()) onResolveChange(false)
                        showChangeModal = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            WorkiKvCard(
                elevated = false,
                containerColor = c.iconTileBg,
                rows = listOf(
                    "مبلغ" to "${settings.toDisplayDigits((task.grossFeeToman / 1000).toString())} ← ${settings.toDisplayDigits((nextFee / 1000).toString())} هزار",
                    "مهلت" to "${settings.toDisplayDigits("20:00")} ← ${settings.toDisplayDigits("22:00")}",
                    "خروجی" to changeNote
                )
            )
            if (task.pendingChangeNote.isBlank()) {
                TaskyarTextField(
                    value = changeFeeText,
                    onValueChange = { changeFeeText = it.filter(Char::isDigit) },
                    label = "مبلغ جدید (تومان)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                TaskyarTextField(
                    value = changeNote,
                    onValueChange = { changeNote = it },
                    label = "توضیح تغییر"
                )
            }
        }
    }

    // ── PDF Pages 17 & 35: "تحویل پذیرفته شد" Modal Dialog ──
    if (showAcceptedModal) {
        TaskyarDialog(
            title = "تحویل پذیرفته شد",
            onDismiss = { showAcceptedModal = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "رفتن به پرداخت",
                    onClick = {
                        showAcceptedModal = false
                        activeSection = DetailSection.MONEY
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "ساخت کار بعدی",
                    height = 52.dp,
                    onClick = {
                        showAcceptedModal = false
                        onChainNextTask()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Text(
                text = "حالا پرداخت را پیگیری کن. امتیاز بعد از ثبت هر دو طرف منتشر می‌شود.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showAddBranchDialog) {
        TaskyarDialog(
            title = "افزودن شعبه جدید",
            onDismiss = { showAddBranchDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "ثبت شعبه",
                    onClick = {
                        if (newBranchTitle.isNotBlank()) {
                            onAddBranch(newBranchTitle, newBranchOwner.ifBlank { "مجری" }, newBranchFee.toIntOrNull() ?: 120_000)
                            newBranchTitle = ""
                            newBranchOwner = ""
                            showAddBranchDialog = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "انصراف",
                    onClick = { showAddBranchDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            TaskyarTextField(value = newBranchTitle, onValueChange = { newBranchTitle = it }, label = "نام شعبه")
            TaskyarTextField(value = newBranchOwner, onValueChange = { newBranchOwner = it }, label = "مسئول اجرا")
            TaskyarTextField(
                value = newBranchFee,
                onValueChange = { newBranchFee = it.filter(Char::isDigit) },
                label = "دستمزد (تومان)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
    }

    if (showDeleteDialog) {
        TaskyarDialog(
            title = "حذف پرونده؟",
            onDismiss = { showDeleteDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بله، حذف شود",
                    containerColor = c.dangerSolid,
                    onClick = {
                        showDeleteDialog = false
                        onDeleteTask()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "انصراف",
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Text(
                text = "این پرونده و جزئیات محلی آن حذف خواهد شد.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
