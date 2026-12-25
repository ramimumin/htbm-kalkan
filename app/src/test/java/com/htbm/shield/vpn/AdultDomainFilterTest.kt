package com.htbm.shield.vpn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdultDomainFilterTest {

    @Test
    fun `blocks exact domains, subdomains, adult TLDs, and DoH endpoints`() {
        val filter = AdultDomainFilter(enforceSafeSearch = true)

        assertTrue(filter.evaluate("pornhub.com") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("tr.pornhub.com.") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("arab-xnxx-2026.com") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("sex4arab.xyz") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("video.example.xxx") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("dns.google") is DnsFilterDecision.Block)
        assertTrue(filter.evaluate("cloudflare-dns.com") is DnsFilterDecision.Block)

        val kickDecision = filter.evaluate("kick.com")
        assertTrue(kickDecision is DnsFilterDecision.Block)
        assertEquals(BlockCategory.DISTRACTION_STREAMING, (kickDecision as DnsFilterDecision.Block).category)

        val twitchDecision = filter.evaluate("m.twitch.tv")
        assertTrue(twitchDecision is DnsFilterDecision.Block)
        assertEquals(BlockCategory.DISTRACTION_STREAMING, (twitchDecision as DnsFilterDecision.Block).category)
    }

    @Test
    fun `forces SafeSearch IP for Google regional domains and Bing while allowing normal sites`() {
        val filter = AdultDomainFilter(enforceSafeSearch = true)

        val googleDecision = filter.evaluate("www.google.com.tr")
        assertTrue(googleDecision is DnsFilterDecision.SafeSearchOverride)
        val ip = (googleDecision as DnsFilterDecision.SafeSearchOverride).ipv4Address
        assertEquals(listOf(216, 239, 38, 120), ip.map { it.toInt() and 0xFF })

        assertTrue(filter.evaluate("www.google.com.sa") is DnsFilterDecision.SafeSearchOverride)
        assertTrue(filter.evaluate("www.google.ae") is DnsFilterDecision.SafeSearchOverride)
        assertTrue(filter.evaluate("www.google.com.eg") is DnsFilterDecision.SafeSearchOverride)

        assertEquals(DnsFilterDecision.Allow, filter.evaluate("developer.android.com"))
        assertEquals(DnsFilterDecision.Allow, filter.evaluate("wikipedia.org"))
        assertEquals(DnsFilterDecision.Allow, filter.evaluate("essex.ac.uk"))
    }
}
