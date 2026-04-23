package cat.fukuchan.yesno.feature.log

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cat.fukuchan.yesno.core.domain.ServerRepository
import org.koin.compose.koinInject

@Stable
interface LogScreenState {
    val logs: List<String>
    fun onClearLogs()
    fun onBack()
}

@Composable
fun rememberLogScreenState(
    serverRepository: ServerRepository = koinInject(),
    onBack: () -> Unit,
): LogScreenState {
    val logs = serverRepository.logs
        .collectAsStateWithLifecycle(initialValue = emptyList())

    return remember {
        LogScreenStateImpl(
            logsState = logs,
            serverRepository = serverRepository,
            onBack = onBack,
        )
    }
}

private class LogScreenStateImpl(
    logsState: State<List<String>>,
    private val serverRepository: ServerRepository,
    private val onBack: () -> Unit,
) : LogScreenState {
    override val logs: List<String> by logsState
    override fun onClearLogs() = serverRepository.clearLogs()
    override fun onBack() = onBack.invoke()
}
