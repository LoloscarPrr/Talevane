# Fase 02.3 — Narración local
Fecha: 2026-11-29. Rama de auditoría; main, identidad de paquete, Room y firma sin cambios.

## Implementado
- 7be1312, 010f34c, 6f1eff2: selección automática y guardada, previsualización y cola de TTS rechazan voces marcadas como dependientes de red o sin datos instalados. En caso de ausencia de voz local, se informa y se solicita instalarla desde ajustes; no fallback automático online. Esto depende de metadatos honestos del motor TTS y debe probarse en modo avión.
- 68cd9d3–d52ec2e: volumen de voz independiente de música, persistido en SharedPreferences, aplicado por KEY_PARAM_VOLUME a cada fragmento, conectado por cliente/gateway/casos de uso/ViewModel/UI. Rango 0–100%, pasos de 10%. Por defecto 100% para preservar ganancia anterior (1.0); Android TTS no garantiza amplificación por encima de 1.0. La preferencia anterior de volumen medio equivalente al original requeriría otra estrategia, no se simula ganancia inexistente. Cambio durante narración reconstruye cola desde posición disponible; revisar continuidad y motores sin callbacks de rango.
- dacdaa4, 29c472e: segmentador puro prioriza párrafo, página, puntuación y espacios; protege pares UTF-16, permite progreso con tokens largos; conserva buffer existente y evita que callback de generación obsoleta elimine una entrada nueva.
- 8479a78: normalización de habla conserva saltos dobles reales y separadores de página; saltos de línea visuales simples siguen como espacios, sin inventar signos de puntuación. Mantiene mapeo de offsets. La duración de pausas depende del motor; no se han implementado silencios temporizados.
- 925c21c: siete tests JUnit nuevos (seis de segmentación, uno de normalización).

## Evidencia
Compilado SpeechChunkPlanner.kt con Kotlin/JVM y ejecutado harness de seis comprobaciones: párrafo, oración, palabra, token largo, par sustituto UTF-16, reconstrucción exacta de texto y límites. 6/6 PASS. Hash local idéntico a blob 096792fa7d73337bd8fcfb7ef212c3157cc5802e. No se ejecutó el séptimo test de normalización ni Gradle Android. No se afirma que reproducción audible, volumen, voces locales, pausas o notificaciones funcionen correctamente en dispositivo.

## Pendientes y gates
Confirmar CI, compilar e instalar, comparar certificado previo, probar español e inglés en modo avión con voces instaladas, volumen y velocidad, 60 minutos de escucha, pantalla apagada, foco de audio, auriculares y recuperación. Revisar carreras de cambio de libro y persistencia, calibrar pausas reales. El motor de música adaptativa sigue en código hasta siguiente intervención; no se ha añadido música relajante todavía. No IA neuronal añadida. Fase 02 sigue abierta; no APK.
