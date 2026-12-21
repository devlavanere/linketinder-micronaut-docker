package br.com.linketinder.vagas.controller

import br.com.linketinder.vagas.dto.ErroDTO
import io.micronaut.context.annotation.Requires
import io.micronaut.http.HttpRequest
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.Produces
import io.micronaut.http.server.exceptions.ExceptionHandler
import jakarta.inject.Singleton

@Produces
@Singleton
@Requires(classes = [NoSuchElementException, ExceptionHandler])
class NoSuchElementExceptionHandler implements ExceptionHandler<NoSuchElementException, HttpResponse<ErroDTO>> {

    @Override
    HttpResponse<ErroDTO> handle(HttpRequest request, NoSuchElementException exception) {
        return HttpResponse.notFound(new ErroDTO(erro: exception.message ?: "Recurso não encontrado."))
    }
}
