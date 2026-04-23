package cat.fukuchan.yesno.data.worker

import android.content.Intent
import cat.fukuchan.yesno.core.domain.ApprovalRepository
import cat.fukuchan.yesno.core.domain.ServerManager
import org.koin.core.annotation.Singleton

@Singleton
class NotificationActionHandler(
    private val approvalRepository: ApprovalRepository,
    private val serverManager: ServerManager,
) {
    fun handle(intent: Intent) {
        val action = intent.getStringExtra(WorkerConstants.EXTRA_ACTION) ?: return
        intent.removeExtra(WorkerConstants.EXTRA_ACTION)

        when (action) {
            WorkerConstants.APPROVE -> approvalRepository.respond("yes")
            WorkerConstants.REJECT -> approvalRepository.respond("no")
            WorkerConstants.STOP -> serverManager.stop()
        }
    }
}
