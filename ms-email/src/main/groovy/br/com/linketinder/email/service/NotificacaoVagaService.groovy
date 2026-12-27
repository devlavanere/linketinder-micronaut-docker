package br.com.linketinder.email.service

import br.com.linketinder.email.event.NovaVagaEvent
import br.com.linketinder.email.model.DestinatarioCandidato
import br.com.linketinder.email.repository.ICandidatoEmailRepository
import jakarta.inject.Singleton
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Singleton
class NotificacaoVagaService {

    private static final Logger LOG = LoggerFactory.getLogger(NotificacaoVagaService)

    private final ICandidatoEmailRepository candidatoRepository
    private final EmailSender emailSender

    NotificacaoVagaService(ICandidatoEmailRepository candidatoRepository, EmailSender emailSender) {
        this.candidatoRepository = candidatoRepository
        this.emailSender = emailSender
    }

    int notificarCandidatos(NovaVagaEvent evento) {
        if (evento == null || !evento.nome) {
            LOG.warn("Evento de nova vaga inválido ignorado.")
            return 0
        }

        List<DestinatarioCandidato> destinatarios = candidatoRepository.listarDestinatarios()
        if (destinatarios.isEmpty()) {
            LOG.info("Nenhum candidato cadastrado para notificar sobre a vaga '{}'.", evento.nome)
            return 0
        }

        String assunto = "[Linketinder] Nova vaga disponível: ${evento.nome}"
        String competenciasTexto = (evento.competencias && !evento.competencias.isEmpty())
                ? evento.competencias.join(", ")
                : "Não especificadas"

        int enviados = 0
        destinatarios.each { DestinatarioCandidato candidato ->
            String corpo = """\
Olá, ${candidato.nome ?: 'Candidato(a)'}!

Uma nova oportunidade acabou de ser publicada no Linketinder:

- Vaga: ${evento.nome}
- Descrição: ${evento.descricao ?: 'Sem descrição informada'}
- Competências: ${competenciasTexto}
- Local: ${evento.local ?: 'Remoto'}
- Publicada em: ${evento.dataHoraCriacao ?: 'Agora'}

Acesse o Linketinder para conferir e demonstrar interesse!
""".stripIndent()

            try {
                emailSender.enviar(candidato.email, assunto, corpo)
                enviados++
            } catch (Exception e) {
                LOG.error("Erro ao enviar e-mail para {}: {}", candidato.email, e.message, e)
            }
        }
        return enviados
    }
}
