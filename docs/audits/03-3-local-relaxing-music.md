# Fase 03.3 — Música relajante local
Fecha: 2026-12-07. Rama refactor/03-1-offline-narrator.
Base: ejecución #61 (47747476846) exitosa en verify y android-regression.
## Implementación
- LocalMusicFile: selección por Android OpenDocument, copia privada de un único audio hasta 64 MiB, IO fuera del hilo principal, validación de metadatos, reemplazo atómico; conserva el archivo previo ante fallo de importación. No descarga automática ni permiso de almacenamiento global. Seleccionar un proveedor remoto podría requerir conexión durante la importación; una vez copiado no necesita conexión.
- RelaxingMusicPlayer: MediaPlayer con preparación asíncrona, bucle, volumen propio y liberación al pausar/detener/fallar/terminar/destruir la narración. Reutiliza el foco de audio del servicio. Música sólo con narración activa, activación manual, volumen inicial 15%, preferencias persistentes. Al reanudar reinicia la pista. Error de música desactiva música sin detener la voz.
- Controles de archivo, activación y volumen en ReaderScreen; estado y acciones por gateway/casos de uso. Cinco pruebas unitarias de política (activación, pausa, disponibilidad, silencio, límites de volumen).
## Límites y decisiones
No incluye grabaciones de fábrica ni playlist; el usuario elige un archivo local. No se ha validado una licencia de distribución de grabaciones; catálogo integrado queda pendiente. El importador no comprueba licencias ni garantiza que cualquier formato seleccionado sea reproducible. No elimina paquetes antiguos. No modifica firma, Room, main ni publica APK.
## Validación
Commit de código y pruebas: 402489de5ba9d9ed91c4d1fe5a011c58f7561dca. Pendientes CI, prueba de importación/reproducción de audio real y volumen, pausa por llamada/Bluetooth y error de audio, memoria/energía y prueba en teléfono. La política unitaria no sustituye pruebas reales de MediaPlayer.
