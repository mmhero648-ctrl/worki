package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarTheme

data class FloatingBarTabItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val idleIcon: ImageVector,
    val badgeCount: Int = 0
)

/**
 * Custom smooth concave Bézier notched stadium shape matching PDF Pages 2, 3, 5, 20, 21, 23.
 */
class WorkiNotchedBarShape(
    private val cornerRadiusDp: Dp = 32.dp,
    private val notchWidthDp: Dp = 88.dp,
    private val notchDepthDp: Dp = 33.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val r = with(density) { cornerRadiusDp.toPx() }.coerceAtMost(size.height / 2f)
        val nw = with(density) { notchWidthDp.toPx() }
        val nd = with(density) { notchDepthDp.toPx() }
        val cx = size.width / 2f
        val left = cx - nw / 2f
        val right = cx + nw / 2f

        val path = Path().apply {
            // Top-left rounded corner
            moveTo(0f, r)
            cubicTo(0f, r * 0.45f, r * 0.45f, 0f, r, 0f)
            // Straight to notch start
            lineTo(left, 0f)
            // Smooth concave cradle curve down and back up
            cubicTo(
                left + nw * 0.22f, 0f,
                cx - nw * 0.26f, nd,
                cx, nd
            )
            cubicTo(
                cx + nw * 0.26f, nd,
                right - nw * 0.22f, 0f,
                right, 0f
            )
            // Straight to top-right rounded corner
            lineTo(size.width - r, 0f)
            cubicTo(size.width - r * 0.45f, 0f, size.width, r * 0.45f, size.width, r)
            // Right edge
            lineTo(size.width, size.height - r)
            cubicTo(size.width, size.height - r * 0.45f, size.width - r * 0.45f, size.height, size.width - r, size.height)
            // Bottom edge
            lineTo(r, size.height)
            cubicTo(r * 0.45f, size.height, 0f, size.height - r * 0.45f, 0f, size.height - r)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Signature floating notched pill bottom bar with centered deep-plum "+" FAB.
 * Matches Light (pp. 2, 3, 5) and Dark (pp. 20, 21, 23) PDF references.
 */
@Composable
fun WorkiCurvedFloatingBar(
    items: List<FloatingBarTabItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    require(items.size == 4) { "WorkiCurvedFloatingBar expects exactly 4 items." }
    val c = TaskyarTheme.colors
    val barShape = remember { WorkiNotchedBarShape() }
    val fabInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(96.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Notched pill bar background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .shadow(
                        elevation = if (c.isDark) 22.dp else 20.dp,
                        shape = barShape,
                        ambientColor = c.cardShadowAmbient,
                        spotColor = c.cardShadowSpot
                    )
                    .clip(barShape)
                    .background(c.dockSurface)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outline = barShape.createOutline(size, layoutDirection, this)
                    if (outline is Outline.Generic) {
                        drawPath(
                            path = outline.path,
                            color = c.dockBorder,
                            style = Stroke(width = (if (c.isDark) 1.dp else 0.75.dp).toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // First pair (start side in RTL: خانه, کارهای من)
                    CurvedBarTab(
                        item = items[0],
                        selected = items[0].id == selectedId,
                        onClick = { onSelect(items[0].id) },
                        modifier = Modifier.weight(1f)
                    )
                    CurvedBarTab(
                        item = items[1],
                        selected = items[1].id == selectedId,
                        onClick = { onSelect(items[1].id) },
                        modifier = Modifier.weight(1f)
                    )

                    // Center cradle space for the floating "+" FAB
                    Spacer(modifier = Modifier.width(68.dp))

                    // Second pair (end side in RTL: پیام‌ها, پروفایل)
                    CurvedBarTab(
                        item = items[2],
                        selected = items[2].id == selectedId,
                        onClick = { onSelect(items[2].id) },
                        modifier = Modifier.weight(1f)
                    )
                    CurvedBarTab(
                        item = items[3],
                        selected = items[3].id == selectedId,
                        onClick = { onSelect(items[3].id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Floating elevated deep-plum gradient "+" FAB nestled into the curved dip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 1.dp)
                    .size(58.dp)
                    .pressScale(fabInteraction, 0.93f)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = c.accentSolid.copy(alpha = 0.42f),
                        spotColor = c.accentSolid.copy(alpha = 0.56f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(c.fabGradientTop, c.fabGradientBottom)
                        )
                    )
                    .clickable(
                        interactionSource = fabInteraction,
                        indication = androidx.compose.material3.ripple(bounded = true),
                        role = Role.Button,
                        onClick = onFabClick
                    )
                    .testTag("nav_fab_create"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "ثبت درخواست تازه",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun CurvedBarTab(
    item: FloatingBarTabItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) c.dockActiveBg else Color.Transparent,
        animationSpec = tween(TaskyarMotion.durationShort),
        label = "bar_tab_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) c.dockActiveFg else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(TaskyarMotion.durationShort),
        label = "bar_tab_fg"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("nav_tab_${item.id.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.idleIcon,
            contentDescription = item.label,
            tint = fg,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
