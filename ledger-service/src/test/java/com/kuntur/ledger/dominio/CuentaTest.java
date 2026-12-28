package com.kuntur.ledger.dominio;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CuentaTest {

    @Test
    public void abrirNuevaCuentaTest(){
        CuentaId cuentaId = new CuentaId(UUID.randomUUID());

        Cuenta cuenta = Cuenta.abrir(cuentaId,Moneda.PEN);

        assertThat(cuenta.saldo()).isEqualTo(Dinero.de("0.00",Moneda.PEN));
    }

    @Test
    public void probarQueElAbonoQuedaCorrecto(){
        CuentaId idOrigen = new CuentaId(UUID.randomUUID());
        CuentaId idDestino = new CuentaId(UUID.randomUUID());

        Cuenta cuentaLuis = Cuenta.abrir(idDestino,Moneda.PEN);

        LineaAsiento lineaOrigen = new LineaAsiento(idOrigen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(idDestino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        List<LineaAsiento> lineas = new ArrayList<>(List.of(lineaOrigen,lineaDestino));

        AsientoContable asiento = new AsientoContable(lineas);
        Cuenta luisActualizado = cuentaLuis.registrar(asiento);

        assertThat(luisActualizado.saldo()).isEqualTo(Dinero.de("50.00",Moneda.PEN));
    }

    @Test
    public void probarQueElCargoQuedaCorrecto(){
        CuentaId idOrigen = new CuentaId(UUID.randomUUID());
        CuentaId idDestino = new CuentaId(UUID.randomUUID());

        Cuenta cuentaLuis = Cuenta.abrir(idDestino,Moneda.PEN);

        LineaAsiento lineaOrigen = new LineaAsiento(idOrigen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(idDestino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        List<LineaAsiento> lineas = new ArrayList<>(List.of(lineaOrigen,lineaDestino));

        AsientoContable asiento = new AsientoContable(lineas);
        Cuenta luisActualizado = cuentaLuis.registrar(asiento);

        LineaAsiento pagoDeLuis = new LineaAsiento(idDestino, TipoMovimiento.CARGO, Dinero.de("20.00", Moneda.PEN));
        LineaAsiento cobroDeAna = new LineaAsiento(idOrigen, TipoMovimiento.ABONO, Dinero.de("20.00", Moneda.PEN));

        AsientoContable segundoAsiento = new AsientoContable(List.of(pagoDeLuis, cobroDeAna));
        Cuenta luisDespuesDePagar = luisActualizado.registrar(segundoAsiento);

        assertThat(luisDespuesDePagar.saldo()).isEqualTo(Dinero.de("30.00",Moneda.PEN));
    }

    @Test
    public void probarQueTieneSaldoInsuficiente(){
        CuentaId idOrigen = new CuentaId(UUID.randomUUID());
        CuentaId idDestino = new CuentaId(UUID.randomUUID());

        Cuenta cuentaLuis = Cuenta.abrir(idDestino,Moneda.PEN);

        LineaAsiento pagoDeLuis = new LineaAsiento(idDestino, TipoMovimiento.CARGO, Dinero.de("20.00", Moneda.PEN));
        LineaAsiento cobroDeAna = new LineaAsiento(idOrigen, TipoMovimiento.ABONO, Dinero.de("20.00", Moneda.PEN));

        AsientoContable segundoAsiento = new AsientoContable(List.of(pagoDeLuis, cobroDeAna));
        assertThatThrownBy(() -> cuentaLuis.registrar(segundoAsiento))
        .isInstanceOf(SaldoInsuficienteException.class)
            .hasMessage("Saldo insuficiente");
    }

    @Test
    public void probarQueElCargoEnOtraMonedaFalla(){
        CuentaId idOrigen = new CuentaId(UUID.randomUUID());
        CuentaId idDestino = new CuentaId(UUID.randomUUID());

        Cuenta cuentaLuis = Cuenta.abrir(idDestino,Moneda.PEN);

        LineaAsiento lineaOrigen = new LineaAsiento(idOrigen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(idDestino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        List<LineaAsiento> lineas = new ArrayList<>(List.of(lineaOrigen,lineaDestino));

        AsientoContable asiento = new AsientoContable(lineas);
        Cuenta luisActualizado = cuentaLuis.registrar(asiento);

        LineaAsiento pagoDeLuis = new LineaAsiento(idDestino, TipoMovimiento.CARGO, Dinero.de("80.00", Moneda.USD));
        LineaAsiento cobroDeAna = new LineaAsiento(idOrigen, TipoMovimiento.ABONO, Dinero.de("80.00", Moneda.USD));

        AsientoContable segundoAsiento = new AsientoContable(List.of(pagoDeLuis, cobroDeAna));
        assertThatThrownBy(() -> luisActualizado.registrar(segundoAsiento))
            .isInstanceOf(MonedaNoCoincideException.class)
            .hasMessage("Las monedas no coinciden");


    }

    @Test
    public void probarQueGastaTodoSuSaldo(){
        CuentaId idOrigen = new CuentaId(UUID.randomUUID());
        CuentaId idDestino = new CuentaId(UUID.randomUUID());

        Cuenta cuentaLuis = Cuenta.abrir(idDestino,Moneda.PEN);

        LineaAsiento lineaOrigen = new LineaAsiento(idOrigen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(idDestino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        List<LineaAsiento> lineas = new ArrayList<>(List.of(lineaOrigen,lineaDestino));

        AsientoContable asiento = new AsientoContable(lineas);
        Cuenta luisActualizado = cuentaLuis.registrar(asiento);

        LineaAsiento pagoDeLuis = new LineaAsiento(idDestino, TipoMovimiento.CARGO, Dinero.de("50.00", Moneda.PEN));
        LineaAsiento cobroDeAna = new LineaAsiento(idOrigen, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        AsientoContable segundoAsiento = new AsientoContable(List.of(pagoDeLuis, cobroDeAna));
        Cuenta luisDespuesDePagar = luisActualizado.registrar(segundoAsiento);

        assertThat(luisDespuesDePagar.saldo()).isEqualTo(Dinero.de("00.00",Moneda.PEN));
    }
}
