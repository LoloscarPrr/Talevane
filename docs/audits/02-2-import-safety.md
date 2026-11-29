# Fase 02.2 — Seguridad de importación
Fecha: 2026-11-29. Base: audit/00-technical-functional. No cambios a main, applicationId, Room ni firma.

## Implementación
- ImportSafety.kt (5a9f4f4): copia acotada, lectura limitada de entradas ZIP, presupuesto acumulado, parser XML para UTF-8/UTF-16 con rechazo de DTD/entidades y resolver que impide recursos externos. Límites provisionales: archivo de entrada 128 MiB para PDF/EPUB/DOCX y sondeo ZIP; TXT 8 MiB; 8 MiB por entrada ZIP leída; 32 MiB acumulados de entradas leídas por importación; máximo 10.000 entradas. No es un límite global de memoria de PDFBox/DOM ni defensa completa frente a documentos maliciosos.
- 462cf86: DOCX usa la protección compartida. Se conserva la extracción OMML y los idiomas.
- 9980b0b: EPUB usa la protección XML/ZIP y finally para eliminar temporales. PDF y TXT tienen entrada acotada.
- 04f6ef9: sondeo de archivos Word ambiguos usa directorio central ZIP, sin expandir entradas. Se conserva detección DOCX cuando la extensión/MIME son ambiguos; no sondear PDF/EPUB/TXT reconocidos salvo DOCX declarado por MIME. Los documentos ambiguos requieren una copia temporal acotada adicional.
- 7228c6b: seis pruebas unitarias para ImportSafety.
- c4e1b2a: tres pruebas instrumentadas de EPUB (metadatos y orden), DOCX (texto y acentos), EPUB corrupto (rechazo y eliminación de copia temporal).

## Evidencia de ejecución
Compilación local del archivo ImportSafety.kt con Kotlin/JVM y Java 21. Hash git del archivo local idéntico al blob db5bf894abb46f6f162515bf4c1598a9327a6317. Harness local equivalente a los seis métodos JUnit: 6/6 PASS (límite exacto, exceso de flujo, UTF-8/16, rechazo de DTD/entidades externas, UTF-8 inválido, ZIP con entrada demasiado grande). No afirmar que JUnit/Gradle Android o el workflow completo pasaron: no se ejecutaron aquí.

## Pendientes
Validar límites con libros reales antes de promover; los archivos que superen las cuotas se rechazan intencionalmente. El guard XML es conservador y puede rechazar documentos con DTD legítimo u otras codificaciones; compatibilidad Android y documentos reales pendientes. Se necesita validar PDFBox, OCR por página (PDF mixto), límites de memoria y cancelación; PDF tiene límite de archivo de entrada pero no de memoria expandida. TXT y EPUB siguen asumiendo UTF-8; no hay reescritura del parser XHTML. Verificar fixtures instrumentados, Room y paginación en CI. No hay APK nueva ni resultado de CI confirmado. Fase 02 abierta. Próximo paso propuesto: validar CI Android y pruebas de documentos antes de intervenir narración y retirar infraestructura adaptativa.
