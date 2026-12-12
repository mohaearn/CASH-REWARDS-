package com.example.data

import com.example.model.AchievementItem
import com.example.model.DailyTask
import com.example.model.GameChallenge
import com.example.model.HelpFaqItem
import com.example.model.PayoutOption
import com.example.model.QuestionType
import com.example.model.Survey
import com.example.model.SurveyQuestion
import com.example.model.WithdrawalMethod

object DemoSeedData {

    val checkInRewards = listOf(25, 40, 55, 75, 100, 125, 200)

    val surveys: List<Survey> = listOf(
        Survey(
            id = "srv_mobile_habits",
            title = "2026 Mobile App Habits",
            category = "Tech",
            description = "Share quick feedback on how you discover and organize daily mobile utilities.",
            durationMinutes = 2,
            pointsReward = 140,
            isFeatured = true,
            questions = listOf(
                SurveyQuestion(
                    id = "q1",
                    prompt = "Which app category do you open most often each morning?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Messaging & Social", "News & Podcasts", "Productivity & Notes", "Gaming & Entertainment")
                ),
                SurveyQuestion(
                    id = "q2",
                    prompt = "How satisfied are you with dark mode design in modern Android apps?",
                    type = QuestionType.RatingScale
                ),
                SurveyQuestion(
                    id = "q3",
                    prompt = "Which UI features matter most to you? (Select all that apply)",
                    type = QuestionType.MultiSelect,
                    options = listOf("Smooth Animations", "Clear Typography", "Offline Support", "Low Battery Usage")
                ),
                SurveyQuestion(
                    id = "q4",
                    prompt = "How frequently do you try newly launched mobile apps?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Every week", "A few times a month", "Rarely", "Only when recommended")
                )
            )
        ),
        Survey(
            id = "srv_gaming_style",
            title = "Casual Mobile Gaming Pulse",
            category = "Gaming",
            description = "Tell us what makes quick arcade challenges fun during short breaks.",
            durationMinutes = 3,
            pointsReward = 180,
            isFeatured = true,
            questions = listOf(
                SurveyQuestion(
                    id = "g1",
                    prompt = "What session length feels ideal for a mobile mini-game?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Under 30 seconds", "1–3 minutes", "5–10 minutes", "15+ minutes")
                ),
                SurveyQuestion(
                    id = "g2",
                    prompt = "Which mini-game mechanics do you enjoy most?",
                    type = QuestionType.MultiSelect,
                    options = listOf("Prize Wheels", "Tap Reflex Challenges", "Card Memory Match", "Daily Streaks")
                ),
                SurveyQuestion(
                    id = "g3",
                    prompt = "Rate how motivating achievement badges feel when playing.",
                    type = QuestionType.RatingScale
                )
            )
        ),
        Survey(
            id = "srv_fintech_east_africa",
            title = "Mobile Payments & Wallet Study",
            category = "Tech",
            description = "Help improve mobile money and international digital wallet experiences.",
            durationMinutes = 2,
            pointsReward = 160,
            isFeatured = true,
            questions = listOf(
                SurveyQuestion(
                    id = "f1",
                    prompt = "Which payout option do you prefer when redeeming digital rewards?",
                    type = QuestionType.SingleChoice,
                    options = listOf("M-PESA Mobile Money", "PayPal", "Amazon Gift Card", "Visa Prepaid Card")
                ),
                SurveyQuestion(
                    id = "f2",
                    prompt = "Rate the importance of instant withdrawal status tracking.",
                    type = QuestionType.RatingScale
                )
            )
        ),
        Survey(
            id = "srv_coffee_lifestyle",
            title = "Morning Routine & Café Poll",
            category = "Lifestyle",
            description = "A rapid 3-question lifestyle pulse on coffee, tea, and workspace habits.",
            durationMinutes = 1,
            pointsReward = 90,
            isFeatured = false,
            questions = listOf(
                SurveyQuestion(
                    id = "c1",
                    prompt = "What is your go-to focus drink?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Iced Latte", "Espresso / Americano", "Matcha or Herbal Tea", "Sparkling Water")
                ),
                SurveyQuestion(
                    id = "c2",
                    prompt = "Rate your average daily energy level before noon.",
                    type = QuestionType.RatingScale
                ),
                SurveyQuestion(
                    id = "c3",
                    prompt = "Where do you get your best creative work done?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Home desk", "Neighborhood café", "Co-working studio", "On the move")
                )
            )
        ),
        Survey(
            id = "srv_streaming_poll",
            title = "Digital Media Quick Poll",
            category = "Quick Polls",
            description = "Two instant taps on audio, video, and weekend entertainment preferences.",
            durationMinutes = 1,
            pointsReward = 75,
            isFeatured = false,
            questions = listOf(
                SurveyQuestion(
                    id = "m1",
                    prompt = "What do you stream most during commutes?",
                    type = QuestionType.SingleChoice,
                    options = listOf("Music playlists", "Tech & comedy podcasts", "Audiobooks", "Short-form clips")
                ),
                SurveyQuestion(
                    id = "m2",
                    prompt = "Which reward perks interest you most?",
                    type = QuestionType.MultiSelect,
                    options = listOf("M-PESA Payout", "PayPal Cashout", "Amazon Gift Card", "Visa Card")
                )
            )
        )
    )

    val dailyTasks: List<DailyTask> = listOf(
        DailyTask(
            id = "task_checkin",
            title = "Claim Daily Check-In",
            subtitle = "Keep your 7-day streak alive",
            targetCount = 1,
            currentCount = 0,
            bonusPoints = 30,
            isClaimed = false,
            iconKey = "calendar"
        ),
        DailyTask(
            id = "task_survey",
            title = "Complete 1 Paid Survey",
            subtitle = "Answer all questions in any survey task",
            targetCount = 1,
            currentCount = 0,
            bonusPoints = 60,
            isClaimed = false,
            iconKey = "survey"
        ),
        DailyTask(
            id = "task_game",
            title = "Play 2 Arcade Rounds",
            subtitle = "Spin the wheel, Tap Blitz, or Lucky Flip",
            targetCount = 2,
            currentCount = 0,
            bonusPoints = 50,
            isClaimed = false,
            iconKey = "game"
        ),
        DailyTask(
            id = "task_referral",
            title = "Grow Referral Squad",
            subtitle = "Track or simulate a referral commission",
            targetCount = 1,
            currentCount = 0,
            bonusPoints = 40,
            isClaimed = false,
            iconKey = "referral"
        )
    )

    val payoutOptions: List<PayoutOption> = listOf(
        PayoutOption(
            id = "po_mpesa_250",
            method = WithdrawalMethod.MPESA_KENYA,
            title = "M-PESA Kenya Express",
            pointsCost = 250,
            amountLabel = "KES 250 ($2.00)",
            accentColorHex = 0xFF16A34A,
            description = "Submit an M-PESA Kenya withdrawal request to your Safaricom number for admin processing."
        ),
        PayoutOption(
            id = "po_mpesa_500",
            method = WithdrawalMethod.MPESA_KENYA,
            title = "M-PESA Kenya Standard",
            pointsCost = 500,
            amountLabel = "KES 650 ($5.00)",
            accentColorHex = 0xFF15803D,
            description = "Popular Kenya mobile money payout tier reviewed and approved by the Moha Rewards admin."
        ),
        PayoutOption(
            id = "po_paypal_5",
            method = WithdrawalMethod.PAYPAL,
            title = "PayPal Cash Transfer",
            pointsCost = 500,
            amountLabel = "$5.00 USD",
            accentColorHex = 0xFF2563EB,
            description = "Request a PayPal payout to your PayPal email address. Processed after admin verification."
        ),
        PayoutOption(
            id = "po_paypal_10",
            method = WithdrawalMethod.PAYPAL,
            title = "PayPal Pro Payout",
            pointsCost = 1000,
            amountLabel = "$10.00 USD",
            accentColorHex = 0xFF1D4ED8,
            description = "High-value PayPal payout request tracked in real time from Pending to Approved."
        ),
        PayoutOption(
            id = "po_amazon_5",
            method = WithdrawalMethod.AMAZON_GIFT_CARD,
            title = "Amazon Gift Card",
            pointsCost = 500,
            amountLabel = "$5.00 Amazon",
            accentColorHex = 0xFFD97706,
            description = "Redeem points for an Amazon digital gift card request delivered upon admin approval."
        ),
        PayoutOption(
            id = "po_amazon_15",
            method = WithdrawalMethod.AMAZON_GIFT_CARD,
            title = "Amazon Gift Card Plus",
            pointsCost = 1400,
            amountLabel = "$15.00 Amazon",
            accentColorHex = 0xFFB45309,
            description = "Bonus-tier Amazon digital gift card request saved in your Withdrawals tab."
        ),
        PayoutOption(
            id = "po_visa_10",
            method = WithdrawalMethod.VISA_GIFT_CARD,
            title = "Visa Prepaid Card",
            pointsCost = 1000,
            amountLabel = "$10.00 Visa",
            accentColorHex = 0xFF7C3AED,
            description = "Request a digital Visa Prepaid reward card. Admin issues the reference/voucher upon approval."
        ),
        PayoutOption(
            id = "po_visa_25",
            method = WithdrawalMethod.VISA_GIFT_CARD,
            title = "Visa Gold Prepaid Card",
            pointsCost = 2400,
            amountLabel = "$25.00 Visa",
            accentColorHex = 0xFF6D28D9,
            description = "Premium Visa Prepaid digital card tier for dedicated earners."
        )
    )

    val initialGameChallenges: List<GameChallenge> = listOf(
        GameChallenge(
            id = "ch_wheel",
            gameId = "wheel",
            title = "Golden Wheel Regular",
            subtitle = "Spin the Gold Wheel 3 times",
            currentProgress = 0,
            targetProgress = 3,
            rewardPoints = 75,
            isClaimed = false
        ),
        GameChallenge(
            id = "ch_blitz",
            gameId = "blitz",
            title = "Lightning Fingers",
            subtitle = "Score 15+ coins in one Tap Blitz round",
            currentProgress = 0,
            targetProgress = 15,
            rewardPoints = 100,
            isClaimed = false
        ),
        GameChallenge(
            id = "ch_flip",
            gameId = "flip",
            title = "Lucky Pair Master",
            subtitle = "Win 2 Lucky Flip card matches",
            currentProgress = 0,
            targetProgress = 2,
            rewardPoints = 90,
            isClaimed = false
        )
    )

    val initialAchievements: List<AchievementItem> = listOf(
        AchievementItem(
            id = "ach_streak",
            title = "Streak Starter",
            description = "Reach a 5-day check-in streak",
            currentProgress = 0,
            targetProgress = 5,
            rewardPoints = 100,
            iconKey = "flame"
        ),
        AchievementItem(
            id = "ach_survey",
            title = "Voice of Insight",
            description = "Complete 3 survey tasks",
            currentProgress = 0,
            targetProgress = 3,
            rewardPoints = 150,
            iconKey = "poll"
        ),
        AchievementItem(
            id = "ach_gamer",
            title = "Arcade Champion",
            description = "Play 5 mini-game sessions",
            currentProgress = 0,
            targetProgress = 5,
            rewardPoints = 120,
            iconKey = "trophy"
        ),
        AchievementItem(
            id = "ach_redeem",
            title = "Smart Collector",
            description = "Submit 2 withdrawal or gift card requests",
            currentProgress = 0,
            targetProgress = 2,
            rewardPoints = 80,
            iconKey = "gift"
        ),
        AchievementItem(
            id = "ach_referral",
            title = "Squad Builder",
            description = "Refer 3 friends",
            currentProgress = 0,
            targetProgress = 3,
            rewardPoints = 200,
            iconKey = "group"
        )
    )

    val faqs: List<HelpFaqItem> = listOf(
        HelpFaqItem(
            id = "faq_1",
            question = "How do M-PESA Kenya, PayPal, Amazon, and Visa payouts work?",
            answer = "When you submit a withdrawal or gift card request in the Wallet tab, your points are reserved and a PENDING request is stored in Cloud Firestore. An authorized Admin reviews and approves or rejects the request in the Admin Dashboard."
        ),
        HelpFaqItem(
            id = "faq_2",
            question = "How does the configurable referral commission work?",
            answer = "By default, referral commission is set to 10%. The app Admin can adjust the commission rate (1%–50%) in the Admin Dashboard, and all referral bonuses calculate dynamically using that rate."
        ),
        HelpFaqItem(
            id = "faq_3",
            question = "Are Google AdMob ads active right now?",
            answer = "No. Ad placement areas (Banner, Interstitial, and Rewarded slots) are cleanly built into the architecture for future Google AdMob integration, and advertisements are disabled by default."
        ),
        HelpFaqItem(
            id = "faq_4",
            question = "How is my account secured?",
            answer = "Accounts use Google Sign-In via Jetpack Credential Manager and zero-trust Cloud Firestore Security Rules so only you (and verified admins for payout review) can access your records."
        )
    )
}
