# CI y quality gate

> Nota de concepto del ticket KUN-3. El desarrollador hizo los experimentos y dio su versión de cada respuesta; la IA la corrigió y la redactó.

## ¿Qué gana el proyecto con el CI y la protección de `main`?

Un filtro obligatorio con un estándar mínimo de calidad: cada PR se compila y se testea en una máquina limpia, no en "mi máquina", y la protección impide mergear si el check `build` no está en verde, ni siquiera como admin. En el experimento, el test roto dejó el check en rojo, Sonar ni llegó a ejecutarse y el merge quedó bloqueado.

## ¿Qué mide JaCoCo y qué no mide?

Mide qué líneas y ramas ejecutaron los tests: verde si se ejecutó, amarillo si un `if` dejó alguna rama sin recorrer, rojo si nunca se ejecutó. No mide si el test comprobó el resultado: con un test sin assert y un bug metido a propósito, el build siguió en verde y la cobertura no cambió.

## ¿Qué es un quality gate y por qué "tests verdes" no alcanza?

Es una lista fija de condiciones con umbrales (en "Sonar way", por ejemplo, cobertura mínima de 80 % y cero problemas nuevos) que Sonar aplica al código nuevo y que responde aprobado o rechazado. Los tests solo comprueban lo que verifican sus asserts; el gate revisa lo que ningún test busca, como código sin probar o bugs. Y un verde no es el 100 %: sin `fetch-depth: 0` el gate pasó aunque Sonar avisó que le faltaba la historia de git.

## Errores comunes

- **Quitar `fetch-depth: 0` del checkout:** Sonar no recibe la historia de git y analiza sin saber quién cambió cada línea (`Shallow clone detected`).
- **Primer análisis de una rama en SonarCloud:** todavía no hay una versión anterior contra la cual medir el código nuevo, el gate queda sin calcular y `qualitygate.wait` lo da por fallido.
- **`git stash -u` sin rutas:** guarda y trata de borrar todo lo que git no sigue en el repo, no solo los archivos que querías guardar.
