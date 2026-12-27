package br.com.linketinder.vagas.event

import io.micronaut.configuration.kafka.annotation.KafkaClient
import io.micronaut.configuration.kafka.annotation.KafkaKey
import io.micronaut.configuration.kafka.annotation.Topic

@KafkaClient("ms-vagas-producer")
interface NovaVagaKafkaClient {

    @Topic("novas-vagas")
    void enviarNovaVaga(@KafkaKey String chave, NovaVagaEvent evento)
}
