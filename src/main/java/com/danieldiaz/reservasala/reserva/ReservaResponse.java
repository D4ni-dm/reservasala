package com.danieldiaz.reservasala.reserva;

import java.time.LocalDateTime;

public record ReservaResponse (
    Long id,
    Long salaId,
    String salaNombre,
    String titulo,
    String responsable,
    LocalDateTime inicio,
    LocalDateTime fin
) {
    static ReservaResponse desde(Reserva reserva) {
        return new ReservaResponse(
            reserva.getId(), 
            reserva.getSala().getId(), 
            reserva.getSala().getNombre(), 
            reserva.getTitulo(), 
            reserva.getUsuario().getNombre(),
            reserva.getInicio(), 
            reserva.getFin()
        );
    }
}
