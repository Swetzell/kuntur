# ADR-0000: Cambio de alcance — Kuntur pasa a ser 100% backend

- Estado: Aceptado
- Fecha: 2026-12-12

## Contexto
Kuntur se planificó como un core bancario con una capa de IA (AegisOps) que diagnosticaba incidentes del
propio sistema con Spring AI, un servidor MCP propio y RAG. También incluía Azure Functions y Logic Apps.
El foco del proyecto se precisó: las prácticas de backend que se usan en proyectos de banca, es decir,
microservicios, persistencia, testing, mensajería, resiliencia, seguridad, observabilidad y nube.

## Decisión
Kuntur pasa a ser 100% backend. Salen del alcance AegisOps, Spring AI, el servidor MCP, RAG,
Azure Functions y Logic Apps.

## Alternativas consideradas
- Mantener AegisOps como fase final opcional: descartado; compite por tiempo con lo prioritario y diluye el foco.
- Mantener Functions y Logic Apps: descartado; suman costo y complejidad sin cubrir una necesidad prioritaria
  frente a AKS, ACR, Key Vault y API Management.

## Consecuencias
- El backlog se reordena por fases (ver docs/architecture.md).
- Desaparece la restricción de Spring Boot 4.2 que imponía Spring AI; se mantiene 4.2 por ser la versión
  soportada (ver ADR-0004).
