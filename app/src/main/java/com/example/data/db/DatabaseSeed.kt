package com.example.data.db

object DatabaseSeed {
    suspend fun ensureSeeded(dao: SonoKalmaDao) {
        if (dao.getSpaceCount() > 0) return

        dao.insertSpaces(
            listOf(
                SchoolSpaceEntity("ws-edu-1", "Jantoki Principal (2 Turnos)", "dining_hall", 74),
                SchoolSpaceEntity("ws-edu-2", "Aula 4º Primaria B", "classroom", 64),
                SchoolSpaceEntity("ws-edu-3", "Polideportivo Fair Play", "sports_court", 78)
            )
        )

        dao.insertJantokiTables(
            listOf(
                JantokiTableEntity(1, "Mesa 1 · Esmeralda", 0xFF10B981, 6, 0),
                JantokiTableEntity(2, "Mesa 2 · Océano", 0xFF3B82F6, 5, 1),
                JantokiTableEntity(3, "Mesa 3 · Ámbar", 0xFFF59E0B, 4, 2),
                JantokiTableEntity(4, "Mesa 4 · Violeta", 0xFF8B5CF6, 7, 0),
                JantokiTableEntity(5, "Mesa 5 · Coral", 0xFFF43F5E, 5, 1),
                JantokiTableEntity(6, "Mesa 6 · Turquesa", 0xFF06B6D4, 6, 0)
            )
        )

        dao.insertFairPlayTeams(
            listOf(
                FairPlayTeamEntity("team-mun-1", "deporte_escolar_municipal", "CEIP / Ikastola Indautxu · Infantil", "Liga Escolar Municipal Bilbao", 24, 14, 1, 307, "💎 Diamante Esmeralda"),
                FairPlayTeamEntity("team-mun-2", "deporte_escolar_municipal", "Ikastola Karmengo · Alevín Mixto", "Liga Escolar Municipal Bilbao", 21, 12, 0, 270, "🟢 Insignia Esmeralda"),
                FairPlayTeamEntity("team-mun-3", "deporte_escolar_municipal", "Colegio Cervantes · Deporte Base", "Liga Escolar Municipal Bilbao", 17, 10, 2, 214, "🟢 Insignia Esmeralda"),
                FairPlayTeamEntity("team-int-1", "jantoki_aulas", "Mesa 4 Violeta + Mesa 1 Esmeralda", "Jantoki Turno 1 · Primaria", 19, 15, 0, 265, "🟢 Insignia Esmeralda"),
                FairPlayTeamEntity("team-int-2", "jantoki_aulas", "Aula 4º Primaria B (Globo)", "Edificio Principal", 16, 11, 1, 212, "🟢 Insignia Esmeralda")
            )
        )

        dao.insertSatellites(
            listOf(
                SatelliteNodeEntity("SAT-PATIO-01", "Móvil Monitora Turno 1", "Esquina Lavabos Jantoki", 54, "NORMAL", "13:35"),
                SatelliteNodeEntity("SAT-GRADA-02", "Nodo Grada Lateral", "Polideportivo Escolar", 58, "NORMAL", "13:30"),
                SatelliteNodeEntity("SAT-AULA-03", "Tablet Rincón Lectura", "Aula 4º Primaria B", 47, "NORMAL", "13:20")
            )
        )

        dao.insertLopiviIncidents(
            listOf(
                LopiviIncidentEntity(
                    id = "inc-edu-1",
                    spaceName = "Jantoki Principal",
                    occurredAt = "2026-12-03 13:42",
                    channel = "satellite",
                    category = "Pico agudo captado por Nodo Satélite en fila lavabos",
                    severity = 2,
                    peakDb = 85,
                    protocolAction = "Refuerzo visual monitora en pasillo + Micro-pausa cuenco 432 Hz"
                ),
                LopiviIncidentEntity(
                    id = "inc-edu-2",
                    spaceName = "Jantoki Principal",
                    occurredAt = "2026-12-02 14:10",
                    channel = "manual_zone",
                    category = "Aislamiento o exclusión reiterada en Mesa 3 Ámbar",
                    severity = 3,
                    peakDb = 77,
                    protocolAction = "Rotación cooperativa de asientos + Comunicación Coordinación Bienestar LOPIVI"
                )
            )
        )
    }
}
