package com.api.agenda.repository;

import com.api.agenda.entity.EstadoReserva;
import com.api.agenda.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.ambiente.id = :ambienteId " +
           "AND r.estado = 'ACTIVA' " +
           "AND r.fechaHoraInicio < :fin AND r.fechaHoraFin > :inicio")
    long countSolapamientos(@Param("ambienteId") Long ambienteId,
                            @Param("inicio") LocalDateTime inicio,
                            @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.instructor.id = :instructorId " +
           "AND r.estado = 'ACTIVA' " +
           "AND r.fechaHoraInicio >= :inicioDia AND r.fechaHoraInicio < :finDia")
    long countActivasPorInstructorEnDia(@Param("instructorId") Long instructorId,
                                         @Param("inicioDia") LocalDateTime inicioDia,
                                         @Param("finDia") LocalDateTime finDia);

    List<Reserva> findByAmbienteIdAndEstadoAndFechaHoraInicioBetween(
            Long ambienteId, EstadoReserva estado,
            LocalDateTime inicioDia, LocalDateTime finDia);

    @Query("SELECT r FROM Reserva r JOIN FETCH r.ambiente WHERE r.estado = 'ACTIVA' " +
           "AND r.fechaHoraInicio < :fin AND r.fechaHoraFin > :inicio")
    List<Reserva> findReservasActivasQueSolapan(@Param("inicio") LocalDateTime inicio,
                                                 @Param("fin") LocalDateTime fin);

    List<Reserva> findByEstadoAndFechaHoraInicioBetween(
            EstadoReserva estado, LocalDateTime inicioDia, LocalDateTime finDia);
}
