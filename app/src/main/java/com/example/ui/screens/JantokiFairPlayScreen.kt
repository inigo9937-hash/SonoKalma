package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.FairPlayTeamEntity
import com.example.data.db.JantokiTableEntity
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.SchoolHeroBanner
import com.example.ui.theme.BrandColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JantokiFairPlayScreen(
    jantokiTables: List<JantokiTableEntity>,
    fairPlayTeams: List<FairPlayTeamEntity>,
    onUpdateTable: (Int, Int, Int) -> Unit,
    onResetTables: () -> Unit,
    onAwardGreenLight: (String, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var divisionFilter by remember { mutableStateOf("ALL") }
    val totalStars = jantokiTables.sumOf { it.stars }
    val totalGreenLights = fairPlayTeams.sumOf { it.greenLightsCount }
    val filteredTeams = fairPlayTeams.filter {
        divisionFilter == "ALL" || it.division == divisionFilter
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SchoolHeroBanner(
                badge = "JANTOKI & LIGA FAIR PLAY",
                title = "Refuerzo Positivo y Convivencia",
                subtitle = "Gamificación cooperativa en las 6 mesas de comedor y clasificación municipal de Luz Verde en deporte escolar.",
                gradientStart = BrandColors.TealEdu,
                gradientEnd = BrandColors.SemVerdeBd,
                privacyPill = "Pedagogía Positiva"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricTile(
                    label = "Estrellas Jantoki",
                    value = "$totalStars ⭐",
                    caption = "6 mesas activas",
                    accentColor = BrandColors.TealEduDark,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    label = "Luces Verdes",
                    value = "$totalGreenLights",
                    caption = "${fairPlayTeams.size} equipos inscritos",
                    accentColor = BrandColors.SemVerdeTx,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Mesas de Comedor (Jantoki)",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandColors.Slate900
                )
                OutlinedButton(
                    onClick = onResetTables,
                    modifier = Modifier.height(48.dp).testTag("reset_jantoki_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar turno", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo Turno")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                jantokiTables.chunked(2).forEach { rowTables ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowTables.forEach { tbl ->
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(tbl.colorHex).copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(tbl.colorHex))
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(tbl.name, style = MaterialTheme.typography.labelLarge)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("⭐ ${tbl.stars}", style = MaterialTheme.typography.titleMedium, color = BrandColors.TealEduDark)
                                        Text("⚠️ ${tbl.warnings}", style = MaterialTheme.typography.titleMedium, color = BrandColors.AmberNotice)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onUpdateTable(tbl.id, 1, 0) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.TealEdu),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("table_star_${tbl.id}")
                                        ) {
                                            Icon(Icons.Default.Star, contentDescription = "Sumar estrella", modifier = Modifier.size(14.dp))
                                            Text(" +1", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { onUpdateTable(tbl.id, 0, 1) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("table_warn_${tbl.id}")
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = "Aviso", modifier = Modifier.size(14.dp), tint = BrandColors.AmberNotice)
                                            Text(" +1", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Liga Escolar de Luz Verde Fair Play",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandColors.Slate900
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "ALL" to "Todas",
                        "deporte_escolar_municipal" to "Deporte Escolar",
                        "jantoki_aulas" to "Jantoki & Aulas"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = divisionFilter == key,
                            onClick = { divisionFilter = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        items(filteredTeams, key = { it.id }) { team ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BrandColors.BorderLight)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(team.teamName, style = MaterialTheme.typography.titleMedium)
                            Text("${team.entityName} · ${team.badgeLevel}", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TealEduDark)
                        }
                        Surface(color = BrandColors.SemVerdeBg, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BrandColors.SemVerdeTx, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${team.fairPlayScore} pts", style = MaterialTheme.typography.labelLarge, color = BrandColors.SemVerdeTx)
                            }
                        }
                    }
                    Text(
                        "Luces Verdes: ${team.greenLightsCount} · Rachas Calma: ${team.autoCalmStreaks} · Avisos: ${team.redWarnings}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandColors.Slate600
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onAwardGreenLight(team.id, false, 15) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.SemVerdeBd),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("green_light_${team.id}")
                        ) {
                            Text("+Luz Verde (+15)")
                        }
                        OutlinedButton(
                            onClick = { onAwardGreenLight(team.id, true, 10) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("+Racha Calma (+10)")
                        }
                    }
                }
            }
        }
    }
}
