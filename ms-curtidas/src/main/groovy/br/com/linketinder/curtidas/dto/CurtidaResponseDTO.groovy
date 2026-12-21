package br.com.linketinder.curtidas.dto

import io.micronaut.serde.annotation.Serdeable

@Serdeable
class CurtidaResponseDTO {
    boolean match
    String mensagem
}
