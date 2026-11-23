package br.com.boardverse.boardverse_backend.exception;

import java.util.List;

import lombok.Getter;

@Getter
public class ConflictException extends RuntimeException {

    private final List<String> alertas;

    public ConflictException(String message) {
        this(message, List.of());
    }

    public ConflictException(String message, List<String> alertas) {
        super(message);
        this.alertas = alertas;
    }
}
