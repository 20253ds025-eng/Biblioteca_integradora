package com.biblioteca.auxiliar;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * el que hace las cuentas de cuánto debe pagar la gente por pasarse de días
 */
@RestController
public class MultaController {

    // lo que cobran por día según de dónde sea el libro (da igual si lo escriben en mayúsculas o minúsculas)
    private static final Map<String, Integer> TARIFAS = Map.of(
            "INFANTIL", 3,
            "REFERENCIA", 5,
            "GENERAL", 4,
            "CIENCIAS", 6,
            "LITERATURA", 4
    );

    /**
     * ruta raíz para saber que el servicio está vivo y ver un ejemplo rápido
     */
    @GetMapping("/")
    public ResponseEntity<?> inicio() {
        return ResponseEntity.ok(Map.of(
                "servicio", "auxiliar",
                "estado", "UP",
                "ejemplo", "/multas?seccion=CIENCIAS&dias=3",
                "secciones", List.of("INFANTIL", "REFERENCIA", "GENERAL", "CIENCIAS", "LITERATURA")
        ));
    }

    /**
     * saca la cuenta de la multa por día y el total
     */
    @GetMapping("/multas")
    public ResponseEntity<?> calcularMulta(
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) Integer dias) {

        // checar que no manden cosas raras o vacías
        if (seccion == null || seccion.isBlank() || dias == null || dias < 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "BAD_REQUEST",
                    "mensaje", "Parámetros inválidos: 'seccion' es obligatoria y 'dias' debe ser entero >= 0"
            ));
        }

        String clave = seccion.trim().toUpperCase();
        Integer multaPorDia = TARIFAS.get(clave);

        // si no existe esa sección pues ni modo, error 404
        if (multaPorDia == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "NOT_FOUND",
                    "mensaje", "La sección '" + seccion + "' no existe"
            ));
        }

        int multaTotal = multaPorDia * dias;
        return ResponseEntity.ok(Map.of(
                "seccion", clave,
                "multaPorDia", multaPorDia,
                "multaTotal", multaTotal
        ));
    }
}
