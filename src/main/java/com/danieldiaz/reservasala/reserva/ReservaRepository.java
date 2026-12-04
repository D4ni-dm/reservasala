package com.danieldiaz.reservasala.reserva;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    boolean existsBySalaIdAndInicioLessThanAndFinGreaterThan(Long salaId, LocalDateTime fin, LocalDateTime inicio);

    boolean existsBySalaId(Long salaId);
}