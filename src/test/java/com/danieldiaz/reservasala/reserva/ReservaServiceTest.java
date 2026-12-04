package com.danieldiaz.reservasala.reserva;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.danieldiaz.reservasala.sala.Sala;
import com.danieldiaz.reservasala.sala.SalaService;

@SpringBootTest 
@Transactional 
public class ReservaServiceTest {
    @Autowired ReservaService reservaService;
    @Autowired SalaService salaService;

    @Test 
    void noPermiteReservasSolapadas() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", "Ana", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)));
        
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> reservaService.crear(new ReservaRequest(sala.getId(), "B", "Luis", LocalDateTime.of(2027, 1, 10, 10, 30), LocalDateTime.of(2027, 1, 10, 11, 30))));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test 
    void permiteReservaJustoDespues() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", "Ana", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)));

        assertDoesNotThrow(() -> reservaService.crear(new ReservaRequest(sala.getId(), "B", "Luis", LocalDateTime.of(2027, 1, 10, 11, 0), LocalDateTime.of(2027, 1, 10, 12, 0))));
    }

    @Test
    void permiteMismoHorarioEnOtraSala() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));
        Sala sala2 = salaService.crear(new Sala("Test 2", 5, null));
        reservaService.crear(new ReservaRequest(sala.getId(), "A", "Ana", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0)));

        assertDoesNotThrow(() -> reservaService.crear(new ReservaRequest(sala2.getId(), "B", "Luis", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 10, 11, 0))));
    }

    @Test
    void rechazaFinAnteriorAInicio() {
        Sala sala = salaService.crear(new Sala("Test", 5, null));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> reservaService.crear(new ReservaRequest(sala.getId(), "A", "Ana", LocalDateTime.of(2027, 1, 10, 11, 0), LocalDateTime.of(2027, 1, 10, 10, 0))));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}