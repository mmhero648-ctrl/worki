package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskRecord
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.components.workiCardBorder
import com.example.ui.components.workiSoftShadow
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

private data class WorkiMessage(
    val id: String,
    val text: String,
    val isOutgoing: Boolean,
    val isAgreementChangeCard: Boolean = false,
    val cardTitle: String = "",
    val cardSubtitle: String = ""
)

/**
 * PDF Pages 13 & 31 ("سینا" chat thread) with incoming/outgoing plum bubbles,
 * inline agreement-change card, and rounded "پیام" composer.
 */
@Composable
fun MessagesScreen(
    tasks: List<TaskRecord>,
    onOpenTask: (TaskRecord) -> Unit,
    onOpenNotifications: () -> Unit,
    onBack: () -> Unit = {}
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val firstTask = tasks.firstOrNull()
    var composerText by remember { mutableStateOf("") }

    val messages = remember(firstTask?.id) {
        mutableStateListOf(
            WorkiMessage(
                id = "m1",
                text = "دو قیمت نامعلوم است.",
                isOutgoing = false
            ),
            WorkiMessage(
                id = "m2",
                text = "علامت بزن، خودم تکمیل می‌کنم.",
                isOutgoing = true
            ),
            WorkiMessage(
                id = "m3",
                text = "باشه، تا ${settings.toDisplayDigits("20")} می‌فرستم.",
                isOutgoing = false
            ),
            WorkiMessage(
                id = "m4",
                text = "",
                isOutgoing = false,
                isAgreementChangeCard = true,
                cardTitle = "تغییر توافق",
                cardSubtitle = if (firstTask != null && firstTask.pendingChangeNote.isNotBlank()) {
                    firstTask.pendingChangeNote
                } else {
                    "${settings.toDisplayDigits("150")} هزار و دو ساعت بیشتر"
                }
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = TaskyarSpace.dockClearance - 10.dp)
    ) {
        // Header matching pp. 13 & 31 with squircle back button
        WorkiScreenHeader(
            title = "سینا",
            onBack = onBack,
            backTestTag = "messages_back_button"
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = TaskyarSpace.lg, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = messages, key = { it.id }) { msg ->
                if (msg.isAgreementChangeCard) {
                    WorkiListRowCard(
                        title = msg.cardTitle,
                        subtitle = msg.cardSubtitle,
                        icon = Icons.Outlined.Description,
                        onClick = {
                            if (firstTask != null) onOpenTask(firstTask) else onOpenNotifications()
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isOutgoing) Arrangement.Start else Arrangement.End
                    ) {
                        val bubbleShape = RoundedCornerShape(22.dp)
                        val bubbleBorder = if (msg.isOutgoing) {
                            if (c.isDark) BorderStroke(0.75.dp, Color.White.copy(alpha = 0.10f)) else null
                        } else {
                            workiCardBorder()
                        }
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .then(
                                    if (msg.isOutgoing) {
                                        Modifier.shadow(
                                            elevation = 8.dp,
                                            shape = bubbleShape,
                                            ambientColor = c.primaryButtonBottom.copy(alpha = 0.28f),
                                            spotColor = c.primaryButtonBottom.copy(alpha = 0.34f)
                                        )
                                    } else {
                                        Modifier.workiSoftShadow(shape = bubbleShape, elevation = 8.dp)
                                    }
                                )
                                .clip(bubbleShape)
                                .let { base ->
                                    if (bubbleBorder != null) base.border(bubbleBorder, bubbleShape) else base
                                }
                                .then(
                                    if (msg.isOutgoing) {
                                        Modifier.background(
                                            Brush.verticalGradient(
                                                colors = listOf(c.primaryButtonTop, c.primaryButtonBottom)
                                            )
                                        )
                                    } else {
                                        Modifier.background(MaterialTheme.colorScheme.surface)
                                    }
                                )
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (msg.isOutgoing) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (msg.isOutgoing) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Composer matching bottom of pp. 13 & 31
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TaskyarSpace.lg, vertical = 8.dp)
        ) {
            TaskyarTextField(
                value = composerText,
                onValueChange = { composerText = it },
                label = "پیام",
                placeholder = "بنویس...",
                testTag = "chat_message_input",
                trailing = if (composerText.isNotBlank()) {
                    {
                        IconButton(
                            onClick = {
                                val trimmed = composerText.trim()
                                if (trimmed.isNotEmpty()) {
                                    messages.add(
                                        WorkiMessage(
                                            id = "m_${System.currentTimeMillis()}",
                                            text = trimmed,
                                            isOutgoing = true
                                        )
                                    )
                                    composerText = ""
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "ارسال پیام",
                                tint = c.plumHeadline
                            )
                        }
                    }
                } else null
            )
        }
    }
}
