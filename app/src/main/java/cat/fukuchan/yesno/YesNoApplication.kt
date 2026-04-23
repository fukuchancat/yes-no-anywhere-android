package cat.fukuchan.yesno

import android.app.Application
import cat.fukuchan.yesno.di.AppModule
import cat.fukuchan.yesno.di.workerModule
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

@KoinApplication(modules = [AppModule::class])
class YesNoApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin<YesNoApplication> {
            androidContext(this@YesNoApplication)
            workManagerFactory()
            modules(workerModule)
        }
    }
}
