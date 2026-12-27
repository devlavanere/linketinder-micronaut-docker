package br.com.linketinder.email.service

import br.com.linketinder.email.event.NovaVagaEvent
import br.com.linketinder.email.model.DestinatarioCandidato
import br.com.linketinder.email.repository.ICandidatoEmailRepository
import spock.lang.Specification

class NotificacaoVagaServiceSpec extends Specification {

    ICandidatoEmailRepository repository = Mock()
    EmailSender emailSender = Mock()
    NotificacaoVagaService service = new NotificacaoVagaService(repository, emailSender)

    def "deve enviar e-mail com os dados completos da nova vaga para todos os candidatos"() {
        given:
        def evento = new NovaVagaEvent(
                idVaga: 10,
                idEmpresa: 1,
                nome: "Desenvolvedor Docker Pleno",
                descricao: "Orquestrar microsserviços com Kafka",
                competencias: ["Docker", "Kafka", "Micronaut"],
                local: "João Pessoa, PB",
                dataHoraCriacao: "26/12/2026 18:00:00"
        )
        repository.listarDestinatarios() >> [
                new DestinatarioCandidato(nome: "Sandubinha", email: "sandubinha@email.com"),
                new DestinatarioCandidato(nome: "Maria", email: "maria@email.com")
        ]

        when:
        int enviados = service.notificarCandidatos(evento)

        then:
        enviados == 2
        1 * emailSender.enviar("sandubinha@email.com", "[Linketinder] Nova vaga disponível: Desenvolvedor Docker Pleno", {
            it.contains("Desenvolvedor Docker Pleno") &&
                    it.contains("Docker, Kafka, Micronaut") &&
                    it.contains("João Pessoa, PB") &&
                    it.contains("26/12/2026 18:00:00")
        })
        1 * emailSender.enviar("maria@email.com", "[Linketinder] Nova vaga disponível: Desenvolvedor Docker Pleno", _)
    }

    def "nao deve enviar e-mails quando evento for invalido"() {
        when:
        int enviados = service.notificarCandidatos(null)

        then:
        enviados == 0
        0 * repository.listarDestinatarios()
        0 * emailSender.enviar(_, _, _)
    }
}
