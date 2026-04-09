package com.ryandias.notification_service.service;

import com.ryandias.notification_service.exceptions.FalhaEnvioSseException;
import com.ryandias.notification_service.model.Notificacao;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificacaoSseService {

    private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String idConta) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.computeIfAbsent(idConta, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> emitters.get(idConta).remove(emitter));
        emitter.onTimeout(() -> emitters.get(idConta).remove(emitter));


        try {

            emitter.send(SseEmitter.event().name("INIT").data("Conectado com sucesso"));
        } catch (Exception e) {
            emitter.completeWithError(e);
            emitters.get(idConta).remove(emitter);
        }

        return emitter;

    }

    public void enviar(String idConta, Notificacao notificacao) {
        List<SseEmitter> lista = emitters.get(idConta);

        if (lista == null) return;

        for (SseEmitter emitter : lista) {
            try {
                emitter.send(notificacao);
            } catch (Exception e) {
                emitter.completeWithError(e);
                emitters.get(idConta).remove(emitter);
                throw new FalhaEnvioSseException("Falha ao enviar evento SSE para a conta: " + idConta, e);
            }
        }
    }
}
