package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.model.Candidato
import br.com.linketinder.cadastro.repository.ICandidatoRepository
import spock.lang.Specification
import java.time.LocalDate

class CandidatoServiceSpec extends Specification {
    def "Deve bloquear cadastro se o candidato for menor de 18 anos"() {
        given:
        def repoMock = Mock(ICandidatoRepository)
        def service = new CandidatoService(repoMock)
        def candidato = new Candidato(email: "michel@teste.com", cpf: "12345678901", senha: "senha123", dataNascimento: LocalDate.now().minusYears(15))

        when:
        service.cadastrar(candidato)

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message == "O candidato deve ter pelo menos 18 anos para se cadastrar."
        0 * repoMock.inserir(_)
    }

    def "Deve listar candidatos respeitando o Princípio do Anonimato"() {
        given:
        def repoMock = Mock(ICandidatoRepository)
        def service = new CandidatoService(repoMock)
        repoMock.listar() >> [new Candidato(id: 1, nome: "Sandubinha", email: "sandubinha@email.com", cpf: "11111111111", pais: "Brasil", descricao: "Dev backend", competencias: ["Java", "Micronaut"])]

        when:
        def lista = service.listarAnonimos()

        then:
        lista.size() == 1
        lista[0].id == 1
        lista[0].competencias == ["Java", "Micronaut"]
        !lista[0].metaClass.hasProperty(lista[0], "nome")
        !lista[0].metaClass.hasProperty(lista[0], "email")
        !lista[0].metaClass.hasProperty(lista[0], "cpf")
    }
}
