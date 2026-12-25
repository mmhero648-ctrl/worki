package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.ExecutionMode
import com.example.ui.components.PlumIconTile
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarCard
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarSegmentedControl
import com.example.ui.components.TaskyarSwitchRow
import com.example.ui.components.WorkiListRowCard
import com.example.ui.components.WorkiScreenHeader
import com.example.ui.state.AccountRole
import com.example.ui.state.AppSettings
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    isCloudSynced: Boolean,
    feedbackCount: Int,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSwitchRole: (AccountRole) -> Unit,
    onUpdateSettings: (notice: String?, transform: (AppSettings) -> AppSettings) -> Unit,
    onClearFeedback: () -> Unit,
    onResetLocalDemo: () -> Unit,
    onConnectGoogleClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onOpenHelp: () -> Unit = {}
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val activeRole = LocalAccountRole.current

    var showClearFeedbackDialog by remember { mutableStateOf(false) }
    var showResetDemoDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── PDF-exact header with squircle back button & bold plum headline ──
        WorkiScreenHeader(
            title = "تنظیمات برنامه",
            subtitle = "تم، نمایش، اعلان‌ها، حریم خصوصی و پیش‌فرض‌های کاری",
            onBack = onBack,
            backTestTag = "settings_back_button"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = TaskyarSpace.lg,
                end = TaskyarSpace.lg,
                top = 6.dp,
                bottom = 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 1. Appearance & Visual Theme Swatches ──
            item(key = "sec_appearance", contentType = "settings_group") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader("ظاهر و نمایش")
                    TaskyarCard(contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                ThemeSwatchTile(
                                    mode = mode,
                                    selected = themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                        TaskyarDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            TaskyarSwitchRow(
                                title = "ارقام فارسی در مبالغ و آمارها",
                                subtitle = "پیش‌نمایش: ${settings.formatMoney(350_000)}",
                                icon = Icons.Rounded.Translate,
                                checked = settings.persianDigits,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        if (enabled) "نمایش ارقام فارسی فعال شد." else "نمایش ارقام انگلیسی فعال شد."
                                    ) { it.copy(persianDigits = enabled) }
                                },
                                testTag = "setting_persian_digits"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "نمایش فشردهٔ مبالغ در کارت‌ها",
                                subtitle = if (settings.compactAmounts) "نمونه: ${settings.formatMoney(350_000)} (فشرده)" else "نمونه: ${settings.formatMoney(350_000)} (کامل)",
                                icon = Icons.Rounded.AttachMoney,
                                checked = settings.compactAmounts,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        if (enabled) "نمایش فشردهٔ مبالغ فعال شد." else "نمایش کامل مبالغ فعال شد."
                                    ) { it.copy(compactAmounts = enabled) }
                                },
                                testTag = "setting_compact_amounts"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "کاهش حرکت و انیمیشن‌ها",
                                subtitle = "خاموش کردن نقاط تپنده، انیمیشن فشردن و گذارهای بلند",
                                icon = Icons.Rounded.Animation,
                                checked = settings.reduceMotion,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        if (enabled) "حالت کاهش حرکت فعال شد." else "انیمیشن‌های کامل فعال شدند."
                                    ) { it.copy(reduceMotion = enabled) }
                                },
                                testTag = "setting_reduce_motion"
                            )
                        }
                    }
                }
            }

            // ── 2. Notifications Preferences ──
            item(key = "sec_notifications", contentType = "settings_group") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsSectionHeader("اعلان‌ها و یادآورها")
                        Text("ذخیرهٔ محلی", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    }
                    TaskyarCard(contentPadding = 16.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            TaskyarSwitchRow(
                                title = "به‌روزرسانی وضعیت کارها",
                                subtitle = "یادآور تغییر وضعیت اجرا، تحویل و تأیید مرحله",
                                icon = Icons.Rounded.WorkHistory,
                                checked = settings.notifyTaskUpdates,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(null) { it.copy(notifyTaskUpdates = enabled) }
                                },
                                testTag = "setting_notify_tasks"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "پیشنهادهای هم‌تراز در کشف کار",
                                subtitle = "نمایش یادآور برای فرصت‌های سازگار با کف درآمد شما",
                                icon = Icons.Rounded.SwapHoriz,
                                checked = settings.notifyProposalAlerts,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(null) { it.copy(notifyProposalAlerts = enabled) }
                                },
                                testTag = "setting_notify_proposals"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "یادآور تسویه و تأیید نسخهٔ توافق",
                                subtitle = "یادآور برای پرونده‌های آمادهٔ تسویه یا دارای تغییر باز",
                                icon = Icons.Rounded.Payments,
                                checked = settings.notifySettlementReminders,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(null) { it.copy(notifySettlementReminders = enabled) }
                                },
                                testTag = "setting_notify_settlement"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "هشدارهای ایمنی و توقف فوری",
                                subtitle = "توصیه می‌شود روشن بماند تا گزارش‌های حساس در اولویت باشند",
                                icon = Icons.Rounded.Shield,
                                checked = settings.notifySafetyAlerts,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        if (!enabled) "یادآور ایمنی خاموش شد؛ دکمهٔ توقف اضطراری همچنان داخل پرونده فعال است." else null
                                    ) { it.copy(notifySafetyAlerts = enabled) }
                                },
                                testTag = "setting_notify_safety"
                            )
                        }
                    }
                }
            }

            // ── 3. Privacy & Workflow Defaults ──
            item(key = "sec_defaults", contentType = "settings_group") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader("حریم خصوصی و پیش‌فرض‌های کاری")
                    TaskyarCard(contentPadding = 16.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            TaskyarSwitchRow(
                                title = "حفظ محدودهٔ تقریبی پیش از توافق",
                                subtitle = "مخفی‌کردن نشانی دقیق یا محدوده تا پیش از مرحلهٔ «آمادهٔ شروع»",
                                icon = Icons.Rounded.LocationOff,
                                checked = settings.hideLocationBeforeAgreement,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        if (enabled) "محدوده پیش از توافق محافظت می‌شود." else "محدودهٔ کار در همهٔ وضعیت‌ها نمایش داده می‌شود."
                                    ) { it.copy(hideLocationBeforeAgreement = enabled) }
                                },
                                testTag = "setting_hide_location"
                            )
                            TaskyarDivider()
                            TaskyarSwitchRow(
                                title = "باز کردن خودکار اقتصاد هر فرصت",
                                subtitle = "نمایش بازِ جزئیات کارمزد و خالص ساعتی در کارت‌های «کشف کار»",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                checked = settings.autoExpandEconomics,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(null) { it.copy(autoExpandEconomics = enabled) }
                                },
                                testTag = "setting_auto_expand_economics"
                            )
                            TaskyarDivider()
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("نقش فعال حساب", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                TaskyarSegmentedControl(
                                    options = AccountRole.entries,
                                    selected = activeRole,
                                    labelOf = { it.labelFa },
                                    onSelect = onSwitchRole,
                                    testTagPrefix = "settings_role"
                                )
                            }
                            TaskyarDivider()
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("مسیر پیش‌فرض در سپردن کار جدید", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                TaskyarSegmentedControl(
                                    options = ExecutionMode.entries,
                                    selected = settings.defaultExecutionMode,
                                    labelOf = { it.labelFa },
                                    onSelect = { mode ->
                                        onUpdateSettings("مسیر پیش‌فرض ثبت کار روی «${mode.labelFa}» تنظیم شد.") {
                                            it.copy(defaultExecutionMode = mode)
                                        }
                                    },
                                    testTagPrefix = "settings_default_mode"
                                )
                            }
                        }
                    }
                }
            }

            // ── 4. Workspace & Account Management ──
            item(key = "sec_workspace", contentType = "settings_group") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionHeader("فضای کار و حساب")
                    TaskyarCard(contentPadding = 16.dp) {
                        TaskyarCalloutCard(
                            title = if (isCloudSynced) "حساب گوگل متصل است" else "حالت فضای کار محلی",
                            body = if (isCloudSynced) {
                                "پرونده‌ها و اختلاف‌ها با ابر همگام می‌شوند؛ تنظیمات ظاهر، اعلان و پیش‌فرض‌ها محلی روی همین دستگاه ذخیره می‌شوند."
                            } else {
                                "تمام پرونده‌ها و تنظیمات فعلاً روی همین دستگاه ذخیره می‌شوند. با اتصال حساب گوگل می‌توانید همگام‌سازی ابری را فعال کنید."
                            }
                        )

                        if (isCloudSynced) {
                            TaskyarSecondaryButton(
                                text = "خروج از حساب گوگل",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                borderColor = c.dangerBorder,
                                contentColor = c.dangerFg,
                                onClick = { showSignOutDialog = true },
                                testTag = "settings_sign_out_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            TaskyarPrimaryButton(
                                text = "اتصال حساب گوگل و همگام‌سازی ابری",
                                icon = Icons.Rounded.CloudUpload,
                                height = 52.dp,
                                onClick = onConnectGoogleClick,
                                testTag = "settings_connect_google_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        TaskyarDivider()
                        SettingsDangerRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "پاک‌سازی تاریخچهٔ محلی بازخوردها",
                            subtitle = "تعداد ثبت‌شده: ${settings.toDisplayDigits(feedbackCount.toString())} مورد",
                            enabled = feedbackCount > 0,
                            onClick = { showClearFeedbackDialog = true },
                            testTag = "settings_clear_feedback"
                        )
                        if (!isCloudSynced) {
                            TaskyarDivider()
                            SettingsDangerRow(
                                icon = Icons.Rounded.RestartAlt,
                                title = "بازنشانی فضای کار محلی",
                                subtitle = "حذف تغییرات محلی و بارگذاری مجدد ۳ نمونهٔ پیش‌فرض",
                                enabled = true,
                                onClick = { showResetDemoDialog = true },
                                testTag = "settings_reset_local"
                            )
                        }
                    }
                }
            }

            // ── 5. Help Shortcut (PDF WorkiListRowCard) ──
            item(key = "sec_help", contentType = "settings_group") {
                WorkiListRowCard(
                    title = "راهنمای جامع ورکی",
                    subtitle = "آشنایی گام‌به‌گام با نقش‌ها، توافق‌نامه و وضعیت‌های مستقل",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    onClick = onOpenHelp,
                    testTag = "settings_open_help_row"
                )
            }

            item(key = "settings_footer", contentType = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "ورکی (Worki) • نسخهٔ ${settings.toDisplayDigits("1.0")}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "تنظیمات این صفحه به‌صورت محلی روی دستگاه ذخیره می‌شوند.",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
            }
        }
    }

    if (showClearFeedbackDialog) {
        TaskyarDialog(
            title = "پاک‌سازی تاریخچهٔ بازخوردها",
            subtitle = "این عمل قابل بازگشت نیست",
            icon = Icons.Rounded.DeleteSweep,
            accentColor = c.warningFg,
            accentBg = c.warningBg,
            onDismiss = { showClearFeedbackDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بله، پاک کن",
                    containerColor = c.warningSolid,
                    contentColor = Color.White,
                    onClick = { showClearFeedbackDialog = false; onClearFeedback() },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showClearFeedbackDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Text(
                text = "تمام پیشنهادها، سؤال‌ها و دلایل رد ثبت‌شده در حافظهٔ محلی پاک می‌شوند.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showResetDemoDialog) {
        TaskyarDialog(
            title = "بازنشانی فضای کار محلی",
            subtitle = "جایگزینی با ۳ نمونهٔ ورکی",
            icon = Icons.Rounded.RestartAlt,
            accentColor = c.dangerFg,
            accentBg = c.dangerBg,
            onDismiss = { showResetDemoDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بازنشانی کن",
                    containerColor = c.dangerSolid,
                    contentColor = Color.White,
                    onClick = { showResetDemoDialog = false; onResetLocalDemo() },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showResetDemoDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Text(
                text = "تمام پرونده‌ها، اختلاف‌ها و بازخوردهای محلی پاک شده و ۳ پروندهٔ نمونهٔ اولیه دوباره ساخته می‌شوند. تنظیمات ظاهری و نقش فعال شما حفظ می‌شوند.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showSignOutDialog) {
        TaskyarDialog(
            title = "خروج از حساب گوگل",
            subtitle = "ادامه روی فضای کار محلی",
            icon = Icons.AutoMirrored.Rounded.Logout,
            accentColor = c.dangerFg,
            accentBg = c.dangerBg,
            onDismiss = { showSignOutDialog = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بله، خارج شو",
                    containerColor = c.dangerSolid,
                    contentColor = Color.White,
                    onClick = { showSignOutDialog = false; onSignOutClick() },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(text = "انصراف", onClick = { showSignOutDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        ) {
            Text(
                text = "داده‌های ابری در حساب گوگل باقی می‌مانند و برنامه به فضای کار محلی همین دستگاه بازمی‌گردد.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThemeSwatchTile(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val lightBg = Color(0xFFF7F4F6)
    val darkBg = Color(0xFF130E12)
    val lightCard = Color(0xFFFFFFFF)
    val darkCard = Color(0xFF211A1F)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = if (selected) c.iconTileBg else c.surfaceMuted.copy(alpha = 0.55f),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) c.accentSolid else c.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
            ) {
                when (mode) {
                    ThemeMode.LIGHT -> Box(
                        Modifier
                            .fillMaxSize()
                            .background(lightBg)
                            .padding(6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.fillMaxWidth(0.65f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF510032)))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(5.dp)).background(lightCard))
                        }
                    }
                    ThemeMode.DARK -> Box(
                        Modifier
                            .fillMaxSize()
                            .background(darkBg)
                            .padding(6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.fillMaxWidth(0.65f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF8C0C54)))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(5.dp)).background(darkCard))
                        }
                    }
                    ThemeMode.SYSTEM -> Row(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxSize().background(lightBg)) {
                            Box(
                                Modifier
                                    .padding(4.dp)
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(lightCard)
                                    .align(Alignment.BottomCenter)
                            )
                        }
                        Box(Modifier.weight(1f).fillMaxSize().background(darkBg)) {
                            Box(
                                Modifier
                                    .padding(4.dp)
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(darkCard)
                                    .align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (selected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = c.accentFg, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = mode.labelFa,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) c.accentFg else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TaskyarTheme.colors.plumHeadline,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun SettingsDangerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlumIconTile(
            icon = icon,
            size = 40.dp,
            iconSize = 19.dp,
            cornerRadius = 12.dp,
            containerColor = if (enabled) c.dangerBg else c.surfaceMuted,
            iconColor = if (enabled) c.dangerFg else c.textMuted
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) c.dangerFg else c.textMuted
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted
            )
        }
    }
}
