package cat.fukuchan.yesno.data.server

import cat.fukuchan.yesno.core.domain.ApprovalRepository
import cat.fukuchan.yesno.core.domain.ApprovalRequest
import cat.fukuchan.yesno.core.domain.ApprovalResponse
import cat.fukuchan.yesno.core.domain.ServerRepository
import cat.fukuchan.yesno.core.domain.ServerState
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.applicationEnvironment
import io.ktor.server.engine.embeddedServer
import io.ktor.server.engine.sslConnector
import io.ktor.server.netty.Netty
import io.ktor.server.netty.NettyApplicationEngine
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Singleton
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Singleton(binds = [ServerRepository::class])
internal class LoopbackServer(
    private val approvalRepository: ApprovalRepository,
    private val keyStoreManager: KeyStoreManager,
) : ServerRepository {

    private val port: Int = 8443

    override val fingerprint: String by lazy { keyStoreManager.getOrGenerateFingerprint() }
    private var server: EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration>? =
        null

    private val _serverState = MutableStateFlow<ServerState>(ServerState.Stopped)
    override val serverState: StateFlow<ServerState> = _serverState.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    override val logs: StateFlow<List<String>> = _logs.asStateFlow()

    override fun start() {
        if (server != null) {
            addLog("サーバーは既に起動中です")
            return
        }

        try {
server =
    embeddedServer(
        Netty,
        applicationEnvironment { },
        configure = {
            sslConnector(
                keyStore = keyStoreManager.getOrGenerateKeyStore(),
                keyAlias = keyStoreManager.alias,
                keyStorePassword = { charArrayOf() },
                privateKeyPassword = { charArrayOf() },
            ) {
                port = this@LoopbackServer.port
                host = "0.0.0.0"
            }
        },
    ) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }

        routing {
            get("/") {
                val clientIp = call.request.local.remoteHost
                addLog("リクエスト受信: GET / from $clientIp")
                call.respondText(
                    "Yes-No Anywhere Server is running!\nRequest received from $clientIp",
                    ContentType.Text.Plain,
                )
            }

            post("/approve") {
                val clientIp = call.request.local.remoteHost
                val request = call.receive<ApprovalRequest>()
                addLog("承認リクエスト: ${request.toolName} from $clientIp")

                val decision = approvalRepository.requestApproval(request)
                addLog("承認結果: $decision (${request.toolName})")

                call.respond(ApprovalResponse(decision = decision))
            }
        }
    }

server?.start(wait = false)
            _serverState.value = ServerState.Running(port)
            addLog("サーバー起動: https://0.0.0.0:$port")
        } catch (e: Exception) {
            val errorMsg =
                when {
                    e.message?.contains("EPERM") == true ->
                        "EPERM: ACCESS_LOCAL_NETWORK パーミッションがありません"
                    e.message?.contains("Address already in use") == true ->
                        "ポート $port は既に使用中です"
                    else -> "サーバーエラー: ${e.message}"
                }
            _serverState.value = ServerState.Error(errorMsg)
            addLog(errorMsg)
        }
    }

    override fun stop() {
        approvalRepository.rejectAll()
        server?.stop(1000, 2000)
        server = null
        _serverState.value = ServerState.Stopped
        addLog("サーバー停止")
    }

    override fun clearLogs() {
        _logs.value = emptyList()
    }

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    private fun addLog(message: String) {
        val timestamp = LocalTime.now().format(timeFormatter)
        _logs.value = _logs.value + "[$timestamp] $message"
    }
}
