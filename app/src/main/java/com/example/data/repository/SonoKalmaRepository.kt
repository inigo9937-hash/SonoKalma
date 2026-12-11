package com.example.data.repository

import com.example.data.db.DatabaseSeed
import com.example.data.db.LopiviIncidentEntity
import com.example.data.db.SonoKalmaDao
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class SonoKalmaRepository(private val dao: SonoKalmaDao) {
    val spaces = dao.observeSpaces()
    val jantokiTables = dao.observeJantokiTables()
    val fairPlayTeams = dao.observeFairPlayTeams()
    val satelliteNodes = dao.observeSatelliteNodes()
    val lopiviIncidents = dao.observeLopiviIncidents()

    suspend fun initSeed() {
        DatabaseSeed.ensureSeeded(dao)
    }

    private fun nowStamp(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))

    suspend fun updateJantokiTable(tableId: Int, deltaStars: Int, deltaWarnings: Int) {
        dao.updateJantokiTable(tableId, deltaStars, deltaWarnings)
    }

    suspend fun resetJantokiTables() {
        dao.resetJantokiTables()
    }

    suspend fun awardGreenLight(teamId: String, isAutoStreak: Boolean, points: Int) {
        val team = dao.getFairPlayTeam(teamId) ?: return
        val newGreens = team.greenLightsCount + if (isAutoStreak) 0 else 1
        val newStreaks = team.autoCalmStreaks + if (isAutoStreak) 1 else 0
        val newScore = team.fairPlayScore + points.coerceIn(1, 30)
        val newBadge = when {
            newScore >= 300 -> "💎 Diamante Esmeralda"
            newScore >= 200 -> "🟢 Insignia Esmeralda"
            newScore >= 130 -> "🥇 Oro Fair Play"
            else -> "🥈 Plata Cooperativa"
        }
        dao.updateFairPlayTeam(
            team.copy(
                greenLightsCount = newGreens,
                autoCalmStreaks = newStreaks,
                fairPlayScore = newScore,
                badgeLevel = newBadge
            )
        )
    }

    suspend fun triggerSatelliteStimulus(
        nodeCode: String,
        db: Int,
        stimulus: String,
        spaceName: String,
        autoLog: Boolean
    ) {
        val hhmmss = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        dao.updateSatelliteNode(nodeCode, db, stimulus, hhmmss)
        if (autoLog && db >= 80) {
            recordLopiviIncident(
                spaceName = spaceName,
                channel = "satellite",
                category = "Pico agudo ($db dB) captado por Nodo Satélite $nodeCode",
                severity = if (db >= 84) 3 else 2,
                peakDb = db,
                protocolAction = "Estímulo remoto + Micro-pausa preventiva 432 Hz"
            )
        }
    }

    suspend fun recordLopiviIncident(
        spaceName: String,
        channel: String,
        category: String,
        severity: Int,
        peakDb: Int?,
        protocolAction: String
    ) {
        dao.insertLopiviIncident(
            LopiviIncidentEntity(
                id = "inc-${UUID.randomUUID().toString().take(8)}",
                spaceName = spaceName.take(80),
                occurredAt = nowStamp(),
                channel = channel,
                category = category.take(140),
                severity = severity.coerceIn(1, 3),
                peakDb = peakDb,
                protocolAction = protocolAction.take(160)
            )
        )
    }
}
