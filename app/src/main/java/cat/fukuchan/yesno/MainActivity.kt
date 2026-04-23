package cat.fukuchan.yesno

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.core.content.pm.ShortcutInfoCompat
import cat.fukuchan.yesno.data.worker.NotificationActionHandler
import cat.fukuchan.yesno.navigation.YesNoNavigation
import cat.fukuchan.yesno.core.ui.design.YesNoTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val notificationActionHandler: NotificationActionHandler by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationActionHandler.handle(intent)
        enableEdgeToEdge()
        setContent {
            YesNoTheme {
                Surface {
                    YesNoNavigation()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        notificationActionHandler.handle(intent)
    }
}
