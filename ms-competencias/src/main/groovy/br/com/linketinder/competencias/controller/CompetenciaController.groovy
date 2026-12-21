package br.com.linketinder.competencias.controller

import br.com.linketinder.competencias.dto.*
import br.com.linketinder.competencias.service.CompetenciaService
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.*

@Controller("/api/competencias")
class CompetenciaController {
    private final CompetenciaService service

    CompetenciaController(CompetenciaService service) {
        this.service = service
    }

    @Get
    List<CompetenciaDTO> listar() { service.listarTodas() }

    @Get("/candidato/{idCandidato}")
    List<CandidatoCompetenciaResponseDTO> listarDoCandidato(int idCandidato) {
        service.listarDoCandidato(idCandidato)
    }

    @Post
    HttpResponse<?> criarOuVincular(@Body VincularCompetenciaRequestDTO req) {
        boolean ehVinculo = (req.idCandidato != null || req.email != null || (req.competencias && !req.competencias.isEmpty()) || (req.competenciasComNivel && !req.competenciasComNivel.isEmpty()))
        if (ehVinculo) {
            service.vincularAoCandidato(req)
            return HttpResponse.created(new MensagemResponseDTO(mensagem: "Competências vinculadas ao candidato com sucesso!"))
        }
        CompetenciaDTO criada = service.criar(req.nome)
        return HttpResponse.created(new MensagemResponseDTO(id: criada.id, mensagem: "Competência '${criada.nome}' criada com sucesso!"))
    }

    @Post("/candidato")
    HttpResponse<MensagemResponseDTO> vincularCandidato(@Body VincularCompetenciaRequestDTO req) {
        service.vincularAoCandidato(req)
        return HttpResponse.created(new MensagemResponseDTO(mensagem: "Competências vinculadas ao candidato com sucesso!"))
    }

    @Put("/{id}")
    HttpResponse<MensagemResponseDTO> atualizar(int id, @Body CompetenciaDTO dto) {
        service.atualizar(id, dto.nome)
        return HttpResponse.ok(new MensagemResponseDTO(id: id, mensagem: "Competência atualizada com sucesso!"))
    }

    @Delete("/{id}")
    HttpResponse<Void> deletar(int id) {
        service.deletar(id)
        return HttpResponse.noContent()
    }
}
