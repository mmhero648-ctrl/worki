package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarTheme

/**
 * Quiet, accessible ≥48.dp contextual help button (no noisy colored circle badge).
 */
@Composable
fun HelpInfoButton(
    dialogTitle: String,
    dialogSubtitle: String? = null,
    body: String,
    bullets: List<String> = emptyList(),
    icon: ImageVector = Icons.AutoMirrored.Rounded.HelpOutline,
    tint: Color = TaskyarTheme.colors.textMuted,
    onOpenFullGuide: (() -> Unit)? = null,
    testTag: String? = null,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    var open by remember { mutableStateOf(false) }
    val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier

    IconButton(
        onClick = { open = true },
        modifier = tagMod.size(48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "راهنما: $dialogTitle",
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }

    if (open) {
        TaskyarDialog(
            title = dialogTitle,
            subtitle = dialogSubtitle,
            icon = Icons.Rounded.Info,
            accentColor = c.accentFg,
            onDismiss = { open = false },
            actions = {
                if (onOpenFullGuide != null) {
                    TaskyarPrimaryButton(
                        text = "مشاهدهٔ راهنمای کامل",
                        onClick = {
                            open = false
                            onOpenFullGuide()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TaskyarSecondaryButton(
                    text = "متوجه شدم",
                    onClick = { open = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (bullets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bullets.forEachIndexed { idx, line ->
                        StepGuideBadgeRow(number = idx + 1, text = line)
                    }
                }
            }
        }
    }
}

/**
 * Calm, dismissible inline hint strip with restrained start accent rule.
 */
@Composable
fun ContextualHintStrip(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val c = TaskyarTheme.colors
    var visible by remember { mutableStateOf(true) }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(TaskyarRadius.sm))
                .background(c.surfaceMuted)
                .padding(start = 12.dp, end = if (dismissible) 4.dp else 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .heightIn(min = 24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c.accentFg)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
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
                if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                    TextButton(
                        onClick = onActionClick,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = c.accentFg
                        )
                    }
                }
            }
            if (dismissible) {
                IconButton(
                    onClick = { visible = false },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "بستن نکتهٔ راهنما",
                        tint = c.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Minimal numbered step row used in contextual dialogs and HelpGuideScreen.
 */
@Composable
fun StepGuideBadgeRow(
    number: Int,
    text: String,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(c.surfaceMuted),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = settings.toDisplayDigits(number.toString()),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
