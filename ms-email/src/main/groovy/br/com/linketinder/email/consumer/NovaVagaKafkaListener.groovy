package br.com.linketinder.email.consumer

import br.com.linketinder.email.event.NovaVagaEvent
import br.com.linketinder.email.service.NotificacaoVagaService
import io.micronaut.configuration.kafka.annotation.KafkaListener
import io.micronaut.configuration.kafka.annotation.OffsetReset
import io.micronaut.configuration.kafka.annotation.Topic
import io.micronaut.context.annotation.Requires
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Requires(property = "kafka.enabled", notEquals = "false")
@KafkaListener(groupId = "ms-email-group", offsetReset = OffsetReset.EARLIEST)
class NovaVagaKafkaListener {

    private static final Logger LOG = LoggerFactory.getLogger(NovaVagaKafkaListener)
    private final NotificacaoVagaService notificacaoService

    NovaVagaKafkaListener(NotificacaoVagaService notificacaoService) {
        this.notificacaoService = notificacaoService
    }

    @Topic("novas-vagas")
    void receberNovaVaga(NovaVagaEvent evento) {
        LOG.info("Evento recebido do Kafka [tópico=novas-vagas, vaga={}]. Iniciando envio de e-mails...", evento?.nome)
        int total = notificacaoService.notificarCandidatos(evento)
        LOG.info("Processamento concluído para a vaga '{}': {} e-mail(s) enviado(s).", evento?.nome, total)
    }
}
