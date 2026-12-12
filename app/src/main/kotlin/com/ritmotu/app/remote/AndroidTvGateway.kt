package com.ritmotu.app.remote

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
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

    override fun forget(tv: SavedTv) {
        if (tv.platform == TvPlatform.ANDROID_TV) pins.remove(tv.id)
    }

    // Clears files, prefs, databases and this app's Keystore keys, then the system ends the process.
    override fun clearAllData(): Boolean =
        context.getSystemService(ActivityManager::class.java).clearApplicationUserData()
}
