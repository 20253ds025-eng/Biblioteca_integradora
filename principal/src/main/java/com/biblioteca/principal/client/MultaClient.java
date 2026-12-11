package com.biblioteca.principal.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

/**
 * el que le pregunta a la otra app cuánto es de multa
 */
@Component
public class MultaClient {

    private static final Logger log = LoggerFactory.getLogger(MultaClient.class);
    private final WebClient webClient;

    public MultaClient(@Value("${auxiliar.url}") String auxiliarUrl) {
        this.webClient = WebClient.builder().baseUrl(auxiliarUrl).build();
    }

    /**
     * pide la multa por día; si la otra app está apagada o tarda más de 2s nomás regresa null para que no truene todo
     */
    public Integer obtenerMultaPorDia(String seccion, int dias) {
        try {
            Map<String, Object> respuesta = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/multas")
                            .queryParam("seccion", seccion)
                            .queryParam("dias", dias)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .timeout(Duration.ofSeconds(2))
                    .block();

            if (respuesta != null && respuesta.get("multaPorDia") instanceof Number numero) {
                return numero.intValue();
            }
            return null;
        } catch (Exception ex) {
            log.warn("No se pudo obtener la multa desde el servicio auxiliar para sección '{}': {}", seccion, ex.getMessage());
            return null;
        }
    }
}
