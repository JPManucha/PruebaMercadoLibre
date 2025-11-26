package com.manucha.mutantdetector2025.dto;

import com.manucha.mutantdetector2025.validation.ValidDnaSequence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Request para verificar si un ADN es mutante")
public record DnaRequest(

        @Schema(
                description = "Secuencia de ADN representada como matriz NxN. Cada string corresponde a una fila.",
                example = "[\"ATGCGA\",\"CAGTGC\",\"TTATGT\",\"AGAAGG\",\"CCCCTA\",\"TCACTG\"]",
                required = true
        )
        @NotNull(message = "DNA no puede ser null")
        @NotEmpty(message = "DNA no puede estar vacío")
        @ValidDnaSequence
        List<String> dna
) {}
