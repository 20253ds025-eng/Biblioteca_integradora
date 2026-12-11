package com.biblioteca.principal.dto;

import java.util.List;

/**
 * DTO de salida que agrupa un autor con la lista de sus libros.
 */
public record AutorConLibrosResponse(
        Long id,
        String nombre,
        List<LibroResponse> libros
) {}
