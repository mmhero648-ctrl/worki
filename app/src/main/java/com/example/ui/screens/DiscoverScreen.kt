package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.sp
import com.example.data.ExecutionMode
import com.example.data.MarketplaceOpportunity
import com.example.data.ReferenceOpportunities
import com.example.ui.components.ContextualHintStrip
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HelpInfoButton
import com.example.ui.components.HourlyOpportunityTimelineCanvas
import com.example.ui.components.StatusPill
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.TransparentEconomicsCard
import com.example.ui.components.workiCardBorder
import com.example.ui.components.workiSoftShadow
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

private enum class DiscoverSort(val labelFa: String) {
    HOURLY("بالاترین ساعتی"),
    DEADLINE("نزدیک‌ترین مهلت"),
    SHORTEST("کمترین زمان")
}

@Composable
fun DiscoverScreen(
    minHourlyPreference: Long,
    untilHour: Int,
    selectedMode: ExecutionMode?,
    minNetToman: Int,
    onUntilHourChange: (Int) -> Unit,
    onModeChange: (ExecutionMode?) -> Unit,
    onMinNetChange: (Int) -> Unit,
    onSwitchToEmployee: () -> Unit = {},
    onAcceptOpportunity: (MarketplaceOpportunity) -> Unit,
    onAskQuestion: (MarketplaceOpportunity, String) -> Unit,
    onSkipWithReason: (MarketplaceOpportunity, String) -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val c = TaskyarTheme.colors
    val activeRole = LocalAccountRole.current
    val settings = LocalAppSettings.current
    var skipTarget by remember { mutableStateOf<MarketplaceOpportunity?>(null) }
    var questionTarget by remember { mutableStateOf<MarketplaceOpportunity?>(null) }
    var questionText by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(DiscoverSort.HOURLY) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val activeFilterCount = remember(untilHour, minNetToman, sortMode) {
        var count = 0
        if (untilHour < 23) count++
        if (minNetToman > 0) count++
        if (sortMode != DiscoverSort.HOURLY) count++
        count
    }

    val filtered = remember(untilHour, selectedMode, minNetToman, sortMode) {
        val base = ReferenceOpportunities.filter { opp ->
            opp.deadlineHour <= untilHour &&
                (selectedMode == null || opp.mode == selectedMode) &&
                opp.netReceiveToman >= minNetToman
        }
        when (sortMode) {
            DiscoverSort.HOURLY -> base.sortedByDescending { it.netHourlyToman }
            DiscoverSort.DEADLINE -> base.sortedBy { it.deadlineHour }
            DiscoverSort.SHORTEST -> base.sortedBy { it.estimatedMinutes }
        }
    }

    val matchingFloorCount = remember(filtered, minHourlyPreference) {
        filtered.count { it.netHourlyToman >= minHourlyPreference }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = TaskyarSpace.lg,
            end = TaskyarSpace.lg,
            top = 4.dp,
            bottom = TaskyarSpace.dockClearance
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Summary + Pill Filters (clean PDF style — no duplicate flat masthead bar) ──
        item(key = "masthead", contentType = "header") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${settings.toDisplayDigits(filtered.size.toString())} فرصت · ${settings.toDisplayDigits(matchingFloorCount.toString())} هم‌تراز تا ${settings.toDisplayDigits(untilHour.toString())}:۰۰",
                        style = MaterialTheme.typography.bodySmall.tabularNums(),
                        color = c.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                    HelpInfoButton(
                        dialogTitle = "کف ساعتی و خالص دریافتی",
                        dialogSubtitle = "شفافیت واقعی پیش از پذیرش",
                        body = "اعداد روی کارت‌های کشف کار فقط دستمزد خام نیستند؛ کارمزد ۱۲٪ و مخارج شخصی پیش از تصمیم کسر می‌شوند.",
                        bullets = listOf(
                            "اگر خالص ساعتی از کف درآمد پروفایل شما بالاتر باشد، کارت با نشان هم‌تراز مشخص می‌شود.",
                            "فایل‌ها و نشانی‌های خصوصی تنها پس از توافق دوطرفه باز می‌شوند.",
                            "در تنظیمات می‌توانید نمایش خودکار جدول اقتصاد را روشن کنید."
                        ),
                        onOpenFullGuide = onOpenHelp,
                        testTag = "discover_help_button"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskyarFilterPill(
                        label = if (activeFilterCount > 0) "فیلترها (${settings.toDisplayDigits(activeFilterCount.toString())})" else "فیلترها",
                        leadingIcon = Icons.Rounded.Tune,
                        selected = activeFilterCount > 0,
                        selectedBg = c.accentSolid,
                        selectedFg = Color.White,
                        onClick = { showFilterDialog = true },
                        testTag = "discover_open_filters_button"
                    )
                    TaskyarFilterPill(
                        label = "همه",
                        selected = selectedMode == null,
                        onClick = { onModeChange(null) },
                        testTag = "discover_mode_all"
                    )
                    ExecutionMode.entries.forEach { mode ->
                        TaskyarFilterPill(
                            label = mode.labelFa,
                            selected = selectedMode == mode,
                            onClick = { onModeChange(mode) },
                            testTag = "discover_mode_${mode.name.lowercase()}"
                        )
                    }
                }
            }
        }

        if (activeRole == AccountRole.EMPLOYER) {
            item(key = "employer_hint", contentType = "banner") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TaskyarRadius.xl))
                        .background(c.iconTileBg)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "حساب شما در حالت کارفرما است. برای پذیرش کار به حالت مجری جابه‌جا شوید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TaskyarSecondaryButton(
                        text = "حالت مجری",
                        onClick = onSwitchToEmployee,
                        testTag = "discover_switch_employee"
                    )
                }
            }
        }

        // ── Interactive Draggable Hour-Payout Matrix ──
        item(key = "hourly_timeline", contentType = "timeline") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HourlyOpportunityTimelineCanvas(
                    opportunities = ReferenceOpportunities,
                    untilHour = untilHour,
                    minHourlyPreference = minHourlyPreference,
                    onUntilHourChange = onUntilHourChange
                )

                ContextualHintStrip(
                    title = "سهمیهٔ تازه‌وارد و کشف عادلانه",
                    body = "۱ از ۵ جایگاه نمایش به تازه‌واردهای واجد شرایط اختصاص دارد. فایل‌های خصوصی فقط پس از توافق دوطرفه باز می‌شوند.",
                    dismissible = true,
                    actionLabel = "بیشتر در راهنما",
                    onActionClick = onOpenHelp
                )
            }
        }

        // ── Open Market Feed Rows (borderless editorial ledger on surface) ──
        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.SearchOff,
                    title = "کاری با این فیلتر یافت نشد",
                    body = "ساعت آزاد را دیرتر بگذارید یا کف دریافتی را کمتر کنید تا فرصت‌های بیشتری نمایش داده شوند.",
                    action = {
                        TaskyarSecondaryButton(
                            text = "پاک کردن فیلترها",
                            onClick = {
                                onUntilHourChange(23)
                                onModeChange(null)
                                onMinNetChange(0)
                                sortMode = DiscoverSort.HOURLY
                            }
                        )
                    }
                )
            }
        } else {
            item(key = "feed_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "فرصت‌های مناسب",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.plumHeadline
                    )
                    Text(
                        text = sortMode.labelFa,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textMuted
                    )
                }
            }

            items(
                count = filtered.size,
                key = { idx -> filtered[idx].key },
                contentType = { "opportunity_row" }
            ) { index ->
                val opp = filtered[index]
                OpenOpportunityRow(
                    opp = opp,
                    meetsHourlyFloor = opp.netHourlyToman >= minHourlyPreference,
                    autoExpandEconomics = settings.autoExpandEconomics,
                    onAccept = { onAcceptOpportunity(opp) },
                    onAsk = {
                        questionTarget = opp
                        questionText = ""
                    },
                    onSkip = { skipTarget = opp }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // ── Advanced Filter Sheet Dialog ──
    if (showFilterDialog) {
        TaskyarDialog(
            title = "فیلتر و مرتب‌سازی فرصت‌ها",
            subtitle = "زمان آزاد، کف دریافتی خالص و ترتیب نمایش",
            icon = Icons.Rounded.Tune,
            onDismiss = { showFilterDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "مشاهدهٔ ${settings.toDisplayDigits(filtered.size.toString())} مورد",
                    onClick = { showFilterDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "بازنشانی فیلترها",
                    onClick = {
                        onUntilHourChange(23)
                        onModeChange(null)
                        onMinNetChange(0)
                        sortMode = DiscoverSort.HOURLY
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تا چه ساعتی وقت داری؟", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "تا ساعت ${settings.toDisplayDigits(untilHour.toString())}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
                    color = c.accentFg
                )
            }

            Slider(
                value = untilHour.toFloat(),
                onValueChange = { onUntilHourChange(it.toInt()) },
                valueRange = 16f..23f,
                steps = 6,
                colors = SliderDefaults.colors(
                    thumbColor = c.accentSolid,
                    activeTrackColor = c.accentSolid,
                    inactiveTrackColor = c.surfaceMuted
                ),
                modifier = Modifier.testTag("discover_hour_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(18, 20, 22, 23).forEach { hr ->
                    TaskyarFilterPill(
                        label = "تا ${settings.toDisplayDigits(hr.toString())}",
                        selected = untilHour == hr,
                        onClick = { onUntilHourChange(hr) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            TaskyarDivider()

            Text("کف دریافتی خالص", style = MaterialTheme.typography.titleSmall)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(0 to "همه", 250_000 to "۲۵۰+ هزار", 300_000 to "۳۰۰+ هزار", 450_000 to "۴۵۰+ هزار").forEach { (value, label) ->
                    TaskyarFilterPill(
                        label = label,
                        selected = minNetToman == value,
                        onClick = { onMinNetChange(value) },
                        testTag = "discover_min_net_$value"
                    )
                }
            }

            TaskyarDivider()

            Text("مرتب‌سازی", style = MaterialTheme.typography.titleSmall)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                DiscoverSort.entries.forEach { s ->
                    TaskyarFilterPill(
                        label = s.labelFa,
                        selected = sortMode == s,
                        onClick = { sortMode = s }
                    )
                }
            }
        }
    }

    // ── Skip Reason Dialog ──
    skipTarget?.let { target ->
        TaskyarDialog(
            title = "چرا این کار مناسب نبود؟",
            subtitle = "انتخاب دلیل اختیاری است و پیشنهادهای بعدی را دقیق‌تر می‌کند.",
            icon = Icons.Rounded.Block,
            accentColor = c.copperFg,
            onDismiss = { skipTarget = null },
            actions = {
                TaskyarSecondaryButton(
                    text = "بستن",
                    onClick = { skipTarget = null },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            listOf("اجرت کم", "شرح مبهم", "مسیر", "زمان").forEach { reason ->
                TaskyarSecondaryButton(
                    text = reason,
                    onClick = {
                        onSkipWithReason(target, reason)
                        skipTarget = null
                    },
                    testTag = "skip_reason_$reason",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // ── Clarifying Question Dialog ──
    questionTarget?.let { target ->
        TaskyarDialog(
            title = "سؤال شفاف‌سازی",
            subtitle = "برای «${target.title}» چه ابهامی پیش از پذیرش باقی است؟",
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            accentColor = c.accentFg,
            onDismiss = { questionTarget = null },
            actions = {
                TaskyarPrimaryButton(
                    text = "ارسال سؤال",
                    onClick = {
                        onAskQuestion(target, questionText.ifBlank { "درخواست جزئیات بیشتر دربارهٔ ورودی‌ها" })
                        questionTarget = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "انصراف",
                    onClick = { questionTarget = null },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            TaskyarTextField(
                value = questionText,
                onValueChange = { questionText = it },
                placeholder = "مثلاً: آیا فایل نمونه قبل از شروع ارسال می‌شود؟",
                singleLine = false,
                minLines = 3
            )
        }
    }
}

@Composable
private fun OpenOpportunityRow(
    opp: MarketplaceOpportunity,
    meetsHourlyFloor: Boolean,
    autoExpandEconomics: Boolean,
    onAccept: () -> Unit,
    onAsk: () -> Unit,
    onSkip: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current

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
            // Exact PDF pp. 3 & 21 header: Title & subtitle on start (right), big tabular plum "۳۰۸" on end (left)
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
                        text = opp.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${opp.mode.labelFa}، حدود ${settings.toDisplayDigits(opp.estimatedMinutes.toString())} دقیقه، ${opp.deadlineLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = settings.toDisplayDigits((opp.netReceiveToman / 1000).toString()),
                        style = MaterialTheme.typography.displayLarge.tabularNums().copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = c.plumHeadline,
                        maxLines = 1
                    )
                    Text(
                        text = "هزار به تو",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Breakdown line + evidence
            Text(
                text = "دستمزد ${settings.toDisplayDigits((opp.grossFeeToman / 1000).toString())}، کارمزد ${settings.toDisplayDigits(((opp.grossFeeToman * opp.commissionPercent) / 100_000).toString())}. ${opp.requesterEvidence}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (meetsHourlyFloor || opp.isNewcomerSlot) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (meetsHourlyFloor) {
                        StatusPill(
                            label = "هم‌تراز با کف شما",
                            containerColor = c.iconTileBg,
                            contentColor = c.plumHeadline,
                            showDot = true
                        )
                    }
                    if (opp.isNewcomerSlot) {
                        StatusPill(
                            label = "تازه‌وارد",
                            containerColor = c.surfaceMuted,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Collapsible transparent economics breakdown
            TransparentEconomicsCard(
                grossFeeToman = opp.grossFeeToman,
                commissionPercent = opp.commissionPercent,
                passThroughExpenseToman = opp.passThroughExpenseToman,
                personalExpenseToman = opp.personalExpenseToman,
                estimatedMinutes = opp.estimatedMinutes,
                collapsible = true,
                initiallyExpanded = autoExpandEconomics
            )

            // Exact PDF pp. 3 & 21 action row: "پیشنهاد می‌دم" (plum) -> "سؤال دارم" (blush) -> "رد" (text)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaskyarPrimaryButton(
                    text = "پیشنهاد می‌دم",
                    onClick = onAccept,
                    height = 48.dp,
                    testTag = "opp_accept_${opp.key}",
                    modifier = Modifier.weight(1.35f)
                )
                TaskyarSecondaryButton(
                    text = "سؤال دارم",
                    onClick = onAsk,
                    height = 48.dp,
                    testTag = "opp_ask_${opp.key}",
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "رد",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = c.textMuted,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(TaskyarRadius.pill))
                        .clickable(onClick = onSkip)
                        .testTag("opp_skip_${opp.key}")
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                )
            }
        }
    }
}
