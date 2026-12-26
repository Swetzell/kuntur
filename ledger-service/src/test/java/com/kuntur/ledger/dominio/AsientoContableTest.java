package com.kuntur.ledger.dominio;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class AsientoContableTest {

    @Test
    public void nadieDebeRegistrarMovimientoDeDineroIncompleto(){

        CuentaId cuentaId = new CuentaId(UUID.randomUUID());

        LineaAsiento lineaAsiento = new LineaAsiento(cuentaId,TipoMovimiento.ABONO,Dinero.de("50.00",Moneda.PEN));

        assertThatThrownBy(() -> new AsientoContable(List.of(lineaAsiento)))
            .isInstanceOf(AsientoInvalidoException.class)
            .hasMessage("El asiento debe mover al menos dos cuentas");
    }

    @Test
    public void nadieDebeRegistrarMovimientoDeCuentaASiMismo(){

        CuentaId cuentaId = new CuentaId(UUID.randomUUID());

        LineaAsiento primeraLineaAsiento = new LineaAsiento(cuentaId,TipoMovimiento.ABONO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento segundaLineaAsiento = new LineaAsiento(cuentaId,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));

        assertThatThrownBy(() -> new AsientoContable(List.of(primeraLineaAsiento,segundaLineaAsiento)))
            .isInstanceOf(AsientoInvalidoException.class)
            .hasMessage("El asiento debe mover al menos dos cuentas");
    }

    @Test
    public void probarQueElAsientoEsCorrecto(){
        CuentaId origen = new CuentaId(UUID.randomUUID());
        CuentaId destino = new CuentaId(UUID.randomUUID());

        LineaAsiento lineaOrigen = new LineaAsiento(origen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(destino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        AsientoContable asiento =  new AsientoContable(List.of(lineaOrigen,lineaDestino));
        assertThat(asiento.lineas()).containsExactly(lineaOrigen,lineaDestino);
    }

    @Test
    public void probarQueElAsientoCreadoNoCambia(){
        CuentaId origen = new CuentaId(UUID.randomUUID());
        CuentaId destino = new CuentaId(UUID.randomUUID());

        LineaAsiento lineaOrigen = new LineaAsiento(origen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento lineaDestino = new LineaAsiento(destino, TipoMovimiento.ABONO, Dinero.de("50.00", Moneda.PEN));

        List<LineaAsiento> lineas = new ArrayList<>(List.of(lineaOrigen,lineaDestino));

        AsientoContable asiento =  new AsientoContable(lineas);
        lineas.remove(lineaOrigen);
        assertThat(asiento.lineas()).containsExactly(lineaOrigen,lineaDestino);
    }

    @Test
    public void elTotalDeCargosDebeSerIgualAAbonos(){

        CuentaId cuentaOrigen = new CuentaId(UUID.randomUUID());
        CuentaId cuentaDestino = new CuentaId(UUID.randomUUID());

        LineaAsiento primeraLineaAsiento = new LineaAsiento(cuentaOrigen,TipoMovimiento.CARGO,Dinero.de("50.00",Moneda.PEN));
        LineaAsiento segundaLineaAsiento = new LineaAsiento(cuentaDestino,TipoMovimiento.ABONO,Dinero.de("80.00",Moneda.PEN));

        assertThatThrownBy(() -> new AsientoContable(List.of(primeraLineaAsiento,segundaLineaAsiento)))
            .isInstanceOf(AsientoInvalidoException.class)
            .hasMessage("El total de cargos debe ser igual al total de abonos");
    }
}
