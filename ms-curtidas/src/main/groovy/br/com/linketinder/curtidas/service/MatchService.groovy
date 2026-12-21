package br.com.linketinder.curtidas.service

import br.com.linketinder.curtidas.dto.MatchCandidatoDTO
import br.com.linketinder.curtidas.dto.MatchEmpresaDTO
import br.com.linketinder.curtidas.repository.ICurtidaRepository
import jakarta.inject.Singleton

@Singleton
class MatchService {

    private final ICurtidaRepository repository

    MatchService(ICurtidaRepository repository) {
        this.repository = repository
    }

    boolean candidatoCurteVaga(Integer idCandidato, Integer idVaga) {
        if (!idCandidato || idCandidato <= 0 || !idVaga || idVaga <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a curtida.")
        }
        return repository.curtirVaga(idCandidato, idVaga)
    }

    boolean empresaCurteCandidato(Integer idEmpresa, Integer idCandidato) {
        if (!idEmpresa || idEmpresa <= 0 || !idCandidato || idCandidato <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a avaliação.")
        }
        return repository.curtirCandidato(idEmpresa, idCandidato, null)
    }

    boolean recrutadorCurteCandidato(Integer idRecrutador, Integer idCandidato) {
        if (!idRecrutador || idRecrutador <= 0 || !idCandidato || idCandidato <= 0) {
            throw new IllegalArgumentException("IDs inválidos para realizar a avaliação.")
        }
        Integer idEmpresa = repository.buscarEmpresaPorRecrutador(idRecrutador)
        if (!idEmpresa) {
            throw new IllegalArgumentException("Recrutador não encontrado com ID: " + idRecrutador)
        }
        return repository.curtirCandidato(idEmpresa, idCandidato, idRecrutador)
    }

    List<MatchCandidatoDTO> listarMatchesCandidato(Integer idCandidato) {
        if (!idCandidato || idCandidato <= 0) {
            throw new IllegalArgumentException("ID do candidato inválido para listar matches.")
        }
        return repository.listarMatchesCandidato(idCandidato)
    }

    List<MatchEmpresaDTO> listarMatchesEmpresa(Integer idEmpresa) {
        if (!idEmpresa || idEmpresa <= 0) {
            throw new IllegalArgumentException("ID da empresa inválido para listar matches.")
        }
        return repository.listarMatchesEmpresa(idEmpresa)
    }
}
