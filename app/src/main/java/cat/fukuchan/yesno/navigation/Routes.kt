package cat.fukuchan.yesno.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey

@Serializable
data object LogRoute : NavKey

@Serializable
data object QrCodeRoute : NavKey
