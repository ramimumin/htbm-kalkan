package com.htbm.shield.vpn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream

class DnsPacketCodecTest {

    @Test
    fun `parses valid IPv4 UDP DNS query and builds NXDOMAIN and SafeSearch responses`() {
        val queryPacket = buildSampleIpv4DnsQueryPacket("www.pornhub.com")
        val parsed = DnsPacketCodec.parseDnsQuery(queryPacket)
        assertNotNull(parsed)
        parsed!!

        assertEquals(4, parsed.ipVersion)
        assertEquals("www.pornhub.com", parsed.queryName)
        assertEquals(DnsPacketCodec.QTYPE_A, parsed.queryType)
        assertEquals(53, parsed.destinationPort)

        val nxDns = DnsPacketCodec.buildNxDomainDnsPayload(parsed)
        assertEquals(0x83, nxDns[3].toInt() and 0xFF) // RA=1, RCODE=3 (NXDOMAIN)

        val safeIp = byteArrayOf(216.toByte(), 239.toByte(), 38, 120)
        val safeDns = DnsPacketCodec.buildARecordOverrideDnsPayload(parsed, safeIp)
        assertEquals(1, ((safeDns[6].toInt() and 0xFF) shl 8) or (safeDns[7].toInt() and 0xFF))

        val wrapped = DnsPacketCodec.wrapDnsResponse(parsed, safeDns)
        assertEquals(4, (wrapped[0].toInt() ushr 4) and 0x0F)
        assertEquals(17, wrapped[9].toInt() and 0xFF) // UDP
    }

    @Test
    fun `parses IPv6 UDP DNS query and wraps IPv6 response`() {
        val queryPacket = buildSampleIpv6DnsQueryPacket("xvideos.com")
        val parsed = DnsPacketCodec.parseDnsQuery(queryPacket)
        assertNotNull(parsed)
        parsed!!

        assertEquals(6, parsed.ipVersion)
        assertEquals("xvideos.com", parsed.queryName)

        val nxDns = DnsPacketCodec.buildNxDomainDnsPayload(parsed)
        val wrapped = DnsPacketCodec.wrapDnsResponse(parsed, nxDns)
        assertEquals(6, (wrapped[0].toInt() ushr 4) and 0x0F)
        assertEquals(17, wrapped[6].toInt() and 0xFF) // NextHeader=UDP
    }

    @Test
    fun `builds TCP RST+ACK for blocked DoT or DoH SYN attempts and ignores non-SYN`() {
        val synPacket = ByteArray(40)
        synPacket[0] = 0x45
        synPacket[3] = 40
        synPacket[9] = 6 // TCP
        synPacket[12] = 10; synPacket[13] = 88; synPacket[14] = 0; synPacket[15] = 2
        synPacket[16] = 1; synPacket[17] = 1; synPacket[18] = 1; synPacket[19] = 1
        // src port 45000 -> dst port 853
        synPacket[20] = 0xAF.toByte(); synPacket[21] = 0xC8.toByte()
        synPacket[22] = 0x03; synPacket[23] = 0x55
        synPacket[32] = 0x50
        synPacket[33] = 0x02 // SYN

        assertNull(DnsPacketCodec.parseDnsQuery(synPacket))
        val rst = DnsPacketCodec.buildTcpRstForSyn(synPacket)
        assertNotNull(rst)
        rst!!
        assertEquals(0x14, rst[33].toInt() and 0xFF) // RST + ACK
        assertEquals(853, ((rst[20].toInt() and 0xFF) shl 8) or (rst[21].toInt() and 0xFF))

        synPacket[33] = 0x10 // ACK only
        assertNull(DnsPacketCodec.buildTcpRstForSyn(synPacket))
    }

    private fun buildSampleDnsPayload(host: String): ByteArray {
        val dns = ByteArrayOutputStream()
        dns.write(byteArrayOf(0x12, 0x34, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00))
        host.split('.').forEach { label ->
            val bytes = label.toByteArray(Charsets.US_ASCII)
            dns.write(bytes.size)
            dns.write(bytes)
        }
        dns.write(0)
        dns.write(byteArrayOf(0x00, 0x01, 0x00, 0x01))
        return dns.toByteArray()
    }

    private fun buildSampleIpv4DnsQueryPacket(host: String): ByteArray {
        val dnsBytes = buildSampleDnsPayload(host)
        val udpLen = 8 + dnsBytes.size
        val totalLen = 20 + udpLen
        val pkt = ByteArray(totalLen)
        pkt[0] = 0x45
        pkt[2] = ((totalLen ushr 8) and 0xFF).toByte()
        pkt[3] = (totalLen and 0xFF).toByte()
        pkt[8] = 64
        pkt[9] = 17
        pkt[12] = 10; pkt[13] = 88; pkt[14] = 0; pkt[15] = 2
        pkt[16] = 10; pkt[17] = 88; pkt[18] = 0; pkt[19] = 1
        pkt[20] = 0xC8.toByte(); pkt[21] = 0x22
        pkt[22] = 0x00; pkt[23] = 53
        pkt[24] = ((udpLen ushr 8) and 0xFF).toByte()
        pkt[25] = (udpLen and 0xFF).toByte()
        System.arraycopy(dnsBytes, 0, pkt, 28, dnsBytes.size)
        return pkt
    }

    private fun buildSampleIpv6DnsQueryPacket(host: String): ByteArray {
        val dnsBytes = buildSampleDnsPayload(host)
        val udpLen = 8 + dnsBytes.size
        val totalLen = 40 + udpLen
        val pkt = ByteArray(totalLen)
        pkt[0] = 0x60
        pkt[4] = ((udpLen ushr 8) and 0xFF).toByte()
        pkt[5] = (udpLen and 0xFF).toByte()
        pkt[6] = 17
        pkt[7] = 64
        pkt[8] = 0xFD.toByte(); pkt[9] = 0x88.toByte(); pkt[23] = 2 // fd88::2
        pkt[24] = 0xFD.toByte(); pkt[25] = 0x88.toByte(); pkt[39] = 1 // fd88::1
        pkt[40] = 0xC8.toByte(); pkt[41] = 0x22
        pkt[42] = 0x00; pkt[43] = 53
        pkt[44] = ((udpLen ushr 8) and 0xFF).toByte()
        pkt[45] = (udpLen and 0xFF).toByte()
        System.arraycopy(dnsBytes, 0, pkt, 48, dnsBytes.size)
        return pkt
    }
}
