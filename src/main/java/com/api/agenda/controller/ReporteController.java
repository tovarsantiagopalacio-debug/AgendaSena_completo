package com.api.agenda.controller;

import com.api.agenda.dto.AmbienteResponse;
import com.api.agenda.dto.OcupacionResponse;
import com.api.agenda.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/ambientes/disponibles")
    public List<AmbienteResponse> disponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return reporteService.ambientesDisponibles(inicio, fin);
    }

    @GetMapping("/reportes/ocupacion")
    public List<OcupacionResponse> ocupacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reporteService.reporteOcupacion(fecha);
    }
}
