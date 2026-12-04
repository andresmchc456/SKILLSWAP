//se lanza cuando un recurso solicitado no se encuentra
package com.skillswap.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
