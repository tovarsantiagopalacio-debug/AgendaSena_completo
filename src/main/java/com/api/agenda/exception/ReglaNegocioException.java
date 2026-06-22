package com.api.agenda.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ReglaNegocioException extends RuntimeException {

    private final HttpStatus status;

    public ReglaNegocioException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
