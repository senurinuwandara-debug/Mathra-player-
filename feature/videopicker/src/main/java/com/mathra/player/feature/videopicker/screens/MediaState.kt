package com.mathra.player.feature.videopicker.screens

import com.mathra.player.core.model.Folder

sealed interface MediaState {
    data object Loading : MediaState
    data class Success(val data: Folder?) : MediaState
}
