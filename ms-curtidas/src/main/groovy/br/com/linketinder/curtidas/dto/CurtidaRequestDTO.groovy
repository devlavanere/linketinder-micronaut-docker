package br.com.linketinder.curtidas.dto

import io.micronaut.core.annotation.Nullable
import io.micronaut.serde.annotation.Serdeable

@Serdeable
class CurtidaRequestDTO {
    String tipo
    @Nullable
    Integer idCandidato
    @Nullable
    Integer idVaga
    @Nullable
    Integer idEmpresa
    @Nullable
    Integer idRecrutador
}
