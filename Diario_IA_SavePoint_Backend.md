# Diário de IA — SavePoint (Backend)

**Projeto:** SavePoint  
**Módulo:** Backend — Java, Spring Boot, PostgreSQL e integração com a Steam

> Registro separado das consultas relacionadas ao backend. As entradas abaixo priorizam dúvidas e problemas que aparecem no histórico e alterações efetivamente realizadas. O planejamento de melhorias futuras não foi registrado como implementação concluída.

---

## 1. Configuração e estrutura inicial do backend

### O que eu perguntei
> “Para o desenvolvimento do backend Spring Boot do SavePoint, escolho: unsure. Vamos começar a configuração passo a passo.”

Durante a configuração, também perguntei:

> “uma dúvida isolada, esse ‘br.unasp’ se eu quiser levar esse app pra fora da faculdade, teria que mudar esse nome? e seria dificil fazer isso?”

### O que ela respondeu
A IA orientou a criação do projeto pelo Spring Initializr, com Java e Maven, e explicou a função do identificador de pacote. Também discutiu a possibilidade de o SavePoint se tornar um produto independente da faculdade e a conveniência de escolher uma identidade técnica que não ficasse vinculada à instituição.

### O que estava errado ou que eu não entendi
No início, ainda não estava definido como estruturar o backend nem qual identificador usar pensando na continuidade do projeto fora do contexto acadêmico. Também era necessário separar o nome comercial do aplicativo do identificador técnico utilizado no projeto.

### O que eu mudei e por quê
Foi criado o projeto Spring Boot com Java 21 e Maven, utilizando o identificador `com.savepointbase` no backend. A escolha foi feita para não atrelar o pacote do backend ao domínio acadêmico `br.unasp`. O projeto foi aberto no IntelliJ e as dependências foram carregadas.

---

## 2. Persistência dos usuários com PostgreSQL e JPA

### O que eu perguntei
Durante a implementação, aceitei seguir com a persistência dos usuários usando PostgreSQL e Spring Data JPA:

> “vamos sim”

A etapa foi iniciada após a proposta de criar um modelo de usuário associado ao Steam ID.

### O que ela respondeu
A IA explicou que o backend precisaria manter seus próprios registros de usuários, sem armazenar a senha da Steam. Foi proposta uma entidade com identificador interno, Steam ID e datas de criação e atualização, além do uso de Spring Data JPA para acessar o PostgreSQL.

### O que estava errado ou que eu não entendi
A autenticação pela Steam, sozinha, não criaria uma estrutura própria de usuários no SavePoint. Era necessário persistir a associação entre a conta Steam e o usuário interno para que o sistema pudesse reconhecer a conta nas próximas autenticações.

### O que eu mudei e por quê
Instalei e configurei o PostgreSQL, criei o banco `savepoint_db` e adicionei as dependências de Spring Data JPA e do driver PostgreSQL ao `pom.xml`. Também foram implementadas as estruturas de usuário, repositório e serviço para localizar ou criar um usuário pelo Steam ID. Nos testes, a aplicação conectou ao banco e retornou os dados do usuário persistido.

---

## 3. Autenticação Steam, JWT e testes das rotas protegidas

### O que eu perguntei
Durante os testes de autenticação, perguntei:

> “como faço pra abrir o postman”

Depois, ao testar a consulta de usuário, apresentei respostas HTTP `403` e `401` e solicitei orientação para executar corretamente a requisição com o cabeçalho de autorização.

### O que ela respondeu
A IA orientou a testar os endpoints pelo PowerShell com `Invoke-RestMethod`, incluindo o envio do cabeçalho `Authorization: Bearer <token>`. Também explicou a diferença entre acessar uma rota sem autenticação e realizar a requisição com um token válido.

### O que estava errado ou que eu não entendi
Os testes iniciais não estavam sendo executados com a configuração de autorização esperada. Uma rota protegida não deveria responder como uma rota pública; era necessário enviar o JWT no cabeçalho correto. Também foi preciso distinguir os erros de autorização das falhas de comunicação com a API.

### O que eu mudei e por quê
Foi implementado o fluxo de autenticação Steam OpenID, incluindo o início do login e o callback. O backend passou a validar o retorno da Steam, extrair o Steam ID e localizar ou criar o usuário no PostgreSQL. Em seguida, foi implementada a troca de um código temporário pelo JWT no endpoint `/api/auth/exchange`, com regras de acesso configuradas no Spring Security e validação do token nas rotas protegidas.

Nos testes, a rota protegida sem token retornou `401`, enquanto a consulta com token válido retornou `200`. Também foram corrigidos os testes de `SteamStateServiceTest`, que passaram após os ajustes. O fluxo foi posteriormente integrado ao aplicativo Android.

---

## Observação sobre infraestrutura

Durante o desenvolvimento e os testes de integração, o backend local foi exposto temporariamente por meio do Cloudflare Quick Tunnel, encaminhando o tráfego HTTPS para a aplicação Spring Boot na porta `8080`. Como o endereço do Quick Tunnel pode mudar quando um novo túnel é iniciado, foi necessário atualizar as URLs correspondentes no backend e no Android.

Essa solução foi utilizada para os testes de integração; não deve ser descrita como uma infraestrutura permanente de produção. A melhoria da hospedagem e da duração da sessão foi discutida como etapa futura, mas não deve ser considerada concluída apenas por ter sido planejada.
