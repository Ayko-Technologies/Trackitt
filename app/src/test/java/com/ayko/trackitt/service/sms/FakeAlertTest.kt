package com.ayko.trackitt.service.sms

import com.ayko.trackitt.data.local.entity.Review
import com.ayko.trackitt.data.local.entity.TransactionEntity
import com.ayko.trackitt.service.accounts.BalanceReconciler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fake payment alerts: lookalike senders, unknown senders and money the balances say never arrived. */
class FakeAlertTest {

    private val parser = SmsTransactionParser()
    private val received =
        "You have received GHS 500.00 from 0240000002, KOFI MENSAH. Reference: refund. " +
            "Transaction ID: 621300000009. Transaction Date: 01-AUG-2026. Balance: GHS 1500.00"

    @Test
    fun lookalike_sender_ids_are_caught() {
        listOf("MobileMoneyGH", "MoMo-Alert", "Mobile.Money", "M0BILEMONEY", "MobileMony", "GhanaPay-Info", "UBA-GH", "Ecobank Alerts")
            .forEach { assertEquals(it, SenderKind.LOOKALIKE, SenderCheck.kind(it)) }
        assertEquals("MTN MoMo", SenderCheck.imitated("MobileMoneyGH")?.name)
    }

    @Test
    fun real_and_unrelated_senders_are_not_lookalikes() {
        listOf("MobileMoney", "Mobile Money", "T-CASH", "GhanaPay", "ECOBANK", "UBA")
            .forEach { assertEquals(it, SenderKind.KNOWN, SenderCheck.kind(it)) }
        // Short IDs only count as a separate word, so ordinary names containing them don't.
        listOf("Telecel", "MTN", "EVD", "Hubtel", "Dubai Shop", "Cuba", "Vodafone", "ECG", "1234")
            .forEach { assertEquals(it, SenderKind.UNKNOWN, SenderCheck.kind(it)) }
    }

    @Test
    fun the_parser_says_which_kind_of_sender_an_alert_came_from() {
        assertEquals(SenderKind.KNOWN, parser.parse("GhanaPay", received, 0L)?.senderKind)
        assertEquals(SenderKind.LOOKALIKE, parser.parse("GhanaPayGH", received, 0L)?.senderKind)
        assertEquals(SenderKind.UNKNOWN, parser.parse("NewBank", received, 0L)?.senderKind)
        assertNull("a phone number is a person", parser.parse("0244000000", received, 0L))
    }

    @Test
    fun a_short_code_is_its_own_sender() {
        val parsed = parser.parse("4040", received, 0L)
        assertEquals("4040", parsed?.source)
        assertEquals(SenderKind.UNKNOWN, parsed?.senderKind)
    }

    private var nextId = 1L
    private val hour = 60 * 60 * 1000L

    private fun tx(amount: Double, isIncome: Boolean, balance: Double, at: Long, review: String? = null) = TransactionEntity(
        id = nextId++, amount = amount, fee = 0.0, isIncome = isIncome, category = "OTHER", merchant = "",
        reference = null, transactionId = "t$nextId", source = "MTN MoMo", note = null, date = at,
        isFromSms = true, rawSms = "", balance = balance, review = review,
    )

    @Test
    fun money_in_that_the_balances_either_side_contradict_is_a_suspect() {
        val before = tx(100.0, false, 900.0, at = 0)
        val fake = tx(500.0, true, 1500.0, at = hour)
        val after = tx(50.0, false, 850.0, at = 2 * hour)

        assertEquals(listOf(fake.id), BalanceReconciler.suspects(listOf(before, fake, after)).map { it.id })
        // Its invented balance doesn't become the account's balance either.
        val held = fake.copy(review = Review.BALANCE)
        assertEquals(850.0, BalanceReconciler.reconcile(listOf(before, held, after)).single().balance, 0.001)
    }

    @Test
    fun real_money_in_is_not_a_suspect() {
        val before = tx(100.0, false, 900.0, at = 0)
        val real = tx(500.0, true, 1400.0, at = hour)
        val after = tx(50.0, false, 1350.0, at = 2 * hour)
        assertTrue(BalanceReconciler.suspects(listOf(before, real, after)).isEmpty())
    }

    @Test
    fun real_money_in_that_arrived_out_of_order_is_not_a_suspect() {
        // Money in at 10:30 really followed the 11:00 payment; its balance follows from that one.
        val before = tx(870.0, true, 1000.0, at = 0)
        val early = tx(200.0, true, 220.0, at = hour)
        val payment = tx(980.0, false, 20.0, at = 2 * hour)
        val after = tx(100.0, false, 120.0, at = 3 * hour)
        assertTrue(BalanceReconciler.suspects(listOf(before, early, payment, after)).isEmpty())
    }

    @Test
    fun money_in_the_user_counted_or_the_newest_alert_is_never_a_suspect() {
        val before = tx(100.0, false, 900.0, at = 0)
        val counted = tx(500.0, true, 1500.0, at = hour, review = Review.CONFIRMED)
        val after = tx(50.0, false, 850.0, at = 2 * hour)
        assertTrue(BalanceReconciler.suspects(listOf(before, counted, after)).isEmpty())

        val newest = tx(500.0, true, 1500.0, at = 3 * hour)
        assertTrue(BalanceReconciler.suspects(listOf(before, after, newest)).isEmpty())
    }
}
