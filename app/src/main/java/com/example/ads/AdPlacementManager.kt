package com.example.ads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RewardGold
import com.example.ui.theme.RoyalPurple

/**
 * Clean architectural hook for future Google AdMob integration (Banner, Interstitial, Rewarded).
 * Advertisements are intentionally INACTIVE right now.
 * To activate Google AdMob later:
 * 1. Add com.google.android.gms:play-services-ads and your AdMob App ID in AndroidManifest.xml.
 * 2. Replace [DisabledAdService] with a real AdMob implementation of [AdService].
 */
enum class AdPlacementSlot(val placementKey: String, val formatLabel: String) {
    HOME_BOTTOM_BANNER("home_bottom_banner", "Banner"),
    SURVEYS_TOP_BANNER("surveys_top_banner", "Banner"),
    POST_SURVEY_INTERSTITIAL("post_survey_interstitial", "Interstitial"),
    ARCADE_REWARDED_BOOST("arcade_rewarded_boost", "Rewarded Video"),
    WALLET_BOTTOM_BANNER("wallet_bottom_banner", "Banner")
}

object AdUnitConfig {
    // Future AdMob Unit IDs (replace with production AdMob IDs when activating ads)
    const val BANNER_UNIT_ID_PLACEHOLDER = "ADMOB_BANNER_UNIT_ID_UNCONFIGURED"
    const val INTERSTITIAL_UNIT_ID_PLACEHOLDER = "ADMOB_INTERSTITIAL_UNIT_ID_UNCONFIGURED"
    const val REWARDED_UNIT_ID_PLACEHOLDER = "ADMOB_REWARDED_UNIT_ID_UNCONFIGURED"
}

interface AdService {
    val isAdsActive: Boolean
    fun showInterstitialIfReady(slot: AdPlacementSlot, onComplete: () -> Unit)
    fun showRewardedAd(slot: AdPlacementSlot, onRewardEarned: (Int) -> Unit, onNotActive: () -> Unit)
}

class DisabledAdService : AdService {
    override val isAdsActive: Boolean = false

    override fun showInterstitialIfReady(slot: AdPlacementSlot, onComplete: () -> Unit) {
        // Ads disabled: continue flow immediately without displaying interstitials
        onComplete()
    }

    override fun showRewardedAd(
        slot: AdPlacementSlot,
        onRewardEarned: (Int) -> Unit,
        onNotActive: () -> Unit
    ) {
        // Ads disabled: invoke fallback callback cleanly
        onNotActive()
    }
}

/**
 * Reserved AdMob Banner placement slot.
 * Renders nothing to end-users while [adsEnabled] is false, keeping the UI clean
 * while preserving exact layout hook points across Home, Surveys, and Wallet screens.
 * When [showSlotPreview] is true (e.g., in Admin architecture inspection), shows a subtle outline.
 */
@Composable
fun AdBannerPlacementSlot(
    slot: AdPlacementSlot,
    adsEnabled: Boolean,
    showSlotPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!adsEnabled && !showSlotPreview) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = null,
                tint = RewardGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (adsEnabled) {
                    "AdMob ${slot.formatLabel} Slot (${slot.placementKey})"
                } else {
                    "Reserved AdMob ${slot.formatLabel} Slot • Inactive"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
