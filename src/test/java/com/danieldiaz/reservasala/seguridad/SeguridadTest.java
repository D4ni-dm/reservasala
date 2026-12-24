package com.danieldiaz.reservasala.seguridad;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.danieldiaz.reservasala.reserva.ReservaRequest;
import com.danieldiaz.reservasala.reserva.ReservaResponse;
import com.danieldiaz.reservasala.reserva.ReservaService;
import com.danieldiaz.reservasala.sala.Sala;
import com.danieldiaz.reservasala.sala.SalaService;
import com.danieldiaz.reservasala.usuario.RegistroRequest;
import com.danieldiaz.reservasala.usuario.Usuario;
import com.danieldiaz.reservasala.usuario.UsuarioRepository;
import com.danieldiaz.reservasala.usuario.UsuarioService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SeguridadTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarioRepo;
    @Autowired SalaService salaService;
    @Autowired ReservaService reservaService;
    @Autowired UsuarioService usuarioService;

    @Test
    void listarSalasEsPublico() throws Exception {
        mvc.perform(get("/api/salas")).andExpect(status().isOk());
    }

    @Test
    void crearSalaSinTokenDa401() throws Exception {
        mvc.perform(post("/api/salas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Test Seguridad\", \"capacidad\":5}")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void crearSalaConTokenDa201() throws Exception {
        mvc.perform(post("/api/salas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Test Seguridad\", \"capacidad\":5}")
            .with(jwt().jwt(j -> j.subject("1")))
        ).andExpect(status().isCreated());
    }

    @Test
    void tokenFalsoDa401() throws Exception {
        mvc.perform(post("/api/salas")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Test Seguridad\", \"capacidad\":5}")
            .header("Authorization", "Bearer abc")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void cancelarReservaAjenaDa403() throws Exception {
        Usuario duenio = usuarioRepo.save(new Usuario("test-seg-1@test.com", "x", "Dueño"));
        Usuario otro = usuarioRepo.save(new Usuario("test-seg-2@test.com", "x", "Otro"));

        Sala sala = salaService.crear(new Sala("Test", 5, null));

        ReservaResponse reserva = reservaService.crear(new ReservaRequest(sala.getId(), "Reunión", LocalDateTime.of(2027, 1, 10, 10, 00), LocalDateTime.of(2027, 1, 10, 11, 00)), duenio.getId());

        mvc.perform(delete("/api/reservas/{id}", reserva.id())
            .with(jwt().jwt(j -> j.subject(String.valueOf(otro.getId()))))
        ).andExpect(status().isForbidden());
    }

    @Test
    void loginCorrectoDevuelveToken() throws Exception {
        usuarioService.registrar(new RegistroRequest("test-seg-login@test.com", "secreta123", "Login"));

        mvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"test-seg-login@test.com\",\"password\":\"secreta123\"}")
        ).andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void corsPermiteElOrigenDelFrontend() throws Exception {
        mvc.perform(options("/api/salas")
            .header("Origin", "http://localhost:5173")
            .header("Access-Control-Request-Method", "POST")
        ).andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void corsRechazaOtrosOrigenes() throws Exception {
        mvc.perform(options("/api/salas")
            .header("Origin", "http://web-malvada.com")
            .header("Access-Control-Request-Method", "POST")
        ).andExpect(status().isForbidden());
    }
}
