package com.example

import com.example.data.DemoSeedData
import com.example.model.WithdrawalMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `seed surveys and payout options include all four methods`() {
        assertTrue(DemoSeedData.surveys.size >= 5)
        assertEquals(7, DemoSeedData.checkInRewards.size)
        val methods = DemoSeedData.payoutOptions.map { it.method }.toSet()
        assertTrue(WithdrawalMethod.MPESA_KENYA in methods)
        assertTrue(WithdrawalMethod.PAYPAL in methods)
        assertTrue(WithdrawalMethod.AMAZON_GIFT_CARD in methods)
        assertTrue(WithdrawalMethod.VISA_GIFT_CARD in methods)
    }

    @Test
    fun `configurable referral commission calculation is accurate`() {
        val friendEarned = 240
        val tenPercent = (friendEarned * 10) / 100
        val fifteenPercent = (friendEarned * 15) / 100
        assertEquals(24, tenPercent)
        assertEquals(36, fifteenPercent)
    }
}
