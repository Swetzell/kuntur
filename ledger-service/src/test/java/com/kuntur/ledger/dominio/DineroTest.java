package com.kuntur.ledger.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DineroTest {

    @Test
    void montosConDistintaEscalaSonIguales() {
        Dinero sinDecimales = Dinero.de("150", Moneda.PEN);
        Dinero conDecimales = Dinero.de("150.00", Moneda.PEN);

        assertThat(sinDecimales).isEqualTo(conDecimales);
        assertThat(sinDecimales).hasSameHashCodeAs(conDecimales);
    }

    @Test
    void rechazaMontoNulo() {
        assertThatThrownBy(() -> new Dinero(null, Moneda.PEN))
                .isInstanceOf(MontoInvalidoException.class)
                .hasMessage("El monto no puede ser nulo");
    }

    @Test
    void rechazaMontoNegativo() {
        assertThatThrownBy(() -> Dinero.de("-1.00", Moneda.PEN))
                .isInstanceOf(MontoInvalidoException.class)
                .hasMessage("El monto no puede ser negativo");
    }

    @Test
    void rechazaMontoConMasDeDosDecimales() {
        assertThatThrownBy(() -> Dinero.de("10.005", Moneda.PEN))
                .isInstanceOf(MontoInvalidoException.class)
                .hasMessage("El monto no puede tener más de 2 decimales");
    }

    @Test
    void aceptaDecimalesExtraSiSonCeros() {
        assertThat(Dinero.de("10.000", Moneda.PEN)).isEqualTo(Dinero.de("10.00", Moneda.PEN));
    }
}
