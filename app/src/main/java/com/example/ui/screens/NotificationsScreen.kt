package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TaskRecord
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

/**
 * PDF Pages 14 & 32 ("اعلان‌ها").
 */
@Composable
fun NotificationsScreen(
    tasks: List<TaskRecord>,
    onBack: () -> Unit,
    onOpenTask: (TaskRecord) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val firstTask = tasks.firstOrNull()
    val secondTask = tasks.getOrNull(1) ?: firstTask

    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        WorkiScreenHeader(
            title = "اعلان‌ها",
            onBack = onBack,
            backTestTag = "notifications_back_button"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = TaskyarSpace.lg,
                end = TaskyarSpace.lg,
                top = 8.dp,
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WorkiListRowCard(
                    title = "تحویل رسید",
                    subtitle = "${settings.toDisplayDigits("18")} ساعت برای بررسی",
                    icon = Icons.Outlined.Notifications,
                    onClick = { if (firstTask != null) onOpenTask(firstTask) }
                )
            }
            item {
                WorkiListRowCard(
                    title = "${settings.toDisplayDigits("3")} پیشنهاد تازه",
                    subtitle = "زیرنویس ویدئو",
                    icon = Icons.Outlined.Notifications,
                    onClick = { if (secondTask != null) onOpenTask(secondTask) }
                )
            }
            item {
                WorkiListRowCard(
                    title = "واریز تأیید نشده",
                    subtitle = settings.formatMoney(308_000),
                    icon = Icons.Outlined.Payments,
                    onClick = { if (firstTask != null) onOpenTask(firstTask) }
                )
            }

            item {
                Text(
                    text = "قبلی",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.plumHeadline,
                    modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                )
            }

            item {
                WorkiListRowCard(
                    title = "توافق تأیید شد",
                    subtitle = "عکس ${settings.toDisplayDigits("10")} محصول",
                    icon = Icons.Outlined.Shield,
                    onClick = { if (firstTask != null) onOpenTask(firstTask) }
                )
            }
            item {
                WorkiListRowCard(
                    title = "نظر ثبت شد",
                    subtitle = "بعد از ثبت هر دو منتشر می‌شود",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    onClick = { if (secondTask != null) onOpenTask(secondTask) }
                )
            }
        }
    }
}
