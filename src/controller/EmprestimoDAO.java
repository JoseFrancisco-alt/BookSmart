package controller;

import booksmart.model.Emprestimo;
import booksmart.model.Livro;
import booksmart.model.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    public void inserir(Emprestimo e) {
        String sql = "INSERT INTO emprestimo (id_usuario, id_livro, data_emprestimo, ativo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, e.getUsuario().getId());
            stmt.setInt(2, e.getLivro().getId());
            stmt.setDate(3, Date.valueOf(e.getDataEmprestimo()));
            stmt.setBoolean(4, e.isAtivo());

            stmt.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("Erro ao registrar empréstimo: " + ex.getMessage());
        }
    }

    // =============================
    // BUSCAR POR ID
    // =============================
    public Emprestimo buscarPorId(int id) {

        String sql = """
            SELECT e.*, 
                   u.id AS idUsuario, u.nome, u.cpf, u.telefone,
                   l.id AS idLivro, l.titulo, l.autor, l.ano_publicacao, l.disponivel
            FROM emprestimo e
            JOIN usuario u ON e.id_usuario = u.id
            JOIN livro l ON e.id_livro = l.id
            WHERE e.id = ?
            """;

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                Usuario u = new Usuario(
                    rs.getInt("idUsuario"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("telefone")
                );

                Livro l = new Livro(
                    rs.getInt("idLivro"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getInt("ano_publicacao"),
                    rs.getBoolean("disponivel")
                );

                Emprestimo emp = new Emprestimo(
                    rs.getInt("id"),
                    u,
                    l,
                    rs.getDate("data_emprestimo").toLocalDate()
                );

                emp.setAtivo(rs.getBoolean("ativo"));

                Date dtDev = rs.getDate("data_devolucao");
                if (dtDev != null) {
                    emp.setDataDevolucao(dtDev.toLocalDate());
                }

                return emp;
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar empréstimo: " + e.getMessage());
        }

        return null;
    }

    // =============================
    // ATUALIZAR EMPRÉSTIMO
    // =============================
    public void atualizar(Emprestimo e) {

        String sql = "UPDATE emprestimo SET ativo = ?, data_devolucao = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, e.isAtivo());

            if (e.getDataDevolucao() != null) {
                stmt.setDate(2, Date.valueOf(e.getDataDevolucao()));
            } else {
                stmt.setNull(2, Types.DATE);
            }

            stmt.setInt(3, e.getId());

            stmt.executeUpdate();

            // Atualizar disponibilidade do livro
            String sqlLivro = "UPDATE livro SET disponivel = ? WHERE id = ?";
            PreparedStatement stmt2 = conn.prepareStatement(sqlLivro);
            stmt2.setBoolean(1, e.getLivro().isDisponivel());
            stmt2.setInt(2, e.getLivro().getId());
            stmt2.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("Erro ao atualizar empréstimo: " + ex.getMessage());
        }
    }

    // =============================
    // LISTAR (seu método original)
    // =============================
    public List<Emprestimo> listar() {
        List<Emprestimo> lista = new ArrayList<>();

        String sql = """
            SELECT e.id, e.data_emprestimo, e.data_devolucao, e.ativo,
                   u.id AS idUsuario, u.nome, u.cpf, u.telefone,
                   l.id AS idLivro, l.titulo, l.autor, l.ano_publicacao, l.disponivel
            FROM emprestimo e
            JOIN usuario u ON e.id_usuario = u.id
            JOIN livro l ON e.id_livro = l.id
            """;

        try (Connection conn = ConexaoBD.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Usuario u = new Usuario(
                    rs.getInt("idUsuario"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("telefone")
                );

                Livro l = new Livro(
                    rs.getInt("idLivro"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getInt("ano_publicacao"),
                    rs.getBoolean("disponivel")
                );

                Emprestimo emp = new Emprestimo(
                    rs.getInt("id"),
                    u,
                    l,
                    rs.getDate("data_emprestimo").toLocalDate()
                );

                emp.setAtivo(rs.getBoolean("ativo"));

                Date dtDev = rs.getDate("data_devolucao");
                if (dtDev != null) {
                    emp.setDataDevolucao(dtDev.toLocalDate());
                }

                lista.add(emp);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar empréstimos: " + e.getMessage());
        }

        return lista;
    }
}
