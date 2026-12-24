package com.kuntur.ledger.dominio;

public class MonedaInvalidaException extends RuntimeException {

    public MonedaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
