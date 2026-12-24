package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TaskyarRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با گوگل وارد شود.")

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("وارد نشده‌اید."))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().take(80).ifEmpty { "کاربر ورکی" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "executorLevel" to 1,
                    "requesterLevel" to 1,
                    "onTimeDeliveries" to 9,
                    "recentTotalDeliveries" to 10,
                    "repeatClients" to 2,
                    "avgResponseHours" to 5,
                    "settledInTimeCount" to 7,
                    "availableUntilHour" to 20,
                    "minHourlyToman" to 100_000,
                    "skills" to listOf("فایل فروش", "اکسل", "زیرنویس"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        displayName: String,
        availableUntilHour: Int,
        minHourlyToman: Int,
        skills: List<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val payload = mapOf(
                "displayName" to displayName.trim().take(80).ifEmpty { "کاربر ورکی" },
                "availableUntilHour" to availableUntilHour.coerceIn(0, 23),
                "minHourlyToman" to minHourlyToman.coerceIn(0, 50_000_000),
                "skills" to skills.take(12),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeTasks(userId: String): Flow<List<TaskRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "tasks"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TaskRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeBranches(userId: String, taskId: String): Flow<List<TaskBranch>> = flow {
        if (userId.isBlank() || taskId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "tasks/$taskId/branches"
        emitAll(
            db.collection("tasks").document(taskId).collection("branches")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TaskBranch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeRevisions(userId: String, taskId: String): Flow<List<AgreementRevision>> = flow {
        if (userId.isBlank() || taskId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "tasks/$taskId/revisions"
        emitAll(
            db.collection("tasks").document(taskId).collection("revisions")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AgreementRevision::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.versionNumber }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeDisputes(userId: String): Flow<List<DisputeRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "disputes"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DisputeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeFeedback(userId: String): Flow<List<ProposalFeedback>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "proposal_feedback"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProposalFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun createTask(
        draft: TaskRecord,
        initialBranches: List<Triple<String, String, Int>> = emptyList()
    ): Result<String> {
        var docPath = "tasks"
        return try {
            val uid = requireUserId()
            val safeTitle = draft.title.trim().take(140)
            require(safeTitle.length >= 2) { "عنوان کار باید حداقل ۲ کاراکتر باشد." }
            val docRef = db.collection("tasks").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to safeTitle,
                "templateKey" to draft.templateKey,
                "category" to draft.category.trim().take(60).ifEmpty { "عمومی" },
                "executionMode" to draft.executionMode,
                "commitmentType" to draft.commitmentType,
                "complexityLevel" to draft.complexityLevel.coerceIn(0, 4),
                "riskLevel" to draft.riskLevel,
                "executionStatus" to draft.executionStatus,
                "paymentStatus" to draft.paymentStatus,
                "hasOpenDispute" to draft.hasOpenDispute,
                "summary" to draft.summary.trim().take(1500),
                "acceptanceCriteria" to draft.acceptanceCriteria.trim().take(800),
                "inputsProvided" to draft.inputsProvided.trim().take(600),
                "outOfScope" to draft.outOfScope.trim().take(600),
                "deadlineText" to draft.deadlineText.trim().take(120),
                "estimatedMinutes" to draft.estimatedMinutes.coerceIn(5, 10000),
                "revisionRounds" to draft.revisionRounds.coerceIn(0, 10),
                "accessRights" to draft.accessRights.trim().take(400),
                "exceptionPolicy" to draft.exceptionPolicy.trim().take(600),
                "grossFeeToman" to draft.grossFeeToman.coerceIn(0, 100_000_000),
                "passThroughExpenseToman" to draft.passThroughExpenseToman.coerceIn(0, 50_000_000),
                "commissionPercent" to draft.commissionPercent.coerceIn(0, 30),
                "personalExpenseToman" to draft.personalExpenseToman.coerceIn(0, 50_000_000),
                "versionNumber" to 1,
                "nextActionLabel" to draft.nextActionLabel.trim().take(80),
                "roleContext" to draft.roleContext,
                "expectedCount" to draft.expectedCount.coerceIn(0, 10000),
                "deliveryCount" to draft.deliveryCount.coerceIn(0, 10000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (draft.locationArea.isNotBlank() && draft.executionMode != ExecutionMode.ONLINE.name) {
                payload["locationArea"] = draft.locationArea.trim().take(200)
            }
            if (draft.parentTaskId.isNotBlank()) {
                payload["parentTaskId"] = draft.parentTaskId.trim().take(128)
            }
            if (draft.stageSummary.isNotBlank()) {
                payload["stageSummary"] = draft.stageSummary.trim().take(500)
            }
            if (draft.deliveryNote.isNotBlank()) {
                payload["deliveryNote"] = draft.deliveryNote.trim().take(1000)
            }

            docRef.set(payload.filterValues { it != null }).await()

            // Create initial Revision v1
            val revRef = docRef.collection("revisions").document()
            revRef.set(
                mapOf(
                    "userId" to uid,
                    "versionNumber" to 1,
                    "feeToman" to draft.grossFeeToman.coerceIn(0, 100_000_000),
                    "estimatedMinutes" to draft.estimatedMinutes.coerceIn(5, 10000),
                    "changeReason" to "نسخهٔ اولیهٔ توافق",
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Optional branches / stages
            initialBranches.forEach { (bTitle, bOwner, bFee) ->
                val bRef = docRef.collection("branches").document()
                bRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to bTitle.take(120),
                        "responsibleName" to bOwner.take(80),
                        "status" to BranchStatus.PENDING.name,
                        "evidenceNote" to "",
                        "feeToman" to bFee.coerceIn(0, 50_000_000),
                        "paymentStatus" to PaymentStatus.PENDING.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(
        taskId: String,
        executionStatus: ExecutionStatus,
        paymentStatus: PaymentStatus,
        nextActionLabel: String,
        hasOpenDispute: Boolean,
        deliveryNote: String? = null,
        deliveryCount: Int? = null
    ): Result<Unit> {
        val docPath = "tasks/$taskId"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "executionStatus" to executionStatus.name,
                "paymentStatus" to paymentStatus.name,
                "hasOpenDispute" to hasOpenDispute,
                "nextActionLabel" to nextActionLabel.take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (deliveryNote != null) payload["deliveryNote"] = deliveryNote.take(1000)
            if (deliveryCount != null) payload["deliveryCount"] = deliveryCount.coerceIn(0, 10000)
            db.document(docPath).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun selectProposal(
        task: TaskRecord,
        proposerName: String,
        feeToman: Int,
        durationMinutes: Int
    ): Result<Unit> {
        val docPath = "tasks/${task.id}"
        return try {
            val uid = requireUserId()
            db.document(docPath).update(
                mapOf(
                    "grossFeeToman" to feeToman.coerceIn(0, 100_000_000),
                    "estimatedMinutes" to durationMinutes.coerceIn(5, 10000),
                    "executionStatus" to ExecutionStatus.READY_TO_START.name,
                    "paymentStatus" to PaymentStatus.FUNDED.name,
                    "nextActionLabel" to "شروع با $proposerName".take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("tasks").document(task.id).collection("revisions").document().set(
                mapOf(
                    "userId" to uid,
                    "versionNumber" to task.versionNumber,
                    "feeToman" to feeToman.coerceIn(0, 100_000_000),
                    "estimatedMinutes" to durationMinutes.coerceIn(5, 10000),
                    "changeReason" to "انتخاب پیشنهاد «$proposerName» و تأمین وجه",
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun proposeAgreementChange(
        task: TaskRecord,
        note: String,
        newFeeToman: Int,
        newMinutes: Int
    ): Result<Unit> {
        val docPath = "tasks/${task.id}"
        return try {
            val uid = requireUserId()
            val nextVersion = (task.versionNumber + 1).coerceAtMost(50)
            db.document(docPath).update(
                mapOf(
                    "pendingChangeNote" to note.trim().take(600),
                    "pendingChangeFeeToman" to newFeeToman.coerceIn(0, 100_000_000),
                    "pendingChangeMinutes" to newMinutes.coerceIn(5, 10000),
                    "nextActionLabel" to "نسخهٔ $nextVersion را تأیید کن",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("tasks").document(task.id).collection("revisions").document().set(
                mapOf(
                    "userId" to uid,
                    "versionNumber" to nextVersion,
                    "feeToman" to newFeeToman.coerceIn(0, 100_000_000),
                    "estimatedMinutes" to newMinutes.coerceIn(5, 10000),
                    "changeReason" to note.trim().take(600).ifEmpty { "درخواست تغییر دامنه" },
                    "status" to "PENDING_APPROVAL",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resolvePendingChange(task: TaskRecord, approve: Boolean): Result<Unit> {
        val docPath = "tasks/${task.id}"
        return try {
            val uid = requireUserId()
            val updates = if (approve && task.pendingChangeFeeToman > 0) {
                mapOf(
                    "versionNumber" to (task.versionNumber + 1).coerceAtMost(50),
                    "grossFeeToman" to task.pendingChangeFeeToman.coerceIn(0, 100_000_000),
                    "estimatedMinutes" to task.pendingChangeMinutes.coerceIn(5, 10000),
                    "pendingChangeNote" to "",
                    "pendingChangeFeeToman" to 0,
                    "pendingChangeMinutes" to 0,
                    "nextActionLabel" to "تحویل را بررسی کن",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "pendingChangeNote" to "",
                    "pendingChangeFeeToman" to 0,
                    "pendingChangeMinutes" to 0,
                    "nextActionLabel" to "توافق قبلی معتبر است",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.document(docPath).update(updates).await()

            val revSnap = db.collection("tasks").document(task.id).collection("revisions")
                .whereEqualTo("userId", uid)
                .get().await()
            revSnap.documents.forEach { doc ->
                val status = doc.getString("status") ?: ""
                if (status == "PENDING_APPROVAL") {
                    doc.reference.update("status", if (approve) "ACTIVE" else "REJECTED").await()
                } else if (approve && status == "ACTIVE") {
                    doc.reference.update("status", "SUPERSEDED").await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBranch(
        taskId: String,
        branchId: String,
        status: BranchStatus,
        evidenceNote: String,
        paymentStatus: PaymentStatus
    ): Result<Unit> {
        val docPath = "tasks/$taskId/branches/$branchId"
        return try {
            requireUserId()
            db.document(docPath).update(
                mapOf(
                    "status" to status.name,
                    "evidenceNote" to evidenceNote.trim().take(600),
                    "paymentStatus" to paymentStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addBranch(taskId: String, title: String, responsibleName: String, feeToman: Int): Result<Unit> {
        val path = "tasks/$taskId/branches"
        return try {
            val uid = requireUserId()
            db.collection("tasks").document(taskId).collection("branches").document().set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(120),
                    "responsibleName" to responsibleName.trim().take(80),
                    "status" to BranchStatus.PENDING.name,
                    "evidenceNote" to "",
                    "feeToman" to feeToman.coerceIn(0, 50_000_000),
                    "paymentStatus" to PaymentStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fileDispute(
        task: TaskRecord,
        scenario: DisputeScenario,
        severity: String,
        evidenceSummary: String,
        aiNeutralSummary: String = ""
    ): Result<String> {
        var docPath = "disputes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("disputes").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "taskId" to task.id,
                "taskTitle" to task.title.take(140),
                "scenario" to scenario.name,
                "severity" to severity,
                "evidenceSummary" to evidenceSummary.trim().take(1500),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (aiNeutralSummary.isNotBlank()) {
                payload["aiNeutralSummary"] = aiNeutralSummary.trim().take(2000)
            }
            docRef.set(payload).await()

            // Flag task independently without auto-closing
            if (task.executionStatus != ExecutionStatus.CLOSED.name) {
                db.collection("tasks").document(task.id).update(
                    mapOf(
                        "hasOpenDispute" to true,
                        "paymentStatus" to PaymentStatus.DISPUTED.name,
                        "nextActionLabel" to if (severity == "SAFETY_URGENT") "گزارش ایمنی در بررسی" else "اختلاف در بررسی",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordFeedback(
        taskTitle: String,
        actionType: String,
        reason: String,
        proposedFeeToman: Int,
        note: String
    ): Result<Unit> {
        val path = "proposal_feedback"
        return try {
            val uid = requireUserId()
            db.collection(path).document().set(
                mapOf(
                    "userId" to uid,
                    "taskTitle" to taskTitle.trim().take(140),
                    "actionType" to actionType,
                    "reason" to reason.trim().take(120),
                    "proposedFeeToman" to proposedFeeToman.coerceIn(0, 100_000_000),
                    "note" to note.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        val docPath = "tasks/$taskId"
        return try {
            requireUserId()
            db.document(docPath).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStrategySampleCases(): Result<Int> {
        return try {
            val uid = requireUserId()
            var created = 0

            // Case 1 (Page 10): Online product file with pending v2 change request (350k -> 500k)
            val c1 = TaskTemplateKey.PRODUCT_FILE
            val r1 = createTask(
                TaskRecord(
                    userId = uid,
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
                    deliveryNote = "فایل قابل ویرایش با ۲۰ شناسه یکتا و فهرست ۲ ردیف قیمت نامعلوم آماده شد.",
                    deliveryCount = 20,
                    expectedCount = 20,
                    nextActionLabel = "نسخهٔ ۲ را تأیید کن",
                    roleContext = "REQUESTER"
                )
            )
            if (r1.isSuccess) {
                val id1 = r1.getOrThrow()
                created++
                db.collection("tasks").document(id1).update(
                    mapOf(
                        "pendingChangeNote" to "افزودن توضیح کوتاه فروش برای هر ۲۰ محصول و تمدید ۲ ساعته تا ساعت ۲۲",
                        "pendingChangeFeeToman" to 500_000,
                        "pendingChangeMinutes" to 120,
                        "nextActionLabel" to "نسخهٔ ۲ را تأیید کن",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("tasks").document(id1).collection("revisions").document().set(
                    mapOf(
                        "userId" to uid,
                        "versionNumber" to 2,
                        "feeToman" to 500_000,
                        "estimatedMinutes" to 120,
                        "changeReason" to "افزودن توضیح کوتاه فروش برای هر ۲۰ محصول",
                        "status" to "PENDING_APPROVAL",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Case 2 (Page 11): Effort-based 3-branch stock check
            val c2 = TaskTemplateKey.STOCK_CHECK
            val r2 = createTask(
                draft = TaskRecord(
                    userId = uid,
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
                    roleContext = "EXECUTOR"
                ),
                initialBranches = listOf(
                    Triple("شعبهٔ ۱ — مرکز", "مسئول شعبه ۱", 120_000),
                    Triple("شعبهٔ ۲ — شمال", "مسئول شعبه ۲", 120_000),
                    Triple("شعبهٔ ۳ — غرب", "مسئول شعبه ۳", 50_000)
                )
            )
            if (r2.isSuccess) {
                val id2 = r2.getOrThrow()
                created++
                val branches = db.collection("tasks").document(id2).collection("branches")
                    .whereEqualTo("userId", uid).get().await().documents
                branches.forEachIndexed { idx, doc ->
                    val status = when (idx) {
                        0 -> BranchStatus.AVAILABLE
                        1 -> BranchStatus.UNAVAILABLE
                        else -> BranchStatus.CLOSED_UNEXPECTED
                    }
                    val note = when (idx) {
                        0 -> "کد مدل، ساعت و تأیید مسئول ثبت شد — موجود."
                        1 -> "فرم تکمیل شد — ناموجود (تحویل معتبر)."
                        else -> "تلاش تماس ثبت شد؛ شعبه برخلاف هماهنگی بسته بود."
                    }
                    doc.reference.update(
                        mapOf(
                            "status" to status.name,
                            "evidenceNote" to note,
                            "paymentStatus" to PaymentStatus.READY_TO_SETTLE.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Case 3 (Page 12): Hybrid 3-person 3-payout catalog chain
            val c3 = TaskTemplateKey.HYBRID_CATALOG
            val r3 = createTask(
                draft = TaskRecord(
                    userId = uid,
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
                    roleContext = "REQUESTER"
                ),
                initialBranches = listOf(
                    Triple("مرحلهٔ ۱: عکاسی ۱۰ کالا", "نرگس", 600_000),
                    Triple("مرحلهٔ ۲: آماده‌سازی ۲۰ فایل مربعی", "امیر", 300_000),
                    Triple("مرحلهٔ ۳: فایل فروش", "سینا", 350_000)
                )
            )
            if (r3.isSuccess) {
                val id3 = r3.getOrThrow()
                created++
                val stages = db.collection("tasks").document(id3).collection("branches")
                    .whereEqualTo("userId", uid).get().await().documents
                stages.forEachIndexed { idx, doc ->
                    doc.reference.update(
                        mapOf(
                            "status" to if (idx == 0) BranchStatus.ACCEPTED.name else BranchStatus.PENDING.name,
                            "evidenceNote" to if (idx == 0) "۲۰ عکس از ۱۰ کالا از دو زاویه با شناسه تأیید شد." else "در انتظار شروع پس از تکمیل ورودی",
                            "paymentStatus" to if (idx == 0) PaymentStatus.CONFIRMED.name else PaymentStatus.PENDING.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tasks/seed")
            Result.failure(e)
        }
    }

    private fun logIfActiveFirestoreError(
        error: Throwable,
        op: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
    }
}
