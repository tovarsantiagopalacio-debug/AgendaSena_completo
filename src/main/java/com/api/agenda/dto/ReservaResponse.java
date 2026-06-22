package com.api.agenda.dto;

import com.api.agenda.entity.EstadoReserva;
import com.api.agenda.entity.Reserva;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservaResponse {

    private Long id;
    private Long ambienteId;
    private String ambienteNombre;
    private Long instructorId;
    private String instructorNombre;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    private int numeroAprendices;
    private EstadoReserva estado;

    public static ReservaResponse fromEntity(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getAmbiente().getId(),
                reserva.getAmbiente().getNombre(),
                reserva.getInstructor().getId(),
                reserva.getInstructor().getNombre(),
                reserva.getFechaHoraInicio(),
                reserva.getFechaHoraFin(),
                reserva.getNumeroAprendices(),
                reserva.getEstado()
        );
    }
}
