package br.com.linketinder.cadastro.controller

import br.com.linketinder.cadastro.dto.*
import br.com.linketinder.cadastro.service.AuthService
import io.micronaut.http.*
import io.micronaut.http.annotation.*

@Controller("/api/login")
class AuthController {
    private final AuthService authService

    AuthController(AuthService authService) {
        this.authService = authService
    }

    @Post
    HttpResponse<?> login(@Body LoginRequestDTO request) {
        LoginResponseDTO usuario = authService.login(request?.email, request?.senha)
        if (usuario == null) {
            return HttpResponse.status(HttpStatus.UNAUTHORIZED).body(new ErroDTO(erro: "E-mail ou senha inválidos."))
        }
        return HttpResponse.ok(usuario)
    }
}
