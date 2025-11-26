package com.manucha.mutantdetector2025.service;

import com.manucha.mutantdetector2025.exception.DnaHashCalculationException;
import com.manucha.mutantdetector2025.model.DnaRecord;
import com.manucha.mutantdetector2025.repository.DnaRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
public class MutantService {

    private final DnaRecordRepository repository;

    public MutantService(DnaRecordRepository repository) {
        this.repository = repository;
    }

    /**
     * Procesa el ADN:
     * - Calcula hash
     * - Busca en la base (cache)
     * - Si no existe, detecta, guarda y devuelve
     */
    @Transactional
    public boolean processAndSave(String[] dna) {
        String hash = hashDna(dna);

        // 1) Buscar si ya fue analizado
        return repository.findByDnaHash(hash)
                .map(DnaRecord::isMutant)
                .orElseGet(() -> {
                    // 2) Si no existe, ejecutar algoritmo
                    boolean mutant = isMutant(dna);

                    // 3) Guardar en BD
                    DnaRecord record = DnaRecord.builder()
                            .dnaHash(hash)
                            .isMutant(mutant)
                            .createdAt(LocalDateTime.now())
                            .build();

                    repository.save(record);

                    return mutant;
                });
    }

    /**
     * Algoritmo de detección (igual que antes)
     */
    public boolean isMutant(String[] dna) {
        char[][] m = buildMatrix(dna);
        int count = 0;

        for (int i = 0; i < m.length; i++) {
            for (int j = 0; j < m.length; j++) {

                if (hasSeq(m, i, j, 0, 1)) count++;   // horizontal
                if (hasSeq(m, i, j, 1, 0)) count++;   // vertical
                if (hasSeq(m, i, j, 1, 1)) count++;   // diagonal ↘
                if (hasSeq(m, i, j, 1, -1)) count++;  // diagonal ↙

                if (count > 1) return true; // más de una secuencia → mutante
            }
        }
        return false;
    }

    private char[][] buildMatrix(String[] dna) {
        int n = dna.length;
        char[][] m = new char[n][n];

        for (int i = 0; i < n; i++) {
            if (dna[i].length() != n)
                throw new IllegalArgumentException("La matriz debe ser NxN");

            for (int j = 0; j < n; j++) {
                char c = dna[i].charAt(j);
                if ("ATCG".indexOf(c) == -1) {
                    throw new IllegalArgumentException("Carácter inválido: " + c);
                }
                m[i][j] = c;
            }
        }
        return m;
    }

    private boolean hasSeq(char[][] m, int i, int j, int di, int dj) {
        int n = m.length;

        int endI = i + 3 * di;
        int endJ = j + 3 * dj;

        if (endI < 0 || endI >= n || endJ < 0 || endJ >= n)
            return false;

        char first = m[i][j];

        for (int k = 1; k < 4; k++) {
            if (m[i + k * di][j + k * dj] != first)
                return false;
        }
        return true;
    }

    /**
     * Calcula hash SHA-256 del DNA (unido por comas)
     */
    private String hashDna(String[] dna) {
        String joined = String.join(",", dna);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(joined.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();

            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new DnaHashCalculationException("Error calculando hash SHA-256 del ADN", e);
        }
    }

    // Record para la respuesta de /stats (ya la usaba tu controlador)
    public record Stats(long count_mutant_dna, long count_human_dna, double ratio) {}

    public Stats getStats() {
        long mutants = repository.countByIsMutant(true);
        long humans = repository.countByIsMutant(false);
        double ratio = humans == 0 ? 0 : (double) mutants / humans;
        return new Stats(mutants, humans, ratio);
    }
}
