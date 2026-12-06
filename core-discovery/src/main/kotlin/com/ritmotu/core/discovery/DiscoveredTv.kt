package com.ritmotu.core.discovery

import com.ritmotu.core.data.connection.TvPlatform

/**
 * A TV found on the LAN. [toString] leaves out [host] so the address never reaches a log by accident.
 *
 * @property name the advertised service name, for display only.
 * @property host the resolved address; the deduplication key.
 * @property platform the TV family, taken from the service type.
 */
data class DiscoveredTv(val name: String, val host: String, val platform: TvPlatform) {
    override fun toString(): String = "DiscoveredTv(name=$name, platform=$platform)"
}
