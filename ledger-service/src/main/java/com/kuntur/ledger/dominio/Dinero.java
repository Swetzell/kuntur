package com.kuntur.ledger.dominio;

import java.math.BigDecimal;

public record Dinero(BigDecimal monto, Moneda moneda) {

    public Dinero {
        // BigDecimal.equals compara también la escala: sin normalizar, 150 y 150.00 serían distintos.
        monto = monto.setScale(2);
    }

    public static Dinero de(String monto, Moneda moneda) {
        return new Dinero(new BigDecimal(monto), moneda);
    }
}
