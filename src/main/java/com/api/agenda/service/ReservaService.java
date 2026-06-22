package com.api.agenda.service;

import com.api.agenda.dto.ReservaRequest;
import com.api.agenda.dto.ReservaResponse;
import com.api.agenda.entity.Ambiente;
import com.api.agenda.entity.EstadoReserva;
import com.api.agenda.entity.Instructor;
import com.api.agenda.entity.Reserva;
import com.api.agenda.exception.ReglaNegocioException;
import com.api.agenda.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final LocalTime HORA_APERTURA = LocalTime.of(6, 0);
    private static final LocalTime HORA_CIERRE = LocalTime.of(22, 0);
    private static final Duration DURACION_MINIMA = Duration.ofHours(1);
    private static final Duration DURACION_MAXIMA = Duration.ofHours(4);
    private static final int MAX_RESERVAS_POR_DIA = 3;
    private static final Duration ANTELACION_CANCELACION = Duration.ofHours(2);

    private final ReservaRepository reservaRepository;
    private final AmbienteService ambienteService;
    private final InstructorService instructorService;

    @Transactional
    public ReservaResponse crear(ReservaRequest request) {
        Ambiente ambiente = ambienteService.findById(request.getAmbienteId());
        Instructor instructor = instructorService.findById(request.getInstructorId());

        // Regla 4: ambiente inactivo
        if (!ambiente.isActivo()) {
            throw new ReglaNegocioException(
                    "El ambiente '" + ambiente.getNombre() + "' está inactivo",
                    HttpStatus.BAD_REQUEST);
        }

        // Regla 7: no reservar en el pasado
        if (request.getFechaHoraInicio().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException(
                    "No se puede reservar en el pasado",
                    HttpStatus.BAD_REQUEST);
        }

        // Regla 3: horario institucional
        validarHorarioInstitucional(request);

        // Regla 2: capacidad del ambiente
        if (request.getNumeroAprendices() > ambiente.getCapacidad()) {
            throw new ReglaNegocioException(
                    "El ambiente tiene capacidad para " + ambiente.getCapacidad()
                    + " personas, pero la reserva es para " + request.getNumeroAprendices(),
                    HttpStatus.BAD_REQUEST);
        }

        // Regla 1: sin cruces de horario
        long solapamientos = reservaRepository.countSolapamientos(
                ambiente.getId(),
                request.getFechaHoraInicio(),
                request.getFechaHoraFin());
        if (solapamientos > 0) {
            throw new ReglaNegocioException(
                    "El ambiente '" + ambiente.getNombre()
                    + "' ya está reservado en ese horario",
                    HttpStatus.CONFLICT);
        }

        // Regla 5: límite de 3 reservas activas por instructor en el día
        LocalDate dia = request.getFechaHoraInicio().toLocalDate();
        LocalDateTime inicioDia = dia.atStartOfDay();
        LocalDateTime finDia = dia.plusDays(1).atStartOfDay();
        long activasHoy = reservaRepository.countActivasPorInstructorEnDia(
                instructor.getId(), inicioDia, finDia);
        if (activasHoy >= MAX_RESERVAS_POR_DIA) {
            throw new ReglaNegocioException(
                    "El instructor '" + instructor.getNombre()
                    + "' ya tiene " + MAX_RESERVAS_POR_DIA + " reservas activas el día " + dia,
                    HttpStatus.CONFLICT);
        }

        Reserva reserva = new Reserva();
        reserva.setAmbiente(ambiente);
        reserva.setInstructor(instructor);
        reserva.setFechaHoraInicio(request.getFechaHoraInicio());
        reserva.setFechaHoraFin(request.getFechaHoraFin());
        reserva.setNumeroAprendices(request.getNumeroAprendices());
        reserva.setEstado(EstadoReserva.ACTIVA);

        reservaRepository.save(reserva);
        return ReservaResponse.fromEntity(reserva);
    }

    private void validarHorarioInstitucional(ReservaRequest request) {
        LocalTime horaInicio = request.getFechaHoraInicio().toLocalTime();
        LocalTime horaFin = request.getFechaHoraFin().toLocalTime();
        Duration duracion = Duration.between(request.getFechaHoraInicio(), request.getFechaHoraFin());

        if (horaInicio.isBefore(HORA_APERTURA) || horaFin.isAfter(HORA_CIERRE)) {
            throw new ReglaNegocioException(
                    "Las reservas deben estar entre las " + HORA_APERTURA + " y las " + HORA_CIERRE,
                    HttpStatus.BAD_REQUEST);
        }
        if (duracion.isNegative() || duracion.isZero()) {
            throw new ReglaNegocioException(
                    "La hora de fin debe ser posterior a la hora de inicio",
                    HttpStatus.BAD_REQUEST);
        }
        if (duracion.compareTo(DURACION_MINIMA) < 0 || duracion.compareTo(DURACION_MAXIMA) > 0) {
            throw new ReglaNegocioException(
                    "La duración de la reserva debe ser entre 1 y 4 horas",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @Transactional
    public ReservaResponse cancelar(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException(
                        "La reserva con ID " + id + " no existe", HttpStatus.NOT_FOUND));

        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new ReglaNegocioException(
                    "Solo se pueden cancelar reservas activas", HttpStatus.BAD_REQUEST);
        }

        // Regla 6: cancelación con al menos 2 horas de anticipación
        Duration tiempoRestante = Duration.between(LocalDateTime.now(), reserva.getFechaHoraInicio());
        if (tiempoRestante.compareTo(ANTELACION_CANCELACION) < 0) {
            throw new ReglaNegocioException(
                    "Solo se puede cancelar con al menos 2 horas de anticipación",
                    HttpStatus.BAD_REQUEST);
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(reserva);
        return ReservaResponse.fromEntity(reserva);
    }

    public List<ReservaResponse> listarPorAmbienteYFecha(Long ambienteId, LocalDate fecha) {
        ambienteService.findById(ambienteId);
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.plusDays(1).atStartOfDay();

        return reservaRepository.findByAmbienteIdAndEstadoAndFechaHoraInicioBetween(
                ambienteId, EstadoReserva.ACTIVA, inicioDia, finDia)
                .stream()
                .map(ReservaResponse::fromEntity)
                .toList();
    }

    public List<ReservaResponse> listarPorAmbiente(Long ambienteId) {
        return reservaRepository.findAll().stream()
                .filter(r -> r.getAmbiente().getId().equals(ambienteId))
                .map(ReservaResponse::fromEntity)
                .toList();
    }
}
