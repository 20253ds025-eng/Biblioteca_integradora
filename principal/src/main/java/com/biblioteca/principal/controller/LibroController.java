package com.biblioteca.principal.controller;

import com.biblioteca.principal.dto.AutorConLibrosResponse;
import com.biblioteca.principal.dto.LibroRequest;
import com.biblioteca.principal.dto.LibroResponse;
import com.biblioteca.principal.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * las rutas de la api para pedir o subir libros y autores
 */
@RestController
@RequestMapping("/api")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping("/libros")
    public List<LibroResponse> listarLibros() {
        return libroService.listarLibros();
    }

    @GetMapping("/libros/{id}")
    public LibroResponse obtenerLibro(@PathVariable Long id) {
        return libroService.obtenerLibro(id);
    }

    @GetMapping("/autores")
    public List<AutorConLibrosResponse> listarAutores() {
        return libroService.listarAutores();
    }

    @GetMapping("/autores/{id}/libros")
    public AutorConLibrosResponse obtenerLibrosPorAutor(@PathVariable Long id) {
        return libroService.obtenerLibrosPorAutor(id);
    }

    @PostMapping("/libros")
    public ResponseEntity<LibroResponse> crearLibro(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crearLibro(request));
    }
}
