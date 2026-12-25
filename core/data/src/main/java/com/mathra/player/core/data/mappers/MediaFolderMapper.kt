package com.mathra.player.core.data.mappers

import com.mathra.player.core.media.services.MediaFolder
import com.mathra.player.core.model.Folder

internal fun MediaFolder.toFolder() = Folder(
    name = name,
    path = path,
    dateModified = dateModified,
    totalSize = totalSize,
    totalDuration = totalDuration,
    videosCount = videosCount,
    foldersCount = foldersCount,
)
