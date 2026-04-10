package edu.eci.dosw.sportlife.core.exception;

public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException() {
        super("No tienes permisos para acceder a este recurso");
    }
}