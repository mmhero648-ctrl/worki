package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.state.AccountRole
import com.example.ui.state.AppSettings
import com.example.ui.theme.ThemeMode
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Full-featured persistent local workspace so Taskyar works 100% immediately on first launch
 * even before the user connects a Google account for cloud Firestore sync.
 */
class TaskyarLocalStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("taskyar_local_workspace", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _tasks = MutableStateFlow(loadTasks())
    val tasks: StateFlow<List<TaskRecord>> = _tasks.asStateFlow()

    private val _branchesByTask = MutableStateFlow(loadBranchesMap())
    val branchesByTask: StateFlow<Map<String, List<TaskBranch>>> = _branchesByTask.asStateFlow()

    private val _revisionsByTask = MutableStateFlow(loadRevisionsMap())
    val revisionsByTask: StateFlow<Map<String, List<AgreementRevision>>> = _revisionsByTask.asStateFlow()

    private val _disputes = MutableStateFlow(loadDisputes())
    val disputes: StateFlow<List<DisputeRecord>> = _disputes.asStateFlow()

    private val _feedback = MutableStateFlow(loadFeedback())
    val feedback: StateFlow<List<ProposalFeedback>> = _feedback.asStateFlow()

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _accountRole = MutableStateFlow(loadAccountRole())
    val accountRole: StateFlow<AccountRole> = _accountRole.asStateFlow()

    private val _appSettings = MutableStateFlow(loadAppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    init {
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            seedStrategySamplesInternal()
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
        }
    }

    fun seedStrategySamples(): Int {
        return seedStrategySamplesInternal()
    }

    private fun seedStrategySamplesInternal(): Int {
        val now = Timestamp.now()
        val id1 = "local_case_1_${UUID.randomUUID().toString().take(6)}"
        val id2 = "local_case_2_${UUID.randomUUID().toString().take(6)}"
        val id3 = "local_case_3_${UUID.randomUUID().toString().take(6)}"

        val c1 = TaskTemplateKey.PRODUCT_FILE
        val t1 = TaskRecord(
            id = id1,
            userId = LOCAL_UID,
            title = c1.titleFa,
            templateKey = c1.name,
            category = c1.categoryFa,
            executionMode = c1.mode.name,
            commitmentType = c1.commitment.name,
            complexityLevel = c1.complexity,
            riskLevel = c1.risk.name,
            executionStatus = ExecutionStatus.DELIVERY_REVIEW.name,
            paymentStatus = PaymentStatus.FUNDED.name,
            summary = c1.defaultSummary,
            acceptanceCriteria = c1.defaultAcceptance,
            inputsProvided = c1.defaultInputs,
            outOfScope = c1.defaultOutOfScope,
            deadlineText = c1.defaultDeadline,
            estimatedMinutes = c1.defaultMinutes,
            revisionRounds = 1,
            accessRights = c1.defaultAccessRights,
            exceptionPolicy = c1.defaultException,
            grossFeeToman = 350_000,
            personalExpenseToman = 8_000,
            versionNumber = 1,
            pendingChangeNote = "افزودن توضیح کوتاه فروش برای ۲۰ محصول و تمدید ۲ ساعته تا ساعت ۲۲",
            pendingChangeFeeToman = 500_000,
            pendingChangeMinutes = 120,
            deliveryNote = "فایل قابل ویرایش با ۲۰ شناسه یکتا و فهرست ۲ ردیف قیمت نامعلوم بارگذاری شد.",
            deliveryCount = 20,
            expectedCount = 20,
            nextActionLabel = "نسخهٔ ۲ را تأیید کن",
            roleContext = "REQUESTER",
            createdAt = now,
            updatedAt = now
        )

        val c2 = TaskTemplateKey.STOCK_CHECK
        val t2 = TaskRecord(
            id = id2,
            userId = LOCAL_UID,
            title = c2.titleFa,
            templateKey = c2.name,
            category = c2.categoryFa,
            executionMode = c2.mode.name,
            commitmentType = c2.commitment.name,
            complexityLevel = c2.complexity,
            riskLevel = c2.risk.name,
            executionStatus = ExecutionStatus.IN_PROGRESS.name,
            paymentStatus = PaymentStatus.FUNDED.name,
            summary = c2.defaultSummary,
            acceptanceCriteria = c2.defaultAcceptance,
            inputsProvided = c2.defaultInputs,
            outOfScope = c2.defaultOutOfScope,
            deadlineText = c2.defaultDeadline,
            estimatedMinutes = c2.defaultMinutes,
            revisionRounds = 0,
            accessRights = c2.defaultAccessRights,
            exceptionPolicy = c2.defaultException,
            locationArea = c2.defaultLocation,
            grossFeeToman = 360_000,
            personalExpenseToman = 55_500,
            expectedCount = 3,
            nextActionLabel = "گزارش شعب را ثبت کن",
            roleContext = "EXECUTOR",
            createdAt = now,
            updatedAt = now
        )

        val c3 = TaskTemplateKey.HYBRID_CATALOG
        val t3 = TaskRecord(
            id = id3,
            userId = LOCAL_UID,
            title = c3.titleFa,
            templateKey = c3.name,
            category = c3.categoryFa,
            executionMode = c3.mode.name,
            commitmentType = c3.commitment.name,
            complexityLevel = c3.complexity,
            riskLevel = c3.risk.name,
            executionStatus = ExecutionStatus.ACCEPTED.name,
            paymentStatus = PaymentStatus.READY_TO_SETTLE.name,
            summary = c3.defaultSummary,
            acceptanceCriteria = c3.defaultAcceptance,
            inputsProvided = c3.defaultInputs,
            outOfScope = c3.defaultOutOfScope,
            deadlineText = c3.defaultDeadline,
            estimatedMinutes = c3.defaultMinutes,
            revisionRounds = 1,
            accessRights = c3.defaultAccessRights,
            exceptionPolicy = c3.defaultException,
            locationArea = c3.defaultLocation,
            grossFeeToman = 1_250_000,
            passThroughExpenseToman = 200_000,
            personalExpenseToman = 60_000,
            stageSummary = "مرحلهٔ ۱ (عکاسی) تأیید شد؛ آمادهٔ ساخت کار بعدی فقط با فایل‌های منتخب.",
            expectedCount = 3,
            deliveryCount = 3,
            nextActionLabel = "با این خروجی کار بساز",
            roleContext = "REQUESTER",
            createdAt = now,
            updatedAt = now
        )

        val existingTasks = _tasks.value.toMutableList()
        existingTasks.add(0, t3)
        existingTasks.add(0, t2)
        existingTasks.add(0, t1)
        _tasks.value = existingTasks
        saveTasks(existingTasks)

        val bMap = _branchesByTask.value.toMutableMap()
        bMap[id2] = listOf(
            TaskBranch("b_${id2}_1", LOCAL_UID, "شعبهٔ ۱ — مرکز", "مسئول شعبه ۱", BranchStatus.AVAILABLE.name, "کد مدل، ساعت و تأیید مسئول ثبت شد — موجود.", 120_000, PaymentStatus.READY_TO_SETTLE.name, now, now),
            TaskBranch("b_${id2}_2", LOCAL_UID, "شعبهٔ ۲ — شمال", "مسئول شعبه ۲", BranchStatus.UNAVAILABLE.name, "فرم تکمیل شد — ناموجود (تحویل معتبر).", 120_000, PaymentStatus.READY_TO_SETTLE.name, now, now),
            TaskBranch("b_${id2}_3", LOCAL_UID, "شعبهٔ ۳ — غرب", "مسئول شعبه ۳", BranchStatus.CLOSED_UNEXPECTED.name, "تلاش تماس ثبت شد؛ شعبه برخلاف هماهنگی بسته بود.", 50_000, PaymentStatus.READY_TO_SETTLE.name, now, now)
        )
        bMap[id3] = listOf(
            TaskBranch("b_${id3}_1", LOCAL_UID, "مرحلهٔ ۱: عکاسی ۱۰ کالا", "نرگس", BranchStatus.ACCEPTED.name, "۲۰ عکس از ۱۰ کالا از دو زاویه با شناسه تأیید شد.", 600_000, PaymentStatus.CONFIRMED.name, now, now),
            TaskBranch("b_${id3}_2", LOCAL_UID, "مرحلهٔ ۲: آماده‌سازی ۲۰ فایل مربعی", "امیر", BranchStatus.PENDING.name, "در انتظار شروع پس از تأیید عکس‌ها", 300_000, PaymentStatus.PENDING.name, now, now),
            TaskBranch("b_${id3}_3", LOCAL_UID, "مرحلهٔ ۳: فایل فروش", "سینا", BranchStatus.PENDING.name, "در انتظار دریافت فهرست قیمت", 350_000, PaymentStatus.PENDING.name, now, now)
        )
        _branchesByTask.value = bMap
        saveBranchesMap(bMap)

        val rMap = _revisionsByTask.value.toMutableMap()
        rMap[id1] = listOf(
            AgreementRevision("r_${id1}_2", LOCAL_UID, 2, 500_000, 120, "افزودن توضیح کوتاه فروش برای ۲۰ محصول", "PENDING_APPROVAL", now),
            AgreementRevision("r_${id1}_1", LOCAL_UID, 1, 350_000, 90, "نسخهٔ اولیهٔ توافق", "ACTIVE", now)
        )
        rMap[id2] = listOf(
            AgreementRevision("r_${id2}_1", LOCAL_UID, 1, 360_000, 120, "نسخهٔ اولیهٔ تلاش مستند ۳ شعبه", "ACTIVE", now)
        )
        rMap[id3] = listOf(
            AgreementRevision("r_${id3}_1", LOCAL_UID, 1, 1_250_000, 240, "نسخهٔ اولیهٔ زنجیرهٔ ۳ مرحله‌ای", "ACTIVE", now)
        )
        _revisionsByTask.value = rMap
        saveRevisionsMap(rMap)

        return 3
    }

    fun createTask(draft: TaskRecord, initialBranches: List<Triple<String, String, Int>>): String {
        val now = Timestamp.now()
        val id = "local_${UUID.randomUUID().toString().take(8)}"
        val record = draft.copy(
            id = id,
            userId = LOCAL_UID,
            versionNumber = 1,
            createdAt = now,
            updatedAt = now
        )
        val next = listOf(record) + _tasks.value
        _tasks.value = next
        saveTasks(next)

        val rMap = _revisionsByTask.value.toMutableMap()
        rMap[id] = listOf(
            AgreementRevision("r_${id}_1", LOCAL_UID, 1, record.grossFeeToman, record.estimatedMinutes, "نسخهٔ اولیهٔ توافق", "ACTIVE", now)
        )
        _revisionsByTask.value = rMap
        saveRevisionsMap(rMap)

        if (initialBranches.isNotEmpty()) {
            val bMap = _branchesByTask.value.toMutableMap()
            bMap[id] = initialBranches.mapIndexed { idx, (title, owner, fee) ->
                TaskBranch(
                    id = "b_${id}_${idx + 1}",
                    userId = LOCAL_UID,
                    title = title,
                    responsibleName = owner,
                    status = BranchStatus.PENDING.name,
                    evidenceNote = "",
                    feeToman = fee,
                    paymentStatus = PaymentStatus.PENDING.name,
                    createdAt = now,
                    updatedAt = now
                )
            }
            _branchesByTask.value = bMap
            saveBranchesMap(bMap)
        }
        return id
    }

    fun updateTaskStatus(
        taskId: String,
        executionStatus: ExecutionStatus,
        paymentStatus: PaymentStatus,
        nextLabel: String,
        deliveryNote: String? = null,
        deliveryCount: Int? = null
    ) {
        val next = _tasks.value.map { t ->
            if (t.id == taskId) {
                t.copy(
                    executionStatus = executionStatus.name,
                    paymentStatus = paymentStatus.name,
                    nextActionLabel = nextLabel,
                    deliveryNote = deliveryNote ?: t.deliveryNote,
                    deliveryCount = deliveryCount ?: t.deliveryCount,
                    updatedAt = Timestamp.now()
                )
            } else t
        }
        _tasks.value = next
        saveTasks(next)
    }

    fun selectProposal(task: TaskRecord, proposerName: String, feeToman: Int, durationMinutes: Int) {
        val now = Timestamp.now()
        val next = _tasks.value.map { t ->
            if (t.id == task.id) {
                t.copy(
                    grossFeeToman = feeToman.coerceAtLeast(0),
                    estimatedMinutes = durationMinutes.coerceAtLeast(15),
                    executionStatus = ExecutionStatus.READY_TO_START.name,
                    paymentStatus = PaymentStatus.FUNDED.name,
                    nextActionLabel = "شروع با $proposerName",
                    updatedAt = now
                )
            } else t
        }
        _tasks.value = next
        saveTasks(next)

        val rMap = _revisionsByTask.value.toMutableMap()
        val list = rMap[task.id].orEmpty().map { rev ->
            if (rev.status == "ACTIVE") rev.copy(status = "SUPERSEDED") else rev
        }.toMutableList()
        list.add(
            0,
            AgreementRevision(
                id = "r_${task.id}_${UUID.randomUUID().toString().take(4)}",
                userId = LOCAL_UID,
                versionNumber = task.versionNumber,
                feeToman = feeToman,
                estimatedMinutes = durationMinutes,
                changeReason = "انتخاب پیشنهاد «$proposerName» و تأمین وجه",
                status = "ACTIVE",
                createdAt = now
            )
        )
        rMap[task.id] = list
        _revisionsByTask.value = rMap
        saveRevisionsMap(rMap)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    private fun loadThemeMode(): ThemeMode =
        ThemeMode.fromRaw(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)

    fun setAccountRole(role: AccountRole) {
        _accountRole.value = role
        prefs.edit().putString(KEY_ACCOUNT_ROLE, role.name).apply()
    }

    private fun loadAccountRole(): AccountRole =
        AccountRole.fromRaw(prefs.getString(KEY_ACCOUNT_ROLE, AccountRole.EMPLOYER.name))

    fun updateAppSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_appSettings.value)
        _appSettings.value = next
        saveAppSettings(next)
    }

    private fun saveAppSettings(s: AppSettings) {
        val obj = JSONObject().apply {
            put("notifyTaskUpdates", s.notifyTaskUpdates)
            put("notifyProposalAlerts", s.notifyProposalAlerts)
            put("notifySettlementReminders", s.notifySettlementReminders)
            put("notifySafetyAlerts", s.notifySafetyAlerts)
            put("compactAmounts", s.compactAmounts)
            put("persianDigits", s.persianDigits)
            put("autoExpandEconomics", s.autoExpandEconomics)
            put("defaultExecutionMode", s.defaultExecutionMode.name)
            put("hideLocationBeforeAgreement", s.hideLocationBeforeAgreement)
            put("reduceMotion", s.reduceMotion)
            put("userBio", s.userBio)
            put("userCity", s.userCity)
            put("userPhoneHint", s.userPhoneHint)
        }
        prefs.edit().putString(KEY_APP_SETTINGS, obj.toString()).apply()
    }

    private fun loadAppSettings(): AppSettings {
        val raw = prefs.getString(KEY_APP_SETTINGS, null) ?: return AppSettings()
        return try {
            val o = JSONObject(raw)
            AppSettings(
                notifyTaskUpdates = o.optBoolean("notifyTaskUpdates", true),
                notifyProposalAlerts = o.optBoolean("notifyProposalAlerts", true),
                notifySettlementReminders = o.optBoolean("notifySettlementReminders", true),
                notifySafetyAlerts = o.optBoolean("notifySafetyAlerts", true),
                compactAmounts = o.optBoolean("compactAmounts", false),
                persianDigits = o.optBoolean("persianDigits", true),
                autoExpandEconomics = o.optBoolean("autoExpandEconomics", false),
                defaultExecutionMode = ExecutionMode.fromRaw(o.optString("defaultExecutionMode", ExecutionMode.ONLINE.name)),
                hideLocationBeforeAgreement = o.optBoolean("hideLocationBeforeAgreement", true),
                reduceMotion = o.optBoolean("reduceMotion", false),
                userBio = o.optString("userBio", "فروشنده و متخصص آماده‌سازی فایل فروش و هماهنگی عکاسی محصول"),
                userCity = o.optString("userCity", "تهران"),
                userPhoneHint = o.optString("userPhoneHint", "تماس فقط پس از توافق دوطرفه")
            )
        } catch (_: Exception) {
            AppSettings()
        }
    }

    fun clearFeedbackHistory() {
        _feedback.value = emptyList()
        prefs.edit().remove(KEY_FEEDBACK).apply()
    }

    fun resetLocalDemoData(): Int {
        _tasks.value = emptyList()
        _branchesByTask.value = emptyMap()
        _revisionsByTask.value = emptyMap()
        _disputes.value = emptyList()
        _feedback.value = emptyList()
        prefs.edit()
            .remove(KEY_TASKS)
            .remove(KEY_BRANCHES)
            .remove(KEY_REVISIONS)
            .remove(KEY_DISPUTES)
            .remove(KEY_FEEDBACK)
            .apply()
        return seedStrategySamplesInternal()
    }

    fun proposeChange(task: TaskRecord, note: String, newFee: Int, newMinutes: Int) {
        val nextVersion = task.versionNumber + 1
        val next = _tasks.value.map { t ->
            if (t.id == task.id) {
                t.copy(
                    pendingChangeNote = note,
                    pendingChangeFeeToman = newFee,
                    pendingChangeMinutes = newMinutes,
                    nextActionLabel = "نسخهٔ $nextVersion را تأیید کن",
                    updatedAt = Timestamp.now()
                )
            } else t
        }
        _tasks.value = next
        saveTasks(next)

        val rMap = _revisionsByTask.value.toMutableMap()
        val list = rMap[task.id].orEmpty().toMutableList()
        list.add(
            0,
            AgreementRevision(
                id = "r_${task.id}_${UUID.randomUUID().toString().take(4)}",
                userId = LOCAL_UID,
                versionNumber = nextVersion,
                feeToman = newFee,
                estimatedMinutes = newMinutes,
                changeReason = note,
                status = "PENDING_APPROVAL",
                createdAt = Timestamp.now()
            )
        )
        rMap[task.id] = list
        _revisionsByTask.value = rMap
        saveRevisionsMap(rMap)
    }

    fun resolveChange(task: TaskRecord, approve: Boolean) {
        val next = _tasks.value.map { t ->
            if (t.id == task.id) {
                if (approve && t.pendingChangeFeeToman > 0) {
                    t.copy(
                        versionNumber = t.versionNumber + 1,
                        grossFeeToman = t.pendingChangeFeeToman,
                        estimatedMinutes = t.pendingChangeMinutes,
                        pendingChangeNote = "",
                        pendingChangeFeeToman = 0,
                        pendingChangeMinutes = 0,
                        nextActionLabel = "تحویل را بررسی کن",
                        updatedAt = Timestamp.now()
                    )
                } else {
                    t.copy(
                        pendingChangeNote = "",
                        pendingChangeFeeToman = 0,
                        pendingChangeMinutes = 0,
                        nextActionLabel = "توافق قبلی معتبر است",
                        updatedAt = Timestamp.now()
                    )
                }
            } else t
        }
        _tasks.value = next
        saveTasks(next)

        val rMap = _revisionsByTask.value.toMutableMap()
        rMap[task.id] = rMap[task.id].orEmpty().map { rev ->
            when {
                rev.status == "PENDING_APPROVAL" -> rev.copy(status = if (approve) "ACTIVE" else "REJECTED")
                approve && rev.status == "ACTIVE" -> rev.copy(status = "SUPERSEDED")
                else -> rev
            }
        }
        _revisionsByTask.value = rMap
        saveRevisionsMap(rMap)
    }

    fun updateBranch(taskId: String, branchId: String, status: BranchStatus, note: String, paymentStatus: PaymentStatus) {
        val bMap = _branchesByTask.value.toMutableMap()
        bMap[taskId] = bMap[taskId].orEmpty().map { b ->
            if (b.id == branchId) b.copy(status = status.name, evidenceNote = note, paymentStatus = paymentStatus.name, updatedAt = Timestamp.now())
            else b
        }
        _branchesByTask.value = bMap
        saveBranchesMap(bMap)
    }

    fun addBranch(taskId: String, title: String, responsibleName: String, feeToman: Int) {
        val bMap = _branchesByTask.value.toMutableMap()
        val list = bMap[taskId].orEmpty().toMutableList()
        val now = Timestamp.now()
        list.add(
            TaskBranch(
                id = "b_${taskId}_${UUID.randomUUID().toString().take(5)}",
                userId = LOCAL_UID,
                title = title.trim().take(120),
                responsibleName = responsibleName.trim().take(80).ifEmpty { "مسئول مرحله" },
                status = BranchStatus.PENDING.name,
                evidenceNote = "",
                feeToman = feeToman.coerceAtLeast(0),
                paymentStatus = PaymentStatus.PENDING.name,
                createdAt = now,
                updatedAt = now
            )
        )
        bMap[taskId] = list
        _branchesByTask.value = bMap
        saveBranchesMap(bMap)
    }

    fun fileDispute(task: TaskRecord, scenario: DisputeScenario, urgent: Boolean, evidence: String, aiSummary: String) {
        val now = Timestamp.now()
        val dispute = DisputeRecord(
            id = "disp_${UUID.randomUUID().toString().take(6)}",
            userId = LOCAL_UID,
            taskId = task.id,
            taskTitle = task.title,
            scenario = scenario.name,
            severity = if (urgent) "SAFETY_URGENT" else "STANDARD",
            evidenceSummary = evidence,
            aiNeutralSummary = aiSummary,
            status = "OPEN",
            createdAt = now,
            updatedAt = now
        )
        val nextDisputes = listOf(dispute) + _disputes.value
        _disputes.value = nextDisputes
        saveDisputes(nextDisputes)

        val nextTasks = _tasks.value.map { t ->
            if (t.id == task.id) {
                t.copy(
                    hasOpenDispute = true,
                    paymentStatus = PaymentStatus.DISPUTED.name,
                    nextActionLabel = if (urgent) "گزارش ایمنی در بررسی" else "اختلاف در بررسی",
                    updatedAt = now
                )
            } else t
        }
        _tasks.value = nextTasks
        saveTasks(nextTasks)
    }

    fun recordFeedback(title: String, actionType: String, reason: String, fee: Int, note: String) {
        val item = ProposalFeedback(
            id = "fb_${UUID.randomUUID().toString().take(6)}",
            userId = LOCAL_UID,
            taskTitle = title,
            actionType = actionType,
            reason = reason,
            proposedFeeToman = fee,
            note = note,
            createdAt = Timestamp.now()
        )
        val next = listOf(item) + _feedback.value
        _feedback.value = next
        saveFeedback(next)
    }

    fun updateProfile(name: String, untilHour: Int, minHourlyToman: Int, skills: List<String>) {
        val updated = _profile.value.copy(
            displayName = name.trim().ifEmpty { "مریم رضایی" },
            availableUntilHour = untilHour.coerceIn(10, 23),
            minHourlyToman = minHourlyToman.toLong().coerceAtLeast(0L),
            skills = skills.take(12)
        )
        _profile.value = updated
        saveProfile(updated)
    }

    fun deleteTask(taskId: String) {
        val next = _tasks.value.filterNot { it.id == taskId }
        _tasks.value = next
        saveTasks(next)
    }

    private fun saveProfile(p: UserProfile) {
        val obj = JSONObject().apply {
            put("displayName", p.displayName)
            put("executorLevel", p.executorLevel)
            put("requesterLevel", p.requesterLevel)
            put("onTimeDeliveries", p.onTimeDeliveries)
            put("recentTotalDeliveries", p.recentTotalDeliveries)
            put("repeatClients", p.repeatClients)
            put("avgResponseHours", p.avgResponseHours)
            put("settledInTimeCount", p.settledInTimeCount)
            put("availableUntilHour", p.availableUntilHour)
            put("minHourlyToman", p.minHourlyToman)
            put("skills", JSONArray(p.skills))
        }
        prefs.edit().putString(KEY_PROFILE, obj.toString()).apply()
    }

    private fun loadProfile(): UserProfile {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return UserProfile(
            userId = LOCAL_UID,
            displayName = "مریم رضایی",
            executorLevel = 2,
            requesterLevel = 1,
            onTimeDeliveries = 9,
            recentTotalDeliveries = 10,
            repeatClients = 3,
            avgResponseHours = 4,
            settledInTimeCount = 8,
            availableUntilHour = 21,
            minHourlyToman = 120_000L,
            skills = listOf("فایل فروش", "اکسل", "عکاسی محصول", "زیرنویس")
        )
        return try {
            val o = JSONObject(raw)
            val sArr = o.optJSONArray("skills")
            val skills = if (sArr != null) (0 until sArr.length()).map { sArr.getString(it) } else emptyList()
            UserProfile(
                userId = LOCAL_UID,
                displayName = o.optString("displayName", "مریم رضایی"),
                executorLevel = o.optInt("executorLevel", 2),
                requesterLevel = o.optInt("requesterLevel", 1),
                onTimeDeliveries = o.optInt("onTimeDeliveries", 9),
                recentTotalDeliveries = o.optInt("recentTotalDeliveries", 10),
                repeatClients = o.optInt("repeatClients", 3),
                avgResponseHours = o.optInt("avgResponseHours", 4),
                settledInTimeCount = o.optInt("settledInTimeCount", 8),
                availableUntilHour = o.optInt("availableUntilHour", 21),
                minHourlyToman = o.optLong("minHourlyToman", 120_000L),
                skills = skills
            )
        } catch (_: Exception) {
            UserProfile(userId = LOCAL_UID, displayName = "مریم رضایی")
        }
    }

    private fun saveTasks(list: List<TaskRecord>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("templateKey", t.templateKey)
                put("category", t.category)
                put("executionMode", t.executionMode)
                put("commitmentType", t.commitmentType)
                put("complexityLevel", t.complexityLevel)
                put("riskLevel", t.riskLevel)
                put("executionStatus", t.executionStatus)
                put("paymentStatus", t.paymentStatus)
                put("hasOpenDispute", t.hasOpenDispute)
                put("summary", t.summary)
                put("acceptanceCriteria", t.acceptanceCriteria)
                put("inputsProvided", t.inputsProvided)
                put("outOfScope", t.outOfScope)
                put("deadlineText", t.deadlineText)
                put("estimatedMinutes", t.estimatedMinutes)
                put("revisionRounds", t.revisionRounds)
                put("accessRights", t.accessRights)
                put("exceptionPolicy", t.exceptionPolicy)
                put("locationArea", t.locationArea)
                put("grossFeeToman", t.grossFeeToman)
                put("passThroughExpenseToman", t.passThroughExpenseToman)
                put("commissionPercent", t.commissionPercent)
                put("personalExpenseToman", t.personalExpenseToman)
                put("versionNumber", t.versionNumber)
                put("pendingChangeNote", t.pendingChangeNote)
                put("pendingChangeFeeToman", t.pendingChangeFeeToman)
                put("pendingChangeMinutes", t.pendingChangeMinutes)
                put("parentTaskId", t.parentTaskId)
                put("stageSummary", t.stageSummary)
                put("deliveryNote", t.deliveryNote)
                put("deliveryCount", t.deliveryCount)
                put("expectedCount", t.expectedCount)
                put("nextActionLabel", t.nextActionLabel)
                put("roleContext", t.roleContext)
            })
        }
        prefs.edit().putString(KEY_TASKS, arr.toString()).apply()
    }

    private fun loadTasks(): List<TaskRecord> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                TaskRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    title = o.optString("title"),
                    templateKey = o.optString("templateKey", TaskTemplateKey.PRODUCT_FILE.name),
                    category = o.optString("category", "فروشگاه"),
                    executionMode = o.optString("executionMode", ExecutionMode.ONLINE.name),
                    commitmentType = o.optString("commitmentType", CommitmentType.OUTCOME.name),
                    complexityLevel = o.optInt("complexityLevel", 1),
                    riskLevel = o.optString("riskLevel", RiskLevel.GREEN.name),
                    executionStatus = o.optString("executionStatus", ExecutionStatus.PUBLISHED.name),
                    paymentStatus = o.optString("paymentStatus", PaymentStatus.PENDING.name),
                    hasOpenDispute = o.optBoolean("hasOpenDispute", false),
                    summary = o.optString("summary"),
                    acceptanceCriteria = o.optString("acceptanceCriteria"),
                    inputsProvided = o.optString("inputsProvided"),
                    outOfScope = o.optString("outOfScope"),
                    deadlineText = o.optString("deadlineText"),
                    estimatedMinutes = o.optInt("estimatedMinutes", 90),
                    revisionRounds = o.optInt("revisionRounds", 1),
                    accessRights = o.optString("accessRights"),
                    exceptionPolicy = o.optString("exceptionPolicy"),
                    locationArea = o.optString("locationArea"),
                    grossFeeToman = o.optInt("grossFeeToman", 350_000),
                    passThroughExpenseToman = o.optInt("passThroughExpenseToman", 0),
                    commissionPercent = o.optInt("commissionPercent", 12),
                    personalExpenseToman = o.optInt("personalExpenseToman", 0),
                    versionNumber = o.optInt("versionNumber", 1),
                    pendingChangeNote = o.optString("pendingChangeNote"),
                    pendingChangeFeeToman = o.optInt("pendingChangeFeeToman", 0),
                    pendingChangeMinutes = o.optInt("pendingChangeMinutes", 0),
                    parentTaskId = o.optString("parentTaskId"),
                    stageSummary = o.optString("stageSummary"),
                    deliveryNote = o.optString("deliveryNote"),
                    deliveryCount = o.optInt("deliveryCount", 0),
                    expectedCount = o.optInt("expectedCount", 1),
                    nextActionLabel = o.optString("nextActionLabel"),
                    roleContext = o.optString("roleContext", "REQUESTER")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveBranchesMap(map: Map<String, List<TaskBranch>>) {
        val root = JSONObject()
        map.forEach { (taskId, list) ->
            val arr = JSONArray()
            list.forEach { b ->
                arr.put(JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("responsibleName", b.responsibleName)
                    put("status", b.status)
                    put("evidenceNote", b.evidenceNote)
                    put("feeToman", b.feeToman)
                    put("paymentStatus", b.paymentStatus)
                })
            }
            root.put(taskId, arr)
        }
        prefs.edit().putString(KEY_BRANCHES, root.toString()).apply()
    }

    private fun loadBranchesMap(): Map<String, List<TaskBranch>> {
        val raw = prefs.getString(KEY_BRANCHES, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<TaskBranch>>()
            root.keys().forEach { key ->
                val arr = root.getJSONArray(key)
                result[key] = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    TaskBranch(
                        id = o.optString("id"),
                        userId = LOCAL_UID,
                        title = o.optString("title"),
                        responsibleName = o.optString("responsibleName"),
                        status = o.optString("status", BranchStatus.PENDING.name),
                        evidenceNote = o.optString("evidenceNote"),
                        feeToman = o.optInt("feeToman", 0),
                        paymentStatus = o.optString("paymentStatus", PaymentStatus.PENDING.name)
                    )
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveRevisionsMap(map: Map<String, List<AgreementRevision>>) {
        val root = JSONObject()
        map.forEach { (taskId, list) ->
            val arr = JSONArray()
            list.forEach { r ->
                arr.put(JSONObject().apply {
                    put("id", r.id)
                    put("versionNumber", r.versionNumber)
                    put("feeToman", r.feeToman)
                    put("estimatedMinutes", r.estimatedMinutes)
                    put("changeReason", r.changeReason)
                    put("status", r.status)
                })
            }
            root.put(taskId, arr)
        }
        prefs.edit().putString(KEY_REVISIONS, root.toString()).apply()
    }

    private fun loadRevisionsMap(): Map<String, List<AgreementRevision>> {
        val raw = prefs.getString(KEY_REVISIONS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<AgreementRevision>>()
            root.keys().forEach { key ->
                val arr = root.getJSONArray(key)
                result[key] = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    AgreementRevision(
                        id = o.optString("id"),
                        userId = LOCAL_UID,
                        versionNumber = o.optInt("versionNumber", 1),
                        feeToman = o.optInt("feeToman", 0),
                        estimatedMinutes = o.optInt("estimatedMinutes", 60),
                        changeReason = o.optString("changeReason"),
                        status = o.optString("status", "ACTIVE")
                    )
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveDisputes(list: List<DisputeRecord>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("taskId", d.taskId)
                put("taskTitle", d.taskTitle)
                put("scenario", d.scenario)
                put("severity", d.severity)
                put("evidenceSummary", d.evidenceSummary)
                put("aiNeutralSummary", d.aiNeutralSummary)
                put("status", d.status)
            })
        }
        prefs.edit().putString(KEY_DISPUTES, arr.toString()).apply()
    }

    private fun loadDisputes(): List<DisputeRecord> {
        val raw = prefs.getString(KEY_DISPUTES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DisputeRecord(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    taskId = o.optString("taskId"),
                    taskTitle = o.optString("taskTitle"),
                    scenario = o.optString("scenario", DisputeScenario.PARTIAL_WORK.name),
                    severity = o.optString("severity", "STANDARD"),
                    evidenceSummary = o.optString("evidenceSummary"),
                    aiNeutralSummary = o.optString("aiNeutralSummary"),
                    status = o.optString("status", "OPEN")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveFeedback(list: List<ProposalFeedback>) {
        val arr = JSONArray()
        list.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("taskTitle", f.taskTitle)
                put("actionType", f.actionType)
                put("reason", f.reason)
                put("proposedFeeToman", f.proposedFeeToman)
                put("note", f.note)
            })
        }
        prefs.edit().putString(KEY_FEEDBACK, arr.toString()).apply()
    }

    private fun loadFeedback(): List<ProposalFeedback> {
        val raw = prefs.getString(KEY_FEEDBACK, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ProposalFeedback(
                    id = o.optString("id"),
                    userId = LOCAL_UID,
                    taskTitle = o.optString("taskTitle"),
                    actionType = o.optString("actionType", "SKIPPED"),
                    reason = o.optString("reason"),
                    proposedFeeToman = o.optInt("proposedFeeToman", 0),
                    note = o.optString("note")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        const val LOCAL_UID = "local_workspace"
        private const val KEY_INITIALIZED = "seeded_v2"
        private const val KEY_PROFILE = "profile_json"
        private const val KEY_TASKS = "tasks_json"
        private const val KEY_BRANCHES = "branches_json"
        private const val KEY_REVISIONS = "revisions_json"
        private const val KEY_DISPUTES = "disputes_json"
        private const val KEY_FEEDBACK = "feedback_json"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCOUNT_ROLE = "account_role"
        private const val KEY_APP_SETTINGS = "app_settings_json"
    }
}
