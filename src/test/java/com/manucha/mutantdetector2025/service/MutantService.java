package com.manucha.mutantdetector2025.service;

import com.manucha.mutantdetector2025.repository.DnaRecordRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class MutantServiceTest {

    private final DnaRecordRepository repository = Mockito.mock(DnaRecordRepository.class);
    private final MutantService service = new MutantService(repository);

    @Test
    void givenMutantDna_shouldReturnTrue() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTATGT",
                "AGAAGG",
                "CCCCTA",
                "TCACTG"
        };

        assertTrue(service.isMutant(dna));
    }

    @Test
    void givenHumanDna_shouldReturnFalse() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTATTT",
                "AGACGG",
                "GCGTCA",
                "TCACTG"
        };

        assertFalse(service.isMutant(dna));
    }

    @Test
    void givenInvalidCharacter_shouldThrowException() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTXTGT",
                "AGAAGG",
                "CCCCTA",
                "TCACTG"
        };

        assertThrows(IllegalArgumentException.class, () -> service.isMutant(dna));
    }

    @Test
    void givenNonSquareMatrix_shouldThrowException() {
        String[] dna = {
                "ATGCGA",
                "CAGTGC",
                "TTATGT"
        };

        assertThrows(IllegalArgumentException.class, () -> service.isMutant(dna));
    }
}
