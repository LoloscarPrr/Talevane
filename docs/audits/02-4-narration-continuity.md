# Fase 02.4 — Continuidad de narración
Fecha: 2026-12-02.
## Baseline comprobada
GitHub Actions run 46800413403: verify 143185108970 success, android-regression 143187073339 success. Logs: BUILD SUCCESSFUL en ambas etapas, 8 pruebas instrumentadas completadas en emulador API 30/Android 11. APK debug app.talevane.reader, 0.7.12, versionCode 41, certificado temporal; no se publicó APK ni se comprobó actualización con firma persistente. Base: corrección SDK 5f267f2. Pruebas unitarias completadas según job verify. No equivale a validación audible o de dispositivo físico.
## Cambios posteriores
LatestBookLoad: gate de solicitudes en hilo principal. Cancela solicitudes obsoletas al iniciar otro libro, pausar, detener o destruir servicio. La consulta Room se ejecuta en IO; solo el resultado vigente puede iniciar reproducción. Errores de carga se muestran sin reactivar solicitudes canceladas. Callbacks de rango TTS actualizan estado en hilo principal con comprobación de generación; evita escrituras de estado desde una generación antigua después de pausa/cambio.
Cuatro pruebas unitarias nuevas del gate: última solicitud gana, cancelación, no doble finalización, cancelación seguida de nueva solicitud. Se preserva narración offline, texto y esquema de datos.
## Pendientes
Nueva ejecución de CI para estos cambios, pruebas de servicio real (pausa durante carga, cambio rápido de libro), foco de audio, desconexión de auriculares, orden y durabilidad de escrituras de progreso, prueba de 60 minutos en teléfono, firma persistente. Música adaptativa todavía presente, no se añadió IA neuronal. No se certifica fase 02 completa. Main no modificada.
