package com.ryandias.notification_service.exceptions;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ContaSemNotificacaoException.class)
    public ResponseEntity<ErroResponse> handleContaSemNotificacao(ContaSemNotificacaoException ex) {
        ErroResponse erro = new ErroResponse(LocalDateTime.now(), 404, "Not Found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(FalhaEnvioSseException.class)
    public ResponseEntity<ErroResponse> handleFalhaEnvioSse(FalhaEnvioSseException ex) {
        ErroResponse erro = new ErroResponse(LocalDateTime.now(), 500, "Internal Server Error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
    }
}
