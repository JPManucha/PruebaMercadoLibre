package com.manucha.mutantdetector2025.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manucha.mutantdetector2025.dto.DnaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MutantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void mutantEndpoint_shouldReturn200ForMutant() throws Exception {
        var body = new DnaRequest(
                List.of("ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")
        );

        mockMvc.perform(
                post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body))
        ).andExpect(status().isOk());
    }

    @Test
    void mutantEndpoint_shouldReturn403ForHuman() throws Exception {
        var body = new DnaRequest(
                List.of("ATGCGA","CAGTGC","TTATTT","AGACGG","GCGTCA","TCACTG")
        );

        mockMvc.perform(
                post("/mutant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body))
        ).andExpect(status().isForbidden());
    }

    @Test
    void mutantEndpoint_shouldReturn400ForNonSquareMatrix() throws Exception {
        // 5 filas -> no es NxN
        var body = """
                {
                  "dna": [
                    "ATGCGA",
                    "CAGTGC",
                    "TTATGT",
                    "AGAAGG",
                    "CCCCTA"
                  ]
                }
                """;

        mockMvc.perform(
                        post("/mutant")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/mutant"));
    }

    @Test
    void mutantEndpoint_shouldReturn400ForInvalidCharacter() throws Exception {
        // X es carácter inválido según @ValidDnaSequence
        var body = """
                {
                  "dna": [
                    "ATGCGA",
                    "CAGTGC",
                    "TTXTGT",
                    "AGAAGG",
                    "CCCCTA",
                    "TCACTG"
                  ]
                }
                """;

        mockMvc.perform(
                        post("/mutant")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/mutant"));
    }

    @Test
    void statsEndpoint_shouldReturn200() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count_mutant_dna").exists())
                .andExpect(jsonPath("$.count_human_dna").exists())
                .andExpect(jsonPath("$.ratio").exists());
    }
}
