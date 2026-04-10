package edu.eci.dosw.sportlife.core.exception;

public class CartEmptyException extends RuntimeException {

    public CartEmptyException() {
        super("El carrito está vacío, no se puede procesar el pago");
    }
}