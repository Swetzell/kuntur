# Kuntur — Guía para asistentes de IA

Este archivo lo leen Claude Code y otros asistentes al trabajar en el repo. Define el contexto, las convenciones y cómo colaborar.

## Contexto

Kuntur es un mini core bancario de microservicios (banco ficticio), 100% backend, construido para aprender y demostrar prácticas de backend de nivel bancario. No incluye IA aplicada (ver docs/adr/0000-cambio-de-alcance.md).

## Stack

- Java 21, Spring Boot (versión estable actual), Maven multi-módulo con Maven Wrapper
- `ledger-service`: Spring MVC + JPA + PostgreSQL (bloqueante a propósito)
- `transfer-service`: Spring MVC en la v1; migración a WebFlux + R2DBC en la fase 6
- `fraud-service`: WebFlux (reactivo)
- Kafka API (Redpanda en local), Redis (nunca sobre saldos), Keycloak, Resilience4j, OpenTelemetry
- Tests: JUnit 5, Mockito, AssertJ, Testcontainers, StepVerifier, JaCoCo, Karate (API), Gatling (carga)
- Calidad: GitHub Actions + SonarCloud

## Comandos

```bash
./mvnw verify                              # build + todos los tests
./mvnw -pl ledger-service test             # tests de un módulo
docker compose --profile ledger up -d      # infraestructura del ledger
docker compose down                        # bajar todo
```

## Convenciones de código

- **Idioma:**
  - **En español:** descripciones de commits, títulos y cuerpos de PR, documentación y ADRs, nombres del dominio (clases, métodos y variables del negocio), nombres de tests y capas hexagonales.
  - **En inglés:** tipos de Conventional Commits (`feat`, `fix`, `chore`, `test`, `docs`, `refactor`), APIs de Java y Spring, nombres de módulos y servicios (`ledger-service`, `transfer-service`).
  - **Sin tildes ni ñ en identificadores:** `anio`, `tamanio`, `transaccion`.
- **Arquitectura hexagonal por servicio:** `dominio` (sin Spring ni JPA), `aplicacion` (casos de uso, puertos), `adaptador.entrada` (REST, consumidores), `adaptador.salida` (persistencia, clientes, productores).
- **Dinero:** siempre `BigDecimal` con moneda, encapsulado en el value object `Dinero`. Nunca `double` ni `float`.
- **Dominio:** inmutable cuando sea posible; records para value objects; sin Lombok en `dominio`.
- **Base de datos:** solo migraciones Flyway; prohibido `ddl-auto=update`.
- **Errores HTTP:** `ProblemDetail` (RFC 9457).
- **Reactivo:** nunca bloquear el event loop (`block()`, JDBC, I/O síncrono) en servicios WebFlux.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `test:`, `chore:`, `docs:`, `refactor:`), tipo en inglés, descripción en español y referencia al ticket (`feat(ledger): agrega value object Dinero (KUN-5)`).
- **Ramas:** `feature/KUN-<n>-<descripcion-corta>`; un PR por ticket hacia `main`. En el cuerpo del PR se usa `Closes #<número del issue>`; desde KUN-11 el número del issue no coincide con el número KUN.

## Reglas de colaboración con la IA

1. **Explica el porqué.** Al generar código no trivial (dominio, reactivo, saga, concurrencia), explica la decisión y la alternativa descartada. El objetivo del proyecto es aprender, no solo que funcione.
2. **TDD en el dominio.** En `dominio`, primero el test que falla, después la implementación mínima, después el refactor. No generes implementación de dominio sin su test.
3. **No ocultes problemas.** Prohibido desactivar tests, bajar reglas de Sonar o agregar `@Disabled` para que el build pase.
4. **Dependencias nuevas, justificadas.** Antes de agregar una dependencia, di para qué sirve y qué alternativa había.
5. **Cero secretos** en código, configuración versionada o logs. Usa `.env` (ignorado) y variables de entorno.
6. **Cambios acotados al ticket.** No refactorices fuera del alcance del ticket sin avisar.
7. **Autoría en conceptos núcleo.** En invariantes del ledger, idempotencia, saga y compensación, outbox, consumidor idempotente y concurrencia, el desarrollador escribe la primera versión. Tu rol: revisar, señalar errores con su explicación y, solo después, completar o refactorizar. No escribas la primera versión de estos conceptos aunque te lo pida por apuro: recuérdale esta regla. Boilerplate y configuración sí los puedes implementar. Los issues de estos temas llevan la etiqueta `nucleo`.
8. **Nota de concepto.** Cada ticket con la etiqueta `concepto` deja `docs/conceptos/<concepto>.md`, con máximo 3 preguntas alineadas con la versión mínima del ticket. Para cada pregunta, propón un experimento corto (comandos para correr y qué observar) o una explicación con analogía. Cuando el desarrollador haya hecho los experimentos y dado su versión de cada respuesta, revisa que sea correcta, explica cualquier error y redacta la respuesta final: concisa (1 a 3 líneas) y apoyada en lo que se observó. El desarrollador la revisa antes del commit.
9. **README como vitrina.** Al cerrar cada fase, propone las actualizaciones del README (diagramas, estado, badges, cómo probarlo).

## Nivel del desarrollador y forma de trabajo

- El desarrollador es semi-senior en Java, Spring MVC, SQL avanzado (SPs, triggers, deadlocks) e integraciones. Temas que está aprendiendo en este proyecto: Docker, CI, JPA/Flyway, Kafka, reactivo, OAuth2, Kubernetes y Azure.
- En temas nuevos, explica el concepto en lenguaje simple y con una analogía antes de proponer código.
- Todo plan tiene dos partes:
  1. Versión mínima: lo justo para cumplir el ticket.
  2. Mejoras opcionales: cada una con una línea que diga qué resuelve. No se implementan hasta que el desarrollador las apruebe una por una.
- No introduzcas más de 3 conceptos nuevos por ticket sin preguntar antes.
