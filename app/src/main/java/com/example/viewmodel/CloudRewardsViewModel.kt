package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoSeedData
import com.example.data.RewardsRepository
import com.example.model.AppConfigDoc
import com.example.model.CashRewardsUiState
import com.example.model.NotificationDoc
import com.example.model.QuestionType
import com.example.model.ReferralRecordDoc
import com.example.model.Survey
import com.example.model.SurveyQuestion
import com.example.model.SurveyTaskDoc
import com.example.model.TransactionType
import com.example.model.UserProfileDoc
import com.example.model.WalletTransactionDoc
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequestDoc
import com.example.model.WithdrawalStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val ADMIN_EMAIL = "aminibro88@gmail.com"
private const val TAG = "CloudRewardsVM"

private data class CombinedAdminSnapshot(
    val customSurveys: List<SurveyTaskDoc>,
    val allWithdrawals: List<WithdrawalRequestDoc>,
    val usersCount: Int
)

private data class CombinedUserStream(
    val profile: UserProfileDoc?,
    val config: AppConfigDoc,
    val transactions: List<WalletTransactionDoc>,
    val referrals: List<ReferralRecordDoc>,
    val notifications: List<NotificationDoc>,
    val withdrawals: List<WithdrawalRequestDoc>
)

class CloudRewardsViewModel(
    private val repository: RewardsRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val currentDisplayName: String,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private val isAdmin: Boolean =
        currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true) && isEmailVerified

    private val surveyProgressFlow = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val localActionCounts = MutableStateFlow(LocalSessionCounts())

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastEvent = _toastEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            val initResult = repository.ensureUserProfileInitialized(
                uid = currentUserId,
                displayName = currentDisplayName,
                email = currentUserEmail
            )
            initResult.onFailure { err ->
                _toastEvent.tryEmit("Sync warning: ${err.localizedMessage ?: "Unable to initialize cloud profile"}")
            }
        }
    }

    private val userCoreFlow = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeAppConfig(),
        repository.observeTransactions(currentUserId),
        repository.observeReferrals(currentUserId),
        repository.observeNotifications(currentUserId),
        repository.observeUserWithdrawals(currentUserId)
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CombinedUserStream(
            profile = values[0] as UserProfileDoc?,
            config = values[1] as AppConfigDoc,
            transactions = values[2] as List<WalletTransactionDoc>,
            referrals = values[3] as List<ReferralRecordDoc>,
            notifications = values[4] as List<NotificationDoc>,
            withdrawals = values[5] as List<WithdrawalRequestDoc>
        )
    }

    private val adminStreamFlow = if (isAdmin) {
        combine(
            repository.observeCustomSurveys(),
            repository.observeAllWithdrawalsForAdmin(),
            repository.observeAdminUsersCount()
        ) { surveys, withdrawals, count ->
            CombinedAdminSnapshot(surveys, withdrawals, count)
        }
    } else {
        combine(
            repository.observeCustomSurveys(),
            flowOf(emptyList<WithdrawalRequestDoc>()),
            flowOf(0)
        ) { surveys, withdrawals, count ->
            CombinedAdminSnapshot(surveys, withdrawals, count)
        }
    }

    val uiState: StateFlow<CashRewardsUiState> = combine(
        userCoreFlow,
        adminStreamFlow,
        surveyProgressFlow,
        localActionCounts
    ) { userCore, adminData, progressMap, sessionCounts ->
        val profile = userCore.profile
        val totalEarned = (profile?.totalEarned ?: 0L).toInt()
        val computedTier = when {
            totalEarned >= 2500 -> "Diamond VIP"
            totalEarned >= 1500 -> "Platinum Pro"
            totalEarned >= 800 -> "Gold Explorer"
            else -> "Silver Starter"
        }

        val dynamicSurveys = adminData.customSurveys
            .filter { it.active }
            .map { doc ->
                Survey(
                    id = doc.id,
                    title = doc.title,
                    category = doc.category,
                    description = doc.description,
                    durationMinutes = doc.durationMinutes.toInt().coerceAtLeast(1),
                    pointsReward = doc.pointsReward.toInt().coerceAtLeast(10),
                    isFeatured = doc.featured,
                    questions = listOf(
                        SurveyQuestion(
                            id = "${doc.id}_q1",
                            prompt = "How relevant is \"${doc.title}\" to your daily habits?",
                            type = QuestionType.RatingScale
                        ),
                        SurveyQuestion(
                            id = "${doc.id}_q2",
                            prompt = "Which option best describes your experience?",
                            type = QuestionType.SingleChoice,
                            options = listOf("Very helpful", "Moderately useful", "Exploring options", "Needs improvement")
                        )
                    )
                )
            }

        val allSurveys = dynamicSurveys + DemoSeedData.surveys
        val completedIds = profile?.completedSurveyIds?.toSet().orEmpty()
        val claimedTasks = profile?.claimedTaskIds?.toSet().orEmpty()
        val checkedToday = profile?.checkedInToday ?: false
        val streak = (profile?.checkInStreak ?: 0L).toInt()
        val spins = (profile?.wheelSpinsToday ?: 0L).toInt()
        val blitzBest = (profile?.blitzBestScore ?: 0L).toInt()
        val luckyWins = (profile?.luckyWinsCount ?: 0L).toInt()

        val tasks = DemoSeedData.dailyTasks.map { t ->
            val current = when (t.id) {
                "task_checkin" -> if (checkedToday) 1 else 0
                "task_survey" -> completedIds.size.coerceAtMost(t.targetCount)
                "task_game" -> sessionCounts.gamesPlayedToday.coerceAtMost(t.targetCount)
                "task_referral" -> userCore.referrals.size.coerceAtMost(t.targetCount)
                else -> 0
            }
            t.copy(currentCount = current, isClaimed = t.id in claimedTasks)
        }

        val achievements = DemoSeedData.initialAchievements.map { ach ->
            val progress = when (ach.id) {
                "ach_streak" -> streak
                "ach_survey" -> completedIds.size
                "ach_gamer" -> spins + luckyWins + (if (blitzBest > 0) 1 else 0)
                "ach_redeem" -> userCore.withdrawals.size
                "ach_referral" -> userCore.referrals.size
                else -> 0
            }
            ach.copy(currentProgress = progress)
        }

        val challenges = DemoSeedData.initialGameChallenges.map { ch ->
            val prog = when (ch.id) {
                "ch_wheel" -> spins.coerceAtMost(ch.targetProgress)
                "ch_blitz" -> blitzBest.coerceAtMost(ch.targetProgress)
                "ch_flip" -> luckyWins.coerceAtMost(ch.targetProgress)
                else -> 0
            }
            ch.copy(currentProgress = prog, isClaimed = ch.id in claimedTasks)
        }

        CashRewardsUiState(
            userId = currentUserId,
            userName = profile?.displayName?.ifBlank { currentDisplayName } ?: currentDisplayName,
            userEmail = profile?.email?.ifBlank { currentUserEmail } ?: currentUserEmail,
            adminAccess = isAdmin,
            memberTier = computedTier,
            demoPoints = (profile?.pointsBalance ?: 0L).toInt(),
            totalDemoEarned = totalEarned,
            totalDemoRedeemed = (profile?.totalRedeemed ?: 0L).toInt(),
            checkInStreak = streak,
            checkedInToday = checkedToday,
            referralCode = profile?.referralCode?.ifBlank { "MOHA-${currentUserId.takeLast(4).uppercase()}" }
                ?: "MOHA-${currentUserId.takeLast(4).uppercase()}",
            commissionPercent = userCore.config.referralCommissionPercent.toInt().coerceIn(1, 50),
            minWithdrawalPoints = userCore.config.minWithdrawalPoints.toInt().coerceAtLeast(100),
            adsEnabled = userCore.config.adsEnabled,
            darkThemeEnabled = profile?.darkThemeEnabled ?: true,
            hapticsEnabled = profile?.hapticsEnabled ?: true,
            surveys = allSurveys,
            adminSurveyDocs = adminData.customSurveys,
            completedSurveyIds = completedIds,
            surveyProgressMap = progressMap,
            dailyTasks = tasks,
            payoutOptions = DemoSeedData.payoutOptions,
            withdrawals = userCore.withdrawals,
            adminWithdrawals = adminData.allWithdrawals,
            adminUsersCount = adminData.usersCount,
            transactions = userCore.transactions,
            referralFriends = userCore.referrals,
            achievements = achievements,
            gameChallenges = challenges,
            notifications = userCore.notifications,
            faqs = DemoSeedData.faqs,
            wheelSpinsToday = spins,
            blitzBestScore = blitzBest,
            luckyMatchesCount = luckyWins,
            isLoading = false,
            errorMessage = null
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing cloud state", rootError)
        emit(
            CashRewardsUiState(
                userId = currentUserId,
                userName = currentDisplayName,
                userEmail = currentUserEmail,
                adminAccess = isAdmin,
                surveys = DemoSeedData.surveys,
                payoutOptions = DemoSeedData.payoutOptions,
                faqs = DemoSeedData.faqs,
                isLoading = false,
                errorMessage = rootError.localizedMessage ?: "Failed to sync with Cloud Firestore"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CashRewardsUiState(
            userId = currentUserId,
            userName = currentDisplayName,
            userEmail = currentUserEmail,
            adminAccess = isAdmin,
            surveys = DemoSeedData.surveys,
            payoutOptions = DemoSeedData.payoutOptions,
            faqs = DemoSeedData.faqs,
            isLoading = true
        )
    )

    fun claimDailyCheckIn() {
        val s = uiState.value
        if (s.checkedInToday) {
            _toastEvent.tryEmit("Today's check-in is already claimed!")
            return
        }
        val nextStreak = (s.checkInStreak % 7) + 1
        val reward = DemoSeedData.checkInRewards[(nextStreak - 1).coerceIn(0, 6)]

        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Daily Streak Day $nextStreak",
                subtitle = "Cloud check-in bonus",
                pointsDelta = reward,
                txType = TransactionType.CHECKIN,
                extraProfileFields = mapOf(
                    "checkInStreak" to nextStreak.toLong(),
                    "checkedInToday" to true
                ),
                notificationTitle = "Day $nextStreak Check-In Claimed",
                notificationMessage = "You earned +$reward pts for checking in today."
            )
            res.onSuccess { _toastEvent.tryEmit("+$reward pts claimed for Day $nextStreak!") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
    }

    fun saveSurveyPartialProgress(surveyId: String, answeredCount: Int) {
        val next = surveyProgressFlow.value.toMutableMap()
        next[surveyId] = answeredCount
        surveyProgressFlow.value = next
    }

    fun completeSurvey(surveyId: String): Int {
        val s = uiState.value
        val survey = s.surveys.find { it.id == surveyId } ?: return 0
        if (surveyId in s.completedSurveyIds) {
            _toastEvent.tryEmit("Survey already completed!")
            return 0
        }
        val pts = survey.pointsReward
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = survey.title,
                subtitle = "Paid survey completed",
                pointsDelta = pts,
                txType = TransactionType.SURVEY,
                extraProfileFields = mapOf(
                    "completedSurveyIds" to FieldValue.arrayUnion(surveyId)
                )
            )
            res.onSuccess { _toastEvent.tryEmit("Survey complete! +$pts pts added.") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
        return pts
    }

    fun recordWheelSpin(pointsWon: Int) {
        localActionCounts.value = localActionCounts.value.copy(
            gamesPlayedToday = localActionCounts.value.gamesPlayedToday + 1
        )
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Spin the Gold Wheel",
                subtitle = "Arcade wheel payout",
                pointsDelta = pointsWon,
                txType = TransactionType.GAME,
                extraProfileFields = mapOf("wheelSpinsToday" to FieldValue.increment(1L))
            )
            res.onSuccess { _toastEvent.tryEmit("Wheel landed on +$pointsWon pts!") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
    }

    fun recordTapBlitzResult(coinsTapped: Int): Int {
        val pointsWon = (coinsTapped * 5).coerceIn(15, 150)
        val best = maxOf(uiState.value.blitzBestScore, coinsTapped)
        localActionCounts.value = localActionCounts.value.copy(
            gamesPlayedToday = localActionCounts.value.gamesPlayedToday + 1
        )
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Tap Blitz Challenge",
                subtitle = "Tapped $coinsTapped golden coins",
                pointsDelta = pointsWon,
                txType = TransactionType.GAME,
                extraProfileFields = mapOf("blitzBestScore" to best.toLong())
            )
            res.onSuccess { _toastEvent.tryEmit("Tap Blitz finished! +$pointsWon pts.") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
        return pointsWon
    }

    fun recordLuckyFlipWin(pairsMatched: Int): Int {
        val pointsWon = if (pairsMatched >= 3) 95 else 45
        localActionCounts.value = localActionCounts.value.copy(
            gamesPlayedToday = localActionCounts.value.gamesPlayedToday + 1
        )
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Lucky Flip Memory",
                subtitle = "Matched $pairsMatched pairs",
                pointsDelta = pointsWon,
                txType = TransactionType.GAME,
                extraProfileFields = mapOf("luckyWinsCount" to FieldValue.increment(1L))
            )
            res.onSuccess { _toastEvent.tryEmit("Lucky Flip complete! +$pointsWon pts.") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
        return pointsWon
    }

    fun claimDailyTask(taskId: String) {
        val task = uiState.value.dailyTasks.find { it.id == taskId } ?: return
        if (!task.isReadyToClaim) return
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Task Bonus: ${task.title}",
                subtitle = "Daily quest completed",
                pointsDelta = task.bonusPoints,
                txType = TransactionType.TASK,
                extraProfileFields = mapOf("claimedTaskIds" to FieldValue.arrayUnion(taskId))
            )
            res.onSuccess { _toastEvent.tryEmit("+${task.bonusPoints} pts task bonus claimed!") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
    }

    fun claimGameChallenge(challengeId: String) {
        val ch = uiState.value.gameChallenges.find { it.id == challengeId } ?: return
        if (!ch.isReady) return
        viewModelScope.launch {
            val res = repository.recordEarningsEvent(
                userId = currentUserId,
                title = "Challenge: ${ch.title}",
                subtitle = "Arcade milestone bonus",
                pointsDelta = ch.rewardPoints,
                txType = TransactionType.GAME,
                extraProfileFields = mapOf("claimedTaskIds" to FieldValue.arrayUnion(challengeId))
            )
            res.onSuccess { _toastEvent.tryEmit("Challenge bonus claimed: +${ch.rewardPoints} pts!") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
    }

    fun submitWithdrawal(
        method: WithdrawalMethod,
        destination: String,
        pointsCost: Int,
        amountLabel: String,
        onSubmitted: (WithdrawalRequestDoc) -> Unit
    ) {
        val s = uiState.value
        if (s.demoPoints < pointsCost) {
            _toastEvent.tryEmit("Need ${pointsCost - s.demoPoints} more pts!")
            return
        }
        viewModelScope.launch {
            val res = repository.submitWithdrawalRequest(
                userId = currentUserId,
                userEmail = s.userEmail,
                method = method,
                destination = destination,
                pointsCost = pointsCost,
                amountLabel = amountLabel
            )
            res.onSuccess { doc ->
                _toastEvent.tryEmit("${method.displayName} request submitted!")
                onSubmitted(doc)
            }.onFailure { err ->
                _toastEvent.tryEmit("Withdrawal failed: ${err.localizedMessage}")
            }
        }
    }

    fun addOrSimulateFriendReferral() {
        val s = uiState.value
        val sampleNames = listOf("Wanjiku N.", "Kevin Otieno", "Maya Lin", "Samir Patel", "Brian Kiprop", "Chloe Kim")
        val existing = s.referralFriends.map { it.friendName }.toSet()
        val picked = sampleNames.firstOrNull { it !in existing } ?: "Invited Member #${s.referralFriends.size + 1}"
        viewModelScope.launch {
            val res = repository.addReferralRecord(
                userId = currentUserId,
                friendName = picked,
                friendEarned = 100,
                commissionPercent = s.commissionPercent
            )
            res.onSuccess { bonus ->
                _toastEvent.tryEmit("$picked joined! +$bonus pts (${s.commissionPercent}% commission).")
            }.onFailure {
                _toastEvent.tryEmit("Error: ${it.localizedMessage}")
            }
        }
    }

    fun simulateFriendEarn(referral: ReferralRecordDoc) {
        val pct = uiState.value.commissionPercent
        viewModelScope.launch {
            val res = repository.simulateFriendEarning(
                userId = currentUserId,
                referralDocId = referral.id,
                friendName = referral.friendName,
                additionalEarned = 100,
                commissionPercent = pct
            )
            res.onSuccess { bonus ->
                _toastEvent.tryEmit("+$bonus pts ($pct% commission from ${referral.friendName})!")
            }.onFailure {
                _toastEvent.tryEmit("Error: ${it.localizedMessage}")
            }
        }
    }

    fun updateUserName(newName: String) {
        val clean = newName.trim().take(40)
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, mapOf("displayName" to clean))
                .onSuccess { _toastEvent.tryEmit("Display name updated!") }
        }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, mapOf("darkThemeEnabled" to enabled))
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, mapOf("hapticsEnabled" to enabled))
        }
    }

    fun markAllNotificationsRead() {
        val unreadIds = uiState.value.notifications.filter { !it.read }.map { it.id }
        viewModelScope.launch {
            repository.markAllNotificationsRead(currentUserId, unreadIds)
        }
    }

    // --- ADMIN ACTIONS ---

    fun adminSaveConfig(commissionPercent: Int, minWithdrawalPoints: Int, adsEnabled: Boolean) {
        viewModelScope.launch {
            repository.adminUpdateConfig(commissionPercent, minWithdrawalPoints, adsEnabled)
                .onSuccess { _toastEvent.tryEmit("Admin config updated (Commission: $commissionPercent%)") }
                .onFailure { _toastEvent.tryEmit("Admin update failed: ${it.localizedMessage}") }
        }
    }

    fun adminProcessWithdrawal(
        withdrawal: WithdrawalRequestDoc,
        newStatus: WithdrawalStatus,
        refCode: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.adminProcessWithdrawal(withdrawal, newStatus, refCode, note)
                .onSuccess { _toastEvent.tryEmit("Withdrawal marked ${newStatus.label}") }
                .onFailure { _toastEvent.tryEmit("Error: ${it.localizedMessage}") }
        }
    }

    fun adminCreateSurvey(
        title: String,
        category: String,
        description: String,
        durationMinutes: Int,
        pointsReward: Int,
        featured: Boolean
    ) {
        viewModelScope.launch {
            repository.adminCreateSurvey(title, category, description, durationMinutes, pointsReward, featured)
                .onSuccess { _toastEvent.tryEmit("New survey published to Firestore!") }
                .onFailure { _toastEvent.tryEmit("Failed to publish survey: ${it.localizedMessage}") }
        }
    }

    fun adminToggleSurveyActive(surveyId: String, active: Boolean) {
        viewModelScope.launch {
            repository.adminToggleSurveyActive(surveyId, active)
                .onSuccess { _toastEvent.tryEmit(if (active) "Survey activated" else "Survey paused") }
        }
    }
}

private data class LocalSessionCounts(
    val gamesPlayedToday: Int = 0
)
