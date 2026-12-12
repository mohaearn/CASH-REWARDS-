package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class NavTab(val label: String) {
    Home("Home"),
    Surveys("Surveys"),
    Games("Games"),
    Rewards("Wallet"),
    Profile("Profile")
}

enum class QuestionType {
    SingleChoice,
    RatingScale,
    MultiSelect
}

data class SurveyQuestion(
    val id: String,
    val prompt: String,
    val type: QuestionType,
    val options: List<String> = emptyList()
)

data class Survey(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val durationMinutes: Int,
    val pointsReward: Int,
    val questions: List<SurveyQuestion>,
    val isFeatured: Boolean = false
)

data class DailyTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
    val currentCount: Int,
    val bonusPoints: Int,
    val isClaimed: Boolean,
    val iconKey: String
) {
    val isReadyToClaim: Boolean get() = currentCount >= targetCount && !isClaimed
    val progressFraction: Float get() = (currentCount.toFloat() / targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
}

enum class WithdrawalMethod(
    val code: String,
    val displayName: String,
    val inputLabel: String,
    val inputHint: String,
    val isGiftCard: Boolean
) {
    MPESA_KENYA("MPESA_KENYA", "M-PESA Kenya", "Safaricom M-PESA Phone", "+2547XXXXXXXX", false),
    PAYPAL("PAYPAL", "PayPal", "PayPal Email Address", "you@example.com", false),
    AMAZON_GIFT_CARD("AMAZON_GIFT_CARD", "Amazon Gift Card", "Delivery Email", "you@example.com", true),
    VISA_GIFT_CARD("VISA_GIFT_CARD", "Visa Prepaid Card", "Delivery Email", "you@example.com", true);

    companion object {
        fun fromCode(raw: String): WithdrawalMethod =
            entries.firstOrNull { it.code == raw } ?: MPESA_KENYA
    }
}

enum class WithdrawalStatus(val label: String) {
    PENDING("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromCode(raw: String): WithdrawalStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

data class PayoutOption(
    val id: String,
    val method: WithdrawalMethod,
    val title: String,
    val pointsCost: Int,
    val amountLabel: String,
    val accentColorHex: Long,
    val description: String
)

enum class TransactionType {
    SURVEY,
    GAME,
    CHECKIN,
    TASK,
    REFERRAL,
    WITHDRAWAL;

    companion object {
        fun fromCode(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: GAME
    }
}

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val rewardPoints: Int,
    val iconKey: String
) {
    val isUnlocked: Boolean get() = currentProgress >= targetProgress
    val progressFraction: Float get() = (currentProgress.toFloat() / targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class GameChallenge(
    val id: String,
    val gameId: String,
    val title: String,
    val subtitle: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val rewardPoints: Int,
    val isClaimed: Boolean
) {
    val isReady: Boolean get() = currentProgress >= targetProgress && !isClaimed
}

data class HelpFaqItem(
    val id: String,
    val question: String,
    val answer: String
)

// --- FIRESTORE DATA CLASSES (No `is`-prefixed Booleans, @Keep + @IgnoreExtraProperties + @DocumentId + defaults) ---

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
    @DocumentId val id: String = "",
    val referralCommissionPercent: Long = 10L,
    val minWithdrawalPoints: Long = 250L,
    val adsEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SurveyTaskDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Tech",
    val description: String = "",
    val durationMinutes: Long = 2L,
    val pointsReward: Long = 100L,
    val active: Boolean = true,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val memberTier: String = "Gold Explorer",
    val pointsBalance: Long = 0L,
    val totalEarned: Long = 0L,
    val totalRedeemed: Long = 0L,
    val checkInStreak: Long = 0L,
    val checkedInToday: Boolean = false,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralBonusEarned: Long = 0L,
    val completedSurveyIds: List<String> = emptyList(),
    val claimedTaskIds: List<String> = emptyList(),
    val wheelSpinsToday: Long = 0L,
    val blitzBestScore: Long = 0L,
    val luckyWinsCount: Long = 0L,
    val darkThemeEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransactionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val pointsDelta: Long = 0L,
    val txType: String = TransactionType.GAME.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecordDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendName: String = "",
    val joinedLabel: String = "",
    val friendEarned: Long = 0L,
    val commissionPercent: Long = 10L,
    val commissionEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "General",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequestDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val method: String = WithdrawalMethod.MPESA_KENYA.code,
    val destination: String = "",
    val pointsSpent: Long = 0L,
    val amountLabel: String = "",
    val status: String = WithdrawalStatus.PENDING.name,
    val voucherOrRefCode: String = "",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CashRewardsUiState(
    val userId: String = "",
    val userName: String = "Member",
    val userEmail: String = "",
    val adminAccess: Boolean = false,
    val memberTier: String = "Gold Explorer",
    val demoPoints: Int = 0,
    val totalDemoEarned: Int = 0,
    val totalDemoRedeemed: Int = 0,
    val checkInStreak: Int = 0,
    val checkedInToday: Boolean = false,
    val referralCode: String = "",
    val commissionPercent: Int = 10,
    val minWithdrawalPoints: Int = 250,
    val adsEnabled: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val surveys: List<Survey> = emptyList(),
    val adminSurveyDocs: List<SurveyTaskDoc> = emptyList(),
    val completedSurveyIds: Set<String> = emptySet(),
    val surveyProgressMap: Map<String, Int> = emptyMap(),
    val dailyTasks: List<DailyTask> = emptyList(),
    val payoutOptions: List<PayoutOption> = emptyList(),
    val withdrawals: List<WithdrawalRequestDoc> = emptyList(),
    val adminWithdrawals: List<WithdrawalRequestDoc> = emptyList(),
    val adminUsersCount: Int = 0,
    val transactions: List<WalletTransactionDoc> = emptyList(),
    val referralFriends: List<ReferralRecordDoc> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val gameChallenges: List<GameChallenge> = emptyList(),
    val notifications: List<NotificationDoc> = emptyList(),
    val faqs: List<HelpFaqItem> = emptyList(),
    val wheelSpinsToday: Int = 0,
    val blitzBestScore: Int = 0,
    val luckyMatchesCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val unreadNotificationsCount: Int get() = notifications.count { !it.read }
    val totalReferralBonusEarned: Int get() = referralFriends.sumOf { it.commissionEarned.toInt() }
    val memberLevel: Int get() = (totalDemoEarned / 500) + 1
    val levelProgress: Float get() = ((totalDemoEarned % 500) / 500f).coerceIn(0f, 1f)
    val pointsToNextLevel: Int get() = 500 - (totalDemoEarned % 500)
}
