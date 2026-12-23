package com.spring.crud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProdutoHttpErrorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginaNegativa_deveRetornar400() throws Exception {
        mockMvc.perform(get("/produto").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parâmetros da requisição inválidos"));
    }

    @Test
    void tamanhoDePaginaAcimaDoLimite_deveRetornar400() throws Exception {
        mockMvc.perform(get("/produto").param("page", "0").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parâmetros da requisição inválidos"));
    }

    @Test
    void actuatorEnvNaoExposto_deveRetornar404() throws Exception {
        mockMvc.perform(get("/actuator/env"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actuatorMetricsNaoExposto_deveRetornar404() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isNotFound());
    }
}
