package br.com.linketinder.cadastro.controller

import br.com.linketinder.cadastro.dto.*
import br.com.linketinder.cadastro.model.Empresa
import br.com.linketinder.cadastro.service.EmpresaService
import io.micronaut.core.annotation.Nullable
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.*

@Controller("/api/empresas")
class EmpresaController {
    private final EmpresaService empresaService

    EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService
    }

    @Get
    List<EmpresaAnonimaDTO> listar() { empresaService.listarAnonimas() }

    @Post
    HttpResponse<CadastroResponseDTO> cadastrar(@Body EmpresaCadastroDTO dto) {
        Empresa salva = empresaService.cadastrar(new Empresa(
                nome: dto.nome, cnpj: dto.cnpj, email: dto.email, senha: dto.senha,
                pais: dto.pais, cep: dto.cep, descricao: dto.descricao
        ))
        return HttpResponse.created(new CadastroResponseDTO(id: salva.id, mensagem: "Empresa cadastrada com sucesso!"))
    }

    @Delete
    HttpResponse<Void> deletarPorQuery(@Nullable @QueryValue Integer id, @Nullable @QueryValue String cnpj) {
        if (id != null) empresaService.deletarPorId(id)
        else if (cnpj != null) empresaService.deletarPorCnpj(cnpj)
        else throw new IllegalArgumentException("Informe 'id' ou 'cnpj' para exclusão.")
        return HttpResponse.noContent()
    }

    @Delete("/{id}")
    HttpResponse<Void> deletarPorPath(int id) {
        empresaService.deletarPorId(id)
        return HttpResponse.noContent()
    }
}
