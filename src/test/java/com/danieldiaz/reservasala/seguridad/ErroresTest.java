package com.danieldiaz.reservasala.seguridad;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
public class ErroresTest {
    @Autowired MockMvc mvc;

    @Test
    void urlInexistenteDa404() throws Exception {
        mvc.perform(get("/api/nada")
            .with(jwt().jwt(j -> j.subject("1")))
        ).andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void jsonRotoDa400() throws Exception {
        mvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":")
        ).andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("JSON mal formado"));
    }
}
