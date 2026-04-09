package com.ryandias.notification_service.service;

import com.ryandias.notification_service.dto.TransacaoDTO;
import com.ryandias.notification_service.enums.TipoTransacao;
import com.ryandias.notification_service.exceptions.ContaSemNotificacaoException;
import com.ryandias.notification_service.model.Notificacao;
import com.ryandias.notification_service.repository.NotificacaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @Mock
    private NotificacaoSseService sseService;

    @InjectMocks
    private NotificacaoService notificacaoService;


    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private TransacaoDTO transacaoDTO;

    @Test
    @DisplayName("Deve processar notificação com sucesso, salvar no banco e enviar via SSE")
    void deveProcessarNotificacaoComSucesso() {

        String idContaMock = "conta-123";
        Notificacao notificacaoSalvaMock = new Notificacao();
        notificacaoSalvaMock.setIdConta(idContaMock);
        notificacaoSalvaMock.setValor(new BigDecimal("150.00"));


        when(transacaoDTO.conta().id()).thenReturn(idContaMock);
        when(transacaoDTO.valor()).thenReturn(new BigDecimal("150.00"));
        when(transacaoDTO.comerciante()).thenReturn("Loja do Ryan");
        when(transacaoDTO.tipoTransacao()).thenReturn(TipoTransacao.valueOf("CREDITO"));
        when(transacaoDTO.localizacao()).thenReturn("São Paulo");
        when(transacaoDTO.dataHota()).thenReturn(LocalDateTime.now());


        when(notificacaoRepository.save(any(Notificacao.class))).thenReturn(notificacaoSalvaMock);


        Notificacao resultado = notificacaoService.processarNotificacao(transacaoDTO);


        assertNotNull(resultado);
        assertEquals(idContaMock, resultado.getIdConta());
        assertEquals(new BigDecimal("150.00"), resultado.getValor());


        verify(notificacaoRepository, times(1)).save(any(Notificacao.class));


        verify(sseService, times(1)).enviar(idContaMock, notificacaoSalvaMock);
    }

    @Test
    @DisplayName("Deve retornar lista de notificações quando a conta tiver registros")
    void deveBuscarPorContaComSucesso() {

        String idConta = "conta-456";
        Notificacao n1 = new Notificacao();
        Notificacao n2 = new Notificacao();
        List<Notificacao> notificacoesMock = List.of(n1, n2);

        when(notificacaoRepository.findByIdConta(idConta)).thenReturn(notificacoesMock);


        List<Notificacao> resultado = notificacaoService.buscarPorConta(idConta);


        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(notificacaoRepository, times(1)).findByIdConta(idConta);
    }

    @Test
    @DisplayName("Deve lançar ContaSemNotificacaoException quando a lista retornada for vazia")
    void deveLancarExcecaoQuandoListaVazia() {

        String idConta = "conta-vazia";
        when(notificacaoRepository.findByIdConta(idConta)).thenReturn(Collections.emptyList());


        ContaSemNotificacaoException exception = assertThrows(ContaSemNotificacaoException.class, () ->
                notificacaoService.buscarPorConta(idConta)
        );

        assertEquals("Nenhuma notificação encontrada para a conta: conta-vazia", exception.getMessage());
        verify(notificacaoRepository, times(1)).findByIdConta(idConta);
    }

    @Test
    @DisplayName("Deve lançar ContaSemNotificacaoException quando o repositório retornar null")
    void deveLancarExcecaoQuandoRetornarNull() {

        String idConta = "conta-nula";
        when(notificacaoRepository.findByIdConta(idConta)).thenReturn(null);


        ContaSemNotificacaoException exception = assertThrows(ContaSemNotificacaoException.class, () ->
                notificacaoService.buscarPorConta(idConta)
        );

        assertEquals("Nenhuma notificação encontrada para a conta: conta-nula", exception.getMessage());
        verify(notificacaoRepository, times(1)).findByIdConta(idConta);
    }
}