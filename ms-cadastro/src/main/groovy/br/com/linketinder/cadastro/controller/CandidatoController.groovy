package br.com.linketinder.cadastro.controller

import br.com.linketinder.cadastro.dto.*
import br.com.linketinder.cadastro.model.Candidato
import br.com.linketinder.cadastro.service.CandidatoService
import io.micronaut.core.annotation.Nullable
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.*

@Controller("/api/candidatos")
class CandidatoController {
    private final CandidatoService candidatoService

    CandidatoController(CandidatoService candidatoService) {
        this.candidatoService = candidatoService
    }

    @Get
    List<CandidatoAnonimoDTO> listar() { candidatoService.listarAnonimos() }

    @Post
    HttpResponse<CadastroResponseDTO> cadastrar(@Body CandidatoCadastroDTO dto) {
        Candidato salvo = candidatoService.cadastrar(new Candidato(
                nome: dto.nome, sobrenome: dto.sobrenome, email: dto.email, cpf: dto.cpf,
                senha: dto.senha, pais: dto.pais, cep: dto.cep, descricao: dto.descricao,
                dataNascimento: dto.dataNascimento, competencias: dto.competencias ?: []
        ))
        return HttpResponse.created(new CadastroResponseDTO(id: salvo.id, mensagem: "Candidato cadastrado com sucesso!"))
    }

    @Delete
    HttpResponse<Void> deletarPorQuery(@Nullable @QueryValue Integer id, @Nullable @QueryValue String cpf) {
        if (id != null) candidatoService.deletarPorId(id)
        else if (cpf != null) candidatoService.deletarPorCpf(cpf)
        else throw new IllegalArgumentException("Informe 'id' ou 'cpf' para exclusão.")
        return HttpResponse.noContent()
    }

    @Delete("/{id}")
    HttpResponse<Void> deletarPorPath(int id) {
        candidatoService.deletarPorId(id)
        return HttpResponse.noContent()
    }
}
