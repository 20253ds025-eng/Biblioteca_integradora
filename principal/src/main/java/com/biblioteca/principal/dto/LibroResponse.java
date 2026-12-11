package com.biblioteca.principal.dto;

/**
 * DTO de salida para representar un libro junto con su multa diaria calculada.
 */
public record LibroResponse(
        Long id,
        String titulo,
        String seccion,
        Integer diasAtraso,
        String autorNombre,
        Integer multaPorDia
) {}
