package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.dto.CandidatoAnonimoDTO
import br.com.linketinder.cadastro.model.Candidato
import br.com.linketinder.cadastro.repository.ICandidatoRepository
import jakarta.inject.Singleton

@Singleton
class CandidatoService {
    private final ICandidatoRepository repository

    CandidatoService(ICandidatoRepository repository) {
        this.repository = repository
    }

    Candidato cadastrar(Candidato c) {
        if (!c.email || !c.email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido. Deve conter '@'.")
        }
        String cpfLimpo = c.cpf ? c.cpf.replaceAll("[^0-9]", "") : ""
        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("CPF inválido. Deve conter exatamente 11 números.")
        }
        c.cpf = cpfLimpo
        if (!c.senha || c.senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve conter no mínimo 6 caracteres.")
        }
        if (c.getIdade() < 18) {
            throw new IllegalArgumentException("O candidato deve ter pelo menos 18 anos para se cadastrar.")
        }
        repository.inserir(c)
        return c
    }

    List<CandidatoAnonimoDTO> listarAnonimos() {
        return repository.listar().collect { Candidato c ->
            new CandidatoAnonimoDTO(id: c.id, pais: c.pais, descricao: c.descricao, competencias: c.competencias ?: [])
        }
    }

    void deletarPorId(int id) {
        if (id <= 0 || !repository.deletarPorId(id)) {
            throw new IllegalArgumentException("Nenhum candidato encontrado com o ID informado.")
        }
    }

    void deletarPorCpf(String cpf) {
        if (!cpf || !repository.deletarPorCpf(cpf)) {
            throw new IllegalArgumentException("Nenhum candidato encontrado com o CPF informado.")
        }
    }
}
