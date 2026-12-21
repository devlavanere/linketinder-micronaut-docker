package br.com.linketinder.cadastro.model

import java.time.LocalDate
import java.time.Period

class Candidato {
    Integer id
    String nome
    String sobrenome
    LocalDate dataNascimento
    String email
    String cpf
    String senha
    String pais
    String cep
    String descricao
    List<String> competencias = []

    int getIdade() {
        if (!dataNascimento) {
            throw new IllegalArgumentException("Data de nascimento não informada.")
        }
        return Period.between(dataNascimento, LocalDate.now()).years
    }
}
