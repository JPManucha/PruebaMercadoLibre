package com.manucha.mutantdetector2025.controller;

import com.manucha.mutantdetector2025.dto.DnaRequest;
import com.manucha.mutantdetector2025.dto.ErrorResponse;
import com.manucha.mutantdetector2025.dto.StatsResponse;
import com.manucha.mutantdetector2025.service.MutantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(
        name = "Mutant Detector",
        description = "API para detección de ADN mutante y consulta de estadísticas."
)
public class MutantController {

    private final MutantService mutantService;

    @PostMapping("/mutant")
    @Operation(
            summary = "Verificar si un ADN es mutante",
            description = "Recibe una matriz NxN de ADN y determina si pertenece a un mutante. " +
                    "Retorna 200 OK si es mutante, 403 Forbidden si es humano."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "El ADN corresponde a un mutante"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "El ADN corresponde a un humano (no mutante)"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ADN inválido (no es NxN, caracteres inválidos, etc.)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno al procesar el ADN (por ejemplo, error calculando el hash)"
            )
    })
    public ResponseEntity<Void> checkMutant(@Valid @RequestBody DnaRequest request) {

        boolean isMutant = mutantService.processAndSave(
                request.dna().toArray(new String[0])
        );

        return isMutant
                ? ResponseEntity.ok().build()
                : ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/stats")
    @Operation(
            summary = "Obtener estadísticas de verificaciones de ADN",
            description = "Devuelve la cantidad de ADN mutante, humano y el ratio mutantes/humanos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estadísticas calculadas correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = StatsResponse.class)
                    )
            )
    })
    public ResponseEntity<StatsResponse> getStats() {
        MutantService.Stats stats = mutantService.getStats();

        StatsResponse response = new StatsResponse(
                stats.count_mutant_dna(),
                stats.count_human_dna(),
                stats.ratio()
        );

        return ResponseEntity.ok(response);
    }
}
