package br.com.linketinder.cadastro.repository

import br.com.linketinder.cadastro.dto.LoginResponseDTO
import jakarta.inject.Singleton
import javax.sql.DataSource
import java.sql.*

@Singleton
class AuthRepository implements IAuthRepository {
    private final DataSource dataSource

    AuthRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    LoginResponseDTO autenticar(String email, String senha) {
        String sqlCandidato = "SELECT id, nome FROM candidatos WHERE email = ? AND senha = ?"
        String sqlEmpresa = "SELECT id, nome FROM empresas WHERE email = ? AND senha = ?"
        LoginResponseDTO autenticado = null

        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sqlCandidato).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, email)
                    stmt.setString(2, senha)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) {
                        autenticado = new LoginResponseDTO(id: rs.getInt("id"), tipo: "candidato", nome: rs.getString("nome"))
                    }
                }
                if (autenticado == null) {
                    conn.prepareStatement(sqlEmpresa).withCloseable { PreparedStatement stmt ->
                        stmt.setString(1, email)
                        stmt.setString(2, senha)
                        ResultSet rs = stmt.executeQuery()
                        if (rs.next()) {
                            autenticado = new LoginResponseDTO(id: rs.getInt("id"), tipo: "empresa", nome: rs.getString("nome"))
                        }
                    }
                }
            }
            return autenticado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao autenticar usuário.", e)
        }
    }
}
