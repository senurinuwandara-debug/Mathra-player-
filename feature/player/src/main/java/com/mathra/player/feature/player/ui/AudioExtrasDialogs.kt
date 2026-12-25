package com.mathra.player.feature.player.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mathra.player.core.ui.R
import com.mathra.player.feature.player.service.AudioExtras

@Composable
fun EqualizerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val names by AudioExtras.presetNames.collectAsStateWithLifecycle()
    val selected by AudioExtras.preset.collectAsStateWithLifecycle()

    OptionsListDialog(title = stringResource(R.string.equalizer), onDismiss = onDismiss) {
        if (names.isEmpty()) {
            Text(stringResource(R.string.equalizer_unavailable))
        } else {
            OptionRow(
                label = stringResource(R.string.equalizer_off),
                selected = selected == AudioExtras.PRESET_OFF,
                onClick = { AudioExtras.selectPreset(context, AudioExtras.PRESET_OFF) },
            )
            names.forEachIndexed { index, name ->
                OptionRow(
                    label = name,
                    selected = selected == index,
                    onClick = { AudioExtras.selectPreset(context, index) },
                )
            }
        }
    }
}

@Composable
fun SleepTimerDialog(onDismiss: () -> Unit) {
    val sleepAt by AudioExtras.sleepAt.collectAsStateWithLifecycle()

    OptionsListDialog(title = stringResource(R.string.sleep_timer), onDismiss = onDismiss) {
        sleepAt?.let {
            val minutesLeft = (it - SystemClock.elapsedRealtime() + 59_999L) / 60_000L
            Text(stringResource(R.string.sleep_timer_remaining, minutesLeft.toInt()))
        }
        OptionRow(
            label = stringResource(R.string.equalizer_off),
            selected = sleepAt == null,
            onClick = {
                AudioExtras.setSleepTimer(null)
                onDismiss()
            },
        )
        listOf(10, 15, 30, 45, 60, 90).forEach { minutes ->
            OptionRow(
                label = stringResource(R.string.sleep_timer_minutes, minutes),
                selected = false,
                onClick = {
                    AudioExtras.setSleepTimer(minutes)
                    onDismiss()
                },
            )
        }
    }
}

@Composable
private fun OptionsListDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            ) { content() }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.update_later)) }
        },
    )
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, modifier = Modifier.padding(start = 12.dp))
    }
}
