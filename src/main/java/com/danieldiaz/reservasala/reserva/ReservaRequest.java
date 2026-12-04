package com.danieldiaz.reservasala.reserva;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservaRequest (
    @NotNull Long salaId, 
    @NotBlank String titulo, 
    @NotBlank String responsable, 
    @NotNull LocalDateTime inicio, 
    @NotNull LocalDateTime fin
) {}
