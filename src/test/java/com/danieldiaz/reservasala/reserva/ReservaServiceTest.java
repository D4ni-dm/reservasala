package com.danieldiaz.reservasala.reserva;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.sala.Sala;
import com.danieldiaz.reservasala.sala.SalaService;
import com.danieldiaz.reservasala.usuario.Usuario;
import com.danieldiaz.reservasala.usuario.UsuarioRepository;

@SpringBootTest 
@Transactional 
public class ReservaServiceTest {
    @Autowired ReservaService reservaService;
    @Autowired SalaService salaService;
    @Autowired UsuarioRepository usuarioRepo;

    Usuario usuario;

    @BeforeEach
    void preparar() {
        usuario = usuarioRepo.save(new Usuario("test-reservas@test.com", "x", "Test"));
    }

    @Test 
    void noPermiteReservasSolapadas() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)), usuario.getId());
        
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> reservaService.crear(new ReservaRequest(sala.getId(), "B", LocalDateTime.of(2027, 1, 10, 10, 30), LocalDateTime.of(2027, 1, 10, 11, 30)), usuario.getId()));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test 
    void permiteReservaJustoDespues() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)), usuario.getId());

        assertDoesNotThrow(() -> reservaService.crear(new ReservaRequest(sala.getId(), "B", LocalDateTime.of(2027, 1, 10, 11, 0), LocalDateTime.of(2027, 1, 10, 12, 0)), usuario.getId()));
    }

    @Test
    void permiteMismoHorarioEnOtraSala() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        Sala sala2 = salaService.crear(new Sala("Test 2", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)), usuario.getId());

        assertDoesNotThrow(() -> reservaService.crear(new ReservaRequest(sala2.getId(), "B", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)), usuario.getId()));
    }

    @Test
    void rechazaFinAnteriorAInicio() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> reservaService.crear(new ReservaRequest(sala.getId(), "A", LocalDateTime.of(2027, 1, 10, 11, 0), LocalDateTime.of(2027, 1, 10, 10, 0)), usuario.getId()));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void noPermiteCancelarReservaAjena() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        Usuario otro = usuarioRepo.save(new Usuario("test-otro@test.com", "x", "Otro"));
        ReservaResponse reserva = reservaService.crear(new ReservaRequest(sala.getId(), "A", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)), usuario.getId());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> reservaService.borrar(reserva.id(), otro.getId()));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }
}