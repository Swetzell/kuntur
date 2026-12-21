# Docker Compose

> Nota de concepto del ticket KUN-2. Las respuestas las redactó el desarrollador; la IA revisó que fueran correctas.

## Qué problema resuelve

Sirve para que cada persona que pruebe el proyecto tenga la misma versión que yo al instante, sin hacer configuraciones pesadas ni correr el riesgo de que el proyecto no arranque igual que el mío.

## Cómo se implementó en Kuntur

Recorrido de `docker-compose.yml` bloque por bloque:

- `image`: es la imagen que estamos usando.
- `environment`: inyecta variables de configuración.
- `ports`: expone puertos al host.
- `volumes`: persiste datos fuera del contenedor.
- `healthcheck`: verifica si el servicio responde.

## Preguntas frecuentes

### ¿Por qué no usar `latest`?

Local y CI pierden reproducibilidad.

### ¿Qué diferencia hay entre `docker compose down` y `docker compose down -v`?

`down` detiene y elimina los contenedores, pero conserva los volúmenes. `down -v` también borra los volúmenes.

### ¿Para qué sirve `.env.example` si el `.env` no se sube a git?

Es una plantilla de variables sin secretos.

## Errores comunes

### Cambiar la contraseña en `.env` con el volumen ya creado

La ignora y conserva la clave anterior.

### Olvidar crear el `.env`

Compose falla y avisa que falta.
