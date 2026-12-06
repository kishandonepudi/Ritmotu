package com.ritmotu.core.protocol.atv

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.EOFException
import java.math.BigInteger
import java.security.interfaces.RSAPublicKey

/** Golden bytes for ATV v2 framing, pairing envelopes and the pairing hash (ADR-0004). */
class PairingGoldenBytesTest {
    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private fun key(n: Long, e: Long) = object : RSAPublicKey {
        override fun getModulus() = BigInteger.valueOf(n)
        override fun getPublicExponent() = BigInteger.valueOf(e)
        override fun getAlgorithm() = "RSA"
        override fun getFormat() = "X.509"
        override fun getEncoded() = ByteArray(0)
    }

    private val client = key(0xC0FFEE01, 65_537)
    private val server = key(0xBADC0DE5, 3)

    @Test fun `length prefixes are base-128 varints`() {
        mapOf(0 to "00", 127 to "7f", 128 to "8001", 300 to "ac02").forEach { (len, prefix) ->
            val framed = VarintFraming.frame(ByteArray(len))
            assertArrayEquals(hex(prefix), framed.copyOf(prefix.length / 2))
            assertArrayEquals(ByteArray(len), VarintFraming.readFrame(ByteArrayInputStream(framed)))
        }
    }

    @Test(expected = FrameException::class)
    fun `frames over 64 KiB are rejected`() {
        VarintFraming.readFrame(ByteArrayInputStream(hex("8180040000")))
    }

    @Test(expected = EOFException::class)
    fun `truncated frame fails`() {
        VarintFraming.readFrame(ByteArrayInputStream(hex("0301")))
    }

    @Test fun `option envelope golden bytes`() {
        assertArrayEquals(
            hex("10" + "0802" + "10c801" + "a20108" + "0a0408031006" + "1801"),
            VarintFraming.frame(PairingMessages.option().toByteArray()),
        )
    }

    @Test fun `configuration envelope golden bytes`() {
        assertArrayEquals(
            hex("10" + "0802" + "10c801" + "f20108" + "0a0408031006" + "1001"),
            VarintFraming.frame(PairingMessages.configuration().toByteArray()),
        )
    }

    @Test fun `request envelope golden bytes`() {
        val body = "0a07" + "7269746d6f7475" + "1207" + "5269746d6f7475"
        assertArrayEquals(
            hex("19" + "0802" + "10c801" + "5212" + body),
            VarintFraming.frame(PairingMessages.request().toByteArray()),
        )
    }

    @Test fun `secret envelope golden bytes`() {
        val secret = ByteArray(32) { it.toByte() }
        val expected = "2a" + "0802" + "10c801" + "c20222" + "0a20" + secret.joinToString("") { "%02x".format(it) }
        assertArrayEquals(hex(expected), VarintFraming.frame(PairingMessages.secret(secret).toByteArray()))
    }

    @Test fun `pairing hash matches golden digest and strips sign bytes`() {
        val expected = hex("7d761e68ff2a8a726642488e24a0ee934e3211808cd0db9fb75dd69fe3615b76")
        assertArrayEquals(expected, PairingHash.secretFor(client, server, "7dabcd"))
        assertArrayEquals(expected, PairingHash.secretFor(client, server, "7DABCD"))
    }

    @Test fun `first-byte check rejects a wrong code`() {
        assertNull(PairingHash.secretFor(client, server, "7eabcd"))
        assertNull(PairingHash.secretFor(client, server, "7dabce"))
    }

    @Test fun `malformed codes are rejected`() {
        listOf("", "7dabc", "7dabcd0", "7dabcz").forEach { assertNull(PairingHash.secretFor(client, server, it)) }
    }
}
