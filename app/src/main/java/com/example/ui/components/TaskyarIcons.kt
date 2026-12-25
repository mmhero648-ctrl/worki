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
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TaskyarTheme

/**
 * Standardized optical icon sizes matching the attached PDF component sheet (pp. 18 & 36).
 */
object TaskyarIconSize {
    val xs = 14.dp
    val sm = 17.dp
    val md = 20.dp
    val lg = 22.dp
    val xl = 28.dp
}

/**
 * Unified Worki icon registry (outlined rounded aesthetic matching PDF pp. 18 & 36).
 */
object WorkiIcons {
    val HomeActive: ImageVector = Icons.Rounded.Home
    val HomeIdle: ImageVector = Icons.Outlined.Home
    val TasksActive: ImageVector = Icons.Rounded.FormatListBulleted
    val TasksIdle: ImageVector = Icons.Outlined.FormatListBulleted
    val MessagesActive: ImageVector = Icons.Rounded.ChatBubble
    val MessagesIdle: ImageVector = Icons.Outlined.ChatBubbleOutline
    val ProfileActive: ImageVector = Icons.Rounded.Person
    val ProfileIdle: ImageVector = Icons.Outlined.PersonOutline

    val Plus: ImageVector = Icons.Rounded.Add
    val Doc: ImageVector = Icons.Outlined.Description
    val DocFilled: ImageVector = Icons.Rounded.Description
    val Shield: ImageVector = Icons.Outlined.Shield
    val ShieldFilled: ImageVector = Icons.Rounded.Shield
    val Bell: ImageVector = Icons.Outlined.Notifications
    val BellFilled: ImageVector = Icons.Rounded.Notifications
    val Mic: ImageVector = Icons.Rounded.Mic
    val Camera: ImageVector = Icons.Rounded.PhotoCamera
    val Video: ImageVector = Icons.Outlined.Videocam
    val Play: ImageVector = Icons.Rounded.PlayArrow
    val Wallet: ImageVector = Icons.Outlined.Payments

    // Backwards-compatible aliases for existing tabs
    val EmployerHomeActive: ImageVector = Icons.Rounded.Home
    val EmployerHomeIdle: ImageVector = Icons.Outlined.Home
    val EmployeeHomeActive: ImageVector = Icons.Rounded.Home
    val EmployeeHomeIdle: ImageVector = Icons.Outlined.Home
    val DiscoverActive: ImageVector = Icons.Rounded.Explore
    val DiscoverIdle: ImageVector = Icons.Outlined.Explore
    val CreateActive: ImageVector = Icons.Rounded.AddTask
    val CreateIdle: ImageVector = Icons.Outlined.AddTask
    val InsightsActive: ImageVector = Icons.Rounded.Assessment
    val InsightsIdle: ImageVector = Icons.Outlined.Assessment
    val EarningsActive: ImageVector = Icons.Rounded.AccountBalanceWallet
    val EarningsIdle: ImageVector = Icons.Outlined.AccountBalanceWallet
    val EmployerRole: ImageVector = Icons.Rounded.BusinessCenter
    val EmployeeRole: ImageVector = Icons.Rounded.Engineering
}

/**
 * Worki brand mark matching Page 1 & Page 19 of the attached PDF:
 * Deep plum rounded square with crisp white outlined agreement document glyph.
 */
@Composable
fun WorkiBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    containerColor: Color? = null,
    strokeColor: Color? = null
) {
    val c = TaskyarTheme.colors
    val bg = containerColor ?: c.accentSolid
    val fg = strokeColor ?: Color.White
    val corner = (size.value * 0.34f).dp

    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = c.accentSolid.copy(alpha = 0.25f),
                spotColor = c.accentSolid.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                if (containerColor != null) Brush.verticalGradient(listOf(bg, bg))
                else Brush.verticalGradient(listOf(c.primaryButtonTop, c.primaryButtonBottom))
            )
            .border(
                width = if (c.isDark) 1.dp else 0.5.dp,
                color = Color.White.copy(alpha = if (c.isDark) 0.14f else 0.12f),
                shape = shape
            )
            .semantics { contentDescription = "نشان ورکی" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Description,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}
