package com.api.agenda.controller;

import com.api.agenda.dto.AmbienteRequest;
import com.api.agenda.dto.AmbienteResponse;
import com.api.agenda.dto.ReservaResponse;
import com.api.agenda.service.AmbienteService;
import com.api.agenda.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ambientes")
@RequiredArgsConstructor
public class AmbienteController {

    private final AmbienteService ambienteService;
    private final ReservaService reservaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AmbienteResponse crear(@Valid @RequestBody AmbienteRequest request) {
        return ambienteService.crear(request);
    }

    @GetMapping
    public List<AmbienteResponse> listar() {
        return ambienteService.listar();
    }

    @GetMapping("/{id}/reservas")
    public List<ReservaResponse> listarReservas(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reservaService.listarPorAmbienteYFecha(id, fecha);
    }
}
