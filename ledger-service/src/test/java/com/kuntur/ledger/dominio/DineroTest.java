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

    @Test
    void sumaDosMontosDeDinero() {
        Dinero primerMonto = Dinero.de("10.75", Moneda.PEN);
        Dinero segundoMonto = Dinero.de("5.50", Moneda.PEN);

        Dinero sumaDinero = primerMonto.sumar(segundoMonto);

        assertThat(sumaDinero).isEqualTo(Dinero.de("16.25", Moneda.PEN));
    }

    @Test
    void sumarDosMontosDeMonedasDistintasFalla() {
        Dinero primerMonto = Dinero.de("10.00", Moneda.PEN);
        Dinero segundoMonto = Dinero.de("5.50", Moneda.USD);

        assertThatThrownBy(() -> primerMonto.sumar(segundoMonto))
            .isInstanceOf(MonedaNoCoincideException.class)
            .hasMessage("Las monedas no coinciden");
    }

    @Test
    void restarDosMontosDeDinero(){
        Dinero primerMonto = Dinero.de("10.25", Moneda.PEN);
        Dinero segundoMonto = Dinero.de("5.50", Moneda.PEN);

        Dinero restarDinero = primerMonto.restar(segundoMonto);

        assertThat(restarDinero).isEqualTo(Dinero.de("4.75",Moneda.PEN));
    }

    @Test
    void restarDosMontosDeMonedasDistintasFalla(){
        Dinero primerMonto = Dinero.de("10.25", Moneda.PEN);
        Dinero segundoMonto = Dinero.de("5.50", Moneda.USD);

        assertThatThrownBy(() -> primerMonto.restar(segundoMonto))
            .isInstanceOf(MonedaNoCoincideException.class)
            .hasMessage("Las monedas no coinciden");
    }

    @Test
    void rechazaMonedaNula() {
        assertThatThrownBy(() -> Dinero.de("10.00", null))
                .isInstanceOf(MonedaInvalidaException.class)
                .hasMessage("La moneda no puede ser nula");
    }
}
