# Uso de IA durante el desarrollo

## Herramientas

- **Cursor** (modo Agent, modelo [COMPLETAR], plan [COMPLETAR]): scaffolding, implementación por pasos (1–11), pruebas y revisión de diffs.
- La aplicación **no** usa un modelo real: el análisis es simulado por reglas (`AnalizadorSimulado`). No se realizaron pruebas con IA real en el producto.

## Método

- Archivo de reglas **`.cursor/rules/prueba-tecnica.mdc`** (referenciado en el Paso 1): stack, contratos exactos y restricciones de seguridad. [COMPLETAR: ruta o copia local si aplica fuera del repo.]
- Trabajo en **pasos pequeños** (Paso 1/12 … 11/12); revisión de cada entrega antes del siguiente paso.
- Verificación con comandos indicados en cada paso (`npm run dev`, `npm test`, `npm --prefix frontend run build`, etc.).
- Archivo personal **`notas-ia.txt`** (fuera del repositorio, según la guía): [COMPLETAR — volcar aquí líneas de tiempo/prompt si se desea archivar en el repo.]

## Ejemplos

> Extractos de **prompts reales** enviados en Cursor durante esta prueba (chat del proyecto). Detalle horario y salida bruta: [COMPLETAR en `notas-ia.txt` si lo llevas aparte].

### 1. Integración de notificaciones con límite de tiempo (Paso 8/12)

- **Prompt (extracto):** «Paso 8/12 (RF-28, RF-29, RF-31, RF-33, RF-34). Es lo más evaluado: timeouts, validación de la respuesta y fallos. … `HttpClientConfig` con `JdkClientHttpRequestFactory` … `NotificacionesClient` … éxito solo si status 201 y cuerpo con id `^NOT-[0-9]+$` y estado `recibida` … HTTP **fuera** de transacción …»
- **Qué aproveché:** estructura de `RestClient`, mapeo de excepciones a 502/503/504 y esqueleto de pruebas con `HttpServer`.
- **Qué corregí:** [COMPLETAR — anotar diffs concretos si el agente se desvió del contrato; p. ej. reintentos, TX abierta durante POST.]
- **Cómo lo comprobé:** `NotificacionesClientTest` (201 válido, 400, estado incorrecto, puerto cerrado, delay 6 s con duración medida por debajo de 5500 ms); aceptación manual mock activo/caído y `NOTIF_DELAY_MS`.

### 2. Análisis simulado y serialización JSON (Paso 6/12)

- **Prompt (extracto):** «Paso 6/12 … `accion_recomendada` en snake_case … regex con `\b` para que `red` no coincida dentro de `credito` … caso fijo Error de facturación → Incidente tecnológico, Alta, Operación comercial …»
- **Qué aproveché:** borrador de `AnalizadorSimulado`, `ValidadorAnalisis` y pruebas `AnalizadorSimuladoTest`.
- **Qué corregí:** [COMPLETAR — p. ej. si hubo propuesta en camelCase `accionRecomendada` en JSON de API.]
- **Cómo lo comprobé:** `AnalizadorSimuladoTest`, `ValidadorAnalisisTest`; detalle de solicitud seed en UI/API.

### 3. Pruebas de API e integración (Paso 9/12)

- **Prompt (extracto):** «`SolicitudApiTest`: `@AutoConfigureMockMvc` (paquete `org.springframework.boot.webmvc.test.autoconfigure`) … `@DynamicPropertySource` con SQLite temporal … sin sesión → 401 problem+json …»
- **Qué aproveché:** casos MockMvc y clase base `AbstractIntegracionSpringBootTest`.
- **Qué corregí:** [COMPLETAR — p. ej. paquetes de test de Spring Boot 3 que no compilan en Boot 4; lectura del `.env` real en tests.]
- **Cómo lo comprobé:** `cd backend && ./mvnw test` (JDK 21); `npm test` en raíz incluye mock Node.

### 4. [COMPLETAR] (opcional — cuarto ejemplo)

- **Prompt (extracto):** [COMPLETAR]
- **Qué aproveché:** [COMPLETAR]
- **Qué corregí:** [COMPLETAR]
- **Cómo lo comprobé:** [COMPLETAR]

## Correcciones típicas en este stack (checklist de la guía)

Referencia de lo que se vigiló al revisar sugerencias del agente (marcar en `notas-ia.txt` si ocurrió en cada paso):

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