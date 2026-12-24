package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TaskyarNavy
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarTheme

/**
 * Standardized icon sizes aligning every screen to one crisp optical rhythm (inspired by Linear / Apple HIG).
 */
object TaskyarIconSize {
    val xs = 14.dp
    val sm = 16.dp
    val md = 19.dp
    val lg = 21.dp
    val xl = 28.dp
}

/**
 * Unified Worki icon registry (Material Symbols Rounded for active/actions + Outlined for inactive nav).
 */
object WorkiIcons {
    val EmployerHomeActive: ImageVector = Icons.Rounded.Dashboard
    val EmployerHomeIdle: ImageVector = Icons.Outlined.Dashboard
    val EmployeeHomeActive: ImageVector = Icons.Rounded.TaskAlt
    val EmployeeHomeIdle: ImageVector = Icons.Outlined.TaskAlt
    val DiscoverActive: ImageVector = Icons.Rounded.Explore
    val DiscoverIdle: ImageVector = Icons.Outlined.Explore
    val CreateActive: ImageVector = Icons.Rounded.AddTask
    val CreateIdle: ImageVector = Icons.Outlined.AddTask
    val InsightsActive: ImageVector = Icons.Rounded.Assessment
    val InsightsIdle: ImageVector = Icons.Outlined.Assessment
    val EarningsActive: ImageVector = Icons.Rounded.AccountBalanceWallet
    val EarningsIdle: ImageVector = Icons.Outlined.AccountBalanceWallet
    val ProfileActive: ImageVector = Icons.Rounded.Person
    val ProfileIdle: ImageVector = Icons.Outlined.PersonOutline
    val EmployerRole: ImageVector = Icons.Rounded.BusinessCenter
    val EmployeeRole: ImageVector = Icons.Rounded.Engineering
}

/**
 * Precision geometric Worki ("W") ledger mark — crisp architectural dual-stroke vector
 * representing two balanced roles (Employer & Employee) inside one unified platform.
 */
@Composable
fun WorkiBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    containerColor: Color? = null,
    strokeColor: Color? = null
) {
    val c = TaskyarTheme.colors
    val bg = containerColor ?: if (c.isDark) Color(0xFF192232) else TaskyarNavy
    val fg = strokeColor ?: Color.White
    val accentDot = if (c.isDark) c.accentFg else Color(0xFF93B4FB)
    val corner = (size.value * 0.27f).dp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(
                width = 1.dp,
                color = if (c.isDark) Color.White.copy(alpha = 0.09f) else Color.Transparent,
                shape = RoundedCornerShape(corner)
            )
            .semantics { contentDescription = "نشان ورکی" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = (w * 0.135f).coerceAtLeast(1.8.dp.toPx())

            // Clean interlocking "W" ledger check-stroke
            val path = Path().apply {
                moveTo(w * 0.06f, h * 0.24f)
                lineTo(w * 0.28f, h * 0.78f)
                lineTo(w * 0.50f, h * 0.36f)
                lineTo(w * 0.72f, h * 0.78f)
                lineTo(w * 0.94f, h * 0.24f)
            }
            drawPath(
                path = path,
                color = fg,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Precision apex dot signifying independent status verification
            drawCircle(
                color = accentDot,
                radius = strokeWidth * 0.62f,
                center = Offset(w * 0.50f, h * 0.11f)
            )
        }
    }
}
