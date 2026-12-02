package org.zerolink.protocol

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32

data class ParsedFrameHeader(
    val packetType: Int,
    val payloadLength: Int,
    val sequence: Long
)

/** Validates the shared 20-byte wire header before either transport handles a payload. */
object FrameHeaderValidator {
    const val HEADER_SIZE = 20
    const val MAGIC = 0x5A4C
    const val PROTOCOL_VERSION = 0x01
    const val MAX_PAYLOAD_SIZE = 16 * 1024 * 1024

    fun parse(headerBytes: ByteArray): ParsedFrameHeader? {
        if (headerBytes.size < HEADER_SIZE) return null

        val header = ByteBuffer.wrap(headerBytes, 0, HEADER_SIZE).order(ByteOrder.BIG_ENDIAN)
        val magic = header.short.toInt() and 0xFFFF
        val version = header.get().toInt() and 0xFF
        val packetType = header.get().toInt() and 0xFF
        val payloadLength = header.int
        val sequence = header.long
        val expectedCrc = header.int.toLong() and 0xFFFF_FFFFL

        if (magic != MAGIC || version != PROTOCOL_VERSION) return null
        if (packetType !in 0x01..0x0E) return null
        if (payloadLength !in 0..MAX_PAYLOAD_SIZE) return null

        val crc = CRC32().apply { update(headerBytes, 0, 16) }.value
        if (crc != expectedCrc) return null

        return ParsedFrameHeader(packetType, payloadLength, sequence)
    }
}
