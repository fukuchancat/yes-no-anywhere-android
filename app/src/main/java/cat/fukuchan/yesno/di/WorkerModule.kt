package cat.fukuchan.yesno.di

import cat.fukuchan.yesno.data.worker.ServerWorker
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

val workerModule = module {
    workerOf(::ServerWorker)
}
