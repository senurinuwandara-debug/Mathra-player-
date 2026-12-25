package com.mathra.player.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.mathra.player.settings.Setting
import com.mathra.player.settings.navigation.aboutPreferencesEntry
import com.mathra.player.settings.navigation.appearancePreferencesEntry
import com.mathra.player.settings.navigation.audioPreferencesEntry
import com.mathra.player.settings.navigation.developerPreferencesEntry
import com.mathra.player.settings.navigation.folderPreferencesEntry
import com.mathra.player.settings.navigation.generalPreferencesEntry
import com.mathra.player.settings.navigation.gesturePreferencesEntry
import com.mathra.player.settings.navigation.librariesEntry
import com.mathra.player.settings.navigation.mediaLibraryPreferencesEntry
import com.mathra.player.settings.navigation.navigateToAboutPreferences
import com.mathra.player.settings.navigation.navigateToAppearancePreferences
import com.mathra.player.settings.navigation.navigateToAudioPreferences
import com.mathra.player.settings.navigation.navigateToDeveloperPreferences
import com.mathra.player.settings.navigation.navigateToFolderPreferencesScreen
import com.mathra.player.settings.navigation.navigateToGeneralPreferences
import com.mathra.player.settings.navigation.navigateToGesturePreferences
import com.mathra.player.settings.navigation.navigateToLibraries
import com.mathra.player.settings.navigation.navigateToMediaLibraryPreferencesScreen
import com.mathra.player.settings.navigation.navigateToPlayerPreferences
import com.mathra.player.settings.navigation.navigateToSubtitlePreferences
import com.mathra.player.settings.navigation.navigateToThumbnailPreferencesScreen
import com.mathra.player.settings.navigation.playerPreferencesEntry
import com.mathra.player.settings.navigation.settingsEntry
import com.mathra.player.settings.navigation.subtitlePreferencesEntry
import com.mathra.player.settings.navigation.thumbnailPreferencesEntry

fun EntryProviderScope<NavKey>.settingsNavGraph(backStack: NavBackStack<NavKey>) {
    settingsEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
        onItemClick = { setting ->
            when (setting) {
                Setting.APPEARANCE -> backStack.navigateToAppearancePreferences()
                Setting.MEDIA_LIBRARY -> backStack.navigateToMediaLibraryPreferencesScreen()
                Setting.PLAYER -> backStack.navigateToPlayerPreferences()
                Setting.GESTURES -> backStack.navigateToGesturePreferences()
                Setting.AUDIO -> backStack.navigateToAudioPreferences()
                Setting.SUBTITLE -> backStack.navigateToSubtitlePreferences()
                Setting.GENERAL -> backStack.navigateToGeneralPreferences()
                Setting.ABOUT -> backStack.navigateToAboutPreferences()
                Setting.DEVELOPER -> backStack.navigateToDeveloperPreferences()
            }
        },
    )
    developerPreferencesEntry(onNavigateUp = { backStack.removeLastIfNotRoot() })
    appearancePreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    mediaLibraryPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
        onFolderSettingClick = backStack::navigateToFolderPreferencesScreen,
        onThumbnailSettingClick = backStack::navigateToThumbnailPreferencesScreen,
    )
    thumbnailPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    folderPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    playerPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    gesturePreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    audioPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    subtitlePreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    generalPreferencesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    aboutPreferencesEntry(
        onLibrariesClick = backStack::navigateToLibraries,
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
    librariesEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )
}
