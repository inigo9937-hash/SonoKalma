# SonoKalma — Aplicación Android Independiente (Kotlin + Jetpack Compose)

Aplicación Android nativa (Material Design 3, Jetpack Compose, Room + KSP) dedicada exclusivamente a **SonoKalma® (Bienestar Acústico Escolar, Jantoki y Liga Fair Play)** bajo cumplimiento LOPIVI 8/2021 y RGPD Art. 8:

1. **Semáforo Acústico (`Semáforo`)**: Medidor en tiempo real (`AudioRecord` en RAM sin grabación + simuladores y nodos satélite), selector de espacio escolar (*Jantoki*, *Aula 4º B*, *Polideportivo*), histéresis anti-picos, Micro-Pausa guiada de 60 segundos con cuenco tibetano a 432 Hz y campana armónica suave.
2. **Jantoki y Fair Play (`Jantoki`)**: Gestión de las 6 mesas de comedor escolar con estrellas, avisos y reinicio de turno, más la Liga Escolar de Luz Verde Fair Play con rachas de calma e insignias.
3. **Mapa Preventivo y Nodos (`LOPIVI`)**: Bloqueo estricto de reconocimiento verbal en menores, nodos satélite escolares QR, registro espacial anónimo LOPIVI y sello técnico HMAC-SHA256 de convivencia.

## Compilación

- `./gradlew :app:assembleDebug`
