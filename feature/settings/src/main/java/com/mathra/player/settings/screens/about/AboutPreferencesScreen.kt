package com.mathra.player.settings.screens.about

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathra.player.core.common.extensions.appIcon
import com.mathra.player.core.ui.R
import com.mathra.player.core.ui.components.FestiveBanner
import com.mathra.player.core.ui.components.Icon3D
import com.mathra.player.core.ui.components.NextTopAppBar
import com.mathra.player.core.ui.components.flipIn
import com.mathra.player.core.ui.components.playbackScreenInsets
import com.mathra.player.core.ui.components.rememberTvListFocusRequester
import com.mathra.player.core.ui.components.snowfall
import com.mathra.player.core.ui.components.tilt3d
import com.mathra.player.core.ui.components.tvFocusDown
import com.mathra.player.core.ui.components.tvFocusRing
import com.mathra.player.core.ui.components.tvListFocus
import com.mathra.player.core.ui.designsystem.NextIcons
import com.mathra.player.settings.update.AppUpdater
import com.mathra.player.settings.update.UpdateDialog

private const val ORIGINAL_SOURCE_URL = "https://github.com/anilbeesetti/nextplayer"

@Composable
fun AboutPreferencesScreen(viewModel: AboutPreferencesViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AboutPreferencesScreenContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
private fun AboutPreferencesScreenContent(
    state: AboutPreferencesUiState,
    onAction: (AboutPreferencesAction) -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val listFocusRequester = rememberTvListFocusRequester()
    Scaffold(
        modifier = Modifier.snowfall(),
        contentWindowInsets = playbackScreenInsets(),
        topBar = {
            NextTopAppBar(
                title = stringResource(id = R.string.about_name),
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = {
                            onAction(AboutPreferencesAction.NavigateUp)
                        },
                        modifier = Modifier.tvFocusDown(target = listFocusRequester),
                    ) {
                        Icon(
                            imageVector = NextIcons.ArrowBack,
                            contentDescription = stringResource(id = R.string.navigate_up),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(state = rememberScrollState())
                .tvListFocus(focusRequester = listFocusRequester)
                .padding(paddingValues = innerPadding)
                .padding(horizontal = 16.dp)
                .padding(vertical = 16.dp),
        ) {
            var checkingUpdate by rememberSaveable { mutableStateOf(false) }
            if (checkingUpdate) {
                UpdateDialog(silent = false, onDismiss = { checkingUpdate = false })
            }

            FestiveBanner(modifier = Modifier.padding(bottom = 16.dp))
            AboutHero(appVersion = state.appVersion)
            Spacer(modifier = Modifier.height(20.dp))
            AboutAction(
                index = 1,
                icon = NextIcons.Update,
                color = Color(0xFFFF7A00),
                title = stringResource(R.string.check_for_updates),
                onClick = { checkingUpdate = true },
            )
            if (AppUpdater.isConfigured) {
                val shareTitle = stringResource(R.string.share_app)
                AboutAction(
                    index = 2,
                    icon = NextIcons.Share,
                    color = Color(0xFF00A896),
                    title = shareTitle,
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, AppUpdater.downloadPage)
                        context.startActivity(Intent.createChooser(send, shareTitle))
                    },
                )
            }
            AboutAction(
                index = 2,
                icon = NextIcons.Info,
                color = Color(0xFF2979FF),
                title = stringResource(R.string.libraries),
                onClick = { onAction(AboutPreferencesAction.OpenLibraries) },
            )
            AboutAction(
                index = 3,
                icon = NextIcons.Link,
                color = Color(0xFF7C4DFF),
                title = stringResource(R.string.source_license),
                onClick = {
                    val source = if (AppUpdater.isConfigured) {
                        AppUpdater.sourcePage
                    } else {
                        ORIGINAL_SOURCE_URL
                    }
                    uriHandler.openUriOrShowToast(uri = source, context = context)
                },
            )
            Text(
                text = stringResource(R.string.about_based_on),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
        }
    }
}

@Composable
private fun AboutHero(appVersion: String) {
    val context = LocalContext.current
    val appIcon = remember { context.appIcon()?.asImageBitmap() }
    val transition = rememberInfiniteTransition(label = "about")
    val angle by transition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoAngle",
    )
    val shape = RoundedCornerShape(32.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .flipIn()
            .tilt3d()
            .shadow(elevation = 16.dp, shape = shape)
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(0xFFFF9D2E), Color(0xFFE65100), Color(0xFF5A1E6E)),
                ),
                shape = shape,
            )
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        appIcon?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier
                    .size(112.dp)
                    .graphicsLayer {
                        rotationY = angle
                        cameraDistance = 10f * density
                    }
                    .shadow(elevation = 20.dp, shape = CircleShape)
                    .clip(CircleShape),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(Color(0x88000000), Offset(4f, 6f), 8f),
            ),
            color = Color.White,
        )
        Text(text = stringResource(R.string.about_tagline), color = Color.White)
        Text(
            text = appVersion + " · " +
                stringResource(R.string.by, stringResource(R.string.app_developer)),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun AboutAction(
    index: Int,
    icon: ImageVector,
    color: Color,
    title: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .flipIn(index)
            .tilt3d(maxDegrees = 8f)
            .tvFocusRing(shape = shape),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon3D(icon = icon, color = color)
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        }
    }
}

internal fun UriHandler.openUriOrShowToast(uri: String, context: Context) {
    try {
        openUri(uri = uri)
    } catch (e: Exception) {
        Toast.makeText(
            context,
            context.getString(R.string.error_opening_link),
            Toast.LENGTH_SHORT,
        ).show()
    }
}
