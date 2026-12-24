package com.ayko.trackitt.service.sms

/** How far a sender ID can be trusted to be the bank or wallet it claims to be. */
enum class SenderKind {
    /** One of the providers Trackitt knows, matched exactly. */
    KNOWN,

    /** A sender Trackitt hasn't seen before, such as a bank not in the list yet. */
    UNKNOWN,

    /** Close to a known provider's sender ID but not it: how fake payment alerts are usually sent. */
    LOOKALIKE,
}

/**
 * Spots sender IDs made to pass for a known provider: extra words or a country suffix
 * ("MobileMoneyGH", "MoMo-Alert"), punctuation ("Mobile.Money"), digits for letters ("M0BILEMONEY")
 * or a letter or two changed ("MobileMony"). Senders aren't authenticated, so this can't catch an
 * exact copy; [com.ayko.trackitt.service.accounts.BalanceReconciler.suspects] covers that.
 */
object SenderCheck {

    fun kind(sender: String?): SenderKind = when {
        SmsProviders.forSender(sender) != null -> SenderKind.KNOWN
        imitated(sender) != null -> SenderKind.LOOKALIKE
        else -> SenderKind.UNKNOWN
    }

    /** The known provider [sender] imitates, or null when it is that provider or looks like none. */
    fun imitated(sender: String?): SmsProvider? {
        if (sender.isNullOrBlank() || SmsProviders.forSender(sender) != null) return null
        val folded = fold(sender)
        if (folded.length < 3) return null
        val tokens = sender.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }.map(::fold).toSet()
        return SmsProviders.known.firstOrNull { provider ->
            provider.senders.map(::fold).distinct().any { id -> resembles(folded, tokens, id) }
        }
    }

    private fun resembles(sender: String, tokens: Set<String>, id: String): Boolean = when {
        sender == id -> true
        // Short IDs (UBA, GCB, CBG) appear inside ordinary words, so only a separate word counts.
        id.length <= 3 -> id in tokens
        id in sender -> true
        id.length >= 8 -> editDistance(sender, id) <= 2
        id.length >= 5 -> editDistance(sender, id) <= 1
        else -> false
    }

    /** Lower case, letters only, with the digits and symbols scammers swap in for letters. */
    private fun fold(text: String): String = buildString {
        for (c in text.lowercase()) {
            when (c) {
                '0' -> append('o')
                '1', 'i', '|', '!' -> append('l')
                '3' -> append('e')
                '4', '@' -> append('a')
                '5', '$' -> append('s')
                '7' -> append('t')
                '8' -> append('b')
                in 'a'..'z' -> append(c)
            }
        }
    }

    private fun editDistance(a: String, b: String): Int {
        if (kotlin.math.abs(a.length - b.length) > 2) return 3
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[b.length]
    }
}
