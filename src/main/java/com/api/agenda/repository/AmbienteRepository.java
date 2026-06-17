package com.api.agenda.repository;

import com.api.agenda.entity.Ambiente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AmbienteRepository extends JpaRepository<Ambiente, Long> {

    List<Ambiente> findByActivoTrue();
}
