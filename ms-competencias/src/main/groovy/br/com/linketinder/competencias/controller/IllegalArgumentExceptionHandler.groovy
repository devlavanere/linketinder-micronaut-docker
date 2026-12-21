package br.com.linketinder.competencias.controller

import br.com.linketinder.competencias.dto.ErroDTO
import io.micronaut.context.annotation.Requires
import io.micronaut.http.*
import io.micronaut.http.annotation.Produces
import io.micronaut.http.server.exceptions.ExceptionHandler
import jakarta.inject.Singleton

@Produces
@Singleton
@Requires(classes = [IllegalArgumentException, ExceptionHandler])
class IllegalArgumentExceptionHandler implements ExceptionHandler<IllegalArgumentException, HttpResponse<ErroDTO>> {
    @Override
    HttpResponse<ErroDTO> handle(HttpRequest request, IllegalArgumentException exception) {
        return HttpResponse.badRequest(new ErroDTO(erro: exception.message ?: "Requisição inválida."))
    }
}
