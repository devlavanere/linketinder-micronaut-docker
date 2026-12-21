package br.com.linketinder.competencias.service

import br.com.linketinder.competencias.dto.*
import br.com.linketinder.competencias.model.Competencia
import br.com.linketinder.competencias.repository.ICompetenciaRepository
import jakarta.inject.Singleton

@Singleton
class CompetenciaService {
    private static final Set<String> NIVEIS_VALIDOS = ['BASICO', 'MEDIO', 'AVANCADO'] as Set
    private final ICompetenciaRepository repository

    CompetenciaService(ICompetenciaRepository repository) {
        this.repository = repository
    }

    List<CompetenciaDTO> listarTodas() {
        repository.listarTodas().collect { new CompetenciaDTO(id: it.id, nome: it.nome) }
    }

    CompetenciaDTO criar(String nome) {
        String limpo = nome?.trim()
        if (!limpo) throw new IllegalArgumentException("O nome da competência é obrigatório.")
        Competencia c = repository.criarOuBuscar(limpo)
        return new CompetenciaDTO(id: c.id, nome: c.nome)
    }

    void atualizar(int id, String novoNome) {
        String limpo = novoNome?.trim()
        if (id <= 0 || !limpo) throw new IllegalArgumentException("ID e novo nome da competência são obrigatórios.")
        if (!repository.atualizar(id, limpo)) throw new IllegalArgumentException("Competência não encontrada.")
    }

    void deletar(int id) {
        if (id <= 0 || !repository.deletar(id)) throw new IllegalArgumentException("Competência não encontrada.")
    }

    void vincularAoCandidato(VincularCompetenciaRequestDTO req) {
        Integer idAlvo = req.idCandidato
        if ((!idAlvo || idAlvo <= 0) && req.email) {
            idAlvo = repository.buscarCandidatoIdPorEmail(req.email.trim())
        }
        if (!idAlvo || idAlvo <= 0) {
            throw new IllegalArgumentException("Candidato não encontrado para vincular competências.")
        }

        List<CompetenciaNivelDTO> itens = []
        if (req.nome?.trim()) {
            itens.add(new CompetenciaNivelDTO(nome: req.nome.trim(), nivel: req.nivel ?: "BASICO"))
        }
        if (req.competenciasComNivel) {
            itens.addAll(req.competenciasComNivel)
        }
        if (req.competencias) {
            req.competencias.each { String nome ->
                if (nome?.trim()) itens.add(new CompetenciaNivelDTO(nome: nome.trim(), nivel: req.nivel ?: "BASICO"))
            }
        }
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos uma competência.")
        }

        itens.each { CompetenciaNivelDTO item ->
            String nomeLimpo = item.nome?.trim()
            if (!nomeLimpo) throw new IllegalArgumentException("Nome da competência não pode ser vazio.")
            String nivelNormalizado = normalizarNivel(item.nivel)
            Competencia comp = repository.criarOuBuscar(nomeLimpo)
            repository.vincularAoCandidato(idAlvo, comp.id, nivelNormalizado)
        }
    }

    List<CandidatoCompetenciaResponseDTO> listarDoCandidato(int idCandidato) {
        if (idCandidato <= 0) throw new IllegalArgumentException("ID do candidato inválido.")
        return repository.listarDoCandidato(idCandidato)
    }

    private String normalizarNivel(String nivel) {
        if (!nivel || nivel.trim().isEmpty()) return "BASICO"
        String n = nivel.trim().toUpperCase()
                .replace("Á", "A").replace("É", "E").replace("Ç", "C")
        if (!NIVEIS_VALIDOS.contains(n)) {
            throw new IllegalArgumentException("Nível inválido '${nivel}'. Valores aceitos: BASICO, MEDIO, AVANCADO.")
        }
        return n
    }
}
