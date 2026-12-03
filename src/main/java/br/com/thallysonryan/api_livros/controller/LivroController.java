package br.com.thallysonryan.api_livros.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.thallysonryan.api_livros.dto.ListaLivrosResponse;
import br.com.thallysonryan.api_livros.dto.LivroRequest;
import br.com.thallysonryan.api_livros.exception.LivroNaoEncontradoException;
import br.com.thallysonryan.api_livros.model.Livro;
import br.com.thallysonryan.api_livros.repository.LivroRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    // GET /livros -> 200 com a quantidade e a lista de livros
    @GetMapping
    public ListaLivrosResponse listar() {
        List<Livro> livros = repository.findAll();
        return ListaLivrosResponse.de(livros);
    }

    // POST /livros -> 201 com o livro criado, ou 400 se os dados forem inválidos
    @PostMapping
    public ResponseEntity<Livro> cadastrar(@Valid @RequestBody LivroRequest dados) {
        Livro livro = new Livro(dados.titulo(), dados.autor(), dados.ano(), dados.genero());
        Livro salvo = repository.save(livro);
        return ResponseEntity.created(URI.create("/livros/" + salvo.getId())).body(salvo);
    }

    // PUT /livros/{id} -> 200 com o livro atualizado, 404 se não existir, 400 se os dados forem inválidos
    @PutMapping("/{id}")
    public Livro atualizar(@PathVariable Long id, @Valid @RequestBody LivroRequest dados) {
        Livro livro = repository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));

        livro.setTitulo(dados.titulo());
        livro.setAutor(dados.autor());
        livro.setAno(dados.ano());
        livro.setGenero(dados.genero());

        return repository.save(livro);
    }

    // DELETE /livros/{id} -> 200 com uma confirmação, ou 404 se não existir
    @DeleteMapping("/{id}")
    public Map<String, String> excluir(@PathVariable Long id) {
        Livro livro = repository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));

        repository.delete(livro);
        return Map.of("mensagem", "Livro com id " + id + " excluído com sucesso.");
    }
}
