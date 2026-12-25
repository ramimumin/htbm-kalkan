package com.htbm.shield.vpn

import java.io.ByteArrayOutputStream

/**
 * Parsed metadata from an IPv4 or IPv6 UDP/53 DNS query packet captured on the TUN interface.
 */
data class ParsedDnsQuery(
    val ipVersion: Int,
    val ipHeaderLength: Int,
    val sourceIp: ByteArray,
    val destinationIp: ByteArray,
    val sourcePort: Int,
    val destinationPort: Int,
    val dnsPayload: ByteArray,
    val transactionId: Int,
    val queryName: String,
    val queryType: Int,
    val queryClass: Int,
    val questionEndOffsetInDns: Int
)

/**
 * Pure Kotlin IPv4/IPv6 UDP/DNS packet parser and response builder (plus TCP RST helper for DoT/DoH block).
 */
object DnsPacketCodec {

    private const val IP_PROTOCOL_TCP = 6
    private const val IP_PROTOCOL_UDP = 17
    private const val IPV6_HEADER_SIZE = 40
    private const val UDP_HEADER_SIZE = 8
    private const val TCP_HEADER_SIZE = 20
    private const val DNS_PORT = 53
    private const val DNS_HEADER_SIZE = 12
    const val QTYPE_A = 1
    const val QTYPE_AAAA = 28

    /**
     * Parses a raw IPv4 or IPv6 packet from the TUN stream if it is a UDP/53 DNS query; returns null otherwise.
     */
    fun parseDnsQuery(packet: ByteArray, length: Int = packet.size): ParsedDnsQuery? {
        if (length < 20 + UDP_HEADER_SIZE + DNS_HEADER_SIZE) return null
        val version = (packet[0].toInt() ushr 4) and 0x0F
        return when (version) {
            4 -> parseIpv4DnsQuery(packet, length)
            6 -> parseIpv6DnsQuery(packet, length)
            else -> null
        }
    }

    /**
     * Parses a raw IPv4 packet from the TUN stream if it is a UDP/53 DNS query; returns null otherwise.
     */
    fun parseIpv4DnsQuery(packet: ByteArray, length: Int = packet.size): ParsedDnsQuery? {
        if (length < 20 + UDP_HEADER_SIZE + DNS_HEADER_SIZE) return null

        val version = (packet[0].toInt() ushr 4) and 0x0F
        if (version != 4) return null

        val ihl = (packet[0].toInt() and 0x0F) * 4
        if (ihl < 20 || length < ihl + UDP_HEADER_SIZE + DNS_HEADER_SIZE) return null

        val protocol = packet[9].toInt() and 0xFF
        if (protocol != IP_PROTOCOL_UDP) return null

        return parseUdpDnsSection(
            ipVersion = 4,
            ipHeaderLength = ihl,
            sourceIp = packet.copyOfRange(12, 16),
            destinationIp = packet.copyOfRange(16, 20),
            packet = packet,
            length = length
        )
    }

    /**
     * Parses a raw IPv6 packet from the TUN stream if it is a UDP/53 DNS query; returns null otherwise.
     */
    fun parseIpv6DnsQuery(packet: ByteArray, length: Int = packet.size): ParsedDnsQuery? {
        if (length < IPV6_HEADER_SIZE + UDP_HEADER_SIZE + DNS_HEADER_SIZE) return null

        val version = (packet[0].toInt() ushr 4) and 0x0F
        if (version != 6) return null

        val nextHeader = packet[6].toInt() and 0xFF
        if (nextHeader != IP_PROTOCOL_UDP) return null

        return parseUdpDnsSection(
            ipVersion = 6,
            ipHeaderLength = IPV6_HEADER_SIZE,
            sourceIp = packet.copyOfRange(8, 24),
            destinationIp = packet.copyOfRange(24, 40),
            packet = packet,
            length = length
        )
    }

    private fun parseUdpDnsSection(
        ipVersion: Int,
        ipHeaderLength: Int,
        sourceIp: ByteArray,
        destinationIp: ByteArray,
        packet: ByteArray,
        length: Int
    ): ParsedDnsQuery? {
        val srcPort = readUint16(packet, ipHeaderLength)
        val dstPort = readUint16(packet, ipHeaderLength + 2)
        if (dstPort != DNS_PORT) return null

        val udpLength = readUint16(packet, ipHeaderLength + 4)
        if (udpLength < UDP_HEADER_SIZE + DNS_HEADER_SIZE) return null
        val dnsOffset = ipHeaderLength + UDP_HEADER_SIZE
        val availableDnsLength = minOf(udpLength - UDP_HEADER_SIZE, length - dnsOffset)
        if (availableDnsLength < DNS_HEADER_SIZE) return null

        val dnsPayload = packet.copyOfRange(dnsOffset, dnsOffset + availableDnsLength)
        val qdCount = readUint16(dnsPayload, 4)
        if (qdCount < 1) return null

        val parsedName = readDnsName(dnsPayload, DNS_HEADER_SIZE) ?: return null
        val nameEnd = parsedName.second
        if (nameEnd + 4 > dnsPayload.size) return null

        val qType = readUint16(dnsPayload, nameEnd)
        val qClass = readUint16(dnsPayload, nameEnd + 2)

        return ParsedDnsQuery(
            ipVersion = ipVersion,
            ipHeaderLength = ipHeaderLength,
            sourceIp = sourceIp,
            destinationIp = destinationIp,
            sourcePort = srcPort,
            destinationPort = dstPort,
            dnsPayload = dnsPayload,
            transactionId = readUint16(dnsPayload, 0),
            queryName = parsedName.first,
            queryType = qType,
            queryClass = qClass,
            questionEndOffsetInDns = nameEnd + 4
        )
    }

    /**
     * Builds an NXDOMAIN DNS response payload for a blocked domain.
     */
    fun buildNxDomainDnsPayload(query: ParsedDnsQuery): ByteArray {
        val questionSection = query.dnsPayload.copyOfRange(0, query.questionEndOffsetInDns)
        val out = questionSection.copyOf()
        val rdBit = query.dnsPayload[2].toInt() and 0x01
        out[2] = (0x80 or rdBit).toByte()
        out[3] = 0x83.toByte() // RA=1, RCODE=3 (NXDOMAIN)
        writeUint16(out, 4, 1)
        writeUint16(out, 6, 0)
        writeUint16(out, 8, 0)
        writeUint16(out, 10, 0)
        return out
    }

    /**
     * Builds an A-record DNS response payload pointing the queried host to [ipv4Address] (e.g. SafeSearch).
     */
    fun buildARecordOverrideDnsPayload(
        query: ParsedDnsQuery,
        ipv4Address: ByteArray,
        ttlSeconds: Int = 300
    ): ByteArray {
        require(ipv4Address.size == 4) { "IPv4 address must be 4 bytes" }
        val questionBytes = query.dnsPayload.copyOfRange(DNS_HEADER_SIZE, query.questionEndOffsetInDns)

        val baos = ByteArrayOutputStream(DNS_HEADER_SIZE + questionBytes.size + 16)
        val header = ByteArray(DNS_HEADER_SIZE)
        writeUint16(header, 0, query.transactionId)
        val rdBit = query.dnsPayload[2].toInt() and 0x01
        header[2] = (0x80 or rdBit).toByte()
        header[3] = 0x80.toByte() // RA=1, RCODE=0 (NOERROR)
        writeUint16(header, 4, 1) // QDCOUNT=1
        writeUint16(header, 6, 1) // ANCOUNT=1
        baos.write(header)
        baos.write(questionBytes)

        val answer = ByteArray(16)
        writeUint16(answer, 0, 0xC00C)
        writeUint16(answer, 2, QTYPE_A)
        writeUint16(answer, 4, 1) // CLASS IN
        writeUint32(answer, 6, ttlSeconds.toLong())
        writeUint16(answer, 10, 4) // RDLENGTH = 4
        System.arraycopy(ipv4Address, 0, answer, 12, 4)
        baos.write(answer)

        return baos.toByteArray()
    }

    /**
     * Wraps a DNS response payload into a matching IPv4 or IPv6 UDP packet addressed back to the sender.
     */
    fun wrapDnsResponse(query: ParsedDnsQuery, dnsResponse: ByteArray): ByteArray {
        return if (query.ipVersion == 6) {
            wrapDnsResponseAsIpv6Udp(query, dnsResponse)
        } else {
            wrapDnsResponseAsIpv4Udp(query, dnsResponse)
        }
    }

    /**
     * Wraps a DNS response payload into a complete IPv4 + UDP packet addressed back to the original sender.
     */
    fun wrapDnsResponseAsIpv4Udp(query: ParsedDnsQuery, dnsResponse: ByteArray): ByteArray {
        val ipHeaderSize = 20
        val udpLength = UDP_HEADER_SIZE + dnsResponse.size
        val totalLength = ipHeaderSize + udpLength
        val packet = ByteArray(totalLength)

        packet[0] = 0x45.toByte()
        packet[1] = 0x00
        writeUint16(packet, 2, totalLength)
        writeUint16(packet, 4, query.transactionId)
        writeUint16(packet, 6, 0x4000)
        packet[8] = 64
        packet[9] = IP_PROTOCOL_UDP.toByte()
        System.arraycopy(query.destinationIp, 0, packet, 12, 4)
        System.arraycopy(query.sourceIp, 0, packet, 16, 4)
        writeUint16(packet, 10, computeIpv4Checksum(packet, 0, ipHeaderSize))

        writeUint16(packet, ipHeaderSize, query.destinationPort)
        writeUint16(packet, ipHeaderSize + 2, query.sourcePort)
        writeUint16(packet, ipHeaderSize + 4, udpLength)
        System.arraycopy(dnsResponse, 0, packet, ipHeaderSize + UDP_HEADER_SIZE, dnsResponse.size)

        val udpChecksum = computeTransportChecksum(
            isIpv6 = false,
            protocol = IP_PROTOCOL_UDP,
            srcIp = query.destinationIp,
            dstIp = query.sourceIp,
            segment = packet,
            segmentOffset = ipHeaderSize,
            segmentLength = udpLength,
            checksumFieldRelativeOffset = 6
        )
        writeUint16(packet, ipHeaderSize + 6, if (udpChecksum == 0) 0xFFFF else udpChecksum)
        return packet
    }

    /**
     * Wraps a DNS response payload into a complete IPv6 + UDP packet addressed back to the original sender.
     */
    fun wrapDnsResponseAsIpv6Udp(query: ParsedDnsQuery, dnsResponse: ByteArray): ByteArray {
        val udpLength = UDP_HEADER_SIZE + dnsResponse.size
        val totalLength = IPV6_HEADER_SIZE + udpLength
        val packet = ByteArray(totalLength)

        packet[0] = 0x60.toByte() // Version 6
        writeUint16(packet, 4, udpLength)
        packet[6] = IP_PROTOCOL_UDP.toByte()
        packet[7] = 64 // Hop limit
        System.arraycopy(query.destinationIp, 0, packet, 8, 16)
        System.arraycopy(query.sourceIp, 0, packet, 24, 16)

        writeUint16(packet, IPV6_HEADER_SIZE, query.destinationPort)
        writeUint16(packet, IPV6_HEADER_SIZE + 2, query.sourcePort)
        writeUint16(packet, IPV6_HEADER_SIZE + 4, udpLength)
        System.arraycopy(dnsResponse, 0, packet, IPV6_HEADER_SIZE + UDP_HEADER_SIZE, dnsResponse.size)

        val udpChecksum = computeTransportChecksum(
            isIpv6 = true,
            protocol = IP_PROTOCOL_UDP,
            srcIp = query.destinationIp,
            dstIp = query.sourceIp,
            segment = packet,
            segmentOffset = IPV6_HEADER_SIZE,
            segmentLength = udpLength,
            checksumFieldRelativeOffset = 6
        )
        writeUint16(packet, IPV6_HEADER_SIZE + 6, if (udpChecksum == 0) 0xFFFF else udpChecksum)
        return packet
    }

    /**
     * Builds an immediate TCP RST+ACK packet for blocked DoT (853) / DoH (443) SYN attempts
     * so browsers fall back to the filtered VPN DNS immediately instead of hanging.
     */
    fun buildTcpRstForSyn(packet: ByteArray, length: Int = packet.size): ByteArray? {
        if (length < 40) return null
        val version = (packet[0].toInt() ushr 4) and 0x0F

        val ipHeaderLen: Int
        val protocol: Int
        val srcIp: ByteArray
        val dstIp: ByteArray
        if (version == 4) {
            ipHeaderLen = (packet[0].toInt() and 0x0F) * 4
            if (ipHeaderLen < 20 || length < ipHeaderLen + TCP_HEADER_SIZE) return null
            protocol = packet[9].toInt() and 0xFF
            srcIp = packet.copyOfRange(12, 16)
            dstIp = packet.copyOfRange(16, 20)
        } else if (version == 6) {
            ipHeaderLen = IPV6_HEADER_SIZE
            if (length < IPV6_HEADER_SIZE + TCP_HEADER_SIZE) return null
            protocol = packet[6].toInt() and 0xFF
            srcIp = packet.copyOfRange(8, 24)
            dstIp = packet.copyOfRange(24, 40)
        } else {
            return null
        }

        if (protocol != IP_PROTOCOL_TCP) return null
        val flags = packet[ipHeaderLen + 13].toInt() and 0xFF
        val isSynOnly = (flags and 0x02) != 0 && (flags and 0x04) == 0 && (flags and 0x10) == 0
        if (!isSynOnly) return null

        val srcPort = readUint16(packet, ipHeaderLen)
        val dstPort = readUint16(packet, ipHeaderLen + 2)
        val seqNum = readUint32(packet, ipHeaderLen + 4)

        val outIpHeaderLen = if (version == 6) IPV6_HEADER_SIZE else 20
        val out = ByteArray(outIpHeaderLen + TCP_HEADER_SIZE)

        if (version == 6) {
            out[0] = 0x60.toByte()
            writeUint16(out, 4, TCP_HEADER_SIZE)
            out[6] = IP_PROTOCOL_TCP.toByte()
            out[7] = 64
            System.arraycopy(dstIp, 0, out, 8, 16)
            System.arraycopy(srcIp, 0, out, 24, 16)
        } else {
            out[0] = 0x45.toByte()
            writeUint16(out, 2, out.size)
            writeUint16(out, 6, 0x4000)
            out[8] = 64
            out[9] = IP_PROTOCOL_TCP.toByte()
            System.arraycopy(dstIp, 0, out, 12, 4)
            System.arraycopy(srcIp, 0, out, 16, 4)
            writeUint16(out, 10, computeIpv4Checksum(out, 0, outIpHeaderLen))
        }

        writeUint16(out, outIpHeaderLen, dstPort)
        writeUint16(out, outIpHeaderLen + 2, srcPort)
        writeUint32(out, outIpHeaderLen + 4, 0L)
        writeUint32(out, outIpHeaderLen + 8, (seqNum + 1L) and 0xFFFF_FFFFL)
        out[outIpHeaderLen + 12] = 0x50.toByte() // Data offset = 5 (20 bytes)
        out[outIpHeaderLen + 13] = 0x14.toByte() // RST + ACK
        val tcpChecksum = computeTransportChecksum(
            isIpv6 = version == 6,
            protocol = IP_PROTOCOL_TCP,
            srcIp = dstIp,
            dstIp = srcIp,
            segment = out,
            segmentOffset = outIpHeaderLen,
            segmentLength = TCP_HEADER_SIZE,
            checksumFieldRelativeOffset = 16
        )
        writeUint16(out, outIpHeaderLen + 16, tcpChecksum)
        return out
    }

    private fun readDnsName(dns: ByteArray, startOffset: Int): Pair<String, Int>? {
        val labels = ArrayList<String>()
        var offset = startOffset
        var guard = 0
        while (offset < dns.size && guard++ < 128) {
            val len = dns[offset].toInt() and 0xFF
            if (len == 0) {
                return labels.joinToString(".") to (offset + 1)
            }
            if ((len and 0xC0) != 0) return null
            offset += 1
            if (offset + len > dns.size) return null
            labels.add(String(dns, offset, len, Charsets.US_ASCII))
            offset += len
        }
        return null
    }

    private fun computeIpv4Checksum(buf: ByteArray, offset: Int, length: Int): Int {
        var sum = 0L
        var i = offset
        while (i < offset + length) {
            sum += readUint16(buf, i)
            i += 2
        }
        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        return sum.inv().toInt() and 0xFFFF
    }

    private fun computeTransportChecksum(
        isIpv6: Boolean,
        protocol: Int,
        srcIp: ByteArray,
        dstIp: ByteArray,
        segment: ByteArray,
        segmentOffset: Int,
        segmentLength: Int,
        checksumFieldRelativeOffset: Int
    ): Int {
        var sum = 0L
        var ipIdx = 0
        while (ipIdx < srcIp.size) {
            sum += readUint16(srcIp, ipIdx)
            sum += readUint16(dstIp, ipIdx)
            ipIdx += 2
        }
        if (isIpv6) {
            sum += (segmentLength ushr 16) and 0xFFFF
            sum += segmentLength and 0xFFFF
            sum += protocol
        } else {
            sum += protocol
            sum += segmentLength
        }

        var i = 0
        while (i + 1 < segmentLength) {
            if (i != checksumFieldRelativeOffset) {
                sum += readUint16(segment, segmentOffset + i)
            }
            i += 2
        }
        if (segmentLength % 2 != 0) {
            sum += (segment[segmentOffset + segmentLength - 1].toInt() and 0xFF) shl 8
        }

        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        return sum.inv().toInt() and 0xFFFF
    }

    private fun readUint16(buf: ByteArray, offset: Int): Int {
        return ((buf[offset].toInt() and 0xFF) shl 8) or (buf[offset + 1].toInt() and 0xFF)
    }

    private fun readUint32(buf: ByteArray, offset: Int): Long {
        return ((buf[offset].toLong() and 0xFF) shl 24) or
            ((buf[offset + 1].toLong() and 0xFF) shl 16) or
            ((buf[offset + 2].toLong() and 0xFF) shl 8) or
            (buf[offset + 3].toLong() and 0xFF)
    }

    private fun writeUint16(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 1] = (value and 0xFF).toByte()
    }

    private fun writeUint32(buf: ByteArray, offset: Int, value: Long) {
        buf[offset] = ((value ushr 24) and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 3] = (value and 0xFF).toByte()
    }
}
