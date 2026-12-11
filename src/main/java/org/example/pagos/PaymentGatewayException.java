package org.example.pagos;

/** Se lanza cuando la pasarela de pagos no responde bien (error, caída o demora). */
public class PaymentGatewayException extends RuntimeException {

    public PaymentGatewayException(String mensaje) {
        super(mensaje);
    }

    public PaymentGatewayException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
