# Fase 03.4a — Separación de preparación de voz
Fecha: 2026-12-10. Rama refactor/03-1-offline-narrator.
Base verificada: ejecución #74, 47847954339; verify y android-regression success. La reproducción audible del audio local y las grabaciones de fábrica siguen pendientes.
## Implementación
- SpeechChunkFactory.kt aloja el modelo SpeechChunk y la preparación de fragmentos antes privada en NarrationService. No depende de Android Service, TTS, Room ni I/O. Conserva límites de arranque 550 y de búfer 1800 caracteres, reglas de segmentación, mapa de offsets, generación y tratamiento de espacios.
- NarrationService delega la preparación; no se modifica el orden de encolado, las acciones, el audio focus, la música, la UI ni la persistencia. Se elimina prepareSpeechText, método privado sin llamadas que duplicaba una versión antigua del normalizador.
- SpeechChunkFactoryTest: cinco pruebas unitarias para texto vacío/agotado, offsets absolutos y generación, límites de fragmento, correcciones y mapa de offsets, avance consecutivo. No representan una prueba audible de TTS.
## Alcance
Comparación con f906182: servicio 86 líneas eliminadas y 1 añadida; dos nuevos archivos de código/pruebas. Separación incremental, no se da por completada Clean Architecture: quedan notificación/sesión multimedia, coordinación de cola y persistencia ordenada. No se modifica main, firma, base de datos ni se publica APK.
## Verificación
Código/pruebas dfeac45fe6f02856a45e27890781567de4e9ebbd. CI nueva pendiente de confirmar, así como pruebas físicas.
