package com.ryandias.notification_service.service;

import com.ryandias.notification_service.exceptions.FalhaEnvioSseException;
import com.ryandias.notification_service.model.Notificacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class NotificacaoSseServiceTest {

    private NotificacaoSseService sseService;

    @BeforeEach
    void setUp() {
        sseService = new NotificacaoSseService();
    }

    @Test
    @DisplayName("Deve registrar a conta e retornar um SseEmitter válido")
    void deveRegistrarSseEmitter() {
        String idConta = "conta-123";

        SseEmitter emitter = sseService.subscribe(idConta);

        assertNotNull(emitter, "O emitter não deveria ser nulo após o subscribe");
    }

    @Test
    @DisplayName("Deve enviar notificacao com sucesso sem lançar exceções")
    void deveEnviarNotificacaoComSucesso() {
        String idConta = "conta-456";
        sseService.subscribe(idConta);

        Notificacao notificacao = new Notificacao();


        assertDoesNotThrow(() -> sseService.enviar(idConta, notificacao));
    }

    @Test
    @DisplayName("Deve lançar FalhaEnvioSseException (comportamento da sua versão) em caso de erro")
    void deveLancarSuaExcecaoNoErroDeEnvio() throws Exception {
        String idConta = "conta-erro";
        sseService.subscribe(idConta);


        Field field = NotificacaoSseService.class.getDeclaredField("emitters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, List<SseEmitter>> mapInterno = (Map<String, List<SseEmitter>>) field.get(sseService);

        List<SseEmitter> listaEmitters = mapInterno.get(idConta);
        listaEmitters.clear(); // Limpa o emitter normal


        SseEmitter emitterMock = mock(SseEmitter.class);
        doThrow(new RuntimeException("Simulação de queda de rede")).when(emitterMock).send(any(Notificacao.class));
        listaEmitters.add(emitterMock);


        FalhaEnvioSseException exception = assertThrows(FalhaEnvioSseException.class, () -> {
            sseService.enviar(idConta, new Notificacao());
        });


        assertTrue(exception.getMessage().contains("Falha ao enviar evento SSE para a conta: conta-erro"));
    }
}