package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.model.Empresa
import br.com.linketinder.cadastro.repository.IEmpresaRepository
import spock.lang.Specification

class EmpresaServiceSpec extends Specification {
    def "Deve bloquear cadastro com CNPJ incorreto"() {
        given:
        def repoMock = Mock(IEmpresaRepository)
        def service = new EmpresaService(repoMock)
        def empresa = new Empresa(nome: "Pastelsoft", email: "contato@pastelsoft.com", cnpj: "12345", senha: "senha123")

        when:
        service.cadastrar(empresa)

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message == "CNPJ inválido. Deve conter exatamente 14 números."
        0 * repoMock.inserir(_)
    }

    def "Deve listar empresas ocultando dados sensiveis antes do match"() {
        given:
        def repoMock = Mock(IEmpresaRepository)
        def service = new EmpresaService(repoMock)
        repoMock.listar() >> [new Empresa(id: 1, nome: "Pastelsoft", cnpj: "11111111000111", email: "rh@pastelsoft.com", descricao: "ERP")]

        when:
        def lista = service.listarAnonimas()

        then:
        lista.size() == 1
        !lista[0].metaClass.hasProperty(lista[0], "nome")
        !lista[0].metaClass.hasProperty(lista[0], "cnpj")
        !lista[0].metaClass.hasProperty(lista[0], "email")
    }
}
