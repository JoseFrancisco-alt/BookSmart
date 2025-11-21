package controller;

import booksmart.model.*;
import java.util.List;

public class GerenciadorDados {

    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final LivroDAO livroDAO = new LivroDAO();
    private static final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    public static void adicionarLivro(Livro l) {
        livroDAO.inserir(l);
    }

    public static List<Livro> getLivros() {
        return livroDAO.listar();
    }

    public static Livro buscarLivroPorTitulo(String titulo) {
        return livroDAO.buscarPorTitulo(titulo);
    }

    public static void adicionarUsuario(Usuario u) {
        usuarioDAO.inserir(u);
    }

    public static List<Usuario> getUsuarios() {
        return usuarioDAO.listar();
    }

    public static Usuario buscarUsuarioPorNome(String nome) {
        return usuarioDAO.buscarPorNome(nome);
    }

    public static void registrarEmprestimo(Emprestimo e) {
        emprestimoDAO.inserir(e);
        livroDAO.atualizarDisponibilidade(e.getLivro().getId(), false);
    }

    public static List<Emprestimo> getEmprestimos() {
        return emprestimoDAO.listar();
    }
}
