//representa el estado de una solicitud de intercambio
package com.skillswap.entity;

public enum SwapStatus {
    PENDING, // pendiente
    ACCEPTED, // aceptada
    REJECTED, // rechazada
    CANCELLED, // cancelada
    COMPLETED// completada
}
