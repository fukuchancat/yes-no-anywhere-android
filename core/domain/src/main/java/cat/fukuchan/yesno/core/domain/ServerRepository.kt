package cat.fukuchan.yesno.core.domain

import kotlinx.coroutines.flow.StateFlow

interface ServerRepository {
    val fingerprint: String
    val serverState: StateFlow<ServerState>
    val logs: StateFlow<List<String>>

    fun start()

    fun stop()

    fun clearLogs()
}
