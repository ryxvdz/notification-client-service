package com.ryandias.notification_service.service;


import com.ryandias.notification_service.dto.TransacaoDTO;
import com.ryandias.notification_service.exceptions.ContaSemNotificacaoException;
import com.ryandias.notification_service.model.Notificacao;
import com.ryandias.notification_service.repository.NotificacaoRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final NotificacaoSseService sseService;


    public Notificacao processarNotificacao(TransacaoDTO transacaoDTO) {
        Notificacao notificacao = new Notificacao();

        notificacao.setIdConta(transacaoDTO.conta().id());
        notificacao.setIdTransacao(transacaoDTO.id());
        notificacao.setValor(transacaoDTO.valor());
        notificacao.setComerciante(transacaoDTO.comerciante());
        notificacao.setTipoTransacao(transacaoDTO.tipoTransacao());
        notificacao.setLocalizacao(transacaoDTO.localizacao());
        notificacao.setDataHota(transacaoDTO.dataHota());

        Notificacao salva = notificacaoRepository.save(notificacao);

        sseService.enviar(transacaoDTO.conta().id(), salva);

        return salva;
    }


    public List<Notificacao> buscarPorConta(String idConta) {
        List<Notificacao> notificacoes = notificacaoRepository.findByIdConta(idConta);

        if (notificacoes == null || notificacoes.isEmpty()) {
            throw new ContaSemNotificacaoException("Nenhuma notificação encontrada para a conta: " + idConta);
        }

        return notificacoes;
    }
}
