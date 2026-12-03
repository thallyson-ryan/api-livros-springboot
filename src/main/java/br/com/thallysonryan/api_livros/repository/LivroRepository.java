package br.com.thallysonryan.api_livros.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.thallysonryan.api_livros.model.Livro;

// O Spring Data JPA gera a implementação (findAll, findById, save, delete, count...)
public interface LivroRepository extends JpaRepository<Livro, Long> {
}
