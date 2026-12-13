# Uso de IA durante el desarrollo

## Herramientas

- **Cursor** (modo Agent, chat del proyecto): scaffolding, implementación por pasos, pruebas y revisión de diffs antes de aceptar cambios.
- La aplicación **no** usa un modelo real: el análisis es simulado por reglas (`AnalizadorSimulado`). No se realizaron pruebas con IA real en el producto.

## Método

- Prompts alineados al enunciado y a la guía de la prueba (contratos exactos del mock, seguridad, límites de tiempo).
- Trabajo en **pasos pequeños**; revisión de cada diff antes de seguir.
- Verificación con comandos del repo (`npm run dev`, `npm test`, `npm --prefix frontend run build`, Inspector MCP, etc.).
- Detalle ampliado de prompts y salidas: historial del chat en Cursor y commit asociado a cada entrega relevante.

## Evidencias (4 casos)

Cada caso resume qué se pidió a la IA, qué se aprovechó, qué se corrigió manualmente o se reorientó, cómo se comprobó y el commit donde quedó el resultado.

### 1. Scripts npm en Windows (portabilidad Maven)

- **Qué se pidió a la IA:** que `npm test` y `npm run backend` funcionen en Windows sin `cd backend && ./mvnw` (cmd.exe no reconoce `./mvnw`).
- **Qué se aproveché:** la idea de un wrapper Node sin dependencias que delegue en `mvnw.cmd` en `win32` y en `./mvnw` en otros SO, con `cwd` en `backend/`.
- **Qué corregí:** además del wrapper (`scripts/mvnw.mjs`), en el mismo ciclo se añadió `spring-boot-jackson2` y `preferred-json-mapper: jackson2` para compilar con Spring Boot 4 en JDK 21, y pequeños arreglos de compilación en tests/servicios que bloqueaban `npm test`.
- **Cómo lo comprobé:** `npm test` en verde en PowerShell (23 tests Java + 3 Node).
- **Commit:** `c8318d3` — *Fix Windows npm scripts and Spring Boot 4 Jackson compile path.*

### 2. Analizador simulado — tema de `accion_recomendada` desde el título

- **Qué se pidió a la IA:** corregir un falso positivo: título «Falla en impresora del piso 3» con «facturas» en la descripción recomendaba «Revisar el servicio de facturación» en lugar de impresión.
- **Qué se aproveché:** mantener categoría/prioridad/comercial en título+descripción y aislar el cambio al tema de la acción en incidentes tecnológicos.
- **Qué corregí:** búsqueda del tema **primero en el título** y luego en la descripción; prefijo `impresor` → «impresión»; orden de temas existentes más impresor al final; dos pruebas nuevas sin tocar `salidaDelEjemploDelEnunciado`.
- **Cómo lo comprobé:** `npm test` (23/23 en backend); prueba manual de solicitud **SOL-011** con el mismo título/descripción → `accion_recomendada` «Revisar el servicio de impresión».
- **Commit:** `786fe7f` — *fix analizador: tema desde el título + impresora*

### 3. MCP — annotations de solo lectura

- **Qué se pidió a la IA:** que Cursor deje de clasificar `consultar_solicitudes_pendientes` como herramienta de escritura (“Writes”).
- **Qué se aproveché:** el bloque `annotations` soportado por `@modelcontextprotocol/sdk` 1.32.2 en `registerTool`.
- **Qué corregí:** añadí `readOnlyHint: true`, `destructiveHint: false`, `idempotentHint: true`, `openWorldHint: false` sin cambiar SQL, auth ni esquema; la garantía real sigue siendo SQLite abierta con `readOnly: true`.
- **Cómo lo comprobé:** MCP Inspector `tools/list` muestra `readOnlyHint: true` en la herramienta.
- **Commit:** `bea0357` — *fix MCP: annotations readOnlyHint*

### 4. Evidencia MCP — archivo UTF-8 en Windows

- **Qué se pidió a la IA:** documentar una invocación MCP sin tildes corruptas al capturar salida desde PowerShell.
- **Qué se aproveché:** redirigir la salida del Inspector con `cmd /c` para que el archivo quede en UTF-8 legible.
- **Qué corregí:** generé `docs/evidencias/mcp-invocacion.txt` con ese método en lugar de pegar stdout de la consola (página de códigos distinta a UTF-8).
- **Cómo lo comprobé:** abrir `docs/evidencias/mcp-invocacion.txt` y comprobar texto legible; captura en `docs/evidencias/mcp-cursor.png`.
- **Commit:** `e1dd043` — *docs: evidencias del reto MCP*

## Correcciones típicas en este stack (checklist de la guía)

Referencia de lo que se vigiló al revisar sugerencias del agente:

- `ddl-auto=validate` o `update` con SQLite → en el proyecto quedó `ddl-auto: none` y esquema Flyway.
- Paquetes de test de Spring Boot 3 vs `org.springframework.boot.webmvc.test.autoconfigure` (Boot 4).
- Sesión: guardar `SecurityContext` tras login (`HttpSessionSecurityContextRepository`, `changeSessionId`).
- Charset UTF-8 en 401 (`ProblemDetailHttpWriter` / `setCharacterEncoding("UTF-8")`).
- Timeouts y **sin** reintentos automáticos en POST de notificaciones.
- Llamadas HTTP **fuera** de `@Transactional`.
- Campo `accion_recomendada` en snake_case en JSON.
- Regex de palabras (`red` vs `crédito`).
- Aplicar sugerencia de IA en UI solo tras `ConfirmDialog`.

## Lo que no delegué

- Decisiones de arquitectura, seguridad y contratos (enums, rutas, códigos de error, contrato del mock).
- Aprobación paso a paso y mensajes de aceptación manual.
- Revisión final de cada archivo entregado y de que no haya secretos en el repositorio.