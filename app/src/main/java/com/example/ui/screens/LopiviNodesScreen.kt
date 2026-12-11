package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.security.CenterSeal
import com.example.core.security.SecurityEngine
import com.example.data.db.LopiviIncidentEntity
import com.example.data.db.SatelliteNodeEntity
import com.example.ui.components.SchoolHeroBanner
import com.example.ui.theme.BrandColors

@Composable
fun LopiviNodesScreen(
    satellites: List<SatelliteNodeEntity>,
    incidents: List<LopiviIncidentEntity>,
    currentAvgDb: Double,
    calmRatioPct: Int,
    onTriggerSatellite: (String, Int, String, String) -> Unit,
    onRecordManualLopivi: (String, String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var activeSeal by remember { mutableStateOf<CenterSeal?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SchoolHeroBanner(
                badge = "LOPIVI 8/2021 · NODOS SATÉLITE",
                title = "Mapa Preventivo y Protección de Menores",
                subtitle = "Monitorización acústica sin transcripción ni reconocimiento de voz en menores (RGPD Art. 8 y LOPDGDD Art. 7).",
                gradientStart = BrandColors.Slate900,
                gradientEnd = BrandColors.TealEduDark,
                privacyPill = "0% PII · 0% Voz"
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = BrandColors.TealEduSoft),
                border = BorderStroke(1.dp, BrandColors.TealEdu.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "Bloqueo RGPD menores", tint = BrandColors.TealEduDark)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Escudo Menores AEPD activo: sólo se registran decibelios, zonas y protocolos preventivos sin nombres ni audio guardado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.TealEduDark
                    )
                }
            }
        }

        item {
            Text(
                text = "Nodos Satélite Escolares (QR Monitora / Grada)",
                style = MaterialTheme.typography.titleMedium,
                color = BrandColors.Slate900
            )
        }

        items(satellites, key = { it.code }) { node ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BrandColors.BorderLight)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Sensors, contentDescription = null, tint = BrandColors.TealEdu, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(node.name, style = MaterialTheme.typography.titleMedium)
                            }
                            Text("${node.code} · ${node.location} · ${node.updatedAt}", style = MaterialTheme.typography.bodyMedium, color = BrandColors.Slate600)
                        }
                        Surface(
                            color = if (node.lastDb >= 80) BrandColors.SemRojoBg else BrandColors.SemVerdeBg,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${node.lastDb} dB",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (node.lastDb >= 80) BrandColors.SemRojoTx else BrandColors.SemVerdeTx,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onTriggerSatellite(node.code, 85, "SCREAM_ALERT", node.location) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("sat_pulse_${node.code}")
                        ) {
                            Text("Simular Pico 85 dB")
                        }
                        OutlinedButton(
                            onClick = { onTriggerSatellite(node.code, 52, "NORMAL", node.location) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Restaurar 52 dB")
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.TealEdu),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("add_lopivi_note_button")
                ) {
                    Text("+ Aviso Zona LOPIVI")
                }
                OutlinedButton(
                    onClick = {
                        activeSeal = SecurityEngine.signCenterReport(
                            centerName = "CEIP / Ikastola Indautxu",
                            avgDb = currentAvgDb,
                            calmPct = calmRatioPct,
                            incidentCount = incidents.size
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("generate_lopivi_seal_button")
                ) {
                    Text("Sello Convivencia")
                }
            }
        }

        item {
            Text(
                text = "Registro Preventivo LOPIVI (${incidents.size})",
                style = MaterialTheme.typography.titleMedium,
                color = BrandColors.Slate900
            )
        }

        items(incidents, key = { it.id }) { inc ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BrandColors.BorderLight)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(inc.spaceName, style = MaterialTheme.typography.labelLarge, color = BrandColors.TealEduDark)
                        Text(inc.occurredAt, style = MaterialTheme.typography.labelSmall, color = BrandColors.Slate600)
                    }
                    Text(inc.category, style = MaterialTheme.typography.bodyMedium)
                    Text("Protocolo: ${inc.protocolAction}", style = MaterialTheme.typography.labelSmall, color = BrandColors.Slate600)
                }
            }
        }
    }

    if (showAddDialog) {
        var space by remember { mutableStateOf("Patio / Fila Lavabos") }
        var observation by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registro Preventivo LOPIVI (Sin Nombres)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Describe únicamente la zona y el hecho objetivo (nunca datos identificativos de menores).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.Slate600
                    )
                    OutlinedTextField(
                        value = space,
                        onValueChange = { space = it },
                        label = { Text("Espacio o zona escolar") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = observation,
                        onValueChange = { observation = it },
                        label = { Text("Hecho objetivo / situación observada") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (space.isNotBlank() && observation.isNotBlank()) {
                            onRecordManualLopivi(space, observation, 2)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_lopivi_note_button")
                ) {
                    Text("Registrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }

    activeSeal?.let { seal ->
        AlertDialog(
            onDismissRequest = { activeSeal = null },
            title = { Text("Certificado Técnico SonoKalma®") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Centro: CEIP / Ikastola Indautxu")
                    Text("Tiempo en calma: $calmRatioPct% · Nivel medio: ${currentAvgDb.toInt()} dB")
                    Text("Registros preventivos LOPIVI: ${incidents.size}")
                    Text("Sello HMAC: ${seal.sealCode}", style = MaterialTheme.typography.labelLarge, color = BrandColors.TealEduDark)
                    Text("SHA-256: ${seal.sha256Prefix} (${seal.issuedDate})", style = MaterialTheme.typography.labelSmall, color = BrandColors.Slate600)
                }
            },
            confirmButton = {
                Button(onClick = { activeSeal = null }) { Text("Cerrar") }
            }
        )
    }
}
