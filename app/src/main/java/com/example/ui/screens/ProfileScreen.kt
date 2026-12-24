package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneLocked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DisputeRecord
import com.example.data.ExecutionStatus
import com.example.data.ProposalFeedback
import com.example.data.TaskRecord
import com.example.data.UserProfile
import com.example.data.executorLevelLabel
import com.example.data.requesterLevelLabel
import com.example.ui.DataState
import com.example.ui.components.ContextualHintStrip
import com.example.ui.components.StatusPill
import com.example.ui.components.TaskyarAccordion
import com.example.ui.components.TaskyarDialog
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTabBar
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.WorkiIcons
import com.example.ui.components.pressScale
import com.example.ui.state.AccountRole
import com.example.ui.state.AppSettings
import com.example.ui.state.LocalAccountRole
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarMotion
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

enum class ProfileHubTab(val labelFa: String) {
    PROFILE("پروفایل"),
    INSIGHTS("اقتصاد و پایلوت")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    tasksState: DataState<List<TaskRecord>>,
    disputesState: DataState<List<DisputeRecord>>,
    feedbackList: List<ProposalFeedback>,
    isCloudSynced: Boolean,
    initialSection: ProfileHubTab = ProfileHubTab.PROFILE,
    onSwitchRole: (AccountRole) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit = {},
    onConnectGoogleClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSaveProfile: (name: String, untilHour: Int, minHourlyToman: Int, skills: List<String>, city: String, bio: String, phoneHint: String) -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    val activeRole = LocalAccountRole.current
    val roleSolid = if (activeRole == AccountRole.EMPLOYER) c.copperSolid else c.accentSolid
    val roleFg = if (activeRole == AccountRole.EMPLOYER) c.copperFg else c.accentFg

    var activeSection by remember { mutableStateOf(initialSection) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    val tasks = remember(tasksState) { (tasksState as? DataState.Success)?.data ?: emptyList() }
    val employerStats = remember(tasks, profile) {
        val posted = tasks.count { it.roleContext == "REQUESTER" }
        val waitingReview = tasks.count {
            it.roleContext == "REQUESTER" &&
                (it.executionEnum == ExecutionStatus.DELIVERY_REVIEW || it.pendingChangeNote.isNotBlank())
        }
        Triple(profile?.settledInTimeCount ?: 8, posted, waitingReview)
    }

    // Profile editor form state
    var editorExpanded by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(profile?.displayName ?: "مریم رضایی") }
    var cityInput by remember { mutableStateOf(settings.userCity) }
    var bioInput by remember { mutableStateOf(settings.userBio) }
    var phoneHintInput by remember { mutableStateOf(settings.userPhoneHint) }
    var untilHourInput by remember { mutableStateOf((profile?.availableUntilHour ?: 21).toString()) }
    var minHourlyInput by remember { mutableStateOf((profile?.minHourlyToman ?: 120_000L).toString()) }
    var editableSkills by remember { mutableStateOf(profile?.skills ?: listOf("فایل فروش", "اکسل", "عکاسی محصول", "زیرنویس")) }
    var newSkillText by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var hourError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(profile, settings.userCity, settings.userBio, settings.userPhoneHint) {
        profile?.let {
            nameInput = it.displayName
            untilHourInput = it.availableUntilHour.toString()
            minHourlyInput = it.minHourlyToman.toString()
            if (it.skills.isNotEmpty()) editableSkills = it.skills
        }
        cityInput = settings.userCity
        bioInput = settings.userBio
        phoneHintInput = settings.userPhoneHint
    }

    val saveCurrentProfile: () -> Unit = {
        val trimmedName = nameInput.trim()
        val parsedHour = untilHourInput.toIntOrNull()
        val parsedMinHourly = minHourlyInput.toIntOrNull()?.coerceAtLeast(0) ?: 0
        nameError = if (trimmedName.length < 2) "نام نمایشی باید حداقل ۲ حرف باشد." else null
        hourError = if (parsedHour == null || parsedHour !in 10..23) "ساعت باید بین ۱۰ تا ۲۳ باشد." else null
        if (nameError == null && hourError == null) {
            onSaveProfile(
                trimmedName,
                parsedHour!!,
                parsedMinHourly,
                editableSkills.take(12),
                cityInput.trim().ifBlank { "تهران" },
                bioInput.trim(),
                phoneHintInput.trim().ifBlank { "تماس فقط پس از توافق دوطرفه" }
            )
            editorExpanded = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Full-bleed Role-Accented Top Bar ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(roleSolid)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.lg, end = TaskyarSpace.xs, top = 10.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (activeSection == ProfileHubTab.PROFILE) "پروفایل کاربری" else "اقتصاد و کارنامه",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeSection == ProfileHubTab.PROFILE) "حساب دو‌نقشی ورکی و اعتبار مستقل" else "حاشیهٔ سود واقعی و سنجهٔ پایلوت",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenHelp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "راهنمای ورکی",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "تنظیمات برنامه",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            TaskyarTabBar(
                tabs = ProfileHubTab.entries,
                selected = activeSection,
                labelOf = { it.labelFa },
                onSelect = { activeSection = it },
                testTagPrefix = "profile_hub_tab"
            )
        }

        AnimatedContent(
            targetState = activeSection,
            transitionSpec = {
                if (settings.reduceMotion) {
                    fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                } else {
                    fadeIn(tween(TaskyarMotion.durationMedium)) togetherWith fadeOut(tween(TaskyarMotion.durationShort))
                }
            },
            label = "profile_hub_switch",
            modifier = Modifier.weight(1f)
        ) { section ->
            if (section == ProfileHubTab.INSIGHTS) {
                InsightsAnalyticsFeed(
                    tasksState = tasksState,
                    disputesState = disputesState,
                    feedbackList = feedbackList
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = TaskyarSpace.dockClearance)
                ) {
                    // ── 1. Full-Bleed Identity Masthead ──
                    item(key = "member_pass", contentType = "identity") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    UserAvatarBadge(
                                        displayName = profile?.displayName ?: "مریم رضایی",
                                        size = 60.dp,
                                        showVerifiedDot = isCloudSynced,
                                        ringAccent = roleFg
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = profile?.displayName ?: "مریم رضایی",
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            StatusPill(
                                                label = activeRole.badgeFa,
                                                containerColor = if (activeRole == AccountRole.EMPLOYER) c.copperBg else c.accentBg,
                                                contentColor = roleFg,
                                                showDot = true
                                            )
                                            if (settings.userCity.isNotBlank()) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.LocationOn,
                                                        contentDescription = null,
                                                        tint = c.textMuted,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = settings.userCity,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = c.textMuted,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (settings.userBio.isNotBlank()) {
                                    Text(
                                        text = settings.userBio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // 3-Cell Identity Status Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(TaskyarRadius.sm))
                                        .background(c.surfaceMuted.copy(alpha = 0.7f))
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IdentityMiniCell(
                                        label = "کارفرما",
                                        value = requesterLevelLabel(profile?.requesterLevel ?: 1),
                                        accent = c.copperFg,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalHairline()
                                    IdentityMiniCell(
                                        label = "مجری",
                                        value = executorLevelLabel(profile?.executorLevel ?: 2),
                                        accent = c.accentFg,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalHairline()
                                    IdentityMiniCell(
                                        label = "آزاد تا",
                                        value = "ساعت ${settings.toDisplayDigits((profile?.availableUntilHour ?: 21).toString())}",
                                        accent = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(0.85f)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.PhoneLocked,
                                        contentDescription = null,
                                        tint = if (isCloudSynced) c.successFg else c.textMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isCloudSynced) "همگام‌سازی ابری فعال" else "ذخیره‌سازی محلی روی دستگاه",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TaskyarDivider()
                        }
                    }

                    // ── 2. Dual-Role Account Switcher ──
                    item(key = "role_switcher", contentType = "switcher") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AccountRoleSwitcherCard(
                                activeRole = activeRole,
                                onSwitchRole = onSwitchRole
                            )
                            ContextualHintStrip(
                                title = "تفاوت کارفرما و مجری در یک حساب",
                                body = "با تغییر نقش، منوی پایین، اولویت خانه، شاخص‌ها و پیشنهادها جابه‌جا می‌شوند؛ اما سابقهٔ پرداخت و اجرای هر نقش مستقل ذخیره می‌ماند.",
                                actionLabel = "راهنمای نقش‌ها",
                                onActionClick = onOpenHelp
                            )
                        }
                    }

                    // ── 3. Distinct Role Metrics Section ──
                    item(key = "role_stats", contentType = "stats") {
                        RoleMetricsBento(
                            activeRole = activeRole,
                            profile = profile,
                            settings = settings,
                            employerStats = employerStats
                        )
                    }

                    // ── 4. Skills & Contact Privacy Section ──
                    item(key = "skills_card", contentType = "skills") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TaskyarSpace.lg, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Text(
                                        "مهارت‌ها و حریم تماس",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${settings.toDisplayDigits(editableSkills.size.toString())} مهارت",
                                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                                    color = c.textMuted
                                )
                            }

                            if (editableSkills.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    editableSkills.forEach { skill ->
                                        Surface(
                                            shape = RoundedCornerShape(TaskyarRadius.pill),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, c.hairline)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clickable {
                                                        val updated = editableSkills.filterNot { it == skill }
                                                        editableSkills = updated
                                                        onSaveProfile(
                                                            profile?.displayName ?: nameInput,
                                                            profile?.availableUntilHour ?: 21,
                                                            (profile?.minHourlyToman ?: 120_000L).toInt(),
                                                            updated,
                                                            settings.userCity,
                                                            settings.userBio,
                                                            settings.userPhoneHint
                                                        )
                                                    }
                                                    .padding(start = 12.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(skill, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                                Icon(Icons.Rounded.Close, contentDescription = "حذف مهارت $skill", tint = c.textMuted, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "هنوز مهارتی اضافه نشده است؛ با افزودن مهارت‌ها پیشنهادهای دقیق‌تری می‌بینید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TaskyarTextField(
                                    value = newSkillText,
                                    onValueChange = { newSkillText = it },
                                    placeholder = "افزودن مهارت جدید (مثل ترجمه)",
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_add_skill_input"
                                )
                                TaskyarPrimaryButton(
                                    text = "افزودن",
                                    icon = Icons.Rounded.Add,
                                    enabled = newSkillText.trim().isNotBlank() && editableSkills.size < 12,
                                    height = 52.dp,
                                    testTag = "profile_add_skill_button",
                                    onClick = {
                                        val candidate = newSkillText.trim()
                                        if (candidate.isNotBlank() && !editableSkills.contains(candidate)) {
                                            val updated = (editableSkills + candidate).take(12)
                                            editableSkills = updated
                                            onSaveProfile(
                                                profile?.displayName ?: nameInput,
                                                profile?.availableUntilHour ?: 21,
                                                (profile?.minHourlyToman ?: 120_000L).toInt(),
                                                updated,
                                                settings.userCity,
                                                settings.userBio,
                                                settings.userPhoneHint
                                            )
                                            newSkillText = ""
                                        }
                                    }
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.PhoneLocked, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "ترجیح تماس: ${settings.userPhoneHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // ── 5. Expandable Profile Editor ──
                    item(key = "profile_editor", contentType = "editor") {
                        Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg)) {
                            TaskyarAccordion(
                                title = "ویرایش اطلاعات پروفایل",
                                subtitle = "نام، شهر، معرفی، ساعت آزاد و کف درآمد ساعتی",
                                icon = Icons.Rounded.Edit,
                                expanded = editorExpanded,
                                onToggle = { editorExpanded = !editorExpanded }
                            ) {
                                TaskyarTextField(
                                    value = nameInput,
                                    onValueChange = {
                                        nameInput = it
                                        if (nameError != null) nameError = null
                                    },
                                    label = "نام نمایشی",
                                    isError = nameError != null,
                                    supportingText = nameError,
                                    leadingIcon = Icons.Rounded.Person,
                                    testTag = "profile_name_input"
                                )
                                TaskyarTextField(
                                    value = cityInput,
                                    onValueChange = { cityInput = it },
                                    label = "شهر یا محدودهٔ فعالیت",
                                    leadingIcon = Icons.Rounded.LocationOn,
                                    testTag = "profile_city_input"
                                )
                                TaskyarTextField(
                                    value = bioInput,
                                    onValueChange = { bioInput = it },
                                    label = "معرفی کوتاه",
                                    placeholder = "تخصص و نوع کارهایی که انجام می‌دهید یا می‌سپارید...",
                                    singleLine = false,
                                    minLines = 2,
                                    testTag = "profile_bio_input"
                                )
                                TaskyarTextField(
                                    value = phoneHintInput,
                                    onValueChange = { phoneHintInput = it },
                                    label = "ترجیح تماس و هماهنگی",
                                    leadingIcon = Icons.Rounded.PhoneLocked
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TaskyarTextField(
                                        value = untilHourInput,
                                        onValueChange = {
                                            untilHourInput = it.filter(Char::isDigit).take(2)
                                            if (hourError != null) hourError = null
                                        },
                                        label = "آزاد تا ساعت",
                                        isError = hourError != null,
                                        supportingText = hourError,
                                        leadingIcon = Icons.Rounded.Schedule,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    TaskyarTextField(
                                        value = minHourlyInput,
                                        onValueChange = { minHourlyInput = it.filter(Char::isDigit) },
                                        label = "کف ساعتی (ت)",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1.25f)
                                    )
                                }
                                Text(
                                    text = if (isCloudSynced) {
                                        "نام، مهارت‌ها و کف درآمد در حساب ابری و معرفی/شهر به‌صورت محلی ذخیره می‌شوند."
                                    } else {
                                        "تغییرات پروفایل به‌صورت محلی روی همین دستگاه ذخیره می‌شوند."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TaskyarSecondaryButton(
                                        text = "انصراف",
                                        onClick = { editorExpanded = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TaskyarPrimaryButton(
                                        text = "ذخیرهٔ پروفایل",
                                        icon = Icons.Rounded.CheckCircle,
                                        height = 48.dp,
                                        testTag = "profile_save_button",
                                        onClick = saveCurrentProfile,
                                        modifier = Modifier.weight(1.5f)
                                    )
                                }
                            }
                        }
                    }

                    // ── 6. Open Hairline-Divided Account & Navigation List ──
                    item(key = "quick_actions", contentType = "actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp)
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            TaskyarDivider()
                            ProfileActionRow(
                                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                title = "راهنمای کامل ورکی",
                                subtitle = "آموزش نقش‌ها، کشف کار، ویزارد ۳ مرحله‌ای و وضعیت‌های مستقل",
                                onClick = onOpenHelp,
                                testTag = "profile_open_help_row"
                            )
                            TaskyarDivider(modifier = Modifier.padding(horizontal = TaskyarSpace.lg))
                            ProfileActionRow(
                                icon = Icons.Rounded.Settings,
                                title = "تنظیمات برنامه",
                                subtitle = "تم، نمایش مبالغ، اعلان‌ها، حریم خصوصی و پیش‌فرض‌ها",
                                onClick = onOpenSettings,
                                testTag = "profile_open_settings_row"
                            )
                            TaskyarDivider(modifier = Modifier.padding(horizontal = TaskyarSpace.lg))
                            ProfileActionRow(
                                icon = Icons.Rounded.Assessment,
                                title = "اقتصاد هر سفارش و پایلوت",
                                subtitle = "ماشین‌حساب کارمزد، تابلوی تصمیم و تاریخچهٔ بازخوردها",
                                onClick = { activeSection = ProfileHubTab.INSIGHTS },
                                testTag = "profile_open_insights_row"
                            )
                            TaskyarDivider(modifier = Modifier.padding(horizontal = TaskyarSpace.lg))
                            if (isCloudSynced) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = TaskyarSpace.lg, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = c.successFg, modifier = Modifier.size(19.dp))
                                        Text(
                                            "همگام‌سازی ابری گوگل متصل است",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showSignOutConfirm = true },
                                        border = BorderStroke(1.dp, c.dangerBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.dangerFg),
                                        shape = RoundedCornerShape(TaskyarRadius.sm),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("profile_sign_out_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "خروج از حساب گوگل", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("خروج", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = 14.dp)) {
                                    TaskyarPrimaryButton(
                                        text = "اتصال حساب گوگل و همگام‌سازی ابری",
                                        icon = Icons.Rounded.CloudUpload,
                                        height = 48.dp,
                                        testTag = "profile_connect_google_button",
                                        onClick = onConnectGoogleClick,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            TaskyarDivider()
                        }
                    }

                    item(key = "bottom_spacer", contentType = "spacer") {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (showSignOutConfirm) {
        TaskyarDialog(
            title = "خروج از حساب گوگل",
            subtitle = "بازگشت به فضای کار محلی",
            icon = Icons.AutoMirrored.Rounded.Logout,
            accentColor = c.dangerFg,
            accentBg = c.dangerBg,
            onDismiss = { showSignOutConfirm = false },
            actions = {
                TaskyarPrimaryButton(
                    text = "بله، خارج شو",
                    containerColor = c.dangerSolid,
                    contentColor = Color.White,
                    onClick = {
                        showSignOutConfirm = false
                        onSignOutClick()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TaskyarSecondaryButton(
                    text = "انصراف",
                    onClick = { showSignOutConfirm = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Text(
                text = "با خروج از حساب گوگل، داده‌های ابری شما محفوظ می‌مانند و برنامه روی فضای کار محلی همین دستگاه ادامه می‌دهد.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun IdentityMiniCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted,
            maxLines = 1
        )
    }
}

@Composable
fun AccountRoleSwitcherCard(
    activeRole: AccountRole,
    onSwitchRole: (AccountRole) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("جابه‌جایی نقش حساب", style = MaterialTheme.typography.titleMedium)
                Text("یک حساب، دو تجربهٔ مستقل", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            }
            Text(
                text = "فعال: ${activeRole.labelFa}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (activeRole == AccountRole.EMPLOYER) c.copperFg else c.accentFg
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoleChoiceTile(
                role = AccountRole.EMPLOYER,
                tabsPreview = "میز کار · سپردن · اقتصاد",
                selected = activeRole == AccountRole.EMPLOYER,
                icon = WorkiIcons.EmployerRole,
                accentColor = c.copperFg,
                accentSolid = c.copperSolid,
                onClick = { onSwitchRole(AccountRole.EMPLOYER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("role_switch_employer")
            )
            RoleChoiceTile(
                role = AccountRole.EMPLOYEE,
                tabsPreview = "کارهای من · کشف · درآمد",
                selected = activeRole == AccountRole.EMPLOYEE,
                icon = WorkiIcons.EmployeeRole,
                accentColor = c.accentFg,
                accentSolid = c.accentSolid,
                onClick = { onSwitchRole(AccountRole.EMPLOYEE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("role_switch_employee")
            )
        }

        AnimatedContent(
            targetState = activeRole,
            transitionSpec = {
                if (settings.reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "role_hint"
        ) { role ->
            Text(
                text = role.activeHintFa,
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RoleChoiceTile(
    role: AccountRole,
    tabsPreview: String,
    selected: Boolean,
    icon: ImageVector,
    accentColor: Color,
    accentSolid: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface else c.surfaceMuted.copy(alpha = 0.65f),
        animationSpec = tween(TaskyarMotion.durationShort),
        label = "role_tile_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accentColor else c.hairline,
        animationSpec = tween(TaskyarMotion.durationShort),
        label = "role_tile_border"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 104.dp)
            .pressScale(interactionSource, 0.98f),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        onClick = onClick,
        interactionSource = interactionSource
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(if (selected) accentSolid else Color.Transparent)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) accentColor else c.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "نقش فعال",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = role.labelFa,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tabsPreview,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) accentColor else c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RoleMetricsBento(
    activeRole: AccountRole,
    profile: UserProfile?,
    settings: AppSettings,
    employerStats: Triple<Int, Int, Int>
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TaskyarDivider()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TaskyarSpace.lg, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activeRole == AccountRole.EMPLOYER) "سابقه و اعتبار کارفرما" else "سابقه و اعتبار مجری",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (activeRole == AccountRole.EMPLOYER) requesterLevelLabel(profile?.requesterLevel ?: 1)
                    else executorLevelLabel(profile?.executorLevel ?: 2),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (activeRole == AccountRole.EMPLOYER) c.copperFg else c.accentFg
                )
            }

            AnimatedContent(
                targetState = activeRole,
                transitionSpec = {
                    if (settings.reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                },
                label = "role_metrics_switch"
            ) { role ->
                if (role == AccountRole.EMPLOYER) {
                    val (settled, posted, waiting) = employerStats
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LedgerMetricCell(
                            label = "تسویهٔ به‌موقع",
                            value = settings.toDisplayDigits(settled.toString()),
                            valueColor = c.successFg,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalHairline()
                        LedgerMetricCell(
                            label = "سفارش سپرده‌شده",
                            value = settings.toDisplayDigits(posted.toString()),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalHairline()
                        LedgerMetricCell(
                            label = "نیازمند بررسی",
                            value = settings.toDisplayDigits(waiting.toString()),
                            valueColor = if (waiting > 0) c.copperFg else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    // Distinct 2×2 tonal studio grid for Employee!
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TonalMetricTile(
                                label = "تحویل به‌موقع",
                                value = "${settings.toDisplayDigits((profile?.onTimeDeliveries ?: 9).toString())} از ${settings.toDisplayDigits((profile?.recentTotalDeliveries ?: 10).toString())}",
                                valueColor = c.successFg,
                                bgColor = c.successBg.copy(alpha = 0.55f),
                                modifier = Modifier.weight(1f)
                            )
                            TonalMetricTile(
                                label = "مشتری تکراری",
                                value = settings.toDisplayDigits((profile?.repeatClients ?: 3).toString()),
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                bgColor = c.surfaceMuted,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TonalMetricTile(
                                label = "میانگین پاسخ",
                                value = "${settings.toDisplayDigits((profile?.avgResponseHours ?: 4).toString())} ساعت",
                                valueColor = MaterialTheme.colorScheme.onSurface,
                                bgColor = c.surfaceMuted,
                                modifier = Modifier.weight(1f)
                            )
                            TonalMetricTile(
                                label = "کف ساعتی شما",
                                value = settings.formatMoney(profile?.minHourlyToman ?: 120_000L),
                                valueColor = c.accentFg,
                                bgColor = c.accentBg.copy(alpha = 0.65f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = "طبق قاعدهٔ ورکی، سابقهٔ پرداخت شما به‌عنوان کارفرما از کیفیت اجرای شما به‌عنوان مجری جدا سنجیده می‌شود.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )
        }
        TaskyarDivider()
    }
}

@Composable
private fun TonalMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun VerticalHairline() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(TaskyarTheme.colors.hairline)
    )
}

@Composable
private fun LedgerMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabularNums(),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val c = TaskyarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = TaskyarSpace.lg, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(20.dp))
    }
}
