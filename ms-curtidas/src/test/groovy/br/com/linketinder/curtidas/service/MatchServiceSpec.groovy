package br.com.linketinder.curtidas.service

import br.com.linketinder.curtidas.dto.MatchCandidatoDTO
import br.com.linketinder.curtidas.dto.MatchEmpresaDTO
import br.com.linketinder.curtidas.repository.ICurtidaRepository
import spock.lang.Specification

class MatchServiceSpec extends Specification {

    def "Deve bloquear curtida de candidato com IDs invalidos"() {
        given:
        def repoMock = Mock(ICurtidaRepository)
        def service = new MatchService(repoMock)

        when:
        service.candidatoCurteVaga(0, -5)

        then:
        def erro = thrown(IllegalArgumentException)
        erro.message == "IDs inválidos para realizar a curtida."
        0 * repoMock.curtirVaga(_, _)
    }

    def "Deve registrar curtida do candidato e confirmar match quando houver reciprocidade"() {
        given:
        def repoMock = Mock(ICurtidaRepository)
        def service = new MatchService(repoMock)

        when:
        boolean match = service.candidatoCurteVaga(1, 3)

        then:
        1 * repoMock.curtirVaga(1, 3) >> true
        match == true
    }

    def "Deve permitir curtida da empresa master com idRecrutador nulo"() {
        given:
        def repoMock = Mock(ICurtidaRepository)
        def service = new MatchService(repoMock)

        when:
        boolean match = service.empresaCurteCandidato(1, 2)

        then:
        1 * repoMock.curtirCandidato(1, 2, null) >> true
        match == true
    }

    def "Deve permitir curtida de recrutador resolvendo idEmpresa automaticamente"() {
        given:
        def repoMock = Mock(ICurtidaRepository)
        def service = new MatchService(repoMock)

        when:
        boolean match = service.recrutadorCurteCandidato(7, 5)

        then:
        1 * repoMock.buscarEmpresaPorRecrutador(7) >> 3
        1 * repoMock.curtirCandidato(3, 5, 7) >> true
        match == true
    }

    def "Deve bloquear curtida quando recrutador nao existe"() {
        given:
        def repoMock = Mock(ICurtidaRepository)
        def service = new MatchService(repoMock)
        repoMock.buscarEmpresaPorRecrutador(99) >> null

        when:
        service.recrutadorCurteCandidato(99, 5)

        then:
        thrown(IllegalArgumentException)
        0 * repoMock.curtirCandidato(_, _, _)
    }

    def "Deve garantir que DTOs de match nao expoem dados sensiveis (CPF, CNPJ, senha ou recrutador)"() {
        given:
        def camposCandidato = MatchCandidatoDTO.declaredFields*.name
        def camposEmpresa = MatchEmpresaDTO.declaredFields*.name

        expect:
        !camposCandidato.contains("cnpj")
        !camposCandidato.contains("nomeRecrutador")
        !camposCandidato.contains("cpf")
        !camposEmpresa.contains("cpf")
        !camposEmpresa.contains("senha")
        !camposEmpresa.contains("dataNascimento")
    }
}
