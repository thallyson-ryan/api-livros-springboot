package br.com.thallysonryan.api_livros.dto;

import java.time.Year;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos no corpo (@RequestBody) do POST e do PUT.
 * O id não faz parte do corpo: ele é gerado pelo banco ou vem da URL.
 */
public record LivroRequest(
        @NotBlank(message = "O campo \"titulo\" é obrigatório.")
        @Size(max = 255, message = "O campo \"titulo\" deve ter no máximo 255 caracteres.")
        String titulo,

        @NotBlank(message = "O campo \"autor\" é obrigatório.")
        @Size(max = 255, message = "O campo \"autor\" deve ter no máximo 255 caracteres.")
        String autor,

        @NotNull(message = "O campo \"ano\" é obrigatório.")
        @Min(value = 0, message = "O campo \"ano\" não pode ser negativo.")
        Integer ano,

        @NotBlank(message = "O campo \"genero\" é obrigatório.")
        @Size(max = 255, message = "O campo \"genero\" deve ter no máximo 255 caracteres.")
        String genero) {

    @AssertTrue(message = "O campo \"ano\" não pode ser maior que o ano atual.")
    public boolean isAnoAteOAnoAtual() {
        return ano == null || ano <= Year.now().getValue();
    }
}
