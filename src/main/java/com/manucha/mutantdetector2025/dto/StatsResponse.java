package com.manucha.mutantdetector2025.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Estadísticas de verificaciones de ADN")
public class StatsResponse {

    @Schema(description = "Cantidad total de ADN mutante verificado", example = "10")
    private long count_mutant_dna;

    @Schema(description = "Cantidad total de ADN humano verificado", example = "25")
    private long count_human_dna;

    @Schema(description = "Ratio mutantes/humanos. Si no hay humanos, el valor es 0.0", example = "0.40")
    private double ratio;
}
