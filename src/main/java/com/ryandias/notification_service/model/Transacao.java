package com.ryandias.notification_service.model;


import com.ryandias.notification_service.enums.StatusDePagamento;
import com.ryandias.notification_service.enums.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transacao {

    private String id;

    private Conta conta;

    private StatusDePagamento statusDePagamento;

    private TipoTransacao tipoTransacao;

    private BigDecimal valor;

    private String comerciante;

    private String localizacao;

    private LocalDateTime dataHota;
}
