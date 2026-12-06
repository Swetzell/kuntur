# Kuntur

Mini core bancario de microservicios para **aprender y demostrar prácticas de backend de nivel bancario**: contabilidad de doble entrada, transferencias reactivas orquestadas con sagas, resiliencia, seguridad y observabilidad. Sobre él corre **AegisOps**, una capa de IA que diagnostica incidentes del propio sistema a partir de su telemetría.

> El banco es ficticio. Ningún dato ni operación es real.

La arquitectura completa está en [`docs/architecture.md`](docs/architecture.md) y las decisiones en `docs/adr/`.

## Estado

| Módulo | Estado | Puerto |
| :--- | :--- | :--- |
| `ledger-service` | Esqueleto: arranca y expone `/actuator/health` | 8081 |
| `transfer-service` | Pendiente | — |
| `fraud-service` | Pendiente | — |
| `aegisops-agent` | Pendiente | — |
| `ops-mcp-server` | Pendiente | — |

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
├── docs/                # Arquitectura y ADRs
└── mvnw, mvnw.cmd       # Maven Wrapper
```

Cada servicio sigue arquitectura hexagonal (`dominio`, `aplicacion`, `adaptador.entrada`, `adaptador.salida`). Las convenciones de código y de colaboración están en [`CLAUDE.md`](CLAUDE.md).
