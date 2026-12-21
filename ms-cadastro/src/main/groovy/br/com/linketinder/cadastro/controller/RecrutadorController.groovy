package br.com.linketinder.cadastro.controller

import br.com.linketinder.cadastro.dto.*
import br.com.linketinder.cadastro.model.Recrutador
import br.com.linketinder.cadastro.service.RecrutadorService
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.*

@Controller("/api/recrutadores")
class RecrutadorController {
    private final RecrutadorService recrutadorService

    RecrutadorController(RecrutadorService recrutadorService) {
        this.recrutadorService = recrutadorService
    }

    @Get
    List<RecrutadorDTO> listarPorEmpresa(@QueryValue Integer idEmpresa) {
        recrutadorService.listarPorEmpresa(idEmpresa)
    }

    @Post
    HttpResponse<CadastroResponseDTO> cadastrar(@Body RecrutadorCadastroDTO dto) {
        Recrutador salvo = recrutadorService.cadastrar(new Recrutador(
                nome: dto.nome, email: dto.email, cpf: dto.cpf, senha: dto.senha,
                dataNascimento: dto.dataNascimento, areaRecrutamento: dto.areaRecrutamento,
                descricao: dto.descricao, idEmpresa: dto.idEmpresa
        ))
        return HttpResponse.created(new CadastroResponseDTO(id: salvo.id, mensagem: "Recrutador cadastrado com sucesso!"))
    }

    @Delete
    HttpResponse<Void> deletarPorQuery(@QueryValue Integer id) {
        recrutadorService.deletar(id)
        return HttpResponse.noContent()
    }

    @Delete("/{id}")
    HttpResponse<Void> deletarPorPath(Integer id) {
        recrutadorService.deletar(id)
        return HttpResponse.noContent()
    }
}
