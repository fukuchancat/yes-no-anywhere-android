package cat.fukuchan.yesno.data.worker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import cat.fukuchan.yesno.core.domain.ApprovalRepository
import cat.fukuchan.yesno.core.domain.PendingApproval
import cat.fukuchan.yesno.core.domain.ServerRepository
import kotlinx.serialization.json.JsonPrimitive

class ServerWorker(
    appContext: Context,
    params: WorkerParameters,
    private val serverRepository: ServerRepository,
    private val approvalRepository: ApprovalRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        createNotificationChannel()
        setForeground(buildForegroundInfo(null))
        serverRepository.start()

        try {
            approvalRepository.pendingApproval.collect { pending ->
                setForeground(buildForegroundInfo(pending))
            }
        } finally {
            serverRepository.stop()
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Yes-No Server",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "HTTP server for tool approval"
        }
        applicationContext.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    private fun buildForegroundInfo(pending: PendingApproval?): ForegroundInfo {
        val notification = if (pending != null) {
            buildApprovalNotification(pending)
        } else {
            buildServerNotification()
        }
        return ForegroundInfo(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
    }

    private fun actionIntent(action: String, requestCode: Int): PendingIntent {
        val launchIntent = applicationContext.packageManager
            .getLaunchIntentForPackage(applicationContext.packageName)
            ?.putExtra(WorkerConstants.EXTRA_ACTION, action)
            ?: Intent().putExtra(WorkerConstants.EXTRA_ACTION, action)
        return PendingIntent.getActivity(
            applicationContext,
            requestCode,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun buildServerNotification(): Notification =
        Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle("Yes-No Server")
            .setContentText("Running on :8080")
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Stop", actionIntent(WorkerConstants.STOP, 0)).build())
            .build()

    private fun buildApprovalNotification(pending: PendingApproval): Notification {
        val summary = pending.request.toolInput.entries.joinToString(", ") { (k, v) ->
            val text = if (v is JsonPrimitive) v.content else v.toString()
            "$k: ${text.take(80)}"
        }

        return Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Approve: ${pending.request.toolName}")
            .setContentText(summary)
            .setStyle(Notification.BigTextStyle().bigText(summary))
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "No", actionIntent(WorkerConstants.REJECT, 1)).build())
            .addAction(Notification.Action.Builder(null, "Yes", actionIntent(WorkerConstants.APPROVE, 2)).build())
            .build()
    }

    private companion object {
        const val CHANNEL_ID = "server_channel"
        const val NOTIFICATION_ID = 1
    }
}
