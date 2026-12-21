package br.com.linketinder.vagas.service

import br.com.linketinder.vagas.model.Vaga
import br.com.linketinder.vagas.repository.IVagaRepository
import spock.lang.Specification

class VagaServiceSpec extends Specification {

    def "Deve bloquear cadastro se o titulo da vaga for muito curto"() {
        given:
        def repoMock = Mock(IVagaRepository)
        def service = new VagaService(repoMock)
        def vaga = new Vaga(idEmpresa: 1, nome: "Dev", descricao: "Vaga backend", local: "Remoto")

        when:
        service.cadastrar(vaga)

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message == "O título da vaga deve ter no mínimo 5 caracteres."
        0 * repoMock.inserir(_)
    }

    def "Deve bloquear cadastro se o idEmpresa for invalido"() {
        given:
        def repoMock = Mock(IVagaRepository)
        def service = new VagaService(repoMock)
        def vaga = new Vaga(idEmpresa: 0, nome: "Desenvolvedor Backend", descricao: "Micronaut", local: "Remoto")

        when:
        service.cadastrar(vaga)

        then:
        thrown(IllegalArgumentException)
        0 * repoMock.inserir(_)
    }

    def "Deve salvar vaga normalizando local padrao e competencias duplicadas"() {
        given:
        def repoMock = Mock(IVagaRepository)
        def service = new VagaService(repoMock)
        def vaga = new Vaga(
                idEmpresa: 1,
                nome: "  Desenvolvedor Backend Pleno  ",
                descricao: "  Micronaut e Groovy  ",
                local: "",
                competencias: [" Java ", "Java", "Groovy", " "]
        )

        when:
        def salva = service.cadastrar(vaga)

        then:
        1 * repoMock.inserir(vaga)
        salva.nome == "Desenvolvedor Backend Pleno"
        salva.local == "Remoto"
        salva.competencias == ["Java", "Groovy"]
    }

    def "Deve lancar NoSuchElementException ao buscar vaga inexistente"() {
        given:
        def repoMock = Mock(IVagaRepository)
        def service = new VagaService(repoMock)
        repoMock.buscarPorId(999) >> null

        when:
        service.buscarPorId(999)

        then:
        thrown(NoSuchElementException)
    }

    def "Deve garantir que VagaResponseDTO respeita o Principio do Anonimato"() {
        given:
        def repoMock = Mock(IVagaRepository)
        def service = new VagaService(repoMock)
        repoMock.listar() >> [
                new Vaga(id: 1, idEmpresa: 2, nome: "Engenheiro Micronaut", descricao: "API REST", local: "Remoto", competencias: ["Groovy", "Micronaut"])
        ]

        when:
        def lista = service.listar()
        def campos = lista[0].class.declaredFields*.name

        then:
        lista.size() == 1
        lista[0].titulo == "Engenheiro Micronaut"
        !campos.contains("nomeEmpresa")
        !campos.contains("cnpj")
        !campos.contains("emailEmpresa")
    }
}
