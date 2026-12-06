package com.ritmotu.core.protocol.atv

import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream

/** Thrown for a malformed or oversized frame. The message never contains payload bytes. */
class FrameException(message: String) : IOException(message)

/**
 * ATV v2 framing (ADR-0004): every message is a protobuf base-128 varint length followed by the
 * serialized message. Frames larger than [MAX_FRAME_BYTES] are rejected.
 */
object VarintFraming {
    const val MAX_FRAME_BYTES = 64 * 1024
    private const val SEVEN_BITS = 0x7F
    private const val CONTINUE_BIT = 0x80
    private const val MAX_VARINT_BYTES = 5
    private const val GROUP_BITS = 7

    /** Returns `varint(payload.size) ‖ payload`. */
    fun frame(payload: ByteArray): ByteArray {
        if (payload.size > MAX_FRAME_BYTES) throw FrameException("frame too large")
        val out = ByteArrayOutputStream(payload.size + MAX_VARINT_BYTES)
        var len = payload.size
        while (len > SEVEN_BITS) {
            out.write((len and SEVEN_BITS) or CONTINUE_BIT)
            len = len ushr GROUP_BITS
        }
        out.write(len)
        out.write(payload)
        return out.toByteArray()
    }

    /** Blocks until one whole frame is read and returns its payload. Partial reads are buffered. */
    fun readFrame(input: InputStream): ByteArray {
        val len = readLength(input)
        if (len !in 0..MAX_FRAME_BYTES) throw FrameException("frame too large")
        val payload = ByteArray(len)
        var off = 0
        while (off < len) {
            off += nonNegative(input.read(payload, off, len - off))
        }
        return payload
    }

    /** Reads the varint prefix; a prefix longer than [MAX_VARINT_BYTES] yields an out-of-range length. */
    private fun readLength(input: InputStream): Int {
        var len = 0
        var shift = 0
        var more = true
        while (more) {
            if (shift >= MAX_VARINT_BYTES * GROUP_BITS) return -1
            val b = nonNegative(input.read())
            len = len or ((b and SEVEN_BITS) shl shift)
            more = b and CONTINUE_BIT != 0
            shift += GROUP_BITS
        }
        return len
    }

    private fun nonNegative(n: Int): Int = if (n < 0) throw EOFException("stream closed") else n
}
