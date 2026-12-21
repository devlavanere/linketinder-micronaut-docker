package br.com.linketinder.vagas.repository

import br.com.linketinder.vagas.model.Vaga

interface IVagaRepository {
    void inserir(Vaga vaga)
    Vaga buscarPorId(int idVaga)
    List<Vaga> listar()
    List<Vaga> listarPorEmpresa(int idEmpresa)
    boolean atualizar(Vaga vaga)
    boolean deletar(int idVaga)
}
