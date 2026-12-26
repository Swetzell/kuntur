package com.kuntur.ledger.dominio;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.UUID;

public class CuentaTest {

    @Test
    public void abrirNuevaCuentaTest(){
        CuentaId cuentaId = new CuentaId(UUID.randomUUID());

        Cuenta cuenta = Cuenta.abrir(cuentaId,Moneda.PEN);

        assertThat(cuenta.saldo()).isEqualTo(Dinero.de("0.00",Moneda.PEN));
    }
}
