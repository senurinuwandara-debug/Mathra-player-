package com.mathra.player.settings.navigation

import androidx.compose.runtime.SideEffect
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.mathra.player.feature.settings.BuildConfig
import com.mathra.player.settings.screens.developer.DeveloperPreferencesScreen
import com.mathra.player.settings.screens.developer.DeveloperPreferencesViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
object DeveloperPreferencesRoute : NavKey

fun NavBackStack<NavKey>.navigateToDeveloperPreferences() {
    if (BuildConfig.DEBUG) add(DeveloperPreferencesRoute)
}

fun EntryProviderScope<NavKey>.developerPreferencesEntry(onNavigateUp: () -> Unit) {
    if (!BuildConfig.DEBUG) return
    entry<DeveloperPreferencesRoute> {
        val output = DeveloperPreferencesViewModel.Output(navigateUp = onNavigateUp)
        val viewModel = koinViewModel<DeveloperPreferencesViewModel>(
            parameters = { parametersOf(output) },
        )
        SideEffect { viewModel.output = output }
        DeveloperPreferencesScreen(viewModel)
    }
}
