package com.manucha.mutantdetector2025.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class ValidDnaSequenceValidator implements ConstraintValidator<ValidDnaSequence, List<String>> {

    @Override
    public boolean isValid(List<String> dna, ConstraintValidatorContext context) {
        // 1) No nulo / no vacío
        if (dna == null || dna.isEmpty()) {
            return false;
        }

        int n = dna.size();

        // 2) Tamaño mínimo 4x4
        if (n < 4) {
            return false;
        }

        for (String row : dna) {
            // 3) Fila null → ADN inválido
            if (row == null) {
                return false;
            }

            // 4) Matriz cuadrada: largo de la fila = cantidad de filas
            if (row.length() != n) {
                return false;
            }

            // 5) Solo caracteres A/T/C/G
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if ("ATCG".indexOf(c) == -1) {
                    return false;
                }
            }
        }

        return true;
    }
}
