package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppConfigDoc
import com.example.model.NotificationDoc
import com.example.model.ReferralRecordDoc
import com.example.model.SurveyTaskDoc
import com.example.model.TransactionType
import com.example.model.UserProfileDoc
import com.example.model.WalletTransactionDoc
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequestDoc
import com.example.model.WithdrawalStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class RewardsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserProfileInitialized(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(uid)
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user mismatch" }
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.ifBlank { "Moha Member" }.take(40)
                val codeSuffix = uid.takeLast(4).uppercase(Locale.US)
                val refCode = "MOHA-$codeSuffix"
                val initialProfile = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email.take(120),
                    "memberTier" to "Gold Explorer",
                    "pointsBalance" to 500L,
                    "totalEarned" to 500L,
                    "totalRedeemed" to 0L,
                    "checkInStreak" to 0L,
                    "checkedInToday" to false,
                    "referralCode" to refCode,
                    "referralBonusEarned" to 0L,
                    "completedSurveyIds" to emptyList<String>(),
                    "claimedTaskIds" to emptyList<String>(),
                    "wheelSpinsToday" to 0L,
                    "blitzBestScore" to 0L,
                    "luckyWinsCount" to 0L,
                    "darkThemeEnabled" to true,
                    "hapticsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(initialProfile).await()

                // Seed welcome transaction & welcome notification
                val txRef = docRef.collection("transactions").document()
                txRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome Bonus",
                        "subtitle" to "Starter reward points credited",
                        "pointsDelta" to 500L,
                        "txType" to TransactionType.CHECKIN.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val notifRef = docRef.collection("notifications").document()
                notifRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome to Cash Rewards!",
                        "message" to "You received +500 starter pts. Complete surveys and mini-games to earn more.",
                        "category" to "System",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAppConfig(): Flow<AppConfigDoc> =
        db.collection("appConfig").document("rewards")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(AppConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppConfigDoc()
                } else {
                    AppConfigDoc()
                }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (fsError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    fsError?.code == FirebaseFirestoreException.Code.NOT_FOUND
                ) {
                    emit(AppConfigDoc())
                } else {
                    throw error
                }
            }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeTransactions(userId: String): Flow<List<WalletTransactionDoc>> =
        db.collection("users").document(userId).collection("transactions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snap ->
                snap.toObjects(WalletTransactionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeReferrals(userId: String): Flow<List<ReferralRecordDoc>> =
        db.collection("users").document(userId).collection("referrals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeNotifications(userId: String): Flow<List<NotificationDoc>> =
        db.collection("users").document(userId).collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeUserWithdrawals(userId: String): Flow<List<WithdrawalRequestDoc>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeCustomSurveys(): Flow<List<SurveyTaskDoc>> =
        db.collection("surveys")
            .snapshots()
            .map { snap ->
                snap.toObjects(SurveyTaskDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeAllWithdrawalsForAdmin(): Flow<List<WithdrawalRequestDoc>> = flow {
        requireUserId()
        emitAll(
            db.collection("withdrawals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WithdrawalRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
        )
    }

    fun observeAdminUsersCount(): Flow<Int> = flow {
        requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.size() }
        )
    }

    suspend fun recordEarningsEvent(
        userId: String,
        title: String,
        subtitle: String,
        pointsDelta: Int,
        txType: TransactionType,
        extraProfileFields: Map<String, Any> = emptyMap(),
        notificationTitle: String? = null,
        notificationMessage: String? = null
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId) { "Refusing cross-user mutation" }
            require(pointsDelta != 0) { "Points delta cannot be zero" }

            val updates = mutableMapOf<String, Any>(
                "pointsBalance" to FieldValue.increment(pointsDelta.toLong()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (pointsDelta > 0) {
                updates["totalEarned"] = FieldValue.increment(pointsDelta.toLong())
            }
            updates.putAll(extraProfileFields)

            userRef.update(updates).await()

            val txRef = userRef.collection("transactions").document()
            txRef.set(
                mapOf(
                    "userId" to userId,
                    "title" to title.take(100),
                    "subtitle" to subtitle.take(160),
                    "pointsDelta" to pointsDelta.toLong(),
                    "txType" to txType.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (!notificationTitle.isNullOrBlank() && !notificationMessage.isNullOrBlank()) {
                val nRef = userRef.collection("notifications").document()
                nRef.set(
                    mapOf(
                        "userId" to userId,
                        "title" to notificationTitle.take(100),
                        "message" to notificationMessage.take(300),
                        "category" to txType.name,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(userId: String, fields: Map<String, Any>): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId)
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        userId: String,
        userEmail: String,
        method: WithdrawalMethod,
        destination: String,
        pointsCost: Int,
        amountLabel: String
    ): Result<WithdrawalRequestDoc> {
        val withdrawalRef = db.collection("withdrawals").document()
        val userRef = db.collection("users").document(userId)
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId)
            val cleanDest = destination.trim().take(120)
            require(cleanDest.length >= 3) { "Please enter a valid ${method.inputLabel}" }
            require(pointsCost >= 100) { "Minimum withdrawal is 100 pts" }

            // Check balance server-side via snapshot before deducting
            val userSnap = userRef.get().await()
            val currentBalance = userSnap.getLong("pointsBalance") ?: 0L
            require(currentBalance >= pointsCost) { "Insufficient points balance" }

            val payload = mapOf(
                "userId" to userId,
                "userEmail" to userEmail.take(120),
                "method" to method.code,
                "destination" to cleanDest,
                "pointsSpent" to pointsCost.toLong(),
                "amountLabel" to amountLabel.take(40),
                "status" to WithdrawalStatus.PENDING.name,
                "voucherOrRefCode" to "",
                "adminNote" to "Awaiting admin verification",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            withdrawalRef.set(payload).await()

            userRef.update(
                mapOf(
                    "pointsBalance" to FieldValue.increment(-pointsCost.toLong()),
                    "totalRedeemed" to FieldValue.increment(pointsCost.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            userRef.collection("transactions").document().set(
                mapOf(
                    "userId" to userId,
                    "title" to "${method.displayName} Request",
                    "subtitle" to "$amountLabel -> $cleanDest",
                    "pointsDelta" to (-pointsCost).toLong(),
                    "txType" to TransactionType.WITHDRAWAL.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            userRef.collection("notifications").document().set(
                mapOf(
                    "userId" to userId,
                    "title" to "${method.displayName} Submitted",
                    "message" to "$amountLabel request for $cleanDest is now PENDING admin review.",
                    "category" to "Withdrawal",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                WithdrawalRequestDoc(
                    id = withdrawalRef.id,
                    userId = userId,
                    userEmail = userEmail,
                    method = method.code,
                    destination = cleanDest,
                    pointsSpent = pointsCost.toLong(),
                    amountLabel = amountLabel,
                    status = WithdrawalStatus.PENDING.name
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, withdrawalRef.path)
            Result.failure(e)
        }
    }

    suspend fun addReferralRecord(
        userId: String,
        friendName: String,
        friendEarned: Int,
        commissionPercent: Int
    ): Result<Int> {
        val refDoc = db.collection("users").document(userId).collection("referrals").document()
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId)
            val bonus = ((friendEarned * commissionPercent) / 100.0).toInt().coerceAtLeast(1)

            refDoc.set(
                mapOf(
                    "userId" to userId,
                    "friendName" to friendName.take(50),
                    "joinedLabel" to "Joined recently",
                    "friendEarned" to friendEarned.toLong(),
                    "commissionPercent" to commissionPercent.toLong(),
                    "commissionEarned" to bonus.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            recordEarningsEvent(
                userId = userId,
                title = "$commissionPercent% Referral Commission",
                subtitle = "$friendName earned $friendEarned pts",
                pointsDelta = bonus,
                txType = TransactionType.REFERRAL,
                extraProfileFields = mapOf("referralBonusEarned" to FieldValue.increment(bonus.toLong())),
                notificationTitle = "+$bonus Pts Referral Commission",
                notificationMessage = "$friendName earned $friendEarned pts. Your $commissionPercent% commission (+$bonus pts) was credited."
            )
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, refDoc.path)
            Result.failure(e)
        }
    }

    suspend fun simulateFriendEarning(
        userId: String,
        referralDocId: String,
        friendName: String,
        additionalEarned: Int,
        commissionPercent: Int
    ): Result<Int> {
        val refDoc = db.collection("users").document(userId).collection("referrals").document(referralDocId)
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId)
            val bonus = ((additionalEarned * commissionPercent) / 100.0).toInt().coerceAtLeast(1)

            refDoc.update(
                mapOf(
                    "friendEarned" to FieldValue.increment(additionalEarned.toLong()),
                    "commissionPercent" to commissionPercent.toLong(),
                    "commissionEarned" to FieldValue.increment(bonus.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            recordEarningsEvent(
                userId = userId,
                title = "$commissionPercent% Referral Commission",
                subtitle = "$friendName earned +$additionalEarned pts",
                pointsDelta = bonus,
                txType = TransactionType.REFERRAL,
                extraProfileFields = mapOf("referralBonusEarned" to FieldValue.increment(bonus.toLong()))
            )
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, refDoc.path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(userId: String, unreadIds: List<String>): Result<Unit> {
        return try {
            val activeUid = requireUserId()
            check(activeUid == userId)
            if (unreadIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unreadIds.forEach { nid ->
                val ref = db.collection("users").document(userId).collection("notifications").document(nid)
                batch.update(ref, mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId/notifications")
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun adminUpdateConfig(
        commissionPercent: Int,
        minWithdrawalPoints: Int,
        adsEnabled: Boolean
    ): Result<Unit> {
        val configRef = db.collection("appConfig").document("rewards")
        return try {
            requireUserId()
            require(commissionPercent in 1..50) { "Commission must be between 1% and 50%" }
            require(minWithdrawalPoints in 100..100000) { "Min withdrawal must be 100..100,000 pts" }

            configRef.set(
                mapOf(
                    "referralCommissionPercent" to commissionPercent.toLong(),
                    "minWithdrawalPoints" to minWithdrawalPoints.toLong(),
                    "adsEnabled" to adsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, configRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminProcessWithdrawal(
        withdrawal: WithdrawalRequestDoc,
        newStatus: WithdrawalStatus,
        refOrVoucherCode: String,
        adminNote: String
    ): Result<Unit> {
        val wdRef = db.collection("withdrawals").document(withdrawal.id)
        return try {
            requireUserId()
            require(withdrawal.id.isNotBlank()) { "Withdrawal ID required" }

            wdRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "voucherOrRefCode" to refOrVoucherCode.take(60),
                    "adminNote" to adminNote.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (newStatus == WithdrawalStatus.REJECTED && withdrawal.pointsSpent > 0L) {
                val targetUserRef = db.collection("users").document(withdrawal.userId)
                targetUserRef.update(
                    mapOf(
                        "pointsBalance" to FieldValue.increment(withdrawal.pointsSpent),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                targetUserRef.collection("transactions").document().set(
                    mapOf(
                        "userId" to withdrawal.userId,
                        "title" to "${WithdrawalMethod.fromCode(withdrawal.method).displayName} Refund",
                        "subtitle" to "Withdrawal request rejected — points returned",
                        "pointsDelta" to withdrawal.pointsSpent,
                        "txType" to TransactionType.WITHDRAWAL.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Notify target user
            val notifRef = db.collection("users").document(withdrawal.userId)
                .collection("notifications").document()
            val statusText = if (newStatus == WithdrawalStatus.APPROVED) "Approved" else "Rejected"
            notifRef.set(
                mapOf(
                    "userId" to withdrawal.userId,
                    "title" to "Withdrawal $statusText",
                    "message" to "${withdrawal.amountLabel} (${withdrawal.method}) was $statusText. ${refOrVoucherCode.ifBlank { adminNote }}",
                    "category" to "Withdrawal",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, wdRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateSurvey(
        title: String,
        category: String,
        description: String,
        durationMinutes: Int,
        pointsReward: Int,
        featured: Boolean
    ): Result<Unit> {
        val srvRef = db.collection("surveys").document()
        return try {
            requireUserId()
            require(title.trim().length in 3..100) { "Title must be 3–100 chars" }
            require(description.trim().length in 3..300) { "Description must be 3–300 chars" }
            require(pointsReward in 10..5000) { "Points must be 10–5000" }

            srvRef.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "category" to category.trim().take(40),
                    "description" to description.trim().take(300),
                    "durationMinutes" to durationMinutes.coerceIn(1, 60).toLong(),
                    "pointsReward" to pointsReward.toLong(),
                    "active" to true,
                    "featured" to featured,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, srvRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleSurveyActive(surveyId: String, active: Boolean): Result<Unit> {
        val srvRef = db.collection("surveys").document(surveyId)
        return try {
            requireUserId()
            srvRef.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, srvRef.path)
            Result.failure(e)
        }
    }
}
