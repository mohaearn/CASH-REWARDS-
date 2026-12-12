package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdPlacementSlot
import com.example.ads.AdService
import com.example.ads.DisabledAdService
import com.example.model.CashRewardsUiState
import com.example.model.GameChallenge
import com.example.ui.components.PrototypeBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.VisualArtBanner
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RewardGoldDeep
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDarkest
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class ActiveMiniGame {
    Wheel,
    Blitz,
    LuckyFlip
}

@Composable
fun GamesScreen(
    state: CashRewardsUiState,
    onWheelReward: (Int) -> Unit,
    onBlitzFinished: (Int) -> Int,
    onLuckyFlipWon: (Int) -> Int,
    onClaimChallenge: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    adService: AdService = remember { DisabledAdService() },
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<ActiveMiniGame?>(null) }

    when (activeGame) {
        ActiveMiniGame.Wheel -> {
            SpinWheelArena(
                onRewardWon = onWheelReward,
                onBack = { activeGame = null }
            )
            return
        }
        ActiveMiniGame.Blitz -> {
            TapBlitzArena(
                bestScore = state.blitzBestScore,
                onGameFinished = onBlitzFinished,
                onBack = { activeGame = null }
            )
            return
        }
        ActiveMiniGame.LuckyFlip -> {
            LuckyFlipArena(
                onGameWon = onLuckyFlipWon,
                onBack = { activeGame = null }
            )
            return
        }
        null -> Unit
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VisualArtBanner(
                imageRes = R.drawable.img_games_arcade_1797106099524,
                badgeText = "DEMO ARCADE",
                title = stringResource(R.string.games_title),
                subtitle = "Play interactive mini-games to earn virtual Demo Points"
            )
        }

        // Quick Arcade Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeStatChip(
                    label = "Wheel Spins",
                    value = "${state.wheelSpinsToday}",
                    modifier = Modifier.weight(1f)
                )
                ArcadeStatChip(
                    label = "Blitz Best",
                    value = "${state.blitzBestScore} taps",
                    modifier = Modifier.weight(1f)
                )
                ArcadeStatChip(
                    label = "Lucky Wins",
                    value = "${state.luckyMatchesCount}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(title = "Playable Mini-Games")
        }

        item {
            GameLauncherCard(
                title = "Spin the Gold Wheel",
                subtitle = "Spin the purple & gold prize wheel for up to +150 Demo Pts!",
                rewardRange = "15–150 Demo Pts",
                icon = Icons.Rounded.Casino,
                accentColor = RewardGold,
                buttonTestTag = "play_wheel_button",
                onPlay = { activeGame = ActiveMiniGame.Wheel }
            )
        }

        item {
            GameLauncherCard(
                title = "Tap Blitz Challenge",
                subtitle = "10-second coin reflex sprint. Tap as many coins as you can!",
                rewardRange = "Up to 150 Demo Pts",
                icon = Icons.Rounded.Bolt,
                accentColor = RoyalPurple,
                buttonTestTag = "play_blitz_button",
                onPlay = { activeGame = ActiveMiniGame.Blitz }
            )
        }

        item {
            GameLauncherCard(
                title = "Lucky Flip Memory",
                subtitle = "Match all 3 golden symbol pairs to unlock a bonus payout.",
                rewardRange = "+95 Demo Pts",
                icon = Icons.Rounded.GridView,
                accentColor = SuccessEmerald,
                buttonTestTag = "play_flip_button",
                onPlay = { activeGame = ActiveMiniGame.LuckyFlip }
            )
        }

        item {
            SectionHeader(title = "Arcade Challenges")
        }

        items(state.gameChallenges, key = { it.id }) { challenge ->
            GameChallengeCard(
                challenge = challenge,
                onClaim = { onClaimChallenge(challenge.id) }
            )
        }

        // Future Google AdMob Rewarded Video Hook (Disabled by default)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rewarded Ad Boost Slot",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.adsEnabled)
                                "Watch a short video ad for +25 bonus pts."
                            else
                                "Future Google AdMob Rewarded hook ready (currently inactive).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            adService.showRewardedAd(
                                slot = AdPlacementSlot.ARCADE_REWARDED_BOOST,
                                onRewardEarned = { pts -> onWheelReward(pts) },
                                onNotActive = {
                                    onShowMessage("AdMob ads are currently inactive. Rewarded ad slot is ready for future integration.")
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalPurple,
                            contentColor = CrispWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("rewarded_ad_slot_button")
                    ) {
                        Text(if (state.adsEnabled) "Watch" else "Slot Ready")
                    }
                }
            }
        }
    }
}

@Composable
private fun ArcadeStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = RewardGold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GameLauncherCard(
    title: String,
    subtitle: String,
    rewardRange: String,
    icon: ImageVector,
    accentColor: Color,
    buttonTestTag: String,
    onPlay: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rewardRange,
                    style = MaterialTheme.typography.labelMedium,
                    color = RewardGold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RewardGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(buttonTestTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Play", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GameChallengeCard(
    challenge: GameChallenge,
    onClaim: () -> Unit
) {
    val progress = (challenge.currentProgress.toFloat() / challenge.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (challenge.isReady) RewardGold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = if (challenge.isClaimed) SuccessEmerald else RewardGold,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = challenge.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (challenge.isClaimed) SuccessEmerald else RoyalPurple,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "${challenge.currentProgress}/${challenge.targetProgress}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            when {
                challenge.isClaimed -> {
                    Text(
                        text = "Claimed",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessEmerald
                    )
                }
                challenge.isReady -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RewardGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("+${challenge.rewardPoints}", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Text(
                        text = "+${challenge.rewardPoints} pts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SpinWheelArena(
    onRewardWon: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val wheelPrizes = remember { listOf(15, 50, 25, 100, 30, 150, 20, 75) }
    val rotationAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWin by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArenaHeader(title = "Spin the Gold Wheel", onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))
        PrototypeBadgePill(text = "DEMO WHEEL • VIRTUAL POINTS")
        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 14.dp)
            ) {
                val sliceAngle = 360f / wheelPrizes.size
                val diameter = size.minDimension
                val radius = diameter / 2f
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

                rotate(degrees = rotationAnim.value, pivot = center) {
                    wheelPrizes.forEachIndexed { index, pts ->
                        val startAngle = -90f - (sliceAngle / 2f) + (index * sliceAngle)
                        val isGoldSlice = index % 2 == 1
                        drawArc(
                            color = if (isGoldSlice) RewardGold else RoyalPurpleDeep,
                            startAngle = startAngle,
                            sweepAngle = sliceAngle,
                            useCenter = true,
                            topLeft = topLeft,
                            size = Size(diameter, diameter)
                        )
                        drawArc(
                            color = CrispWhite.copy(alpha = 0.25f),
                            startAngle = startAngle,
                            sweepAngle = sliceAngle,
                            useCenter = true,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                        )

                        // Draw prize label
                        val midAngleRad = Math.toRadians((startAngle + sliceAngle / 2f).toDouble())
                        val textDist = radius * 0.66f
                        val tx = center.x + (textDist * kotlin.math.cos(midAngleRad)).toFloat()
                        val ty = center.y + (textDist * kotlin.math.sin(midAngleRad)).toFloat()

                        drawContext.canvas.nativeCanvas.apply {
                            val paint = android.graphics.Paint().apply {
                                color = if (isGoldSlice) android.graphics.Color.parseColor("#141024")
                                else android.graphics.Color.WHITE
                                textSize = 36f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                            }
                            drawText("$pts", tx, ty + 12f, paint)
                        }
                    }
                }

                // Center hub
                drawCircle(
                    color = ObsidianBg,
                    radius = radius * 0.19f,
                    center = center
                )
                drawCircle(
                    color = RewardGold,
                    radius = radius * 0.14f,
                    center = center
                )
            }

            // Top pointer triangle
            Canvas(modifier = Modifier.size(28.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(path = path, color = RewardGold)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (lastWin != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RewardGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RewardGold)
            ) {
                Text(
                    text = "You won +$lastWin Demo Pts!",
                    style = MaterialTheme.typography.titleMedium,
                    color = RewardGold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = {
                if (!isSpinning) {
                    isSpinning = true
                    lastWin = null
                    scope.launch {
                        val targetSlice = Random.nextInt(wheelPrizes.size)
                        val sliceAngle = 360f / wheelPrizes.size
                        // Since slice `i` starts centered at -90 (top) when rotation = 0,
                        // rotating by (360 - targetSlice * sliceAngle) brings slice `targetSlice` to top.
                        val currentMod = rotationAnim.value % 360f
                        val desiredMod = (360f - targetSlice * sliceAngle) % 360f
                        val deltaMod = ((desiredMod - currentMod) + 360f) % 360f
                        val targetAngle = rotationAnim.value + (360f * 5) + deltaMod

                        rotationAnim.animateTo(
                            targetValue = targetAngle,
                            animationSpec = tween(durationMillis = 2600, easing = FastOutSlowInEasing)
                        )
                        val won = wheelPrizes[targetSlice]
                        lastWin = won
                        onRewardWon(won)
                        isSpinning = false
                    }
                }
            },
            enabled = !isSpinning,
            colors = ButtonDefaults.buttonColors(
                containerColor = RewardGold,
                contentColor = ObsidianBg
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("spin_wheel_action")
        ) {
            Text(
                text = if (isSpinning) "Spinning..." else "Spin Now",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun TapBlitzArena(
    bestScore: Int,
    onGameFinished: (Int) -> Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var isPlaying by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var taps by remember { mutableIntStateOf(0) }
    var lastEarned by remember { mutableStateOf<Int?>(null) }
    var coinXFrac by remember { mutableFloatStateOf(0.5f) }
    var coinYFrac by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            timeLeft = 10
            taps = 0
            lastEarned = null
            while (timeLeft > 0 && isPlaying) {
                delay(1000L)
                timeLeft -= 1
            }
            if (isPlaying) {
                isPlaying = false
                lastEarned = onGameFinished(taps)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArenaHeader(title = "Tap Blitz Challenge", onBack = onBack)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ArcadeStatChip(label = "Time Left", value = "${timeLeft}s", modifier = Modifier.weight(1f))
            ArcadeStatChip(label = "Coins Tapped", value = "$taps", modifier = Modifier.weight(1f))
            ArcadeStatChip(label = "Best", value = "$bestScore", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = RoyalPurpleDarkest,
            border = BorderStroke(1.5.dp, RoyalPurple)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val coinSize = 72.dp
                val maxW = (maxWidth - coinSize).coerceAtLeast(1.dp)
                val maxH = (maxHeight - coinSize).coerceAtLeast(1.dp)

                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (maxW.toPx() * coinXFrac).roundToInt(),
                                    y = (maxH.toPx() * coinYFrac).roundToInt()
                                )
                            }
                            .size(coinSize)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(RewardGold, RewardGoldDeep))
                            )
                            .clickable {
                                taps += 1
                                coinXFrac = Random.nextFloat().coerceIn(0.05f, 0.92f)
                                coinYFrac = Random.nextFloat().coerceIn(0.05f, 0.92f)
                            }
                            .testTag("blitz_coin_target"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = "Tap coin",
                            tint = ObsidianBg,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = RewardGold,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (lastEarned != null) "Finished! +$lastEarned Demo Pts" else "Ready for 10-Second Blitz?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CrispWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap the moving golden coins before the clock hits zero. Each coin = 5 Demo Pts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispWhite.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { isPlaying = true },
            enabled = !isPlaying,
            colors = ButtonDefaults.buttonColors(
                containerColor = RewardGold,
                contentColor = ObsidianBg
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_blitz_button")
        ) {
            Text(
                text = if (isPlaying) "Tap Fast!" else "Start 10s Blitz",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

private data class FlipCardModel(
    val id: Int,
    val symbolId: Int,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
private fun LuckyFlipArena(
    onGameWon: (Int) -> Int,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val cards = remember {
        mutableStateListOf<FlipCardModel>().apply {
            val symbols = listOf(0, 0, 1, 1, 2, 2).shuffled()
            symbols.forEachIndexed { idx, sym -> add(FlipCardModel(id = idx, symbolId = sym)) }
        }
    }
    var firstIndex by remember { mutableStateOf<Int?>(null) }
    var isChecking by remember { mutableStateOf(false) }
    var wonPoints by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    fun resetBoard() {
        val symbols = listOf(0, 0, 1, 1, 2, 2).shuffled()
        cards.clear()
        symbols.forEachIndexed { idx, sym -> cards.add(FlipCardModel(id = idx, symbolId = sym)) }
        firstIndex = null
        isChecking = false
        wonPoints = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArenaHeader(title = "Lucky Flip Memory", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Match all 3 golden pairs to earn +95 Demo Pts",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val card = cards[idx]
                        val revealed = card.isFaceUp || card.isMatched
                        val symIcon = when (card.symbolId) {
                            0 -> Icons.Rounded.Stars
                            1 -> Icons.Rounded.Diamond
                            else -> Icons.Rounded.EmojiEvents
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(116.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !revealed && !isChecking) {
                                    cards[idx] = card.copy(isFaceUp = true)
                                    val prev = firstIndex
                                    if (prev == null) {
                                        firstIndex = idx
                                    } else {
                                        isChecking = true
                                        scope.launch {
                                            delay(450L)
                                            if (cards[prev].symbolId == cards[idx].symbolId) {
                                                cards[prev] = cards[prev].copy(isMatched = true)
                                                cards[idx] = cards[idx].copy(isMatched = true)
                                                if (cards.all { it.isMatched }) {
                                                    wonPoints = onGameWon(3)
                                                }
                                            } else {
                                                cards[prev] = cards[prev].copy(isFaceUp = false)
                                                cards[idx] = cards[idx].copy(isFaceUp = false)
                                            }
                                            firstIndex = null
                                            isChecking = false
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                card.isMatched -> SuccessEmerald.copy(alpha = 0.2f)
                                revealed -> RewardGold.copy(alpha = 0.18f)
                                else -> RoyalPurpleDeep
                            },
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    card.isMatched -> SuccessEmerald
                                    revealed -> RewardGold
                                    else -> RoyalPurple
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (revealed) symIcon else Icons.Rounded.QuestionMark,
                                    contentDescription = if (revealed) "Revealed card" else "Hidden card",
                                    tint = if (card.isMatched) SuccessEmerald else RewardGold,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        if (wonPoints != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SuccessEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SuccessEmerald)
            ) {
                Text(
                    text = "All pairs matched! +$wonPoints Demo Pts",
                    style = MaterialTheme.typography.titleMedium,
                    color = SuccessEmerald,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Button(
            onClick = { resetBoard() },
            colors = ButtonDefaults.buttonColors(
                containerColor = RewardGold,
                contentColor = ObsidianBg
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("reset_flip_button")
        ) {
            Text("New Shuffle", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ArenaHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Games",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
