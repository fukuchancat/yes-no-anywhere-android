package cat.fukuchan.yesno.data.worker

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import org.koin.core.annotation.Singleton
import cat.fukuchan.yesno.core.domain.ServerManager as ServerManagerContract

@Singleton(binds = [ServerManagerContract::class])
internal class DefaultServerManager(context: Context) : ServerManagerContract {

    private val workManager = WorkManager.getInstance(context)

    override fun start() {
        workManager.enqueueUniqueWork(
            WorkerConstants.WORK_NAME,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<ServerWorker>().build(),
        )
    }

    override fun stop() {
        workManager.cancelUniqueWork(WorkerConstants.WORK_NAME)
    }
}
