# Kuntur — Guía para asistentes de IA

Este archivo lo leen Claude Code y otros asistentes al trabajar en el repo. Define el contexto, las convenciones y cómo colaborar.

## Contexto

Kuntur es un mini core bancario de microservicios construido para aprender y demostrar prácticas de backend de nivel bancario, con una capa de IA (AegisOps) que diagnostica incidentes del propio sistema. El banco es ficticio.

El desarrollador está aprendiendo: WebFlux/Reactor, TDD/BDD, Kafka, sagas, Kubernetes y Azure son temas nuevos para él. Ver `docs/architecture.md`.

## Stack

- Java 21, Spring Boot (versión estable actual), Maven multi-módulo con Maven Wrapper
- `ledger-service`: Spring MVC + JPA + PostgreSQL (bloqueante a propósito)
- `transfer-service`, `fraud-service`: WebFlux + R2DBC + WebClient (reactivos)
- Kafka API (Redpanda en local), Redis, Keycloak, OpenTelemetry
- Tests: JUnit 5, Mockito, AssertJ, Testcontainers, StepVerifier, Cucumber, ArchUnit
- Calidad: GitHub Actions + SonarCloud

## Comandos

```bash
./mvnw verify                              # build + todos los tests
./mvnw -pl ledger-service test             # tests de un módulo
docker compose --profile ledger up -d      # infraestructura del ledger
docker compose down                        # bajar todo
```

## Convenciones de código

- **Idioma:** código, identificadores, commits y títulos de PR en inglés. Documentación y ADRs en español.
- **Arquitectura hexagonal por servicio:** `domain` (sin Spring ni JPA), `application` (casos de uso, puertos), `adapter.in` (REST, consumidores), `adapter.out` (persistencia, clientes, productores).
- **Dinero:** siempre `BigDecimal` con moneda, encapsulado en el value object `Money`. Nunca `double` ni `float`.
- **Dominio:** inmutable cuando sea posible; records para value objects; sin Lombok en `domain`.
- **Base de datos:** solo migraciones Flyway; prohibido `ddl-auto=update`.
- **Errores HTTP:** `ProblemDetail` (RFC 9457).
- **Reactivo:** nunca bloquear el event loop (`block()`, JDBC, I/O síncrono) en servicios WebFlux.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `test:`, `chore:`, `docs:`, `refactor:`), con referencia al ticket (`feat(ledger): add Money value object (KUN-5)`).
- **Ramas:** `feature/KUN-<n>-<descripcion-corta>`; un PR por ticket hacia `main`.

## Reglas de colaboración con la IA

1. **Explica el porqué.** Al generar código no trivial (dominio, reactivo, saga, concurrencia), explica la decisión y la alternativa descartada. El objetivo del proyecto es aprender, no solo que funcione.
2. **TDD en el dominio.** En `domain`, primero el test que falla, después la implementación mínima, después el refactor. No generes implementación de dominio sin su test.
3. **No ocultes problemas.** Prohibido desactivar tests, bajar reglas de Sonar o agregar `@Disabled` para que el build pase.
4. **Dependencias nuevas, justificadas.** Antes de agregar una dependencia, di para qué sirve y qué alternativa había.
5. **Cero secretos** en código, configuración versionada o logs. Usa `.env` (ignorado) y variables de entorno.
6. **Cambios acotados al ticket.** No refactorices fuera del alcance del ticket sin avisar.
