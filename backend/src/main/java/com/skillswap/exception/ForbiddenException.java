//se lanza cuando el usuario no tiene permiso para realizar una accion
package com.skillswap.exception;

public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
