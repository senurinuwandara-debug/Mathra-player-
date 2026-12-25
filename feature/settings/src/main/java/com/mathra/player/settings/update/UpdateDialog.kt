package com.mathra.player.settings.update

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mathra.player.core.ui.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Checks once, silently, when the app starts and offers the update if there is one. */
@Composable
fun AutoUpdateCheck() {
    var checked by rememberSaveable { mutableStateOf(false) }
    if (!checked) {
        UpdateDialog(silent = true, onDismiss = { checked = true })
    }
}

/** With [silent] nothing is shown unless a newer version exists. */
@Composable
fun UpdateDialog(silent: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var update by remember { mutableStateOf<AppUpdate?>(null) }
    var checking by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(-1f) }

    LaunchedEffect(Unit) {
        if (!AppUpdater.isConfigured) {
            checking = false
            failed = true
        } else {
            try {
                update = AppUpdater.findUpdate(context)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed = true
            }
            checking = false
        }
        if (silent && update == null) onDismiss()
    }

    val available = update
    if (silent && available == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    when {
                        checking -> R.string.update_checking
                        available != null -> R.string.update_available
                        failed -> R.string.update_failed
                        else -> R.string.update_latest
                    },
                ),
            )
        },
        text = {
            Column(modifier = Modifier.heightIn(max = 240.dp)) {
                if (available != null) {
                    Text(
                        text = "${available.name}\n\n${available.notes}".trim(),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                    )
                }
                if (checking || progress >= 0f) {
                    Spacer(Modifier.height(12.dp))
                    if (checking) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (available != null) {
                TextButton(
                    enabled = progress < 0f,
                    onClick = {
                        scope.launch {
                            progress = 0f
                            try {
                                val apk = AppUpdater.download(context, available) { progress = it }
                                AppUpdater.install(context, apk)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Toast.makeText(context, R.string.update_failed, Toast.LENGTH_LONG)
                                    .show()
                            }
                            progress = -1f
                        }
                    },
                ) {
                    Text(stringResource(R.string.update_now))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.update_later))
            }
        },
    )
}
