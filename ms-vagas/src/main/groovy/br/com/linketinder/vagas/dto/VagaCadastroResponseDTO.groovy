package br.com.linketinder.vagas.dto

import io.micronaut.serde.annotation.Serdeable

@Serdeable
class VagaCadastroResponseDTO {
    Integer id
    String mensagem
}
