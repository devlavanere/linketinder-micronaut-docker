package br.com.linketinder.vagas.dto

import io.micronaut.core.annotation.Nullable
import io.micronaut.serde.annotation.Serdeable

@Serdeable
class VagaRequestDTO {
    @Nullable
    Integer idEmpresa
    String titulo
    String descricao
    @Nullable
    String local
    @Nullable
    List<String> competencias
}
