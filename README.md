# Kuntur

[![CI](https://github.com/Swetzell/kuntur/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Swetzell/kuntur/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=Swetzell_kuntur&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Swetzell_kuntur)
[![Cobertura](https://sonarcloud.io/api/project_badges/measure?project=Swetzell_kuntur&metric=coverage)](https://sonarcloud.io/component_measures?id=Swetzell_kuntur&metric=coverage)

Mini core bancario de microservicios, 100% backend, para **aprender y demostrar prácticas de backend de nivel bancario**: contabilidad de doble entrada, transferencias orquestadas con sagas, mensajería, resiliencia, seguridad, observabilidad y despliegue en la nube.

> El banco es ficticio. Ningún dato ni operación es real.

La arquitectura completa está en [`docs/architecture.md`](docs/architecture.md) y las decisiones de arquitectura, como ADRs, en [`docs/adr/`](docs/adr/).

## Objetivo

Construir, fase por fase, un sistema que reproduzca los problemas reales de un core bancario (dinero que no puede aparecer ni desaparecer, operaciones que no se pueden duplicar, servicios que fallan a mitad de una transferencia) y resolverlos con las prácticas que se usan en proyectos de banca: arquitectura hexagonal, TDD, sagas con compensación, outbox, consumidores idempotentes, OAuth2, trazas distribuidas, Kubernetes y Azure.

## Estado por fase

| Fase | Contenido | Estado |
| :--- | :--- | :--- |
| 0. Base presentable | Docker Compose, CI con quality gate, reestructura de alcance, dominio del ledger con TDD | Completada |
| 1. Ledger sólido | Reservas, JPA + Flyway + Testcontainers, API contract-first, concurrencia | Pendiente |
| 2. Walking skeleton | Transferencia de punta a punta: saga, compensación, idempotencia, resiliencia (v1) | Pendiente |
| 3. Event-driven | Kafka, outbox, consumidores idempotentes, DLQ | Pendiente |
| 4. Seguridad | Keycloak, OAuth2 resource server, JWT, client credentials | Pendiente |
| 5. Observabilidad | OpenTelemetry, Prometheus, Grafana, correlation id | Pendiente |
| 6. Reactivo, API y carga | Karate, Gatling, migración de `transfer-service` a WebFlux + R2DBC | Pendiente |
| 7. Azure | Terraform, ACR, AKS + Helm, Key Vault, API Management, CD | Pendiente |

### Módulos

| Módulo | Estado | Puerto |
| :--- | :--- | :--- |
| `ledger-service` | Dominio completo (asientos, cuentas y saldos); falta persistencia y API. Expone `/actuator/health` | 8081 |
| `transfer-service` | Pendiente (fase 2) | — |
| `fraud-service` | Pendiente (fase 2) | — |

## Requisitos

- **JDK 21** (Temurin recomendado) con `JAVA_HOME` apuntando a él. El build falla a propósito con cualquier otra versión de Java.
- **No hace falta instalar Maven**: el repositorio incluye Maven Wrapper (`mvnw`), que descarga Maven 3.9.16 y verifica su checksum SHA-256.
- **Docker** con Docker Compose v2 (el comando `docker compose`, con espacio), para la infraestructura local.

## Infraestructura local

`docker-compose.yml` levanta **PostgreSQL 17** (imagen `postgres:17.12-trixie`) con la base `ledger`, para `ledger-service`. Redpanda y Redis se agregan con los tickets que los usan.

1. Crear el `.env` con las credenciales (solo la primera vez). El `.env` está ignorado por git; `.env.example` es la plantilla versionada:

   ```bash
   cp .env.example .env          # Linux, macOS, Git Bash
   Copy-Item .env.example .env   # Windows PowerShell
   ```

   Luego cambia `POSTGRES_PASSWORD` en el `.env`.

2. Levantar y esperar a que el estado sea `(healthy)`:

   ```bash
   docker compose up -d
   docker compose ps
   ```

3. Comprobar la conexión (usa el usuario de tu `.env`):

   ```bash
   docker compose exec postgres psql -U kuntur -d ledger -c "select version();"
   ```

   Desde el host, PostgreSQL escucha en `localhost:5433` (no en 5432, para no chocar con un PostgreSQL instalado en la máquina) y solo acepta conexiones locales.

4. Bajar el entorno:

   ```bash
   docker compose down      # detiene y elimina el contenedor; los datos quedan en el volumen ledger-data
   docker compose down -v   # además borra el volumen: base vacía en el próximo up
   ```

> Las variables `POSTGRES_*` solo se aplican al crear la base por primera vez. Si cambias usuario o contraseña en el `.env`, ejecuta `docker compose down -v` para recrearla (se pierden los datos).

## Cómo levantarlo

Compilar y ejecutar todos los tests:

```bash
./mvnw verify          # Linux, macOS, Git Bash
.\mvnw.cmd verify      # Windows PowerShell / cmd
```

Levantar `ledger-service`:

```bash
./mvnw -pl ledger-service spring-boot:run
# o, con el jar ya construido:
java -jar ledger-service/target/ledger-service-0.1.0-SNAPSHOT.jar
```

Comprobar que está vivo:

```bash
curl http://localhost:8081/actuator/health
# {"status":"UP"}
```

El reporte de cobertura de JaCoCo queda en `ledger-service/target/site/jacoco/index.html`.

## Integración continua

Cada PR a `main` y cada push a `main` ejecutan el workflow [`ci.yml`](.github/workflows/ci.yml): `./mvnw verify` con Temurin 21 (tests y cobertura con JaCoCo) y después el análisis de SonarCloud, que falla si el quality gate no pasa. `main` está protegida: solo se entra por PR y con el check `build` en verde. Dependabot propone actualizaciones semanales de Maven y de GitHub Actions.

## Estructura

```
kuntur/
├── pom.xml              # POM padre: Java 21, BOM de Spring Boot, versiones de plugins, enforcer
├── ledger-service/      # Contabilidad de doble entrada (Spring MVC + JPA)
├── .github/             # Workflow de CI, Dependabot y plantilla de PR
├── docs/                # Arquitectura, ADRs, notas y conceptos
├── docker-compose.yml   # Infraestructura local (PostgreSQL)
├── .env.example         # Plantilla de credenciales locales (copiar a .env)
└── mvnw, mvnw.cmd       # Maven Wrapper
```

Cada servicio sigue arquitectura hexagonal (`dominio`, `aplicacion`, `adaptador.entrada`, `adaptador.salida`).

## Cómo trabajo con IA

Uso asistentes de IA (Claude Code) como pareja de programación, con reglas explícitas y versionadas en [`CLAUDE.md`](CLAUDE.md):

- **Convenciones del proyecto:** idioma, arquitectura hexagonal, `Dinero` con `BigDecimal`, Flyway, `ProblemDetail`, Conventional Commits.
- **Reglas de colaboración:** la IA explica el porqué de cada decisión, respeta TDD en el dominio, no oculta problemas (nada de `@Disabled` ni bajar reglas de Sonar), justifica cada dependencia nueva y se limita al alcance del ticket.
- **Autoría en conceptos núcleo:** invariantes del ledger, idempotencia, saga, outbox, consumidor idempotente y concurrencia los escribo yo primero; la IA revisa y explica los errores.
- **Modo aprendizaje:** en temas nuevos, la IA explica el concepto con lenguaje simple y una analogía antes de proponer código; todo plan se divide en una versión mínima y mejoras opcionales que apruebo una por una, y no se introducen más de 3 conceptos nuevos por ticket sin preguntar.
- **Notas de concepto:** cada ticket de aprendizaje deja una nota corta en `docs/conceptos/`. Yo hago los experimentos y doy mi versión de cada respuesta; la IA la corrige y la redacta, y yo la reviso.
