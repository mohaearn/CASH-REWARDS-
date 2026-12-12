package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ads.AdBannerPlacementSlot
import com.example.ads.AdPlacementSlot
import com.example.model.CashRewardsUiState
import com.example.model.PayoutOption
import com.example.model.TransactionType
import com.example.model.WalletTransactionDoc
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequestDoc
import com.example.model.WithdrawalStatus
import com.example.ui.components.PrototypeBadgePill
import com.example.ui.components.SimulatedChip
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DangerRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDarkest
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessEmerald
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

private enum class PayoutFilter(val label: String, val method: WithdrawalMethod?) {
    ALL("All", null),
    MPESA("M-PESA", WithdrawalMethod.MPESA_KENYA),
    PAYPAL("PayPal", WithdrawalMethod.PAYPAL),
    AMAZON("Amazon", WithdrawalMethod.AMAZON_GIFT_CARD),
    VISA("Visa", WithdrawalMethod.VISA_GIFT_CARD)
}

@Composable
fun RewardsWalletScreen(
    state: CashRewardsUiState,
    onSubmitWithdrawal: (
        method: WithdrawalMethod,
        destination: String,
        pointsCost: Int,
        amountLabel: String,
        onSubmitted: (WithdrawalRequestDoc) -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedFilter by remember { mutableStateOf(PayoutFilter.ALL) }
    var pendingOption by remember { mutableStateOf<PayoutOption?>(null) }
    var submittedReceipt by remember { mutableStateOf<WithdrawalRequestDoc?>(null) }
    val clipboard = LocalClipboardManager.current

    val filteredOptions = remember(state.payoutOptions, selectedFilter) {
        if (selectedFilter.method == null) state.payoutOptions
        else state.payoutOptions.filter { it.method == selectedFilter.method }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Wallet Hero Summary
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, RewardGold.copy(alpha = 0.45f)),
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RoyalPurpleDarkest, RoyalPurpleDeep, RoyalPurple)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrototypeBadgePill(text = "WALLET • CLOUD PAYOUT REQUESTS")
                        Icon(
                            imageVector = Icons.Rounded.Redeem,
                            contentDescription = null,
                            tint = RewardGold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${state.demoPoints} Pts",
                        style = MaterialTheme.typography.displayMedium,
                        color = RewardGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Earned: ${state.totalDemoEarned} pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Redeemed: ${state.totalDemoRedeemed} pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Sub-Tabs: Withdraw / Requests / History
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                if (selectedSubTab < tabPositions.size) {
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                        color = RewardGold
                    )
                }
            }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Withdraw", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("wallet_tab_catalog")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Requests (${state.withdrawals.size})", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("wallet_tab_vouchers")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("History", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("wallet_tab_history")
            )
        }

        when (selectedSubTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PayoutFilter.entries) { filter ->
                                val selected = filter == selectedFilter
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFilter = filter },
                                    label = { Text(filter.label) },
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
                                    modifier = Modifier.testTag("wallet_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "Choose M-PESA Kenya, PayPal, Amazon, or Visa. Requests are stored securely as PENDING in Firestore for Admin approval. Never enter PINs or passwords.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    items(filteredOptions, key = { it.id }) { option ->
                        PayoutOptionCard(
                            option = option,
                            userPoints = state.demoPoints,
                            minWithdrawalPoints = state.minWithdrawalPoints,
                            onSelectClick = { pendingOption = option }
                        )
                    }

                    item {
                        AdBannerPlacementSlot(
                            slot = AdPlacementSlot.WALLET_BOTTOM_BANNER,
                            adsEnabled = state.adsEnabled
                        )
                    }
                }
            }

            1 -> {
                if (state.withdrawals.isEmpty()) {
                    EmptyWalletState(
                        title = "No Withdrawal Requests Yet",
                        subtitle = "Submit an M-PESA Kenya, PayPal, Amazon, or Visa payout request from the Withdraw tab."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.withdrawals, key = { it.id }) { request ->
                            WithdrawalRequestCard(
                                request = request,
                                onCopyCode = { code ->
                                    clipboard.setText(AnnotatedString(code))
                                    onShowMessage("Copied reference code $code")
                                }
                            )
                        }
                    }
                }
            }

            2 -> {
                if (state.transactions.isEmpty()) {
                    EmptyWalletState(
                        title = "No Transactions Yet",
                        subtitle = "Complete surveys, mini-games, or daily check-ins to see earnings history here."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.transactions, key = { it.id }) { tx ->
                            TransactionRowCard(tx = tx)
                        }
                    }
                }
            }
        }
    }

    // Confirm Withdrawal / Gift Card Request Dialog
    pendingOption?.let { option ->
        var destinationInput by remember(option.id) {
            mutableStateOf(
                if (option.method != WithdrawalMethod.MPESA_KENYA) state.userEmail else "+2547"
            )
        }
        var inputError by remember(option.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { pendingOption = null },
            title = { Text("Request ${option.method.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SimulatedChip(label = "${option.amountLabel} • ${option.pointsCost} Pts")
                    OutlinedTextField(
                        value = destinationInput,
                        onValueChange = {
                            destinationInput = it
                            inputError = null
                        },
                        label = { Text(option.method.inputLabel) },
                        placeholder = { Text(option.method.inputHint) },
                        singleLine = true,
                        isError = inputError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (option.method == WithdrawalMethod.MPESA_KENYA)
                                KeyboardType.Phone
                            else KeyboardType.Email
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdrawal_destination_input")
                    )
                    if (inputError != null) {
                        Text(
                            text = inputError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = DangerRose
                        )
                    }
                    Text(
                        text = "Your points will be reserved while the request status is PENDING Admin review. Do not enter PINs, passwords, or CVV details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = destinationInput.trim()
                        val valid = if (option.method == WithdrawalMethod.MPESA_KENYA) {
                            trimmed.matches(Regex("^(\\+254|254|0)[17]\\d{8}$"))
                        } else {
                            trimmed.contains("@") && trimmed.contains(".") && trimmed.length >= 5
                        }
                        if (!valid) {
                            inputError = if (option.method == WithdrawalMethod.MPESA_KENYA)
                                "Enter a valid Kenya Safaricom number (e.g. +254712345678)"
                            else
                                "Enter a valid email address"
                            return@Button
                        }
                        pendingOption = null
                        onSubmitWithdrawal(
                            option.method,
                            trimmed,
                            option.pointsCost,
                            option.amountLabel
                        ) { createdDoc ->
                            submittedReceipt = createdDoc
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RewardGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier.testTag("confirm_redeem_dialog_btn")
                ) {
                    Text("Submit Request", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingOption = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Submitted Receipt Dialog
    submittedReceipt?.let { receipt ->
        AlertDialog(
            onDismissRequest = { submittedReceipt = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessEmerald,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("Request Submitted!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${WithdrawalMethod.fromCode(receipt.method).displayName} • ${receipt.amountLabel}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Destination: ${receipt.destination}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Status: PENDING ADMIN REVIEW",
                        style = MaterialTheme.typography.labelLarge,
                        color = RewardGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Track approval updates or receive your voucher/M-PESA reference code in the Requests tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        submittedReceipt = null
                        selectedSubTab = 1
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RewardGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text("View Requests", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { submittedReceipt = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun PayoutOptionCard(
    option: PayoutOption,
    userPoints: Int,
    minWithdrawalPoints: Int,
    onSelectClick: () -> Unit
) {
    val accent = Color(option.accentColorHex)
    val effectiveCost = option.pointsCost.coerceAtLeast(minWithdrawalPoints)
    val canAfford = userPoints >= effectiveCost
    val icon = when (option.method) {
        WithdrawalMethod.MPESA_KENYA -> Icons.Rounded.PhoneAndroid
        WithdrawalMethod.PAYPAL -> Icons.Rounded.AccountBalanceWallet
        WithdrawalMethod.AMAZON_GIFT_CARD -> Icons.Rounded.CardGiftcard
        WithdrawalMethod.VISA_GIFT_CARD -> Icons.Rounded.CreditCard
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payout_card_${option.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SimulatedChip(label = if (option.method.isGiftCard) "GIFT CARD" else "PAYOUT")
                    }
                    Text(
                        text = "${option.amountLabel} • ${option.method.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RewardGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = option.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stars,
                        contentDescription = null,
                        tint = RewardGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$effectiveCost Pts",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onSelectClick,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RewardGold,
                        contentColor = ObsidianBg,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("redeem_btn_${option.id}")
                ) {
                    Text(
                        text = if (canAfford) "Request Payout" else "Need ${effectiveCost - userPoints} pts",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WithdrawalRequestCard(
    request: WithdrawalRequestDoc,
    onCopyCode: (String) -> Unit
) {
    val method = WithdrawalMethod.fromCode(request.method)
    val status = WithdrawalStatus.fromCode(request.status)
    val statusColor = when (status) {
        WithdrawalStatus.APPROVED -> SuccessEmerald
        WithdrawalStatus.REJECTED -> DangerRose
        WithdrawalStatus.PENDING -> RewardGold
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${method.displayName} • ${request.amountLabel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "To: ${request.destination}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (request.voucherOrRefCode.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = request.voucherOrRefCode,
                            style = MaterialTheme.typography.titleSmall,
                            color = RewardGold,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { onCopyCode(request.voucherOrRefCode) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy reference code",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }
                    }
                }
            }

            if (request.adminNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = request.adminNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${request.pointsSpent} Pts • ${formatFirestoreTimestamp(request.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransactionDoc) {
    val isPositive = tx.pointsDelta >= 0L
    val type = TransactionType.fromCode(tx.txType)
    val icon = when (type) {
        TransactionType.SURVEY -> Icons.Rounded.Poll
        TransactionType.GAME -> Icons.Rounded.SportsEsports
        TransactionType.CHECKIN -> Icons.Rounded.CalendarToday
        TransactionType.TASK -> Icons.Rounded.TaskAlt
        TransactionType.REFERRAL -> Icons.Rounded.GroupAdd
        TransactionType.WITHDRAWAL -> Icons.Rounded.CardGiftcard
    }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isPositive) RoyalPurple.copy(alpha = 0.2f)
                        else DangerRose.copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPositive) RewardGold else DangerRose,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${tx.subtitle} • ${formatFirestoreTimestamp(tx.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isPositive) "+${tx.pointsDelta}" else "${tx.pointsDelta}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPositive) SuccessEmerald else DangerRose
            )
        }
    }
}

@Composable
private fun EmptyWalletState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatFirestoreTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.US)
    return fmt.format(ts.toDate())
}
