package br.com.linketinder.curtidas.controller

import br.com.linketinder.curtidas.dto.CurtidaRequestDTO
import br.com.linketinder.curtidas.dto.CurtidaResponseDTO
import br.com.linketinder.curtidas.dto.MatchCandidatoDTO
import br.com.linketinder.curtidas.dto.MatchEmpresaDTO
import br.com.linketinder.curtidas.service.MatchService
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.QueryValue

@Controller("/api")
class CurtidaController {

    private final MatchService matchService

    CurtidaController(MatchService matchService) {
        this.matchService = matchService
    }

    @Post("/curtidas")
    HttpResponse<CurtidaResponseDTO> curtir(@Body CurtidaRequestDTO req) {
        if (req == null || !req.tipo) {
            throw new IllegalArgumentException("Campo 'tipo' deve ser 'candidato' ou 'empresa'.")
        }

        boolean isMatch
        String tipo = req.tipo.trim().toLowerCase()

        if (tipo == "candidato") {
            isMatch = matchService.candidatoCurteVaga(req.idCandidato, req.idVaga)
        } else if (tipo == "empresa") {
            if (req.idRecrutador != null) {
                isMatch = matchService.recrutadorCurteCandidato(req.idRecrutador, req.idCandidato)
            } else {
                isMatch = matchService.empresaCurteCandidato(req.idEmpresa, req.idCandidato)
            }
        } else {
            throw new IllegalArgumentException("Campo 'tipo' deve ser 'candidato' ou 'empresa'.")
        }

        String msg = isMatch
                ? "IT'S A MATCH! Interesse mútuo confirmado."
                : "Curtida registrada com sucesso!"

        return HttpResponse.created(new CurtidaResponseDTO(match: isMatch, mensagem: msg))
    }

    @Get("/matches")
    HttpResponse<?> listarMatches(@QueryValue String tipo, @QueryValue Integer id) {
        String tipoNormalizado = tipo?.trim()?.toLowerCase()
        if (tipoNormalizado == "candidato") {
            return HttpResponse.ok(matchService.listarMatchesCandidato(id))
        }
        if (tipoNormalizado == "empresa") {
            return HttpResponse.ok(matchService.listarMatchesEmpresa(id))
        }
        throw new IllegalArgumentException("Parâmetro 'tipo' deve ser 'candidato' ou 'empresa'.")
    }

    @Get("/matches/candidato/{id}")
    List<MatchCandidatoDTO> listarMatchesCandidato(Integer id) {
        return matchService.listarMatchesCandidato(id)
    }

    @Get("/matches/empresa/{id}")
    List<MatchEmpresaDTO> listarMatchesEmpresa(Integer id) {
        return matchService.listarMatchesEmpresa(id)
    }
}
