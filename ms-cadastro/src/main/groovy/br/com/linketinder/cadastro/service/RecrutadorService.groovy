package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.dto.RecrutadorDTO
import br.com.linketinder.cadastro.model.Recrutador
import br.com.linketinder.cadastro.repository.IRecrutadorRepository
import jakarta.inject.Singleton
import java.time.LocalDate

@Singleton
class RecrutadorService {
    private final IRecrutadorRepository repository

    RecrutadorService(IRecrutadorRepository repository) {
        this.repository = repository
    }

    Recrutador cadastrar(Recrutador r) {
        validarEmail(r.email)
        r.cpf = validarCpf(r.cpf)
        validarDataNascimento(r.dataNascimento)
        if (r.getIdade() < 18) throw new IllegalArgumentException("O recrutador deve ter pelo menos 18 anos para se cadastrar.")
        validarSenha(r.senha)
        if (repository.emailJaEmUso(r.email)) throw new IllegalArgumentException("E-mail já está em uso por outro candidato, empresa ou recrutador.")
        if (repository.cpfJaEmUso(r.cpf)) throw new IllegalArgumentException("CPF já está em uso por outro candidato ou recrutador.")
        repository.inserir(r)
        return r
    }

    List<RecrutadorDTO> listarPorEmpresa(Integer idEmpresa) {
        if (!idEmpresa || idEmpresa <= 0) throw new IllegalArgumentException("ID da empresa inválido.")
        return repository.listarPorEmpresa(idEmpresa).collect { it.toDTO() }
    }

    void deletar(Integer id) {
        if (!id || id <= 0) throw new IllegalArgumentException("ID do recrutador inválido.")
        if (!repository.deletar(id)) throw new IllegalArgumentException("Nenhum recrutador encontrado com o ID informado.")
    }

    private void validarEmail(String email) {
        if (!email || !email.matches('^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$')) {
            throw new IllegalArgumentException("E-mail inválido. Formato esperado: nome@dominio.com")
        }
    }

    private String validarCpf(String cpf) {
        if (!cpf) throw new IllegalArgumentException("CPF não pode ser vazio.")
        String limpo = cpf.replaceAll("[^0-9]", "")
        if (limpo.length() != 11) throw new IllegalArgumentException("CPF inválido. Deve conter exatamente 11 dígitos.")
        if (limpo.matches('(.)\\1{10}')) throw new IllegalArgumentException("CPF inválido. CPFs com todos os dígitos iguais não são aceitos.")
        int[] d = limpo.collect { Character.getNumericValue(it as char) } as int[]
        int s1 = (0..<9).sum { int i -> d[i] * (10 - i) } as int
        int d1 = (s1 % 11 < 2) ? 0 : 11 - (s1 % 11)
        if (d1 != d[9]) throw new IllegalArgumentException("CPF inválido. Dígitos verificadores não conferem.")
        int s2 = (0..<10).sum { int i -> d[i] * (11 - i) } as int
        int d2 = (s2 % 11 < 2) ? 0 : 11 - (s2 % 11)
        if (d2 != d[10]) throw new IllegalArgumentException("CPF inválido. Dígitos verificadores não conferem.")
        return limpo
    }

    private void validarDataNascimento(LocalDate data) {
        if (!data) throw new IllegalArgumentException("Data de nascimento não pode ser nula.")
        if (data.isAfter(LocalDate.now())) throw new IllegalArgumentException("Data de nascimento não pode ser uma data futura.")
    }

    private void validarSenha(String senha) {
        if (!senha || senha.length() < 8) throw new IllegalArgumentException("Senha deve ter pelo menos 8 caracteres.")
        if (!senha.matches(".*[A-Z].*")) throw new IllegalArgumentException("Senha deve conter pelo menos uma letra maiúscula.")
        if (!senha.matches(".*[a-z].*")) throw new IllegalArgumentException("Senha deve conter pelo menos uma letra minúscula.")
        if (!senha.matches(".*[0-9].*")) throw new IllegalArgumentException("Senha deve conter pelo menos um número.")
        if (!senha.matches(".*[^A-Za-z0-9].*")) throw new IllegalArgumentException("Senha deve conter pelo menos um caractere especial.")
    }
}
