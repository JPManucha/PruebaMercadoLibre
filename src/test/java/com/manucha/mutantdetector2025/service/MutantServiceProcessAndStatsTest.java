package com.manucha.mutantdetector2025.service;

import com.manucha.mutantdetector2025.model.DnaRecord;
import com.manucha.mutantdetector2025.repository.DnaRecordRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MutantServiceProcessAndStatsTest {

    private final DnaRecordRepository repository = mock(DnaRecordRepository.class);
    private final MutantService service = new MutantService(repository);

    private final String[] MUTANT_DNA = {
            "ATGCGA",
            "CAGTGC",
            "TTATGT",
            "AGAAGG",
            "CCCCTA",
            "TCACTG"
    };

    @Test
    void processAndSave_shouldUseCachedResultWhenHashExists() {
        // dado un registro ya existente en BD
        DnaRecord record = DnaRecord.builder()
                .id(1L)
                .dnaHash("hash-fake")
                .isMutant(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(repository.findByDnaHash(any())).thenReturn(Optional.of(record));

        boolean result = service.processAndSave(MUTANT_DNA);

        assertTrue(result, "Debe devolver el valor cacheado (mutante)");
        // si hay caché, NO debería guardar nada nuevo
        verify(repository, never()).save(any(DnaRecord.class));
    }

    @Test
    void processAndSave_shouldPersistResultWhenHashDoesNotExist() {
        when(repository.findByDnaHash(any())).thenReturn(Optional.empty());

        ArgumentCaptor<DnaRecord> captor = ArgumentCaptor.forClass(DnaRecord.class);

        boolean result = service.processAndSave(MUTANT_DNA);

        assertTrue(result, "El ADN de ejemplo es mutante");

        // verifica que se guardó un registro nuevo
        verify(repository).save(captor.capture());
        DnaRecord saved = captor.getValue();

        assertNotNull(saved.getDnaHash(), "El hash no debería ser nulo");
        assertTrue(saved.isMutant(), "Se debe persistir como mutante");
        assertNotNull(saved.getCreatedAt(), "Debe registrar la fecha de creación");
    }

    @Test
    void getStats_shouldReturnZeroRatioWhenNoHumans() {
        when(repository.countByIsMutant(true)).thenReturn(5L);
        when(repository.countByIsMutant(false)).thenReturn(0L);

        MutantService.Stats stats = service.getStats();

        assertEquals(5L, stats.count_mutant_dna());
        assertEquals(0L, stats.count_human_dna());
        assertEquals(0.0, stats.ratio());
    }

    @Test
    void getStats_shouldCalculateRatioWhenHumansExist() {
        when(repository.countByIsMutant(true)).thenReturn(2L);
        when(repository.countByIsMutant(false)).thenReturn(4L);

        MutantService.Stats stats = service.getStats();

        assertEquals(2L, stats.count_mutant_dna());
        assertEquals(4L, stats.count_human_dna());
        assertEquals(0.5, stats.ratio());
    }
}
