# TDD y value objects

> Nota de concepto del ticket KUN-5. El desarrollador hizo los experimentos y dio su versión de cada respuesta; la IA la corrigió y la redactó.

## ¿Para qué sirve ver el test en rojo antes de escribir el código?

El rojo muestra que la regla aún no se cumple y que el test es capaz de detectarlo. Un test que nunca falló no demuestra nada: el del abono pasaba en verde con `registrar` vacío, porque esperaba `0.00`.

## ¿Qué es un value object y en qué se diferencia `Dinero` de `Cuenta`?

Un value object se define por su valor: dos `Dinero` de 10.00 PEN son iguales e intercambiables, como dos billetes. `Cuenta` es una entidad: importa cuál es, no solo cuánto tiene. En `jshell`, los dos `Dinero` dieron `true`, y dos `Cuenta` con el mismo id dieron `false`, porque un `record` compara sus datos y una `class`, si no defines `equals`, compara si es el mismo objeto.

## ¿Qué ganamos con objetos inmutables que se validan al crearse?

Quien recibe un `Dinero` puede confiar en él: no tiene que revisar si el monto es nulo o negativo, ni si falta la moneda, ni temer que otro lo cambie después. En `jshell`, `diez.sumar(diez)` devolvió un `Dinero` nuevo de 20.00 y `diez` siguió en 10.00; el de -5.00 lanzó la excepción y nunca llegó a existir.

## Errores comunes

- **Perder el resultado de `sumar` o `restar`:** devuelven un objeto nuevo; si no se guarda (`saldo = saldo.sumar(...)`), el cálculo se pierde.
- **Creer que un `record` protege su lista:** sin `List.copyOf`, quien creó el `AsientoContable` podía quitarle una línea después de validado.
- **Confiar en la cobertura:** con el 100 % del dominio cubierto, cambiar `< 0` por `<= 0` en la regla de saldo insuficiente no hizo fallar ningún test.
