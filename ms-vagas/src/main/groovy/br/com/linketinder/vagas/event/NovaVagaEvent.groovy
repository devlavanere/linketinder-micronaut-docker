package br.com.linketinder.vagas.event

import io.micronaut.serde.annotation.Serdeable

@Serdeable
class NovaVagaEvent {
    Integer idVaga
    Integer idEmpresa
    String nome
    String descricao
    List<String> competencias
    String local
    String dataHoraCriacao
}
