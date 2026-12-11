package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SonoKalmaDao {
    @Query("SELECT * FROM school_spaces ORDER BY id ASC")
    fun observeSpaces(): Flow<List<SchoolSpaceEntity>>

    @Query("SELECT * FROM jantoki_tables ORDER BY id ASC")
    fun observeJantokiTables(): Flow<List<JantokiTableEntity>>

    @Query("SELECT * FROM fairplay_league_teams ORDER BY fairPlayScore DESC")
    fun observeFairPlayTeams(): Flow<List<FairPlayTeamEntity>>

    @Query("SELECT * FROM satellite_nodes ORDER BY code ASC")
    fun observeSatelliteNodes(): Flow<List<SatelliteNodeEntity>>

    @Query("SELECT * FROM lopivi_incidents ORDER BY occurredAt DESC")
    fun observeLopiviIncidents(): Flow<List<LopiviIncidentEntity>>

    @Query("SELECT COUNT(*) FROM school_spaces")
    suspend fun getSpaceCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpaces(items: List<SchoolSpaceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJantokiTables(items: List<JantokiTableEntity>)

    @Query("UPDATE jantoki_tables SET stars = MAX(0, stars + :deltaStars), warnings = MAX(0, warnings + :deltaWarnings) WHERE id = :tableId")
    suspend fun updateJantokiTable(tableId: Int, deltaStars: Int, deltaWarnings: Int)

    @Query("UPDATE jantoki_tables SET stars = 0, warnings = 0")
    suspend fun resetJantokiTables()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFairPlayTeams(items: List<FairPlayTeamEntity>)

    @Query("SELECT * FROM fairplay_league_teams WHERE id = :teamId LIMIT 1")
    suspend fun getFairPlayTeam(teamId: String): FairPlayTeamEntity?

    @Update
    suspend fun updateFairPlayTeam(team: FairPlayTeamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSatellites(items: List<SatelliteNodeEntity>)

    @Query("UPDATE satellite_nodes SET lastDb = :db, stimulus = :stimulus, updatedAt = :updatedAt WHERE code = :code")
    suspend fun updateSatelliteNode(code: String, db: Int, stimulus: String, updatedAt: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLopiviIncident(item: LopiviIncidentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLopiviIncidents(items: List<LopiviIncidentEntity>)
}
