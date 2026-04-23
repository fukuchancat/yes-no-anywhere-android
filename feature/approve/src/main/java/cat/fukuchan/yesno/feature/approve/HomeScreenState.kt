package cat.fukuchan.yesno.feature.approve

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cat.fukuchan.yesno.core.domain.ApprovalRepository
import cat.fukuchan.yesno.core.domain.Joke
import cat.fukuchan.yesno.core.domain.JokeRepository
import cat.fukuchan.yesno.core.domain.NetworkRepository
import cat.fukuchan.yesno.core.domain.PendingApproval
import cat.fukuchan.yesno.core.domain.ServerManager
import cat.fukuchan.yesno.core.domain.ServerRepository
import cat.fukuchan.yesno.core.domain.ServerState
import org.koin.compose.koinInject

@Stable
interface HomeScreenState {
    val serverState: ServerState
    val pendingApproval: PendingApproval?
    val deviceIp: String?
    val fingerprint: String
    val joke: Joke?
    fun onToggleServer()
    fun onApprove()
    fun onReject()
    fun onNextJoke()
    fun onNavigateToLogs()
    fun onNavigateToQrCode()
}

@Composable
fun rememberHomeScreenState(
    serverManager: ServerManager = koinInject(),
    serverRepository: ServerRepository = koinInject(),
    approvalRepository: ApprovalRepository = koinInject(),
    jokeRepository: JokeRepository = koinInject(),
    networkRepository: NetworkRepository = koinInject(),
    onNavigateToLogs: () -> Unit,
    onNavigateToQrCode: () -> Unit,
): HomeScreenState {
    val serverState =
        serverRepository.serverState.collectAsStateWithLifecycle(
            initialValue = ServerState.Stopped
        )
    val pendingApproval =
        approvalRepository.pendingApproval.collectAsStateWithLifecycle(initialValue = null)
    val deviceIp = networkRepository.deviceIp.collectAsStateWithLifecycle()
    val jokeState = remember { mutableStateOf(jokeRepository.random()) }

    return remember {
        HomeScreenStateImpl(
            serverStateState = serverState,
            pendingApprovalState = pendingApproval,
            deviceIpState = deviceIp,
            fingerprint = serverRepository.fingerprint,
            jokeState = jokeState,
            jokeRepository = jokeRepository,
            serverManager = serverManager,
            approvalRepository = approvalRepository,
            onNavigateToLogs = onNavigateToLogs,
            onNavigateToQrCode = onNavigateToQrCode,
        )
    }
}

private class HomeScreenStateImpl(
    serverStateState: State<ServerState>,
    pendingApprovalState: State<PendingApproval?>,
    deviceIpState: State<String?>,
    override val fingerprint: String,
    private val jokeState: MutableState<Joke?>,
    private val jokeRepository: JokeRepository,
    private val serverManager: ServerManager,
    private val approvalRepository: ApprovalRepository,
    private val onNavigateToLogs: () -> Unit,
    private val onNavigateToQrCode: () -> Unit,
) : HomeScreenState {
    override val serverState: ServerState by serverStateState
    override val pendingApproval: PendingApproval? by pendingApprovalState
    override val deviceIp: String? by deviceIpState
    override val joke: Joke? by jokeState

    override fun onNextJoke() {
        jokeState.value = jokeRepository.random()
    }

    override fun onToggleServer() {
        if (serverState is ServerState.Running) serverManager.stop() else serverManager.start()
    }

    override fun onApprove() = approvalRepository.respond("yes")
    override fun onReject() = approvalRepository.respond("no")
    override fun onNavigateToLogs() = onNavigateToLogs.invoke()
    override fun onNavigateToQrCode() = onNavigateToQrCode.invoke()
}
