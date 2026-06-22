package com.api.agenda.controller;

import com.api.agenda.dto.AmbienteRequest;
import com.api.agenda.dto.AmbienteResponse;
import com.api.agenda.service.AmbienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ambientes")
@RequiredArgsConstructor
public class AmbienteController {

    private final AmbienteService ambienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AmbienteResponse crear(@Valid @RequestBody AmbienteRequest request) {
        return ambienteService.crear(request);
    }

    @GetMapping
    public List<AmbienteResponse> listar() {
        return ambienteService.listar();
    }
}
