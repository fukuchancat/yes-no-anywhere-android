package cat.fukuchan.yesno.core.domain

sealed class ServerState {
    data object Stopped : ServerState()

    data class Running(val port: Int) : ServerState()

    data class Error(val message: String) : ServerState()
}
