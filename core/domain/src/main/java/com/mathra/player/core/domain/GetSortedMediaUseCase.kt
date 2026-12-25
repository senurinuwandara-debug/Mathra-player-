package com.mathra.player.core.domain

import com.mathra.player.core.common.di.DiQualifiers
import com.mathra.player.core.data.repository.MediaRepository
import com.mathra.player.core.data.repository.PreferencesRepository
import com.mathra.player.core.model.Folder
import com.mathra.player.core.model.MediaViewMode
import com.mathra.player.core.model.Sort
import com.mathra.player.core.model.Video
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Named

@Factory
class GetSortedMediaUseCase(
    private val mediaRepository: MediaRepository,
    private val getFolderTreeMediaUseCase: GetFolderTreeMediaUseCase,
    private val preferencesRepository: PreferencesRepository,
    @Named(DiQualifiers.DEFAULT_DISPATCHER) private val defaultDispatcher: CoroutineDispatcher,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(folderPath: String? = null): Flow<MediaPickerContent> {
        val preferences = preferencesRepository.applicationPreferences
        val clock = preferences
            .map { settings ->
                settings.mediaViewMode == MediaViewMode.FOLDER_TREE ||
                    (settings.mediaViewMode == MediaViewMode.FOLDERS && folderPath == null)
            }
            .distinctUntilChanged()
            .flatMapLatest { showFolders ->
                if (showFolders) newVideoClock() else flowOf(System.currentTimeMillis())
            }

        return combine(
            mediaRepository.observePickerVideos(folderPath = folderPath),
            preferences,
            clock,
        ) { videos, settings, nowMillis ->
            val directVideosOnly =
                settings.mediaViewMode == MediaViewMode.FOLDERS && folderPath != null
            val included = videos.filter {
                it.parentPath !in settings.excludeFolders &&
                    (!directVideosOnly || it.parentPath == folderPath)
            }
            val sort = Sort(
                by = settings.sortBy,
                order = settings.sortOrder,
            )
            val videoComparator = sort.videoComparator()
            val media = when {
                settings.mediaViewMode == MediaViewMode.FOLDER_TREE ->
                    getFolderTreeMediaUseCase.mediaForFolder(
                        folderPath,
                        included,
                        settings,
                        nowMillis,
                    )

                settings.mediaViewMode == MediaViewMode.FOLDERS && folderPath == null ->
                    MediaHolder(
                        videos = emptyList(),
                        folders = sortedFolders(
                            included,
                            settings,
                            nowMillis,
                        ),
                    )

                else -> MediaHolder(
                    videos = included.sortedWith(videoComparator),
                    folders = emptyList(),
                )
            }

            val recentlyPlayedVideo = included.asSequence()
                .filter { it.lastPlayedAt != null }
                .minWithOrNull(compareByDescending<Video> { it.lastPlayedAt }.then(videoComparator))
            MediaPickerContent(
                media,
                recentlyPlayedVideo,
            )
        }.flowOn(context = defaultDispatcher)
    }
}

data class MediaPickerContent(val media: MediaHolder, val recentlyPlayedVideo: Video?)

/**
 * Container for media items (videos and folders) to be displayed in the UI.
 *
 * @property videos List of video items to display.
 * @property folders List of folder items to display.
 */
data class MediaHolder(val videos: List<Video>, val folders: List<Folder>)
