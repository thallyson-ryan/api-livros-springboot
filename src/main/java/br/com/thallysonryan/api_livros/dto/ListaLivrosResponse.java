package br.com.thallysonryan.api_livros.dto;

import java.util.List;

import br.com.thallysonryan.api_livros.model.Livro;

// Formato da resposta do GET /livros: { "quantidade": 3, "livros": [...] }
public record ListaLivrosResponse(int quantidade, List<Livro> livros) {

    public static ListaLivrosResponse de(List<Livro> livros) {
        return new ListaLivrosResponse(livros.size(), livros);
    }
}
