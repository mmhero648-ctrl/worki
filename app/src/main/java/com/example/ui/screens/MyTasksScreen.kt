package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExecutionStatus
import com.example.data.PaymentStatus
import com.example.data.TaskRecord
import com.example.ui.DataState
import com.example.ui.components.PlumIconTile
import com.example.ui.components.ShimmerBox
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.WorkiListRowCard
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

/**
 * PDF Pages 5 & 23 ("کارهای من") + Empty State Pages 15 & 33 ("هنوز کاری نداری").
 */
@Composable
fun MyTasksScreen(
    tasksState: DataState<List<TaskRecord>>,
    onTaskClick: (TaskRecord) -> Unit,
    onDelegateClick: () -> Unit,
    onTakeTaskClick: () -> Unit,
    onSeedSamplesClick: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val tasks = (tasksState as? DataState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        // Bold plum top-level title (matches pp. 5, 15, 23, 33)
        Text(
            text = "کارهای من",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = c.plumHeadline,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TaskyarSpace.xl, vertical = 14.dp)
        )

        when {
            tasksState is DataState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(3) { ShimmerBox(modifier = Modifier.fillMaxWidth().height(76.dp)) }
                }
            }

            tasks.isEmpty() -> {
                // Exact PDF Pages 15 & 33 empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = TaskyarSpace.xl)
                        .padding(bottom = TaskyarSpace.dockClearance),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlumIconTile(
                            icon = Icons.Outlined.FormatListBulleted,
                            size = 64.dp,
                            iconSize = 28.dp,
                            cornerRadius = 20.dp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "هنوز کاری نداری",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "با یک نمونهٔ آماده شروع کن",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "پیشنهاد برای شروع",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline
                        )
                        WorkiListRowCard(
                            title = "فایل فروش ۲۰ محصول",
                            subtitle = "${settings.formatMoney(350_000)}",
                            icon = Icons.Outlined.Description,
                            onClick = onSeedSamplesClick
                        )
                        WorkiListRowCard(
                            title = "عکس محصول",
                            subtitle = "${settings.formatMoney(600_000)}",
                            icon = Icons.Rounded.PhotoCamera,
                            onClick = onSeedSamplesClick
                        )

                        Spacer(Modifier.height(6.dp))

                        TaskyarPrimaryButton(
                            text = "کار می‌سپارم",
                            onClick = onDelegateClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TaskyarSecondaryButton(
                            text = "کار می‌گیرم",
                            onClick = onTakeTaskClick,
                            height = 54.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = TaskyarSpace.lg,
                        end = TaskyarSpace.lg,
                        top = 4.dp,
                        bottom = TaskyarSpace.dockClearance
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = tasks, key = { it.id }) { task ->
                        val roleLabel = if (task.roleContext == "REQUESTER") "سپرده‌ای" else "گرفته‌ای"
                        val statusHint = when {
                            task.hasOpenDispute -> "اختلاف باز"
                            task.pendingChangeNote.isNotBlank() -> "تغییر منتظر تأیید"
                            task.executionEnum == ExecutionStatus.DELIVERY_REVIEW -> "تحویل شد"
                            task.executionEnum == ExecutionStatus.ACCEPTED && task.paymentEnum != PaymentStatus.CONFIRMED ->
                                "واریز تأیید نشده"
                            task.executionEnum == ExecutionStatus.PUBLISHED -> "منتظر پیشنهاد"
                            else -> task.executionEnum.labelFa
                        }
                        WorkiListRowCard(
                            title = task.title,
                            subtitle = "$roleLabel. $statusHint",
                            icon = Icons.Outlined.Description,
                            onClick = { onTaskClick(task) },
                            testTag = "my_task_card_${task.id}"
                        )
                    }
                }
            }
        }
    }
}
