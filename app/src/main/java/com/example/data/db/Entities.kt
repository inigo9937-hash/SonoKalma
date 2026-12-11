package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "school_spaces")
data class SchoolSpaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val environmentType: String, // "dining_hall" | "classroom" | "sports_court"
    val thresholdDb: Int
)

@Entity(tableName = "jantoki_tables")
data class JantokiTableEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val colorHex: Long,
    val stars: Int,
    val warnings: Int
)

@Entity(tableName = "fairplay_league_teams")
data class FairPlayTeamEntity(
    @PrimaryKey val id: String,
    val division: String, // "deporte_escolar_municipal" | "jantoki_aulas"
    val teamName: String,
    val entityName: String,
    val greenLightsCount: Int,
    val autoCalmStreaks: Int,
    val redWarnings: Int,
    val fairPlayScore: Int,
    val badgeLevel: String
)

@Entity(tableName = "satellite_nodes")
data class SatelliteNodeEntity(
    @PrimaryKey val code: String,
    val name: String,
    val location: String,
    val lastDb: Int,
    val stimulus: String,
    val updatedAt: String
)

@Entity(tableName = "lopivi_incidents")
data class LopiviIncidentEntity(
    @PrimaryKey val id: String,
    val spaceName: String,
    val occurredAt: String,
    val channel: String, // "acoustic" | "satellite" | "manual_zone"
    val category: String,
    val severity: Int,
    val peakDb: Int?,
    val protocolAction: String
)
