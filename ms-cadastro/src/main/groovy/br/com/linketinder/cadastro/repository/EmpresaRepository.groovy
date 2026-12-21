package br.com.linketinder.cadastro.repository

import br.com.linketinder.cadastro.model.Empresa
import jakarta.inject.Singleton
import javax.sql.DataSource
import java.sql.*

@Singleton
class EmpresaRepository implements IEmpresaRepository {
    private final DataSource dataSource

    EmpresaRepository(DataSource dataSource) {
        this.dataSource = dataSource
    }

    @Override
    void inserir(Empresa e) {
        String sql = "INSERT INTO empresas (nome, cnpj, email, senha, pais, cep, descricao) VALUES (?, ?, ?, ?, ?, ?, ?)"
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).withCloseable { PreparedStatement stmt ->
                    stmt.setString(1, e.nome)
                    stmt.setString(2, e.cnpj)
                    stmt.setString(3, e.email)
                    stmt.setString(4, e.senha)
                    stmt.setString(5, e.pais)
                    stmt.setString(6, e.cep)
                    stmt.setString(7, e.descricao)
                    stmt.executeUpdate()

                    ResultSet rsKeys = stmt.generatedKeys
                    if (rsKeys.next()) e.id = rsKeys.getInt(1)
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Falha ao salvar empresa: " + ex.message, ex)
        }
    }

    @Override
    List<Empresa> listar() {
        List<Empresa> lista = []
        try {
            dataSource.connection.withCloseable { Connection conn ->
                conn.prepareStatement("SELECT id, nome, cnpj, email, pais, cep, descricao FROM empresas ORDER BY id").withCloseable { PreparedStatement stmt ->
                    ResultSet rs = stmt.executeQuery()
                    while (rs.next()) {
                        lista.add(new Empresa(
                                id: rs.getInt("id"),
                                nome: rs.getString("nome"),
                                cnpj: rs.getString("cnpj"),
                                email: rs.getString("email"),
                                pais: rs.getString("pais"),
                                cep: rs.getString("cep"),
                                descricao: rs.getString("descricao")
                        ))
                    }
                }
            }
            return lista
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar empresas.", e)
        }
    }

    @Override
    boolean deletarPorCnpj(String cnpj) { executarDelete("DELETE FROM empresas WHERE cnpj = ?", cnpj) }

    @Override
    boolean deletarPorId(int id) { executarDelete("DELETE FROM empresas WHERE id = ?", id) }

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
            throw new RuntimeException("Falha ao deletar empresa.", e)
        }
    }
}
