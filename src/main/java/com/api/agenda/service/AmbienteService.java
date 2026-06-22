package com.api.agenda.service;

import com.api.agenda.dto.AmbienteRequest;
import com.api.agenda.dto.AmbienteResponse;
import com.api.agenda.entity.Ambiente;
import com.api.agenda.exception.ReglaNegocioException;
import com.api.agenda.repository.AmbienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AmbienteService {

    private final AmbienteRepository ambienteRepository;

    public AmbienteResponse crear(AmbienteRequest request) {
        Ambiente ambiente = new Ambiente();
        ambiente.setNombre(request.getNombre());
        ambiente.setTipo(request.getTipo());
        ambiente.setCapacidad(request.getCapacidad());
        ambiente.setActivo(request.getActivo() != null ? request.getActivo() : true);
        ambienteRepository.save(ambiente);
        return AmbienteResponse.fromEntity(ambiente);
    }

    public List<AmbienteResponse> listar() {
        return ambienteRepository.findAll().stream()
                .map(AmbienteResponse::fromEntity)
                .toList();
    }

    public Ambiente findById(Long id) {
        return ambienteRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException(
                        "El ambiente con ID " + id + " no existe", HttpStatus.NOT_FOUND));
    }
}
