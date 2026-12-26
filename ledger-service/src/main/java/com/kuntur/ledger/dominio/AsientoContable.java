package com.kuntur.ledger.dominio;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record AsientoContable(List<LineaAsiento> lineas) {
    public AsientoContable{

        lineas = List.copyOf(lineas);

        Set<CuentaId> cuentas = new HashSet<>();
        for(LineaAsiento linea: lineas){
            cuentas.add(linea.cuentaId());
        }

        if(cuentas.size() < 2){
            throw new AsientoInvalidoException("El asiento debe mover al menos dos cuentas");
        }

        Moneda moneda = lineas.get(0).dinero().moneda();
        Dinero cargos = Dinero.de("0.00", moneda);
        Dinero abonos =  Dinero.de("0.00", moneda);

        for(LineaAsiento  linea: lineas){
            if(linea.tipoMovimiento() == TipoMovimiento.CARGO ){
                cargos = cargos.sumar(linea.dinero());
            } else {
                abonos = abonos.sumar(linea.dinero());
            }
        }

        if (!cargos.equals(abonos)) {
            throw new AsientoInvalidoException("El total de cargos debe ser igual al total de abonos");
        }
    }
}
