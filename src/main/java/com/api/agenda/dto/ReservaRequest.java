package com.api.agenda.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservaRequest {

    @NotNull(message = "El ID del ambiente es obligatorio")
    private Long ambienteId;

    @NotNull(message = "El ID del instructor es obligatorio")
    private Long instructorId;

    @NotNull(message = "La fecha y hora de inicio es obligatoria")
    private LocalDateTime fechaHoraInicio;

    @NotNull(message = "La fecha y hora de fin es obligatoria")
    private LocalDateTime fechaHoraFin;

    @Min(value = 1, message = "El número de aprendices debe ser al menos 1")
    private int numeroAprendices;
}
