# Kuntur — Arquitectura

Mini core bancario de microservicios (banco ficticio) con una capa de IA, AegisOps, que diagnostica incidentes del propio sistema a partir de su telemetría.

## Servicios

| Servicio | Stack | Responsabilidad |
| :--- | :--- | :--- |
| `transfer-service` | WebFlux, R2DBC, WebClient, Resilience4j, Redis | API pública de transferencias, idempotencia, orquestación de la saga, outbox reactivo |
| `ledger-service` | Spring MVC, JPA | Contabilidad de doble entrada, reservas de fondos (holds), invariantes contables |
| `fraud-service` | WebFlux | Motor antifraude simulado, con latencia y fallos configurables |
| `aegisops-agent` | Spring AI | Diagnóstico de incidentes con aprobación humana |
| `ops-mcp-server` | Spring AI MCP | Tools de solo lectura sobre logs, métricas, trazas y commits |

```mermaid
flowchart LR
    CLIENT["Cliente API"] --> GW["API Gateway"]
    GW --> TS["transfer-service (reactivo)"]
    TS -->|"WebClient + Resilience4j"| FS["fraud-service"]
    TS <-->|"comandos y eventos"| K[("Kafka API")]
    K <--> LS["ledger-service (JPA)"]
    TS --> PGT[("PostgreSQL transfers")]
    LS --> PGL[("PostgreSQL ledger")]
    TS --> R[("Redis")]
    K --> NOTIF["Notificaciones"]
    TS & LS & FS --> OTEL["OpenTelemetry"]
    OTEL --> AG["AegisOps"]
```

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
| Cache Aside | Redis para el resumen de cuenta |
| Saga orquestada | `transfer-service` |
| Orden de bloqueo anti-deadlock | `ledger-service` bloquea cuentas por ID ascendente |
| Arquitectura hexagonal | Todos los servicios, verificada con ArchUnit |

## Decisiones

Las decisiones de arquitectura se registran como ADRs en `docs/adr/`.

## Fases

1. Core bancario: ledger, transferencias reactivas, saga, resiliencia, seguridad, observabilidad, Kubernetes local.
2. AegisOps: agente de diagnóstico con MCP y RAG sobre la telemetría.
3. Azure: AKS, ACR, API Management, Key Vault (infraestructura con Terraform).
4. Serverless: Functions, Logic Apps, Storage.
5. Incidentes inyectados, evaluación del agente y pruebas de carga.
