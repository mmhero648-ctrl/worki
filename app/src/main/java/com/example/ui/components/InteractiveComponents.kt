package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.ExecutionStatus
import com.example.data.MarketplaceOpportunity
import com.example.data.PaymentStatus
import com.example.ui.state.AccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums
import kotlin.math.roundToInt

/**
 * Smoothly animated integer money readout that snaps instantly when reduceMotion is active.
 */
@Composable
fun AnimatedMoneyCounter(
    amount: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    forceFull: Boolean = false
) {
    val settings = LocalAppSettings.current
    val animated by animateIntAsState(
        targetValue = amount,
        animationSpec = if (settings.reduceMotion) tween(1) else tween(420, easing = FastOutSlowInEasing),
        label = "animated_money"
    )
    Text(
        text = settings.formatMoney(animated, forceFull = forceFull),
        style = style.tabularNums(),
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Employer-specific interactive 4-stage pipeline canvas displaying REAL task counts.
 * Tapping any stage filters the workspace list below with subtle haptic feedback.
 */
enum class EmployerPipelineStage(val labelFa: String, val helperFa: String) {
    OPEN("انتشار", "منتظر پیشنهاد"),
    ACTIVE("در حال اجرا", "فعال و در جریان"),
    REVIEW("تحویل و بررسی", "نیازمند اقدام شما"),
    SETTLED("تسویه‌شده", "پرداخت تأییدشده")
}

@Composable
fun EmployerPipelineCanvas(
    stageCounts: Map<EmployerPipelineStage, Int>,
    selectedStage: EmployerPipelineStage?,
    onSelectStage: (EmployerPipelineStage?) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val haptics = LocalHapticFeedback.current
    val stages = EmployerPipelineStage.entries
    val maxCount = (stageCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "خط جریان سفارش‌های کارفرما",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedStage?.let { "فیلتر فعال: ${it.labelFa} (${it.helperFa})" }
                            ?: "برای فیلتر پرونده‌ها روی هر مرحله بزنید",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selectedStage != null) c.copperFg else c.textMuted
                    )
                }
                if (selectedStage != null) {
                    Text(
                        text = "نمایش همه",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.copperFg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.xs))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectStage(null)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Proportional animated bar strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                stages.forEach { stage ->
                    val count = stageCounts[stage] ?: 0
                    val isSelected = selectedStage == stage
                    val isReview = stage == EmployerPipelineStage.REVIEW && count > 0
                    val fillFraction = (count.toFloat() / maxCount.toFloat()).coerceIn(if (count > 0) 0.22f else 0.08f, 1f)
                    val animatedHeight by animateFloatAsState(
                        targetValue = fillFraction,
                        animationSpec = if (settings.reduceMotion) tween(1) else spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "pipeline_bar_${stage.name}"
                    )
                    val barColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> c.copperSolid
                            isReview -> c.warningSolid
                            count > 0 -> c.accentSolid.copy(alpha = 0.72f)
                            else -> c.divider
                        },
                        animationSpec = tween(if (settings.reduceMotion) 1 else 220),
                        label = "pipeline_color_${stage.name}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 78.dp)
                            .clip(RoundedCornerShape(TaskyarRadius.sm))
                            .background(if (isSelected) c.copperBg.copy(alpha = 0.55f) else Color.Transparent)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectStage(if (isSelected) null else stage)
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("employer_pipeline_${stage.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = settings.toDisplayDigits(count.toString()),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                isSelected -> c.copperFg
                                isReview -> c.warningFg
                                count > 0 -> MaterialTheme.colorScheme.onSurface
                                else -> c.textMuted
                            }
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(26.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(TaskyarRadius.xs))
                                    .background(c.surfaceMuted)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((26f * animatedHeight).dp)
                                    .clip(RoundedCornerShape(TaskyarRadius.xs))
                                    .background(barColor)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stage.labelFa,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) c.copperFg else c.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Employee-specific interactive workday capacity & earnings arc dial backed by REAL profile data.
 */
@Composable
fun EmployeeShiftDialCard(
    availableUntilHour: Int,
    activeTasksCount: Int,
    netInFlightToman: Int,
    minHourlyToman: Long,
    onAdjustUntilClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val daySpan = ((availableUntilHour - 9).coerceIn(1, 14) / 14f)
    val animatedSweep by animateFloatAsState(
        targetValue = 230f * daySpan,
        animationSpec = if (settings.reduceMotion) tween(1) else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
        label = "shift_arc_sweep"
    )
    val trackColor = c.divider
    val arcColor = c.accentSolid
    val activeDotColor = c.successSolid

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAdjustUntilClick),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .semantics {
                        contentDescription = "پنجرهٔ کاری امروز تا ساعت $availableUntilHour"
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(76.dp)) {
                    val stroke = 7.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = trackColor,
                        startAngle = 155f,
                        sweepAngle = 230f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (activeTasksCount > 0) activeDotColor else arcColor,
                        startAngle = 155f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = settings.toDisplayDigits(availableUntilHour.toString()),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "تا ساعت",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = c.accentFg,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "پنجرهٔ کاری فعال مجری",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "کف ساعتی: ${settings.formatMoney(minHourlyToman)} · ${settings.toDisplayDigits(activeTasksCount.toString())} کار فعال",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "درآمد خالص باز: ${settings.formatMoney(netInFlightToman)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.successFg
                )
            }
        }
    }
}

/**
 * Interactive Hour-Payout Matrix Canvas for DiscoverScreen.
 * Users can tap or drag horizontally across hours 16..23 to filter opportunities directly on the visual chart.
 */
@Composable
fun HourlyOpportunityTimelineCanvas(
    opportunities: List<MarketplaceOpportunity>,
    untilHour: Int,
    minHourlyPreference: Long,
    onUntilHourChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val haptics = LocalHapticFeedback.current
    val layoutDir = LocalLayoutDirection.current
    val hours = remember { (16..23).toList() }
    val maxHourly = remember(opportunities) {
        (opportunities.maxOfOrNull { it.netHourlyToman } ?: 250_000).coerceAtLeast(100_000)
    }

    val barData = remember(opportunities, hours) {
        hours.map { hr ->
            val matching = opportunities.filter { it.deadlineHour == hr }
            val bestHourly = matching.maxOfOrNull { it.netHourlyToman } ?: 0
            Triple(hr, matching.size, bestHourly)
        }
    }

    val eligibleCount = remember(opportunities, untilHour) {
        opportunities.count { it.deadlineHour <= untilHour }
    }

    val updateHourFromX: (Float, Float) -> Unit = { x, width ->
        if (width > 0f) {
            val rawFraction = (x / width).coerceIn(0f, 1f)
            val orderedFraction = if (layoutDir == LayoutDirection.Rtl) 1f - rawFraction else rawFraction
            val idx = (orderedFraction * (hours.size - 1)).roundToInt().coerceIn(0, hours.lastIndex)
            val nextHr = hours[idx]
            if (nextHr != untilHour) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onUntilHourChange(nextHr)
            }
        }
    }

    val successColor = c.successSolid
    val activeAccent = c.accentSolid
    val mutedBar = c.divider
    val cutoffLine = c.accentFg

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "جدول زندهٔ زمان و دستمزد ساعتی",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "بکشید یا لمس کنید تا فرصت‌ها تا ساعت ${settings.toDisplayDigits(untilHour.toString())} فیلتر شوند (${settings.toDisplayDigits(eligibleCount.toString())} مورد)",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
                StatusPill(
                    label = "تا ${settings.toDisplayDigits(untilHour.toString())}:۰۰",
                    containerColor = c.accentBg,
                    contentColor = c.accentFg
                )
            }

            // Interactive Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .pointerInput(layoutDir, untilHour) {
                        detectTapGestures { offset ->
                            updateHourFromX(offset.x, size.width.toFloat())
                        }
                    }
                    .pointerInput(layoutDir, untilHour) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            updateHourFromX(change.position.x, size.width.toFloat())
                        }
                    }
                    .testTag("discover_timeline_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(64.dp).align(Alignment.TopCenter)) {
                    val slotCount = barData.size
                    val slotW = size.width / slotCount
                    val barW = (slotW * 0.56f).coerceAtMost(28.dp.toPx())
                    val maxBarH = size.height - 10.dp.toPx()

                    // Baseline hairline
                    drawLine(
                        color = mutedBar,
                        start = Offset(0f, size.height - 2.dp.toPx()),
                        end = Offset(size.width, size.height - 2.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )

                    barData.forEachIndexed { idx, (hr, count, bestHourly) ->
                        val visualIdx = if (layoutDir == LayoutDirection.Rtl) (slotCount - 1 - idx) else idx
                        val centerX = visualIdx * slotW + slotW / 2f
                        val inRange = hr <= untilHour
                        val meetsFloor = bestHourly >= minHourlyPreference
                        val heightRatio = if (count > 0) (bestHourly.toFloat() / maxHourly.toFloat()).coerceIn(0.28f, 1f) else 0.10f
                        val h = maxBarH * heightRatio
                        val barColor = when {
                            !inRange -> mutedBar.copy(alpha = 0.55f)
                            count == 0 -> mutedBar
                            meetsFloor -> successColor
                            else -> activeAccent
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(centerX - barW / 2f, size.height - h - 2.dp.toPx()),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )

                        if (hr == untilHour) {
                            drawLine(
                                color = cutoffLine,
                                start = Offset(centerX, 0f),
                                end = Offset(centerX, size.height),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Hour labels row (aligned with visual slots)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    hours.forEach { hr ->
                        val selected = hr == untilHour
                        val inRange = hr <= untilHour
                        Text(
                            text = settings.toDisplayDigits(hr.toString()),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = when {
                                selected -> c.accentFg
                                inRange -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> c.textMuted.copy(alpha = 0.6f)
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUntilHourChange(hr)
                                }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive tappable 7-stage execution timeline for TaskDetailScreen.
 * Tapping any node reveals a clear contextual explanation of that stage, status, and owner.
 */
@Composable
fun InteractiveWorkflowTimeline(
    currentStatus: ExecutionStatus,
    paymentStatus: PaymentStatus,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val haptics = LocalHapticFeedback.current
    var inspectedIndex by remember(currentStatus) { mutableIntStateOf(currentStatus.stepIndex) }

    val stages = remember {
        listOf(
            Triple(ExecutionStatus.DRAFT, "ثبت", "توافق اولیه ثبت شده و هنوز منتشر نشده است."),
            Triple(ExecutionStatus.PUBLISHED, "انتشار", "کارفرما منتظر دریافت پیشنهاد و مقایسهٔ شرایط است."),
            Triple(ExecutionStatus.READY_TO_START, "آماده", "توافق دوطرفه برقرار است؛ جزئیات خصوصی باز می‌شوند."),
            Triple(ExecutionStatus.IN_PROGRESS, "اجرا", "مجری در حال انجام تعهدات طبق نسخهٔ فعال است."),
            Triple(ExecutionStatus.DELIVERY_REVIEW, "تحویل", "تحویل ثبت شده و در انتظار بررسی مستقل کارفرماست."),
            Triple(ExecutionStatus.ACCEPTED, "پذیرش", "کیفیت پذیرفته شده؛ نوبت تسویهٔ مستقل وجه است."),
            Triple(ExecutionStatus.CLOSED, "بسته", "چرخهٔ اجرا بسته شده و سابقه در کارنامه ثبت است.")
        )
    }

    val activeIdx = currentStatus.stepIndex
    val inspected = stages.getOrElse(inspectedIndex) { stages.first() }
    val stateLabel = when {
        inspectedIndex < activeIdx -> "تکمیل‌شده"
        inspectedIndex == activeIdx -> "مرحلهٔ فعلی"
        else -> "مرحلهٔ بعدی"
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { idx, (_, _, _) ->
                val done = idx < activeIdx
                val active = idx == activeIdx
                val selected = idx == inspectedIndex
                val nodeColor by animateColorAsState(
                    targetValue = when {
                        active -> c.accentFg
                        done -> c.accentSolid
                        else -> c.divider
                    },
                    animationSpec = tween(if (settings.reduceMotion) 1 else 200),
                    label = "timeline_node_$idx"
                )
                Box(
                    modifier = Modifier
                        .size(if (selected) 26.dp else 20.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.accentBg else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inspectedIndex = idx
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (active) 14.dp else 9.dp)
                            .clip(CircleShape)
                            .background(nodeColor)
                    )
                }
                if (idx < stages.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (idx < activeIdx) c.accentSolid else c.divider)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            stages.forEachIndexed { idx, (_, label, _) ->
                val selected = idx == inspectedIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected || idx == activeIdx) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = when {
                        selected -> c.accentFg
                        idx <= activeIdx -> MaterialTheme.colorScheme.onSurface
                        else -> c.textMuted
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inspectedIndex = idx
                        }
                )
            }
        }

        // Contextual stage readout card (animates smoothly on tap)
        AnimatedContent(
            targetState = inspectedIndex,
            transitionSpec = {
                if (settings.reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                else fadeIn(tween(160)) togetherWith fadeOut(tween(110))
            },
            label = "stage_detail"
        ) { _ ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .background(c.surfaceMuted)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (inspectedIndex == activeIdx) c.accentFg else c.textMuted.copy(alpha = 0.5f))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "${inspected.first.labelFa} · $stateLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = inspected.third,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (inspected.first == ExecutionStatus.DELIVERY_REVIEW && paymentStatus != PaymentStatus.CONFIRMED) {
            Text(
                text = "یادآوری: ثبت تحویل به‌صورت مستقل از واریز پول پیگیری می‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = c.warningFg
            )
        }
    }
}

/**
 * Calm, honest waiting/review state panel communicating what happened, what comes next, and what action is needed.
 * Breathing ring disables cleanly when reduceMotion is active.
 */
@Composable
fun WaitingActionExperiencePanel(
    title: String,
    happened: String,
    nextStep: String,
    accentColor: Color = TaskyarTheme.colors.accentFg,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val reduceMotion = LocalAppSettings.current.reduceMotion

    val pulseProgress = if (reduceMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "waiting_ring")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "waiting_ring_p"
        )
        p
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(44.dp)) {
                    val baseR = size.minDimension * 0.34f
                    val ringR = baseR + (size.minDimension * 0.16f * pulseProgress)
                    drawCircle(
                        color = accentColor.copy(alpha = if (reduceMotion) 0.14f else (0.28f * (1f - pulseProgress))),
                        radius = ringR,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.12f),
                        radius = baseR
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.HourglassEmpty,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = happened,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
                Text(
                    text = "گام بعدی: $nextStep",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor
                )
            }
        }
    }
}

/**
 * Animated draw-on checkmark confirmation badge for settled payments or completed milestones.
 */
@Composable
fun AnimatedConfirmedBadge(
    label: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val c = TaskyarTheme.colors
    val reduceMotion = LocalAppSettings.current.reduceMotion
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reduceMotion) tween(1) else tween(650, easing = FastOutSlowInEasing),
        label = "check_draw"
    )
    val checkColor = c.successSolid
    val bg = c.successBg

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = bg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, c.successBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val stroke = 2.5.dp.toPx()
                drawArc(
                    color = checkColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (progress > 0.35f) {
                    val tickP = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    val path = Path().apply {
                        moveTo(this@Canvas.size.width * 0.28f, this@Canvas.size.height * 0.52f)
                        lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.67f)
                        lineTo(this@Canvas.size.width * 0.72f, this@Canvas.size.height * 0.36f)
                    }
                    val pm = PathMeasure()
                    pm.setPath(path, false)
                    val partial = Path()
                    pm.getSegment(0f, pm.length * tickP, partial, true)
                    drawPath(
                        path = partial,
                        color = checkColor,
                        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.successFg
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Brief, non-blocking workspace transition banner shown when switching Employer <-> Employee.
 */
@Composable
fun RoleSwitchTransitionBanner(
    visible: Boolean,
    role: AccountRole,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val reduceMotion = LocalAppSettings.current.reduceMotion
    val isEmployer = role == AccountRole.EMPLOYER
    val accent = if (isEmployer) c.copperFg else c.accentFg

    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) fadeIn(tween(1)) else slideInVertically { -it } + fadeIn(tween(220)),
        exit = if (reduceMotion) fadeOut(tween(1)) else slideOutVertically { -it } + fadeOut(tween(180)),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clickable(onClick = onDismiss),
            shape = RoundedCornerShape(TaskyarRadius.md),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isEmployer) WorkiIcons.EmployerRole else WorkiIcons.EmployeeRole,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(TaskyarIconSize.md)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (isEmployer) "ورود به میز کار کارفرما" else "ورود به فضای کار مجری",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEmployer) "منو: میز کار · سپردن · اقتصاد · پروفایل" else "منو: کارهای من · کشف کار · درآمد · پروفایل",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
