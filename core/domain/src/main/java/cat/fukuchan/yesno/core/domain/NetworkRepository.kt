package cat.fukuchan.yesno.core.domain

import kotlinx.coroutines.flow.StateFlow

interface NetworkRepository {
    val deviceIp: StateFlow<String?>
}
