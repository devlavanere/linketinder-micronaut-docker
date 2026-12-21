package br.com.linketinder.cadastro.repository

import br.com.linketinder.cadastro.model.Recrutador
import jakarta.inject.Singleton
import javax.sql.DataSource
import java.sql.*

@Singleton
class RecrutadorRepository implements IRecrutadorRepository {
    private final DataSource dataSource

    RecrutadorRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    void inserir(Recrutador r) {
        String sql = """
            INSERT INTO recrutadores (nome, email, cpf, senha, data_nascimento, area_recrutamento, descricao, id_empresa)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, r.nome)
                    stmt.setString(2, r.email)
                    stmt.setString(3, r.cpf)
                    stmt.setString(4, r.senha)
                    stmt.setObject(5, r.dataNascimento)
                    stmt.setString(6, r.areaRecrutamento)
                    stmt.setString(7, r.descricao)
                    stmt.setInt(8, r.idEmpresa)
                    stmt.executeUpdate()

                    ResultSet rsKeys = stmt.generatedKeys
                    if (rsKeys.next()) r.id = rsKeys.getInt(1)
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao salvar recrutador: " + e.message, e)
        }
    }

    @Override
    List<Recrutador> listarPorEmpresa(Integer idEmpresa) {
        List<Recrutador> lista = []
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("SELECT * FROM recrutadores WHERE id_empresa = ? ORDER BY id").withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, idEmpresa)
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        lista.add(new Recrutador(
                                id: rs.getInt("id"),
                                nome: rs.getString("nome"),
                                email: rs.getString("email"),
                                cpf: rs.getString("cpf"),
                                senha: rs.getString("senha"),
                                dataNascimento: rs.getDate("data_nascimento")?.toLocalDate(),
                                areaRecrutamento: rs.getString("area_recrutamento"),
                                descricao: rs.getString("descricao"),
                                idEmpresa: rs.getInt("id_empresa")
                        ))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar recrutadores.", e)
        }
    }

    @Override
    boolean deletar(Integer id) {
        boolean deletado = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("DELETE FROM recrutadores WHERE id = ?").withCloseable { PreparedStatement stmt ->
                    stmt.setInt(1, id)
                    deletado = stmt.executeUpdate() > 0
                }
            }
            return deletado
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao deletar recrutador.", e)
        }
    }

    @Override
    boolean emailJaEmUso(String email) {
        String sql = """
            SELECT EXISTS (
                SELECT 1 FROM candidatos WHERE email = ?
                UNION ALL SELECT 1 FROM empresas WHERE email = ?
                UNION ALL SELECT 1 FROM recrutadores WHERE email = ?
            )
        """
        boolean emUso = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, email); stmt.setString(2, email); stmt.setString(3, email)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) emUso = rs.getBoolean(1)
                }
            }
            return emUso
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao verificar unicidade de e-mail.", e)
        }
    }

    @Override
    boolean cpfJaEmUso(String cpf) {
        String sql = """
            SELECT EXISTS (
                SELECT 1 FROM candidatos WHERE cpf = ?
                UNION ALL SELECT 1 FROM recrutadores WHERE cpf = ?
            )
        """
        boolean emUso = false
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, cpf); stmt.setString(2, cpf)
                    ResultSet rs = stmt.executeQuery()
                    if (rs.next()) emUso = rs.getBoolean(1)
                }
            }
            return emUso
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao verificar unicidade de CPF.", e)
        }
    }
}
