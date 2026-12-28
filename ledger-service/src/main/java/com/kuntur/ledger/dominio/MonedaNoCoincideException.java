package com.kuntur.ledger.dominio;

public class MonedaNoCoincideException extends RuntimeException {
    public MonedaNoCoincideException(String message) {
        super(message);
    }
}
