package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiBriefDraft
import com.example.data.CommitmentType
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.RiskLevel
import com.example.data.TaskRecord
import com.example.data.TaskTemplateKey
import com.example.data.complexityLabel
import com.example.ui.AiTaskState
import com.example.ui.components.HelpInfoButton
import com.example.ui.components.ModeThumbnail
import com.example.ui.components.RiskPill
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.TransparentEconomicsCard
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

@Composable
fun CreateTaskScreen(
    pendingChainDraft: TaskRecord?,
    aiState: AiTaskState<AiBriefDraft>,
    isBusy: Boolean,
    onConsumeChainDraft: () -> Unit,
    onRunAiBrief: (String) -> Unit,
    onSwitchToEmployer: () -> Unit = {},
    onSubmitTask: (TaskRecord, List<Triple<String, String, Int>>) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val c = TaskyarTheme.colors
    val activeRole = LocalAccountRole.current
    val settings = LocalAppSettings.current
    var currentStep by remember { mutableIntStateOf(0) }
    var showPreviewDialog by remember { mutableStateOf(false) }

    var selectedTemplate by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE) }
    var rawNote by remember { mutableStateOf("") }
    var title by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.titleFa) }
    var summary by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultSummary) }
    var mode by remember(settings.defaultExecutionMode) { mutableStateOf(settings.defaultExecutionMode) }
    var commitment by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.commitment) }
    var complexity by remember { mutableIntStateOf(TaskTemplateKey.PRODUCT_FILE.complexity) }
    var risk by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.risk) }
    var inputsProvided by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultInputs) }
    var acceptanceCriteria by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultAcceptance) }
    var outOfScope by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultOutOfScope) }
    var deadlineText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultDeadline) }
    var locationArea by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultLocation) }
    var estimatedMinutesText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultMinutes.toString()) }
    var grossFeeText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultGrossFee.toString()) }
    var passThroughText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultPassThrough.toString()) }
    var personalExpenseText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultPersonalExpense.toString()) }
    var expectedCountText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultExpectedCount.toString()) }
    var accessRights by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultAccessRights) }
    var exceptionPolicy by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultException) }
    var revisionRoundsText by remember { mutableStateOf("1") }
    var parentTaskId by remember { mutableStateOf("") }

    LaunchedEffect(pendingChainDraft) {
        if (pendingChainDraft != null) {
            title = pendingChainDraft.title
            summary = pendingChainDraft.summary
            mode = pendingChainDraft.modeEnum
            commitment = pendingChainDraft.commitmentEnum
            complexity = pendingChainDraft.complexityLevel
            risk = pendingChainDraft.riskEnum
            inputsProvided = pendingChainDraft.inputsProvided
            acceptanceCriteria = pendingChainDraft.acceptanceCriteria
            outOfScope = pendingChainDraft.outOfScope
            deadlineText = pendingChainDraft.deadlineText
            estimatedMinutesText = pendingChainDraft.estimatedMinutes.toString()
            grossFeeText = pendingChainDraft.grossFeeToman.toString()
            passThroughText = pendingChainDraft.passThroughExpenseToman.toString()
            personalExpenseText = pendingChainDraft.personalExpenseToman.toString()
            expectedCountText = pendingChainDraft.expectedCount.toString()
            accessRights = pendingChainDraft.accessRights
            exceptionPolicy = pendingChainDraft.exceptionPolicy
            parentTaskId = pendingChainDraft.parentTaskId
            currentStep = 0
            onConsumeChainDraft()
        }
    }

    LaunchedEffect(aiState) {
        if (aiState is AiTaskState.Success) {
            val d = aiState.data
            title = d.title.ifBlank { title }
            summary = d.summary.ifBlank { summary }
            mode = d.executionMode
            commitment = d.commitmentType
            risk = d.riskLevel
            if (d.acceptanceCriteria.isNotBlank()) acceptanceCriteria = d.acceptanceCriteria
            if (d.outOfScope.isNotBlank()) outOfScope = d.outOfScope
        }
    }

    fun applyTemplate(t: TaskTemplateKey) {
        selectedTemplate = t
        title = t.titleFa
        summary = t.defaultSummary
        mode = t.mode
        commitment = t.commitment
        complexity = t.complexity
        risk = t.risk
        inputsProvided = t.defaultInputs
        acceptanceCriteria = t.defaultAcceptance
        outOfScope = t.defaultOutOfScope
        deadlineText = t.defaultDeadline
        locationArea = if (t.mode == ExecutionMode.ONLINE) "" else t.defaultLocation
        estimatedMinutesText = t.defaultMinutes.toString()
        grossFeeText = t.defaultGrossFee.toString()
        passThroughText = t.defaultPassThrough.toString()
        personalExpenseText = t.defaultPersonalExpense.toString()
        expectedCountText = t.defaultExpectedCount.toString()
        accessRights = t.defaultAccessRights
        exceptionPolicy = t.defaultException
    }

    val grossFee = grossFeeText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val passThrough = passThroughText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val personalExpense = personalExpenseText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val estimatedMinutes = estimatedMinutesText.toIntOrNull()?.coerceAtLeast(15) ?: 60
    val expectedCount = expectedCountText.toIntOrNull()?.coerceIn(1, 1000) ?: 1
    val isRedRiskBlocked = risk == RiskLevel.RED

    val readinessChecks = listOf(
        title.isNotBlank(),
        summary.isNotBlank(),
        grossFee > 0,
        deadlineText.isNotBlank(),
        inputsProvided.isNotBlank(),
        acceptanceCriteria.isNotBlank(),
        outOfScope.isNotBlank(),
        accessRights.isNotBlank()
    )
    val readinessPct = (readinessChecks.count { it } * 100) / readinessChecks.size
    val animatedReadiness by animateFloatAsState(
        targetValue = readinessPct / 100f,
        animationSpec = TaskyarMotion.softSpring(),
        label = "readiness_bar"
    )

    fun buildDraftRecord(): TaskRecord = TaskRecord(
        title = title.trim(),
        templateKey = selectedTemplate.name,
        category = selectedTemplate.categoryFa,
        executionMode = mode.name,
        commitmentType = commitment.name,
        complexityLevel = complexity,
        riskLevel = risk.name,
        executionStatus = ExecutionStatus.PUBLISHED.name,
        paymentStatus = PaymentStatus.PENDING.name,
        summary = summary.trim(),
        inputsProvided = inputsProvided.trim(),
        acceptanceCriteria = acceptanceCriteria.trim(),
        outOfScope = outOfScope.trim(),
        deadlineText = deadlineText.trim(),
        estimatedMinutes = estimatedMinutes,
        revisionRounds = revisionRoundsText.toIntOrNull()?.coerceIn(0, 5) ?: 1,
        accessRights = accessRights.trim(),
        exceptionPolicy = exceptionPolicy.trim(),
        locationArea = if (mode == ExecutionMode.ONLINE) "" else locationArea.trim(),
        grossFeeToman = grossFee,
        passThroughExpenseToman = passThrough,
        personalExpenseToman = personalExpense,
        parentTaskId = parentTaskId,
        expectedCount = expectedCount,
        nextActionLabel = "پیشنهادها را ببین",
        roleContext = "REQUESTER"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Full-bleed Numbered Brief Studio Header ──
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = 6.dp, top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "سپردن کار جدید",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "آمادگی توافق: ${settings.toDisplayDigits(readinessPct.toString())}٪",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold).tabularNums(),
                        color = if (readinessPct == 100) c.successFg else c.copperFg
                    )
                }
                HelpInfoButton(
                    dialogTitle = "نقش مشورتی دستیار AI و ۸ بند توافق",
                    dialogSubtitle = "تصمیم نهایی همیشه با شماست",
                    body = "دستیار هوشمند تنها به مرتب‌کردن توضیح شما و تکمیل پیش‌نویس کمک می‌کند و هرگز دربارهٔ قیمت، پذیرش یا اختلاف تصمیم نمی‌گیرد.",
                    bullets = listOf(
                        "گام ۱: قالب آماده یا پیش‌نویس متنی/AI را وارد کنید.",
                        "گام ۲: زمان، دستمزد، مخارج عبوری و هزینهٔ شخصی را روشن کنید.",
                        "گام ۳: معیار پذیرش و موارد بیرون از تعهد را بررسی و ثبت کنید."
                    ),
                    onOpenFullGuide = onOpenHelp,
                    testTag = "create_help_button"
                )
            }

            // Hairline readiness bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(c.divider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedReadiness)
                        .height(2.5.dp)
                        .background(
                            when {
                                isRedRiskBlocked -> c.dangerSolid
                                readinessPct == 100 -> c.successSolid
                                else -> c.copperSolid
                            }
                        )
                )
            }

            // Visual Connected Numbered Stepper
            NumberedWizardStepper(
                currentStep = currentStep,
                onSelectStep = { currentStep = it }
            )
            TaskyarDivider()
        }

        // ── Scrollable Step Content ──
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = TaskyarSpace.lg, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (activeRole == AccountRole.EMPLOYEE) {
                item(key = "employee_hint", contentType = "banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaskyarRadius.sm))
                            .background(c.copperBg.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "حساب شما در حالت مجری است. کار جدید به‌عنوان کارفرما ثبت می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TaskyarSecondaryButton(
                            text = "حالت کارفرما",
                            borderColor = c.copperSolid,
                            contentColor = c.copperFg,
                            onClick = onSwitchToEmployer,
                            testTag = "create_switch_employer"
                        )
                    }
                }
            }

            if (parentTaskId.isNotBlank()) {
                item(key = "chain_notice", contentType = "banner") {
                    TaskyarCalloutCard(
                        title = "زنجیرهٔ کار بعدی آماده است",
                        body = "فقط خروجی‌های تأییدشده و شناسه‌ها از مرحلهٔ قبل منتقل شده‌اند؛ پیام‌ها و بودجهٔ نفر قبلی خصوصی مانده‌اند."
                    )
                }
            }

            item(key = "wizard_body", contentType = "wizard") {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "wizard_step"
                ) { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        when (step) {
                            0 -> StepOneDefineAndAi(
                                selectedTemplate = selectedTemplate,
                                onSelectTemplate = ::applyTemplate,
                                rawNote = rawNote,
                                onRawNoteChange = { rawNote = it },
                                aiState = aiState,
                                onRunAi = { onRunAiBrief(rawNote) },
                                title = title,
                                onTitleChange = { title = it },
                                summary = summary,
                                onSummaryChange = { summary = it },
                                mode = mode,
                                onModeChange = {
                                    mode = it
                                    if (it == ExecutionMode.ONLINE) locationArea = ""
                                },
                                commitment = commitment,
                                onCommitmentChange = { commitment = it }
                            )

                            1 -> StepTwoBudgetAndTime(
                                mode = mode,
                                deadlineText = deadlineText,
                                onDeadlineChange = { deadlineText = it },
                                estimatedMinutesText = estimatedMinutesText,
                                onEstimatedMinutesChange = { estimatedMinutesText = it.filter(Char::isDigit) },
                                expectedCountText = expectedCountText,
                                onExpectedCountChange = { expectedCountText = it.filter(Char::isDigit) },
                                locationArea = locationArea,
                                onLocationChange = { locationArea = it },
                                grossFeeText = grossFeeText,
                                onGrossFeeChange = { grossFeeText = it.filter(Char::isDigit) },
                                passThroughText = passThroughText,
                                onPassThroughChange = { passThroughText = it.filter(Char::isDigit) },
                                personalExpenseText = personalExpenseText,
                                onPersonalExpenseChange = { personalExpenseText = it.filter(Char::isDigit) },
                                revisionRoundsText = revisionRoundsText,
                                onRevisionRoundsChange = { revisionRoundsText = it.filter(Char::isDigit) },
                                grossFee = grossFee,
                                passThrough = passThrough,
                                personalExpense = personalExpense,
                                estimatedMinutes = estimatedMinutes
                            )

                            else -> StepThreeAgreementAndRisk(
                                inputsProvided = inputsProvided,
                                onInputsChange = { inputsProvided = it },
                                acceptanceCriteria = acceptanceCriteria,
                                onAcceptanceChange = { acceptanceCriteria = it },
                                outOfScope = outOfScope,
                                onOutOfScopeChange = { outOfScope = it },
                                accessRights = accessRights,
                                onAccessRightsChange = { accessRights = it },
                                exceptionPolicy = exceptionPolicy,
                                onExceptionPolicyChange = { exceptionPolicy = it },
                                complexity = complexity,
                                onComplexityChange = { complexity = it },
                                risk = risk,
                                onRiskChange = { risk = it },
                                isRedRiskBlocked = isRedRiskBlocked,
                                onPreviewAgreement = { showPreviewDialog = true }
                            )
                        }
                    }
                }
            }
        }

        // ── Flush Grounded Action Footer ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            TaskyarDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TaskyarSpace.lg, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    TaskyarSecondaryButton(
                        text = "قبلی",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = { currentStep -= 1 },
                        height = 48.dp,
                        testTag = "wizard_prev_button"
                    )
                }

                if (currentStep < 2) {
                    val canProceed = when (currentStep) {
                        0 -> title.isNotBlank()
                        else -> grossFee > 0
                    }
                    TaskyarPrimaryButton(
                        text = "ادامه به ${if (currentStep == 0) "زمان و بودجه" else "توافق و ریسک"}",
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = canProceed,
                        containerColor = c.copperSolid,
                        contentColor = Color.White,
                        height = 48.dp,
                        onClick = { currentStep += 1 },
                        testTag = "wizard_next_button",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    TaskyarPrimaryButton(
                        text = if (isRedRiskBlocked) "انتشار مسدود (ریسک قرمز)" else "ثبت با توافق نسخهٔ ۱",
                        icon = if (isRedRiskBlocked) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                        enabled = !isRedRiskBlocked && title.isNotBlank() && grossFee > 0,
                        isLoading = isBusy,
                        containerColor = if (isRedRiskBlocked) c.dangerSolid else c.copperSolid,
                        contentColor = Color.White,
                        height = 48.dp,
                        testTag = "create_task_submit_button",
                        onClick = {
                            val record = buildDraftRecord()
                            val initialBranches = when (selectedTemplate) {
                                TaskTemplateKey.STOCK_CHECK -> listOf(
                                    Triple("شعبهٔ ۱ — مرکز", "مسئول شعبه ۱", 120_000),
                                    Triple("شعبهٔ ۲ — شمال", "مسئول شعبه ۲", 120_000),
                                    Triple("شعبهٔ ۳ — غرب", "مسئول شعبه ۳", 120_000)
                                )
                                TaskTemplateKey.HYBRID_CATALOG -> listOf(
                                    Triple("مرحلهٔ ۱: عکاسی ۱۰ کالا", "نرگس", 600_000),
                                    Triple("مرحلهٔ ۲: آماده‌سازی ۲۰ فایل مربعی", "امیر", 300_000),
                                    Triple("مرحلهٔ ۳: فایل فروش", "سینا", 350_000)
                                )
                                else -> emptyList()
                            }
                            onSubmitTask(record, initialBranches)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showPreviewDialog) {
        val draft = buildDraftRecord()
        TaskyarDialog(
            title = "پیش‌نمایش توافق‌نامهٔ نسخهٔ ۱",
            subtitle = "${draft.modeEnum.labelFa} · ${draft.commitmentEnum.labelFa} · ریسک ${draft.riskEnum.labelFa}",
            icon = Icons.Rounded.Description,
            onDismiss = { showPreviewDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "تأیید و بستن",
                    onClick = { showPreviewDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Text(
                text = draft.toAgreementCopyText(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NumberedWizardStepper(
    currentStep: Int,
    onSelectStep: (Int) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val labels = listOf("تعریف و AI", "زمان و بودجه", "توافق و ریسک")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpace.lg, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { idx, label ->
            val active = idx == currentStep
            val done = idx < currentStep
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .clickable { onSelectStep(idx) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("wizard_step_$idx"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                active -> c.copperSolid
                                done -> c.successSolid
                                else -> c.surfaceMuted
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        Text(
                            text = settings.toDisplayDigits((idx + 1).toString()),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                            color = if (active) Color.White else c.textMuted
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active) MaterialTheme.colorScheme.onSurface else c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (idx < labels.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .height(1.5.dp)
                        .background(if (idx < currentStep) c.successSolid else c.divider)
                )
            }
        }
    }
}

@Composable
private fun StepOneDefineAndAi(
    selectedTemplate: TaskTemplateKey,
    onSelectTemplate: (TaskTemplateKey) -> Unit,
    rawNote: String,
    onRawNoteChange: (String) -> Unit,
    aiState: AiTaskState<AiBriefDraft>,
    onRunAi: () -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    summary: String,
    onSummaryChange: (String) -> Unit,
    mode: ExecutionMode,
    onModeChange: (ExecutionMode) -> Unit,
    commitment: CommitmentType,
    onCommitmentChange: (CommitmentType) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val templateList = TaskTemplateKey.entries.toList()

    // ── Visual 2-Column Template Picker Grid ──
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("انتخاب قالب شروع", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(selectedTemplate.categoryFa, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = c.copperFg)
        }
        templateList.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { tmpl ->
                    val selected = selectedTemplate == tmpl
                    Surface(
                        onClick = { onSelectTemplate(tmpl) },
                        shape = RoundedCornerShape(TaskyarRadius.md),
                        color = if (selected) c.copperBg.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) c.copperSolid else c.hairline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("template_chip_${tmpl.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ModeThumbnail(mode = tmpl.mode, size = 34.dp, cornerRadius = TaskyarRadius.xs)
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "قالب انتخاب‌شده",
                                        tint = c.copperFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = tmpl.shortTitleFa,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = settings.formatMoney(tmpl.defaultGrossFee),
                                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                                    color = c.textMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }

    // ── Open Tonal AI Brief Composer Strip ──
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .background(c.accentBg.copy(alpha = 0.52f))
            .padding(start = 0.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(108.dp)
                .background(c.accentSolid)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.accentFg, modifier = Modifier.size(18.dp))
                Column {
                    Text("دستیار پیش‌نویس هوشمند", style = MaterialTheme.typography.titleSmall)
                    Text("فقط مشورتی — قیمت‌گذاری نهایی با شماست", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
            }
            TaskyarTextField(
                value = rawNote,
                onValueChange = onRawNoteChange,
                placeholder = "مثلاً: فایل قیمت ۲۰ محصول رو تا ساعت ۸ شب مرتب کن…",
                singleLine = false,
                minLines = 2,
                testTag = "ai_raw_note_input"
            )
            TaskyarSecondaryButton(
                text = if (aiState is AiTaskState.Loading) "در حال تحلیل ابهام‌ها…" else "ساخت پیش‌نویس و پرسش‌های بی‌پاسخ",
                icon = Icons.Rounded.AutoAwesome,
                enabled = rawNote.isNotBlank() && aiState !is AiTaskState.Loading,
                testTag = "ai_draft_brief_button",
                onClick = onRunAi,
                modifier = Modifier.fillMaxWidth()
            )
            when (aiState) {
                is AiTaskState.Success -> {
                    TaskyarCalloutCard(
                        title = "پیش‌نویس اعمال شد (بدون قیمت‌گذاری قطعی)",
                        body = if (aiState.data.unansweredQuestions.isNotEmpty())
                            "پرسش‌های بی‌پاسخ:\n• " + aiState.data.unansweredQuestions.joinToString("\n• ")
                        else "فیلدها تکمیل شدند؛ لطفاً در گام‌های بعد بازبینی کنید."
                    )
                }
                is AiTaskState.Error -> {
                    TaskyarCalloutCard("خطای دستیار هوشمند", aiState.message, isWarning = true)
                }
                else -> Unit
            }
        }
    }

    // ── Core Fields (clean unboxed rhythm + 3 large Mode Tiles) ──
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("مشخصات اصلی کار", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        TaskyarTextField(
            value = title,
            onValueChange = onTitleChange,
            label = "عنوان کوتاه کار",
            isError = title.isBlank(),
            supportingText = if (title.isBlank()) "برای ادامه، عنوان کار را وارد کنید." else null,
            testTag = "task_title_input"
        )
        TaskyarTextField(
            value = summary,
            onValueChange = onSummaryChange,
            label = "چه نتیجه‌ای می‌خواهید؟",
            singleLine = false,
            minLines = 3
        )

        Text("مسیر اجرا", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExecutionMode.entries.forEach { m ->
                val selected = mode == m
                val icon = when (m) {
                    ExecutionMode.ONLINE -> Icons.Rounded.LaptopMac
                    ExecutionMode.IN_PERSON -> Icons.Rounded.LocationOn
                    ExecutionMode.HYBRID -> Icons.Rounded.Layers
                }
                Surface(
                    onClick = { onModeChange(m) },
                    shape = RoundedCornerShape(TaskyarRadius.md),
                    color = if (selected) c.copperBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) c.copperSolid else c.hairline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("create_mode_${m.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) c.copperFg else c.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = m.labelFa,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) c.copperFg else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Text("نوع تعهد", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            CommitmentType.entries.forEach { cm ->
                TaskyarFilterPill(
                    label = cm.labelFa,
                    selected = commitment == cm,
                    selectedBg = c.copperBg,
                    selectedFg = c.copperFg,
                    onClick = { onCommitmentChange(cm) }
                )
            }
        }
        Text(commitment.shortHint, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
    }
}

@Composable
private fun StepTwoBudgetAndTime(
    mode: ExecutionMode,
    deadlineText: String,
    onDeadlineChange: (String) -> Unit,
    estimatedMinutesText: String,
    onEstimatedMinutesChange: (String) -> Unit,
    expectedCountText: String,
    onExpectedCountChange: (String) -> Unit,
    locationArea: String,
    onLocationChange: (String) -> Unit,
    grossFeeText: String,
    onGrossFeeChange: (String) -> Unit,
    passThroughText: String,
    onPassThroughChange: (String) -> Unit,
    personalExpenseText: String,
    onPersonalExpenseChange: (String) -> Unit,
    revisionRoundsText: String,
    onRevisionRoundsChange: (String) -> Unit,
    grossFee: Int,
    passThrough: Int,
    personalExpense: Int,
    estimatedMinutes: Int
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val commission = (grossFee * 12) / 100
    val net = (grossFee - commission + passThrough).coerceAtLeast(0)
    val hourly = (((grossFee - commission - personalExpense).coerceAtLeast(0)) / (estimatedMinutes / 60.0).coerceAtLeast(0.25)).toInt()
    val totalSafe = (grossFee + passThrough).coerceAtLeast(1).toFloat()

    // ── Open Tonal Live Financial Statement Band ──
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .background(c.surfaceMuted)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("خالص ساعتی تخمینی مجری", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Text(
                    text = "${settings.formatMoney(hourly)} / ساعت",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                    color = c.successFg
                )
            }
            Text(
                text = "جمع خریدار: ${settings.formatMoney(grossFee + passThrough)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabularNums(),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Thin live proportion bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(TaskyarRadius.pill))
                .background(c.divider),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(Modifier.weight(((grossFee - commission).coerceAtLeast(0) / totalSafe).coerceAtLeast(0.05f)).height(6.dp).background(c.successSolid))
            if (commission > 0) Box(Modifier.weight((commission / totalSafe).coerceAtLeast(0.04f)).height(6.dp).background(c.copperSolid))
            if (passThrough > 0) Box(Modifier.weight((passThrough / totalSafe).coerceAtLeast(0.04f)).height(6.dp).background(c.accentSolid))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("خالص مجری: ${settings.formatMoney(net)}", style = MaterialTheme.typography.labelSmall.tabularNums(), color = c.successFg)
            Text("کارمزد ۱۲٪: ${settings.formatMoney(commission)}", style = MaterialTheme.typography.labelSmall.tabularNums(), color = c.copperFg)
        }
    }

    // ── Schedule & Delivery ──
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("زمان، تحویل و محدوده", style = MaterialTheme.typography.titleMedium)
        TaskyarTextField(value = deadlineText, onValueChange = onDeadlineChange, label = "مهلت تحویل")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskyarTextField(
                value = estimatedMinutesText,
                onValueChange = onEstimatedMinutesChange,
                label = "زمان (دقیقه)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            TaskyarTextField(
                value = expectedCountText,
                onValueChange = onExpectedCountChange,
                label = "تعداد خروجی",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        if (mode != ExecutionMode.ONLINE) {
            TaskyarTextField(
                value = locationArea,
                onValueChange = onLocationChange,
                label = "محدودهٔ تقریبی (نشانی دقیق پس از توافق)",
                testTag = "task_location_input"
            )
        } else {
            TaskyarCalloutCard(
                title = "حریم خصوصی در کار آنلاین",
                body = "برای تسک‌های آنلاین هیچ نشانی فیزیکی پرسیده نمی‌شود."
            )
        }
    }

    TaskyarDivider()

    // ── Budget Inputs ──
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("بودجه و مخارج (تومان)", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskyarTextField(
                value = grossFeeText,
                onValueChange = onGrossFeeChange,
                label = "دستمزد ناخالص",
                isError = grossFee <= 0,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "task_fee_input",
                modifier = Modifier.weight(1f)
            )
            TaskyarTextField(
                value = passThroughText,
                onValueChange = onPassThroughChange,
                label = "مخارج عبوری",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskyarTextField(
                value = personalExpenseText,
                onValueChange = onPersonalExpenseChange,
                label = "هزینهٔ شخصی مجری",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            TaskyarTextField(
                value = revisionRoundsText,
                onValueChange = onRevisionRoundsChange,
                label = "نوبت اصلاح",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f)
            )
        }
        TransparentEconomicsCard(
            grossFeeToman = grossFee,
            commissionPercent = 12,
            passThroughExpenseToman = passThrough,
            personalExpenseToman = personalExpense,
            estimatedMinutes = estimatedMinutes
        )
    }
}

@Composable
private fun StepThreeAgreementAndRisk(
    inputsProvided: String,
    onInputsChange: (String) -> Unit,
    acceptanceCriteria: String,
    onAcceptanceChange: (String) -> Unit,
    outOfScope: String,
    onOutOfScopeChange: (String) -> Unit,
    accessRights: String,
    onAccessRightsChange: (String) -> Unit,
    exceptionPolicy: String,
    onExceptionPolicyChange: (String) -> Unit,
    complexity: Int,
    onComplexityChange: (Int) -> Unit,
    risk: RiskLevel,
    onRiskChange: (RiskLevel) -> Unit,
    isRedRiskBlocked: Boolean,
    onPreviewAgreement: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current

    // ── Editorial Numbered Clause Builder ──
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("هشت بند توافق نسخهٔ ۱", style = MaterialTheme.typography.titleMedium)
            TaskyarSecondaryButton(
                text = "پیش‌نمایش",
                icon = Icons.Rounded.Description,
                onClick = onPreviewAgreement,
                testTag = "wizard_preview_agreement_button"
            )
        }

        NumberedClauseField("۰۱", "ورودی‌ها و زمان تحویل ورودی", inputsProvided, onInputsChange, minLines = 2)
        NumberedClauseField("۰۲", "معیار قابل بررسی پذیرش", acceptanceCriteria, onAcceptanceChange, minLines = 2)
        NumberedClauseField("۰۳", "موارد صریحاً بیرون از تعهد", outOfScope, onOutOfScopeChange, minLines = 2)
        NumberedClauseField("۰۴", "حقوق، حریم داده و حذف فایل", accessRights, onAccessRightsChange, minLines = 1)
        NumberedClauseField("۰۵", "استثنا، توقف و تأخیر ورودی", exceptionPolicy, onExceptionPolicyChange, minLines = 1)
    }

    TaskyarDivider()

    // ── Interactive Complexity Meter + Visual 4-Column Risk Matrix ──
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("پیچیدگی و ریسک", style = MaterialTheme.typography.titleMedium)
            RiskPill(risk)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("سطح پیچیدگی اجرا", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Text(
                    text = complexityLabel(complexity),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..4).forEach { lvl ->
                    val active = lvl <= complexity
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(TaskyarRadius.xs))
                            .clickable { onComplexityChange(lvl) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(TaskyarRadius.pill))
                                    .background(if (active) c.copperSolid else c.divider)
                            )
                            Text(
                                text = settings.toDisplayDigits((lvl + 1).toString()),
                                style = MaterialTheme.typography.labelSmall.tabularNums(),
                                color = if (lvl == complexity) c.copperFg else c.textMuted
                            )
                        }
                    }
                }
            }
        }

        Text("سطح ریسک و حق دسترسی", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RiskLevel.entries.forEach { r ->
                val selected = risk == r
                val (bg, fg, solid) = when (r) {
                    RiskLevel.GREEN -> Triple(c.successBg, c.successFg, c.successSolid)
                    RiskLevel.YELLOW -> Triple(c.warningBg, c.warningFg, c.warningSolid)
                    RiskLevel.ORANGE -> Triple(c.orangeBg, c.orangeFg, c.orangeFg)
                    RiskLevel.RED -> Triple(c.dangerBg, c.dangerFg, c.dangerSolid)
                }
                Surface(
                    onClick = { onRiskChange(r) },
                    shape = RoundedCornerShape(TaskyarRadius.sm),
                    color = if (selected) bg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) fg else c.hairline),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("risk_chip_${r.name.lowercase()}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(solid)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = r.labelFa,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                color = if (selected) fg else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        TaskyarCalloutCard(
            title = "سیاست ریسک ${risk.labelFa}",
            body = risk.policyFa,
            isWarning = risk == RiskLevel.YELLOW || risk == RiskLevel.ORANGE,
            isDanger = isRedRiskBlocked
        )
    }
}

@Composable
private fun NumberedClauseField(
    number: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minLines: Int
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = c.copperFg,
            modifier = Modifier.padding(top = 14.dp)
        )
        TaskyarTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            singleLine = minLines == 1,
            minLines = minLines,
            modifier = Modifier.weight(1f)
        )
    }
}
