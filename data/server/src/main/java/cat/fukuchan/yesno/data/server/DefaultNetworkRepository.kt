package cat.fukuchan.yesno.data.server

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import cat.fukuchan.yesno.core.domain.NetworkRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.Singleton
import java.net.NetworkInterface

@Singleton(binds = [NetworkRepository::class])
internal class DefaultNetworkRepository(private val context: Context) : NetworkRepository {

    override val deviceIp: StateFlow<String?> =
        observeDeviceIp()
            .stateIn(
                scope = CoroutineScope(Dispatchers.Default + SupervisorJob()),
                started = SharingStarted.Lazily,
                initialValue = null,
            )

    private fun observeDeviceIp() = callbackFlow {
        trySend(currentDeviceIp())

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onLinkPropertiesChanged(
                    network: Network,
                    linkProperties: LinkProperties,
                ) {
                    trySend(currentDeviceIp())
                }

                override fun onLost(network: Network) {
                    trySend(currentDeviceIp())
                }
            }
        cm.registerDefaultNetworkCallback(callback)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }

    private fun currentDeviceIp(): String? =
        try {
            NetworkInterface.getNetworkInterfaces()
                ?.toList()
                ?.flatMap { it.inetAddresses.toList() }
                ?.firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains('.') == true }
                ?.hostAddress
        } catch (_: Exception) {
            null
        }
}
