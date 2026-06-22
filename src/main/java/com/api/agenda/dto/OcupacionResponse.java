package com.api.agenda.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OcupacionResponse {

    private Long ambienteId;
    private String ambienteNombre;
    private double horasReservadas;
    private double porcentajeOcupacion;
}
