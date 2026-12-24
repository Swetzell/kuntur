package com.kuntur.ledger.dominio;

import java.math.BigDecimal;

public record Dinero(BigDecimal monto, Moneda moneda) {

    public Dinero {
        if (monto == null) {
            throw new MontoInvalidoException("El monto no puede ser nulo");
        }
        if (monto.signum() < 0) {
            throw new MontoInvalidoException("El monto no puede ser negativo");
        }
        // Los ceros finales no cambian el valor: 10.000 es válido, 10.005 no.
        if (monto.stripTrailingZeros().scale() > 2) {
            throw new MontoInvalidoException("El monto no puede tener más de 2 decimales");
        }
        if (moneda == null) {
            throw new MonedaInvalidaException("La moneda no puede ser nula");
        }
        // BigDecimal.equals compara también la escala: sin normalizar, 150 y 150.00 serían distintos.
        monto = monto.setScale(2);
    }

    public static Dinero de(String monto, Moneda moneda) {
        return new Dinero(new BigDecimal(monto), moneda);
    }

    public Dinero sumar(Dinero otro) {
        validarMismaMoneda(otro);
        return new Dinero(monto.add(otro.monto), moneda);
    }

    public Dinero restar(Dinero otro) {
        validarMismaMoneda(otro);
        return new Dinero(monto.subtract(otro.monto), moneda);
    }

    private void validarMismaMoneda(Dinero otro) {
        if (!moneda.equals(otro.moneda)) {
            throw new MonedaNoCoincideException("Las monedas no coinciden");
        }
    }
}
