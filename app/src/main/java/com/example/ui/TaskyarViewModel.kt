package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiBriefDraft
import com.example.data.AiDeliveryCheckResult
import com.example.data.AgreementRevision
import com.example.data.BranchStatus
import com.example.data.DisputeRecord
import com.example.data.DisputeScenario
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.MarketplaceOpportunity
import com.example.data.PaymentStatus
import com.example.data.ProposalFeedback
import com.example.data.ReferenceOpportunities
import com.example.data.TaskBranch
import com.example.data.TaskRecord
import com.example.data.TaskTemplateKey
import com.example.data.TaskyarAiService
import com.example.data.TaskyarLocalStore
import com.example.data.TaskyarRepository
import com.example.data.UserProfile
import com.example.ui.state.AccountRole
import com.example.ui.state.AppSettings
import com.example.ui.theme.ThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class TaskyarViewModel(
    private val userId: String?,
    private val displayName: String,
    private val localStore: TaskyarLocalStore,
    private val repository: TaskyarRepository?,
    private val aiService: TaskyarAiService = TaskyarAiService()
) : ViewModel() {

    val isCloudSynced: Boolean = !userId.isNullOrBlank() && repository != null

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _selectedTaskId = MutableStateFlow<String?>(null)
    val selectedTaskId: StateFlow<String?> = _selectedTaskId.asStateFlow()

    private val _pendingChainDraft = MutableStateFlow<TaskRecord?>(null)
    val pendingChainDraft: StateFlow<TaskRecord?> = _pendingChainDraft.asStateFlow()

    private val _briefAiState = MutableStateFlow<AiTaskState<AiBriefDraft>>(AiTaskState.Idle)
    val briefAiState: StateFlow<AiTaskState<AiBriefDraft>> = _briefAiState.asStateFlow()

    private val _deliveryAiState = MutableStateFlow<AiTaskState<AiDeliveryCheckResult>>(AiTaskState.Idle)
    val deliveryAiState: StateFlow<AiTaskState<AiDeliveryCheckResult>> = _deliveryAiState.asStateFlow()

    private val _disputeAiState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val disputeAiState: StateFlow<AiTaskState<String>> = _disputeAiState.asStateFlow()

    // Discovery filter state ("تا چه ساعتی وقت داری؟" - PDF Page 24)
    private val _filterUntilHour = MutableStateFlow(23)
    val filterUntilHour: StateFlow<Int> = _filterUntilHour.asStateFlow()

    private val _filterMode = MutableStateFlow<ExecutionMode?>(null)
    val filterMode: StateFlow<ExecutionMode?> = _filterMode.asStateFlow()

    private val _filterMinNet = MutableStateFlow(0)
    val filterMinNet: StateFlow<Int> = _filterMinNet.asStateFlow()

    val profileState: StateFlow<UserProfile?> = if (isCloudSynced) {
        repository!!.observeProfile(userId!!)
            .catch { error ->
                unwrapFirestoreOrRethrow(error)
                emit(localStore.profile.value)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), localStore.profile.value)
    } else {
        localStore.profile
    }

    val tasksState: StateFlow<DataState<List<TaskRecord>>> = if (isCloudSynced) {
        repository!!.observeTasks(userId!!)
            .map<List<TaskRecord>, DataState<List<TaskRecord>>> { DataState.Success(it) }
            .catch { error ->
                val msg = unwrapFirestoreOrRethrow(error)
                emit(DataState.Error(msg))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)
    } else {
        localStore.tasks
            .map<List<TaskRecord>, DataState<List<TaskRecord>>> { DataState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Success(localStore.tasks.value))
    }

    val disputesState: StateFlow<DataState<List<DisputeRecord>>> = if (isCloudSynced) {
        repository!!.observeDisputes(userId!!)
            .map<List<DisputeRecord>, DataState<List<DisputeRecord>>> { DataState.Success(it) }
            .catch { error ->
                val msg = unwrapFirestoreOrRethrow(error)
                emit(DataState.Error(msg))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)
    } else {
        localStore.disputes
            .map<List<DisputeRecord>, DataState<List<DisputeRecord>>> { DataState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Success(localStore.disputes.value))
    }

    val feedbackState: StateFlow<List<ProposalFeedback>> = if (isCloudSynced) {
        repository!!.observeFeedback(userId!!)
            .catch { error ->
                unwrapFirestoreOrRethrow(error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
    } else {
        localStore.feedback
    }

    val selectedBranches: StateFlow<List<TaskBranch>> = _selectedTaskId
        .flatMapLatest { taskId ->
            if (taskId.isNullOrBlank()) flowOf(emptyList())
            else if (isCloudSynced) repository!!.observeBranches(userId!!, taskId)
            else localStore.branchesByTask.map { it[taskId].orEmpty() }
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val selectedRevisions: StateFlow<List<AgreementRevision>> = _selectedTaskId
        .flatMapLatest { taskId ->
            if (taskId.isNullOrBlank()) flowOf(emptyList())
            else if (isCloudSynced) repository!!.observeRevisions(userId!!, taskId)
            else localStore.revisionsByTask.map { it[taskId].orEmpty() }
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        if (isCloudSynced) {
            viewModelScope.launch {
                repository!!.ensureUserProfile(displayName)
            }
        }
    }

    private fun unwrapFirestoreOrRethrow(error: Throwable): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError?.localizedMessage ?: error.localizedMessage ?: "خطا در ارتباط با سرور"
    }

    fun clearBanner() { _statusBanner.value = null }
    fun showNotice(message: String) { _statusBanner.value = message }
    fun selectTask(taskId: String?) {
        _selectedTaskId.value = taskId
        _deliveryAiState.value = AiTaskState.Idle
        _disputeAiState.value = AiTaskState.Idle
    }

    val themeMode: StateFlow<ThemeMode> = localStore.themeMode
    val accountRole: StateFlow<AccountRole> = localStore.accountRole
    val appSettings: StateFlow<AppSettings> = localStore.appSettings

    fun setThemeMode(mode: ThemeMode) {
        localStore.setThemeMode(mode)
    }

    fun setAccountRole(role: AccountRole) {
        if (localStore.accountRole.value == role) return
        localStore.setAccountRole(role)
        _statusBanner.value = "حساب کاربری به حالت «${role.labelFa}» جابه‌جا شد."
    }

    fun updateAppSettings(
        notice: String? = null,
        transform: (AppSettings) -> AppSettings
    ) {
        localStore.updateAppSettings(transform)
        if (!notice.isNullOrBlank()) {
            _statusBanner.value = notice
        }
    }

    fun clearLocalFeedbackHistory() {
        localStore.clearFeedbackHistory()
        _statusBanner.value = "تاریخچهٔ محلی بازخوردها پاک شد."
    }

    fun resetLocalDemoWorkspace() {
        if (!isCloudSynced) {
            _selectedTaskId.value = null
            val count = localStore.resetLocalDemoData()
            _statusBanner.value = "فضای کار محلی بازنشانی شد و $count پروندهٔ نمونه دوباره بارگذاری گردید."
        } else {
            _statusBanner.value = "این عملیات فقط روی فضای کار محلی در دسترس است."
        }
    }

    fun setFilterUntilHour(hour: Int) { _filterUntilHour.value = hour.coerceIn(16, 23) }
    fun setFilterMode(mode: ExecutionMode?) { _filterMode.value = mode }
    fun setFilterMinNet(minToman: Int) { _filterMinNet.value = minToman.coerceAtLeast(0) }

    fun clearAiBrief() { _briefAiState.value = AiTaskState.Idle }
    fun consumeChainDraft() { _pendingChainDraft.value = null }

    fun seedSampleCases() {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val result = repository!!.seedStrategySampleCases()
                _isBusy.value = false
                result.onSuccess { count ->
                    _statusBanner.value = "$count پروندهٔ نمونه از ورکی بارگذاری شد."
                }.onFailure { err ->
                    _statusBanner.value = "خطا در بارگذاری نمونه‌ها: ${err.localizedMessage}"
                }
            }
        } else {
            val count = localStore.seedStrategySamples()
            _statusBanner.value = "$count پروندهٔ نمونهٔ ورکی به فضای کار اضافه شد."
        }
    }

    fun createTask(
        draft: TaskRecord,
        initialBranches: List<Triple<String, String, Int>> = emptyList(),
        onCreated: (String) -> Unit
    ) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val result = repository!!.createTask(draft.copy(userId = userId!!), initialBranches)
                _isBusy.value = false
                result.onSuccess { id ->
                    _statusBanner.value = "تسک با توافق نسخهٔ ۱ ثبت و همگام‌سازی شد."
                    _briefAiState.value = AiTaskState.Idle
                    onCreated(id)
                }.onFailure { err ->
                    _statusBanner.value = "ثبت تسک ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            val id = localStore.createTask(draft, initialBranches)
            _statusBanner.value = "تسک با توافق نسخهٔ ۱ ثبت شد."
            _briefAiState.value = AiTaskState.Idle
            onCreated(id)
        }
    }

    fun prepareChainedNextStage(parentTask: TaskRecord, onReady: () -> Unit) {
        val nextDraft = TaskRecord(
            userId = userId ?: TaskyarLocalStore.LOCAL_UID,
            title = "مرحلهٔ بعدی: آماده‌سازی خروجی «${parentTask.title.take(36)}»",
            templateKey = TaskTemplateKey.PRODUCT_FILE.name,
            category = parentTask.category,
            executionMode = ExecutionMode.ONLINE.name,
            commitmentType = parentTask.commitmentType,
            complexityLevel = (parentTask.complexityLevel - 1).coerceAtLeast(1),
            riskLevel = "GREEN",
            summary = "ادامهٔ زنجیره با استفاده از فقط فایل‌های تأییدشده و استاندارد نام‌گذاری مرحلهٔ قبل. پیام‌ها، شماره و بودجهٔ نفر قبلی خصوصی مانده‌اند.",
            inputsProvided = "فایل‌های منتخب و تأییدشده از مرحلهٔ قبل.",
            acceptanceCriteria = "سازگاری کامل شناسه‌ها با مرحلهٔ قبل و بدون مورد تکراری.",
            outOfScope = "تکرار عکاسی یا بازنگری مرحلهٔ پذیرفته‌شده.",
            deadlineText = "تا فردا ساعت ۲۰",
            estimatedMinutes = 60,
            revisionRounds = 1,
            accessRights = "دسترسی محدود فقط به فایل‌های منتخب؛ حذف پس از تسویه.",
            exceptionPolicy = "تأخیر در ورودی، ساعت این مرحله را شروع نمی‌کند.",
            grossFeeToman = 300_000,
            personalExpenseToman = 0,
            parentTaskId = parentTask.id,
            stageSummary = "متصل به خروجی تأییدشدهٔ پروندهٔ قبلی",
            expectedCount = 20,
            nextActionLabel = "پیشنهادها را ببین",
            roleContext = "REQUESTER"
        )
        _pendingChainDraft.value = nextDraft
        onReady()
    }

    fun acceptOpportunityAsTask(opp: MarketplaceOpportunity, onCreated: (String) -> Unit) {
        val tmpl = opp.templateKey
        val draft = TaskRecord(
            userId = userId ?: TaskyarLocalStore.LOCAL_UID,
            title = opp.title,
            templateKey = tmpl.name,
            category = opp.category,
            executionMode = opp.mode.name,
            commitmentType = opp.commitment.name,
            complexityLevel = tmpl.complexity,
            riskLevel = tmpl.risk.name,
            executionStatus = ExecutionStatus.READY_TO_START.name,
            paymentStatus = PaymentStatus.FUNDED.name,
            summary = opp.summary,
            acceptanceCriteria = tmpl.defaultAcceptance,
            inputsProvided = tmpl.defaultInputs,
            outOfScope = tmpl.defaultOutOfScope,
            deadlineText = opp.deadlineLabel,
            estimatedMinutes = opp.estimatedMinutes,
            revisionRounds = 1,
            accessRights = tmpl.defaultAccessRights,
            exceptionPolicy = tmpl.defaultException,
            locationArea = if (opp.mode == ExecutionMode.ONLINE) "" else tmpl.defaultLocation,
            grossFeeToman = opp.grossFeeToman,
            passThroughExpenseToman = opp.passThroughExpenseToman,
            commissionPercent = opp.commissionPercent,
            personalExpenseToman = opp.personalExpenseToman,
            expectedCount = tmpl.defaultExpectedCount,
            nextActionLabel = "تحویل را ثبت کن",
            roleContext = "EXECUTOR"
        )
        createTask(draft, onCreated = onCreated)
    }

    fun advanceTaskExecution(
        task: TaskRecord,
        nextExecution: ExecutionStatus,
        nextPayment: PaymentStatus,
        nextLabel: String,
        deliveryNote: String? = null,
        deliveryCount: Int? = null
    ) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.updateTaskStatus(
                    taskId = task.id,
                    executionStatus = nextExecution,
                    paymentStatus = nextPayment,
                    nextActionLabel = nextLabel,
                    hasOpenDispute = task.hasOpenDispute,
                    deliveryNote = deliveryNote,
                    deliveryCount = deliveryCount
                )
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "وضعیت به «${nextExecution.labelFa}» به‌روزرسانی شد."
                }.onFailure { err ->
                    _statusBanner.value = "به‌روزرسانی ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.updateTaskStatus(task.id, nextExecution, nextPayment, nextLabel, deliveryNote, deliveryCount)
            _statusBanner.value = "وضعیت به «${nextExecution.labelFa}» به‌روزرسانی شد."
        }
    }

    fun selectProposal(task: TaskRecord, proposerName: String, feeToman: Int, durationMinutes: Int) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.selectProposal(task, proposerName, feeToman, durationMinutes)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "پیشنهاد «$proposerName» با مبلغ و زمان جدید ثبت و تأمین وجه شد."
                }.onFailure { err ->
                    _statusBanner.value = "انتخاب پیشنهاد ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.selectProposal(task, proposerName, feeToman, durationMinutes)
            _statusBanner.value = "پیشنهاد «$proposerName» با مبلغ و زمان جدید ثبت و تأمین وجه شد."
        }
    }

    fun proposeChange(task: TaskRecord, note: String, newFee: Int, newMinutes: Int) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.proposeAgreementChange(task, note, newFee, newMinutes)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "درخواست تغییر ثبت شد. تا تأیید نهایی، نسخهٔ قبلی معتبر می‌ماند."
                }.onFailure { err ->
                    _statusBanner.value = "ثبت تغییر ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.proposeChange(task, note, newFee, newMinutes)
            _statusBanner.value = "درخواست تغییر ثبت شد. تا تأیید نهایی، نسخهٔ قبلی معتبر می‌ماند."
        }
    }

    fun resolveChange(task: TaskRecord, approve: Boolean) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.resolvePendingChange(task, approve)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = if (approve) "نسخهٔ جدید توافق فعال شد." else "تغییر رد شد و نسخهٔ قبلی معتبر ماند."
                }.onFailure { err ->
                    _statusBanner.value = "خطا: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.resolveChange(task, approve)
            _statusBanner.value = if (approve) "نسخهٔ جدید توافق فعال شد." else "تغییر رد شد و نسخهٔ قبلی معتبر ماند."
        }
    }

    fun updateBranch(
        taskId: String,
        branch: TaskBranch,
        status: BranchStatus,
        evidenceNote: String,
        paymentStatus: PaymentStatus
    ) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.updateBranch(taskId, branch.id, status, evidenceNote, paymentStatus)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "وضعیت «${branch.title}» ثبت شد."
                }.onFailure { err ->
                    _statusBanner.value = "خطا: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.updateBranch(taskId, branch.id, status, evidenceNote, paymentStatus)
            _statusBanner.value = "وضعیت «${branch.title}» ثبت شد."
        }
    }

    fun addBranch(taskId: String, title: String, responsibleName: String, feeToman: Int) {
        if (title.isBlank()) return
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.addBranch(taskId, title, responsibleName, feeToman)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "مرحله/شعبهٔ جدید اضافه شد."
                }.onFailure { err ->
                    _statusBanner.value = "خطا: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.addBranch(taskId, title, responsibleName, feeToman)
            _statusBanner.value = "مرحله/شعبهٔ جدید اضافه شد."
        }
    }

    fun fileDispute(
        task: TaskRecord,
        scenario: DisputeScenario,
        urgentSafety: Boolean,
        evidence: String,
        aiSummary: String = "",
        onDone: () -> Unit = {}
    ) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.fileDispute(
                    task = task,
                    scenario = scenario,
                    severity = if (urgentSafety) "SAFETY_URGENT" else "STANDARD",
                    evidenceSummary = evidence,
                    aiNeutralSummary = aiSummary
                )
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = if (urgentSafety) "گزارش ایمنی محرمانه ثبت شد و ارتباط مستقیم متوقف گردید." else "اختلاف با شمارهٔ پیگیری ثبت شد."
                    onDone()
                }.onFailure { err ->
                    _statusBanner.value = "ثبت اختلاف ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.fileDispute(task, scenario, urgentSafety, evidence, aiSummary)
            _statusBanner.value = if (urgentSafety) "گزارش ایمنی محرمانه ثبت شد و ارتباط مستقیم متوقف گردید." else "اختلاف با شمارهٔ پیگیری ثبت شد."
            onDone()
        }
    }

    fun logFeedback(title: String, actionType: String, reason: String, fee: Int = 0, note: String = "") {
        if (isCloudSynced) {
            viewModelScope.launch {
                repository!!.recordFeedback(title, actionType, reason, fee, note)
            }
        } else {
            localStore.recordFeedback(title, actionType, reason, fee, note)
        }
        _statusBanner.value = when (actionType) {
            "PROPOSED" -> "پیشنهاد شما ثبت شد."
            "QUESTION" -> "سؤال شفاف‌سازی ارسال شد."
            else -> "بازخورد «$reason» برای بهبود پیشنهادها ذخیره شد."
        }
    }

    fun updatePreferences(name: String, availableUntilHour: Int, minHourlyToman: Int, skills: List<String>) {
        if (isCloudSynced) {
            viewModelScope.launch {
                _isBusy.value = true
                val res = repository!!.updateProfilePreferences(name, availableUntilHour, minHourlyToman, skills)
                _isBusy.value = false
                res.onSuccess {
                    _statusBanner.value = "تنظیمات دسترسی و کف درآمد در ابر ذخیره شد."
                }.onFailure { err ->
                    _statusBanner.value = "ذخیره ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.updateProfile(name, availableUntilHour, minHourlyToman, skills)
            _statusBanner.value = "تنظیمات دسترسی و کف درآمد ذخیره شد."
        }
    }

    fun deleteTask(taskId: String, onDeleted: () -> Unit) {
        if (isCloudSynced) {
            viewModelScope.launch {
                val res = repository!!.deleteTask(taskId)
                res.onSuccess {
                    _statusBanner.value = "پرونده حذف شد."
                    onDeleted()
                }.onFailure { err ->
                    _statusBanner.value = "حذف ناموفق بود: ${err.localizedMessage}"
                }
            }
        } else {
            localStore.deleteTask(taskId)
            _statusBanner.value = "پرونده حذف شد."
            onDeleted()
        }
    }

    // AI Operations (PDF Page 25 — advisory only, works immediately via App Check!)
    fun runAiBriefDraft(rawNote: String) {
        if (rawNote.isBlank()) return
        viewModelScope.launch {
            _briefAiState.value = AiTaskState.Loading
            val res = aiService.draftBriefFromRawNote(rawNote)
            _briefAiState.value = res.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "خطا در تحلیل متن توسط دستیار هوشمند") }
            )
        }
    }

    fun runAiDeliveryCheck(task: TaskRecord, note: String, deliveredCount: Int) {
        viewModelScope.launch {
            _deliveryAiState.value = AiTaskState.Loading
            val res = aiService.checkDeliveryConsistency(task, note, deliveredCount)
            _deliveryAiState.value = res.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "خطا در بررسی هوشمند تحویل") }
            )
        }
    }

    fun runAiDisputeSummary(task: TaskRecord, scenario: DisputeScenario, evidence: String) {
        viewModelScope.launch {
            _disputeAiState.value = AiTaskState.Loading
            val res = aiService.summarizeDisputeNeutrally(task, scenario, evidence)
            _disputeAiState.value = res.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "خطا در خلاصه‌سازی پرونده") }
            )
        }
    }
}
