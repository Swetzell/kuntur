package com.kuntur.ledger.dominio;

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
    }
}
