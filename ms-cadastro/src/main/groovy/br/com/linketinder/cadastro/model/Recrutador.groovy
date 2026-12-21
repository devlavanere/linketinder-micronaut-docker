package br.com.linketinder.cadastro.model

import br.com.linketinder.cadastro.dto.RecrutadorDTO
import java.time.LocalDate
import java.time.Period

class Recrutador {
    Integer id
    String nome
    String email
    String cpf
    String senha
    LocalDate dataNascimento
    String areaRecrutamento
    String descricao
    Integer idEmpresa

    int getIdade() {
        if (!dataNascimento) {
            throw new IllegalArgumentException("Data de nascimento não informada.")
        }
        return Period.between(dataNascimento, LocalDate.now()).years
    }

    RecrutadorDTO toDTO() {
        new RecrutadorDTO(
                id: id,
                nome: nome,
                areaRecrutamento: areaRecrutamento,
                descricao: descricao,
                idEmpresa: idEmpresa
        )
    }
}
