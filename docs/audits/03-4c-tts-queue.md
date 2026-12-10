# Fase 03.4c — Coordinación de cola TTS
Fecha: 2026-12-10. Rama refactor/03-4c-tts-queue, derivada de 941073ad0242b4206090c26122ffa55e7bbbf779 para no cancelar la ejecución #81 aún pendiente al comenzar.
## Implementación
NarrationQueue encapsula generación, reservas, IDs, avance de cola y capacidad de tres fragmentos. Las mutaciones y consultas de callbacks TTS ahora se realizan en el hilo principal; los trabajos de preparación siguen en IO. Cada reinicio invalida reservas y callbacks antiguos. Se ignoran callbacks sin ID registrado y se evita completar dos veces un fragmento. Una detención inesperada de una locución vigente pausa la narración, conserva el mecanismo existente de guardado y exige reanudación manual. El agotamiento de la cola tras espacios finales puede finalizar aunque isSpeaking siga activo. No se cambian los límites 550/1800, normalizador, voces, interfaz, música, esquema o firma.
## Pruebas
Siete nuevas pruebas unitarias de capacidad, reservas duplicadas, generaciones obsoletas, completado idempotente, registro duplicado, agotamiento y descarte. No equivalen a una prueba audible del motor TTS. Pendiente validar CI de ambas ramas, continuidad de voz, pausas, cambios rápidos y final de libro en dispositivo físico. Persistencia ordenada sigue pendiente de 03.4d.
## Alcance
No se ha integrado ni publicado APK; main permanece intacta. CI habilitada para esta rama, con concurrencia por ref. Código y pruebas en 0c3eba15b027e644446a330be4eb4037096c75cc; workflow en 9ee4360d8cc975d11e0a0d906542105256df7da1.
