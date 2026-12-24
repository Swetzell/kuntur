package com.kuntur.ledger.dominio;

public record LineaAsiento(CuentaId cuentaId,TipoMovimiento tipoMovimiento, Dinero dinero) {

    public LineaAsiento {
        if (dinero.monto().signum() <= 0){
            throw new MontoInvalidoException("El monto no puede ser negativo o cero");
        }
    }
}
