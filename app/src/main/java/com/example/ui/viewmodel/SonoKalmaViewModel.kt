package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AcousticEngine
import com.example.core.audio.AcousticTelemetryState
import com.example.core.audio.AmbientTrackKind
import com.example.core.audio.AudioInputMode
import com.example.core.audio.HarmonicToneKind
import com.example.data.db.AppDatabase
import com.example.data.db.FairPlayTeamEntity
import com.example.data.db.JantokiTableEntity
import com.example.data.db.LopiviIncidentEntity
import com.example.data.db.SatelliteNodeEntity
import com.example.data.db.SchoolSpaceEntity
import com.example.data.repository.SonoKalmaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SonoKalmaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).sonoKalmaDao()
    private val repository = SonoKalmaRepository(dao)
    private val acousticEngine = AcousticEngine(viewModelScope)

    val acousticState: StateFlow<AcousticTelemetryState> = acousticEngine.state

    val spaces: StateFlow<List<SchoolSpaceEntity>> = repository.spaces
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jantokiTables: StateFlow<List<JantokiTableEntity>> = repository.jantokiTables
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fairPlayTeams: StateFlow<List<FairPlayTeamEntity>> = repository.fairPlayTeams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val satelliteNodes: StateFlow<List<SatelliteNodeEntity>> = repository.satelliteNodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lopiviIncidents: StateFlow<List<LopiviIncidentEntity>> = repository.lopiviIncidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSpaceId = MutableStateFlow("ws-edu-1")
    val selectedSpaceId: StateFlow<String> = _selectedSpaceId.asStateFlow()

    private val _microPauseSec = MutableStateFlow(0)
    val microPauseSec: StateFlow<Int> = _microPauseSec.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var pauseJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initSeed()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun postNotice(msg: String) {
        _snackbarMessage.value = msg
    }

    fun selectSpace(space: SchoolSpaceEntity) {
        _selectedSpaceId.value = space.id
        acousticEngine.updateConfig(thresholdDb = space.thresholdDb, hysteresisSec = 4)
        postNotice("Espacio activo: ${space.name} (Umbral ${space.thresholdDb} dB)")
    }

    fun switchAcousticMode(mode: AudioInputMode, hasRecordPermission: Boolean) {
        acousticEngine.switchMode(mode, hasRecordPermission)
    }

    fun updateAcousticThreshold(thresholdDb: Int) {
        acousticEngine.updateConfig(thresholdDb = thresholdDb, hysteresisSec = 4)
    }

    fun setAutoRelaxMusicEnabled(enabled: Boolean) {
        acousticEngine.setAutoRelaxMusicEnabled(enabled)
        postNotice(
            if (enabled) "Música relajante automática activada al superar el límite"
            else "Activación automática de música relajante desactivada"
        )
    }

    fun selectAmbientTrack(track: AmbientTrackKind) {
        acousticEngine.selectAmbientTrack(track)
    }

    fun toggleManualRelaxMusic() {
        acousticEngine.toggleManualRelaxingMusic()
    }

    fun playHarmonicTone(kind: HarmonicToneKind) {
        acousticEngine.playHarmonicTone(kind)
    }

    fun startMicroPause60s() {
        pauseJob?.cancel()
        _microPauseSec.value = 60
        acousticEngine.playHarmonicTone(HarmonicToneKind.BOWL_432HZ)
        pauseJob = viewModelScope.launch {
            while (_microPauseSec.value > 0 && isActive) {
                delay(1000)
                _microPauseSec.update { (it - 1).coerceAtLeast(0) }
            }
        }
    }

    fun stopMicroPause() {
        pauseJob?.cancel()
        _microPauseSec.value = 0
    }

    fun updateJantokiTable(tableId: Int, deltaStars: Int, deltaWarnings: Int) {
        viewModelScope.launch {
            repository.updateJantokiTable(tableId, deltaStars, deltaWarnings)
            if (deltaStars > 0) acousticEngine.playHarmonicTone(HarmonicToneKind.GREEN_FANFARE)
        }
    }

    fun resetJantokiTurno() {
        viewModelScope.launch {
            repository.resetJantokiTables()
            postNotice("Contadores de mesas Jantoki reiniciados para el nuevo turno")
        }
    }

    fun awardGreenLight(teamId: String, isAutoStreak: Boolean, points: Int) {
        viewModelScope.launch {
            repository.awardGreenLight(teamId, isAutoStreak, points)
            acousticEngine.playHarmonicTone(HarmonicToneKind.GREEN_FANFARE)
            postNotice("Luz Verde Fair Play (+$points pts) otorgada")
        }
    }

    fun triggerSatelliteStimulus(nodeCode: String, db: Int, stimulus: String, spaceName: String, autoLog: Boolean) {
        acousticEngine.updateConfig(
            thresholdDb = acousticState.value.thresholdDb,
            hysteresisSec = 4,
            remoteDb = db,
            remoteSourceNode = nodeCode,
            remoteStimulusKind = stimulus
        )
        viewModelScope.launch {
            repository.triggerSatelliteStimulus(nodeCode, db, stimulus, spaceName, autoLog)
            postNotice("Nodo $nodeCode: $db dB transmitido al semáforo")
        }
    }

    fun recordManualLopiviNote(spaceName: String, observation: String, severity: Int) {
        viewModelScope.launch {
            repository.recordLopiviIncident(
                spaceName = spaceName,
                channel = "manual_zone",
                category = observation,
                severity = severity,
                peakDb = acousticState.value.currentDb.toInt(),
                protocolAction = "Comunicación preventiva a Coordinación de Bienestar LOPIVI (0 PII)"
            )
            postNotice("Observación espacial LOPIVI registrada (sin datos personales)")
        }
    }

    override fun onCleared() {
        super.onCleared()
        acousticEngine.release()
    }
}
