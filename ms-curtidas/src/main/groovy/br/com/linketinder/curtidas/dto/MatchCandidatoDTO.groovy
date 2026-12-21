package br.com.linketinder.curtidas.dto

import io.micronaut.serde.annotation.Serdeable

/**
 * Revelação pós-match para o Candidato:
 * expõe apenas dados públicos/contato da Empresa (jamais CNPJ ou dados de Recrutador).
 */
@Serdeable
class MatchCandidatoDTO {
    Integer idMatch
    Integer idVaga
    String tituloVaga
    Integer idEmpresa
    String nomeEmpresa
    String emailEmpresa
    String descricaoEmpresa
}
