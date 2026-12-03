package br.com.thallysonryan.api_livros.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Centraliza o tratamento de erros: toda falha volta em JSON com uma mensagem clara
 * e sem detalhes internos (stack trace, SQL etc.), que ficam só no log.
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    // 404: id inexistente no PUT ou no DELETE
    @ExceptionHandler(LivroNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> livroNaoEncontrado(LivroNaoEncontradoException e) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    // 400: campo obrigatório ausente ou inválido (anotações do LivroRequest)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> dadosInvalidos(MethodArgumentNotValidException e) {
        List<String> detalhes = e.getBindingResult().getAllErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .sorted()
                .toList();
        return erro(HttpStatus.BAD_REQUEST, "Dados inválidos.", detalhes);
    }

    // 400: corpo ausente, JSON mal formado ou tipo errado (ex.: "ano": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e) {
        return erro(HttpStatus.BAD_REQUEST,
                "Corpo da requisição ausente ou inválido. Envie um JSON com titulo, autor, ano e genero.", null);
    }

    // 400: id que não é número (ex.: /livros/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> idInvalido(MethodArgumentTypeMismatchException e) {
        return erro(HttpStatus.BAD_REQUEST, "O id informado na URL deve ser um número inteiro.", null);
    }

    // 500: falha ao acessar ou gravar no banco
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> falhaNoBanco(DataAccessException e) {
        log.error("Erro de persistência", e);
        return erro(HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível acessar o banco de dados. Tente novamente mais tarde.", null);
    }

    private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem, List<String> detalhes) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", mensagem);
        if (detalhes != null) {
            corpo.put("detalhes", detalhes);
        }
        return ResponseEntity.status(status).body(corpo);
    }
}
