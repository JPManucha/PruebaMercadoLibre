package com.manucha.mutantdetector2025.repository;

import com.manucha.mutantdetector2025.model.DnaSequence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DnaSequenceRepository extends JpaRepository<DnaSequence, Long> {
    Optional<DnaSequence> findByDna(String dna);
}
