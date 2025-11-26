package com.manucha.mutantdetector2025.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manucha.mutantdetector2025.dto.DnaRequest;
import com.manucha.mutantdetector2025.exception.DnaHashCalculationException;
import com.manucha.mutantdetector2025.service.MutantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MutantController.class)
@AutoConfigureMockMvc
class MutantControllerErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MutantService mutantService;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void mutantEndpoint_shouldReturn500WhenHashCalculationFails() throws Exception {
        // Configuramos el mock para que siempre tire la excepción de hash
        when(mutantService.processAndSave(any(String[].class)))
                .thenThrow(new DnaHashCalculationException("Error calculando hash SHA-256 del ADN", null));

        var body = new DnaRequest(
                List.of("ATGCGA","CAGTGC","TTATGT","AGAAGG","CCCCTA","TCACTG")
        );

        mockMvc.perform(
                        post("/mutant")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(body))
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Error calculando hash SHA-256 del ADN"))
                .andExpect(jsonPath("$.path").value("/mutant"));
    }
}
