# Kuntur

Mini core bancario de microservicios, 100% backend, para **aprender y demostrar prácticas de backend de nivel bancario**: contabilidad de doble entrada, transferencias orquestadas con sagas, mensajería, resiliencia, seguridad, observabilidad y despliegue en la nube.

> El banco es ficticio. Ningún dato ni operación es real.

La arquitectura completa está en [`docs/architecture.md`](docs/architecture.md) y las decisiones de arquitectura, como ADRs, en [`docs/adr/`](docs/adr/).

## Objetivo

Construir, fase por fase, un sistema que reproduzca los problemas reales de un core bancario (dinero que no puede aparecer ni desaparecer, operaciones que no se pueden duplicar, servicios que fallan a mitad de una transferencia) y resolverlos con las prácticas que se usan en proyectos de banca: arquitectura hexagonal, TDD, sagas con compensación, outbox, consumidores idempotentes, OAuth2, trazas distribuidas, Kubernetes y Azure.

## Estado por fase

| Fase | Contenido | Estado |
| :--- | :--- | :--- |
| 0. Base presentable | Docker Compose, CI con quality gate, reestructura de alcance, dominio del ledger con TDD | En curso |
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
| `ledger-service` | Esqueleto: arranca y expone `/actuator/health` | 8081 |
| `transfer-service` | Pendiente (fase 2) | — |
| `fraud-service` | Pendiente (fase 2) | — |

## Requisitos

- **JDK 21** (Temurin recomendado) con `JAVA_HOME` apuntando a él. El build falla a propósito con cualquier otra versión de Java.
- **No hace falta instalar Maven**: el repositorio incluye Maven Wrapper (`mvnw`), que descarga Maven 3.9.16 y verifica su checksum SHA-256.
- Docker, para la infraestructura local (llega en próximos tickets).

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

## Estructura

```
kuntur/
├── pom.xml              # POM padre: Java 21, BOM de Spring Boot, versiones de plugins, enforcer
├── ledger-service/      # Contabilidad de doble entrada (Spring MVC + JPA)
├── docs/                # Arquitectura, ADRs y notas
└── mvnw, mvnw.cmd       # Maven Wrapper
```

Cada servicio sigue arquitectura hexagonal (`dominio`, `aplicacion`, `adaptador.entrada`, `adaptador.salida`).

## Cómo trabajo con IA

Uso asistentes de IA (Claude Code) como pareja de programación, con reglas explícitas y versionadas en [`CLAUDE.md`](CLAUDE.md):

- **Convenciones del proyecto:** idioma, arquitectura hexagonal, `Dinero` con `BigDecimal`, Flyway, `ProblemDetail`, Conventional Commits.
- **Reglas de colaboración:** la IA explica el porqué de cada decisión, respeta TDD en el dominio, no oculta problemas (nada de `@Disabled` ni bajar reglas de Sonar), justifica cada dependencia nueva y se limita al alcance del ticket.
- **Autoría en conceptos núcleo:** invariantes del ledger, idempotencia, saga, outbox, consumidor idempotente y concurrencia los escribo yo primero; la IA revisa y explica los errores.
- **Modo aprendizaje:** en temas nuevos, la IA explica el concepto con lenguaje simple y una analogía antes de proponer código; todo plan se divide en una versión mínima y mejoras opcionales que apruebo una por una, y no se introducen más de 3 conceptos nuevos por ticket sin preguntar.
- **Notas de concepto:** cada ticket de aprendizaje deja una nota en `docs/conceptos/` redactada por mí y revisada por la IA.
