package com.manucha.mutantdetector2025.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dna_sequences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DnaSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 500)
    private String dna;

    @Column(nullable = false)
    private boolean mutant;
}
