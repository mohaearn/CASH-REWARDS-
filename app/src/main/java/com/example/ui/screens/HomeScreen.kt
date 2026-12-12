package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdBannerPlacementSlot
import com.example.ads.AdPlacementSlot
import com.example.data.DemoSeedData
import com.example.model.CashRewardsUiState
import com.example.model.DailyTask
import com.example.model.NavTab
import com.example.model.PayoutOption
import com.example.model.WithdrawalMethod
import com.example.ui.components.AnimatedPointsPill
import com.example.ui.components.PrototypeBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimulatedChip
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDarkest
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessEmerald

@Composable
fun HomeScreen(
    state: CashRewardsUiState,
    onNavigateTab: (NavTab) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenReferralHub: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onClaimCheckIn: () -> Unit,
    onClaimTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedBalance by animateIntAsState(
        targetValue = state.demoPoints,
        animationSpec = tween(600),
        label = "hero_balance"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header: Avatar, Greeting, Notification Bell, Points Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateTab(NavTab.Profile) }
                        .padding(end = 8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_member_1797106100255),
                        contentDescription = "Member avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(RoyalPurple)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Hi, ${state.userName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = RewardGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${state.memberTier} • Lv.${state.memberLevel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Open notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        if (state.unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(RewardGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = state.unreadNotificationsCount.coerceAtMost(9).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    AnimatedPointsPill(
                        points = state.demoPoints,
                        onClick = { onNavigateTab(NavTab.Rewards) },
                        modifier = Modifier.testTag("home_points_pill")
                    )
                }
            }
        }

        // Hero Points Balance Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, RewardGold.copy(alpha = 0.35f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_rewards_1797106098977),
                        contentDescription = "Cash Rewards Hero Art",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        RoyalPurpleDarkest.copy(alpha = 0.95f),
                                        RoyalPurpleDeep.copy(alpha = 0.84f),
                                        ObsidianBg.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        PrototypeBadgePill(text = "MOHA REWARDS • CLOUD SYNCED")
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Rewards Points Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispWhite.copy(alpha = 0.82f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$animatedBalance",
                                style = MaterialTheme.typography.displayLarge,
                                color = RewardGold
                            )
                            Text(
                                text = "Pts",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Text(
                            text = "Total earned: ${state.totalDemoEarned} pts • Min payout: ${state.minWithdrawalPoints} pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigateTab(NavTab.Surveys) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RewardGold,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_earn_surveys_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Poll,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Earn Pts", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onNavigateTab(NavTab.Rewards) },
                                border = BorderStroke(1.2.dp, CrispWhite.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_redeem_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Wallet", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Admin Shortcut Banner (only shown to verified Admin account)
        if (state.adminAccess) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAdminDashboard)
                        .testTag("home_admin_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = RewardGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, RewardGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RewardGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Admin Dashboard",
                                tint = ObsidianBg
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Console",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${state.adminWithdrawals.count { it.status == "PENDING" }} pending payouts • ${state.adminUsersCount} users • AdMob ${if (state.adsEnabled) "ON" else "OFF"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Admin Dashboard",
                            tint = RewardGold
                        )
                    }
                }
            }
        }

        // Daily Check-In 7-Day Streak Card
        item {
            DailyCheckInCard(
                streak = state.checkInStreak,
                checkedInToday = state.checkedInToday,
                onClaim = onClaimCheckIn
            )
        }

        // Quick Referral Highlight Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenReferralHub)
                    .testTag("home_referral_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(RoyalPurple, RoyalPurpleDeep))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GroupAdd,
                            contentDescription = "Referral Hub",
                            tint = RewardGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${state.commissionPercent}% Referral Commission",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            SimulatedChip(label = "ACTIVE")
                        }
                        Text(
                            text = "Code: ${state.referralCode} • Earned +${state.totalReferralBonusEarned} pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Referral Hub",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Daily Tasks Section
        item {
            SectionHeader(
                title = stringResource(R.string.daily_tasks_title),
                actionLabel = "${state.dailyTasks.count { it.isClaimed }}/${state.dailyTasks.size} Done"
            )
        }

        items(state.dailyTasks, key = { it.id }) { task ->
            DailyTaskCard(
                task = task,
                onClaim = { onClaimTask(task.id) },
                onActionNavigate = {
                    when (task.iconKey) {
                        "calendar" -> onClaimCheckIn()
                        "survey" -> onNavigateTab(NavTab.Surveys)
                        "game" -> onNavigateTab(NavTab.Games)
                        "referral" -> onOpenReferralHub()
                    }
                }
            )
        }

        // Available Payout Options Preview Carousel (M-PESA Kenya, PayPal, Amazon, Visa)
        item {
            SectionHeader(
                title = "M-PESA, PayPal & Gift Cards",
                actionLabel = "See All",
                onActionClick = { onNavigateTab(NavTab.Rewards) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val featuredOptions = listOfNotNull(
                    state.payoutOptions.firstOrNull { it.method == WithdrawalMethod.MPESA_KENYA },
                    state.payoutOptions.firstOrNull { it.method == WithdrawalMethod.PAYPAL },
                    state.payoutOptions.firstOrNull { it.method == WithdrawalMethod.AMAZON_GIFT_CARD },
                    state.payoutOptions.firstOrNull { it.method == WithdrawalMethod.VISA_GIFT_CARD }
                )
                items(featuredOptions, key = { it.id }) { option ->
                    FeaturedPayoutPreviewCard(
                        option = option,
                        userPoints = state.demoPoints,
                        onClick = { onNavigateTab(NavTab.Rewards) }
                    )
                }
            }
        }

        // Reserved Future Google AdMob Banner Slot (inactive while state.adsEnabled == false)
        item {
            AdBannerPlacementSlot(
                slot = AdPlacementSlot.HOME_BOTTOM_BANNER,
                adsEnabled = state.adsEnabled
            )
        }
    }
}

@Composable
private fun DailyCheckInCard(
    streak: Int,
    checkedInToday: Boolean,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = RewardGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.daily_check_in),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Current Streak: $streak / 7 Days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onClaim,
                    enabled = !checkedInToday,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (checkedInToday) SuccessEmerald else RewardGold,
                        contentColor = ObsidianBg,
                        disabledContainerColor = SuccessEmerald.copy(alpha = 0.2f),
                        disabledContentColor = SuccessEmerald
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("daily_checkin_button")
                ) {
                    Text(
                        text = if (checkedInToday) "Claimed ✓" else "Claim +${DemoSeedData.checkInRewards[(streak % 7)]}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DemoSeedData.checkInRewards.forEachIndexed { index, pts ->
                    val dayNum = index + 1
                    val isClaimed = dayNum <= streak
                    val isNext = !checkedInToday && dayNum == (streak % 7) + 1
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isNext -> RewardGold.copy(alpha = 0.18f)
                            isClaimed -> RoyalPurple.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = when {
                            isNext -> BorderStroke(1.5.dp, RewardGold)
                            isClaimed -> BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.55f))
                            else -> null
                        }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "D$dayNum",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isClaimed) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Day $dayNum claimed",
                                    tint = SuccessEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = "+$pts",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isNext) RewardGold else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTaskCard(
    task: DailyTask,
    onClaim: () -> Unit,
    onActionNavigate: () -> Unit
) {
    val icon = when (task.iconKey) {
        "calendar" -> Icons.Rounded.CalendarToday
        "survey" -> Icons.Rounded.Poll
        "game" -> Icons.Rounded.SportsEsports
        else -> Icons.Rounded.GroupAdd
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isReadyToClaim) RewardGold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalPurple.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RewardGold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = task.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { task.progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (task.isClaimed) SuccessEmerald else RewardGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "${task.currentCount}/${task.targetCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            when {
                task.isClaimed -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SuccessEmerald.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                task.isReadyToClaim -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RewardGold,
                            contentColor = ObsidianBg
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("claim_task_${task.id}")
                    ) {
                        Text("+${task.bonusPoints}", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    OutlinedButton(
                        onClick = onActionNavigate,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("+${task.bonusPoints} pts")
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPayoutPreviewCard(
    option: PayoutOption,
    userPoints: Int,
    onClick: () -> Unit
) {
    val accent = Color(option.accentColorHex)
    val canRedeem = userPoints >= option.pointsCost
    val icon = when (option.method) {
        WithdrawalMethod.MPESA_KENYA -> Icons.Rounded.PhoneAndroid
        WithdrawalMethod.PAYPAL -> Icons.Rounded.AccountBalanceWallet
        WithdrawalMethod.AMAZON_GIFT_CARD -> Icons.Rounded.CardGiftcard
        WithdrawalMethod.VISA_GIFT_CARD -> Icons.Rounded.CreditCard
    }

    Surface(
        modifier = Modifier
            .width(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                SimulatedChip(label = if (option.method.isGiftCard) "CARD" else "PAYOUT")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = option.method.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = option.amountLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stars,
                    contentDescription = null,
                    tint = if (canRedeem) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${option.pointsCost} Pts",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (canRedeem) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
