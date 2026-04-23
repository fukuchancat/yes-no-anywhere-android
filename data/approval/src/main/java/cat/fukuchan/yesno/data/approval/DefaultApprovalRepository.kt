package cat.fukuchan.yesno.data.approval

import cat.fukuchan.yesno.core.domain.ApprovalRepository
import cat.fukuchan.yesno.core.domain.ApprovalRequest
import cat.fukuchan.yesno.core.domain.PendingApproval
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Singleton
import java.util.concurrent.ConcurrentLinkedQueue

@Singleton(binds = [ApprovalRepository::class])
internal class DefaultApprovalRepository : ApprovalRepository {

    private data class QueueEntry(
        val request: ApprovalRequest,
        val deferred: CompletableDeferred<String>,
    )

    private val queue = ConcurrentLinkedQueue<QueueEntry>()

    private val _pendingApproval = MutableStateFlow<PendingApproval?>(null)
    override val pendingApproval: StateFlow<PendingApproval?> = _pendingApproval.asStateFlow()

    override suspend fun requestApproval(request: ApprovalRequest): String {
        val deferred = CompletableDeferred<String>()
        queue.add(QueueEntry(request, deferred))
        publishHead()

        return try {
            deferred.await()
        } finally {
            publishHead()
        }
    }

    override fun respond(decision: String) {
        val entry = queue.poll() ?: return
        entry.deferred.complete(decision)
        publishHead()
    }

    override fun rejectAll() {
        while (true) {
            val entry = queue.poll() ?: break
            entry.deferred.complete("no")
        }
        publishHead()
    }

    private fun publishHead() {
        _pendingApproval.value = queue.peek()?.let { PendingApproval(it.request) }
    }
}
