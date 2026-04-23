package cat.fukuchan.yesno.feature.qrcode

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cat.fukuchan.yesno.core.domain.NetworkRepository
import cat.fukuchan.yesno.core.domain.ServerRepository
import cat.fukuchan.yesno.core.domain.ServerState
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.compose.koinInject

@Stable
interface QrCodeScreenState {
    val connectionUrl: String?
    val fingerprintDisplay: String?
    val qrBitmap: Bitmap?
    fun onBack()
}

@Composable
fun rememberQrCodeScreenState(
    serverRepository: ServerRepository = koinInject(),
    networkRepository: NetworkRepository = koinInject(),
    onBack: () -> Unit,
): QrCodeScreenState {
    val serverState =
        serverRepository.serverState.collectAsStateWithLifecycle(
            initialValue = ServerState.Stopped
        )
    val deviceIp = networkRepository.deviceIp.collectAsStateWithLifecycle()
    return remember {
        QrCodeScreenStateImpl(
            serverStateState = serverState,
            deviceIpState = deviceIp,
            fingerprint = serverRepository.fingerprint,
            onBack = onBack,
        )
    }
}

private class QrCodeScreenStateImpl(
    serverStateState: State<ServerState>,
    deviceIpState: State<String?>,
    private val fingerprint: String,
    private val onBack: () -> Unit,
) : QrCodeScreenState {
    private val serverState: ServerState by serverStateState
    private val deviceIp: String? by deviceIpState

    override val connectionUrl: String? by
        derivedStateOf {
            val running = serverState as? ServerState.Running ?: return@derivedStateOf null
            deviceIp?.let { "https://$it:${running.port}" }
        }

    override val fingerprintDisplay: String?
        get() = if (serverState is ServerState.Running) "sha256:$fingerprint" else null

    override val qrBitmap: Bitmap? by
        derivedStateOf {
            val running = serverState as? ServerState.Running ?: return@derivedStateOf null
            val ip = deviceIp ?: return@derivedStateOf null
            val payload =
                ConnectionPayload(
                    host = ip,
                    port = running.port,
                    fingerprint = "sha256:$fingerprint",
                )
            generateQrBitmap(Json.encodeToString(payload))
        }

    override fun onBack() = onBack.invoke()

    @Serializable
    private data class ConnectionPayload(
        val host: String,
        val port: Int,
        val fingerprint: String,
    )

    private fun generateQrBitmap(content: String): Bitmap {
        val hints = mapOf(EncodeHintType.MARGIN to 2)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512, hints)
        val w = matrix.width
        val h = matrix.height
        val pixels =
            IntArray(w * h) { i ->
                if (matrix.get(i % w, i / w)) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.RGB_565)
    }
}
