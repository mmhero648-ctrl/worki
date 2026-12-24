package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PaymentStatus
import com.example.data.ProposalFeedback
import com.example.data.TaskRecord
import com.example.data.UserProfile
import com.example.data.executorLevelLabel
import com.example.ui.DataState
import com.example.ui.components.AnimatedConfirmedBadge
import com.example.ui.components.AnimatedMoneyCounter
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

/**
 * Dedicated Employee-only workspace tab: "درآمد و سابقه".
 * Financial statement layout with full-bleed masthead, 2+1 asymmetric Bento split,
 * open trust rule strip, hairline-divided settlement table, and vertical activity timeline.
 */
@Composable
fun EmployeeEarningsScreen(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    feedbackList: List<ProposalFeedback>,
    onTaskClick: (TaskRecord) -> Unit,
    onExploreClick: () -> Unit,
    onEditFloorClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val allTasks = remember(tasksState) { (tasksState as? DataState.Success)?.data ?: emptyList() }
    val executorTasks = remember(allTasks) { allTasks.filter { it.roleContext == "EXECUTOR" } }

    val confirmedTotal = remember(executorTasks) {
        executorTasks.filter { it.paymentEnum == PaymentStatus.CONFIRMED }.sumOf { it.executorNetToman }
    }
    val readyTotal = remember(executorTasks) {
        executorTasks.filter { it.paymentEnum == PaymentStatus.READY_TO_SETTLE }.sumOf { it.executorNetToman }
    }
    val inFlightTotal = remember(executorTasks) {
        executorTasks.filter {
            it.paymentEnum != PaymentStatus.CONFIRMED && it.paymentEnum != PaymentStatus.READY_TO_SETTLE
        }.sumOf { it.executorNetToman }
    }
    val grandTotal = (confirmedTotal + readyTotal + inFlightTotal).coerceAtLeast(1)

    val confirmedFrac by animateFloatAsState(
        targetValue = (confirmedTotal.toFloat() / grandTotal).coerceIn(0f, 1f),
        animationSpec = if (settings.reduceMotion) tween(1) else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "earn_confirmed"
    )
    val readyFrac by animateFloatAsState(
        targetValue = (readyTotal.toFloat() / grandTotal).coerceIn(0f, 1f),
        animationSpec = if (settings.reduceMotion) tween(1) else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "earn_ready"
    )
    val inFlightFrac by animateFloatAsState(
        targetValue = (inFlightTotal.toFloat() / grandTotal).coerceIn(0f, 1f),
        animationSpec = if (settings.reduceMotion) tween(1) else spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "earn_inflight"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = TaskyarSpace.dockClearance)
    ) {
        // ── Full-bleed Statement Masthead ──
        item(key = "earnings_masthead") {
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "درآمد و صورت‌حساب مجری",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.textMuted
                        )
                        AnimatedMoneyCounter(
                            amount = confirmedTotal + readyTotal + inFlightTotal,
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تفکیک واقعی واریز تأییدشده، آمادهٔ تسویه و کارهای در جریان",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }

                    // Proportional animated split bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(TaskyarRadius.pill))
                            .background(c.surfaceMuted),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (confirmedFrac > 0.01f) {
                            Box(Modifier.weight(confirmedFrac).height(8.dp).background(c.successSolid))
                        }
                        if (readyFrac > 0.01f) {
                            Box(Modifier.weight(readyFrac).height(8.dp).background(c.warningSolid))
                        }
                        if (inFlightFrac > 0.01f) {
                            Box(Modifier.weight(inFlightFrac).height(8.dp).background(c.accentSolid))
                        }
                    }

                    // Asymmetric 2+1 Bento Split
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tall primary confirmed block
                        Surface(
                            shape = RoundedCornerShape(TaskyarRadius.md),
                            color = c.successBg.copy(alpha = 0.72f),
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 122.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(c.successSolid))
                                    Text(
                                        text = "واریز تأییدشده",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = c.successFg
                                    )
                                }
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    text = settings.formatMoney(confirmedTotal),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                                    color = c.successFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "نهایی و بدون اختلاف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.successFg.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // Stacked secondary blocks
                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactSplitTile(
                                label = "آمادهٔ تسویه",
                                amount = readyTotal,
                                textColor = c.warningFg,
                                bgColor = c.warningBg.copy(alpha = 0.7f),
                                dotColor = c.warningSolid
                            )
                            CompactSplitTile(
                                label = "در جریان",
                                amount = inFlightTotal,
                                textColor = c.accentFg,
                                bgColor = c.accentBg.copy(alpha = 0.68f),
                                dotColor = c.accentSolid
                            )
                        }
                    }
                }
                TaskyarDivider()
            }
        }

        if (confirmedTotal > 0) {
            item(key = "earnings_confirmed_badge") {
                Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 14.dp)) {
                    AnimatedConfirmedBadge(
                        label = "واریز تأییدشدهٔ ثبت‌شده",
                        subtitle = "${settings.formatMoney(confirmedTotal, forceFull = true)} بدون اختلاف فعال تسویه شده است."
                    )
                }
            }
        }

        // ── Open Hairline-Ruled Trust Strip ──
        item(key = "executor_trust") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (confirmedTotal > 0) 2.dp else 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = c.accentFg, modifier = Modifier.size(18.dp))
                        Text("شاخص‌های اعتبار مجری", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = executorLevelLabel(profile?.executorLevel ?: 2),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.accentFg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.xs))
                            .background(c.accentBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                TaskyarDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrustStatCell(
                        label = "تحویل به‌موقع",
                        value = "${settings.toDisplayDigits((profile?.onTimeDeliveries ?: 9).toString())} از ${settings.toDisplayDigits((profile?.recentTotalDeliveries ?: 10).toString())}",
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(34.dp).background(c.hairline))
                    TrustStatCell(
                        label = "مشتری تکراری",
                        value = settings.toDisplayDigits((profile?.repeatClients ?: 3).toString()),
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(34.dp).background(c.hairline))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onEditFloorClick)
                            .padding(horizontal = 4.dp)
                            .testTag("earnings_edit_floor"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = settings.formatMoney(profile?.minHourlyToman ?: 120_000L),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                                color = c.accentFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Rounded.Edit, contentDescription = "ویرایش کف ساعتی", tint = c.accentFg, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = "کف ساعتی",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted,
                            maxLines = 1
                        )
                    }
                }
                TaskyarDivider()
            }
        }

        // ── Open Executor Settlement Statement ──
        item(key = "executor_ledger_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 20.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Text(
                    "دفتر تسویهٔ کارهای مجری (${settings.toDisplayDigits(executorTasks.size.toString())})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            TaskyarDivider()
        }

        if (executorTasks.isEmpty()) {
            item(key = "executor_ledger_empty") {
                EmptyStatePanel(
                    icon = Icons.Rounded.Explore,
                    title = "هنوز کار اجرایی ثبت نکرده‌اید",
                    body = "از تب «کشف کار» یک فرصت هم‌تراز با کف ساعتی خود بپذیرید تا اینجا پیگیری شود.",
                    action = {
                        TaskyarSecondaryButton(
                            text = "رفتن به کشف کار",
                            icon = Icons.Rounded.Explore,
                            onClick = onExploreClick
                        )
                    }
                )
            }
        } else {
            items(
                count = executorTasks.size,
                key = { idx -> executorTasks[idx].id },
                contentType = { "settlement_row" }
            ) { idx ->
                val task = executorTasks[idx]
                val payColor = when (task.paymentEnum) {
                    PaymentStatus.CONFIRMED -> c.successFg
                    PaymentStatus.READY_TO_SETTLE -> c.warningFg
                    PaymentStatus.DISPUTED -> c.dangerFg
                    else -> c.accentFg
                }
                val barColor = when (task.paymentEnum) {
                    PaymentStatus.CONFIRMED -> c.successSolid
                    PaymentStatus.READY_TO_SETTLE -> c.warningSolid
                    PaymentStatus.DISPUTED -> c.dangerSolid
                    else -> c.accentSolid
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onTaskClick(task) }
                        .padding(end = TaskyarSpace.lg, top = 14.dp, bottom = 14.dp)
                        .testTag("earnings_task_${task.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(34.dp)
                            .background(barColor)
                    )
                    Spacer(Modifier.width(13.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${task.executionEnum.labelFa} · ${task.paymentEnum.labelFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = payColor
                        )
                    }
                    Text(
                        text = settings.formatMoney(task.executorNetToman),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                        color = payColor
                    )
                }
                TaskyarDivider()
            }
        }

        // ── Vertical Activity Timeline for Proposals, Questions & Skips ──
        if (feedbackList.isNotEmpty()) {
            val recent = feedbackList.take(5)
            item(key = "earnings_feedback") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Text(
                            "پیشنهادها و سؤال‌های اخیر (${settings.toDisplayDigits(feedbackList.size.toString())})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    recent.forEachIndexed { idx, fb ->
                        val (fg, lbl) = when (fb.actionType) {
                            "PROPOSED" -> c.successFg to "پیشنهاد"
                            "QUESTION" -> c.infoFg to "سؤال"
                            else -> c.copperFg to "رد شده"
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
                                if (idx < recent.lastIndex) {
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
                                    .padding(bottom = if (idx < recent.lastIndex) 10.dp else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = fb.taskTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (fb.note.isNotBlank()) "${fb.reason} — ${fb.note}" else fb.reason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun CompactSplitTile(
    label: String,
    amount: Int,
    textColor: Color,
    bgColor: Color,
    dotColor: Color
) {
    val settings = LocalAppSettings.current
    Surface(
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 57.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = settings.formatMoney(amount),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TrustStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted,
            maxLines = 1
        )
    }
}
