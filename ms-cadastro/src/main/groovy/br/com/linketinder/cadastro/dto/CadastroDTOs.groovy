package br.com.linketinder.cadastro.dto

import io.micronaut.serde.annotation.Serdeable
import java.time.LocalDate

@Serdeable
class LoginRequestDTO {
    String email
    String senha
}

@Serdeable
class LoginResponseDTO {
    Integer id
    String tipo
    String nome
}

@Serdeable
class CandidatoCadastroDTO {
    String nome
    String sobrenome
    String email
    String cpf
    String senha
    String pais
    String cep
    String descricao
    LocalDate dataNascimento
    List<String> competencias = []
}

@Serdeable
class CandidatoAnonimoDTO {
    Integer id
    String pais
    String descricao
    List<String> competencias = []
}

@Serdeable
class EmpresaCadastroDTO {
    String nome
    String cnpj
    String email
    String senha
    String pais
    String cep
    String descricao
}

@Serdeable
class EmpresaAnonimaDTO {
    Integer id
    String descricao
}

@Serdeable
class RecrutadorCadastroDTO {
    String nome
    String email
    String cpf
    String senha
    LocalDate dataNascimento
    String areaRecrutamento
    String descricao
    Integer idEmpresa
}

@Serdeable
class RecrutadorDTO {
    Integer id
    String nome
    String areaRecrutamento
    String descricao
    Integer idEmpresa
}

@Serdeable
class CadastroResponseDTO {
    Integer id
    String mensagem
}

@Serdeable
class ErroDTO {
    String erro
}
