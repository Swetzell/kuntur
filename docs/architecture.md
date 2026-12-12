# Kuntur — Arquitectura

Mini core bancario de microservicios (banco ficticio), 100% backend. El alcance se fijó en [ADR-0000](adr/0000-cambio-de-alcance.md).

## Servicios

| Servicio | Stack | Responsabilidad |
| :--- | :--- | :--- |
| `transfer-service` | Spring MVC en la v1 (WebFlux + R2DBC en la fase 6), Resilience4j | API pública de transferencias, idempotencia, orquestación de la saga, outbox |
| `ledger-service` | Spring MVC, JPA | Contabilidad de doble entrada, reservas de fondos (holds), invariantes contables |
| `fraud-service` | WebFlux | Motor antifraude simulado, con latencia y fallos configurables |

```mermaid
flowchart LR
    CLIENT["Cliente API"] --> GW["API Gateway"]
    GW --> TS["transfer-service"]
    TS -->|"HTTP + Resilience4j"| FS["fraud-service (reactivo)"]
    TS <-->|"comandos y eventos"| K[("Kafka API")]
    K <--> LS["ledger-service (JPA)"]
    TS --> PGT[("PostgreSQL transfers")]
    LS --> PGL[("PostgreSQL ledger")]
    TS --> R[("Redis")]
    K --> NOTIF["Notificaciones"]
    TS & LS & FS --> OTEL["OpenTelemetry"]
```

Diagrama de la arquitectura objetivo. En la v1 (fases 0 a 2) la saga usa llamadas REST síncronas; pasa a Kafka en la fase 3.

## Saga de transferencia (orquestada)

1. `transfer-service` recibe la transferencia con `Idempotency-Key` → `PENDING`.
2. `RESERVE_FUNDS` → `ledger-service` crea un hold en la cuenta origen.
3. Chequeo antifraude (circuit breaker, timeout, retry).
4. `POST_TRANSFER` → asiento de doble entrada y captura del hold.
5. `TRANSFER_COMPLETED` → notificaciones.

Compensación: si el antifraude rechaza o el circuito está abierto → `RELEASE_FUNDS` y `REJECTED`. Todos los consumidores son idempotentes.

## Patrones

| Patrón | Dónde |
| :--- | :--- |
| Transactional Outbox | Tabla `outbox` en cada servicio, publicador con `FOR UPDATE SKIP LOCKED` |
| Idempotencia | `Idempotency-Key` en la API + deduplicación por `message_id` |
| Circuit Breaker, Retry, Bulkhead, Timeout | Resilience4j en `transfer-service` → `fraud-service` |
| Cache Aside | Redis para lecturas frecuentes; nunca sobre saldos |
| Saga orquestada | `transfer-service` |
| Orden de bloqueo anti-deadlock | `ledger-service` bloquea cuentas por ID ascendente |
| Arquitectura hexagonal | Todos los servicios |

## Decisiones

Las decisiones de arquitectura se registran como ADRs en [`docs/adr/`](adr/).

## Fases

0. **Base presentable:** Docker Compose mínimo, CI con quality gate, reestructura de alcance y dominio del ledger con TDD.
1. **Ledger sólido:** reservas de fondos, JPA + Flyway + Testcontainers, API contract-first, concurrencia sin deadlock.
2. **Walking skeleton:** transferencia de punta a punta con saga, compensación, idempotencia y resiliencia. Cierra la v1.
3. **Event-driven:** Kafka, outbox, consumidores idempotentes, reintentos y DLQ.
4. **Seguridad:** Keycloak, OAuth2 resource server, JWT, client credentials entre servicios.
5. **Observabilidad:** OpenTelemetry, Prometheus, Grafana, correlation id.
6. **Reactivo, API y carga:** pruebas de API con Karate, carga con Gatling y migración de `transfer-service` a WebFlux + R2DBC.
7. **Azure:** Terraform, ACR, AKS + Helm, Key Vault, API Management y CD.

**Flotante:** tickets que se toman cuando encajan, después de la fase 2 (por ejemplo, Redis con cache aside).
