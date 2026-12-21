package br.com.linketinder.competencias.service

import br.com.linketinder.competencias.dto.VincularCompetenciaRequestDTO
import br.com.linketinder.competencias.model.Competencia
import br.com.linketinder.competencias.repository.ICompetenciaRepository
import spock.lang.Specification

class CompetenciaServiceSpec extends Specification {
    def "Deve criar competência e vincular ao candidato com nível normalizado (Caso 1)"() {
        given:
        def repoMock = Mock(ICompetenciaRepository)
        def service = new CompetenciaService(repoMock)
        def req = new VincularCompetenciaRequestDTO(idCandidato: 1, nome: "Micronaut", nivel: "Médio")

        when:
        service.vincularAoCandidato(req)

        then:
        1 * repoMock.criarOuBuscar("Micronaut") >> new Competencia(id: 7, nome: "Micronaut")
        1 * repoMock.vincularAoCandidato(1, 7, "MEDIO")
    }

    def "Deve rejeitar nível inválido de competência"() {
        given:
        def repoMock = Mock(ICompetenciaRepository)
        def service = new CompetenciaService(repoMock)
        def req = new VincularCompetenciaRequestDTO(idCandidato: 1, nome: "Java", nivel: "NINJA")

        when:
        service.vincularAoCandidato(req)

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message.contains("Nível inválido")
        0 * repoMock.vincularAoCandidato(_, _, _)
    }
}
