package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.RiskLevel
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarNavy
import com.example.ui.theme.TaskyarNavyDeep
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

/**
 * Clean flat underline tab bar for intra-screen workspace organization.
 */
@Composable
fun <T> TaskyarTabBar(
    tabs: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String? = null
) {
    val c = TaskyarTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selected
                val tagMod = if (testTagPrefix != null) {
                    Modifier.testTag("${testTagPrefix}_${tab.toString().lowercase()}")
                } else Modifier
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { onSelect(tab) }
                        .then(tagMod),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(tab),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else c.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isSelected) 2.dp else 0.dp)
                            .background(if (isSelected) c.accentFg else Color.Transparent)
                    )
                }
            }
        }
        TaskyarDivider()
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = c.textMuted
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * Calm editorial callout strip with subtle start accent rule (no loud icon circles or heavy borders).
 */
@Composable
fun TaskyarCalloutCard(
    title: String,
    body: String,
    isWarning: Boolean = false,
    isDanger: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val ruleColor = when {
        isDanger -> c.dangerSolid
        isWarning -> c.warningSolid
        else -> c.accentFg
    }
    val bg = when {
        isDanger -> c.dangerBg.copy(alpha = 0.72f)
        isWarning -> c.warningBg.copy(alpha = 0.72f)
        else -> c.surfaceMuted
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TaskyarRadius.sm))
            .background(bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ruleColor)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Breathable minimalist empty state without concentric circles or heavy card wrappers.
 */
@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.textMuted,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
        if (action != null) {
            Box(modifier = Modifier.padding(top = 6.dp)) {
                action()
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent,
    leadingIcon: ImageVector? = null,
    showDot: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(TaskyarRadius.xs),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Calm neutral mode tag — eliminates competing green/orange/blue decoration on list cards.
 */
@Composable
fun ModePill(mode: ExecutionMode) {
    val c = TaskyarTheme.colors
    StatusPill(
        label = mode.labelFa,
        containerColor = c.surfaceMuted,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        borderColor = c.divider
    )
}

@Composable
fun RiskPill(risk: RiskLevel) {
    val c = TaskyarTheme.colors
    val (bg, fg) = when (risk) {
        RiskLevel.GREEN -> c.successBg to c.successFg
        RiskLevel.YELLOW -> c.warningBg to c.warningFg
        RiskLevel.ORANGE -> c.orangeBg to c.orangeFg
        RiskLevel.RED -> c.dangerBg to c.dangerFg
    }
    StatusPill(label = "ریسک ${risk.labelFa}", containerColor = bg, contentColor = fg)
}

/**
 * Dual-axis status ledger keeping Execution, Payment, and Dispute states visually independent.
 * Uses a quiet single-line dot summary when compact=true (for list rows), and crisp ledger columns
 * with thin progress rules when compact=false (for TaskDetailScreen).
 */
@Composable
fun IndependentStatusStrip(
    executionStatus: ExecutionStatus,
    paymentStatus: PaymentStatus,
    hasOpenDispute: Boolean,
    darkSurface: Boolean = false,
    compact: Boolean = false
) {
    val c = TaskyarTheme.colors
    val payDotColor = when (paymentStatus) {
        PaymentStatus.CONFIRMED -> if (darkSurface) Color(0xFF6CD09D) else c.successSolid
        PaymentStatus.DISPUTED -> if (darkSurface) Color(0xFFF08C85) else c.dangerSolid
        PaymentStatus.READY_TO_SETTLE -> if (darkSurface) Color(0xFFE7BF78) else c.warningSolid
        else -> if (darkSurface) Color(0xFF8FB4FA) else c.accentFg
    }
    val execDotColor = if (darkSurface) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface

    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(execDotColor.copy(alpha = 0.65f)))
                    Text(
                        text = executionStatus.labelFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text("·", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(payDotColor))
                    Text(
                        text = paymentStatus.labelFa,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = payDotColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (hasOpenDispute) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = c.dangerFg,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "اختلاف باز — رسیدگی مستقل",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.dangerFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        return
    }

    val execProgress = ((executionStatus.stepIndex + 1) / 7f).coerceIn(0.14f, 1f)
    val payProgress = when (paymentStatus) {
        PaymentStatus.CONFIRMED -> 1f
        PaymentStatus.READY_TO_SETTLE -> 0.78f
        PaymentStatus.FUNDED -> 0.45f
        PaymentStatus.DISPUTED -> 0.60f
        else -> 0.18f
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusLedgerCell(
                axisLabel = "وضعیت اجرا",
                valueLabel = executionStatus.labelFa,
                progress = execProgress,
                labelColor = if (darkSurface) Color.White.copy(alpha = 0.65f) else c.textMuted,
                valueColor = if (darkSurface) Color.White else MaterialTheme.colorScheme.onSurface,
                trackColor = if (darkSurface) Color.White.copy(alpha = 0.14f) else c.divider,
                barColor = if (darkSurface) Color.White else c.accentSolid,
                modifier = Modifier.weight(1f)
            )
            StatusLedgerCell(
                axisLabel = "وضعیت پول",
                valueLabel = paymentStatus.labelFa,
                progress = payProgress,
                labelColor = if (darkSurface) Color.White.copy(alpha = 0.65f) else c.textMuted,
                valueColor = payDotColor,
                trackColor = if (darkSurface) Color.White.copy(alpha = 0.14f) else c.divider,
                barColor = payDotColor,
                modifier = Modifier.weight(1f)
            )
        }
        if (hasOpenDispute) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .background(if (darkSurface) Color(0xFF421C1E) else c.dangerBg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (darkSurface) Color(0xFFF08C85) else c.dangerFg,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "پروندهٔ اختلاف یا توقف ایمنی باز است — رسیدگی مستقل",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (darkSurface) Color(0xFFFFD8D6) else c.dangerFg
                )
            }
        }
    }
}

@Composable
private fun StatusLedgerCell(
    axisLabel: String,
    valueLabel: String,
    progress: Float,
    labelColor: Color,
    valueColor: Color,
    trackColor: Color,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = TaskyarMotion.softSpring(),
        label = "status_bar"
    )
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                axisLabel,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun ExecutionTimelineStepper(
    currentStatus: ExecutionStatus,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val steps = listOf(
        ExecutionStatus.DRAFT to "ثبت",
        ExecutionStatus.PUBLISHED to "انتشار",
        ExecutionStatus.READY_TO_START to "آماده",
        ExecutionStatus.IN_PROGRESS to "اجرا",
        ExecutionStatus.DELIVERY_REVIEW to "تحویل",
        ExecutionStatus.ACCEPTED to "پذیرش",
        ExecutionStatus.CLOSED to "بسته"
    )
    val activeIdx = currentStatus.stepIndex
    val activeColor = if (darkSurface) Color(0xFF8FB4FA) else c.accentFg
    val doneColor = if (darkSurface) Color.White.copy(alpha = 0.8f) else c.accentSolid
    val trackColor = if (darkSurface) Color.White.copy(alpha = 0.16f) else c.divider

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { idx, _ ->
                val done = idx < activeIdx
                val active = idx == activeIdx
                Box(
                    modifier = Modifier
                        .size(if (active) 18.dp else 12.dp)
                        .background(
                            color = when {
                                active -> activeColor
                                done -> doneColor
                                else -> trackColor
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done || active) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (darkSurface || c.isDark) TaskyarNavyDeep else Color.White,
                            modifier = Modifier.size(if (active) 11.dp else 8.dp)
                        )
                    }
                }
                if (idx < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (idx < activeIdx) doneColor else trackColor)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { idx, (_, label) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = when {
                        idx == activeIdx -> activeColor
                        idx < activeIdx -> if (darkSurface) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface
                        else -> if (darkSurface) Color.White.copy(alpha = 0.45f) else c.textMuted
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Clean minimal radial arc gauge for Pilot Scorecard.
 */
@Composable
fun RadialGaugeTile(
    title: String,
    targetLabel: String,
    percent: Int,
    rawLabel: String,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gauge_sweep"
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, c.hairline, RoundedCornerShape(TaskyarRadius.md))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(62.dp)) {
                val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(color = c.divider, style = stroke)
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep.coerceAtLeast(if (percent > 0) 6f else 0f),
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "${settings.toDisplayDigits(percent.toString())}٪",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$rawLabel · $targetLabel",
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class DonutSlice(val label: String, val value: Float, val color: Color)

@Composable
fun EconomicsDonutChart(
    slices: List<DonutSlice>,
    centerTitle: String,
    centerValue: String,
    isDeficit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val total = slices.sumOf { it.value.coerceAtLeast(0f).toDouble() }.toFloat().coerceAtLeast(1f)
    val sweepScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "donut_sweep"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(118.dp)) {
                val strokeWidth = 12.dp.toPx()
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                drawCircle(color = c.surfaceMuted, style = Stroke(width = strokeWidth))
                var startAngle = -90f
                slices.forEach { slice ->
                    if (slice.value > 0f) {
                        val sweep = (slice.value / total) * 360f * sweepScale
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                            useCenter = false,
                            style = stroke
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(
                modifier = Modifier.widthIn(max = 82.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    centerTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isDeficit) c.dangerFg else c.successFg,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slices.filter { it.value > 0f }.forEach { slice ->
                val pct = ((slice.value / total) * 100f).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.size(8.dp).background(slice.color, CircleShape))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${settings.toDisplayDigits(pct.toString())}٪",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Calm hairline-divided transparent financial breakdown (collapsible inline or full ledger).
 */
@Composable
fun TransparentEconomicsCard(
    grossFeeToman: Int,
    commissionPercent: Int,
    passThroughExpenseToman: Int,
    personalExpenseToman: Int,
    estimatedMinutes: Int,
    collapsible: Boolean = false,
    initiallyExpanded: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var expanded by remember(collapsible, initiallyExpanded) { mutableStateOf(if (collapsible) initiallyExpanded else true) }

    val commission = (grossFeeToman * commissionPercent) / 100
    val net = (grossFeeToman - commission).coerceAtLeast(0)
    val netAfterPersonal = (net - personalExpenseToman).coerceAtLeast(0)
    val hours = (estimatedMinutes / 60.0).coerceAtLeast(0.25)
    val hourly = (netAfterPersonal / hours).toInt()
    val totalSafe = (grossFeeToman + passThroughExpenseToman).coerceAtLeast(1).toFloat()
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = TaskyarMotion.snappySpring(),
        label = "econ_chevron"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TaskyarRadius.sm + 2.dp))
            .background(c.surfaceMuted.copy(alpha = 0.6f))
            .border(1.dp, c.divider, RoundedCornerShape(TaskyarRadius.sm + 2.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (collapsible) it.clickable { expanded = !expanded } else it },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (collapsible && !expanded) "جزئیات مالی · ${settings.formatMoney(hourly)}/ساعت" else "شفافیت مالی پیش از پذیرش",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!collapsible || expanded) {
                    Text(
                        text = "${settings.formatMoney(hourly)}/ساعت",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.successFg
                    )
                }
                if (collapsible) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "جمع کردن جزئیات مالی" else "نمایش جزئیات مالی",
                        tint = c.textMuted,
                        modifier = Modifier.size(18.dp).rotate(arrowRotation)
                    )
                }
            }
        }

        val barFill by animateFloatAsState(targetValue = 1f, animationSpec = tween(360), label = "econ_bar")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.divider),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            Box(modifier = Modifier.weight((netAfterPersonal / totalSafe * barFill).coerceAtLeast(0.06f)).height(4.dp).background(c.successSolid))
            if (commission > 0) {
                Box(modifier = Modifier.weight((commission / totalSafe * barFill).coerceAtLeast(0.04f)).height(4.dp).background(if (c.isDark) Color(0xFF6E7A8F) else TaskyarNavy))
            }
            if (personalExpenseToman > 0) {
                Box(modifier = Modifier.weight((personalExpenseToman / totalSafe * barFill).coerceAtLeast(0.04f)).height(4.dp).background(c.copperSolid))
            }
            if (passThroughExpenseToman > 0) {
                Box(modifier = Modifier.weight((passThroughExpenseToman / totalSafe * barFill).coerceAtLeast(0.05f)).height(4.dp).background(c.accentFg))
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(TaskyarMotion.softSpring()) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniLegendDot("خالص", c.successSolid)
                    MiniLegendDot("کارمزد", if (c.isDark) Color(0xFF6E7A8F) else TaskyarNavy)
                    if (personalExpenseToman > 0) MiniLegendDot("هزینهٔ مجری", c.copperSolid)
                    if (passThroughExpenseToman > 0) MiniLegendDot("عبوری", c.accentFg)
                }
                EconomicsRow("دستمزد ناخالص", settings.formatMoney(grossFeeToman))
                EconomicsRow(
                    "کارمزد پلتفرم (${settings.toDisplayDigits(commissionPercent.toString())}٪)",
                    "− ${settings.formatMoney(commission)}",
                    muted = true
                )
                if (passThroughExpenseToman > 0) {
                    EconomicsRow("مخارج عبوری (بدون کارمزد)", "+ ${settings.formatMoney(passThroughExpenseToman)}", accent = c.accentFg)
                }
                if (personalExpenseToman > 0) {
                    EconomicsRow("هزینهٔ شخصی تخمینی مجری", "− ${settings.formatMoney(personalExpenseToman)}", muted = true)
                }
                TaskyarDivider()
                EconomicsRow(
                    label = "دریافتی خالص مجری",
                    value = settings.formatMoney(net + passThroughExpenseToman),
                    bold = true,
                    accent = c.successFg
                )
            }
        }
    }
}

@Composable
private fun MiniLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TaskyarTheme.colors.textMuted)
    }
}

@Composable
private fun EconomicsRow(
    label: String,
    value: String,
    bold: Boolean = false,
    muted: Boolean = false,
    accent: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
            color = accent ?: if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }
}
