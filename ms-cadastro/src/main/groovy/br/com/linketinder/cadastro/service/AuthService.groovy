package br.com.linketinder.cadastro.service

import br.com.linketinder.cadastro.dto.LoginResponseDTO
import br.com.linketinder.cadastro.repository.IAuthRepository
import jakarta.inject.Singleton

@Singleton
class AuthService {
    private final IAuthRepository authRepository

    AuthService(IAuthRepository authRepository) {
        this.authRepository = authRepository
    }

    LoginResponseDTO login(String email, String senha) {
        if (!email || email.trim().isEmpty() || !senha || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("E-mail e senha são obrigatórios.")
        }
        return authRepository.autenticar(email.trim(), senha)
    }
}
