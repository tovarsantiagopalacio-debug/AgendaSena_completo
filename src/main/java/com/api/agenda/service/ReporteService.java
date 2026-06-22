package com.api.agenda.service;

import com.api.agenda.dto.AmbienteResponse;
import com.api.agenda.dto.OcupacionResponse;
import com.api.agenda.entity.Ambiente;
import com.api.agenda.entity.EstadoReserva;
import com.api.agenda.entity.Reserva;
import com.api.agenda.repository.AmbienteRepository;
import com.api.agenda.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final int HORAS_INSTITUCIONALES = 16;
    private static final int MINUTOS_INSTITUCIONALES = HORAS_INSTITUCIONALES * 60;

    private final AmbienteRepository ambienteRepository;
    private final ReservaRepository reservaRepository;

    public List<AmbienteResponse> ambientesDisponibles(LocalDateTime inicio, LocalDateTime fin) {
        List<Reserva> reservasQueSolapan = reservaRepository
                .findReservasActivasQueSolapan(inicio, fin);

        List<Long> idsOcupados = reservasQueSolapan.stream()
                .map(r -> r.getAmbiente().getId())
                .distinct()
                .toList();

        return ambienteRepository.findByActivoTrue().stream()
                .filter(a -> !idsOcupados.contains(a.getId()))
                .map(AmbienteResponse::fromEntity)
                .toList();
    }

    public List<OcupacionResponse> reporteOcupacion(LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.plusDays(1).atStartOfDay();

        List<Reserva> reservasDelDia = reservaRepository
                .findByEstadoAndFechaHoraInicioBetween(EstadoReserva.ACTIVA, inicioDia, finDia);

        List<Ambiente> todos = ambienteRepository.findAll();

        return todos.stream().map(ambiente -> {
            double minutosReservados = reservasDelDia.stream()
                    .filter(r -> r.getAmbiente().getId().equals(ambiente.getId()))
                    .mapToDouble(r -> Duration.between(r.getFechaHoraInicio(), r.getFechaHoraFin()).toMinutes())
                    .sum();

            double horas = minutosReservados / 60.0;
            double porcentaje = (minutosReservados / MINUTOS_INSTITUCIONALES) * 100.0;

            // Redondear a 2 decimales
            horas = Math.round(horas * 100.0) / 100.0;
            porcentaje = Math.round(porcentaje * 100.0) / 100.0;

            return OcupacionResponse.builder()
                    .ambienteId(ambiente.getId())
                    .ambienteNombre(ambiente.getNombre())
                    .horasReservadas(horas)
                    .porcentajeOcupacion(porcentaje)
                    .build();
        }).toList();
    }
}
