package com.api.agenda.dto;

import com.api.agenda.entity.Ambiente;
import com.api.agenda.entity.TipoAmbiente;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AmbienteResponse {

    private Long id;
    private String nombre;
    private TipoAmbiente tipo;
    private int capacidad;
    private boolean activo;

    public static AmbienteResponse fromEntity(Ambiente ambiente) {
        return new AmbienteResponse(
                ambiente.getId(),
                ambiente.getNombre(),
                ambiente.getTipo(),
                ambiente.getCapacidad(),
                ambiente.isActivo()
        );
    }
}
