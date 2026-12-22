# CI y quality gate

> Nota de concepto del ticket KUN-3. Las respuestas las redacta el desarrollador; la IA revisa que sean correctas.
>
> Los comentarios `<!-- Experimento -->` son la guía para responder cada pregunta. Bórralos al escribir tu respuesta.

## Qué problema resuelve

<!-- Con tus palabras: qué gana el proyecto con CI + quality gate + protección de main, juntos. -->

## Cómo se implementó en Kuntur

Recorrido de `.github/workflows/ci.yml` y de lo que se agregó al `pom.xml`, paso por paso:

<!-- Un punto por paso del workflow (disparadores, checkout, setup-java, verify, Sonar) y por cada plugin nuevo del POM. -->

## Preguntas frecuentes

### ¿Qué resuelve el CI que no resuelve correr `./mvnw verify` en mi máquina?

<!-- Experimento: en una rama de prueba, cambia el smoke test para que espere "DOWN" y abre un PR en borrador.
     Observa en qué paso falla, cuánto tarda y qué ve en el PR alguien que nunca clonó el repo. -->

### ¿Qué hace cada paso del workflow y qué se rompe si quitas uno?

<!-- Experimento: en la rama de prueba, quita "fetch-depth: 0" y busca el aviso de Sonar en el log.
     Compara dos runs seguidos: "Cache not found" contra "Cache restored", y el tiempo del paso de Maven. -->

### ¿Qué mide JaCoCo y qué no mide?

<!-- Experimento: ./mvnw verify y abre ledger-service/target/site/jacoco/index.html (¿qué significan verde, amarillo y rojo?).
     Luego escribe un test temporal que llame a un método sin ningún assert y mira qué pasa con la cobertura. -->

### ¿Qué es un quality gate y por qué "tests verdes" no alcanza?

<!-- Experimento: en una rama, agrega 20 líneas o más de código sin test (con menos de 20, SonarCloud ignora la cobertura).
     Observa el estado de los tests, el del gate, qué condición falla en SonarCloud y la línea "QUALITY GATE STATUS" del log. -->

### ¿Por qué el gate mira solo el código nuevo y no todo el proyecto?

<!-- Analogía: la municipalidad revisa la remodelación, no te obliga a reconstruir la casa vieja.
     Experimento: en SonarCloud compara las pestañas "New Code" y "Overall Code", y revisa
     Administration > New Code definition: ¿qué toma como "nuevo"? -->

## Errores comunes

<!-- Los que encuentres al hacer los experimentos. -->
