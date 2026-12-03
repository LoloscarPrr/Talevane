# Fase 02.5 — Interrupciones de audio
Fecha: 2026-12-03. Rama audit/00-technical-functional.
## Baseline anterior
Run 46998547473 (#37), commit 2eee174: verify y android-regression completados con éxito. Incluye LatestBookLoad y sus pruebas de política; no demuestra por sí solo el comportamiento audible ni todos los escenarios de servicio real.
## Cambios
- NarrationAudioFocus: solicita AUDIOFOCUS_GAIN con atributos MEDIA/SPEECH, sin ganancia diferida; pausa al perder foco permanente, temporal o duck. Invalida callbacks de solicitudes abandonadas mediante generación. Libera foco al pausar, detener, terminar, fallar y destruir el servicio.
- NarrationService: exige foco concedido antes de encolar voz; ante rechazo comunica que el audio está ocupado. Receptor dinámico no exportado de ACTION_AUDIO_BECOMING_NOISY durante vida del servicio; pausa voz y música y cancela cargas pendientes al recibir evento con reproducción solicitada/activa. No agrega permisos de telefonía ni Bluetooth. Inicialización TTS vuelve al hilo principal si procede.
- Reanudación manual por decisión conservadora: no reiniciar automáticamente tras llamada, ganancia de foco ni reconexión. Se mantiene la ruta existente de persistencia de posición en pauseNarration, sin certificar durabilidad de escrituras.
- AudioInterruptionPolicyTest: cinco métodos unitarios para pérdida, interrupción temporal, duck, ganancia y otros eventos.
## Validación pendiente
CI de los commits nuevos; no se ha ejecutado localmente el servicio Android. Pruebas físicas: llamada, notificación que solicita foco, otra aplicación multimedia, Bluetooth y cable, reconexión sin auto-reproducción, recuperación manual y posición. El comportamiento depende de eventos del sistema y del motor TTS; sin promesa de pausa instantánea o universal. Revisar casos de carrera y orden de persistencia pendientes. No se ha publicado APK, cambiado firma, esquema, main ni retirado aún el motor musical adaptativo.
