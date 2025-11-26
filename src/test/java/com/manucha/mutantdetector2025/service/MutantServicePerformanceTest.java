package com.manucha.mutantdetector2025.service;

import com.manucha.mutantdetector2025.repository.DnaRecordRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MutantServicePerformanceTest {

    @Test
    void isMutant_shouldHandle1000x1000MatrixQuickly() {
        int size = 1000;

        // Armamos una matriz 1000x1000
        String[] dna = new String[size];
        for (int i = 0; i < size; i++) {
            StringBuilder row = new StringBuilder(size);
            for (int j = 0; j < size; j++) {
                row.append((i + j) % 2 == 0 ? 'A' : 'C');
            }
            dna[i] = row.toString();
        }

        // Service con repo mockeado
        DnaRecordRepository repo = Mockito.mock(DnaRecordRepository.class);
        MutantService service = new MutantService(repo);


        service.isMutant(dna);

        long start = System.nanoTime();
        boolean result = service.isMutant(dna);
        long end = System.nanoTime();

        long elapsedMs = (end - start) / 1_000_000;
        System.out.println("Tiempo isMutant() 1000x1000 = " + elapsedMs + " ms, resultado=" + result);

        // Chequeo de performance: debería tardar menos de, por ejemplo, 500 ms
        assertTrue(elapsedMs < 500, "Tardó demasiado: " + elapsedMs + " ms");
    }
}
