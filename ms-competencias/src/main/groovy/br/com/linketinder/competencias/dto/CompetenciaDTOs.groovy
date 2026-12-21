package br.com.linketinder.competencias.dto

import io.micronaut.serde.annotation.Serdeable

@Serdeable
class CompetenciaDTO {
    Integer id
    String nome
}

@Serdeable
class CompetenciaNivelDTO {
    String nome
    String nivel = "BASICO"
}

@Serdeable
class CandidatoCompetenciaResponseDTO {
    Integer idCompetencia
    String nome
    String nivel
}

@Serdeable
class VincularCompetenciaRequestDTO {
    Integer idCandidato
    String email
    String nome
    String nivel
    List<String> competencias = []
    List<CompetenciaNivelDTO> competenciasComNivel = []
}

@Serdeable
class MensagemResponseDTO {
    Integer id
    String mensagem
}

@Serdeable
class ErroDTO {
    String erro
}
