//se utiliza para indicar que una solicitud es invalida y el servidor no puede procesarla
package com.skillswap.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
