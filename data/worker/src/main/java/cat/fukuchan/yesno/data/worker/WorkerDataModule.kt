package cat.fukuchan.yesno.data.worker

import cat.fukuchan.yesno.data.approval.ApprovalDataModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

@Module(includes = [ApprovalDataModule::class])
@ComponentScan
@Configuration
class WorkerDataModule
