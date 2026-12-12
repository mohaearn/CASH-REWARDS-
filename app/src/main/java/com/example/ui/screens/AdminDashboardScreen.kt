package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ads.AdBannerPlacementSlot
import com.example.ads.AdPlacementSlot
import com.example.model.CashRewardsUiState
import com.example.model.SurveyTaskDoc
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequestDoc
import com.example.model.WithdrawalStatus
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DangerRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDarkest
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessEmerald
import kotlin.math.roundToInt

@Composable
fun AdminDashboardScreen(
    state: CashRewardsUiState,
    onSaveConfig: (commissionPercent: Int, minWithdrawalPoints: Int, adsEnabled: Boolean) -> Unit,
    onProcessWithdrawal: (WithdrawalRequestDoc, WithdrawalStatus, String, String) -> Unit,
    onCreateSurvey: (title: String, category: String, description: String, durationMinutes: Int, pointsReward: Int, featured: Boolean) -> Unit,
    onToggleSurveyActive: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    if (!state.adminAccess) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Admin access required", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    var commissionSlider by remember(state.commissionPercent) {
        mutableFloatStateOf(state.commissionPercent.toFloat())
    }
    var minWithdrawalInput by remember(state.minWithdrawalPoints) {
        mutableStateOf(state.minWithdrawalPoints.toString())
    }
    var adsEnabledState by remember(state.adsEnabled) {
        mutableStateOf(state.adsEnabled)
    }

    var reviewingWithdrawal by remember { mutableStateOf<WithdrawalRequestDoc?>(null) }
    var reviewingStatus by remember { mutableStateOf(WithdrawalStatus.APPROVED) }

    var showNewSurveyDialog by remember { mutableStateOf(false) }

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
                text = "Admin Dashboard",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Admin Overview KPIs
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, RewardGold.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(RoyalPurpleDarkest, RoyalPurpleDeep, RoyalPurple))
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = RewardGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Moha Rewards Admin Control",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrispWhite
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AdminKpiBox("Users", "${state.adminUsersCount}", Modifier.weight(1f))
                                AdminKpiBox(
                                    "Pending",
                                    "${state.adminWithdrawals.count { it.status == "PENDING" }}",
                                    Modifier.weight(1f)
                                )
                                AdminKpiBox("Commission", "${state.commissionPercent}%", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Referral Commission, Min Withdrawal & AdMob Architecture Config
            item {
                SectionHeader(title = "Platform & AdMob Config")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Referral Commission: ${commissionSlider.roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = RewardGold
                        )
                        Slider(
                            value = commissionSlider,
                            onValueChange = { commissionSlider = it },
                            valueRange = 1f..50f,
                            colors = SliderDefaults.colors(
                                thumbColor = RewardGold,
                                activeTrackColor = RewardGold
                            )
                        )
                        OutlinedTextField(
                            value = minWithdrawalInput,
                            onValueChange = { ch ->
                                minWithdrawalInput = ch.filter { it.isDigit() }
                            },
                            label = { Text("Minimum Withdrawal Points (100+)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Google AdMob Placement Slots",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (adsEnabledState)
                                        "Placement slots visible (awaiting live AdMob SDK key)"
                                    else
                                        "Ads disabled — clean UX while slots stay ready",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = adsEnabledState,
                                onCheckedChange = { adsEnabledState = it },
                                modifier = Modifier.testTag("admin_ads_switch")
                            )
                        }

                        Button(
                            onClick = {
                                val minPts = minWithdrawalInput.toIntOrNull()?.coerceIn(100, 100000) ?: 250
                                onSaveConfig(commissionSlider.roundToInt(), minPts, adsEnabledState)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RewardGold,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_save_config_button")
                        ) {
                            Text("Save Platform Config", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Reserved AdMob Architecture Slot Overview
            item {
                SectionHeader(title = "AdMob Integration Slots (5 Hooks)")
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdPlacementSlot.entries.forEach { slot ->
                        AdBannerPlacementSlot(
                            slot = slot,
                            adsEnabled = adsEnabledState,
                            showSlotPreview = true
                        )
                    }
                }
            }

            // Withdrawals Review Queue
            item {
                SectionHeader(
                    title = "Withdrawal Queue (${state.adminWithdrawals.size})"
                )
            }

            if (state.adminWithdrawals.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "No withdrawal requests submitted yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.adminWithdrawals, key = { it.id }) { wd ->
                    AdminWithdrawalCard(
                        withdrawal = wd,
                        onApprove = {
                            reviewingWithdrawal = wd
                            reviewingStatus = WithdrawalStatus.APPROVED
                        },
                        onReject = {
                            reviewingWithdrawal = wd
                            reviewingStatus = WithdrawalStatus.REJECTED
                        }
                    )
                }
            }

            // Manage Custom Surveys
            item {
                SectionHeader(
                    title = "Cloud Surveys (${state.adminSurveyDocs.size})",
                    actionLabel = "+ New Survey",
                    onActionClick = { showNewSurveyDialog = true }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showNewSurveyDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalPurple,
                        contentColor = CrispWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_add_survey_button")
                ) {
                    Icon(imageVector = Icons.Rounded.AddCircle, contentDescription = null, tint = RewardGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish New Survey Task", fontWeight = FontWeight.Bold)
                }
            }

            items(state.adminSurveyDocs, key = { it.id }) { srv ->
                AdminSurveyRow(
                    survey = srv,
                    onToggleActive = { active -> onToggleSurveyActive(srv.id, active) }
                )
            }
        }
    }

    // Approve / Reject Withdrawal Dialog
    reviewingWithdrawal?.let { wd ->
        var refCode by remember(wd.id) {
            mutableStateOf(
                if (reviewingStatus == WithdrawalStatus.APPROVED) "REF-${wd.id.take(6).uppercase()}" else ""
            )
        }
        var note by remember(wd.id) {
            mutableStateOf(
                if (reviewingStatus == WithdrawalStatus.APPROVED)
                    "Approved & processed by Admin"
                else
                    "Rejected by Admin — points refunded"
            )
        }
        AlertDialog(
            onDismissRequest = { reviewingWithdrawal = null },
            title = {
                Text(
                    if (reviewingStatus == WithdrawalStatus.APPROVED) "Approve Withdrawal"
                    else "Reject & Refund Withdrawal"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${WithdrawalMethod.fromCode(wd.method).displayName} • ${wd.amountLabel} -> ${wd.destination}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (reviewingStatus == WithdrawalStatus.APPROVED) {
                        OutlinedTextField(
                            value = refCode,
                            onValueChange = { refCode = it },
                            label = { Text("M-PESA Ref / Gift Card Code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Admin Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onProcessWithdrawal(wd, reviewingStatus, refCode.trim(), note.trim())
                        reviewingWithdrawal = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (reviewingStatus == WithdrawalStatus.APPROVED) SuccessEmerald else DangerRose,
                        contentColor = CrispWhite
                    )
                ) {
                    Text(if (reviewingStatus == WithdrawalStatus.APPROVED) "Approve" else "Reject & Refund")
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewingWithdrawal = null }) { Text("Cancel") }
            }
        )
    }

    // Create Survey Dialog
    if (showNewSurveyDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Tech") }
        var description by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("2") }
        var points by remember { mutableStateOf("150") }
        var featured by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showNewSurveyDialog = false },
            title = { Text("Publish Paid Survey") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Survey Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category (Tech/Gaming/Lifestyle)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { ch -> duration = ch.filter { it.isDigit() } },
                            label = { Text("Min") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = points,
                            onValueChange = { ch -> points = ch.filter { it.isDigit() } },
                            label = { Text("Points") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Featured Survey", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = featured, onCheckedChange = { featured = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateSurvey(
                            title,
                            category.ifBlank { "Tech" },
                            description.ifBlank { "Quick user feedback survey" },
                            duration.toIntOrNull()?.coerceIn(1, 60) ?: 2,
                            points.toIntOrNull()?.coerceIn(10, 5000) ?: 150,
                            featured
                        )
                        showNewSurveyDialog = false
                    },
                    enabled = title.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RewardGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text("Publish", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewSurveyDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminKpiBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianBg.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = RewardGold)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CrispWhite.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun AdminWithdrawalCard(
    withdrawal: WithdrawalRequestDoc,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val status = WithdrawalStatus.fromCode(withdrawal.status)
    val statusColor = when (status) {
        WithdrawalStatus.APPROVED -> SuccessEmerald
        WithdrawalStatus.REJECTED -> DangerRose
        WithdrawalStatus.PENDING -> RewardGold
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${WithdrawalMethod.fromCode(withdrawal.method).displayName} • ${withdrawal.amountLabel}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${withdrawal.userEmail} -> ${withdrawal.destination}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${withdrawal.pointsSpent} Pts • ${formatFirestoreTimestamp(withdrawal.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
            if (status == WithdrawalStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = CrispWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve")
                    }
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = null, tint = DangerRose)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", color = DangerRose)
                    }
                }
            } else if (withdrawal.voucherOrRefCode.isNotBlank()) {
                Text(
                    text = "Ref/Code: ${withdrawal.voucherOrRefCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RewardGold
                )
            }
        }
    }
}

@Composable
private fun AdminSurveyRow(
    survey: SurveyTaskDoc,
    onToggleActive: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = survey.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${survey.category} • +${survey.pointsReward} pts • ${survey.durationMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = survey.active,
                onCheckedChange = onToggleActive
            )
        }
    }
}
