package cat.fukuchan.yesno.core.domain

import kotlinx.coroutines.flow.StateFlow

interface ApprovalRepository {
    val pendingApproval: StateFlow<PendingApproval?>

    suspend fun requestApproval(request: ApprovalRequest): String

    fun respond(decision: String)

    fun rejectAll()
}
