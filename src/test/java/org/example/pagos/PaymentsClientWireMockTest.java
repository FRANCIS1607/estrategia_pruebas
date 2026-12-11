package org.example.pagos;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.math.BigDecimal;
import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Simulamos la pasarela de pagos externa con WireMock para probar cómo reacciona
 * nuestro cliente ante respuestas normales, errores y demoras.
 */
class PaymentsClientWireMockTest {

    @RegisterExtension
    static WireMockExtension pasarela = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private final AuthorizationRequest solicitud =
            new AuthorizationRequest("ORD-2001", new BigDecimal("75.00"), "USD", "tok_test_1");

    @Test
    void shouldReturnApprovedWhenGatewayApproves() {
        pasarela.stubFor(post(urlEqualTo("/payments/authorize"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.orderId", equalTo("ORD-2001")))
                .willReturn(okJson("{\"authorizationId\":\"AUTH-1\",\"status\":\"APPROVED\"}")));
        var cliente = new PaymentsClient(pasarela.baseUrl());

        var respuesta = cliente.authorize(solicitud);

        assertEquals("APPROVED", respuesta.status());
        assertEquals("AUTH-1", respuesta.authorizationId());
        // Además comprobamos que el cliente sí hizo la llamada esperada
        pasarela.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }

    @Test
    void shouldReturnDeclinedWhenGatewayDeclines() {
        pasarela.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(okJson("{\"status\":\"DECLINED\",\"reason\":\"INSUFFICIENT_FUNDS\"}")));
        var cliente = new PaymentsClient(pasarela.baseUrl());

        var respuesta = cliente.authorize(solicitud);

        assertEquals("DECLINED", respuesta.status());
        assertEquals("INSUFFICIENT_FUNDS", respuesta.reason());
    }

    @Test
    void shouldFailWhenGatewayReturnsServerError() {
        pasarela.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(aResponse().withStatus(500)));
        var cliente = new PaymentsClient(pasarela.baseUrl());

        assertThrows(PaymentGatewayException.class, () -> cliente.authorize(solicitud));
    }

    @Test
    void shouldFailWhenGatewayIsTooSlow() {
        // La pasarela tarda 1.5 s y nuestro cliente solo espera 0.3 s
        pasarela.stubFor(post(urlEqualTo("/payments/authorize"))
                .willReturn(okJson("{\"authorizationId\":\"AUTH-2\",\"status\":\"APPROVED\"}")
                        .withFixedDelay(1500)));
        var cliente = new PaymentsClient(pasarela.baseUrl(), Duration.ofMillis(300));

        assertThrows(PaymentGatewayException.class, () -> cliente.authorize(solicitud));
    }
}
