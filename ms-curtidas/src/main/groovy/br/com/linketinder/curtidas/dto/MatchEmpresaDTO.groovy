package br.com.linketinder.curtidas.dto

import io.micronaut.serde.annotation.Serdeable

/**
 * Revelação pós-match para a Empresa/Recrutador:
 * expõe apenas nome, e-mail e descrição do Candidato (jamais CPF, senha ou data de nascimento).
 */
@Serdeable
class MatchEmpresaDTO {
    Integer idMatch
    Integer idVaga
    String tituloVaga
    Integer idCandidato
    String nomeCandidato
    String emailCandidato
    String descricaoCandidato
}
