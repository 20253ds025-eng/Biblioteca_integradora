package com.biblioteca.principal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * endpoint raíz para comprobar que el servicio está activo y listar las rutas disponibles
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        return ResponseEntity.ok(Map.of(
                "servicio", "principal",
                "estado", "UP",
                "endpoints", List.of(
                        "/api/libros",
                        "/api/libros/{id}",
                        "/api/autores",
                        "/api/autores/{id}/libros",
                        "POST /api/libros"
                )
        ));
    }
}
