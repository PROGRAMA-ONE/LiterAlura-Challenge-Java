package com.alura.literalura.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;

public class ConsumoAPI {
    private final HttpClient client;

    public ConsumoAPI() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .version(HttpClient.Version.HTTP_2)
                // Seguir redirecciones 301/302 (p.ej. /books -> /books/)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Realiza una solicitud GET simple a la URL proporcionada.
     * Devuelve el cuerpo de la respuesta como String (UTF-8).
     */
    public String getByQueryParams(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("User-Agent", "Literalura-HttpClient/1.0")
                .GET()
                .build();

        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return response.body();
            }
            throw new RuntimeException("Error HTTP " + status + " al llamar " + url);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("La solicitud fue interrumpida: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new RuntimeException("Error de IO al llamar " + url + ": " + e.getMessage(), e);
        }
    }

    /**
     * Construye una URL con query params y realiza GET.
     * Ejemplo:
     * get("https://gutendex.com/books/", Map.of("search", "dickens great", "languages", "en,fr"));
     */
    public String get(String baseUrl, Map<String, String> queryParams) {
        String baseNormalizada = normalizarBase(baseUrl);
        String urlConParams = construirUrlConParams(baseNormalizada, queryParams);
        return getByQueryParams(urlConParams);
    }

    // ----------------- helpers -----------------

    private String normalizarBase(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Base URL inválida");
        }
        // Evita redirecciones por falta de slash: /books -> /books/
        if (!baseUrl.endsWith("/")) {
            return baseUrl + "/";
        }
        return baseUrl;
    }

    private String construirUrlConParams(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return baseUrl;
        }
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, String> e : params.entrySet()) {
            String key = encode(e.getKey());
            String value = e.getValue() == null ? "" : encode(e.getValue());
            joiner.add(key + "=" + value);
        }
        String separador = baseUrl.contains("?") ? "&" : "?";
        return baseUrl + separador + joiner;
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
