package com.api.agenda.service;

import com.api.agenda.entity.Instructor;
import com.api.agenda.exception.ReglaNegocioException;
import com.api.agenda.repository.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InstructorService {

    private final InstructorRepository instructorRepository;

    public Instructor findById(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException(
                        "El instructor con ID " + id + " no existe", HttpStatus.NOT_FOUND));
    }
}
