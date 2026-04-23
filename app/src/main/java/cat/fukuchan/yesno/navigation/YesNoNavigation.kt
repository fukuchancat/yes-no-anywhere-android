package cat.fukuchan.yesno.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import cat.fukuchan.yesno.feature.approve.HomeScreen
import cat.fukuchan.yesno.feature.approve.rememberHomeScreenState
import cat.fukuchan.yesno.feature.log.LogScreen
import cat.fukuchan.yesno.feature.log.rememberLogScreenState
import cat.fukuchan.yesno.feature.qrcode.QrCodeScreen
import cat.fukuchan.yesno.feature.qrcode.rememberQrCodeScreenState

@Composable
fun YesNoNavigation() {
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(
                    state = rememberHomeScreenState(
                        onNavigateToLogs = { backStack.add(LogRoute) },
                        onNavigateToQrCode = { backStack.add(QrCodeRoute) },
                    ),
                )
            }
            entry<LogRoute> {
                LogScreen(
                    state = rememberLogScreenState(
                        onBack = { backStack.removeLastOrNull() },
                    ),
                )
            }
            entry<QrCodeRoute> {
                QrCodeScreen(
                    state = rememberQrCodeScreenState(
                        onBack = { backStack.removeLastOrNull() },
                    ),
                )
            }
        },
    )
}
