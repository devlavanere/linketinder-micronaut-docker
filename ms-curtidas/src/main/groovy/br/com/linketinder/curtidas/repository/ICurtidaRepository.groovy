package br.com.linketinder.curtidas.repository

import br.com.linketinder.curtidas.dto.MatchCandidatoDTO
import br.com.linketinder.curtidas.dto.MatchEmpresaDTO

interface ICurtidaRepository {
    boolean curtirVaga(int idCandidato, int idVaga)
    boolean curtirCandidato(int idEmpresa, int idCandidato, Integer idRecrutador)
    Integer buscarEmpresaPorRecrutador(int idRecrutador)
    List<MatchCandidatoDTO> listarMatchesCandidato(int idCandidato)
    List<MatchEmpresaDTO> listarMatchesEmpresa(int idEmpresa)
}
