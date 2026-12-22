## Qué cambia

<!-- Resumen del cambio en 1 a 3 líneas. -->

## Por qué

<!-- Problema que resuelve o criterio del ticket que cumple. -->

Closes #<!-- número del issue (desde KUN-11 no coincide con el número KUN) -->

## Cómo probarlo

<!-- Comandos y qué observar. -->

```bash
./mvnw verify
```

## Checklist

- [ ] `./mvnw verify` pasa en local.
- [ ] El título y los commits siguen Conventional Commits con la referencia al ticket (`feat(ledger): ... (KUN-n)`).
- [ ] Sin secretos en código, configuración versionada ni logs.
- [ ] Sin tests desactivados ni reglas de Sonar rebajadas para que pase el build.
- [ ] Si el ticket tiene la etiqueta `concepto`: nota en `docs/conceptos/` actualizada.
- [ ] Si cambia cómo se usa o se levanta el proyecto: README actualizado.
