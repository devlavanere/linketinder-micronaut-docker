package br.com.linketinder.vagas.controller

import br.com.linketinder.vagas.dto.VagaCadastroResponseDTO
import br.com.linketinder.vagas.dto.VagaRequestDTO
import br.com.linketinder.vagas.dto.VagaResponseDTO
import br.com.linketinder.vagas.model.Vaga
import br.com.linketinder.vagas.service.VagaService
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Delete
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.Put
import io.micronaut.http.annotation.QueryValue

@Controller("/api/vagas")
class VagaController {

    private final VagaService service

    VagaController(VagaService service) {
        this.service = service
    }

    @Get
    List<VagaResponseDTO> listar() {
        return service.listar()
    }

    @Get("/{id}")
    VagaResponseDTO buscarPorId(int id) {
        return service.buscarPorId(id)
    }

    @Get("/empresa/{idEmpresa}")
    List<VagaResponseDTO> listarPorEmpresa(int idEmpresa) {
        return service.listarPorEmpresa(idEmpresa)
    }

    @Post
    HttpResponse<VagaCadastroResponseDTO> cadastrar(@Body VagaRequestDTO dto) {
        Vaga salva = service.cadastrar(new Vaga(
                idEmpresa: dto.idEmpresa,
                nome: dto.titulo,
                descricao: dto.descricao,
                local: dto.local,
                competencias: dto.competencias ?: []
        ))
        return HttpResponse.created(new VagaCadastroResponseDTO(
                id: salva.id,
                mensagem: "Vaga cadastrada com sucesso!"
        ))
    }

    @Put("/{id}")
    HttpResponse<VagaCadastroResponseDTO> atualizar(int id, @Body VagaRequestDTO dto) {
        service.atualizar(id, new Vaga(
                nome: dto.titulo,
                descricao: dto.descricao,
                local: dto.local,
                competencias: dto.competencias
        ))
        return HttpResponse.ok(new VagaCadastroResponseDTO(
                id: id,
                mensagem: "Vaga atualizada com sucesso!"
        ))
    }

    @Delete
    HttpResponse<Void> deletarPorQuery(@QueryValue int id) {
        service.deletar(id)
        return HttpResponse.noContent()
    }

    @Delete("/{id}")
    HttpResponse<Void> deletarPorPath(int id) {
        service.deletar(id)
        return HttpResponse.noContent()
    }
}
