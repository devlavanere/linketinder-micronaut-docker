package br.com.linketinder.cadastro.repository

import br.com.linketinder.cadastro.dto.LoginResponseDTO
import br.com.linketinder.cadastro.model.Candidato
import br.com.linketinder.cadastro.model.Empresa
import br.com.linketinder.cadastro.model.Recrutador

interface IAuthRepository {
    LoginResponseDTO autenticar(String email, String senha)
}

interface ICandidatoRepository {
    void inserir(Candidato candidato)
    List<Candidato> listar()
    boolean deletarPorCpf(String cpf)
    boolean deletarPorId(int id)
}

interface IEmpresaRepository {
    void inserir(Empresa empresa)
    List<Empresa> listar()
    boolean deletarPorCnpj(String cnpj)
    boolean deletarPorId(int id)
}

interface IRecrutadorRepository {
    void inserir(Recrutador recrutador)
    List<Recrutador> listarPorEmpresa(Integer idEmpresa)
    boolean deletar(Integer id)
    boolean emailJaEmUso(String email)
    boolean cpfJaEmUso(String cpf)
}
