# AGENTS.md — Microservicio de Evaluaciones (ATLAS)

> Este documento contiene el contexto completo que un agente de IA necesita para contribuir efectivamente al proyecto. Léelo antes de tocar código.

---

## 1. Resumen Ejecutivo

ATLAS es una solución de ingeniería de software diseñada para automatizar la evaluación de cumplimiento normativo contra marcos de gestión de riesgos de IA (FS AI RMF, NIST AI RMF, CMMI, entre otros). El sistema permite a instituciones financieras verificar su nivel de madurez de forma privada, parametrizable y auditable, eliminando la dependencia de servicios de IA en la nube y garantizando la soberanía de la información.

**Principio rector de la arquitectura:**

> *"Los modelos de lenguaje pequeños (SLM) son excelentes jueces pero pésimos navegadores."*
>
> ATLAS separa explícitamente la **recuperación** (búsqueda híbrida matemática, <10 ms) del **razonamiento** (SLM como evaluador estructurado), eliminando la clase entera de alucinaciones de ruta.

---

## 2. Problema que Resuelve

El proceso manual de determinación de nivel de madurez frente al FS AI RMF requiere que un auditor con altos privilegios reciba documentación institucional y la contraste manualmente contra ~230 objetivos de control. Este proceso presenta:

- Demoras significativas por la naturaleza secuencial y manual de la revisión.
- Inconsistencias de criterio entre distintos auditores o sesiones.
- Dificultad para mantener trazabilidad de evidencia y decisiones.
- Escasa escalabilidad al variar el alcance de la evaluación.

**Qué hace ATLAS:**
- Carga y procesamiento de documentos PDF institucionales.
- Evaluación automática de requerimientos de cumplimiento contra controles normativos.
- Generación de informes con evidencia textual, archivo fuente y trazabilidad por control.
- Soporte parametrizable para múltiples marcos (FS AI RMF, NIST AI RMF, CMMI, etc.).

**Qué NO hace ATLAS:**
- No aprueba políticas institucionales.
- No modifica documentos fuente.
- No inventa evidencia no encontrada en los documentos provistos.
- No envía información sensible a servicios externos durante la evaluación.

---

## 3. Arquitectura Híbrida — Hierarchical Indexing con Hybrid Search

### 3.1 Separación de recuperación y razonamiento

| Capa | Responsabilidad y tecnología |
|------|-----------------------------|
| **Recuperación** | Búsqueda híbrida matemática (BM25 + embeddings densos + RRF). Ejecutada por Qdrant en milisegundos. Sin intervención del SLM. |
| **Razonamiento** | El SLM (Qwen2.5-7B-Instruct Q4) recibe el control normativo exacto y el fragmento de evidencia. Su única tarea: razonar sobre cumplimiento y generar evidencia estructurada. |

### 3.2 Indexación jerárquica del marco normativo

Cada marco normativo (entidad `Norma`) se indexa manteniendo su estructura de árbol:

| Nivel del árbol | Descripción |
|------------------|-------------|
| **Marco (raíz)** | Ejemplo: FS AI RMF. Corresponde a la entidad `Norma`. |
| **Categoría (rama)** | Agrupación de controles. Corresponde a `TipoRequerimiento`. |
| **Control (hoja)** | Objetivo de control individual. Nodo hoja del árbol en Qdrant. |

Cada nodo hoja contiene tres capas de indexación:
1. **Índice de texto plano** (Sparse / BM25): coincidencias exactas de términos normativos.
2. **Índice vectorial** (Dense / Embeddings): comprensión semántica.
3. **Metadatos estructurados**: `id_nodo`, `id_padre`, `id_norma`, `nivel`, `marco` — para el Parent-Document Retrieval.

**Campo clave:** `nombreColeccionesQdrantYMinio` en `Norma`. Actúa como identificador de parametrización: cada marco tiene su propia colección en Qdrant y su propio bucket en MinIO, aislados entre sí.

### 3.3 Recuperación híbrida y fusión RRF

Cuando el sistema procesa un fragmento del documento institucional contra un control normativo, ejecuta en paralelo:
- Consulta vectorial (significado semántico del fragmento).
- Consulta de texto plano BM25 (palabras clave exactas del fragmento).

El algoritmo **Reciprocal Rank Fusion (RRF)** fusiona los dos rankings. Un control que aparece con buen puntaje en ambas búsquedas simultáneamente sube al top-1.

### 3.4 Parent-Document Retrieval

Al recuperar un nodo hoja, el sistema asciende al nodo padre (`TipoRequerimiento`) para obtener contexto categórico. El prompt enviado al SLM contiene:
- Texto del control hoja (requisito específico a evaluar).
- Texto del nodo padre (contexto categórico del control).
- Fragmento del documento institucional del usuario (evidencia a evaluar).

Este "prompt mínimo pero completo" evita el problema clásico del RAG donde el fragmento recuperado carece de contexto suficiente.

### 3.5 Rol del SLM: el Juez

El SLM opera exclusivamente como evaluador estructurado. Recibe un contexto pre-construido por la capa de recuperación y produce una respuesta en formato JSON estructurado. No navega, no busca, no decide qué controles evaluar — esa responsabilidad pertenece a la capa de recuperación.

---

## 4. Microservicio de Evaluaciones (Spring Boot)

### 4.1 Tecnologías y dependencias

| Tecnología | Versión / Starter | Propósito |
|-----------|-------------------|-----------|
| Java | 21 | Lenguaje principal. |
| Spring Boot | 4.0.6 | Framework base. |
| Spring Data JPA | starter-data-jpa | Acceso a PostgreSQL. |
| Spring Security | starter-security | JWT asimétrico, roles, políticas. |
| Spring Web | starter-web | Controladores REST. |
| Spring Validation | starter-validation | Validación de DTOs. |
| Spring AMQP | starter-amqp | RabbitMQ (eventos). |
| PostgreSQL | driver runtime | Base de datos relacional. |
| MinIO | 9.0.0 + okhttp 4.12.0 | Almacenamiento de objetos (PDFs). |
| JJWT | 0.12.6 | Validación de JWT asimétrico (RSA). |
| SpringDoc OpenAPI | 2.8.17 | Documentación Swagger/OpenAPI. |
| Lombok | 1.18.46 | Reducción de boilerplate. |
| dotenv-java | 3.0.2 | Carga de variables de entorno desde `.env`. |

### 4.2 Esquemas de base de datos (PostgreSQL)

| Esquema | Entidades |
|---------|-----------|
| `cat` (catálogo) | `Norma`, `ArchivoNorma` |
| `eval` (evaluación) | `Evaluacion`, `Consulta`, `Requerimiento`, `TipoRequerimiento`, `DetalleRequerimiento`, `Respuesta`, `SuscripcionNorma`, `OutboxEvento` |

### 4.3 Modelo de datos principal

| Entidad | Rol |
|---------|-----|
| **Norma** | Marco normativo cargado. Contiene `nombreColeccionesQdrantYMinio` (parametrización) y `fuenteOficial`. |
| **ArchivoNorma** | Archivos PDF del marco, almacenados en MinIO. `hashArchivo` previene duplicados en la ingesta. |
| **TipoRequerimiento** | Categorías de evaluación dentro de un marco (ej. Gobernanza, Gestión de Riesgos). Vincula `Norma` con los controles. |
| **Evaluacion** | Instancia de auditoría. Vincula un Consultor (`usuarioId`) con una `Norma`. `hashDocumentoEvidencia` para integridad del documento evaluado. |
| **Consulta** | Sesión de preguntas dentro de una `Evaluacion`. Agrupa `Requerimientos` y `Respuestas`. |
| **Requerimiento** | Requerimiento específico del usuario dentro de una `Consulta` (`descripcionRequerimiento`). `DetalleRequerimiento` lo vincula con `TipoRequerimiento` para definir el alcance. |
| **Respuesta** | Resultado del SLM: `resultado`, `recomendaciones`, `fragmentoEvidenciaUsuario`, `nodoNormaReferencia`. **Desde la última refactorización incluye `requerimientoId` para trazabilidad.** |
| **SuscripcionNorma** | Control de acceso: qué Consultores tienen acceso a qué marcos normativos (clave compuesta `usuarioId`-`normaId`). |
| **OutboxEvento** | Tabla del patrón Outbox para publicación confiable de eventos a RabbitMQ. |

### 4.4 Estados de Norma

```java
public enum EstadoNorma {
    NORMA_CREADA,                    // Colección funcional en Qdrant
    NORMA_EN_PROCESO,                // Pendiente de indexación inicial
    NORMA_CANCELADA,                 // Indexación fallida o cancelada por job
    SUBIENDO_ARCHIVO,                // Archivo PDF en proceso de indexación
    ARCHIVO_CANCELADO,               // Archivo cancelado por fallo
    ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE  // Último PDF procesado correctamente
}
```

Una norma es funcional cuando su estado es `NORMA_CREADA` o `ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE`.

### 4.5 Estados de OutboxEvento

```java
public enum EstadoOutboxEvento {
    PENDIENTE,
    ENVIADO,
    FALLIDO
}
```

---

## 5. Seguridad

### 5.1 JWT Asimétrico (solo clave pública RSA)

El microservicio **no emite tokens**. Solo valida tokens emitidos por el microservicio de autenticación (.NET) usando la **clave pública RSA**.

**Configuración:**
- `JWT_CLAVE_PUBLICA`: variable de entorno con la clave pública completa en formato PEM.
- `JWT_EMISOR`: issuer esperado (`atlas-ms-autenticacion`).

**Claims esperados en el token:**
- `sub`: ID del usuario (UUID)
- `rol`: rol del usuario (ej. `GESTOR_NORMA`, `CONSULTOR`, `ADMIN`, `ANALISYA`)
- `politicas`: lista de políticas asignadas (ej. `CARGAR_NORMAS`, `CARGAR_ARCHIVO_A_NORMA`)

**Authorities construidas:**
- `ROLE_<ROL>` (ej. `ROLE_GESTOR_NORMA`)
- `POLITICA_<POLITICA>` (ej. `POLITICA_CARGAR_NORMAS`)

### 5.2 CORS

Configurable vía `CORS_ORIGENES_PERMITIDOS` (lista separada por comas). Si está vacío, permite `*` (fallback de desarrollo).

### 5.3 Endpoints públicos

**Ninguno.** Todo requiere autenticación JWT, incluyendo Swagger y documentación OpenAPI.

### 5.4 Roles y políticas del modelo de autenticación

| Rol | Descripción |
|-----|-------------|
| `GESTOR_NORMA` | Puede crear normas y cargar archivos. |
| `CONSULTOR` | Usuario final que realiza evaluaciones. |
| `ADMIN` | Administrador del sistema. |
| `ANALISYA` | Rol especializado (placeholder para futuras expansiones). |

| Política | Descripción |
|----------|-------------|
| `CARGAR_NORMAS` | Permite crear nuevas normas (`POST /api/normas/crear`). |
| `CARGAR_ARCHIVO_A_NORMA` | Permite cargar archivos PDF a una norma (`POST /api/normas/{id}/archivo`). |

---

## 6. Comunicación Asíncrona — RabbitMQ + Outbox Pattern

### 6.1 Problema que resuelve

MinIO y RabbitMQ no son transaccionales con PostgreSQL. Si publicamos un evento a RabbitMQ **dentro** de una transacción JPA y luego la transacción hace rollback, el evento ya fue publicado pero la norma no existe. O si publicamos **después** del commit y falla, la norma existe pero nadie la indexa.

### 6.2 Solución: Outbox Pattern

1. Dentro de `@Transactional`, guardamos la entidad de negocio **y** un `OutboxEvento` en la misma transacción.
2. Hacemos commit de la transacción.
3. Un poller `@Scheduled` lee los eventos `PENDIENTE` y los publica a RabbitMQ.
4. Solo tras confirmación de RabbitMQ se marca como `ENVIADO`.

**Ventaja:** La base de datos y el evento son atómicos. Si la transacción falla, ambos se revierten. Si el poller falla, reintenta hasta `OUTBOX_MAX_INTENTOS` (default 3), luego marca `FALLIDO`.

### 6.3 Infraestructura de colas

| Exchange | Tipo | Propósito |
|----------|------|-----------|
| `atlas.evaluaciones` | Topic | Exchange principal. Todos los eventos se publican aquí. |
| `atlas.evaluaciones.dlx` | Topic | Dead Letter Exchange. Mensajes fallidos tras agotar reintentos. |

| Cola principal | Routing key | Listener en MS Evaluaciones | Listener en MS Indexación |
|---------------|-------------|----------------------------|----------------------------|
| `norma.creada` | `norma.creada` | — | Sí (crea colección en Qdrant) |
| `norma.indexada` | `norma.indexada` | Sí (cambia estado a NORMA_CREADA) | — |
| `norma.indexacion.fallida` | `norma.indexacion.fallida` | Sí (cancela norma) | — |
| `norma.cancelada` | `norma.cancelada` | — | Sí (elimina de Qdrant) |
| `archivo.subido` | `archivo.subido` | — | Sí (procesa PDF) |
| `archivo.indexado` | `archivo.indexado` | Sí (cambia estado a ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE) | — |
| `archivo.indexacion.fallida` | `archivo.indexacion.fallida` | Sí (cancela archivo) | — |
| `archivo.cancelado` | `archivo.cancelado` | — | Sí (elimina de Qdrant) |

Cada cola principal tiene su correspondiente `*.dlq` para auditoría.

### 6.4 Eventos (payloads)

| Evento | Payload | Origen → Destino |
|--------|---------|------------------|
| `NORMA_CREADA` | `PayloadNormaCreada` (idNorma, nombreColeccion, usuarioId, creadoEl) | Evaluaciones → Indexación |
| `NORMA_INDEXADA` | `PayloadNormaIndexada` (idNorma, exito, mensaje) | Indexación → Evaluaciones |
| `NORMA_INDEXACION_FALLIDA` | `PayloadNormaIndexacionFallida` (idNorma, razon) | Indexación → Evaluaciones |
| `NORMA_CANCELADA` | `PayloadNormaCancelada` (idNorma, nombreColeccion, razon) | Evaluaciones → Indexación |
| `ARCHIVO_SUBIDO` | `PayloadArchivoSubido` (idNorma, idArchivo, nombreColeccion, hashArchivo, rutaAlmacenamiento) | Evaluaciones → Indexación |
| `ARCHIVO_INDEXADO` | `PayloadArchivoIndexado` (idNorma, idArchivo, exito) | Indexación → Evaluaciones |
| `ARCHIVO_INDEXACION_FALLIDA` | `PayloadArchivoIndexacionFallida` (idNorma, idArchivo, razon) | Indexación → Evaluaciones |
| `ARCHIVO_CANCELADO` | `PayloadArchivoCancelado` (idNorma, idArchivo, razon) | Evaluaciones → Indexación |

---

## 7. Job de Saneamiento (Zombie Cleaner)

**Problema:** MinIO se modifica post-commit de la transacción JPA (el bucket se crea después de que la norma ya existe en BD). Si falla la creación del bucket, la norma queda en estado intermedio indefinidamente.

**Solución:** Un job `@Scheduled` ejecuta periódicamente tres tareas:

### 7.1 Tareas del job

| Tarea | Frecuencia | Descripción |
|-------|-----------|-------------|
| `limpiarNormasZombie()` | `job.limpieza.intervalo-ms` (default: 5 min) | Cancela normas `NORMA_EN_PROCESO` creadas hace más de `tolerancia-norma-en-proceso-ms` (default: 10 min). Elimina bucket de MinIO y publica `NORMA_CANCELADA`. |
| `limpiarArchivosZombie()` | Idem | Cancela archivos de normas `SUBIENDO_ARCHIVO` sin actividad por más de `tolerancia-archivo-subiendo-ms` (default: 10 min). Elimina objetos de MinIO y publica `ARCHIVO_CANCELADO`. Revierte estado de la norma a `NORMA_CREADA`. |
| `reconciliarBucketsMinio()` | Idem | Verifica que todas las normas activas tengan su bucket en MinIO. Si falta alguno, lo crea. |

### 7.2 Configuración del job

```properties
job.limpieza.intervalo-ms=300000              # 5 minutos entre ejecuciones
job.limpieza.tolerancia-norma-en-proceso-ms=600000   # 10 minutos
job.limpieza.tolerancia-archivo-subiendo-ms=600000  # 10 minutos
```

---

## 8. Variables de Entorno

Copie `.env.ejemplo` a `.env` y configure los valores reales. `MsevaluacionesApplication` carga automáticamente el `.env` antes de iniciar Spring Boot.

| Variable | Default | Descripción |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/atlas_evaluaciones` | URL de PostgreSQL. |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuario de BD. |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Contraseña de BD. |
| `JWT_CLAVE_PUBLICA` | *(vacío)* | Clave pública RSA en formato PEM. **Obligatoria.** |
| `JWT_EMISOR` | `atlas-ms-autenticacion` | Issuer esperado del JWT. |
| `CORS_ORIGENES_PERMITIDOS` | `http://localhost:3000,http://localhost:4200` | Orígenes CORS permitidos. |
| `MINIO_ENDPOINT` | `localhost:9000` | Endpoint de MinIO. |
| `MINIO_ACCESS_KEY` | `minioadmin` | Access key de MinIO. |
| `MINIO_SECRET_KEY` | `minioadmin` | Secret key de MinIO. |
| `RABBITMQ_HOST` | `localhost` | Host de RabbitMQ. |
| `RABBITMQ_PORT` | `5672` | Puerto de RabbitMQ. |
| `RABBITMQ_USERNAME` | `guest` | Usuario de RabbitMQ. |
| `RABBITMQ_PASSWORD` | `guest` | Contraseña de RabbitMQ. |
| `OUTBOX_POLL_INTERVAL_MS` | `5000` | Intervalo del poller outbox. |
| `OUTBOX_MAX_INTENTOS` | `3` | Máximo de reintentos antes de marcar FALLIDO. |
| `JOB_LIMPIEZA_INTERVAL_MS` | `300000` | Intervalo del job de saneamiento. |
| `TIEMPO_MAX_NORMA_EN_PROCESO_MS` | `600000` | Tolerancia para normas en proceso. |
| `TIEMPO_MAX_ARCHIVO_SUBIENDO_MS` | `600000` | Tolerancia para archivos subiendo. |

---

## 9. Convenciones de Código

- **Idioma:** Todo el código, nombres de variables, métodos, comentarios y documentación debe estar en **español**.
- **Nomenclatura:** Usar nombres descriptivos en español. Ejemplo: `ServicioNormas`, `verificarConsultorDisponible`, `crearBucketMinioPostCommit`.
- **Comentarios:** Documentar Javadoc en todas las clases y métodos públicos. Explicar el "por qué" además del "qué".
- **Paquetes:**
  - `controladores` — Controladores REST
  - `servicios` — Lógica de negocio + interfaces
  - `repositorios` — Repositorios JPA
  - `entidades` — Entidades JPA + enums
  - `dtos` — Data Transfer Objects (request/response)
  - `configuraciones` — Beans de Spring (MinIO, RabbitMQ, etc.)
  - `seguridad` — JWT, filtros, manejadores de acceso
  - `eventos/payloads` — Clases de payload de eventos
  - `eventos/listeners` — Consumidores RabbitMQ
  - `middlewares` — Manejadores globales de excepciones
  - `utilidades` — Utilidades transversales (parseadores de documentos)
- **Transacciones:** Usar `@Transactional` en métodos de servicio que modifiquen múltiples entidades. MinIO siempre post-commit.
- **Excepciones:** El manejador global (`ManejadorExcepcionesGlobal`) captura y responde JSON estructurado con `{ estado, error, mensaje, ruta, marcaTemporal }`.

---

## 10. Estado Actual de la Implementación

### ✅ Implementado

- [x] Entidades JPA completas (`Norma`, `ArchivoNorma`, `Evaluacion`, `Consulta`, `Requerimiento`, `TipoRequerimiento`, `DetalleRequerimiento`, `Respuesta`, `SuscripcionNorma`, `OutboxEvento`).
- [x] Claves compuestas (`DetalleRequerimientoId`, `SuscripcionNormaId`).
- [x] Trazabilidad en `Respuesta` (campo `requerimientoId`).
- [x] Seguridad JWT asimétrico completo (`ProveedorJwt`, `FiltroJwt`, `ConfiguracionSeguridad`, `PuntoEntradaNoAutorizado`, `ManejadorAccesoDenegado`).
- [x] CORS configurable por variable de entorno.
- [x] Variables de entorno con `.env.ejemplo` y carga automática.
- [x] DTOs con validaciones Jakarta (`CreacionNormaDTO`, `CargaArchivoANormaDTO`, etc.).
- [x] Parseadores de documentos PDF (`IParseadorDocumentos`, `FabricaParseadorDocumentos`, `ParseadorDocumentosPDF`).
- [x] Repositorios JPA (`NormaRepositorio`, `ArchivoNormaRepositorio`, `OutboxEventoRepositorio`).
- [x] Servicio de normas con lógica de creación, carga de archivos, hash SHA-256, verificación de duplicados.
- [x] Controlador de normas (`NormasControlador`) con endpoints protegidos por `@PreAuthorize`.
- [x] Configuración de MinIO (`ConfiguracionMinio`) con beans desde variables de entorno.
- [x] Manejador global de excepciones (`ManejadorExcepcionesGlobal`) con respuestas JSON estructuradas.
- [x] Configuración de RabbitMQ (`ConfiguracionRabbitMq`) con exchanges, colas, DLX, DLQ, bindings.
- [x] Outbox Pattern (`ServicioOutbox`) con registro atómico + poller `@Scheduled`.
- [x] Payloads de eventos (8 clases) para comunicación con MS Indexación.
- [x] Listeners de respuesta (`ListenerNormaIndexada`, `ListenerNormaIndexacionFallida`, `ListenerArchivoIndexado`, `ListenerArchivoIndexacionFallida`).
- [x] Listener de DLQ (`ListenerDeadLetterQueue`) para auditoría.
- [x] Job de saneamiento (`JobSaneamiento`) con tolerancias parametrizables.
- [x] `application.properties` y `.env.ejemplo` documentados.
- [x] Compilación exitosa (`mvn clean compile`).

### ⏳ Pendiente / Futuro

- [ ] **Endpoints de consulta/evaluación:** Aún no existen controladores para `Evaluacion`, `Consulta`, `Requerimiento`, `Respuesta`. El flujo de evaluación (carga de documento institucional → recuperación híbrida → razonamiento SLM → generación de respuesta) no está implementado.
- [ ] **Integración con Qdrant:** No hay cliente Qdrant ni lógica de búsqueda híbrida (BM25 + embeddings + RRF). Esto corresponde al microservicio de indexación, pero el MS Evaluaciones necesitará consultar Qdrant durante el flujo de evaluación.
- [ ] **Integración con el SLM (Qwen2.5-7B-Instruct):** No hay cliente ni prompts para el modelo. Se necesita un servicio que construya el "prompt mínimo pero completo" y envíe al SLM local.
- [ ] **Tests unitarios y de integración:** No hay tests implementados. Se necesitan tests para seguridad, servicios, listeners y el job de saneamiento.
- [ ] **Docker / docker-compose:** No hay Dockerfile ni docker-compose para levantar PostgreSQL, MinIO, RabbitMQ y el microservicio.
- [ ] **Migraciones de base de datos:** Actualmente `spring.jpa.hibernate.ddl-auto=none`. Se necesitan scripts Flyway o Liquibase para crear los esquemas `cat` y `eval`.
- [ ] **Observabilidad:** No hay métricas (Micrometer), tracing (Zipkin/Jaeger), ni health checks avanzados (solo `actuator/health` está permitido sin autenticación por configuración, aunque actualmente todo requiere auth).
- [ ] **Rate limiting / throttling:** No hay limitación de requests.
- [ ] **Soft delete / auditoría avanzada:** `EntidadAuditable` tiene `creadoEl`, `actualizadoEl`, `estaActivo`, pero no hay mecanismo de soft delete implementado en los servicios.
- [ ] **Optimización de carga de archivos:** El parseador PDF solo valida metadata. No extrae texto ni realiza OCR. La extracción de contenido es responsabilidad del MS Indexación, pero el MS Evaluaciones podría necesitar pre-validación más profunda.
- [ ] **Paginación en endpoints de listado:** `obtenerTodasLasNormas()` devuelve todo sin paginación.
- [ ] **Cache:** No hay caché (Redis o Caffeine) para lecturas frecuentes.

---

## 11. Decisiones de Diseño Archivadas

| Decisión | Justificación |
|----------|---------------|
| **Spring Boot en vez de .NET** | Migración estratégica del equipo. El directorio `Microservicio_Evaluaciones_Drop` contiene el código .NET original como referencia. |
| **Outbox Pattern en vez de publicación directa** | Garantiza atomicidad entre PostgreSQL y RabbitMQ. Evita mensajes huérfanos o normas sin evento. |
| **MinIO post-commit** | MinIO no es transaccional con JPA. Crearlo después del commit permite rollback limpio de BD. El JobSaneamiento compensa si falla. |
| **JWT asimétrico (solo validación)** | El MS Evaluaciones no emite tokens; solo los valida. Esto reduce la superficie de ataque y centraliza la emisión en el MS de autenticación. |
| **Sin endpoints públicos** | Incluso Swagger requiere autenticación. Esto refuerza la seguridad por defecto. |
| `@Scheduled` en vez de Quartz | Suficiente para un único microservicio. Si se escala a múltiples instancias, migrar a Quartz o implementar un lock de base de datos. |
| **DLQ con listener en vez de TTL** | TTL en colas principales podría descartar mensajes legítimos de un consumidor lento. DLQ preserva los mensajes para auditoría y re-procesamiento manual. |

---

## 12. Contacto y Contexto Adicional

- El directorio `Microservicio_Evaluaciones_Drop/` en la raíz contiene el código .NET original. Puede usarse como referencia para replicar lógica, pero no modificar.
- La clave pública RSA de ejemplo existe en git history (`src/main/resources/claves/publica.pem`), pero fue eliminada del working tree. La carga real debe hacerse vía variable de entorno `JWT_CLAVE_PUBLICA`.
- El microservicio de autenticación (.NET) es quien emite los JWT. El esquema de claims y roles está definido en la sección 5.1 de este documento.

---

*Documento generado el 2026-05-16. Mantener actualizado tras cada refactorización significativa.*
