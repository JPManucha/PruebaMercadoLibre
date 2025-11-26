package com.manucha.mutantdetector2025.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Respuesta de error estándar de la API")
public record ErrorResponse(

        @Schema(description = "Fecha y hora en que ocurrió el error", example = "2025-11-22T22:31:45.123")
        LocalDateTime timestamp,

        @Schema(description = "Código HTTP asociado al error", example = "400")
        int status,

        @Schema(description = "Nombre del error HTTP", example = "Bad Request")
        String error,

        @Schema(description = "Mensaje de error detallado",
                example = "Invalid DNA sequence: must be a square NxN matrix (minimum 4x4) with only A, T, C, G characters")
        String message,

        @Schema(description = "Path del endpoint donde ocurrió el error", example = "/mutant")
        String path
) {}
