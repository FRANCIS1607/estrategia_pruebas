package org.example.pagos;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Contrato Pact entre el consumidor "orders-ui" y el proveedor "payments-api"
 * para el endpoint POST /payments/authorize.
 *
 * Al ejecutar estas pruebas, Pact genera el archivo del contrato en:
 * target/pacts/orders-ui-payments-api.json
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "payments-api", pactVersion = PactSpecVersion.V3)
class PaymentsContractTest {

    // ---------- Interacción 1: pago aprobado ----------

    @Pact(consumer = "orders-ui", provider = "payments-api")
    public RequestResponsePact autorizacionAprobada(PactDslWithProvider builder) {
        return builder
                .given("la tarjeta tiene fondos suficientes")
                .uponReceiving("una solicitud de autorización válida")
                    .path("/payments/authorize")
                    .method("POST")
                    .matchHeader("Content-Type", "application/json.*", "application/json")
                    .body(new PactDslJsonBody()
                            .stringType("orderId", "ORD-1001")
                            .numberType("amount", 150.50)
                            .stringValue("currency", "USD")
                            .stringType("cardToken", "tok_visa_123"))
                .willRespondWith()
                    .status(200)
                    .headers(Map.of("Content-Type", "application/json"))
                    .body(new PactDslJsonBody()
                            .stringType("authorizationId", "AUTH-9001")
                            .stringValue("status", "APPROVED"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "autorizacionAprobada")
    void shouldAuthorizePaymentWhenCardHasFunds(MockServer servidorSimulado) {
        // Arrange: el cliente real apunta al servidor simulado de Pact
        var cliente = new PaymentsClient(servidorSimulado.getUrl());
        var solicitud = new AuthorizationRequest("ORD-1001", new BigDecimal("150.50"), "USD", "tok_visa_123");

        // Act
        var respuesta = cliente.authorize(solicitud);

        // Assert
        assertEquals("APPROVED", respuesta.status());
        assertNotNull(respuesta.authorizationId());
    }

    // ---------- Interacción 2: pago rechazado ----------

    @Pact(consumer = "orders-ui", provider = "payments-api")
    public RequestResponsePact autorizacionRechazada(PactDslWithProvider builder) {
        return builder
                .given("la tarjeta no tiene fondos")
                .uponReceiving("una solicitud de autorización sin fondos")
                    .path("/payments/authorize")
                    .method("POST")
                    .matchHeader("Content-Type", "application/json.*", "application/json")
                    .body(new PactDslJsonBody()
                            .stringType("orderId", "ORD-1002")
                            .numberType("amount", 9999.99)
                            .stringValue("currency", "USD")
                            .stringType("cardToken", "tok_visa_456"))
                .willRespondWith()
                    .status(200)
                    .headers(Map.of("Content-Type", "application/json"))
                    .body(new PactDslJsonBody()
                            .stringValue("status", "DECLINED")
                            .stringValue("reason", "INSUFFICIENT_FUNDS"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "autorizacionRechazada")
    void shouldReportDeclinedPaymentWhenCardHasNoFunds(MockServer servidorSimulado) {
        var cliente = new PaymentsClient(servidorSimulado.getUrl());
        var solicitud = new AuthorizationRequest("ORD-1002", new BigDecimal("9999.99"), "USD", "tok_visa_456");

        var respuesta = cliente.authorize(solicitud);

        assertEquals("DECLINED", respuesta.status());
        assertEquals("INSUFFICIENT_FUNDS", respuesta.reason());
        assertNull(respuesta.authorizationId());
    }
}
