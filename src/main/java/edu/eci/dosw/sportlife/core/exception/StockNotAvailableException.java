package edu.eci.dosw.sportlife.core.exception;

public class StockNotAvailableException extends RuntimeException {

    public StockNotAvailableException(String productName, Integer requested, Integer available) {
        super("Stock insuficiente para '" + productName + "'. " +
                "Solicitado: " + requested + ", disponible: " + available);
    }
}