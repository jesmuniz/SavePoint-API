# SavePoint API

API RESTful do **SavePoint**, desenvolvida com Java e Spring Boot. É responsável pela autenticação de usuários por meio da Steam, gerenciamento de identidade e disponibilização dos jogos associados à conta Steam conectada.

## Sobre o projeto

O SavePoint é uma aplicação Android para organização e consulta de jogos. Esta API funciona como backend da aplicação, intermediando a autenticação com a Steam e fornecendo acesso seguro aos dados dos usuários.

O projeto utiliza autenticação Steam OpenID e tokens JWT para proteger os endpoints que exigem identificação do usuário.

## Funcionalidades

- Autenticação de usuários por meio da Steam OpenID.
- Validação da resposta de autenticação diretamente com os servidores da Steam.
- Proteção contra ataques de repetição utilizando State e Nonce.
- Criação e recuperação de usuários vinculados ao Steam ID.
- Geração de códigos temporários de autenticação, de uso único.
- Emissão e validação de tokens JWT.
- Consulta aos jogos pertencentes à conta Steam.
- Proteção de endpoints por autenticação Bearer Token.
- Tratamento global de exceções e validação de requisições.
- Endpoint de verificação de saúde da aplicação.

## Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem-alvo do projeto |
| Spring Boot 4.1.2 | Framework principal |
| Spring Web MVC | Criação dos endpoints REST |
| Spring Data JPA | Persistência de dados |
| Spring Security | Segurança e autenticação |
| PostgreSQL | Banco de dados relacional |
| Hibernate | Mapeamento objeto-relacional |
| JJWT 0.12.6 | Geração e validação de JWT |
| Maven | Gerenciamento de dependências e build |
| JUnit 5 | Testes automatizados |
| Mockito | Apoio aos testes unitários |
| Docker | Containerização |
| Steam Web API | Consulta aos jogos da conta Steam |

## Arquitetura e organização

O projeto segue uma organização em camadas, separando responsabilidades entre controladores, serviços, modelos, repositórios e configurações.

```text
src/
└── main/
    ├── java/com/savepointbase/
    │   ├── config/
    │   ├── controller/
    │   ├── dto/
    │   ├── exception/
    │   ├── model/
    │   ├── repository/
    │   └── service/
    └── resources/
        └── application.properties
```

**Principais responsabilidades:**

- `config`: configurações de segurança, JWT e integração com a Steam.
- `controller`: disponibilização dos endpoints HTTP.
- `dto`: objetos utilizados na comunicação entre cliente e API.
- `exception`: tratamento global de exceções.
- `model`: entidades persistidas no banco de dados.
- `repository`: operações de persistência.
- `service`: regras de negócio, autenticação e integração com serviços externos.

## Endpoints

### Endpoints públicos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/` | Verifica se a API está funcionando. |
| GET | `/api/health` | Retorna o estado de saúde da aplicação. |
| GET | `/api/steam/auth/login` | Inicia a autenticação pela Steam. |
| GET | `/api/steam/auth/callback` | Recebe e valida o retorno da autenticação Steam. |
| POST | `/api/auth/exchange` | Troca um código temporário por um JWT. |

### Endpoint protegido

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/steam/games` | Consulta os jogos da conta Steam autenticada. |

O endpoint protegido exige um token JWT válido no cabeçalho HTTP:

```http
Authorization: Bearer SEU_ACCESS_TOKEN
```

## Fluxo de autenticação

A autenticação conecta a aplicação Android à conta Steam do usuário.

1. O aplicativo Android solicita o início do login.
2. A API cria um State temporário e redireciona o usuário para a autenticação Steam OpenID.
3. A Steam autentica o usuário e redireciona para o endpoint de callback da API.
4. A API valida o State, os parâmetros OpenID, a resposta diretamente com a Steam e o Nonce.
5. O Steam ID é extraído e validado.
6. A API localiza ou cria o usuário no banco de dados.
7. É gerado um código temporário de autenticação, válido por 60 segundos e utilizável uma única vez.
8. O usuário é redirecionado para o aplicativo Android por meio do Deep Link:

```text
br.unasp.savepoint://auth/callback?code=CODIGO_TEMPORARIO
```

9. O aplicativo envia o código para `POST /api/auth/exchange`.
10. A API consome o código e retorna um token JWT.
11. O aplicativo utiliza o JWT para acessar os endpoints protegidos.

### JWT

Os tokens JWT são assinados utilizando HMAC e possuem validade de **15 minutos**.

Após a autenticação, as requisições protegidas devem enviar o token no cabeçalho `Authorization`, utilizando o esquema `Bearer`.

## Configuração do ambiente

A aplicação utiliza variáveis de ambiente para configurações sensíveis e informações de conexão.

| Variável | Descrição |
|---|---|
| `PORT` | Porta de execução da aplicação. Padrão: `8080`. |
| `DB_URL` | URL JDBC de conexão com PostgreSQL. |
| `DB_USERNAME` | Usuário do banco de dados. |
| `DB_PASSWORD` | Senha do banco de dados. |
| `STEAM_API_KEY` | Chave de acesso à Steam Web API. |
| `SAVEPOINT_JWT_SECRET` | Segredo utilizado na assinatura dos tokens JWT. |
| `STEAM_AUTH_REALM` | Realm utilizado na autenticação Steam OpenID. |
| `STEAM_AUTH_RETURN_URL` | URL de callback da autenticação Steam. |

**Importante:** não compartilhe chaves de API, senhas ou segredos JWT no repositório. Configure essas informações por meio de variáveis de ambiente.

## Executando localmente

### Pré-requisitos

- JDK 21 ou compatível com a configuração do projeto.
- PostgreSQL.
- Maven (opcional, pois o projeto inclui Maven Wrapper).
- Chave da Steam Web API.

### 1. Clone o repositório

```bash
git clone https://github.com/jesmuniz/SavePoint-API.git
cd SavePoint-API
```

### 2. Configure o banco de dados

Crie um banco PostgreSQL chamado `savepoint_db` ou configure outro banco por meio de `DB_URL`.

Configure as variáveis de ambiente necessárias antes de iniciar a aplicação.

Exemplo de configuração local no PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/savepoint_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="SUA_SENHA"
$env:STEAM_API_KEY="SUA_CHAVE_STEAM"
$env:SAVEPOINT_JWT_SECRET="SEU_SEGREDO_BASE64"
$env:STEAM_AUTH_REALM="http://localhost:8080"
$env:STEAM_AUTH_RETURN_URL="http://localhost:8080/api/steam/auth/callback"
$env:PORT="8080"
```

O segredo JWT deve ser uma chave Base64 compatível com o algoritmo de assinatura utilizado pela aplicação.

### 3. Execute os testes

No Windows:

```powershell
.\mvnw.cmd test
```

No Linux ou macOS:

```bash
./mvnw test
```

### 4. Execute a aplicação

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A API estará disponível em:

```text
http://localhost:8080
```

## Testes automatizados

O projeto possui testes automatizados para validar componentes importantes da aplicação.

| Classe de teste | Testes |
|---|---:|
| `SavepointApiApplicationTests` | 1 |
| `GlobalExceptionHandlerTest` | 4 |
| `AuthCodeServiceTest` | 8 |
| `JwtServiceTest` | 9 |
| `SteamNonceValidatorTest` | 8 |
| `SteamStateServiceTest` | 8 |
| **Total** | **38** |

**Última execução verificada:**

- 38 testes executados.
- 0 falhas.
- 0 erros.
- 0 testes ignorados.
- Resultado: `BUILD SUCCESS`.

Os testes contemplam geração e consumo de códigos temporários, validação de JWT, proteção contra reutilização de Nonce e State, concorrência e tratamento de exceções.

## Docker

O projeto possui um `Dockerfile` com build em múltiplos estágios.

- Estágio de build utilizando Maven 3.9 e Eclipse Temurin 21.
- Estágio de execução utilizando Eclipse Temurin 21 JRE.
- Execução com usuário não privilegiado.
- Porta 8080 exposta.
- Testes ignorados durante a etapa de empacotamento da imagem.

Para construir a imagem:

```bash
docker build -t savepoint-api .
```

Para executar:

```bash
docker run -p 8080:8080 --env-file .env savepoint-api
```

O arquivo `.env` deve conter as variáveis necessárias para a execução e não deve ser enviado ao GitHub.

## Deploy

A API está hospedada no Render:

**URL de produção:**

https://savepoint-api-tif2.onrender.com

Endpoints de verificação:

- Raiz: https://savepoint-api-tif2.onrender.com/
- Health check: https://savepoint-api-tif2.onrender.com/api/health

As configurações de produção são fornecidas por variáveis de ambiente na plataforma de hospedagem.

## Integração com o aplicativo Android

O SavePoint-API é integrado ao aplicativo Android SavePoint, desenvolvido com Kotlin e Jetpack Compose.

Repositório do aplicativo:

https://github.com/jesmuniz/SavePoint

A comunicação entre o aplicativo e a API permite realizar a autenticação pela Steam, receber e armazenar o token JWT e consultar os jogos da conta autenticada.

## Observações técnicas

- Os códigos temporários de autenticação possuem validade de 60 segundos e são armazenados em memória.
- Os valores de State são armazenados na sessão HTTP e possuem validade de 5 minutos.
- Os Nonces utilizados são armazenados em memória para impedir reutilização.
- Os mecanismos temporários armazenados em memória são perdidos quando a aplicação é reiniciada.
- A autenticação utiliza sessões HTTP para o fluxo Steam OpenID; portanto, a aplicação não deve ser descrita como totalmente stateless.
- O Hibernate está configurado com `ddl-auto=update`.

## Licença

Este projeto foi desenvolvido no contexto acadêmico do curso de Ciência da Computação do UNASP.
