package main;

import booksmart.model.Livro;

/**
 *
 * @author Ávila
 */
public class main {
     public static void main(String[] args) {
        Livro livro = new Livro(1, "O Senhor dos Anéis", "J.R.R. Tolkien", 1954, true);
        
        System.out.println("=== Cadastro de Livro ===");
        System.out.println("Título: " + livro.getTitulo());
        System.out.println("Autor: " + livro.getAutor());
        System.out.println("Ano: " + livro.getAno());
        System.out.println("Disponível: " + (livro.isDisponivel() ? "Sim" : "Não"));
    }
}
