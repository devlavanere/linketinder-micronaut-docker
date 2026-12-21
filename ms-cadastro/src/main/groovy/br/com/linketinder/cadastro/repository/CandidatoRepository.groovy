package br.com.linketinder.cadastro.repository

import br.com.linketinder.cadastro.model.Candidato
import jakarta.inject.Singleton
import javax.sql.DataSource
import java.sql.*

@Singleton
class CandidatoRepository implements ICandidatoRepository {
    private final DataSource dataSource

    CandidatoRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    void inserir(Candidato c) {
        String sql = """
            INSERT INTO candidatos (nome, sobrenome, data_nascimento, email, cpf, pais, cep, descricao, senha)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, c.nome)
                    stmt.setString(2, c.sobrenome)
                    stmt.setObject(3, c.dataNascimento)
                    stmt.setString(4, c.email)
                    stmt.setString(5, c.cpf)
                    stmt.setString(6, c.pais)
                    stmt.setString(7, c.cep)
                    stmt.setString(8, c.descricao)
                    stmt.setString(9, c.senha)
                    stmt.executeUpdate()

                    ResultSet rsKeys = stmt.generatedKeys
                    if (rsKeys.next()) {
                        c.id = rsKeys.getInt(1)
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao salvar candidato: " + e.message, e)
        }
    }

    @Override
    List<Candidato> listar() {
        List<Candidato> lista = []
        String sql = "SELECT id, nome, sobrenome, data_nascimento, email, cpf, pais, cep, descricao FROM candidatos ORDER BY id"
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        Candidato c = new Candidato(
                                id: rs.getInt("id"),
                                nome: rs.getString("nome"),
                                sobrenome: rs.getString("sobrenome"),
                                dataNascimento: rs.getDate("data_nascimento")?.toLocalDate(),
                                email: rs.getString("email"),
                                cpf: rs.getString("cpf"),
                                pais: rs.getString("pais"),
                                cep: rs.getString("cep"),
                                descricao: rs.getString("descricao")
                        )
                        c.competencias = buscarCompetenciasDoCandidato(conn, c.id)
                        lista.add(c)
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar candidatos.", e)
        }
    }

    private List<String> buscarCompetenciasDoCandidato(Connection conn, int idCandidato) throws SQLException {
        List<String> competencias = []
        String sql = """
            SELECT comp.nome, cc.nivel
            FROM competencias comp
            JOIN candidato_competencia cc ON comp.id = cc.id_competencia
            WHERE cc.id_candidato = ?
            ORDER BY comp.nome
        """
        conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
            stmt.setInt(1, idCandidato)
            ResultSet rs = stmt.executeQuery()
            while (rs.next()) {
                competencias.add(rs.getString("nome"))
            }
        }
        return competencias
    }

    @Override
    boolean deletarPorCpf(String cpf) { executarDelete("DELETE FROM candidatos WHERE cpf = ?", cpf) }

    @Override
    boolean deletarPorId(int id) { executarDelete("DELETE FROM candidatos WHERE id = ?", id) }

    private boolean executarDelete(String sql, Object param) {
        boolean deletado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setObject(1, param)
                    deletado = stmt.executeUpdate() > 0
                }
            }
            return deletado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao deletar candidato.", e)
        }
    }
}
