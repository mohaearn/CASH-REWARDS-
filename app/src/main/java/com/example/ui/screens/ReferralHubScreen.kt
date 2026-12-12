package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CashRewardsUiState
import com.example.model.ReferralRecordDoc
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
fun ReferralHubScreen(
    state: CashRewardsUiState,
    onSimulateNewFriend: () -> Unit,
    onSimulateFriendEarn: (ReferralRecordDoc) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val pct = state.commissionPercent
    val inviteLink = "https://moharewards.app/invite/${state.referralCode}"

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.referral_hub_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Referral Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, RewardGold.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(RoyalPurpleDarkest, RoyalPurpleDeep, RoyalPurple)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            PrototypeBadgePill(text = "CONFIGURABLE $pct% REFERRAL COMMISSION")
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Earn $pct% Commission",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Share your unique referral code. Every 100 Pts earned by a referred friend credits +$pct Pts ($pct%) directly to your wallet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispWhite.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = ObsidianBg.copy(alpha = 0.45f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${state.referralFriends.size}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = RewardGold
                                        )
                                        Text(
                                            text = "Referred Friends",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = ObsidianBg.copy(alpha = 0.45f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "+${state.totalReferralBonusEarned} pts",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SuccessEmerald
                                        )
                                        Text(
                                            text = "$pct% Bonus Earned",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Code & Invite Link Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Your Unique Referral Code",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, RewardGold.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.referralCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RewardGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(state.referralCode))
                                        onShowMessage("Copied code ${state.referralCode}")
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_referral_code_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy referral code",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Invite Link: $inviteLink",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(inviteLink))
                                    onShowMessage("Copied invite link!")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Link")
                            }
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Join Cash Rewards (Moha Rewards) with my referral code ${state.referralCode}: $inviteLink"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Invite"))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RewardGold,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Interactive Referral Activity Recorder
            item {
                Button(
                    onClick = onSimulateNewFriend,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPurple,
                        contentColor = CrispWhite
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("simulate_invite_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = RewardGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Referred Member (+$pct Pts Commission)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                SectionHeader(title = "Referral Squad")
            }

            items(state.referralFriends, key = { it.id }) { friend ->
                ReferralFriendCard(
                    friend = friend,
                    currentCommissionPct = pct,
                    onSimulateEarn = { onSimulateFriendEarn(friend) }
                )
            }
        }
    }
}

@Composable
private fun ReferralFriendCard(
    friend: ReferralRecordDoc,
    currentCommissionPct: Int,
    onSimulateEarn: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(RoyalPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GroupAdd,
                        contentDescription = null,
                        tint = RewardGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = friend.friendName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SimulatedChip(label = "${friend.commissionPercent}%")
                    }
                    Text(
                        text = "${friend.joinedLabel.ifBlank { "Member" }} • Earned ${friend.friendEarned} pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "+${friend.commissionEarned} pts",
                    style = MaterialTheme.typography.titleSmall,
                    color = SuccessEmerald,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSimulateEarn,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("simulate_friend_earn_${friend.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = RewardGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Record +100 Pts Activity (You get +$currentCommissionPct Pts)")
            }
        }
    }
}
