package com.danieldiaz.reservasala.seguridad;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.danieldiaz.reservasala.sala.SalaService;

@SpringBootTest
@AutoConfigureMockMvc
public class Error500Test {
    @Autowired MockMvc mvc;
    @MockitoBean SalaService salaService;

    @Test
    void errorInesperadoDa500GenericoSinDetalles() throws Exception {
        when(salaService.listar()).thenThrow(new RuntimeException("detalle-secreto"));
        mvc.perform(get("/api/salas")
        ).andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }
}
