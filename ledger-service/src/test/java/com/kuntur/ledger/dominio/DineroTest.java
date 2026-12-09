package com.kuntur.ledger.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DineroTest {

    @Test
    void montosConDistintaEscalaSonIguales() {
        Dinero sinDecimales = Dinero.de("150", Moneda.PEN);
        Dinero conDecimales = Dinero.de("150.00", Moneda.PEN);

        assertThat(sinDecimales).isEqualTo(conDecimales);
        assertThat(sinDecimales).hasSameHashCodeAs(conDecimales);
    }
}
