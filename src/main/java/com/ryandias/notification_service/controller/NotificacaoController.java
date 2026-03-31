package com.ryandias.notification_service.controller;

import com.ryandias.notification_service.dto.TransacaoDTO;
import com.ryandias.notification_service.model.Notificacao;
import com.ryandias.notification_service.service.NotificacaoService;
import com.ryandias.notification_service.service.NotificacaoSseService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@AllArgsConstructor

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {


    private static final Logger log = LoggerFactory.getLogger(NotificacaoController.class);
    private final NotificacaoService notificacaoService;
    private final NotificacaoSseService notificacaoSseService;


    @PostMapping
    public ResponseEntity<Notificacao>processarNotificacao(@RequestBody TransacaoDTO transacaoDTO){

        Notificacao notificacaoSalva = notificacaoService.processarNotificacao(transacaoDTO);
        log.info("Criando processo de notificação...");
        return ResponseEntity.status(HttpStatus.CREATED).body(notificacaoSalva);
    }

    @GetMapping("/stream/{idConta}")
    public SseEmitter stream(@PathVariable String idConta) {
        return notificacaoSseService.subscribe(idConta);
    }

    @GetMapping("/{idConta}")
    public List<Notificacao> buscarPorConta(@PathVariable String idConta){
        return notificacaoService.buscarPorConta(idConta);
    }
}
