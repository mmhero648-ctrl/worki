package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.WorkiBrandMark
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val c = TaskyarTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Dual-brand hairline rule symbolizing Employer (copper) + Employee (indigo)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(c.copperFg)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(c.accentFg)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // ── Editorial Masthead ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WorkiBrandMark(size = 38.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "ورکی",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Worki",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(TaskyarRadius.pill))
                            .background(c.surfaceMuted)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "یک حساب · دو نقش",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // ── Display Headline & Artwork with Subtle Bottom Gradient Scrim ──
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "بازار شفاف سپردن کار و کسب درآمد",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "هر کس می‌تواند کاری تعریف کند، مجری مناسب را پیدا کند و خودش هم از انجام کار دیگران پول بگیرد — با توافق شفاف، تسویهٔ مرحله‌ای و بدون غافلگیری.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(192.dp)
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(TaskyarRadius.lg))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_taskyar),
                            contentDescription = "فضای کار ورکی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.14f),
                                            Color.Black.copy(alpha = 0.68f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(c.successFg)
                                )
                                Text(
                                    text = "توافق نسخه‌دار · تسویهٔ مستقل هر مرحله",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "۳ حالت کاری",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }
                }

                // ── Color-Capped Dual-Workspace Bento Preview ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WorkspacePreviewTile(
                        icon = Icons.Rounded.BusinessCenter,
                        roleTitle = "کارفرما",
                        tabsPreview = "میز کار · سپردن · اقتصاد",
                        summary = "تعریف شفاف کار و تأیید تحویل",
                        accent = c.copperFg,
                        tintBg = c.copperBg,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    WorkspacePreviewTile(
                        icon = Icons.Rounded.Engineering,
                        roleTitle = "مجری",
                        tabsPreview = "کارهای من · کشف کار · درآمد",
                        summary = "مشاهدهٔ خالص ساعتی پیش از پذیرش",
                        accent = c.accentFg,
                        tintBg = c.accentBg,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                // ── Open Hairline-Divided 3-Mode Numbered Showcase ──
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "سه روش انجام کار",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.textMuted,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    TaskyarDivider()
                    EditorialModeRow("۰۱", "آنلاین", "فایل فروش ۲۰ محصول را آماده کن.", "فایل قابل بررسی")
                    TaskyarDivider()
                    EditorialModeRow("۰۲", "حضوری", "موجودی سه شعبه را بررسی کن.", "گزارش هر مراجعه")
                    TaskyarDivider()
                    EditorialModeRow("۰۳", "ترکیبی", "از عکاسی تا کاتالوگ را هماهنگ کن.", "دستمزد مستقل هر مرحله")
                    TaskyarDivider()
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // ── Grounded Sticky Sign-In Action Dock ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskyarDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    TaskyarCalloutCard(
                        title = "خطا در ورود",
                        body = errorMessage.orEmpty(),
                        isDanger = true
                    )
                }

                TaskyarPrimaryButton(
                    text = "ورود با حساب گوگل",
                    icon = Icons.AutoMirrored.Rounded.Login,
                    isLoading = isLoading,
                    height = 52.dp,
                    testTag = "google_sign_in_button",
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { isLoading = false }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "بگو چه نتیجه‌ای می‌خواهی، تا چه زمانی و با چه بودجه‌ای. همه‌چیز در یک حساب ذخیره می‌شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }
    }
}

@Composable
private fun WorkspacePreviewTile(
    icon: ImageVector,
    roleTitle: String,
    tabsPreview: String,
    summary: String,
    accent: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = tintBg.copy(alpha = 0.50f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = roleTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tabsPreview,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
        }
    }
}

@Composable
private fun EditorialModeRow(
    index: String,
    mode: String,
    example: String,
    proof: String
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = index,
            style = MaterialTheme.typography.labelLarge.tabularNums().copy(fontWeight = FontWeight.Bold),
            color = c.accentFg,
            modifier = Modifier
                .width(24.dp)
                .padding(top = 1.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mode,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = proof,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
            Text(
                text = example,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
