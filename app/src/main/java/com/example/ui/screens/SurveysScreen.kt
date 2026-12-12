package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.AdBannerPlacementSlot
import com.example.ads.AdPlacementSlot
import com.example.ads.AdService
import com.example.ads.DisabledAdService
import com.example.model.CashRewardsUiState
import com.example.model.QuestionType
import com.example.model.Survey
import com.example.ui.components.PrototypeBadgePill
import com.example.ui.components.VisualArtBanner
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessEmerald

@Composable
fun SurveysScreen(
    state: CashRewardsUiState,
    onSaveSurveyProgress: (String, Int) -> Unit,
    onCompleteSurvey: (String) -> Int,
    adService: AdService = remember { DisabledAdService() },
    modifier: Modifier = Modifier
) {
    val categories = remember { listOf("All", "Tech", "Gaming", "Lifestyle", "Quick Polls") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeSurvey by remember { mutableStateOf<Survey?>(null) }

    if (activeSurvey != null) {
        SurveyPlayerScreen(
            survey = activeSurvey!!,
            onSaveProgress = { count -> onSaveSurveyProgress(activeSurvey!!.id, count) },
            onComplete = { onCompleteSurvey(activeSurvey!!.id) },
            onClose = {
                adService.showInterstitialIfReady(AdPlacementSlot.POST_SURVEY_INTERSTITIAL) {
                    activeSurvey = null
                }
            }
        )
        return
    }

    val filteredSurveys = remember(state.surveys, selectedCategory) {
        if (selectedCategory == "All") state.surveys
        else state.surveys.filter { it.category == selectedCategory }
    }

    val availableCount = state.surveys.count { it.id !in state.completedSurveyIds }
    val availablePoints = state.surveys
        .filter { it.id !in state.completedSurveyIds }
        .sumOf { it.pointsReward }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VisualArtBanner(
                imageRes = R.drawable.img_survey_banner_1797106099390,
                badgeText = "PAID SURVEY TASKS",
                title = "Survey Tasks",
                subtitle = "$availableCount surveys ready • Up to +$availablePoints Pts"
            )
        }

        item {
            AdBannerPlacementSlot(
                slot = AdPlacementSlot.SURVEYS_TOP_BANNER,
                adsEnabled = state.adsEnabled
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RewardGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("survey_filter_$category")
                    )
                }
            }
        }

        items(filteredSurveys, key = { it.id }) { survey ->
            val isCompleted = survey.id in state.completedSurveyIds
            val savedProgress = state.surveyProgressMap[survey.id] ?: 0
            SurveyCard(
                survey = survey,
                isCompleted = isCompleted,
                answeredSoFar = if (isCompleted) survey.questions.size else savedProgress,
                onStartClick = { activeSurvey = survey }
            )
        }
    }
}

@Composable
private fun SurveyCard(
    survey: Survey,
    isCompleted: Boolean,
    answeredSoFar: Int,
    onStartClick: () -> Unit
) {
    val totalQ = survey.questions.size.coerceAtLeast(1)
    val progress = if (isCompleted) 1f else (answeredSoFar.toFloat() / totalQ).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("survey_card_${survey.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (survey.isFeatured && !isCompleted) RewardGold.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RoyalPurple.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = survey.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${survey.durationMinutes} min • $totalQ Qs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCompleted) SuccessEmerald.copy(alpha = 0.16f) else RewardGold.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = if (isCompleted) SuccessEmerald else RewardGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isCompleted) "Completed" else "+${survey.pointsReward} Demo Pts",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCompleted) SuccessEmerald else RewardGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = survey.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = survey.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (isCompleted) SuccessEmerald else RewardGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isCompleted) "$totalQ/$totalQ questions answered" else "$answeredSoFar/$totalQ progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onStartClick,
                    enabled = !isCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RewardGold,
                        contentColor = ObsidianBg,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("start_survey_${survey.id}")
                ) {
                    Text(
                        text = when {
                            isCompleted -> "Done"
                            answeredSoFar > 0 -> "Resume"
                            else -> "Start"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SurveyPlayerScreen(
    survey: Survey,
    onSaveProgress: (Int) -> Unit,
    onComplete: () -> Int,
    onClose: () -> Unit
) {
    BackHandler {
        onClose()
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val singleAnswers = remember { mutableStateMapOf<String, String>() }
    val ratingAnswers = remember { mutableStateMapOf<String, Int>() }
    val multiAnswers = remember { mutableStateMapOf<String, Set<String>>() }
    var earnedPointsResult by remember { mutableStateOf<Int?>(null) }

    val questions = survey.questions
    val total = questions.size
    val currentQ = questions[currentIndex]

    val hasCurrentAnswer = when (currentQ.type) {
        QuestionType.SingleChoice -> !singleAnswers[currentQ.id].isNullOrBlank()
        QuestionType.RatingScale -> (ratingAnswers[currentQ.id] ?: 0) > 0
        QuestionType.MultiSelect -> (multiAnswers[currentQ.id]?.isNotEmpty() == true)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (currentIndex + 1).toFloat() / total.coerceAtLeast(1),
        animationSpec = tween(300),
        label = "survey_progress"
    )

    if (earnedPointsResult != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, RewardGold)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SuccessEmerald.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Survey completed",
                            tint = SuccessEmerald,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    PrototypeBadgePill(text = "DEMO SURVEY COMPLETED")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "+${earnedPointsResult} Demo Pts",
                        style = MaterialTheme.typography.displayMedium,
                        color = RewardGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Thanks for testing \"${survey.title}\". Your virtual balance has been updated.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RewardGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("survey_done_close_button")
                    ) {
                        Text("Back to Surveys", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    onSaveProgress(currentIndex)
                    onClose()
                },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to surveys",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = survey.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "Question ${currentIndex + 1} of $total • +${survey.pointsReward} Demo Pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = RewardGold
                )
            }
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = RewardGold,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Poll,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = when (currentQ.type) {
                                QuestionType.SingleChoice -> "Select one option"
                                QuestionType.RatingScale -> "Tap a star rating (1–5)"
                                QuestionType.MultiSelect -> "Select one or more options"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = currentQ.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                when (currentQ.type) {
                    QuestionType.SingleChoice -> {
                        items(currentQ.options) { option ->
                            val selected = singleAnswers[currentQ.id] == option
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { singleAnswers[currentQ.id] = option },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) RewardGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) RewardGold else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    QuestionType.MultiSelect -> {
                        items(currentQ.options) { option ->
                            val currentSet = multiAnswers[currentQ.id].orEmpty()
                            val selected = option in currentSet
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        val mutable = currentSet.toMutableSet()
                                        if (selected) mutable.remove(option) else mutable.add(option)
                                        multiAnswers[currentQ.id] = mutable
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) RoyalPurple.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) RoyalPurple else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (selected) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    QuestionType.RatingScale -> {
                        item {
                            val selectedRating = ratingAnswers[currentQ.id] ?: 0
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    (1..5).forEach { star ->
                                        val filled = star <= selectedRating
                                        IconButton(
                                            onClick = { ratingAnswers[currentQ.id] = star },
                                            modifier = Modifier.size(52.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = "Rate $star stars",
                                                tint = if (filled) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = when (selectedRating) {
                                        1 -> "1 / 5 — Needs Work"
                                        2 -> "2 / 5 — Fair"
                                        3 -> "3 / 5 — Good"
                                        4 -> "4 / 5 — Great"
                                        5 -> "5 / 5 — Outstanding!"
                                        else -> "Tap a star to rate"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selectedRating > 0) RewardGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentIndex > 0) {
                OutlinedButton(
                    onClick = { currentIndex-- },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Previous")
                }
            }
            Button(
                onClick = {
                    if (currentIndex < total - 1) {
                        onSaveProgress(currentIndex + 1)
                        currentIndex++
                    } else {
                        earnedPointsResult = onComplete()
                    }
                },
                enabled = hasCurrentAnswer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RewardGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("survey_next_button")
            ) {
                Text(
                    text = if (currentIndex < total - 1) "Next Question" else "Submit Survey",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
