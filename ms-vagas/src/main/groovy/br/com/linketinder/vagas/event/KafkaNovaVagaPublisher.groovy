package br.com.linketinder.vagas.event

import io.micronaut.context.annotation.Requires
import jakarta.inject.Singleton
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Singleton
@Requires(property = "kafka.enabled", notEquals = "false")
class KafkaNovaVagaPublisher implements NovaVagaPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(KafkaNovaVagaPublisher)
    private final NovaVagaKafkaClient kafkaClient

    KafkaNovaVagaPublisher(NovaVagaKafkaClient kafkaClient) {
        this.kafkaClient = kafkaClient
    }

    @Override
    void publicar(NovaVagaEvent evento) {
        String chave = String.valueOf(evento.idVaga ?: UUID.randomUUID())
        LOG.info("Publicando nova vaga no Kafka [tópico=novas-vagas, idVaga={}, nome={}]", evento.idVaga, evento.nome)
        kafkaClient.enviarNovaVaga(chave, evento)
    }
}
