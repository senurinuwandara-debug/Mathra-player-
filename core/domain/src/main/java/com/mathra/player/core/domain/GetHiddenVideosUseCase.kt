package com.mathra.player.core.domain

import com.mathra.player.core.common.di.DiQualifiers
import com.mathra.player.core.data.repository.VaultRepository
import com.mathra.player.core.model.Sort
import com.mathra.player.core.model.Video
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Named

/**
 * Returns videos currently hidden in the vault, sorted by the given [Sort] criteria.
 */
@Factory
class GetHiddenVideosUseCase(
    private val vaultRepository: VaultRepository,
    @Named(DiQualifiers.DEFAULT_DISPATCHER) private val defaultDispatcher: CoroutineDispatcher,
) {

    operator fun invoke(sort: Sort): Flow<List<Video>> = vaultRepository.observeHiddenVideos()
        .map { videos -> videos.sortedWith(sort.videoComparator()) }
        .flowOn(context = defaultDispatcher)
}
