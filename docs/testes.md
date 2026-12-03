# Evidências dos testes

Testes executados em 03/12/2026 com a API rodando localmente em `http://localhost:8080` (Java 25.0.5, Spring Boot 4.2.0, H2 2.5.252), partindo de um banco vazio (pasta `data/` apagada antes de iniciar). As requisições foram feitas com `curl`, na ordem abaixo.

## Resumo

| # | Requisição | Resultado esperado | Status obtido |
| - | ---------- | ------------------ | ------------- |
| 1 | `GET /livros` | três livros iniciais e a quantidade | 200 ✅ |
| 2 | `POST /livros` | livro incluído | 201 ✅ |
| 3 | `GET /livros` | novo livro aparece | 200 ✅ |
| 4 | `PUT /livros/2` | registro atualizado retornado | 200 ✅ |
| 5 | `GET /livros` | dados atualizados aparecem | 200 ✅ |
| 6 | `DELETE /livros/3` | exclusão confirmada | 200 ✅ |
| 7 | `GET /livros` | livro excluído não aparece | 200 ✅ |
| 8 | `PUT /livros/9999` | id inexistente | 404 ✅ |
| 9 | `DELETE /livros/9999` | id inexistente | 404 ✅ |
| 10 | `POST /livros` sem campo obrigatório | mensagem compreensível | 400 ✅ |
| 11 | `POST /livros` com JSON mal formado | mensagem compreensível | 400 ✅ |
| 12 | `POST /livros` com ano no futuro | mensagem compreensível | 400 ✅ |
| 13 | `DELETE /livros/abc` | id não numérico | 400 ✅ |
| 14 | Reiniciar a aplicação e `GET /livros` | dados mantidos, sem duplicar a carga inicial | 200 ✅ |

## Detalhes

### Teste 1 — Consulta inicial

```http
GET /livros
```

Status: **200**

```json
{"quantidade":3,"livros":[{"id":1,"titulo":"Harry Potter e a Pedra Filosofal","autor":"J. K. Rowling","ano":1997,"genero":"Fantasia"},{"id":2,"titulo":"O Hobbit","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"},{"id":3,"titulo":"Dom Casmurro","autor":"Machado de Assis","ano":1899,"genero":"Romance"}]}
```

### Teste 2 — Cadastro

```http
POST /livros
Content-Type: application/json

{"titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia"}
```

Status: **201**

```json
{"id":4,"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}
```

### Teste 3 — Livro recém-cadastrado aparece

```http
GET /livros
```

Status: **200**

```json
{"quantidade":4,"livros":[{"id":1,"titulo":"Harry Potter e a Pedra Filosofal","autor":"J. K. Rowling","ano":1997,"genero":"Fantasia"},{"id":2,"titulo":"O Hobbit","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"},{"id":3,"titulo":"Dom Casmurro","autor":"Machado de Assis","ano":1899,"genero":"Romance"},{"id":4,"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}]}
```

### Teste 4 — Atualização

```http
PUT /livros/2
Content-Type: application/json

{"titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"}
```

Status: **200**

```json
{"id":2,"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"}
```

### Teste 5 — Dados atualizados aparecem

```http
GET /livros
```

Status: **200**

```json
{"quantidade":4,"livros":[{"id":1,"titulo":"Harry Potter e a Pedra Filosofal","autor":"J. K. Rowling","ano":1997,"genero":"Fantasia"},{"id":2,"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"},{"id":3,"titulo":"Dom Casmurro","autor":"Machado de Assis","ano":1899,"genero":"Romance"},{"id":4,"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}]}
```

### Teste 6 — Exclusão

```http
DELETE /livros/3
```

Status: **200**

```json
{"mensagem":"Livro com id 3 excluído com sucesso."}
```

### Teste 7 — Livro excluído não aparece mais

```http
GET /livros
```

Status: **200**

```json
{"quantidade":3,"livros":[{"id":1,"titulo":"Harry Potter e a Pedra Filosofal","autor":"J. K. Rowling","ano":1997,"genero":"Fantasia"},{"id":2,"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"},{"id":4,"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}]}
```

### Teste 8 — Atualização de id inexistente

```http
PUT /livros/9999
Content-Type: application/json

{"titulo": "Teste", "autor": "Teste", "ano": 2000, "genero": "Teste"}
```

Status: **404**

```json
{"erro":"Livro com id 9999 não encontrado."}
```

### Teste 9 — Exclusão de id inexistente

```http
DELETE /livros/9999
```

Status: **404**

```json
{"erro":"Livro com id 9999 não encontrado."}
```

### Teste 10 — Cadastro com campos obrigatórios ausentes

```http
POST /livros
Content-Type: application/json

{"autor": "J. R. R. Tolkien", "ano": 1954}
```

Status: **400**

```json
{"erro":"Dados inválidos.","detalhes":["O campo \"genero\" é obrigatório.","O campo \"titulo\" é obrigatório."]}
```

#### Testes extras

### Teste 11 — JSON mal formado

```http
POST /livros
Content-Type: application/json

{"titulo": "Sem fechar"
```

Status: **400**

```json
{"erro":"Corpo da requisição ausente ou inválido. Envie um JSON com titulo, autor, ano e genero."}
```

### Teste 12 — Ano inválido (futuro)

```http
POST /livros
Content-Type: application/json

{"titulo": "Livro do futuro", "autor": "Alguém", "ano": 3000, "genero": "Ficção"}
```

Status: **400**

```json
{"erro":"Dados inválidos.","detalhes":["O campo \"ano\" não pode ser maior que o ano atual."]}
```

### Teste 13 — Id não numérico

```http
DELETE /livros/abc
```

Status: **400**

```json
{"erro":"O id informado na URL deve ser um número inteiro."}
```

### Teste 14 — Reinicialização não duplica os livros

A aplicação foi encerrada e iniciada de novo, sem apagar a pasta `data/`. O log de inicialização mostrou:

```
DadosIniciais : Banco já possui livros; carga inicial ignorada.
```

E a consulta retornou os mesmos dados deixados pelos testes anteriores, sem os três livros iniciais repetidos:

```http
GET /livros
```

Status: **200**

```json
{"quantidade":3,"livros":[{"id":1,"titulo":"Harry Potter e a Pedra Filosofal","autor":"J. K. Rowling","ano":1997,"genero":"Fantasia"},{"id":2,"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"},{"id":4,"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}]}
```
