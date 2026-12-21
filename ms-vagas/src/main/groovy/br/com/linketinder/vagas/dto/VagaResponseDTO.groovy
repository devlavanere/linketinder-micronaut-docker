package br.com.linketinder.vagas.dto

import io.micronaut.serde.annotation.Serdeable

/**
 * Projeção segura de vaga — respeita o Princípio do Anonimato:
 * não expõe nome da empresa, CNPJ nem e-mail antes do match.
 */
@Serdeable
class VagaResponseDTO {
    Integer id
    Integer idEmpresa
    String titulo
    String descricao
    String local
    List<String> competencias = []
}
