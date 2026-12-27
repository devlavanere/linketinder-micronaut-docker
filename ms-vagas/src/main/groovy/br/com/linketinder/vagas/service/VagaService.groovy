package br.com.linketinder.vagas.service

import br.com.linketinder.vagas.dto.VagaResponseDTO
import br.com.linketinder.vagas.event.NovaVagaEvent
import br.com.linketinder.vagas.event.NovaVagaPublisher
import br.com.linketinder.vagas.model.Vaga
import br.com.linketinder.vagas.repository.IVagaRepository
import io.micronaut.core.annotation.Nullable
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Singleton
class VagaService {

    private static final Logger LOG = LoggerFactory.getLogger(VagaService)
    private final IVagaRepository repository
    private final NovaVagaPublisher eventPublisher

    @Inject
    VagaService(IVagaRepository repository, @Nullable NovaVagaPublisher eventPublisher) {
        this.repository = repository
        this.eventPublisher = eventPublisher
    }

    VagaService(IVagaRepository repository) {
        this(repository, null)
    }

    Vaga cadastrar(Vaga v) {
        if (v == null) {
            throw new IllegalArgumentException("Dados da vaga são obrigatórios.")
        }
        if (!v.idEmpresa || v.idEmpresa <= 0) {
            throw new IllegalArgumentException("ID da empresa é obrigatório e deve ser positivo.")
        }
        validarCamposComuns(v)
        v.nome = v.nome.trim()
        v.descricao = v.descricao.trim()
        v.local = v.local?.trim() ?: "Remoto"
        v.competencias = normalizarCompetencias(v.competencias) ?: []

        repository.inserir(v)
        notificarNovaVaga(v)
        return v
    }

    VagaResponseDTO buscarPorId(int idVaga) {
        if (idVaga <= 0) {
            throw new IllegalArgumentException("ID da vaga inválido.")
        }
        Vaga vaga = repository.buscarPorId(idVaga)
        if (vaga == null) {
            throw new NoSuchElementException("Nenhuma vaga encontrada com o ID ${idVaga}.")
        }
        return toDTO(vaga)
    }

    List<VagaResponseDTO> listar() {
        return repository.listar().collect { toDTO(it) }
    }

    List<VagaResponseDTO> listarPorEmpresa(int idEmpresa) {
        if (idEmpresa <= 0) {
            throw new IllegalArgumentException("ID da empresa inválido.")
        }
        return repository.listarPorEmpresa(idEmpresa).collect { toDTO(it) }
    }

    void atualizar(int id, Vaga v) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID da vaga inválido.")
        }
        if (v == null) {
            throw new IllegalArgumentException("Dados da vaga são obrigatórios.")
        }
        validarCamposComuns(v)
        v.id = id
        v.nome = v.nome.trim()
        v.descricao = v.descricao.trim()
        v.local = v.local?.trim() ?: "Remoto"
        if (v.competencias != null) {
            v.competencias = normalizarCompetencias(v.competencias)
        }

        if (!repository.atualizar(v)) {
            throw new NoSuchElementException("Nenhuma vaga encontrada com o ID ${id}.")
        }
    }

    void deletar(int idVaga) {
        if (idVaga <= 0) {
            throw new IllegalArgumentException("ID da vaga inválido.")
        }
        if (!repository.deletar(idVaga)) {
            throw new NoSuchElementException("Nenhuma vaga encontrada com o ID ${idVaga}.")
        }
    }

    private void notificarNovaVaga(Vaga v) {
        if (eventPublisher == null) {
            return
        }
        try {
            NovaVagaEvent evento = new NovaVagaEvent(
                    idVaga: v.id,
                    idEmpresa: v.idEmpresa,
                    nome: v.nome,
                    descricao: v.descricao,
                    competencias: v.competencias ?: [],
                    local: v.local,
                    dataHoraCriacao: LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
            )
            eventPublisher.publicar(evento)
        } catch (Exception e) {
            LOG.error("Vaga {} salva no banco, mas falhou ao publicar evento no Kafka: {}", v.id, e.message, e)
        }
    }

    private void validarCamposComuns(Vaga v) {
        if (!v.nome || v.nome.trim().length() < 5) {
            throw new IllegalArgumentException("O título da vaga deve ter no mínimo 5 caracteres.")
        }
        if (!v.descricao || v.descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição da vaga é obrigatória.")
        }
    }

    private List<String> normalizarCompetencias(List<String> competencias) {
        if (competencias == null) return null
        return competencias.collect { it?.trim() }.findAll { it }.unique()
    }

    private VagaResponseDTO toDTO(Vaga v) {
        return new VagaResponseDTO(
                id: v.id,
                idEmpresa: v.idEmpresa,
                titulo: v.nome,
                descricao: v.descricao,
                local: v.local,
                competencias: v.competencias ?: []
        )
    }
}
