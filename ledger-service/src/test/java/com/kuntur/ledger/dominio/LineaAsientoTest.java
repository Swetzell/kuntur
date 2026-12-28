package com.kuntur.ledger.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;


public class LineaAsientoTest {

    @Test
    public void testLineaAsientoConMontoCeroFalla(){
        CuentaId cuentaUno = new CuentaId(UUID.randomUUID());

        assertThatThrownBy(() -> new LineaAsiento(cuentaUno,TipoMovimiento.CARGO,Dinero.de("0.00",Moneda.PEN)))
                .isInstanceOf(MontoInvalidoException.class)
                .hasMessage("El monto no puede ser negativo o cero");

    }
}
