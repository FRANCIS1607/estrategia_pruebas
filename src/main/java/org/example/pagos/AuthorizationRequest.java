package org.example.pagos;

import java.math.BigDecimal;

/** Lo que enviamos a POST /payments/authorize. */
public record AuthorizationRequest(String orderId, BigDecimal amount, String currency, String cardToken) {
}
