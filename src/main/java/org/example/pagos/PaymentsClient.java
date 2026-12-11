package org.example.pagos;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/**
 * Cliente (consumidor) de la API de pagos.
 * Es el código que el contrato Pact y los tests con WireMock ponen a prueba.
 */
public class PaymentsClient {

    private final RestClient http;

    public PaymentsClient(String urlBase) {
        this(urlBase, Duration.ofSeconds(5));
    }

    public PaymentsClient(String urlBase, Duration tiempoMaximoDeRespuesta) {
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout((int) tiempoMaximoDeRespuesta.toMillis());
        this.http = RestClient.builder()
                .baseUrl(urlBase)
                .requestFactory(fabrica)
                .build();
    }

    public AuthorizationResponse authorize(AuthorizationRequest solicitud) {
        try {
            AuthorizationResponse respuesta = http.post()
                    .uri("/payments/authorize")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(solicitud)
                    .retrieve()
                    .body(AuthorizationResponse.class);

            if (respuesta == null) {
                throw new PaymentGatewayException("La pasarela respondió sin contenido");
            }
            return respuesta;
        } catch (RestClientException e) {
            // Error HTTP (4xx/5xx), conexión caída o tiempo agotado
            throw new PaymentGatewayException("No se pudo autorizar el pago: " + e.getMessage(), e);
        }
    }
}
