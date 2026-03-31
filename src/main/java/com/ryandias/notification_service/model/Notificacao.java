package com.ryandias.notification_service.model;

import com.ryandias.notification_service.enums.TipoTransacao;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Document("Notificacao")
public class Notificacao {

    @Id
    private String id;

    private String idConta;

    private String idTransacao;

    private BigDecimal valor;

    private TipoTransacao tipoTransacao;

    private String comerciante;

    private String localizacao;

    private LocalDateTime dataHota;
}
