package org.example.pagos;

/**
 * Lo que responde POST /payments/authorize.
 * status = APPROVED o DECLINED. authorizationId solo viene si se aprobó; reason solo si se rechazó.
 */
public record AuthorizationResponse(String authorizationId, String status, String reason) {
}
