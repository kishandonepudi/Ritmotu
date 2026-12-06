package com.ritmotu.core.protocol.atv

import com.google.protobuf.ByteString
import com.ritmotu.core.protocol.atv.proto.CodeEncoding
import com.ritmotu.core.protocol.atv.proto.CodeFormat
import com.ritmotu.core.protocol.atv.proto.PairingConfiguration
import com.ritmotu.core.protocol.atv.proto.PairingEnvelope
import com.ritmotu.core.protocol.atv.proto.PairingOption
import com.ritmotu.core.protocol.atv.proto.PairingRequest
import com.ritmotu.core.protocol.atv.proto.PairingRole
import com.ritmotu.core.protocol.atv.proto.PairingSecret
import com.ritmotu.core.protocol.atv.proto.PairingStatus

/** Builds the four client → TV pairing envelopes of ADR-0004. Pure, so golden-byte tests cover them. */
object PairingMessages {
    const val PROTOCOL_VERSION = 2
    const val CLIENT_NAME = "Ritmotu"
    const val SERVICE_NAME = "ritmotu"

    private val hexCode: CodeFormat = CodeFormat.newBuilder()
        .setEncoding(CodeEncoding.CODE_ENCODING_HEXADECIMAL)
        .setSymbolLength(PairingHash.CODE_LENGTH)
        .build()

    fun request(): PairingEnvelope = envelope().setRequest(
        PairingRequest.newBuilder().setServiceName(SERVICE_NAME).setClientName(CLIENT_NAME),
    ).build()

    fun option(): PairingEnvelope = envelope().setOption(
        PairingOption.newBuilder().addInputFormats(hexCode).setPreferredRole(PairingRole.PAIRING_ROLE_INPUT),
    ).build()

    fun configuration(): PairingEnvelope = envelope().setConfiguration(
        PairingConfiguration.newBuilder().setFormat(hexCode).setClientRole(PairingRole.PAIRING_ROLE_INPUT),
    ).build()

    fun secret(secret: ByteArray): PairingEnvelope =
        envelope().setSecret(PairingSecret.newBuilder().setSecret(ByteString.copyFrom(secret))).build()

    private fun envelope() = PairingEnvelope.newBuilder()
        .setProtocolVersion(PROTOCOL_VERSION)
        .setStatus(PairingStatus.PAIRING_STATUS_OK)
}
