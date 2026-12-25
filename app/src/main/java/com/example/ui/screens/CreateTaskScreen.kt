package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.components.PlumIconTile
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.TransparentEconomicsCard
import com.example.ui.components.WorkiBottomActionDock
import com.example.ui.components.WorkiKvCard
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.components.WorkiSegmentProgressBar
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

/**
 * Exact visual implementation of PDF Pages 6 (Light) & 24 (Dark) ("درخواست تازه"):
 * - Circular back button + bold plum title
 * - 3-segment thin plum progress bar
 * - Step 1 matches the PDF form layout cleanly (چه تحویل می‌گیری؟, تا کی؟, بودجه, out-of-scope chips, ورودی و روش cards, KV card)
 * - Steps 2 & 3 preserve full AI brief helper, live economics breakdown, agreement clauses, risk matrix, and preview dialog
 */
@Composable
fun CreateTaskScreen(
    pendingChainDraft: TaskRecord?,
    aiState: AiTaskState<AiBriefDraft>,
    isBusy: Boolean,
    onConsumeChainDraft: () -> Unit,
    onRunAiBrief: (String) -> Unit,
    onSwitchToEmployer: () -> Unit = {},
    onSubmitTask: (TaskRecord, List<Triple<String, String, Int>>) -> Unit,
    onOpenHelp: () -> Unit = {},
    onBack: () -> Unit = {}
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
    var accessRights by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultAccessRights) }
    var exceptionPolicy by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultException) }
    var grossFeeText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultGrossFee.toString()) }
    var minutesText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultMinutes.toString()) }
    var passThroughText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultPassThrough.toString()) }
    var personalExpenseText by remember { mutableStateOf(TaskTemplateKey.PRODUCT_FILE.defaultPersonalExpense.toString()) }
    var parentTaskId by remember { mutableStateOf("") }
    var selectedExclusionChips by remember { mutableStateOf(setOf("ورود به پنل")) }
    var findingMethod by remember { mutableStateOf("قیمت ثابت") }

    BackHandler(enabled = currentStep > 0) {
        currentStep -= 1
    }

    LaunchedEffect(pendingChainDraft) {
        pendingChainDraft?.let { draft ->
            title = draft.title
            summary = draft.summary
            mode = draft.modeEnum
            commitment = draft.commitmentEnum
            complexity = draft.complexityLevel
            risk = draft.riskEnum
            inputsProvided = draft.inputsProvided
            acceptanceCriteria = draft.acceptanceCriteria
            outOfScope = draft.outOfScope
            deadlineText = draft.deadlineText
            locationArea = draft.locationArea
            accessRights = draft.accessRights
            exceptionPolicy = draft.exceptionPolicy
            grossFeeText = draft.grossFeeToman.toString()
            minutesText = draft.estimatedMinutes.toString()
            passThroughText = draft.passThroughExpenseToman.toString()
            personalExpenseText = draft.personalExpenseToman.toString()
            parentTaskId = draft.parentTaskId
            onConsumeChainDraft()
        }
    }

    LaunchedEffect(aiState) {
        if (aiState is AiTaskState.Success) {
            val d = aiState.data
            if (d.title.isNotBlank()) title = d.title
            if (d.summary.isNotBlank()) summary = d.summary
            if (d.acceptanceCriteria.isNotBlank()) acceptanceCriteria = d.acceptanceCriteria
            if (d.outOfScope.isNotBlank()) outOfScope = d.outOfScope
            mode = d.executionMode
            commitment = d.commitmentType
            risk = d.riskLevel
        }
    }

    val grossFee = grossFeeText.toIntOrNull()?.coerceAtLeast(10_000) ?: 350_000
    val minutes = minutesText.toIntOrNull()?.coerceAtLeast(15) ?: 90
    val passThrough = passThroughText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val personalExpense = personalExpenseText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val commissionPercent = 12

    fun applyTemplate(key: TaskTemplateKey) {
        selectedTemplate = key
        title = key.titleFa
        summary = key.defaultSummary
        mode = key.mode
        commitment = key.commitment
        complexity = key.complexity
        risk = key.risk
        inputsProvided = key.defaultInputs
        acceptanceCriteria = key.defaultAcceptance
        outOfScope = key.defaultOutOfScope
        deadlineText = key.defaultDeadline
        locationArea = key.defaultLocation
        accessRights = key.defaultAccessRights
        exceptionPolicy = key.defaultException
        grossFeeText = key.defaultGrossFee.toString()
        minutesText = key.defaultMinutes.toString()
        passThroughText = key.defaultPassThrough.toString()
        personalExpenseText = key.defaultPersonalExpense.toString()
    }

    fun buildRecord(): TaskRecord {
        val mergedOutOfScope = (selectedExclusionChips + outOfScope)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("، ")
        return TaskRecord(
            title = title.ifBlank { selectedTemplate.titleFa },
            templateKey = selectedTemplate.name,
            category = selectedTemplate.categoryFa,
            executionMode = mode.name,
            commitmentType = commitment.name,
            complexityLevel = complexity,
            riskLevel = risk.name,
            executionStatus = ExecutionStatus.PUBLISHED.name,
            paymentStatus = PaymentStatus.PENDING.name,
            hasOpenDispute = false,
            summary = summary,
            acceptanceCriteria = acceptanceCriteria,
            inputsProvided = inputsProvided,
            outOfScope = mergedOutOfScope,
            deadlineText = deadlineText,
            estimatedMinutes = minutes,
            revisionRounds = 1,
            accessRights = accessRights,
            exceptionPolicy = exceptionPolicy,
            locationArea = locationArea,
            grossFeeToman = grossFee,
            passThroughExpenseToman = passThrough,
            commissionPercent = commissionPercent,
            personalExpenseToman = personalExpense,
            versionNumber = 1,
            parentTaskId = parentTaskId,
            expectedCount = selectedTemplate.defaultExpectedCount,
            nextActionLabel = "بررسی پیشنهادها",
            roleContext = "REQUESTER"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + 3-Segment Plum Progress Bar (pp. 6 & 24)
        WorkiScreenHeader(
            title = if (currentStep == 0) "درخواست تازه" else if (currentStep == 1) "زمان و بودجه" else "توافق و ریسک",
            onBack = {
                if (currentStep > 0) currentStep -= 1 else onBack()
            },
            backTestTag = "create_back_button"
        )

        WorkiSegmentProgressBar(
            totalSteps = 3,
            currentStep = currentStep,
            modifier = Modifier
                .padding(horizontal = TaskyarSpace.xl)
                .padding(bottom = 12.dp)
        )

        if (activeRole == AccountRole.EMPLOYEE) {
            Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 6.dp)) {
                TaskyarCalloutCard(
                    title = "در حالت مجری هستید",
                    body = "با ادامه دادن، می‌توانید این کار را به‌عنوان کارفرما ثبت کنید.",
                    isWarning = true
                )
            }
        }

        // Scrollable Step Content with soft fade under docked bottom CTAs (pp. 6 & 24)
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
                    top = 6.dp,
                    bottom = if (currentStep < 2) 152.dp else 156.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            item(key = "step_content") {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "create_step"
                ) { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        when (step) {
                            // ── STEP 1: Exact PDF Page 6 / 24 layout ──
                            0 -> {
                                TaskyarTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = "چه تحویل می‌گیری؟",
                                    placeholder = "فایل آمادهٔ بارگذاری، ۲۰ محصول",
                                    testTag = "create_title_input"
                                )
                                TaskyarTextField(
                                    value = deadlineText,
                                    onValueChange = { deadlineText = it },
                                    label = "تا کی؟",
                                    placeholder = "امروز ۲۰:۰۰",
                                    testTag = "create_deadline_input"
                                )
                                TaskyarTextField(
                                    value = grossFeeText,
                                    onValueChange = { grossFeeText = it.filter(Char::isDigit) },
                                    label = "بودجه",
                                    placeholder = "۳۵۰ هزار تومان",
                                    supportingText = "معادل ${settings.formatMoney(grossFee)}",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    testTag = "create_budget_input"
                                )

                                // Out-of-scope chips
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "چه چیزی بیرون از کار است؟",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val exclusionOptions = listOf("ورود به پنل", "تولید عکس", "نوشتن توضیح")
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        exclusionOptions.forEach { option ->
                                            val isSelected = option in selectedExclusionChips
                                            TaskyarFilterPill(
                                                label = option,
                                                selected = isSelected,
                                                selectedBg = c.accentSolid,
                                                selectedFg = Color.White,
                                                onClick = {
                                                    selectedExclusionChips = if (isSelected) {
                                                        selectedExclusionChips - option
                                                    } else {
                                                        selectedExclusionChips + option
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                // "ورودی و روش" section matching pp. 6 & 24
                                Text(
                                    text = "ورودی و روش",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = c.plumHeadline,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                WorkiListRowCard(
                                    title = "افزودن فایل یا عکس",
                                    subtitle = "خصوصی تا انتخاب مجری",
                                    icon = Icons.Rounded.Add,
                                    onClick = { currentStep = 1 }
                                )
                                WorkiListRowCard(
                                    title = "نمونهٔ مرجع",
                                    subtitle = "برای معیار پذیرش",
                                    icon = Icons.Outlined.Description,
                                    onClick = { currentStep = 2 }
                                )

                                WorkiKvCard(
                                    rows = listOf(
                                        "روش" to findingMethod,
                                        "محل" to if (mode == ExecutionMode.ONLINE) "دورکاری" else mode.labelFa
                                    )
                                )
                            }

                            // ── STEP 2: AI Assistant, Templates & Transparent Economics ──
                            1 -> {
                                // Template switcher strip
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "قالب‌های آماده",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = c.plumHeadline
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TaskTemplateKey.entries.forEach { tpl ->
                                            TaskyarFilterPill(
                                                label = tpl.shortTitleFa,
                                                selected = selectedTemplate == tpl,
                                                selectedBg = c.accentSolid,
                                                selectedFg = Color.White,
                                                onClick = { applyTemplate(tpl) }
                                            )
                                        }
                                    }
                                }

                                // AI Brief Composer
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(TaskyarRadius.xl))
                                        .background(c.iconTileBg)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = c.plumHeadline,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "مرتب‌سازی هوشمند توضیح کار",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = c.plumHeadline
                                        )
                                    }
                                    TaskyarTextField(
                                        value = rawNote,
                                        onValueChange = { rawNote = it },
                                        placeholder = "مثلاً: ۲۰ تا کالا دارم که عکس و قیمتش تو اکسل هست، تا شب مرتب بشه...",
                                        singleLine = false,
                                        minLines = 2
                                    )
                                    TaskyarPrimaryButton(
                                        text = if (aiState is AiTaskState.Loading) "در حال تنظیم..." else "ساخت پیش‌نویس با هوش مصنوعی",
                                        enabled = rawNote.isNotBlank() && aiState !is AiTaskState.Loading,
                                        isLoading = aiState is AiTaskState.Loading,
                                        onClick = { onRunAiBrief(rawNote) },
                                        height = 48.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Mode pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ExecutionMode.entries.forEach { m ->
                                        TaskyarFilterPill(
                                            label = m.labelFa,
                                            selected = mode == m,
                                            selectedBg = c.accentSolid,
                                            selectedFg = Color.White,
                                            onClick = { mode = m },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TaskyarTextField(
                                        value = minutesText,
                                        onValueChange = { minutesText = it.filter(Char::isDigit) },
                                        label = "مدت (دقیقه)",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    TaskyarTextField(
                                        value = passThroughText,
                                        onValueChange = { passThroughText = it.filter(Char::isDigit) },
                                        label = "مخارج عبوری",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                TransparentEconomicsCard(
                                    grossFeeToman = grossFee,
                                    commissionPercent = commissionPercent,
                                    passThroughExpenseToman = passThrough,
                                    personalExpenseToman = personalExpense,
                                    estimatedMinutes = minutes
                                )
                            }

                            // ── STEP 3: Agreement Terms & Risk ──
                            else -> {
                                TaskyarTextField(
                                    value = summary,
                                    onValueChange = { summary = it },
                                    label = "شرح نتیجهٔ مورد انتظار",
                                    singleLine = false,
                                    minLines = 2
                                )
                                TaskyarTextField(
                                    value = inputsProvided,
                                    onValueChange = { inputsProvided = it },
                                    label = "ورودی‌هایی که می‌دهید"
                                )
                                TaskyarTextField(
                                    value = acceptanceCriteria,
                                    onValueChange = { acceptanceCriteria = it },
                                    label = "معیار پذیرش",
                                    singleLine = false,
                                    minLines = 2
                                )
                                TaskyarTextField(
                                    value = exceptionPolicy,
                                    onValueChange = { exceptionPolicy = it },
                                    label = "مرز و استثناها"
                                )

                                Text(
                                    text = "سطح ریسک (${complexityLabel(complexity)})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.plumHeadline
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RiskLevel.entries.forEach { r ->
                                        TaskyarFilterPill(
                                            label = r.labelFa,
                                            selected = risk == r,
                                            selectedBg = c.accentSolid,
                                            selectedFg = Color.White,
                                            onClick = { risk = r },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                WorkiKvCard(
                                    rows = listOf(
                                        "خروجی" to title,
                                        "تحویل" to deadlineText,
                                        "اجرت" to settings.formatMoney(grossFee),
                                        "کارمزد (${settings.toDisplayDigits("12")}٪)" to settings.formatMoney((grossFee * 12) / 100),
                                        "دریافتی مجری" to settings.formatMoney(grossFee - (grossFee * 12) / 100)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Stacked Action Buttons with soft fade scrim (matches pp. 6 & 24)
        WorkiBottomActionDock(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (currentStep < 2) {
                TaskyarPrimaryButton(
                    text = "ادامه",
                    onClick = { currentStep += 1 },
                    testTag = "create_next_step_button",
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = if (currentStep == 0) "پیشنهاد می‌خوام" else "بازگشت",
                    height = 52.dp,
                    onClick = {
                        if (currentStep == 0) {
                            findingMethod = "پیشنهاد بگیر"
                            currentStep = 1
                        } else {
                            currentStep -= 1
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                TaskyarPrimaryButton(
                    text = if (isBusy) "در حال ثبت..." else "تأیید و انتشار کار",
                    isLoading = isBusy,
                    testTag = "create_submit_button",
                    onClick = {
                        val rec = buildRecord()
                        val branches = if (selectedTemplate == TaskTemplateKey.STOCK_CHECK) {
                            listOf(
                                Triple("شعبه مرکزی", "مجری ۱", 120_000),
                                Triple("شعبه غرب", "مجری ۲", 120_000),
                                Triple("شعبه شرق", "مجری ۳", 120_000)
                            )
                        } else emptyList()
                        onSubmitTask(rec, branches)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "پیش‌نمایش توافق‌نامه",
                    height = 52.dp,
                    onClick = { showPreviewDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        }
    }

    if (showPreviewDialog) {
        val preview = buildRecord()
        TaskyarDialog(
            title = "توافق، نسخهٔ ۱",
            onDismiss = { showPreviewDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بستن پیش‌نمایش",
                    onClick = { showPreviewDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            WorkiKvCard(
                elevated = false,
                containerColor = c.iconTileBg,
                rows = listOf(
                    "خروجی" to preview.title,
                    "تحویل" to preview.deadlineText,
                    "اجرت" to settings.formatMoney(preview.grossFeeToman),
                    "دریافتی مجری" to settings.formatMoney(preview.executorNetToman)
                )
            )
            Text(
                text = preview.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
