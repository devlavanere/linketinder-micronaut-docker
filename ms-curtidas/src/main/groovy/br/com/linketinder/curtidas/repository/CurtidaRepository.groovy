package br.com.linketinder.curtidas.repository

import br.com.linketinder.curtidas.dto.MatchCandidatoDTO
import br.com.linketinder.curtidas.dto.MatchEmpresaDTO
import jakarta.inject.Singleton

import javax.sql.DataSource
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Types

@Singleton
class CurtidaRepository implements ICurtidaRepository {

    private final DataSource dataSource

    CurtidaRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    boolean curtirVaga(int idCandidato, int idVaga) {
        boolean isMatch = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                boolean autoCommitOriginal = conn.autoCommit
                conn.autoCommit = false
                try {
                    String sqlCurtida = "INSERT INTO curtidas_candidatos (id_candidato, id_vaga) VALUES (?, ?) ON CONFLICT DO NOTHING"
                    conn.prepareStatement(sqlCurtida).withCloseable { PreparedStatement stmt ->
                        stmt.setInt(1, idCandidato)
                        stmt.setInt(2, idVaga)
                        stmt.executeUpdate()
                    }

                    String sqlCheck = """
                        SELECT 1
                        FROM vagas v
                        JOIN curtidas_empresas ce ON ce.id_empresa = v.id_empresa
                        WHERE v.id = ? AND ce.id_candidato = ?
                    """
                    conn.prepareStatement(sqlCheck).withCloseable { PreparedStatement stmt ->
                        stmt.setInt(1, idVaga)
                        stmt.setInt(2, idCandidato)
                        if (stmt.executeQuery().next()) {
                            isMatch = true
                            registrarMatch(conn, idCandidato, idVaga)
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
            return isMatch
        } catch (SQLException e) {
            if ("23503" == e.SQLState) {
                throw new IllegalArgumentException("Candidato ou vaga informada não existe.")
            }
            throw new RuntimeException("Falha ao processar curtida do candidato: " + e.message, e)
        }
    }

    @Override
    boolean curtirCandidato(int idEmpresa, int idCandidato, Integer idRecrutador) {
        boolean isMatch = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                boolean autoCommitOriginal = conn.autoCommit
                conn.autoCommit = false
                try {
                    String sqlCurtida = """
                        INSERT INTO curtidas_empresas (id_empresa, id_candidato, id_recrutador)
                        VALUES (?, ?, ?)
                        ON CONFLICT (id_empresa, id_candidato) DO NOTHING
                    """
                    conn.prepareStatement(sqlCurtida).withCloseable { PreparedStatement stmt ->
                        stmt.setInt(1, idEmpresa)
                        stmt.setInt(2, idCandidato)
                        stmt.setObject(3, idRecrutador, Types.INTEGER)
                        stmt.executeUpdate()
                    }

                    String sqlVagas = """
                        SELECT v.id AS id_vaga
                        FROM vagas v
                        JOIN curtidas_candidatos cc ON cc.id_vaga = v.id
                        WHERE v.id_empresa = ? AND cc.id_candidato = ?
                    """
                    List<Integer> vagasComMatch = []
                    conn.prepareStatement(sqlVagas).withCloseable { PreparedStatement stmt ->
                        stmt.setInt(1, idEmpresa)
                        stmt.setInt(2, idCandidato)
                        ResultSet rs = stmt.executeQuery()
                        while (rs.next()) {
                            vagasComMatch.add(rs.getInt("id_vaga"))
                        }
                    }

                    if (!vagasComMatch.isEmpty()) {
                        isMatch = true
                        vagasComMatch.each { int idVaga ->
                            registrarMatch(conn, idCandidato, idVaga)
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
            return isMatch
        } catch (SQLException e) {
            if ("23503" == e.SQLState) {
                throw new IllegalArgumentException("Empresa, recrutador ou candidato informado não existe.")
            }
            throw new RuntimeException("Falha ao processar curtida da empresa: " + e.message, e)
        }
    }

    @Override
    Integer buscarEmpresaPorRecrutador(int idRecrutador) {
        Integer idEmpresa = null
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("SELECT id_empresa FROM recrutadores WHERE id = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idRecrutador)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) {
                        idEmpresa = rs.getInt("id_empresa")
                    }
                }
            }
            return idEmpresa
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao buscar empresa do recrutador: " + e.message, e)
        }
    }

    @Override
    List<MatchCandidatoDTO> listarMatchesCandidato(int idCandidato) {
        List<MatchCandidatoDTO> lista = []
        String sql = """
            SELECT m.id AS id_match, v.id AS id_vaga, v.nome AS titulo_vaga,
                   e.id AS id_empresa, e.nome AS nome_empresa, e.email AS email_empresa,
                   e.descricao AS descricao_empresa
            FROM matches m
            JOIN vagas v ON m.id_vaga = v.id
            JOIN empresas e ON v.id_empresa = e.id
            WHERE m.id_candidato = ?
            ORDER BY m.id DESC
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idCandidato)
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        lista.add(new MatchCandidatoDTO(
                                idMatch: rs.getInt("id_match"),
                                idVaga: rs.getInt("id_vaga"),
                                tituloVaga: rs.getString("titulo_vaga"),
                                idEmpresa: rs.getInt("id_empresa"),
                                nomeEmpresa: rs.getString("nome_empresa"),
                                emailEmpresa: rs.getString("email_empresa"),
                                descricaoEmpresa: rs.getString("descricao_empresa")
                        ))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar matches do candidato: " + e.message, e)
        }
    }

    @Override
    List<MatchEmpresaDTO> listarMatchesEmpresa(int idEmpresa) {
        List<MatchEmpresaDTO> lista = []
        String sql = """
            SELECT m.id AS id_match, v.id AS id_vaga, v.nome AS titulo_vaga,
                   c.id AS id_candidato, c.nome AS nome_candidato, c.sobrenome AS sobrenome_candidato,
                   c.email AS email_candidato, c.descricao AS descricao_candidato
            FROM matches m
            JOIN vagas v ON m.id_vaga = v.id
            JOIN candidatos c ON m.id_candidato = c.id
            WHERE v.id_empresa = ?
            ORDER BY m.id DESC
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idEmpresa)
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        String nomeCompleto = "${rs.getString('nome_candidato') ?: ''} ${rs.getString('sobrenome_candidato') ?: ''}".trim()
                        lista.add(new MatchEmpresaDTO(
                                idMatch: rs.getInt("id_match"),
                                idVaga: rs.getInt("id_vaga"),
                                tituloVaga: rs.getString("titulo_vaga"),
                                idCandidato: rs.getInt("id_candidato"),
                                nomeCandidato: nomeCompleto,
                                emailCandidato: rs.getString("email_candidato"),
                                descricaoCandidato: rs.getString("descricao_candidato")
                        ))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar matches da empresa: " + e.message, e)
        }
    }

    private void registrarMatch(Connection conn, int idCandidato, int idVaga) throws SQLException {
        String sql = "INSERT INTO matches (id_candidato, id_vaga) VALUES (?, ?) ON CONFLICT (id_candidato, id_vaga) DO NOTHING"
        conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
            stmt.setInt(1, idCandidato)
            stmt.setInt(2, idVaga)
            stmt.executeUpdate()
        }
    }
}
