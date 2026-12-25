package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    targetScale: Float = 0.975f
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
 * Signature pillowy plum-tinted elevation shadow from the PDF light theme (pp. 1–18),
 * with crisp deep ambient grounding in dark mode (pp. 19–36).
 */
@Composable
fun Modifier.workiSoftShadow(
    shape: Shape = RoundedCornerShape(TaskyarRadius.xl),
    elevation: Dp = 12.dp
): Modifier {
    val c = TaskyarTheme.colors
    return if (c.isDark) {
        this.shadow(
            elevation = (elevation * 0.65f).coerceAtLeast(4.dp),
            shape = shape,
            ambientColor = c.cardShadowAmbient,
            spotColor = c.cardShadowSpot
        )
    } else {
        this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = c.cardShadowAmbient,
            spotColor = c.cardShadowSpot
        )
    }
}

/**
 * Helper border matching the exact PDF contour rule:
 * ultra-faint pearl-blush rim in Light mode, crisp 1dp warm-plum hairline in Dark mode.
 */
@Composable
fun workiCardBorder(
    darkWidth: Dp = 1.dp,
    lightWidth: Dp = 0.75.dp
): BorderStroke {
    val c = TaskyarTheme.colors
    return if (c.isDark) {
        BorderStroke(darkWidth, c.hairline)
    } else {
        BorderStroke(lightWidth, c.cardBorderLight)
    }
}

/**
 * Crisp Worki brand mark badge.
 */
@Composable
fun TaskyarLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    WorkiBrandMark(modifier = modifier, size = size)
}

/**
 * Soft blush rounded icon container seen across every row card and icon sheet (pp. 1–36).
 */
@Composable
fun PlumIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = TaskyarTheme.colors.iconTileBg,
    iconColor: Color = TaskyarTheme.colors.iconTileFg,
    cornerRadius: Dp = 15.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Signature circular elevated header icon button (Back, Notifications, Safety Shield) — 48dp touch target.
 */
@Composable
fun WorkiCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeDot: Boolean = false,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier
    val interactionSource = remember { MutableInteractionSource() }

    val buttonShape = RoundedCornerShape(15.dp)
    Box(
        modifier = tagged
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .workiSoftShadow(buttonShape, elevation = 10.dp)
                .clip(buttonShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = if (c.isDark) 1.dp else 0.75.dp,
                    color = if (c.isDark) c.hairline else c.cardBorderLight,
                    shape = buttonShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(c.accentSolid)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

/**
 * PDF sub-screen header with bold plum title on start (right in RTL) and circular back button on end (left in RTL).
 */
@Composable
fun WorkiScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    backTestTag: String? = null
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TaskyarSpace.lg, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (onBack != null) {
            WorkiCircleIconButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "بازگشت",
                onClick = onBack,
                testTag = backTestTag
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = c.plumHeadline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailingAction?.invoke()
    }
}

/**
 * Exact 3-segment plum progress bar seen on Create Task (pp. 6 & 24) and Component Sheet (pp. 18 & 36).
 */
@Composable
fun WorkiSegmentProgressBar(
    totalSteps: Int = 3,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(totalSteps) { idx ->
            val filled = idx <= currentStep
            val barColor by animateColorAsState(
                targetValue = if (filled) (if (c.isDark) c.accentSolid else c.accentSolid) else c.toggleTrack,
                animationSpec = tween(220),
                label = "seg_color"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(TaskyarRadius.pill))
                    .background(barColor)
            )
        }
    }
}

/**
 * Exact PDF floating white/dark-plum list row card (icon tile + title/subtitle + chevron) — pp. 1, 2, 4, 5, 7, 14, 18.
 */
@Composable
fun WorkiListRowCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = true,
    iconBg: Color = TaskyarTheme.colors.iconTileBg,
    iconFg: Color = TaskyarTheme.colors.iconTileFg,
    trailing: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(TaskyarRadius.xl)
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier

    Surface(
        modifier = tagged
            .fillMaxWidth()
            .pressScale(interactionSource, 0.985f)
            .workiSoftShadow(shape, elevation = 12.dp),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = workiCardBorder(),
        onClick = onClick,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PlumIconTile(
                icon = icon,
                size = 48.dp,
                cornerRadius = 16.dp,
                containerColor = iconBg,
                iconColor = iconFg
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else if (showChevron) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = c.plumHeadline,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Exact PDF grouped Key-Value card (pp. 6–12, 16, 18, 24–30, 34, 36).
 */
@Composable
fun WorkiKvCard(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    valueHighlightColor: ((Int) -> Color?)? = null,
    elevated: Boolean = true
) {
    val c = TaskyarTheme.colors
    val shape = RoundedCornerShape(TaskyarRadius.xl)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (elevated) it.workiSoftShadow(shape, elevation = 12.dp) else it },
        shape = shape,
        color = containerColor,
        border = workiCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textMuted,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = valueHighlightColor?.invoke(idx) ?: MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Clean elevated title + subtitle header card (TaskDetail pp. 10 & 28) with no empty KV split.
 */
@Composable
fun WorkiTitleCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevated: Boolean = true
) {
    val c = TaskyarTheme.colors
    val shape = RoundedCornerShape(TaskyarRadius.xl)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (elevated) it.workiSoftShadow(shape, elevation = 12.dp) else it },
        shape = shape,
        color = containerColor,
        border = workiCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }
    }
}

/**
 * Floating bottom stacked CTA dock with soft vertical fade scrim (PDF pp. 6, 8, 9, 12, 24, 26, 27, 30).
 */
@Composable
fun WorkiBottomActionDock(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.28f to bg.copy(alpha = 0.88f),
                    0.46f to bg,
                    1.0f to bg
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = 26.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

/**
 * Signature plum-tinted circular monogram avatar seen in Home header (pp. 2, 3, 20, 21).
 */
@Composable
fun UserAvatarBadge(
    displayName: String,
    size: Dp = 44.dp,
    showVerifiedDot: Boolean = false,
    ringAccent: Color = TaskyarSteelBright,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val initial = remember(displayName) {
        displayName.trim().firstOrNull()?.toString() ?: "و"
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(c.accentSolid),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp
                ),
                color = Color.White,
                maxLines = 1
            )
        }
        if (showVerifiedDot) {
            Box(
                modifier = Modifier
                    .size((size.value * 0.25f).coerceAtLeast(9f).dp)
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
    cornerRadius: Dp = TaskyarRadius.md,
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
 * Elevated pill-luxury white / dark-plum card matching the attached PDF aesthetic.
 */
@Composable
fun TaskyarCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.xl),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = if (TaskyarTheme.colors.isDark) TaskyarTheme.colors.hairline else TaskyarTheme.colors.cardBorderLight,
    borderWidth: Dp = if (TaskyarTheme.colors.isDark) 1.dp else 0.75.dp,
    elevation: Dp = 12.dp,
    contentPadding: Dp = TaskyarSpace.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = TaskyarTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .let { if (elevation > 0.dp) it.workiSoftShadow(shape, elevation) else it },
        shape = shape,
        color = containerColor,
        border = if (borderWidth > 0.dp && borderColor != Color.Transparent) BorderStroke(borderWidth, borderColor) else null
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(TaskyarSpace.md),
            content = content
        )
    }
}

/**
 * Rich deep plum gradient hero surface matching Employer Home hero card (pp. 2 & 20).
 */
@Composable
fun TaskyarHeroSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.xxl),
    contentPadding: Dp = 22.dp,
    elevation: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val c = TaskyarTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = c.accentSolid.copy(alpha = if (c.isDark) 0.40f else 0.28f),
                spotColor = c.accentSolid.copy(alpha = if (c.isDark) 0.50f else 0.36f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0.0f to c.heroStart,
                    0.52f to c.heroMid,
                    1.0f to c.heroEnd
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (c.isDark) 0.11f else 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(180f, 0f),
                    radius = 640f
                )
            )
            .border(
                width = if (c.isDark) 1.dp else 0.75.dp,
                color = Color.White.copy(alpha = if (c.isDark) 0.14f else 0.12f),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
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

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(TaskyarRadius.md)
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
 * Exact PDF primary plum pill button (pp. 1, 3, 6–12, 16–18, 19–36).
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
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    val btnShape = RoundedCornerShape(TaskyarRadius.md)
    val isDefaultPlum = containerColor == c.accentSolid
    val active = enabled && !isLoading

    Box(
        modifier = tagModifier
            .pressScale(interactionSource)
            .heightIn(min = height)
            .let {
                if (active) {
                    it.shadow(
                        elevation = 8.dp,
                        shape = btnShape,
                        ambientColor = containerColor.copy(alpha = 0.28f),
                        spotColor = containerColor.copy(alpha = 0.34f)
                    )
                } else it
            }
            .clip(btnShape)
            .background(
                if (!active) Brush.verticalGradient(listOf(c.surfaceMuted, c.surfaceMuted))
                else if (isDefaultPlum) Brush.verticalGradient(listOf(c.primaryButtonTop, c.primaryButtonBottom))
                else Brush.verticalGradient(listOf(containerColor, containerColor))
            )
            .border(
                width = if (active && c.isDark && isDefaultPlum) 0.75.dp else 0.dp,
                color = if (active && c.isDark && isDefaultPlum) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                shape = btnShape
            )
            .clickable(
                enabled = active,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        val fg = if (active) contentColor else c.textMuted
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    Icon(imageVector = trailingIcon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * Exact PDF soft blush secondary pill button ("ثانویه" on pp. 18 & 36, "قواعد استفاده", "سؤال دارم").
 */
@Composable
fun TaskyarSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    borderColor: Color = if (TaskyarTheme.colors.isDark) TaskyarTheme.colors.hairline else Color.Transparent,
    containerColor: Color = TaskyarTheme.colors.secondaryButtonBg,
    contentColor: Color = TaskyarTheme.colors.secondaryButtonFg,
    height: Dp = TaskyarSize.compactButtonHeight,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tagModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(TaskyarRadius.md),
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = TaskyarTheme.colors.surfaceMuted,
            disabledContentColor = TaskyarTheme.colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = tagModifier
            .pressScale(interactionSource)
            .heightIn(min = height)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Exact PDF rounded input field (white in light mode, dark plum-charcoal in dark mode, 20dp radius).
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

    Column(modifier = tagged.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder?.let {
                { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.textMuted) }
            },
            supportingText = supportingText?.let {
                { Text(it, style = MaterialTheme.typography.labelSmall) }
            },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (isError) c.dangerFg else c.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            },
            trailingIcon = trailing,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = c.inputSurface,
                unfocusedContainerColor = c.inputSurface,
                errorContainerColor = c.dangerBg.copy(alpha = 0.25f),
                focusedBorderColor = c.accentSolid,
                unfocusedBorderColor = c.inputBorder,
                errorBorderColor = c.dangerSolid,
                cursorColor = c.accentSolid
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        )
    }
}

/**
 * Exact PDF pill filter chip ("انتخاب‌شده" plum/obsidian, "عادی" white/dark surface, 18dp radius).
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
    val shape = RoundedCornerShape(TaskyarRadius.pill)

    Box(
        modifier = baseMod
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource, 0.96f)
            .let { if (!selected) it.workiSoftShadow(shape, elevation = 6.dp) else it }
            .clip(shape)
            .background(if (selected) selectedBg else MaterialTheme.colorScheme.surface)
            .border(
                width = if (!selected) (if (c.isDark) 1.dp else 0.75.dp) else 0.dp,
                color = if (!selected) (if (c.isDark) c.hairline else c.cardBorderLight) else Color.Transparent,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) selectedFg else c.plumHeadline,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Exact PDF Role Segmented Control (pp. 2, 3, 20, 21):
 * Active tab = solid Espresso Obsidian (Light) or crisp Pearl White (Dark)!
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
    val trackShape = RoundedCornerShape(TaskyarRadius.pill)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(c.toggleTrack)
            .border(
                width = if (c.isDark) 1.dp else 0.5.dp,
                color = if (c.isDark) c.hairline else c.cardBorderLight,
                shape = trackShape
            )
            .padding(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val interactionSource = remember { MutableInteractionSource() }
                val tagMod = if (testTagPrefix != null) {
                    Modifier.testTag("${testTagPrefix}_${option.toString().lowercase()}")
                } else Modifier

                val bg by animateColorAsState(
                    targetValue = if (isSelected) c.toggleActiveBg else Color.Transparent,
                    animationSpec = tween(180),
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) c.toggleActiveFg else MaterialTheme.colorScheme.onSurface,
                    animationSpec = tween(180),
                    label = "seg_fg"
                )

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .let {
                            if (isSelected && !c.isDark) it.shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(TaskyarRadius.pill),
                                ambientColor = c.cardShadowAmbient,
                                spotColor = c.cardShadowSpot
                            ) else it
                        }
                        .then(tagMod),
                    shape = RoundedCornerShape(TaskyarRadius.pill),
                    color = bg,
                    onClick = { onSelect(option) },
                    interactionSource = interactionSource
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelOf(option),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = fg,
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
 * Clean accordion item styled with soft blush icon tiles.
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
                .heightIn(min = 60.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlumIconTile(icon = icon, size = 40.dp, iconSize = 19.dp, cornerRadius = 12.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.plumHeadline
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = c.plumHeadline,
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
                    .padding(start = 52.dp, end = 4.dp, bottom = TaskyarSpace.lg),
                verticalArrangement = Arrangement.spacedBy(TaskyarSpace.sm)
            ) {
                content()
            }
        }
        TaskyarDivider()
    }
}

/**
 * Exact PDF modal dialog matching pages 16–17 (Light) & pages 34–35 (Dark):
 * 28dp rounded white/dark-plum card, bold plum headline, stacked plum & blush pill buttons.
 */
@Composable
fun TaskyarDialog(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    accentColor: Color = TaskyarTheme.colors.plumHeadline,
    accentBg: Color = TaskyarTheme.colors.iconTileBg,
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
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(30.dp),
            color = c.dialogSurface,
            border = if (c.isDark) BorderStroke(1.dp, Color(0xFF443840)) else BorderStroke(0.5.dp, c.cardBorderLight),
            shadowElevation = if (c.isDark) 28.dp else 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (icon != null) {
                        PlumIconTile(icon = icon, size = 44.dp, iconSize = 20.dp, containerColor = accentBg, iconColor = accentColor)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.plumHeadline
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = actions)
            }
        }
    }
}

/**
 * Clean switch row matching the PDF rounded icon aesthetic.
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
    iconTint: Color = TaskyarTheme.colors.plumHeadline,
    iconBg: Color = TaskyarTheme.colors.iconTileBg,
    testTag: String? = null
) {
    val c = TaskyarTheme.colors
    val tagged = if (testTag != null) modifier.testTag(testTag) else modifier
    Row(
        modifier = tagged
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlumIconTile(
            icon = icon,
            size = 40.dp,
            iconSize = 19.dp,
            cornerRadius = 12.dp,
            containerColor = iconBg,
            iconColor = if (enabled) iconTint else c.textMuted
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
                checkedThumbColor = Color.White,
                checkedTrackColor = c.accentSolid,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = c.toggleTrack,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
