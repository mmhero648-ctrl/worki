package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DisputeRecord
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.ProposalFeedback
import com.example.data.TaskRecord
import com.example.ui.DataState
import com.example.ui.components.DonutSlice
import com.example.ui.components.EconomicsDonutChart
import com.example.ui.components.RadialGaugeTile
import com.example.ui.components.StatusPill
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarTextField
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarNavy
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

/**
 * Analytics Console: open full-bleed Unit Economics Studio, Pilot Decision Scorecard,
 * vertical Feedback Activity Timeline & priority Disputes Queue.
 */
@Composable
fun InsightsAnalyticsFeed(
    tasksState: DataState<List<TaskRecord>>,
    disputesState: DataState<List<DisputeRecord>>,
    feedbackList: List<ProposalFeedback>
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val tasks = remember(tasksState) { (tasksState as? DataState.Success)?.data ?: emptyList() }
    val disputes = remember(disputesState) { (disputesState as? DataState.Success)?.data ?: emptyList() }

    val stats = remember(tasks) {
        val total = tasks.size
        val committed = tasks.count { it.executionEnum.stepIndex >= ExecutionStatus.READY_TO_START.stepIndex }
        val closed = tasks.count { it.paymentEnum == PaymentStatus.CONFIRMED && !it.hasOpenDispute }
        val allocRate = if (total > 0) (committed * 100) / total else 0
        val fulfillRate = if (committed > 0) (closed * 100) / committed else 0
        val online = tasks.count { it.modeEnum == ExecutionMode.ONLINE }
        val inPerson = tasks.count { it.modeEnum == ExecutionMode.IN_PERSON }
        val hybrid = tasks.count { it.modeEnum == ExecutionMode.HYBRID }
        PilotMetricsSnapshot(total, committed, closed, allocRate, fulfillRate, online, inPerson, hybrid)
    }
    val modeTotal = (stats.onlineCount + stats.inPersonCount + stats.hybridCount).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = TaskyarSpace.dockClearance)
    ) {
        // ── 1. Open Full-Bleed Unit Economics Studio ──
        item(key = "economics_calculator", contentType = "calculator") {
            UnitEconomicsConsole()
        }

        // ── 2. Pilot Decision Scorecard ──
        item(key = "pilot_scorecard", contentType = "scorecard") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TaskyarSpace.lg, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = c.copperFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("تابلوی تصمیم پایلوت ۶ هفته‌ای", style = MaterialTheme.typography.titleMedium)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RadialGaugeTile(
                        title = "نرخ واگذاری",
                        targetLabel = "هدف ≥ ${settings.toDisplayDigits("70")}٪",
                        percent = stats.allocationRate,
                        rawLabel = "${settings.toDisplayDigits(stats.committedCount.toString())} از ${settings.toDisplayDigits(stats.totalRequests.toString())}",
                        accentColor = c.successSolid,
                        accentBg = c.successBg,
                        modifier = Modifier.weight(1f)
                    )
                    RadialGaugeTile(
                        title = "تسویهٔ موفق",
                        targetLabel = "هدف ≥ ${settings.toDisplayDigits("80")}٪",
                        percent = stats.fulfillmentRate,
                        rawLabel = "${settings.toDisplayDigits(stats.successfulClosed.toString())} از ${settings.toDisplayDigits(stats.committedCount.toString())}",
                        accentColor = c.infoSolid,
                        accentBg = c.infoBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TaskyarRadius.md))
                        .background(c.surfaceMuted.copy(alpha = 0.7f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "ترکیب پرونده‌ها بر اساس مسیر",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(TaskyarRadius.pill))
                            .background(c.divider),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (stats.onlineCount > 0) {
                            Box(
                                Modifier
                                    .weight(stats.onlineCount.toFloat() / modeTotal)
                                    .height(6.dp)
                                    .background(c.successSolid)
                            )
                        }
                        if (stats.inPersonCount > 0) {
                            Box(
                                Modifier
                                    .weight(stats.inPersonCount.toFloat() / modeTotal)
                                    .height(6.dp)
                                    .background(c.copperSolid)
                            )
                        }
                        if (stats.hybridCount > 0) {
                            Box(
                                Modifier
                                    .weight(stats.hybridCount.toFloat() / modeTotal)
                                    .height(6.dp)
                                    .background(c.infoSolid)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InlineModeMetric("آنلاین", stats.onlineCount, c.successSolid, Modifier.weight(1f))
                        InlineModeMetric("حضوری", stats.inPersonCount, c.copperSolid, Modifier.weight(1f))
                        InlineModeMetric("ترکیبی", stats.hybridCount, c.infoSolid, Modifier.weight(1f))
                    }
                }
            }
            TaskyarDivider()
        }

        // ── 3. Vertical Feedback Activity Timeline ──
        if (feedbackList.isNotEmpty()) {
            item(key = "feedback_log", contentType = "feedback") {
                val recentFeedback = remember(feedbackList) { feedbackList.take(5) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "تاریخچهٔ پیشنهادها و بازخوردها (${settings.toDisplayDigits(feedbackList.size.toString())})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    recentFeedback.forEachIndexed { idx, fb ->
                        val (fg, lbl) = when (fb.actionType) {
                            "PROPOSED" -> Pair(c.successFg, "پیشنهاد")
                            "QUESTION" -> Pair(c.infoFg, "سؤال")
                            else -> Pair(c.copperFg, "رد شده")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(fg)
                                )
                                if (idx < recentFeedback.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(38.dp)
                                            .background(c.divider)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (idx < recentFeedback.lastIndex) 10.dp else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        fb.taskTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (fb.note.isNotBlank()) "${fb.reason} — ${fb.note}" else fb.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 2
                                    )
                                }
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = fg
                                )
                            }
                        }
                    }
                }
                TaskyarDivider()
            }
        }

        // ── 4. Priority Disputes Queue (open danger-ruled rows) ──
        if (disputes.isNotEmpty()) {
            item(key = "disputes_header", contentType = "disputes_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 18.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = c.dangerFg, modifier = Modifier.size(18.dp))
                    Text(
                        "صف اختلاف و ایمنی (${settings.toDisplayDigits(disputes.size.toString())})",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.dangerFg
                    )
                }
                TaskyarDivider()
            }
            items(
                count = disputes.size,
                key = { idx -> disputes[idx].id },
                contentType = { "dispute_row" }
            ) { idx ->
                val d = disputes[idx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.dangerBg.copy(alpha = 0.25f))
                        .padding(end = TaskyarSpace.lg, top = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(42.dp)
                            .background(c.dangerSolid)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            d.taskTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            d.scenarioEnum.labelFa,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.dangerFg
                        )
                        if (d.aiNeutralSummary.isNotBlank()) {
                            Text(
                                d.aiNeutralSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                TaskyarDivider()
            }
        }

        item(key = "insights_spacer", contentType = "spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

private data class PilotMetricsSnapshot(
    val totalRequests: Int,
    val committedCount: Int,
    val successfulClosed: Int,
    val allocationRate: Int,
    val fulfillmentRate: Int,
    val onlineCount: Int,
    val inPersonCount: Int,
    val hybridCount: Int
)

/**
 * Isolated stateful console so slider drags recompose only this section.
 */
@Composable
private fun UnitEconomicsConsole() {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current

    var calcFeeText by remember { mutableStateOf("350000") }
    var calcCommissionPct by remember { mutableFloatStateOf(12f) }
    var calcSupportMinutes by remember { mutableFloatStateOf(8f) }
    var calcAcquisitionText by remember { mutableStateOf("12000") }
    var calcPaymentCostText by remember { mutableStateOf("4000") }
    var calcReserveText by remember { mutableStateOf("3000") }

    val fee = calcFeeText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val commission = ((fee * calcCommissionPct) / 100f).toInt()
    val supportCost = calcSupportMinutes.toInt() * 1_000
    val acquisition = calcAcquisitionText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val payCost = calcPaymentCostText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val reserve = calcReserveText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val totalCosts = supportCost + acquisition + payCost + reserve
    val margin = commission - totalCosts
    val breakEvenFee = if (calcCommissionPct > 0f) ((totalCosts * 100f) / calcCommissionPct).toInt() else 0

    val slices = remember(margin, supportCost, acquisition, payCost, reserve, c.isDark) {
        val lastColor = if (c.isDark) Color(0xFF6B8CB5) else TaskyarNavy
        if (margin >= 0) {
            listOf(
                DonutSlice("ماندهٔ خالص", margin.toFloat(), c.successSolid),
                DonutSlice("پشتیبانی", supportCost.toFloat(), c.warningSolid),
                DonutSlice("جذب مشتری", acquisition.toFloat(), c.infoSolid),
                DonutSlice("پرداخت و جبران", (payCost + reserve).toFloat(), lastColor)
            )
        } else {
            listOf(
                DonutSlice("کسری / زیان", (-margin).toFloat(), c.dangerSolid),
                DonutSlice("پشتیبانی", supportCost.toFloat(), c.warningSolid),
                DonutSlice("جذب مشتری", acquisition.toFloat(), c.infoSolid),
                DonutSlice("پرداخت و جبران", (payCost + reserve).toFloat(), lastColor)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bold KPI Masthead
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = c.copperFg,
                            modifier = Modifier.size(17.dp)
                        )
                        Text("اقتصاد هر سفارش", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = settings.formatMoney(margin, forceFull = true),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold).tabularNums(),
                        color = if (margin >= 0) c.successFg else c.dangerFg
                    )
                    Text(
                        text = "نقطهٔ سربه‌سر: ${settings.formatMoney(breakEvenFee, forceFull = true)}",
                        style = MaterialTheme.typography.bodySmall.tabularNums(),
                        color = c.textMuted
                    )
                }
                StatusPill(
                    label = if (margin >= 0) "سودآور" else "زیانده",
                    containerColor = if (margin >= 0) c.successBg else c.dangerBg,
                    contentColor = if (margin >= 0) c.successFg else c.dangerFg,
                    showDot = true
                )
            }

            EconomicsDonutChart(
                slices = slices,
                centerTitle = if (margin >= 0) "ماندهٔ خالص" else "کسری سفارش",
                centerValue = settings.formatMoney(margin),
                isDeficit = margin < 0
            )

            TaskyarDivider()

            // Sliders with pill readouts
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "نرخ کارمزد پلتفرم",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "${settings.toDisplayDigits(calcCommissionPct.toInt().toString())}٪  •  ${settings.formatMoney(commission)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                        color = c.successFg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.xs))
                            .background(c.successBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Slider(
                    value = calcCommissionPct,
                    onValueChange = { calcCommissionPct = it },
                    valueRange = 5f..25f,
                    colors = SliderDefaults.colors(
                        thumbColor = c.successSolid,
                        activeTrackColor = c.successSolid,
                        inactiveTrackColor = c.surfaceMuted
                    )
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "زمان پشتیبانی (هزار ت/دقیقه)",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = "${settings.toDisplayDigits(calcSupportMinutes.toInt().toString())} د  •  ${settings.formatMoney(supportCost)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                        color = c.warningFg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.xs))
                            .background(c.warningBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Slider(
                    value = calcSupportMinutes,
                    onValueChange = { calcSupportMinutes = it },
                    valueRange = 0f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = c.warningSolid,
                        activeTrackColor = c.warningSolid,
                        inactiveTrackColor = c.surfaceMuted
                    )
                )
            }

            // 2×2 Compact Input Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskyarTextField(
                    value = calcFeeText,
                    onValueChange = { calcFeeText = it.filter(Char::isDigit) },
                    label = "اجرت سفارش (ت)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                TaskyarTextField(
                    value = calcAcquisitionText,
                    onValueChange = { calcAcquisitionText = it.filter(Char::isDigit) },
                    label = "جذب (ت)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskyarTextField(
                    value = calcPaymentCostText,
                    onValueChange = { calcPaymentCostText = it.filter(Char::isDigit) },
                    label = "هزینهٔ پرداخت",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                TaskyarTextField(
                    value = calcReserveText,
                    onValueChange = { calcReserveText = it.filter(Char::isDigit) },
                    label = "ذخیرهٔ جبران",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            TaskyarCalloutCard(
                title = "حاشیهٔ واقعی: ${settings.formatMoney(margin, forceFull = true)}",
                body = if (margin >= 0) "این سفارش پس از کسر هزینهٔ پشتیبانی، پرداخت، جبران و جذب سودآور است."
                else "هشدار: تماس اضافه یا کارمزد پایین باعث زیان شده است. بسته‌بندی کارهای ریز را بررسی کنید.",
                isWarning = margin < 0,
                isDanger = margin < -10_000
            )
        }
        TaskyarDivider()
    }
}

@Composable
private fun InlineModeMetric(
    label: String,
    count: Int,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val c = TaskyarTheme.colors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(TaskyarRadius.pill))
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$label ${settings.toDisplayDigits(count.toString())}",
            style = MaterialTheme.typography.labelMedium.tabularNums(),
            color = c.textMuted,
            maxLines = 1
        )
    }
}
