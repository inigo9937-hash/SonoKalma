package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.audio.AcousticTelemetryState
import com.example.core.audio.AmbientTrackKind
import com.example.core.audio.AudioInputMode
import com.example.core.audio.HarmonicToneKind
import com.example.data.db.SchoolSpaceEntity
import com.example.ui.components.AnimatedDecibelGauge
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.SchoolHeroBanner
import com.example.ui.theme.BrandColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SonoKalmaMeterScreen(
    acoustic: AcousticTelemetryState,
    spaces: List<SchoolSpaceEntity>,
    selectedSpaceId: String,
    onSelectSpace: (SchoolSpaceEntity) -> Unit,
    onSwitchMode: (AudioInputMode, Boolean) -> Unit,
    onThresholdChange: (Int) -> Unit,
    onToggleAutoRelax: (Boolean) -> Unit,
    onSelectAmbientTrack: (AmbientTrackKind) -> Unit,
    onToggleManualRelax: () -> Unit,
    onPlayTone: (HarmonicToneKind) -> Unit,
    onStartMicroPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSwitchMode(AudioInputMode.LOCAL_MIC, granted)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SchoolHeroBanner(
                badge = "SONOKALMA® · EDUCACIÓN & JANTOKI",
                title = "Semáforo Acústico Escolar",
                subtitle = "Regulación sonora en aulas, comedores y deporte base. Procesado 100% en RAM sin grabación de voz ni reconocimiento verbal en menores.",
                gradientStart = BrandColors.TealEduDark,
                gradientEnd = BrandColors.TealEdu,
                privacyPill = "0% Grabación · LOPIVI"
            )
        }

        if (spaces.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Espacio Escolar Activo:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        spaces.forEach { sp ->
                            FilterChip(
                                selected = sp.id == selectedSpaceId,
                                onClick = { onSelectSpace(sp) },
                                label = { Text("${sp.name} (${sp.thresholdDb} dB)") },
                                modifier = Modifier.testTag("space_${sp.id}")
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BrandColors.BorderLight)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedDecibelGauge(
                        currentDb = acoustic.currentDb,
                        thresholdDb = acoustic.thresholdDb,
                        zone = acoustic.zone,
                        calmRatioPct = acoustic.calmRatioPct
                    )

                    Text(
                        text = acoustic.micStatusNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandColors.Slate600
                    )

                    Text(
                        text = "Fuente Acústica (RAM Local):",
                        style = MaterialTheme.typography.labelLarge
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AudioInputMode.entries.forEach { mode ->
                            FilterChip(
                                selected = acoustic.inputMode == mode,
                                onClick = {
                                    if (mode == AudioInputMode.LOCAL_MIC) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) onSwitchMode(mode, true)
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else {
                                        onSwitchMode(mode, false)
                                    }
                                },
                                label = { Text(mode.label) },
                                leadingIcon = if (mode == AudioInputMode.LOCAL_MIC) {
                                    { Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.testTag("mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Umbral: ${acoustic.thresholdDb} dB",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.width(120.dp)
                        )
                        Slider(
                            value = acoustic.thresholdDb.toFloat(),
                            onValueChange = { onThresholdChange(it.toInt()) },
                            valueRange = 55f..85f,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStartMicroPause,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.TealEdu),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sonokalma_micropause_button")
                        ) {
                            Icon(Icons.Default.SelfImprovement, contentDescription = "Micro-pausa 60s")
                            Spacer(Modifier.width(6.dp))
                            Text("Pausa 60s")
                        }
                        OutlinedButton(
                            onClick = { onPlayTone(HarmonicToneKind.BOWL_432HZ) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sonokalma_bowl_button")
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = "Cuenco 432 Hz")
                            Spacer(Modifier.width(6.dp))
                            Text("Cuenco 432Hz")
                        }
                    }

                    OutlinedButton(
                        onClick = { onPlayTone(HarmonicToneKind.CHIME) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sonokalma_chime_button")
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Campana armónica")
                        Spacer(Modifier.width(6.dp))
                        Text("Aviso Armónico Suave (Sin Gritos)")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (acoustic.relaxMusicPlaying) BrandColors.TealEduSoft else Color.White
                ),
                border = BorderStroke(
                    1.5.dp,
                    if (acoustic.relaxMusicPlaying) BrandColors.TealEdu else BrandColors.BorderLight
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Spa, contentDescription = null, tint = BrandColors.TealEduDark)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Música Relajante Anti-Saturación",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandColors.Slate900
                            )
                        }
                        Surface(
                            color = if (acoustic.relaxMusicPlaying) BrandColors.TealEduDark else BrandColors.Slate100,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = when {
                                    acoustic.relaxMusicPlaying && acoustic.relaxMusicAutoTriggered -> "SONANDO · AUTO"
                                    acoustic.relaxMusicPlaying -> "SONANDO · MANUAL"
                                    else -> "EN ESPERA"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (acoustic.relaxMusicPlaying) Color.White else BrandColors.Slate600,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Activación automática al superar límite",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Salta en Luz Roja (>${acoustic.thresholdDb + 4} dB) y se apaga al recuperar calma",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.Slate600
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = acoustic.autoRelaxMusicEnabled,
                            onCheckedChange = onToggleAutoRelax,
                            modifier = Modifier.testTag("auto_relax_music_switch")
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AmbientTrackKind.entries.forEach { track ->
                            FilterChip(
                                selected = acoustic.selectedAmbientTrack == track,
                                onClick = { onSelectAmbientTrack(track) },
                                label = { Text(track.label) },
                                modifier = Modifier.testTag("track_${track.name.lowercase()}")
                            )
                        }
                    }

                    Button(
                        onClick = onToggleManualRelax,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (acoustic.relaxMusicPlaying) BrandColors.Slate900 else BrandColors.TealEdu
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("manual_relax_music_button")
                    ) {
                        Icon(
                            imageVector = if (acoustic.relaxMusicPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (acoustic.relaxMusicPlaying) "Detener música relajante" else "Reproducir música relajante"
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (acoustic.relaxMusicPlaying) "Detener Música Relajante"
                            else "Probar / Reproducir Música Calma"
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricTile(
                    label = "Racha Calma",
                    value = "${acoustic.calmStreakSec}s",
                    caption = "Sin superar umbral",
                    accentColor = BrandColors.TealEduDark,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    label = "Pico Sesión",
                    value = "${acoustic.peakDb} dB",
                    caption = "Auto-música: ${acoustic.relaxActivationCount} activ.",
                    accentColor = if (acoustic.peakDb > acoustic.thresholdDb + 4) BrandColors.AmberNotice else BrandColors.Slate900,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
