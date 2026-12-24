package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ExecutionMode
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarNavyDeep
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSize
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarSteelBright
import com.example.ui.theme.TaskyarTheme

/**
 * Tactile spring press scale modifier for interactive surfaces and buttons.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    targetScale: Float = 0.98f
): Modifier = composed {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    if (reduceMotion) return@composed this
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) targetScale else 1f,
        animationSpec = TaskyarMotion.snappySpring(),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Crisp Worki (ورکی) geometric dual-role brand mark.
 */
@Composable
fun TaskyarLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    WorkiBrandMark(modifier = modifier, size = size)
}

/**
 * Quiet monogram avatar with hairline border (no flashy gradient rings).
 */
@Composable
fun UserAvatarBadge(
    displayName: String,
    size: Dp = 40.dp,
    showVerifiedDot: Boolean = false,
    ringAccent: Color = TaskyarSteelBright,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val initials = remember(displayName) {
        displayName
            .trim()
            .split(" ", "\u200c")
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first() }
            .joinToString("")
            .ifBlank { "و" }
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(c.surfaceMuted)
                .border(width = 1.dp, color = c.hairline, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (size.value * 0.34f).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        if (showVerifiedDot) {
            Box(
                modifier = Modifier
                    .size((size.value * 0.26f).coerceAtLeast(9f).dp)
                    .align(Alignment.BottomStart)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(ringAccent)
            )
        }
    }
}

fun modeImageRes(mode: ExecutionMode): Int = when (mode) {
    ExecutionMode.ONLINE -> R.drawable.img_mode_online
    ExecutionMode.IN_PERSON -> R.drawable.img_mode_inperson
    ExecutionMode.HYBRID -> R.drawable.img_mode_hybrid
}

@Composable
fun ModeThumbnail(
    mode: ExecutionMode,
    size: Dp = 48.dp,
    cornerRadius: Dp = TaskyarRadius.sm,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Image(
        painter = painterResource(id = modeImageRes(mode)),
        contentDescription = mode.labelFa,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = 1.dp,
                color = c.hairline,
                shape = RoundedCornerShape(cornerRadius)
            )
    )
}

/**
 * Flat architectural surface panel separated by crisp hairline borders.
 */
@Composable
fun TaskyarCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.lg),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = TaskyarTheme.colors.hairline,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    contentPadding: Dp = TaskyarSpace.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = if (borderWidth > 0.dp && borderColor != Color.Transparent) BorderStroke(borderWidth, borderColor) else null,
        shadowElevation = elevation
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(TaskyarSpace.md),
            content = content
        )
    }
}

/**
 * Clean, solid deep-ink surface without radial glows or busy gradients.
 */
@Composable
fun TaskyarHeroSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.lg),
    contentPadding: Dp = TaskyarSpace.lg,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val c = TaskyarTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = c.heroStart,
        shadowElevation = elevation,
        border = BorderStroke(1.dp, if (c.isDark) c.hairline else Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun TaskyarDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(TaskyarTheme.colors.divider)
    )
}

@Composable
fun TaskyarPulseDot(
    color: Color,
    size: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    if (reduceMotion) {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "pulse_dot")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Animated linear shimmer skeleton placeholder that honors reduceMotion.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.sm)
) {
    val c = TaskyarTheme.colors
    val reduceMotion = LocalAppSettings.current.reduceMotion
    if (reduceMotion) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(c.shimmerBase)
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(c.shimmerBase, c.shimmerHighlight, c.shimmerBase),
                    start = Offset(shift, 0f),
                    end = Offset(shift + 380f, 180f)
                )
            )
    )
}

/**
 * Flat, high-contrast primary action button with crisp corners and ≥48dp target.
 */
@Composable
fun TaskyarPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = TaskyarTheme.colors.accentSolid,
    contentColor: Color = TaskyarTheme.colors.accentOnSolid,
    height: Dp = TaskyarSize.buttonHeight,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(TaskyarRadius.sm + 2.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = TaskyarTheme.colors.surfaceMuted,
            disabledContentColor = TaskyarTheme.colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = tagModifier
            .pressScale(interactionSource)
            .heightIn(min = height)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(7.dp))
                Icon(imageVector = trailingIcon, contentDescription = null, modifier = Modifier.size(17.dp))
            }
        }
    }
}

/**
 * Clean hairline outlined secondary button with matching sharp radius and ≥48dp target.
 */
@Composable
fun TaskyarSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    borderColor: Color = TaskyarTheme.colors.hairline,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    height: Dp = TaskyarSize.compactButtonHeight,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(TaskyarRadius.sm + 2.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 14.dp),
        modifier = tagModifier
            .pressScale(interactionSource)
            .heightIn(min = height)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Calm architectural input field with crisp hairline borders and soft surface fill.
 */
@Composable
fun TaskyarTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it, style = MaterialTheme.typography.labelMedium) } },
        placeholder = placeholder?.let {
            { Text(it, style = MaterialTheme.typography.bodySmall, color = c.textMuted) }
        },
        supportingText = supportingText?.let {
            { Text(it, style = MaterialTheme.typography.labelSmall) }
        },
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (isError) c.dangerFg else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        trailingIcon = trailing,
        isError = isError,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        shape = RoundedCornerShape(TaskyarRadius.sm + 2.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            errorContainerColor = c.dangerBg.copy(alpha = 0.25f),
            focusedBorderColor = c.accentFg,
            unfocusedBorderColor = c.hairline,
            errorBorderColor = c.dangerSolid,
            focusedLabelColor = c.accentFg,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = c.accentFg
        ),
        modifier = tagged.fillMaxWidth()
    )
}

/**
 * Restrained filter chip with crisp hairline border and accessible ≥48dp target.
 */
@Composable
fun TaskyarFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    selectedBg: Color = TaskyarTheme.colors.selectedChipBg,
    selectedFg: Color = TaskyarTheme.colors.selectedChipFg,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = baseMod
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource, 0.96f)
            .clip(RoundedCornerShape(TaskyarRadius.sm))
            .background(if (selected) selectedBg else MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else c.hairline,
                shape = RoundedCornerShape(TaskyarRadius.sm)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean, neutral segmented switcher (white raised tile inside a calm sunken well).
 */
@Composable
fun <T> TaskyarSegmentedControl(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String? = null
) {
    val c = TaskyarTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TaskyarRadius.sm + 2.dp),
        color = c.surfaceMuted,
        border = BorderStroke(1.dp, c.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val interactionSource = remember { MutableInteractionSource() }
                val tagMod = if (testTagPrefix != null) {
                    Modifier.testTag("${testTagPrefix}_${option.toString().lowercase()}")
                } else Modifier

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .then(tagMod),
                    shape = RoundedCornerShape(TaskyarRadius.xs + 1.dp),
                    color = if (isSelected) (if (c.isDark) c.surfaceElevated else MaterialTheme.colorScheme.surface) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, if (c.isDark) Color.White.copy(alpha = 0.08f) else c.hairline) else null,
                    shadowElevation = if (isSelected && !c.isDark) 1.5.dp else 0.dp,
                    onClick = { onSelect(option) },
                    interactionSource = interactionSource
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(option),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Calm hairline accordion item without heavy tinted icon boxes.
 */
@Composable
fun TaskyarAccordion(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = TaskyarTheme.colors
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = TaskyarMotion.snappySpring(),
        label = "accordion_arrow"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = 4.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (expanded) c.accentFg else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!badge.isNullOrBlank()) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = c.textMuted,
                modifier = Modifier.size(20.dp).rotate(rotation)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(TaskyarMotion.softSpring()) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 31.dp, end = 4.dp, bottom = TaskyarSpace.lg),
                verticalArrangement = Arrangement.spacedBy(TaskyarSpace.sm)
            ) {
                content()
            }
        }
        TaskyarDivider()
    }
}

/**
 * Restrained architectural modal dialog replacing stock AlertDialogs.
 */
@Composable
fun TaskyarDialog(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = TaskyarTheme.colors.accentFg,
    accentBg: Color = TaskyarTheme.colors.surfaceMuted,
    onDismiss: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val c = TaskyarTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(TaskyarRadius.lg + 2.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, c.hairline),
            shadowElevation = if (c.isDark) 16.dp else 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(TaskyarSpace.xl),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        if (!subtitle.isNullOrBlank()) {
                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                TaskyarDivider()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
                Spacer(Modifier.height(2.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = actions)
            }
        }
    }
}

/**
 * Clean, unboxed preference switch row with hairline rhythm and ≥48dp target.
 */
@Composable
fun TaskyarSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconBg: Color = Color.Transparent,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier
    Row(
        modifier = tagged
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) iconTint else c.textMuted,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else c.textMuted
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.accentOnSolid,
                checkedTrackColor = c.accentSolid,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = c.surfaceMuted,
                uncheckedBorderColor = c.hairline
            )
        )
    }
}
