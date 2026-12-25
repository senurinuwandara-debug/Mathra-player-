package com.mathra.player.feature.more.screens.more

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathra.player.R as AppR
import com.mathra.player.core.common.extensions.isTelevision
import com.mathra.player.core.media.services.MediaOperationsService
import com.mathra.player.core.model.ApplicationPreferences
import com.mathra.player.core.model.Video
import com.mathra.player.core.ui.R
import com.mathra.player.core.ui.base.DataState
import com.mathra.player.core.ui.components.BindTopLevelFab
import com.mathra.player.core.ui.components.FestiveBanner
import com.mathra.player.core.ui.components.Icon3D
import com.mathra.player.core.ui.components.LocalNavigationBottomPadding
import com.mathra.player.core.ui.components.NextTopAppBar
import com.mathra.player.core.ui.components.TopLevelFabKey
import com.mathra.player.core.ui.components.flipIn
import com.mathra.player.core.ui.components.rememberRestorableFocusState
import com.mathra.player.core.ui.components.restorableFocusGroup
import com.mathra.player.core.ui.components.restorableFocusItem
import com.mathra.player.core.ui.components.snowfall
import com.mathra.player.core.ui.components.thenIf
import com.mathra.player.core.ui.components.tilt3d
import com.mathra.player.core.ui.components.tvFocusRing
import com.mathra.player.core.ui.components.tvListFocus
import com.mathra.player.core.ui.designsystem.NextIcons
import com.mathra.player.core.ui.extensions.copy
import com.mathra.player.feature.more.components.HistoryEmptyState
import com.mathra.player.feature.videopicker.composables.VideoGridItem
import java.util.Calendar

@Composable
fun MoreScreen(viewModel: MoreViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    MoreScreenContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun MoreScreenContent(state: MoreUiState, onAction: (MoreAction) -> Unit) {
    BindTopLevelFab(
        TopLevelFabKey.MORE,
        NextIcons.Settings,
    ) { onAction(MoreAction.OpenSettings) }
    val filePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { onAction(MoreAction.PlayVideo(it.toString())) }
        }

    var showStreamDialog by rememberSaveable { mutableStateOf(false) }
    if (showStreamDialog) {
        StreamDialog(
            onDismiss = { showStreamDialog = false },
            onPlay = {
                showStreamDialog = false
                onAction(MoreAction.PlayVideo(it))
            },
        )
    }

    Scaffold(
        modifier = Modifier.snowfall(),
        topBar = {
            NextTopAppBar(
                title = stringResource(R.string.dashboard),
                fontWeight = FontWeight.Bold,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding.copy(bottom = 0.dp))
                .clip(
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp,
                    ),
                )
                .background(MaterialTheme.colorScheme.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = rememberScrollState())
                    .tvListFocus()
                    .padding(horizontal = 8.dp)
                    .padding(
                        top = 8.dp,
                        bottom =
                            scaffoldPadding.calculateBottomPadding() +
                                LocalNavigationBottomPadding.current + 96.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FestiveBanner(modifier = Modifier.padding(horizontal = 4.dp))
                val videos = state.history.result.orEmpty()
                DashboardHero(
                    watched = videos.size,
                    lastVideoName = videos.firstOrNull()?.nameWithExtension
                        ?.takeUnless { state.preferences.isHistoryPaused },
                    onContinue = {
                        videos.firstOrNull()?.let { onAction(MoreAction.PlayVideo(it.uriString)) }
                    },
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 2,
                ) {
                    val tileModifier = Modifier.weight(weight = 1f)
                    DashboardTile(
                        index = 1,
                        icon = NextIcons.Lock,
                        color = Color(0xFF7C4DFF),
                        title = stringResource(R.string.vault),
                        modifier = tileModifier,
                        onClick = { onAction(MoreAction.OpenVault) },
                    )
                    DashboardTile(
                        index = 2,
                        icon = NextIcons.FileOpen,
                        color = Color(0xFF2979FF),
                        title = stringResource(R.string.pick_file),
                        modifier = tileModifier,
                        onClick = { filePicker.launch(input = "video/*") },
                    )
                    DashboardTile(
                        index = 6,
                        icon = NextIcons.Link,
                        color = Color(0xFFE91E63),
                        title = stringResource(R.string.open_network_stream),
                        modifier = tileModifier,
                        onClick = { showStreamDialog = true },
                    )
                    DashboardTile(
                        index = 3,
                        icon = NextIcons.History,
                        color = Color(0xFF00A896),
                        title = stringResource(R.string.history),
                        modifier = tileModifier,
                        onClick = { onAction(MoreAction.OpenHistory) },
                    )
                    DashboardTile(
                        index = 4,
                        icon = NextIcons.Settings,
                        color = Color(0xFFFF7A00),
                        title = stringResource(R.string.settings),
                        modifier = tileModifier,
                        onClick = { onAction(MoreAction.OpenSettings) },
                    )
                    if (MediaOperationsService.supportsTrash()) {
                        DashboardTile(
                            index = 5,
                            icon = NextIcons.Delete,
                            color = Color(0xFFEF5350),
                            title = stringResource(R.string.trash),
                            modifier = tileModifier,
                            onClick = { onAction(MoreAction.OpenTrash) },
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(weight = 1f))
                    }
                }
                HistorySection(
                    history = state.history,
                    preferences = state.preferences,
                    onMoreClick = { onAction(MoreAction.OpenHistory) },
                    onVideoClick = { onAction(MoreAction.PlayVideo(it.uriString)) },
                )
            }
        }
    }
}

@Composable
private fun StreamDialog(onDismiss: () -> Unit, onPlay: (String) -> Unit) {
    var address by rememberSaveable { mutableStateOf("") }
    val trimmed = address.trim()
    val valid = listOf("http://", "https://", "rtsp://").any {
        trimmed.startsWith(it, ignoreCase = true) && trimmed.length > it.length
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.open_network_stream)) },
        text = {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                singleLine = true,
                placeholder = { Text("https://") },
            )
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onPlay(trimmed) }) {
                Text(stringResource(R.string.play))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.update_later)) }
        },
    )
}

@Composable
private fun DashboardHero(watched: Int, lastVideoName: String?, onContinue: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .flipIn()
            .tilt3d()
            .shadow(elevation = 12.dp, shape = shape)
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFFF9D2E), Color(0xFFE65100), Color(0xFF5A1E6E)),
                ),
                shape = shape,
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
        Image(
            painter = painterResource(AppR.drawable.ic_splash),
            contentDescription = null,
            modifier = Modifier.size(150.dp).align(Alignment.CenterHorizontally),
        )
        Text(
            text = stringResource(
                when (hour) {
                    in 5..11 -> R.string.good_morning
                    in 12..16 -> R.string.good_afternoon
                    else -> R.string.good_evening
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(Color(0x88000000), Offset(4f, 6f), 8f),
            ),
            color = Color.White,
        )
        Text(text = stringResource(R.string.dashboard_greeting), color = Color.White)
        Text(
            text = stringResource(R.string.dashboard_watched) + ": " + watched,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.85f),
        )
        if (lastVideoName != null) {
            FilledTonalButton(onClick = onContinue, modifier = Modifier.tvFocusRing()) {
                Icon(imageVector = NextIcons.Play, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.continue_watching) + ": " + lastVideoName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DashboardTile(
    index: Int,
    icon: ImageVector,
    color: Color,
    title: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Card(
        onClick = onClick,
        modifier = modifier.flipIn(index).tilt3d().tvFocusRing(shape = shape),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon3D(icon = icon, color = color, size = 56.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HistorySection(
    history: DataState<List<Video>>,
    preferences: ApplicationPreferences,
    onMoreClick: () -> Unit,
    onVideoClick: (Video) -> Unit,
) {
    val videos = history.result.orEmpty().take(n = 10)
    val isTv = LocalContext.current.isTelevision
    val historyButtonFocusRequester = remember { FocusRequester() }
    val historyFocusState = rememberRestorableFocusState()
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            // Keep the full header in the vertical focus path, including its empty title area.
            modifier = Modifier.fillMaxWidth().thenIf(condition = isTv) { focusGroup() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.history),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp).weight(weight = 1f),
            )
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier
                    .focusRequester(focusRequester = historyButtonFocusRequester)
                    .focusProperties {
                        if (isTv && !preferences.isHistoryPaused && videos.isNotEmpty()) {
                            down = historyFocusState.requester
                        }
                    }
                    .tvFocusRing(),
            ) {
                Icon(
                    imageVector = NextIcons.ArrowForward,
                    contentDescription = stringResource(R.string.history),
                )
            }
        }
        when {
            preferences.isHistoryPaused -> HistoryEmptyState(
                isHistoryOff = true,
                modifier = Modifier.fillMaxWidth(),
            )

            history is DataState.Success && videos.isEmpty() -> HistoryEmptyState(
                isHistoryOff = false,
                modifier = Modifier.fillMaxWidth(),
            )

            else -> {
                LazyRow(
                    // The screen owns initial focus; this region restores a video only when entered.
                    modifier = Modifier
                        .focusProperties {
                            onExit = {
                                if (isTv && requestedFocusDirection == FocusDirection.Up) {
                                    historyButtonFocusRequester.requestFocus()
                                }
                            }
                        }
                        .restorableFocusGroup(
                            state = historyFocusState,
                            ready = false,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(
                        items = videos,
                        key = { it.uriString },
                    ) { video ->
                        VideoGridItem(
                            video = video,
                            isRecentlyPlayedVideo = false,
                            textStyle = MaterialTheme.typography.bodySmall,
                            preferences = preferences,
                            modifier = Modifier
                                .width(140.dp)
                                .restorableFocusItem(
                                    state = historyFocusState,
                                    video.uriString,
                                ),
                            onClick = { onVideoClick(video) },
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MoreScreenContentPreview() {
    MoreScreenContent(
        state = MoreUiState(
            history = DataState.Success(value = emptyList()),
        ),
        onAction = {},
    )
}
