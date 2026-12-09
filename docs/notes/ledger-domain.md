# Notas del dominio contable (KUN-4)

## Doble entrada
La doble entrada significa que el dinero nunca aparece ni desaparece: solo se mueve de una cuenta a otra.
Por eso toda operación registra un asiento que mueve al menos dos cuentas: de dónde sale el dinero (cargo)
y a dónde llega (abono). La regla de oro es que en cada asiento el total de cargos es igual al total de abonos.
Si no coinciden, el asiento se rechaza.
Ejemplo: si deposito S/ 50 en efectivo, el asiento registra un cargo en la caja del banco y un abono en mi cuenta.

## Saldo contable, saldo disponible y reservas
El saldo contable es lo que tengo según los asientos registrados. Solo cambia cuando se registra un asiento.
El saldo disponible es el saldo contable menos las reservas activas. Es lo que puedo usar en este momento,
y las operaciones se validan siempre contra el disponible, no contra el contable.
Una reserva es el monto que estoy tratando de transferir mientras se valida la operación:
- Al crear la reserva, baja el disponible, pero el contable no cambia.
- Si la operación se confirma, la reserva se captura: se registra el asiento y baja el contable.
- Si la operación se rechaza, la reserva se libera: el disponible vuelve a su valor y no se registra ningún asiento.

## Dinero en código
No se usa double porque en binario algunos decimales no se pueden representar exactos
(0.1 + 0.2 da 0.30000000000000004), y en un banco ese error hace que las cuentas no cuadren.
Se usa BigDecimal, con tres reglas:
- Crearlo a partir de un String (new BigDecimal("0.1")), nunca desde un double, porque copiaría el error.
- Normalizar siempre a 2 decimales al crear el objeto, para que 150 y 150.00 sean iguales y equals y hashCode funcionen bien.
- El monto siempre va con su moneda, en el value object Dinero, para que no se puedan sumar ni operar montos de monedas distintas.
  Dinero no convierte monedas: convertir es una operación de negocio explícita (qué tipo de cambio, de qué fuente y de qué momento)
  que además tiene que quedar registrada.

## TDD
Se escribe el test antes del código, en un ciclo de tres pasos con el mismo test:
1. Rojo: escribo el test y falla, porque el código todavía no existe.
2. Verde: escribo el código mínimo para que ese mismo test pase.
3. Refactor: limpio el código y el test sigue en verde.
   Después repito el ciclo con el siguiente comportamiento.

## Invariantes del ledger (para los tests de KUN-5 y KUN-6)
- Un asiento siempre está balanceado: total de cargos = total de abonos.
- Un asiento mueve al menos dos cuentas.
- Un monto nunca es nulo ni negativo.
- No se pueden sumar ni operar montos de monedas distintas.
- No se puede reservar más que el saldo disponible.
- El saldo contable solo cambia cuando se registra un asiento.
- Liberar o capturar dos veces la misma reserva no tiene efecto extra.
