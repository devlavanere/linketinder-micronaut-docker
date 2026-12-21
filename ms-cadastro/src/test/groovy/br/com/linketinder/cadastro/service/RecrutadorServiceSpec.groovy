package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.model.Recrutador
import br.com.linketinder.cadastro.repository.IRecrutadorRepository
import io.micronaut.serde.ObjectMapper
import spock.lang.Specification
import java.time.LocalDate

class RecrutadorServiceSpec extends Specification {
    def "Deve cadastrar recrutador com dados válidos"() {
        given:
        def repoMock = Mock(IRecrutadorRepository)
        def service = new RecrutadorService(repoMock)
        def r = new Recrutador(nome: "Ana Silva", email: "ana@empresa.com", cpf: "12345678909", senha: "Senha@123", dataNascimento: LocalDate.now().minusYears(30), areaRecrutamento: "TI", descricao: "Tech", idEmpresa: 1)

        when:
        service.cadastrar(r)

        then:
        1 * repoMock.emailJaEmUso("ana@empresa.com") >> false
        1 * repoMock.cpfJaEmUso("12345678909") >> false
        1 * repoMock.inserir(_)
    }

    def "Deve garantir que RecrutadorDTO não expõe cpf, senha, email ou dataNascimento"() {
        given:
        def r = new Recrutador(id: 1, nome: "Maria", email: "maria@corp.com", cpf: "12345678909", senha: "P@ssw0rd!", dataNascimento: LocalDate.now().minusYears(28), areaRecrutamento: "TI", descricao: "Recruiter", idEmpresa: 1)

        when:
        def dto = r.toDTO()
        String json = ObjectMapper.getDefault().writeValueAsString(dto)

        then:
        json.contains("Maria")
        !json.contains("cpf")
        !json.contains("senha")
        !json.contains("dataNascimento")
        !json.contains("maria@corp.com")
    }
}
