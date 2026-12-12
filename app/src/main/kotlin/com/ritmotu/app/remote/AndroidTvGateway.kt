package com.ritmotu.app.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.core.content.edit
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.TvConnection
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import com.ritmotu.core.discovery.TvDiscovery
import com.ritmotu.core.protocol.adb.AdbKeyStore
import com.ritmotu.core.protocol.adb.AdbTvConnection
import com.ritmotu.core.protocol.atv.AtvClientInfo
import com.ritmotu.core.protocol.atv.AtvPairing
import com.ritmotu.core.protocol.atv.AtvTvConnection
import com.ritmotu.core.protocol.atv.ClientIdentity
import com.ritmotu.core.protocol.atv.TinkServerPinStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** The real [TvGateway]: NSD discovery, ATV v2 for Android TV / Google TV, ADB for Fire TV. */
@Singleton
class AndroidTvGateway @Inject constructor(@ApplicationContext private val context: Context) : TvGateway {
    private val discovery by lazy { TvDiscovery.create(context) }
    private val identity by lazy { ClientIdentity() }
    private val pins by lazy { TinkServerPinStore(context) }
    private val adbKeys by lazy { AdbKeyStore(context.filesDir) }
    private val pairing by lazy { AtvPairing(identity, pins) }
    private val info by lazy {
        val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        AtvClientInfo(Build.MODEL, Build.MANUFACTURER, version)
    }

    override fun scan(): Flow<List<DiscoveredTv>> = discovery.scan()

    override fun lanAvailable(): Flow<Boolean> = callbackFlow {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val up = mutableSetOf<Network>()
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    synchronized(up) { up += network }
                    trySend(true)
                }

                override fun onLost(network: Network) {
                    val any = synchronized(up) {
                        up -= network
                        up.isNotEmpty()
                    }
                    trySend(any)
                }
            }
        val request =
            NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
                // A home LAN with no internet still reaches the TV.
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
        // No callback before the first network appears, so start from "no LAN".
        trySend(false)
        manager.registerNetworkCallback(request, callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    override fun connection(tv: SavedTv): TvConnection = when (tv.platform) {
        TvPlatform.ANDROID_TV -> AtvTvConnection(tv.id, tv.host, identity, pins, info)
        TvPlatform.FIRE_TV -> AdbTvConnection(tv.host, adbKeys)
    }

    override suspend fun startPairing(host: String): ConnectionError? = pairing.start(host)

    override suspend fun submitCode(deviceId: String, code: String): ConnectionError? =
        pairing.submitCode(deviceId, code)

    override fun cancelPairing() = pairing.close()
}

/** [SavedTvStore] in private prefs (excluded from backup by `data_extraction_rules.xml`). */
@Singleton
class PrefsSavedTvStore @Inject constructor(@ApplicationContext context: Context) : SavedTvStore {
    private val prefs = context.getSharedPreferences("ritmotu_saved_tv", Context.MODE_PRIVATE)

    override fun last(): SavedTv? {
        val id = prefs.getString(KEY_ID, null)
        val host = prefs.getString(KEY_HOST, null)
        val platform = runCatching { TvPlatform.valueOf(prefs.getString(KEY_PLATFORM, "").orEmpty()) }.getOrNull()
        return if (id == null || host == null || platform == null) {
            null
        } else {
            SavedTv(id, prefs.getString(KEY_NAME, null) ?: host, host, platform)
        }
    }

    override fun idFor(host: String, platform: TvPlatform): String =
        last()?.takeIf { it.host == host && it.platform == platform }?.id ?: UUID.randomUUID().toString()

    override fun save(tv: SavedTv) {
        prefs.edit {
            putString(KEY_ID, tv.id)
            putString(KEY_NAME, tv.name)
            putString(KEY_HOST, tv.host)
            putString(KEY_PLATFORM, tv.platform.name)
        }
    }

    private companion object {
        const val KEY_ID = "id"
        const val KEY_NAME = "name"
        const val KEY_HOST = "host"
        const val KEY_PLATFORM = "platform"
    }
}
