package br.com.linketinder.vagas.repository

import br.com.linketinder.vagas.model.Vaga
import jakarta.inject.Singleton

import javax.sql.DataSource
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Statement

@Singleton
class VagaRepository implements IVagaRepository {

    private final DataSource dataSource

    VagaRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    void inserir(Vaga v) {
        String sql = "INSERT INTO vagas (nome, descricao, local, id_empresa) VALUES (?, ?, ?, ?)"
        try {
            dataSource.connection.withCloseable { Connection conn ->
                boolean autoCommitOriginal = conn.autoCommit
                conn.autoCommit = false
                try {
                    conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                        stmt.setString(1, v.nome)
                        stmt.setString(2, v.descricao)
                        stmt.setString(3, v.local)
                        stmt.setInt(4, v.idEmpresa)
                        stmt.executeUpdate()

                        ResultSet rsKeys = stmt.generatedKeys
                        if (rsKeys.next()) {
                            v.id = rsKeys.getInt(1)
                            salvarCompetencias(conn, v.id, v.competencias)
                        }
                    }
                    conn.commit()
                } catch (SQLException ex) {
                    conn.rollback()
                    throw ex
                } finally {
                    conn.autoCommit = autoCommitOriginal
                }
            }
        } catch (SQLException e) {
            if ("23503" == e.SQLState) {
                throw new IllegalArgumentException("Empresa informada (id=${v.idEmpresa}) não encontrada.")
            }
            throw new RuntimeException("Falha ao salvar vaga: " + e.message, e)
        }
    }

    @Override
    Vaga buscarPorId(int idVaga) {
        List<Vaga> resultado = buscarVagas(
                "SELECT id, id_empresa, nome, descricao, local FROM vagas WHERE id = ?",
                idVaga
        )
        return resultado.isEmpty() ? null : resultado[0]
    }

    @Override
    List<Vaga> listar() {
        return buscarVagas("SELECT id, id_empresa, nome, descricao, local FROM vagas ORDER BY id", null)
    }

    @Override
    List<Vaga> listarPorEmpresa(int idEmpresa) {
        return buscarVagas(
                "SELECT id, id_empresa, nome, descricao, local FROM vagas WHERE id_empresa = ? ORDER BY id",
                idEmpresa
        )
    }

    @Override
    boolean atualizar(Vaga v) {
        boolean atualizado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                boolean autoCommitOriginal = conn.autoCommit
                conn.autoCommit = false
                try {
                    conn.prepareStatement("UPDATE vagas SET nome = ?, descricao = ?, local = ? WHERE id = ?").withCloseable { PreparedStatement stmt ->
                        stmt.setString(1, v.nome)
                        stmt.setString(2, v.descricao)
                        stmt.setString(3, v.local)
                        stmt.setInt(4, v.id)
                        atualizado = stmt.executeUpdate() > 0
                    }
                    if (atualizado && v.competencias != null) {
                        conn.prepareStatement("DELETE FROM vaga_competencia WHERE id_vaga = ?").withCloseable { PreparedStatement stmt ->
                            stmt.setInt(1, v.id)
                            stmt.executeUpdate()
                        }
                        salvarCompetencias(conn, v.id, v.competencias)
                    }
                    conn.commit()
                } catch (SQLException ex) {
                    conn.rollback()
                    throw ex
                } finally {
                    conn.autoCommit = autoCommitOriginal
                }
            }
            return atualizado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao atualizar vaga: " + e.message, e)
        }
    }

    @Override
    boolean deletar(int idVaga) {
        boolean deletado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("DELETE FROM vagas WHERE id = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idVaga)
                    deletado = stmt.executeUpdate() > 0
                }
            }
            return deletado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao deletar vaga: " + e.message, e)
        }
    }

    private List<Vaga> buscarVagas(String sql, Integer parametro) {
        List<Vaga> lista = []
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    if (parametro != null) {
                        stmt.setInt(1, parametro)
                    }
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        Vaga v = new Vaga(
                                id: rs.getInt("id"),
                                idEmpresa: rs.getInt("id_empresa"),
                                nome: rs.getString("nome"),
                                descricao: rs.getString("descricao"),
                                local: rs.getString("local")
                        )
                        v.competencias = buscarCompetenciasDaVaga(conn, v.id)
                        lista.add(v)
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao consultar vagas: " + e.message, e)
        }
    }

    private List<String> buscarCompetenciasDaVaga(Connection conn, int idVaga) throws SQLException {
        List<String> comps = []
        String sql = """
            SELECT c.nome
            FROM competencias c
            JOIN vaga_competencia vc ON c.id = vc.id_competencia
            WHERE vc.id_vaga = ?
            ORDER BY c.nome ASC
        """
        conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
            stmt.setInt(1, idVaga)
            ResultSet rs = stmt.executeQuery()
            while (rs.next()) {
                comps.add(rs.getString("nome"))
            }
        }
        return comps
    }

    private void salvarCompetencias(Connection conn, int idVaga, List<String> competencias) throws SQLException {
        if (competencias == null || competencias.isEmpty()) return

        String sqlBusca = "SELECT id FROM competencias WHERE LOWER(nome) = LOWER(?)"
        String sqlInsere = "INSERT INTO competencias (nome) VALUES (?)"
        String sqlVinculo = "INSERT INTO vaga_competencia (id_vaga, id_competencia) VALUES (?, ?) ON CONFLICT DO NOTHING"

        competencias.each { String raw ->
            String nomeLimpo = raw?.trim()
            if (!nomeLimpo) return

            int idComp = -1
            conn.prepareStatement(sqlBusca).withCloseable { PreparedStatement stmt ->
                stmt.setString(1, nomeLimpo)
                ResultSet rs = stmt.executeQuery()
                if (rs.next()) idComp = rs.getInt("id")
            }

            if (idComp == -1) {
                conn.prepareStatement(sqlInsere, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, nomeLimpo)
                    stmt.executeUpdate()
                    ResultSet rsKeys = stmt.generatedKeys
                    if (rsKeys.next()) idComp = rsKeys.getInt(1)
                }
            }

            if (idComp != -1) {
                conn.prepareStatement(sqlVinculo).withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idVaga)
                    stmt.setInt(2, idComp)
                    stmt.executeUpdate()
                }
            }
        }
    }
}
