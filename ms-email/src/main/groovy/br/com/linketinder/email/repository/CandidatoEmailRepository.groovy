package br.com.linketinder.email.repository

import br.com.linketinder.email.model.DestinatarioCandidato
import jakarta.inject.Singleton

import javax.sql.DataSource
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet

@Singleton
class CandidatoEmailRepository implements ICandidatoEmailRepository {

    private final DataSource dataSource

    CandidatoEmailRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    List<DestinatarioCandidato> listarDestinatarios() {
        List<DestinatarioCandidato> destinatarios = []
        String sql = "SELECT nome, email FROM candidatos WHERE email IS NOT NULL AND TRIM(email) <> '' ORDER BY id"

        try (Connection conn = dataSource.connection
             PreparedStatement ps = conn.prepareStatement(sql)
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                destinatarios << new DestinatarioCandidato(
                        nome: rs.getString("nome"),
                        email: rs.getString("email")
                )
            }
        }
        return destinatarios
    }
}
