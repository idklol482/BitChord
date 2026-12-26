package com.music.bitchord.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.AppSettings
import java.util.Locale

@Composable
private fun NbLabel(label: String, value: String, enabled: Boolean = true) {
    val alpha = if (enabled) 1f else 0.38f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
        )
    }
}

@Composable
private fun NbSwitch(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val alpha = if (enabled) 1f else 0.38f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
        )
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
fun NightbassSpeed(modifier: Modifier = Modifier) {
    val speed by AppSettings.playbackSpeed.collectAsStateWithLifecycle()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        NbLabel("Velocidade de reprodução", String.format(Locale.ROOT, "%.2fx", speed))
        Slider(
            value = speed,
            onValueChange = { AppSettings.setPlaybackSpeed(Math.round(it * 20f) / 20f) },
            valueRange = 0.25f..2f,
        )
    }
}

@Composable
fun NightbassBass(modifier: Modifier = Modifier) {
    val bassOn by AppSettings.bassOn.collectAsStateWithLifecycle()
    val bassLevel by AppSettings.bassLevel.collectAsStateWithLifecycle()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        NbSwitch("Grave", bassOn) { AppSettings.setBassOn(it) }
        Slider(
            value = bassLevel,
            onValueChange = { AppSettings.setBassLevel(Math.round(it).toFloat()) },
            valueRange = 0f..100f,
            enabled = bassOn,
        )
    }
}

@Composable
fun NightbassReverb(modifier: Modifier = Modifier) {
    val reverbOn by AppSettings.reverbOn.collectAsStateWithLifecycle()
    val reverbNoBass by AppSettings.reverbNoBass.collectAsStateWithLifecycle()
    val reverbRoom by AppSettings.reverbRoom.collectAsStateWithLifecycle()
    val reverbMix by AppSettings.reverbMix.collectAsStateWithLifecycle()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        NbSwitch("Reverb", reverbOn) { AppSettings.setReverbOn(it) }
        NbSwitch("Grave sem reverb", reverbNoBass, enabled = reverbOn) { AppSettings.setReverbNoBass(it) }
        NbLabel("Tamanho da sala", "${reverbRoom.toInt()}%", enabled = reverbOn)
        Slider(
            value = reverbRoom,
            onValueChange = { AppSettings.setReverbRoom(Math.round(it).toFloat()) },
            valueRange = 0f..100f,
            enabled = reverbOn,
        )
        NbLabel("Quantidade de reverb", "${reverbMix.toInt()}%", enabled = reverbOn)
        Slider(
            value = reverbMix,
            onValueChange = { AppSettings.setReverbMix(Math.round(it).toFloat()) },
            valueRange = 0f..100f,
            enabled = reverbOn,
        )
    }
}

@Composable
fun NightbassLyrics(modifier: Modifier = Modifier) {
    val notifLyrics by AppSettings.notifLyrics.collectAsStateWithLifecycle()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        NbSwitch("Letra na notificação", notifLyrics) { AppSettings.setNotifLyrics(it) }
    }
}