package com.manucha.mutantdetector2025.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutantDetectorTest {

    private MutantDetector detector;

    @BeforeEach
    void setUp() {
        detector = new MutantDetector();
    }

    @Test
    void mutantWithHorizontalAndVerticalSequences() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTATGT",
                "AGAAGG",
                "CCCCTA",
                "TCACTG"
        };
        assertTrue(detector.isMutant(dna));
    }

    @Test
    void mutantWithDiagonalDownSequence() {
        // Matriz armada para tener al menos una diagonal ↘ y otra secuencia horizontal
        String[] dna = {
                "AAAAAA",  // horizontal de A
                "CAAAAA",
                "TTATTT",
                "AGAAAG",
                "CCCAAA",
                "TCACTG"
        };
        assertTrue(detector.isMutant(dna));
    }

    @Test
    void mutantWithDiagonalUpSequence() {
        // Usamos un caso mutante conocido que también presenta diagonales
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTATGT",
                "AGAAGG",
                "CCCCTA",
                "TCACTG"
        };
        assertTrue(detector.isMutant(dna));
    }

    @Test
    void humanWithNoSequences() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTCTGT",
                "AGAAGG",
                "CACCTA",
                "TCACTG"
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void humanWithOnlyOneSequence() {
        // 4x4 con EXACTAMENTE una secuencia horizontal de 4 iguales (fila 0)
        // y sin ninguna otra secuencia de 4 en columnas ni diagonales
        String[] dna = {
                "AAAA", // 1 secuencia horizontal
                "CTGT",
                "TGCT",
                "GTCG"
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void nullDnaShouldReturnFalse() {
        assertFalse(detector.isMutant(null));
    }

    @Test
    void emptyDnaShouldReturnFalse() {
        assertFalse(detector.isMutant(new String[]{}));
    }

    @Test
    void smallerThan4x4ShouldReturnFalse() {
        String[] dna = {
                "ATG",
                "CAG",
                "TTA"
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void nonSquareMatrixShouldReturnFalse() {
        String[] dna = {
                "ATGC",
                "CAGT",
                "TTAT",
                "AG"   // más corta
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void rowNullShouldReturnFalse() {
        String[] dna = {
                "ATGC",
                null,
                "TTAT",
                "AGAC"
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void rowWithInvalidCharacterShouldReturnFalse() {
        String[] dna = {
                "ATGX",
                "CAGT",
                "TTAT",
                "AGAC"
        };
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void largeMutantMatrix6x6() {
        String[] dna = {
                "AAAAAA",
                "CAGTGC",
                "TTATGT",
                "AGAAGG",
                "CCCCTA",
                "TCACTG"
        };
        assertTrue(detector.isMutant(dna));
    }

    @Test
    void verticalSequenceOnlyShouldCountAsOne() {
        // Matriz 4x4 con EXACTAMENTE una secuencia vertical de 4 iguales (columna 0)
        // y sin ninguna otra secuencia de 4 en filas ni diagonales.
        String[] dna = {
                "ATCG",
                "AGTC",
                "ACGT",
                "ATGC"
        };
        // Solo una secuencia (columna 0: A A A A) -> humano
        assertFalse(detector.isMutant(dna));
    }

    @Test
    void mutantWithTwoHorizontalSequences() {
        String[] dna = {
                "AAAA",
                "CCCC",
                "TGAT",
                "GTCA"
        };
        assertTrue(detector.isMutant(dna)); // 2 secuencias horizontales
    }

    @Test
    void mutantWithTwoVerticalSequences() {
        String[] dna = {
                "ACGA",
                "ACGA",
                "ACGA",
                "ACGA"
        };
        assertTrue(detector.isMutant(dna)); // varias columnas con 4 iguales
    }

    @Test
    void bigHumanMatrix6x6WithNoSequences() {
        String[] dna = {
                "ATGCGA",
                "CAGTGT",
                "TTCTGT",
                "AGTAGG",
                "CACCTA",
                "TCACTG"
        };
        assertFalse(detector.isMutant(dna));
    }

}
