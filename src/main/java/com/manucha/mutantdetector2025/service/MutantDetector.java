package com.manucha.mutantdetector2025.service;

import org.springframework.stereotype.Service;

@Service
public class MutantDetector {

    private static final int SEQUENCE_LENGTH = 4;

    public boolean isMutant(String[] dna) {
        // Casos básicos / inválidos
        if (dna == null || dna.length == 0) {
            return false;
        }

        int n = dna.length;

        if (n < SEQUENCE_LENGTH) {
            return false;
        }

        char[][] matrix = new char[n][];

        for (int i = 0; i < n; i++) {
            String row = dna[i];
            if (row == null || row.length() != n) {
                return false; // no cuadrada o fila null
            }

            char[] chars = row.toCharArray();
            for (char c : chars) {
                if (c != 'A' && c != 'T' && c != 'C' && c != 'G') {
                    return false; // carácter inválido
                }
            }
            matrix[i] = chars;
        }

        int sequenceCount = 0;

        // Single pass por la matriz
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                char base = matrix[row][col];

                // Horizontal →
                if (col <= n - SEQUENCE_LENGTH) {
                    if (checkHorizontal(matrix, row, col, base)) {
                        sequenceCount++;
                        if (sequenceCount > 1) {
                            return true; // early termination
                        }
                    }
                }

                // Vertical ↓
                if (row <= n - SEQUENCE_LENGTH) {
                    if (checkVertical(matrix, row, col, base)) {
                        sequenceCount++;
                        if (sequenceCount > 1) {
                            return true;
                        }
                    }
                }

                // Diagonal ↘
                if (row <= n - SEQUENCE_LENGTH && col <= n - SEQUENCE_LENGTH) {
                    if (checkDiagonalDown(matrix, row, col, base)) {
                        sequenceCount++;
                        if (sequenceCount > 1) {
                            return true;
                        }
                    }
                }

                // Diagonal ↗
                if (row >= SEQUENCE_LENGTH - 1 && col <= n - SEQUENCE_LENGTH) {
                    if (checkDiagonalUp(matrix, row, col, base)) {
                        sequenceCount++;
                        if (sequenceCount > 1) {
                            return true;
                        }
                    }
                }
            }
        }

        return false; // 0 o 1 secuencia → humano
    }

    private boolean checkHorizontal(char[][] m, int row, int col, char base) {
        return m[row][col + 1] == base &&
                m[row][col + 2] == base &&
                m[row][col + 3] == base;
    }

    private boolean checkVertical(char[][] m, int row, int col, char base) {
        return m[row + 1][col] == base &&
                m[row + 2][col] == base &&
                m[row + 3][col] == base;
    }

    private boolean checkDiagonalDown(char[][] m, int row, int col, char base) {
        return m[row + 1][col + 1] == base &&
                m[row + 2][col + 2] == base &&
                m[row + 3][col + 3] == base;
    }

    private boolean checkDiagonalUp(char[][] m, int row, int col, char base) {
        return m[row - 1][col + 1] == base &&
                m[row - 2][col + 2] == base &&
                m[row - 3][col + 3] == base;
    }
}
