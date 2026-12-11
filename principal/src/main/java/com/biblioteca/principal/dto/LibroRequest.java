package com.biblioteca.principal.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada para crear un nuevo libro.
 */
public record LibroRequest(
        @NotBlank(message = "El título es obligatorio") String titulo,
        @NotBlank(message = "La sección es obligatoria") String seccion,
        @NotNull(message = "Los días de atraso son obligatorios") @Min(value = 0, message = "Los días de atraso deben ser >= 0") Integer diasAtraso,
        @NotNull(message = "El autorId es obligatorio") Long autorId
) {}
