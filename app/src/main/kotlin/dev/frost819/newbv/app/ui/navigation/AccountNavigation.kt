package dev.frost819.newbv.app.ui.navigation

import androidx.navigation.NavController
import dev.frost819.newbv.data.datastore.Prefs

internal fun NavController.withSignedInAccount(action: () -> Unit) {
    if (Prefs.isLogin) {
        action()
    } else {
        navigate(LoginRoute) { launchSingleTop = true }
    }
}
