package com.ryandias.notification_service.exceptions;

public class FalhaEnvioSseException extends RuntimeException {
    public FalhaEnvioSseException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
