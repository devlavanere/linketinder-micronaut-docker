package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.dto.EmpresaAnonimaDTO
import br.com.linketinder.cadastro.model.Empresa
import br.com.linketinder.cadastro.repository.IEmpresaRepository
import jakarta.inject.Singleton

@Singleton
class EmpresaService {
    private final IEmpresaRepository repository

    EmpresaService(IEmpresaRepository repository) {
        this.repository = repository
    }

    Empresa cadastrar(Empresa e) {
        if (!e.email || !e.email.contains("@")) {
            throw new IllegalArgumentException("E-mail corporativo inválido.")
        }
        String cnpjLimpo = e.cnpj ? e.cnpj.replaceAll("[^0-9]", "") : ""
        if (cnpjLimpo.length() != 14) {
            throw new IllegalArgumentException("CNPJ inválido. Deve conter exatamente 14 números.")
        }
        e.cnpj = cnpjLimpo
        if (!e.senha || e.senha.length() < 6) {
            throw new IllegalArgumentException("A senha deve conter no mínimo 6 caracteres.")
        }
        repository.inserir(e)
        return e
    }

    List<EmpresaAnonimaDTO> listarAnonimas() {
        return repository.listar().collect { Empresa emp ->
            new EmpresaAnonimaDTO(id: emp.id, descricao: emp.descricao)
        }
    }

    void deletarPorId(int id) {
        if (id <= 0 || !repository.deletarPorId(id)) {
            throw new IllegalArgumentException("Nenhuma empresa encontrada com o ID informado.")
        }
    }

    void deletarPorCnpj(String cnpj) {
        if (!cnpj || !repository.deletarPorCnpj(cnpj)) {
            throw new IllegalArgumentException("Nenhuma empresa encontrada com o CNPJ informado.")
        }
    }
}
