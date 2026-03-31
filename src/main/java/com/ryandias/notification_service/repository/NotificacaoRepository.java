package com.ryandias.notification_service.repository;

import com.ryandias.notification_service.model.Notificacao;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificacaoRepository extends MongoRepository<Notificacao, String> {

    List<Notificacao> findByIdConta(String idConta);
}
