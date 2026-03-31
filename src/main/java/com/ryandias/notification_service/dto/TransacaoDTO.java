package com.ryandias.notification_service.dto;

import com.ryandias.notification_service.enums.StatusDePagamento;
import com.ryandias.notification_service.enums.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransacaoDTO(String id,
                           ContaDTO conta,
                           StatusDePagamento statusDoPagamento,
                           TipoTransacao tipoTransacao,
                           BigDecimal valor,
                           String comerciante,
                           String localizacao,
                           LocalDateTime dataHota) {
}
