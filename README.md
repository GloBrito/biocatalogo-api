# BioCatálogo API

API REST em Java para catalogar **organismos**, suas **sequências biológicas** (DNA, RNA e proteína) e os **estudos** que analisam essas sequências. Além do CRUD, a API calcula métricas de cada molécula, como conteúdo GC, complemento reverso e massa molecular.

Autora: Glória Felix de Brito

## Sumário
- [Como o projeto funciona](#como-o-projeto-funciona)
- [Tecnologias](#tecnologias)
- [Modelo de dados](#modelo-de-dados)
- [Orientação a objetos](#orientação-a-objetos)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Compilação, build e execução](#compilação-build-e-execução)
- [Configuração](#configuração)
- [Banco de dados](#banco-de-dados)
- [Endpoints](#endpoints)
- [Exemplos de uso](#exemplos-de-uso)
- [Respostas de erro](#respostas-de-erro)
- [Solução de problemas](#solução-de-problemas)

## Como o projeto funciona

> Primeiro contato com o projeto? Comece por aqui.

A BioCatálogo API funciona como o **caderno de registros de um laboratório**: ela guarda os organismos estudados, as sequências biológicas obtidas de cada um e os estudos que analisam essas sequências.

Ela não tem telas. Quem a utiliza (uma pessoa pelo terminal ou outro sistema) envia **requisições HTTP** e recebe respostas no formato **JSON**.

### Os três cadastros

| Cadastro | O que representa | Como se relaciona |
|---|---|---|
| Organismo | O ser vivo (ou vírus) de origem | Pode ter várias sequências |
| Sequência | Um trecho de DNA, RNA ou proteína | Pertence a um organismo e pode participar de vários estudos |
| Estudo | Uma pesquisa | Pode analisar várias sequências |

### Fluxo de uso

Como alguns cadastros dependem de outros, a ordem recomendada é:

1. **Cadastrar um organismo** (`POST /organismos`) e anotar o `id` devolvido.
2. **Cadastrar uma sequência** (`POST /sequencias`), informando esse número em `organismoId`. A resposta já traz as métricas calculadas.
3. **Cadastrar um estudo** (`POST /estudos`).
4. **Vincular a sequência ao estudo** (`PUT /estudos/{id}/sequencias/{sequenciaId}`).
5. **Consultar os relacionamentos**, por exemplo com `GET /estudos/{id}/sequencias`.

Os comandos prontos estão em [Exemplos de uso](#exemplos-de-uso).

### O caminho de uma requisição

O código é dividido em camadas, cada uma com uma responsabilidade. Continuando a analogia do laboratório:

| Camada | Na analogia | Responsabilidade |
|---|---|---|
| `Router` | Recepção | Descobre quem deve atender o pedido |
| `Controller` | Atendente | Recebe o pedido e monta a resposta |
| `Service` | Analista | Aplica as regras de negócio |
| `Model` | Protocolo | Garante que os dados de cada objeto são válidos |
| `Repository` | Arquivista | Grava e busca as informações no banco |

Veja o que acontece quando uma sequência é cadastrada:

```mermaid
sequenceDiagram
    actor C as Cliente
    participant R as Router
    participant Ct as Controller
    participant S as SequenciaService
    participant Rp as Repositórios
    participant DB as Banco H2

    C->>R: POST /sequencias (JSON)
    R->>Ct: encaminha a requisição
    Ct->>S: criar(dados)
    S->>S: monta o objeto e valida os campos
    S->>Rp: o organismo existe? o código já foi usado?
    Rp->>DB: SELECT
    DB-->>Rp: resultado
    Rp-->>S: resultado
    S->>Rp: salvar(sequência)
    Rp->>DB: INSERT
    DB-->>Rp: id gerado
    Rp-->>S: sequência com id
    S-->>Ct: sequência salva
    Ct->>Ct: monta a resposta com as métricas
    Ct-->>R: status 201 e dados
    R-->>C: resposta em JSON
```

Passo a passo:

1. O `Router` reconhece a rota `POST /sequencias` e aciona o método de criação do `CrudController`.
2. O JSON recebido é convertido em um objeto `SequenciaRequest`.
3. O `SequenciaService` pede à `SequenciaFactory` o objeto adequado: `SequenciaDna`, `SequenciaRna` ou `SequenciaProteina`. Na criação, os campos e os símbolos da sequência são conferidos.
4. O serviço verifica se o organismo existe e se o código de acesso ainda não foi usado.
5. O repositório grava a sequência no H2 e recebe o `id` gerado.
6. Para montar a resposta, a sequência calcula as próprias métricas com `calcularMetricas()`. Cada tipo calcula de um jeito (polimorfismo), e esses valores **não são gravados** no banco.
7. A API responde com o status `201 Created` e os dados em JSON.

Se uma etapa falhar, o fluxo é interrompido: a aplicação lança uma exceção e o `Router` a transforma em uma [resposta de erro](#respostas-de-erro) com o status adequado.

Organismos e estudos seguem um caminho parecido, pois reaproveitam as classes `CrudController`, `CrudService` e `JdbcCrudRepository`.

### O que acontece ao iniciar a aplicação

A classe `App`:

1. lê as configurações (porta e caminho do banco);
2. abre o banco H2 e cria as tabelas que ainda não existem;
3. cria os repositórios, serviços e controladores, conectando uns aos outros;
4. registra as rotas e inicia o servidor.

### Por onde começar a ler o código

`App` → `SequenciaController` → `CrudController` → `CrudService` → `SequenciaService` → `Sequencia` → `JdbcSequenciaRepository`

## Tecnologias

| Item | Uso |
|---|---|
| Java 21 (JDK padrão) | Linguagem; servidor HTTP (`com.sun.net.httpserver`), JDBC e logs do próprio JDK |
| H2 Database 2.2.220 | Banco de dados embarcado, gravado em arquivo (não usa modo em memória) |
| Gson 2.10.1 | Conversão entre JSON e objetos |
| Maven | Dependências e build |

Nenhum framework web, de injeção de dependências ou de mapeamento objeto-relacional é utilizado.

## Modelo de dados

| Relacionamento | Tipo | Como é persistido |
|---|---|---|
| Organismo → Sequência | 1..N (*One-To-Many*) | Chave estrangeira `sequencia.organismo_id` |
| Estudo ↔ Sequência | N..N (*Many-To-Many*) | Tabela associativa `estudo_sequencia` |

```mermaid
erDiagram
    ORGANISMO ||--o{ SEQUENCIA : possui
    ESTUDO ||--o{ ESTUDO_SEQUENCIA : inclui
    SEQUENCIA ||--o{ ESTUDO_SEQUENCIA : participa
    ORGANISMO {
        bigint id PK
        varchar nome_cientifico UK
        varchar nome_comum
        varchar grupo
    }
    SEQUENCIA {
        bigint id PK
        varchar tipo
        varchar codigo_acesso UK
        varchar descricao
        varchar residuos
        bigint organismo_id FK
    }
    ESTUDO {
        bigint id PK
        varchar titulo
        varchar descricao
        varchar pesquisador_responsavel
        date data_inicio
    }
    ESTUDO_SEQUENCIA {
        bigint estudo_id PK, FK
        bigint sequencia_id PK, FK
    }
```

### Atributos e regras

O campo `id` é gerado pelo banco em todas as entidades.

**Organismo**

| Campo | Obrigatório | Regra |
|---|---|---|
| `nomeCientifico` | Sim | Até 150 caracteres, sem repetição |
| `nomeComum` | Não | Até 150 caracteres |
| `grupo` | Sim | `BACTERIA`, `ARCHAEA`, `EUKARYA` ou `VIRUS` |

**Sequência**

| Campo | Obrigatório | Regra |
|---|---|---|
| `tipo` | Sim | `DNA`, `RNA` ou `PROTEINA` |
| `codigoAcesso` | Sim | Até 50 caracteres, sem repetição |
| `descricao` | Não | Até 500 caracteres |
| `residuos` | Sim | Até 100.000 símbolos; espaços e quebras de linha são removidos |
| `organismoId` | Sim | Id de um organismo existente |

| Tipo | Símbolos aceitos | Métricas calculadas (além do comprimento) |
|---|---|---|
| `DNA` | `ACGT` | Conteúdo GC, complemento reverso, RNA transcrito (a partir da fita codificante) |
| `RNA` | `ACGU` | Conteúdo GC, códons completos, DNA equivalente |
| `PROTEINA` | `ACDEFGHIKLMNPQRSTVWY` | Massa molecular estimada (massas médias dos resíduos mais uma água) |

**Estudo**

| Campo | Obrigatório | Regra |
|---|---|---|
| `titulo` | Sim | Até 200 caracteres |
| `descricao` | Não | Até 1.000 caracteres |
| `pesquisadorResponsavel` | Sim | Até 150 caracteres |
| `dataInicio` | Sim | Formato `AAAA-MM-DD` |

## Orientação a objetos

```mermaid
classDiagram
    EntidadeBase <|-- Organismo
    EntidadeBase <|-- Estudo
    EntidadeBase <|-- Sequencia
    Sequencia <|-- SequenciaNucleotidica
    Sequencia <|-- SequenciaProteina
    SequenciaNucleotidica <|-- SequenciaDna
    SequenciaNucleotidica <|-- SequenciaRna
    class EntidadeBase {
        <<abstract>>
        -Long id
    }
    class Sequencia {
        <<abstract>>
        +calcularMetricas() Map
    }
    class SequenciaNucleotidica {
        <<abstract>>
        +calcularConteudoGc() double
    }
```

| Pilar | Onde é aplicado |
|---|---|
| **Abstração** | Classes abstratas `EntidadeBase`, `Sequencia`, `CrudService`, `CrudController`, `JdbcCrudRepository` e `AplicacaoException`; interfaces `CrudRepository`, `Controller`, `RotaHandler` e `MapeadorDeLinha` |
| **Encapsulamento** | Atributos privados e, no modelo, validados no construtor; o `id` só pode ser definido uma vez; `JsonMapper` esconde o Gson e `JdbcExecutor` esconde o código JDBC |
| **Herança** | Hierarquia de sequências; serviços, controladores, repositórios e exceções estendem classes base e reaproveitam o comportamento comum |
| **Polimorfismo** | `calcularMetricas()` produz um resultado diferente para cada molécula; o `Router` trata qualquer `AplicacaoException` por `getStatusHttp()`; `montar()`, `paraResposta()` e `validarRemocao()` são sobrescritos; o `App` percorre uma lista de `Controller` |

## Arquitetura

```
src/main/java/br/com/globrito/biocatalogo
├── App.java        Ponto de entrada e montagem das dependências
├── config/         Configurações da aplicação
├── controller/     Rotas HTTP de cada recurso
├── database/       Inicialização do H2 e execução de comandos JDBC
├── dto/            Objetos de entrada e saída da API
├── exception/      Erros da aplicação e seus status HTTP
├── http/           Servidor, roteador, requisição, resposta e JSON
├── model/          Entidades e regras de domínio
├── repository/     Interfaces de persistência
│   └── jdbc/       Implementações com SQL
└── service/        Regras de negócio
src/main/resources/schema.sql    Criação das tabelas
exemplos/requisicoes.http        Roteiro de requisições
```

Fluxo de uma requisição:

```
Cliente → ApiServer → Router → Controller → Service → Repository → H2
```

Para manter o baixo acoplamento, os serviços acessam os dados por interfaces de repositório, e o `App` é o único ponto que escolhe as implementações JDBC.

## Pré-requisitos

| Ferramenta | Versão | Download |
|---|---|---|
| JDK | 21 ou superior | https://adoptium.net |
| Apache Maven | 3.9 ou superior | https://maven.apache.org/download.cgi |
| Git | Qualquer versão recente | https://git-scm.com |

Confira a instalação:

```bash
java -version
mvn -version
git --version
```

O `mvn -version` deve indicar o Java 21 ou superior. Caso indique uma versão anterior, ajuste a variável de ambiente `JAVA_HOME`.

## Compilação, build e execução

Os comandos abaixo funcionam no Linux, no macOS e no Windows.

### 1. Clonar o repositório

```bash
git clone https://github.com/GloBrito/biocatalogo-api.git
cd biocatalogo-api
```

### 2. Compilar

```bash
mvn clean compile
```

O Maven baixa as dependências na primeira execução (é necessário acesso à internet). As classes compiladas ficam em `target/classes`.

### 3. Gerar o build

```bash
mvn clean package
```

Ao final deve aparecer `BUILD SUCCESS`. O arquivo executável, já com as dependências, é criado em `target/biocatalogo-api.jar`.

### 4. Executar

```bash
java -jar target/biocatalogo-api.jar
```

O terminal exibe o endereço da API e o local do banco:

```
INFO: API disponível em http://localhost:8080
INFO: Banco de dados em .../data/biocatalogo.mv.db
```

Em outro terminal (ou no navegador), teste:

```bash
curl http://localhost:8080/organismos
```

Com o banco vazio, a resposta é `[]`.

![Captura de tela de 2026-11-30 13-10-42.png](../../../../Imagens/Capturas%20de%20tela/Captura%20de%20tela%20de%202026-11-30%2013-10-42.png)

### 5. Encerrar

Pressione `Ctrl + C` no terminal em que a aplicação está rodando.

### Execução pela IDE (opcional)

Abra a pasta do projeto no IntelliJ IDEA, Eclipse ou VS Code como projeto Maven e execute a classe `br.com.globrito.biocatalogo.App`.

## Configuração

| Variável de ambiente | Padrão | Descrição |
|---|---|---|
| `APP_PORT` | `8080` | Porta HTTP |
| `APP_DB_PATH` | `data/biocatalogo` | Caminho do banco, sem a extensão `.mv.db` |

Linux e macOS:

```bash
APP_PORT=9090 java -jar target/biocatalogo-api.jar
```

Windows (PowerShell):

```powershell
$env:APP_PORT = "9090"
java -jar target/biocatalogo-api.jar
```

A API aceita conexões apenas da própria máquina (`localhost`), pois não possui autenticação.

## Banco de dados

- O H2 roda embarcado na aplicação, sem instalação ou servidor separado.
- Os dados ficam em `data/biocatalogo.mv.db`, relativo à pasta de onde o comando `java` foi executado, e **permanecem após reiniciar** a aplicação.
- As tabelas são criadas automaticamente a partir de [`schema.sql`](src/main/resources/schema.sql).
- Para começar do zero, encerre a aplicação e apague a pasta `data`.

## Endpoints

Endereço base: `http://localhost:8080`. Requisições com corpo usam JSON.

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/organismos` | Lista os organismos | 200 |
| GET | `/organismos/{id}` | Busca um organismo | 200 |
| POST | `/organismos` | Cria um organismo | 201 |
| PUT | `/organismos/{id}` | Atualiza um organismo | 200 |
| DELETE | `/organismos/{id}` | Remove um organismo sem sequências | 204 |
| GET | `/organismos/{id}/sequencias` | Lista as sequências do organismo (1..N) | 200 |
| GET | `/sequencias` | Lista as sequências | 200 |
| GET | `/sequencias/{id}` | Busca uma sequência | 200 |
| POST | `/sequencias` | Cria uma sequência | 201 |
| PUT | `/sequencias/{id}` | Atualiza uma sequência | 200 |
| DELETE | `/sequencias/{id}` | Remove uma sequência e seus vínculos | 204 |
| GET | `/sequencias/{id}/estudos` | Lista os estudos da sequência (N..N) | 200 |
| GET | `/estudos` | Lista os estudos | 200 |
| GET | `/estudos/{id}` | Busca um estudo | 200 |
| POST | `/estudos` | Cria um estudo | 201 |
| PUT | `/estudos/{id}` | Atualiza um estudo | 200 |
| DELETE | `/estudos/{id}` | Remove um estudo e seus vínculos | 204 |
| GET | `/estudos/{id}/sequencias` | Lista as sequências do estudo (N..N) | 200 |
| PUT | `/estudos/{id}/sequencias/{sequenciaId}` | Vincula uma sequência ao estudo | 204 |
| DELETE | `/estudos/{id}/sequencias/{sequenciaId}` | Desfaz o vínculo | 204 |

O `PUT` de atualização substitui o registro inteiro: envie todos os campos, pois os opcionais omitidos ficam vazios.

## Exemplos de uso

O arquivo [`exemplos/requisicoes.http`](exemplos/requisicoes.http) traz um roteiro completo (CRUD, relacionamentos e erros) para a extensão REST Client do VS Code ou o HTTP Client do IntelliJ IDEA. Execute de cima para baixo, com o banco vazio.

### curl (Linux, macOS ou Git Bash)

```bash
# 1. Criar um organismo
curl -i -X POST http://localhost:8080/organismos \
  -H "Content-Type: application/json" \
  -d '{"nomeCientifico":"Homo sapiens","nomeComum":"Humano","grupo":"EUKARYA"}'

# 2. Criar uma sequência desse organismo
curl -i -X POST http://localhost:8080/sequencias \
  -H "Content-Type: application/json" \
  -d '{"tipo":"DNA","codigoAcesso":"DNA-001","residuos":"ATGGCCATTGTAATGGGCCGCTGAAAGGGTGCCCGATAG","organismoId":1}'

# 3. Criar um estudo
curl -i -X POST http://localhost:8080/estudos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Estudo de exemplo","pesquisadorResponsavel":"Pesquisadora Exemplo","dataInicio":"2026-03-01"}'

# 4. Vincular a sequência ao estudo
curl -i -X PUT http://localhost:8080/estudos/1/sequencias/1

# 5. Consultar o relacionamento N..N
curl http://localhost:8080/estudos/1/sequencias
```

### Windows (PowerShell)

```powershell
$corpo = @{ nomeCientifico = "Homo sapiens"; nomeComum = "Humano"; grupo = "EUKARYA" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/organismos `
  -ContentType "application/json; charset=utf-8" -Body $corpo

Invoke-RestMethod http://localhost:8080/organismos
```

### Exemplo de resposta

`GET /sequencias/1`

```json
{
  "id": 1,
  "tipo": "DNA",
  "codigoAcesso": "DNA-001",
  "descricao": null,
  "residuos": "ATGGCCATTGTAATGGGCCGCTGAAAGGGTGCCCGATAG",
  "organismoId": 1,
  "metricas": {
    "comprimento": 39,
    "conteudoGcPercentual": 56.41,
    "complementoReverso": "CTATCGGGCACCCTTTCAGCGGCCCATTACAATGGCCAT",
    "rnaTranscrito": "AUGGCCAUUGUAAUGGGCCGCUGAAAGGGUGCCCGAUAG"
  }
}
```

## Respostas de erro

Todos os erros seguem o mesmo formato:

```json
{
  "status": 409,
  "mensagem": "O organismo possui sequências cadastradas e não pode ser removido"
}
```

| Status | Quando ocorre |
|---|---|
| 400 | JSON inválido, campo obrigatório ausente, valor fora das regras ou organismo informado inexistente |
| 404 | Registro, vínculo ou rota inexistente |
| 405 | Método não permitido na rota (o cabeçalho `Allow` lista os aceitos) |
| 409 | Nome científico ou código de acesso repetido, ou remoção de organismo com sequências |
| 500 | Erro interno (detalhes no log do servidor) |

## Solução de problemas

| Mensagem ou sintoma | Causa provável | Solução |
|---|---|---|
| `Address already in use` | A porta está ocupada | Defina outra porta com `APP_PORT` |
| `Database may be already in use` | Outra instância está usando o mesmo banco | Encerre a outra instância |
| `release version 21 not supported` | O Maven está usando um JDK antigo | Ajuste o `JAVA_HOME` para o JDK 21+ |
| `no main manifest attribute` ou JAR não encontrado | O build não foi concluído | Execute `mvn clean package` novamente |
