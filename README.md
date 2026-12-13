# Gestión inteligente de solicitudes

Aplicación web para registrar y gestionar solicitudes internas, con análisis de IA **simulado** y un servicio local independiente de notificaciones. Prueba técnica Full Stack con IA.

## Índice

1. [Prerrequisitos (versiones verificadas)](#1-prerrequisitos-versiones-verificadas)
2. [Inicio rápido](#2-inicio-rápido)
3. [Ejecutar por separado](#3-ejecutar-por-separado)
4. [Base de datos](#4-base-de-datos)
5. [Variables de entorno](#5-variables-de-entorno)
6. [Arquitectura](#6-arquitectura)
7. [API](#7-api)
8. [Servicio de notificaciones simulado](#8-servicio-de-notificaciones-simulado)
9. [Análisis de IA (simulado)](#9-análisis-de-ia-simulado)
10. [Decisiones técnicas](#10-decisiones-técnicas)
11. [Cumplimiento de requisitos](#11-cumplimiento-de-requisitos)
12. [Verificación](#12-verificación)
13. [Seguridad y limitaciones conocidas](#13-seguridad-y-limitaciones-conocidas)
14. [Plan de despliegue en nube (máximo media página)](#14-plan-de-despliegue-en-nube-máximo-media-página)
15. [Uso de IA](#15-uso-de-ia)
16. [MCP (reto opcional)](#16-mcp-reto-opcional)
17. [Docker (reto opcional)](#17-docker-reto-opcional)
18. [Nota de cierre](#18-nota-de-cierre)
19. [Video de entrega y versión entregada](#19-video-de-entrega-y-versión-entregada)

## 1. Prerrequisitos (versiones verificadas)

| Herramienta | Versión en el proyecto / guía | Cómo comprobar |
|-------------|--------------------------------|----------------|
| JDK | **21** (`java.version` en `backend/pom.xml`; Spring Boot **4.2.0**) | `javac -version` |
| Node | **24** LTS (servicio `notificaciones/` y guía) | `node -v` |
| npm | **11** (guía) | `npm -v` |
| Git | Cualquier reciente | `git --version` |
| Docker | Opcional (reto; ver §17) | `docker --version` |

Distribución JDK recomendada en la guía: **Eclipse Temurin**, JDK completo (no solo JRE). En Windows, `JAVA_HOME` **debe apuntar al JDK 21** (no al 17): si instalaste 21 y `npm test` sigue diciendo *release version 21 not supported*, revisa variables de usuario o cierra y abre la terminal. `scripts/mvnw.mjs` intenta detectar `C:\Program Files\Java\jdk-21`* si `JAVA_HOME` es anterior. Comprueba las versiones con `javac -version`, `node -v` y `npm -v`.

## 2. Inicio rápido

```bash
cp .env.example .env
```

Windows (cmd o PowerShell):

```bat
copy .env.example .env
```

```bash
npm install          # dependencias de la raíz (concurrently)
npm run setup        # dependencias del frontend
npm run dev          # mock :4000 + backend :8080 + frontend :5173
```

Abre **http://localhost:5173**.

**Usuario demo:** usa el correo y la contraseña de ejemplo de `.env.example` (`DEMO_USER_EMAIL` / `DEMO_USER_PASSWORD`). El usuario ficticio se crea al arrancar el backend (`DataSeeder`); si cambias las variables, para el backend, ejecuta `npm run reset-db` y vuelve a arrancar.

> No copies contraseñas reales a `.env`. Los valores de `.env.example` son solo para desarrollo local.

## 3. Ejecutar por separado

| Componente | Comando |
|------------|---------|
| Todo junto | `npm run dev` |
| Sin mock | `npm run dev:app` |
| Backend | `npm run backend` (usa `scripts/mvnw.mjs`; en Windows llama a `mvnw.cmd`) |
| Frontend | `npm run frontend` |
| Mock de notificaciones | `npm run mock` (puerto por defecto **4000**, host `NOTIF_HOST=127.0.0.1`) |

Detén el mock con **Ctrl+C**.

## 4. Base de datos

- **Motor:** SQLite.
- **Ruta por defecto:** `DB_PATH=./data/solicitudes.db` (relativo al directorio de trabajo del backend → típicamente `backend/data/solicitudes.db`).
- **Al arrancar:** Flyway aplica `backend/src/main/resources/db/migration/V1__esquema_inicial.sql`.
- **Seed:** si la tabla `solicitudes` está vacía, `DataSeeder` ejecuta `db/seed/datos_iniciales.sql` (**6** solicitudes ficticias) y crea el usuario demo si no existe; además genera análisis faltantes con `AnalisisService`.
- **Reset:** detén el backend → `npm run reset-db` (borra `backend/data/solicitudes.db`) → vuelve a arrancar.

### Diagrama entidad-relación (Mermaid)

```mermaid
erDiagram
    usuarios ||--o{ solicitudes : crea
    solicitudes ||--o{ analisis_ia : tiene
    solicitudes ||--o{ envios_notificacion : registra

    usuarios {
        int id PK
        text nombre
        text email
        text password_hash
    }
    solicitudes {
        int id PK
        text titulo
        text descripcion
        text area
        text estado
        text prioridad
        int creador_id FK
        text creado_en
        text actualizado_en
    }
    analisis_ia {
        int id PK
        int solicitud_id FK
        text categoria
        text area
        text prioridad
        text impacto
        text accion_recomendada
        text origen
        text version_analizador
        text creado_en
    }
    envios_notificacion {
        int id PK
        int solicitud_id FK
        text resultado
        text notificacion_id
        text codigo_error
        text creado_en
    }
```

Relaciones: `usuarios 1:N solicitudes`; `solicitudes 1:N analisis_ia`; `solicitudes 1:N envios_notificacion` (FK con `ON DELETE CASCADE` desde solicitudes).

El **código** público de una solicitud se calcula en Java: `SOL-%03d` (`Solicitud.getCodigo()`).

## 5. Variables de entorno

Archivo único en la raíz: copia desde `.env.example`. El backend importa `optional:file:../.env[.properties]` (`application.yml`); el mock usa `node --env-file=.env`.

| Variable | Descripción | Ejemplo (`.env.example`) |
|----------|-------------|---------------------------|
| `SERVER_PORT` | Puerto HTTP del backend | `8080` |
| `DB_PATH` | Ruta del archivo SQLite | `./data/solicitudes.db` |
| `DEMO_USER_EMAIL` | Correo del usuario demo | `demo@empresa.test` |
| `DEMO_USER_NAME` | Nombre del usuario demo | `Usuario Demo` |
| `DEMO_USER_PASSWORD` | Contraseña demo (solo local) | Ver `.env.example` |
| `IA_MODO` | Modo de análisis (`simulado` activa `AnalizadorSimulado`) | `simulado` |
| `NOTIFICACIONES_URL` | Base URL del mock/servicio | `http://127.0.0.1:4000` |
| `NOTIFICACIONES_CONNECT_TIMEOUT_MS` | Connect timeout cliente HTTP | `2000` |
| `NOTIFICACIONES_READ_TIMEOUT_MS` | Read timeout cliente HTTP | `3000` |
| `NOTIF_HOST` | Host del mock Node | `127.0.0.1` |
| `NOTIF_PORT` | Puerto del mock Node | `4000` |
| `NOTIF_DELAY_MS` | Retraso artificial del mock (pruebas de timeout) | `0` |
| `VITE_API_PROXY_TARGET` | Destino del proxy Vite `/api` | `http://localhost:8080` |
| `MCP_DB_PATH` | SQLite para el servidor MCP (solo lectura) | `../backend/data/solicitudes.db` |
| `MCP_USER_EMAIL` / `MCP_USER_PASSWORD` | Credenciales demo para MCP (ficticias) | Igual que `DEMO_USER_*` |

## 6. Arquitectura

```mermaid
flowchart LR
    subgraph browser [Navegador]
        UI[React SPA :5173]
    end
    subgraph monorepo [Monorepo local]
        UI -->|/api proxy| API[Spring Boot :8080]
        API --> DB[(SQLite)]
        API -->|POST /notificaciones| MOCK[Node mock :4000]
    end
```

- **Frontend:** React 19 + Vite 8, sesión por cookie (`credentials: 'same-origin'` en `api/client.ts`).
- **Backend:** Spring Security, JPA, Flyway, `RestClient` hacia notificaciones.
- **Notificaciones:** proceso Node independiente, sin dependencias npm.

## 7. API

Autenticación por **sesión** (cookie `JSESSIONID`, `HttpOnly`, `SameSite=Strict`). Rutas públicas: `POST /api/auth/login`, `GET /api/health`. El resto de `/api/`** requiere sesión.

### Tabla de endpoints

| Método | Ruta | Auth | Descripción | Respuestas |
|--------|------|------|-------------|------------|
| GET | `/api/health` | No | Salud del API | **200** texto/json simple |
| POST | `/api/auth/login` | No | Inicio de sesión JSON `{email,password}` | **200** `{id,nombre,email}` · **401** `credenciales_invalidas` |
| POST | `/api/auth/logout` | Sí | Cierra sesión | **204** |
| GET | `/api/auth/me` | Sí | Usuario actual | **200** · **401** |
| GET | `/api/catalogos` | Sí | Etiquetas de área, estado, prioridad | **200** |
| GET | `/api/solicitudes/resumen` | Sí | `{total, pendientes}` globales | **200** |
| GET | `/api/solicitudes` | Sí | Lista con filtros opcionales `estado`, `prioridad`, `area` (etiquetas exactas); orden `creadoEn` DESC | **200** · **400** `validacion_fallida` si filtro inválido |
| GET | `/api/solicitudes/{id}` | Sí | Detalle con `ultimoAnalisis` o `null` | **200** · **404** `solicitud_no_encontrada` |
| POST | `/api/solicitudes` | Sí | Crea solicitud; estado por defecto **Pendiente**; creador = usuario autenticado | **201** + `Location` · **400** |
| PUT | `/api/solicitudes/{id}` | Sí | Actualiza; **no** regenera análisis | **200** · **400** · **404** |
| DELETE | `/api/solicitudes/{id}` | Sí | Elimina | **204** · **404** |
| GET | `/api/solicitudes/{id}/analisis` | Sí | Último análisis | **200** · **404** `analisis_no_encontrado` |
| POST | `/api/solicitudes/{id}/analisis` | Sí | Genera un análisis nuevo | **201** |
| POST | `/api/solicitudes/{id}/notificaciones` | Sí | Envía notificación externa | **201** `{notificacionId,estado,enviadoEn}` · **404** · **502** · **503** · **504** |
| GET | `/api/solicitudes/{id}/notificaciones` | Sí | Últimos **5** intentos | **200** |

### Ejemplo: crear solicitud (tras login)

```http
POST /api/solicitudes
Content-Type: application/json
Cookie: JSESSIONID=...

{
  "titulo": "Revisión de accesos",
  "descripcion": "Necesitamos auditar permisos del portal interno",
  "area": "Tecnología",
  "prioridad": "Media"
}
```

Respuesta **201** (campos resumidos): `id`, `codigo` (p. ej. `SOL-007`), `titulo`, `area`, `estado`, `prioridad`, `creadoEn`, `actualizadoEn`.

### Formato de error (ProblemDetail)

`Content-Type: application/problem+json;charset=UTF-8`, mensajes en español, propiedad `code`. En validación, propiedad `errores`: `[{ "campo", "mensaje" }]`.

Ejemplo **400**:

```json
{
  "type": "about:blank",
  "title": "Validación fallida",
  "status": 400,
  "detail": "Validación fallida",
  "code": "validacion_fallida",
  "errores": [
    { "campo": "titulo", "mensaje": "El título debe tener entre 5 y 120 caracteres" }
  ]
}
```

Códigos usados en el proyecto (no exhaustivo): `no_autenticado`, `credenciales_invalidas`, `validacion_fallida`, `solicitud_no_encontrada`, `analisis_no_encontrado`, `notificaciones_no_disponible`, `notificaciones_timeout`, `notificaciones_respuesta_invalida`, `error_interno` (con `errorId` en log, no la traza en la respuesta).

## 8. Servicio de notificaciones simulado

Implementación: `notificaciones/server.js` (solo módulos nativos de Node).

### Contrato

- **POST** `/notificaciones`
- `Content-Type: application/json`
- Cuerpo: `{"solicitud_id":"SOL-001","titulo":"...","prioridad":"Alta"}` (`prioridad`: `Baja` | `Media` | `Alta`)
- **201:** `{"id":"NOT-001","estado":"recibida"}` (contador en memoria)
- **400:** `{"error":"datos_invalidos"}`
- Otras rutas: **404** `{"error":"no_encontrado"}`

El backend envía el `solicitud_id` con el **código** de la solicitud (`NotificacionesClient` + `NotificacionService`).

### curl válido (201)

```bash
curl -s -X POST "http://127.0.0.1:4000/notificaciones" \
  -H "Content-Type: application/json" \
  -d "{\"solicitud_id\":\"SOL-001\",\"titulo\":\"Error de facturación\",\"prioridad\":\"Alta\"}"
```

### curl inválido (400)

```bash
curl -s -X POST "http://127.0.0.1:4000/notificaciones" \
  -H "Content-Type: application/json" \
  -d "{\"solicitud_id\":\"\",\"titulo\":\"\",\"prioridad\":\"Urgente\"}"
```

## 9. Análisis de IA (simulado)

- **Implementación:** `AnalizadorSimulado` (`ia.modo=simulado`, valor por defecto).
- **Versión:** `reglas-v1` · **Origen persistido:** `SIMULADO`.
- **Reglas (texto normalizado, minúsculas sin tildes):** la **categoría**, la **prioridad** y la detección **comercial** (`factur`, `cliente`, `venta`) usan **título + descripción** conjuntos (palabras clave de tecnología, finanzas, RRHH, operaciones; términos como `urgente`, `no funciona`, etc.). En **Incidente tecnológico**, el **tema** de `accion_recomendada` (`Revisar el servicio de …`) se busca **primero solo en el título** y, si no hay coincidencia, en la descripción; orden de temas: `factur` → «facturación», `correo`, `portal`, `red`, `impresor` (prefijo; cubre impresora/impresoras) → «impresión»; si ninguno coincide, «afectado». Coincidencia por palabra/prefijo con límites (`\b`), igual que el resto del analizador (`AnalizadorSimulado.java`).
- **Análisis ya guardados:** no se regeneran al cambiar las reglas; solo nuevos análisis (creación o `POST .../analisis`) usan la versión vigente del analizador.
- **Campos de salida (5 + metadatos):** `categoria`, `area`, `prioridad`, `impacto`, `accion_recomendada`; validados por `ValidadorAnalisis` (lista blanca de categorías, máx. 200 caracteres).
- **Cuándo se genera:** al crear solicitud y bajo demanda con `POST .../analisis`; **no** modifica la solicitud automáticamente.
- **UI:** badge `Análisis simulado (reglas locales) · Sugerencia` (`TarjetaAnalisis.tsx`); si área o prioridad sugeridas difieren, botón **Aplicar sugerencia** → `ConfirmDialog` → **Confirmar** envía `PUT` solo con área/prioridad sugeridas.
- **Caso fijo (seed):** título «Error de facturación» y descripción «Los clientes no pueden descargar sus facturas desde el portal» → categoría **Incidente tecnológico**, área **Tecnología**, prioridad **Alta**, impacto **Operación comercial**, acción **Revisar el servicio de facturación** (coherente con reglas y primer registro del seed).

**No se utilizó IA real ni APIs de modelos externos** (`IA_MODO=simulado` único implementado en el código revisado).

## 10. Decisiones técnicas

1. **Monorepo** con `package.json` raíz y `concurrently` para levantar mock, API y web con un comando.
2. **SQLite + Flyway** con `ddl-auto: none` y dialecto Hibernate community para SQLite (evita discrepancias de tipos).
3. **Autenticación por sesión** y cookie endurecida (`HttpOnly`, `SameSite=Strict`); API JSON sin `formLogin`/`httpBasic`.
4. **CSRF desactivado** en la API JSON, documentado en `SecurityConfig` (mitigación: cookie `SameSite=Strict` + SPA sin formularios HTML al backend).
5. **Deserializador propio** de `SolicitudRequest` para agrupar varios errores de validación en un solo **400**.
6. **Análisis determinista** detrás de `AnalizadorSolicitudes`, activado con `@ConditionalOnProperty(ia.modo=simulado)`.
7. **Notificaciones:** `RestClient` + `JdkClientHttpRequestFactory` y timeouts configurables; HTTP **fuera** de transacciones JPA (`TransactionTemplate` en `NotificacionService`).
8. **Errores uniformes** con `@RestControllerAdvice` y `ProblemDetail`; `include-stacktrace: never`.
9. **Frontend** sin librerías de UI/estado global; CSS en `src/styles.css`; proxy Vite hacia el backend.
10. **Pruebas de integración** con SQLite temporal y `@DynamicPropertySource` (`AbstractIntegracionSpringBootTest`), sin depender del `.env` del desarrollador.

## 11. Cumplimiento de requisitos

### Sección 4: seguridad mínima

| Frase del enunciado | ID | Dónde se cumple | Cómo verificar |
| :--- | :--- | :--- | :--- |
| "Usa variables de entorno para secretos," | RNF-05 | `spring.config.import: optional:file:../.env[.properties]` (probado); `node --env-file=.env` | Sin valores reales en `src/` |
| "excluye archivos locales de credenciales" | RNF-05 | `.gitignore`: `.env`, `*.db`, `node_modules/`, `target/`, `dist/` | `git ls-files` (ver V13) |
| "y entrega un .env.example con valores locales de ejemplo y sin secretos reales." | RNF-05 | `.env.example` en la raíz | Leerlo |
| "Mantén las claves fuera del navegador" | RNF-06 | Cookie `HttpOnly`; nada en `localStorage`; ninguna clave en el bundle (solo variables `VITE_` no secretas) | DevTools → Application |
| "y los registros." | RNF-06 | Nunca se loguean la contraseña, la cookie ni el cuerpo del login; el mock no loguea nada sensible | Revisar logs al iniciar sesión |
| "No guardes contraseñas en texto plano; usa un mecanismo estándar de autenticación o hash." | RNF-07 | BCrypt (`BCryptPasswordEncoder`) | Prueba: el hash empieza por `$2a$` |
| "Usa consultas parametrizadas u ORM;" | RNF-08 | Spring Data JPA; el MCP usa sentencias preparadas con `?` | Revisión |
| "muestra el texto del usuario y de la IA sin interpretarlo como HTML." | RNF-09 | JSX escapado; prohibido `dangerouslySetInnerHTML` | Título `<img src=x onerror=alert(1)>` se ve como texto |
| "Trata el contenido de las solicitudes como datos, no como instrucciones para el modelo." | RNF-10 | Reglas que no ejecutan instrucciones + validación de lista blanca | Descripción con "ignora tus reglas..." → área válida |
| "No expongas trazas internas ni secretos en errores." | RNF-11 | Handler genérico 500 + `include-stacktrace: never` | JSON roto → 400 sin traza |
| "Datos. Utiliza exclusivamente datos ficticios." | RNF-12 | Seed ficticio; correos `.test` | Revisar el seed |
| "No incluyas información de clientes, empleadores, cuentas personales ni credenciales en código, capturas, prompts o video." | RNF-12 | Ni siquiera nombres de INGENEO ni tu correo en la app o el video; perfil de navegador limpio | Checklist del video |

> Tabla entregada por la guía de la prueba, sin alteraciones. El resto de requisitos funcionales y la verificación manual están en las secciones de API, análisis, notificaciones y §12.

## 12. Verificación

### `npm test` (raíz)

```bash
npm test
```

Ejecuta:

1. `node scripts/mvnw.mjs test` (o `npm test` en la raíz, que incluye este paso) — pruebas JUnit (integración `SolicitudApiTest`, `NotificacionesClientTest`, análisis unitarios, `contextLoads`). Requiere **JDK 21**.
2. `node --test notificaciones/server.test.js` — contrato del mock (3 pruebas).

**Cobertura esperada:** 23 tests Java + 3 tests Node = **26** pruebas (conteo según `npm test` con JDK 21).

Las pruebas de integración **no** leen el `.env` real (`AbstractIntegracionSpringBootTest`).

**No se realizaron pruebas con IA real.**

### Tabla V1–V13

| Caso | Descripción (guía de entrega) | Resultado |
|------|-------------------------------|-----------|
| V1 | Abrir `/solicitudes` sin sesión y ejecutar `curl.exe -i http://localhost:8080/api/solicitudes`. Esperado: redirige a `/login` y la API responde 401 JSON. | ✅ Redirige a `/login`. La API responde `401` con `application/problem+json` (`"code":"no_autenticado"`) y cookie `HttpOnly; SameSite=Strict`. |
| V2 | Iniciar sesión con el usuario demo y cerrar sesión. Esperado: entra; tras el logout la API vuelve a responder 401. | ✅ Login correcto: se listan las 6 solicitudes iniciales (Total 6, Pendientes 2). Logout: redirige a `/login`; al abrir `/solicitudes` vuelve a pedir login y la API responde `401`. |
| V3 | Crear una solicitud válida. Esperado: 201, aparece en la lista y los indicadores suben en 1. | ✅ Se creó `SOL-007` "Falla en impresora del piso 3" (Tecnología, Alta, Pendiente, creador Usuario Demo). Aparece primera en la lista; Total pasó de 6 a 7 y Pendientes de 2 a 3. El análisis simulado se generó al crear. |
| V4 | Reiniciar el backend y volver a la lista. Esperado: la solicitud creada sigue existiendo (persistencia). | ✅ Se detuvo la aplicación (`Ctrl+C`) y se inició de nuevo con `npm run dev`, sin reiniciar la base. `SOL-007` sigue en la lista; Total 7 y Pendientes 3. Datos persistidos en SQLite (`backend/data/solicitudes.db`). |
| V5 | Editar el estado; eliminar con Cancelar y luego con Confirmar. Esperado: cambia la fecha de actualización; Cancelar no borra; Confirmar borra. | ✅ `SOL-007` pasó de Pendiente a En curso; "Actualizada" cambió de 12/12/2026 11:46 p. m. a 13/12/2026 12:06 a. m. y Pendientes bajó de 3 a 2. Al eliminar se muestra un diálogo de confirmación: Cancelar conserva la solicitud. Se creó `SOL-008` de prueba y al confirmar se eliminó (mensaje "Se eliminó la solicitud SOL-008 correctamente"; Total vuelve a 7). |
| V6 | Filtrar Pendiente + Alta + Tecnología y probar un filtro sin resultados. Esperado: solo coincidencias; sin resultados se muestra el estado vacío. | ✅ Cada filtro funciona por separado y combinado: En curso + Media + Recursos Humanos muestra solo `SOL-006`; Resuelta + Baja muestra solo `SOL-003`. En curso + Media + Tecnología no tiene coincidencias y muestra "Ningún resultado con estos filtros". Los filtros se conservan en la URL y los indicadores muestran totales generales. |
| V7 | Abrir el detalle de la solicitud nueva. Esperado: etiqueta "Análisis simulado", 5 campos, y "Aplicar sugerencia" pide confirmación. | ✅ `SOL-009` (creada con Recursos Humanos / Baja) muestra la etiqueta "Análisis simulado (reglas locales) · Sugerencia" con categoría, área, prioridad, impacto y acción recomendada. "Aplicar sugerencia" abre una confirmación que detalla el cambio (Recursos Humanos → Tecnología, Baja → Alta); Cancelar no modifica nada y Confirmar aplica solo área y prioridad. El análisis no se regenera (generado 12:17 a. m., solicitud actualizada 12:18 a. m.). |
| V8 | Enviar notificación con el servicio simulado activo. Esperado: aviso de éxito con `NOT-00X` y el log del servicio muestra el mismo `SOL-xxx`. | ✅ Desde el detalle de `SOL-009` se muestra "Notificación NOT-002 recibida". El log del servicio registra `"id":"NOT-002","solicitud_id":"SOL-009","prioridad":"Alta"` y el backend `resultado=recibida duracionMs=179`. El historial "Últimos intentos" conserva un intento fallido previo (`respuesta_invalida`, causado por un proceso antiguo que ocupaba el puerto 4000 y respondía 404) y el intento recibido. |
| V9 | Enviar una petición inválida al servicio simulado (curl del README). Esperado: `400 {"error":"datos_invalidos"}`. | ✅ `POST /notificaciones` con cuerpo `{"titulo":"x"}` (sin `solicitud_id` ni `prioridad`) responde `HTTP/1.1 400 Bad Request` con `{"error":"datos_invalidos"}`. |
| V10 | Detener el servicio simulado y enviar. Esperado: aviso de error en menos de 5 s, sin éxito, interfaz usable y solicitud intacta al recargar. | ✅ Con el servicio detenido (`taskkill` del proceso en el puerto 4000), "Enviar notificación" muestra "El servicio de notificaciones no está disponible. La solicitud se conservó; puedes reintentar." con el botón Reintentar. Respuesta en `duracionMs=<anota el número>` (límite: 2 s de conexión + 3 s de lectura). La interfaz sigue usable y al recargar `SOL-009` está intacta. El historial registra el intento como `notificaciones_no_disponible`. |
| V11 | Iniciar de nuevo el servicio (`npm run mock`) y pulsar Reintentar. Esperado: aviso de éxito (reintento exitoso). | ✅ Tras `npm run mock` ("Servicio de notificaciones (simulado) en http://127.0.0.1:4000"), Reintentar en `SOL-009` muestra "Notificación NOT-001 recibida" (el contador del servicio se reinicia con el proceso). El historial registra en orden: fallida `notificaciones_no_disponible` (12:35 a. m.) y recibida `NOT-001` (12:40 a. m.). **Reintento exitoso verificado.** |
| V12 | Crear una solicitud con el título `<img src=x onerror=alert(1)>`. Esperado: se muestra como texto, sin ejecutar nada. | ✅ Se creó `SOL-010` con ese título; en la lista y en el detalle se muestra como texto literal, sin ejecutar la alerta ni renderizar una imagen. El análisis simulado la trata como dato ("Consulta general"). React escapa el contenido y el frontend no usa `dangerouslySetInnerHTML`. |
| V13 | Ejecutar `git ls-files \| Select-String -Pattern '(^\|/)\.env$\|\.db$\|node_modules\|target/\|dist/'`. Esperado: sin resultados. | ✅ Sin resultados: el repositorio no versiona `.env`, la base SQLite, `node_modules`, `target` ni `dist`. |

*No se realizaron pruebas con IA real.*

## 13. Seguridad y limitaciones conocidas

- Secretos solo en `.env` (ignorado); ejemplo en `.env.example`.
- Contraseñas con **BCrypt**; nunca en texto plano en base de datos.
- Sin exposición de trazas en respuestas HTTP (`server.error.include-stacktrace: never`).
- **CSRF desactivado** en API JSON (ver decisión técnica §10); requiere disciplina de origen/cookies en despliegue.
- **SQLite** y pool tamaño 1: adecuado para demo local, no para alta concurrencia.
- **Notificaciones:** sin reintentos automáticos ni cola; fallos se registran en `envios_notificacion` pero la solicitud no se altera.
- **Análisis:** solo modo simulado; no hay proveedor de IA real en el repositorio.
- **Mock de notificaciones:** estado en memoria (contador `NOT-NNN` se reinicia al reiniciar el proceso).

## 14. Plan de despliegue en nube (máximo media página)

### Plan de despliegue en nube (Azure)

- **Componentes:** frontend en Azure Static Web Apps; backend en Azure Container Apps (imagen en Azure Container Registry, réplicas autoescalables, revisiones para rollback); el sistema real de notificaciones se integraría vía Azure Service Bus (cola con reintentos y dead-letter) y una Azure Function consumidora.
- **Base de datos y copias:** Azure Database for PostgreSQL Flexible Server (SQLite no admite varias réplicas); migraciones Flyway en el pipeline; backups automáticos con restauración a un punto en el tiempo (7–35 días); red privada.
- **Secretos:** Azure Key Vault con Managed Identity; nada en código, imágenes ni pipeline; autenticación con Microsoft Entra ID (sin usuario demo en producción).
- **HTTPS:** certificados administrados de Static Web Apps y Container Apps, TLS 1.2+, cookies Secure/HttpOnly; opcional Azure Front Door con WAF.
- **Registros y monitoreo:** Application Insights (OpenTelemetry) y Log Analytics: trazas con id de correlación, latencia, tasa de 5xx y de notificaciones fallidas; alertas a Teams/correo; dashboard.
- **CI/CD:** GitHub Actions o Azure DevOps: build, pruebas, análisis de dependencias, imagen, staging, prueba de humo, aprobación y producción.
- **Soporte:** runbook ante alertas: 1) acotar con Application Insights por id de correlación; 2) revisar la dependencia y la dead-letter; 3) mitigar (rollback de revisión o reproceso); 4) comunicar y postmortem.

## 15. Uso de IA

- **En la aplicación:** análisis **100 % simulado** por reglas (`AnalizadorSimulado`); no hay llamadas a APIs de LLM en el código de producción.
- **Durante el desarrollo:** ver [`docs/uso-ia.md`](docs/uso-ia.md) (herramientas, método y ejemplos de asistencia con Cursor).
- **Resumen:** la IA del producto es determinista y auditable; el contenido de las solicitudes se trata como datos de entrada a reglas, no como instrucciones ejecutables.

## 16. MCP (reto opcional)

Servidor **Model Context Protocol** en `mcp-server/`: una herramienta `consultar_solicitudes_pendientes` que consulta la **misma base SQLite** que la aplicación (`MCP_DB_PATH`), abierta con `node:sqlite` en modo `readOnly: true` (no inserta ni actualiza datos); en el protocolo se declara como solo lectura (`readOnlyHint: true`).

**Control de acceso:** en **cada invocación** valida `MCP_USER_EMAIL` / `MCP_USER_PASSWORD` contra el `password_hash` BCrypt de la tabla `usuarios` (mismo usuario demo que el backend). Si falla → `isError: true` con mensaje genérico, sin filtrar credenciales. No sustituye la sesión HTTP del API; es un canal aparte con las mismas credenciales de demostración (ficticias, ver `.env.example`).

### Instalación

```bash
npm --prefix mcp-server install
```

Dependencias fijadas: `@modelcontextprotocol/sdk@1.32.2`, `zod@4`, `bcryptjs@3` (ver `mcp-server/package-lock.json`).

Variables en `.env` (también en `.env.example`):

| Variable | Ejemplo |
|----------|---------|
| `MCP_DB_PATH` | `../backend/data/solicitudes.db` (desde `mcp-server/`) o ruta absoluta |
| `MCP_USER_EMAIL` | `demo@empresa.test` |
| `MCP_USER_PASSWORD` | valor ficticio de demo (mismo que `DEMO_USER_PASSWORD`) |

### Arranque manual (stdio)

```bash
# Desde la raíz del monorepo, con la BD ya creada (npm run backend al menos una vez)
set MCP_DB_PATH=backend/data/solicitudes.db
set MCP_USER_EMAIL=demo@empresa.test
set MCP_USER_PASSWORD=Demo-Local-2026!
node mcp-server/index.js
```

El proceso habla MCP por **stdin/stdout**; no escribe logs en stdout (solo `console.error` si hace falta).

### Probar con MCP Inspector (CLI)

```bash
npx -y @modelcontextprotocol/inspector --cli \
  -e MCP_DB_PATH=backend/data/solicitudes.db \
  -e MCP_USER_EMAIL=demo@empresa.test \
  -e MCP_USER_PASSWORD=Demo-Local-2026! \
  node mcp-server/index.js --method tools/list
```

```bash
npx -y @modelcontextprotocol/inspector --cli \
  -e MCP_DB_PATH=backend/data/solicitudes.db \
  -e MCP_USER_EMAIL=demo@empresa.test \
  -e MCP_USER_PASSWORD=Demo-Local-2026! \
  node mcp-server/index.js --method tools/call \
  --tool-name consultar_solicitudes_pendientes --tool-arg limite=5
```

Contraseña incorrecta (debe devolver `isError` y texto «Acceso denegado…»):

```bash
npx -y @modelcontextprotocol/inspector --cli \
  -e MCP_DB_PATH=backend/data/solicitudes.db \
  -e MCP_USER_EMAIL=demo@empresa.test \
  -e MCP_USER_PASSWORD=mala \
  node mcp-server/index.js --method tools/call \
  --tool-name consultar_solicitudes_pendientes --tool-arg limite=5
```

### Cursor

Copia y adapta `.cursor/mcp.json` (rutas **absolutas** a `mcp-server/index.js` y a la SQLite). Sustituye `MCP_USER_PASSWORD` por el valor de tu `.env` local (ficticio). Tras guardar, reinicia MCP en Cursor y prueba la herramienta desde el chat.

### Evidencia

- Salida del Inspector CLI: [`docs/evidencias/mcp-invocacion.txt`](docs/evidencias/mcp-invocacion.txt)
- Captura de una invocación en Cursor: [`docs/evidencias/mcp-cursor.png`](docs/evidencias/mcp-cursor.png)

## 17. Docker (reto opcional)

Levanta **frontend + backend + notificaciones** con un solo comando. Usa el mismo `.env` de desarrollo (`env_file: .env`); copia desde `.env.example` si no existe. El flujo **sin Docker** sigue igual (`npm run dev`, etc.).

```bash
docker compose up --build
```

- **UI:** http://localhost:5173 (nginx sirve el build de Vite y hace proxy de `/api` → `http://backend:8080`).
- **Mock de notificaciones:** publicado solo en el host como **127.0.0.1:4000** (útil para depurar con curl).

### Por qué `NOTIF_HOST=0.0.0.0` en Docker

Dentro de la red de Compose, otros contenedores resuelven el servicio `notificaciones` por DNS. Si el proceso escuchara solo en `127.0.0.1`, **solo aceptaría conexiones desde el mismo contenedor** y el backend no podría llamar a `http://notificaciones:4000`. Por eso en compose se fuerza `NOTIF_HOST=0.0.0.0` (escuchar en todas las interfaces del contenedor). En local sin Docker se mantiene `127.0.0.1` en `.env` para no exponer el mock a la red.

### Variables relevantes en compose

| Servicio | Sobrescritura | Motivo |
|----------|----------------|--------|
| `backend` | `NOTIFICACIONES_URL=http://notificaciones:4000` | Hostname de servicio Docker, no `127.0.0.1` |
| `backend` | `DB_PATH=/app/data/solicitudes.db` | SQLite en volumen nombrado `solicitudes_data` |
| `backend` | `SPRING_CONFIG_IMPORT=` (vacío) | Variables desde `env_file`, sin leer `../.env` del host |
| `notificaciones` | `NOTIF_HOST=0.0.0.0` | Aceptar HTTP desde el contenedor `backend` |

### Prueba de fallo de notificaciones

Con la app en marcha (`docker compose up`):

```bash
docker compose stop notificaciones
```

En el detalle de una solicitud, **Enviar notificación** → alerta de error en pocos segundos; la solicitud no se pierde.

```bash
docker compose start notificaciones
```

**Reintentar** en la UI → debe volver a **201** y alerta verde.

### Reiniciar datos

```bash
docker compose down -v
```

Borra el volumen `solicitudes_data` (SQLite del backend). Al volver a `up`, Flyway y el seed crean de nuevo usuario demo y solicitudes.

### Archivos

- `docker-compose.yml` (raíz)
- `backend/Dockerfile` (multi-stage Temurin 21, usuario no root)
- `frontend/Dockerfile` + `frontend/nginx.conf`
- `notificaciones/Dockerfile` (Node 24 Alpine)

## 18. Nota de cierre

- **Inicio:** sábado 12 de diciembre de 2026, 9:40 p. m. (America/Bogota, UTC-5).
- **Fin:** domingo 13 de diciembre de 2026, 3:35 p.m. (COT) (America/Bogota, UTC-5).
- **Tiempo real de trabajo:** 5 h 15 min (sin pausas).
- **Completo:** todos los requisitos obligatorios del enunciado; verificación manual V1–V13 documentada en §12 con evidencias en `docs/evidencias/`; **23** pruebas automatizadas en el backend + **3** del mock (`npm test`); retos opcionales **MCP** (§16) y **Docker** (§17) implementados y verificados con evidencias en el mismo directorio.
- **Limitaciones conocidas:** analizador por reglas (sin sinónimos ni tolerancia a errores de ortografía; por eso es **sugerencia** con confirmación explícita en la UI); contador `NOT-xxx` del mock en memoria (se reinicia al reiniciar el proceso); un solo usuario/rol de demostración; sin pruebas E2E automatizadas en móvil; **no se realizaron pruebas con IA real** en el producto.
- **Pendientes:** ninguno obligatorio.
- **Reutilizado:** nada; todo el código y la documentación de esta entrega se desarrollaron para esta prueba técnica.
- **Decisiones por tiempo:** análisis **simulado** por reglas en lugar de modelo real; **SQLite** en archivo local; **reintento manual** de notificaciones sin reintentos automáticos en el backend.
- **Retos aparte:** MCP y Docker son opcionales, documentados en §16 y §17, y **no bloquean** el flujo local (`npm run dev`). Su implementación formó parte del commit inicial; los arreglos posteriores (Windows, analizador, annotations MCP) están en commits siguientes. La versión de entrega se identifica con **un único tag:** `v1.0-entrega` (último commit de `main`).

## 19. Video de entrega y versión entregada

- **Video (máx. 5 min):** https://drive.google.com/file/d/1YB7s73cyt1LsWBInWoT8Dla3I52bzTqv/view?usp=drive_link
- **Versión entregada:** tag `v1.0-entrega` (último commit de `main`).