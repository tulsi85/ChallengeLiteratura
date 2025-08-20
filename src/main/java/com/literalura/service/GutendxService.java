package com.literalura.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.literalura.model.dto.GutendxResponse;
import com.literalura.model.dto.LibroDto;
import org.springframework.stereotype.Service;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class GutendxService {

    private static final String BASE_URL = "https://gutendx.com/books/";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GutendxService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public Optional<List<LibroDto>> buscarLibrosPorTitulo(String titulo) {
        try {
            String url = BASE_URL + "?search=" + titulo.replace(" ", "%20");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                GutendxResponse gutendxResponse = objectMapper.readValue(
                        response.body(), GutendxResponse.class);
                return Optional.of(gutendxResponse.results());
            }

            return Optional.empty();

        } catch (Exception e) {
            System.err.println("Error al buscar libros en Gutendx: " + e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<List<LibroDto>> buscarLibrosPorAutor(String autor) {
        try {
            String url = BASE_URL + "?search=" + autor.replace(" ", "%20");
            return buscarLibros(url);
        } catch (Exception e) {
            System.err.println("Error al buscar libros por autor: " + e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<List<LibroDto>> obtenerLibrosPopulares(int limite) {
        try {
            String url = BASE_URL + "?sort=popular&page_size=" + limite;
            return buscarLibros(url);
        } catch (Exception e) {
            System.err.println("Error al obtener libros populares: " + e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<List<LibroDto>> buscarLibros(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            GutendxResponse gutendxResponse = objectMapper.readValue(
                    response.body(), GutendxResponse.class);
            return Optional.of(gutendxResponse.results());
        }

        return Optional.empty();
    }
}