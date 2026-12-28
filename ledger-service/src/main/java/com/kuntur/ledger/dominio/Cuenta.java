package com.kuntur.ledger.dominio;


public class Cuenta {

    private final CuentaId cuentaId;
    private final Dinero saldo;

    private Cuenta(CuentaId cuentaId, Dinero saldo) {
        this.cuentaId = cuentaId;
        this.saldo = saldo;
    }

    public static Cuenta abrir(CuentaId cuentaId,Moneda moneda) {
        return new Cuenta(cuentaId,Dinero.de("0.00",moneda));
    }

    public Dinero saldo(){
        return saldo;
    }

    public Cuenta registrar(AsientoContable asiento) {
        Dinero saldoActual = saldo();
        for (LineaAsiento lineaAsiento : asiento.lineas()) {
            if (lineaAsiento.cuentaId().equals(cuentaId)) {
                if (lineaAsiento.tipoMovimiento() == TipoMovimiento.ABONO) {
                    saldoActual = saldoActual.sumar(lineaAsiento.dinero());
                } else {
                    saldoActual.validarMismaMoneda(lineaAsiento.dinero());
                    if(saldoActual.monto().compareTo(lineaAsiento.dinero().monto()) < 0){
                        throw new SaldoInsuficienteException("Saldo insuficiente");
                    }
                    saldoActual = saldoActual.restar(lineaAsiento.dinero());
                }
            }
        }
        return new Cuenta(cuentaId, saldoActual);
    }
}
