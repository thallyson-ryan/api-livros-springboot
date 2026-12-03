# API Livros — Spring Boot

API REST de um **catálogo de livros** feita com Java, Spring Boot e Maven. Ela permite consultar, cadastrar, atualizar e excluir livros, e todos os dados ficam gravados em um banco relacional H2 por meio do Spring Data JPA.

## Tecnologias e versões

| Tecnologia | Versão |
| ---------- | ------ |
| Java (Eclipse Temurin JDK) | 25 |
| Spring Boot | 4.2.0 |
| Maven (via Maven Wrapper `mvnw`) | baixado automaticamente pelo wrapper |
| Hibernate ORM (JPA) | 7.4 |
| Banco H2 | 2.5 |

### Dependências selecionadas no Spring Initializr

- **Spring Web** (`spring-boot-starter-webmvc`): endpoints REST e conversão de objetos Java para JSON
- **Spring Data JPA** (`spring-boot-starter-data-jpa`): persistência com `JpaRepository`
- **H2 Database** (`h2`, junto com `spring-boot-h2console`): banco relacional

Depois da criação foi adicionada a dependência **Validation** (`spring-boot-starter-validation`), usada para validar o corpo das requisições com `@Valid`, `@NotBlank` e `@NotNull`.

## Pré-requisitos

- **JDK 25** instalado, com a variável `JAVA_HOME` configurada (ou o `java` no `PATH`). Confira com `java -version`.
- Git, para clonar o repositório.
- Não é preciso instalar o Maven: o Maven Wrapper (`mvnw` / `mvnw.cmd`) baixa a versão certa na primeira execução.

## Instalação e execução

```bash
git clone https://github.com/thallyson-ryan/api-livros-springboot.git
cd api-livros-springboot
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Para encerrar, use `Ctrl + C` no terminal.

## Banco de dados

A configuração fica em [`src/main/resources/application.properties`](src/main/resources/application.properties):

```properties
spring.datasource.url=jdbc:h2:file:./data/livros
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```

- O H2 roda **em arquivo** (`./data/livros.mv.db`), então os dados continuam salvos depois que a aplicação é reiniciada.
- A tabela `livros` é criada automaticamente pelo JPA a partir da entidade `Livro` (`ddl-auto=update`); não há script SQL.
- Na inicialização, a classe `DadosIniciais` (um `CommandLineRunner`) insere os três livros iniciais **somente se a tabela estiver vazia**. Reiniciar a aplicação não duplica os registros.
- Para voltar ao estado inicial, pare a aplicação e apague a pasta `data/`.
- O console web do H2 fica em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/livros`, usuário `sa`, senha vazia).

## Estrutura do projeto

```
api-livros-springboot/
├── docs/
│   └── testes.md                          # evidências dos testes
├── src/
│   ├── main/
│   │   ├── java/br/com/thallysonryan/api_livros/
│   │   │   ├── ApiLivrosApplication.java  # classe principal (@SpringBootApplication)
│   │   │   ├── config/
│   │   │   │   └── DadosIniciais.java     # carga inicial dos 3 livros (CommandLineRunner)
│   │   │   ├── controller/
│   │   │   │   └── LivroController.java   # rotas /livros (@RestController)
│   │   │   ├── dto/
│   │   │   │   ├── LivroRequest.java      # corpo do POST/PUT, com as validações
│   │   │   │   └── ListaLivrosResponse.java # resposta do GET { quantidade, livros }
│   │   │   ├── exception/
│   │   │   │   ├── LivroNaoEncontradoException.java
│   │   │   │   └── TratadorDeErros.java   # @RestControllerAdvice: 400, 404 e 500 em JSON
│   │   │   ├── model/
│   │   │   │   └── Livro.java             # entidade JPA (@Entity)
│   │   │   └── repository/
│   │   │       └── LivroRepository.java   # interface que estende JpaRepository
│   │   └── resources/
│   │       └── application.properties     # configuração do banco H2 e do JPA
│   └── test/                              # teste de inicialização do contexto (H2 em memória)
├── .mvn/wrapper/                          # Maven Wrapper
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Modelo de dados

Entidade `Livro`, tabela `livros`:

| Campo    | Tipo Java | Obrigatório | Observação |
| -------- | --------- | ----------- | ---------- |
| `id`     | `Long`    | gerado pelo banco | `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `titulo` | `String`  | sim | não pode ser vazio |
| `autor`  | `String`  | sim | não pode ser vazio |
| `ano`    | `Integer` | sim | de 0 até o ano atual |
| `genero` | `String`  | sim | não pode ser vazio |

## Rotas

| Método | Rota           | Descrição                      | Sucesso | Erros         |
| ------ | -------------- | ------------------------------ | ------- | ------------- |
| GET    | `/livros`      | Lista os livros e a quantidade | 200     | 500           |
| POST   | `/livros`      | Cadastra um livro              | 201     | 400, 500      |
| PUT    | `/livros/{id}` | Atualiza um livro              | 200     | 400, 404, 500 |
| DELETE | `/livros/{id}` | Exclui um livro                | 200     | 400, 404, 500 |

O `id` das rotas PUT e DELETE é recebido com `@PathVariable`, e os dados do livro no POST e no PUT com `@RequestBody`. Erros sempre voltam em JSON, com uma mensagem clara e sem detalhes internos (stack trace, SQL etc.), que ficam apenas no log.

### GET /livros

Resposta `200 OK`:

```json
{
  "quantidade": 3,
  "livros": [
    { "id": 1, "titulo": "Harry Potter e a Pedra Filosofal", "autor": "J. K. Rowling", "ano": 1997, "genero": "Fantasia" },
    { "id": 2, "titulo": "O Hobbit", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia" },
    { "id": 3, "titulo": "Dom Casmurro", "autor": "Machado de Assis", "ano": 1899, "genero": "Romance" }
  ]
}
```

### POST /livros

Requisição:

```json
{ "titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia" }
```

Resposta `201 Created` (com o cabeçalho `Location: /livros/4`):

```json
{ "id": 4, "titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia" }
```

Com campo obrigatório ausente, a resposta é `400 Bad Request`:

```json
{ "erro": "Dados inválidos.", "detalhes": ["O campo \"genero\" é obrigatório.", "O campo \"titulo\" é obrigatório."] }
```

### PUT /livros/{id}

`PUT /livros/2` com:

```json
{ "titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia" }
```

Resposta `200 OK`:

```json
{ "id": 2, "titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia" }
```

Se o id não existir, a resposta é `404 Not Found`:

```json
{ "erro": "Livro com id 9999 não encontrado." }
```

### DELETE /livros/{id}

`DELETE /livros/3` → `200 OK`:

```json
{ "mensagem": "Livro com id 3 excluído com sucesso." }
```

Se o id não existir, a resposta é `404 Not Found`.

### Outros erros tratados

| Situação | Status | Mensagem |
| -------- | ------ | -------- |
| Corpo ausente, JSON mal formado ou tipo errado (ex.: `"ano": "abc"`) | 400 | `Corpo da requisição ausente ou inválido...` |
| `ano` maior que o ano atual ou negativo | 400 | `Dados inválidos.` + detalhes |
| `id` não numérico na URL (ex.: `/livros/abc`) | 400 | `O id informado na URL deve ser um número inteiro.` |
| Falha ao acessar o banco | 500 | `Não foi possível acessar o banco de dados...` |

## Testes

Os 10 testes obrigatórios (e alguns extras) foram executados com a API rodando localmente. As requisições e respostas completas estão em [docs/testes.md](docs/testes.md).

| # | Requisição                            | Resultado esperado                  | Status obtido |
| - | ------------------------------------- | ----------------------------------- | ------------- |
| 1 | `GET /livros`                         | três livros iniciais e a quantidade | 200 ✅        |
| 2 | `POST /livros`                        | livro incluído                      | 201 ✅        |
| 3 | `GET /livros`                         | novo livro aparece                  | 200 ✅        |
| 4 | `PUT /livros/2`                       | registro atualizado retornado       | 200 ✅        |
| 5 | `GET /livros`                         | dados atualizados aparecem          | 200 ✅        |
| 6 | `DELETE /livros/3`                    | exclusão confirmada                 | 200 ✅        |
| 7 | `GET /livros`                         | livro excluído não aparece          | 200 ✅        |
| 8 | `PUT /livros/9999`                    | id inexistente                      | 404 ✅        |
| 9 | `DELETE /livros/9999`                 | id inexistente                      | 404 ✅        |
| 10 | `POST /livros` sem campo obrigatório | mensagem compreensível              | 400 ✅        |

Para repetir os testes, use Thunder Client, Postman, Insomnia ou `curl`. No Thunder Client, por exemplo, crie uma requisição `POST http://localhost:8080/livros`, aba **Body → JSON**, e cole o JSON de exemplo acima.

Também há um teste automatizado que verifica se a aplicação inicializa (usa um H2 em memória, sem mexer na pasta `data/`):

```powershell
.\mvnw.cmd test
```
