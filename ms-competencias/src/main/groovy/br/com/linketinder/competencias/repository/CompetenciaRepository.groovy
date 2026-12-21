package br.com.linketinder.competencias.repository

import br.com.linketinder.competencias.dto.CandidatoCompetenciaResponseDTO
import br.com.linketinder.competencias.model.Competencia
import jakarta.inject.Singleton
import javax.sql.DataSource
import java.sql.*

interface ICompetenciaRepository {
    List<Competencia> listarTodas()
    Competencia criarOuBuscar(String nome)
    boolean atualizar(int id, String novoNome)
    boolean deletar(int id)
    Integer buscarCandidatoIdPorEmail(String email)
    void vincularAoCandidato(int idCandidato, int idCompetencia, String nivel)
    List<CandidatoCompetenciaResponseDTO> listarDoCandidato(int idCandidato)
}

@Singleton
class CompetenciaRepository implements ICompetenciaRepository {
    private final DataSource dataSource

    CompetenciaRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    List<Competencia> listarTodas() {
        List<Competencia> lista = []
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("SELECT id, nome FROM competencias ORDER BY nome ASC").withCloseable { PreparedStatement stmt ->
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        lista.add(new Competencia(id: rs.getInt("id"), nome: rs.getString("nome")))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar competências.", e)
        }
    }

    @Override
    Competencia criarOuBuscar(String nome) {
        String sqlBusca = "SELECT id, nome FROM competencias WHERE LOWER(nome) = LOWER(?)"
        String sqlInsere = "INSERT INTO competencias (nome) VALUES (?)"
        Competencia encontrada = null
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sqlBusca).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, nome)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) encontrada = new Competencia(id: rs.getInt("id"), nome: rs.getString("nome"))
                }
                if (encontrada == null) {
                    conn.prepareStatement(sqlInsere, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                        stmt.setString(1, nome)
                        stmt.executeUpdate()
                        ResultSet rsKeys = stmt.generatedKeys
                        if (rsKeys.next()) encontrada = new Competencia(id: rsKeys.getInt(1), nome: nome)
                    }
                }
            }
            return encontrada
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao criar/buscar competência: " + e.message, e)
        }
    }

    @Override
    boolean atualizar(int id, String novoNome) {
        boolean atualizado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("UPDATE competencias SET nome = ? WHERE id = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, novoNome)
                    stmt.setInt(2, id)
                    atualizado = stmt.executeUpdate() > 0
                }
            }
            return atualizado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao atualizar competência.", e)
        }
    }

    @Override
    boolean deletar(int id) {
        boolean deletado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("DELETE FROM competencias WHERE id = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, id)
                    deletado = stmt.executeUpdate() > 0
                }
            }
            return deletado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao deletar competência.", e)
        }
    }

    @Override
    Integer buscarCandidatoIdPorEmail(String email) {
        Integer id = null
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("SELECT id FROM candidatos WHERE email = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, email)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) id = rs.getInt("id")
                }
            }
            return id
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao buscar candidato por e-mail.", e)
        }
    }

    @Override
    void vincularAoCandidato(int idCandidato, int idCompetencia, String nivel) {
        String sql = """
            INSERT INTO candidato_competencia (id_candidato, id_competencia, nivel)
            VALUES (?, ?, ?)
            ON CONFLICT (id_candidato, id_competencia) DO UPDATE SET nivel = EXCLUDED.nivel
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idCandidato)
                    stmt.setInt(2, idCompetencia)
                    stmt.setString(3, nivel)
                    stmt.executeUpdate()
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao vincular competência ao candidato: " + e.message, e)
        }
    }

    @Override
    List<CandidatoCompetenciaResponseDTO> listarDoCandidato(int idCandidato) {
        List<CandidatoCompetenciaResponseDTO> lista = []
        String sql = """
            SELECT c.id, c.nome, cc.nivel
            FROM competencias c
            JOIN candidato_competencia cc ON c.id = cc.id_competencia
            WHERE cc.id_candidato = ?
            ORDER BY c.nome ASC
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idCandidato)
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        lista.add(new CandidatoCompetenciaResponseDTO(
                                idCompetencia: rs.getInt("id"),
                                nome: rs.getString("nome"),
                                nivel: rs.getString("nivel")
                        ))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar competências do candidato.", e)
        }
    }
}
