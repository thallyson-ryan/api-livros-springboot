package br.com.thallysonryan.api_livros.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.com.thallysonryan.api_livros.model.Livro;
import br.com.thallysonryan.api_livros.repository.LivroRepository;

/**
 * Roda uma vez sempre que a aplicação inicia. Só insere os três livros iniciais
 * quando a tabela está vazia, então reiniciar a aplicação não duplica os registros.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final LivroRepository repository;

    public DadosIniciais(LivroRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("Banco já possui livros; carga inicial ignorada.");
            return;
        }

        repository.saveAll(List.of(
                new Livro("Harry Potter e a Pedra Filosofal", "J. K. Rowling", 1997, "Fantasia"),
                new Livro("O Hobbit", "J. R. R. Tolkien", 1937, "Fantasia"),
                new Livro("Dom Casmurro", "Machado de Assis", 1899, "Romance")));

        log.info("Carga inicial concluída: 3 livros inseridos.");
    }
}
