package cat.fukuchan.yesno.di

import cat.fukuchan.yesno.data.approval.ApprovalDataModule
import cat.fukuchan.yesno.data.joke.JokeDataModule
import cat.fukuchan.yesno.data.server.ServerDataModule
import cat.fukuchan.yesno.data.worker.WorkerDataModule
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Configuration
@Module(
    includes = [
        ApprovalDataModule::class,
        JokeDataModule::class,
        ServerDataModule::class,
        WorkerDataModule::class,
    ],
)
class AppModule
