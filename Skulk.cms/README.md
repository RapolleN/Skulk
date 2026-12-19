# Skulk CMS

> API back-end do **Skulk**, plataforma para organizar o Trabalho de Conclusão de Curso (TCC): grupos, tarefas, mural de recados, arquivos versionados, calendário e chat em tempo real entre alunos, orientadores e instituições.

Este repositório contém o servidor (REST + WebSocket). O front-end fica em [RapolleN/skulk](https://github.com/RapolleN/skulk).

## Tecnologias

- Java 21 (compilado com `--enable-preview`)
- Spring Boot 4.0.5: Web MVC, Data JPA, Security, Validation, WebSocket e Actuator
- MariaDB (driver MariaDB e MySQL no classpath)
- Flyway para as migrações do banco
- JWT (jjwt) com o token guardado em cookie `HttpOnly`
- STOMP sobre WebSocket para o chat
- Lombok
- Maven (wrapper incluso: `mvnw` / `mvnw.cmd`)

## Funcionalidades

- **Autenticação**: cadastro, login e logout por cookie JWT; login separado para administradores (`/auth/loginadm`).
- **Perfis**: `STUDENT`, `TEACHER`, `INSTITUTE` e `ADMIN`, com dados específicos de cada tipo (RA e curso, matrícula e área, CNPJ e endereço) e foto de perfil.
- **Grupos de TCC**: criação, código de sala de 8 caracteres, entrada por código, convites (pendente, aceito ou rejeitado), saída, remoção de membros pelo líder e foto do grupo.
- **Tarefas e mural**: tarefas marcadas ou não e notas coloridas (amarelo, azul, vermelho, verde, rosa, branco e laranja), com verificação de quem pode editar ou apagar.
- **Arquivos**: upload para um grupo ou para uma pessoa, com controle de versões e hash SHA-256 de cada arquivo.
- **Calendário**: eventos e entregas (issues) com cor e visibilidade (`FORALL`, `GROUP` ou `TEACHERS`).
- **Chat**: mensagens privadas e de grupo em tempo real, com histórico via REST.
- **Privacidade**: o e-mail é guardado criptografado, com um hash separado para buscas, e a senha é guardada com hash.

## Arquitetura

Organizada em camadas, no estilo hexagonal (portas e adaptadores):

```
src/main/java/com/skulk/cms/
├── adapter/
│   ├── api/             # Controllers REST e do WebSocket, tratamento global de exceções
│   ├── configuration/   # Security, CORS, WebSocket, criptografia, arquivos estáticos
│   ├── persistence/     # Adaptadores, entidades JPA, repositórios e mappers
│   └── security/        # Filtro JWT, UserDetailsService, criptografia, handshake do WebSocket
├── application/
│   ├── dto/             # Objetos de entrada e saída por área
│   └── usecase/         # Regras de aplicação (auth, grupos, arquivos, chat, calendário...)
├── domain/
│   ├── entity/          # Modelos de domínio
│   ├── repository/      # Portas (interfaces) de persistência
│   ├── exceptions/
│   └── util/            # Gerador de códigos e enums
└── infrastructure/
    └── persistence/specification/   # Filtros dinâmicos (JPA Specifications)
```

O esquema do banco está em `src/main/resources/db/migration/V0001__Crating_Tables.sql`. As tabelas são `user`, `student`, `teacher`, `institute`, `group_tcc`, `group_user`, `group_invite`, `task`, `note`, `file`, `issue` e `message`.

## Como rodar

### Pré-requisitos

- JDK 21
- MariaDB (ou MySQL) rodando em `localhost:3306`

### Configuração

Os valores padrão ficam em `src/main/resources/application.properties`:

| Propriedade | Padrão | Observação |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:mariadb://localhost:3306/db_skulk?createDatabaseIfNotExist=true&serverTimezone=UTC` | O banco é criado se não existir. |
| `spring.datasource.username` / `password` | `dev` / `dev_user_access` | Crie esse usuário no banco ou altere os valores. |
| `jwt.secret` | valor de exemplo | **Troque em produção** (mínimo de 32 caracteres). |
| `jwt.expiration-ms` | `86400000` | 24 horas. |
| `application.security.encrypt.password` / `salt` | `defaultEncryptKey` / `a1b2c3d4` | **Troque em produção.** Alterar depois impede a leitura dos e-mails já cadastrados. |
| `spring.servlet.multipart.max-file-size` | `100MB` | Tamanho máximo de upload. |

### Subindo o servidor

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

O Flyway aplica as migrações na primeira execução. A API fica em `http://localhost:8080/api/v1`, e o WebSocket em `ws://localhost:8080/livechat`.

Para gerar o `.jar`:

```bash
./mvnw clean package
java --enable-preview -jar target/skulk.cms-0.0.1-SNAPSHOT.jar
```

### Testes

```bash
./mvnw test
```

Por enquanto existe apenas o teste de carga de contexto (`ApplicationTests`).

### Front-end e CORS

O CORS e o WebSocket só aceitam as origens `http://127.0.0.1:5500` e `http://localhost:5500` (porta padrão do Live Server). Para usar outra origem, altere `SecurityConfig` e `WebSocketConfig`.

### Uploads

Arquivos enviados são salvos na pasta `./uploads` (`uploads/files` e `uploads/profile`) e servidos em `/uploads/**` para usuários autenticados.

## API

Prefixo: `/api/v1`. Todas as rotas exigem autenticação, exceto `/auth/**`.

| Recurso | Rotas principais |
| --- | --- |
| **Auth** | `POST /auth/login`, `POST /auth/loginadm`, `POST /auth/logout`, `POST /auth/subscribe` |
| **Usuários** | `GET /users/me`, `GET /users/{url}`, `GET /users`, `POST /users`, `PUT /users/{url}`, `DELETE /users/{url}`, `POST /users/{url}/picture` |
| **Alunos, professores e instituições** | `/students`, `/teachers`, `/institutes`, cada um com CRUD, busca por usuário (`/user/{url}`) e por identificador próprio (RA, matrícula, CNPJ); `GET /institutes/name?name=` busca por nome |
| **Grupos** | `GET/POST /groups`, `GET /groups/{code}`, `/groups/user`, `/groups/search`, `/groups/{code}/members`, `PUT /groups/join`, `DELETE /groups/exit`, `/removeMember`, `/delete`, `PUT /groups/{code}/picture` |
| **Convites** | `GET /groups/invite`, `/invite/pending`, `POST /groups/invite/send`, `PUT /groups/invite/respond` |
| **Tarefas** | `/groups/task`, `/groups/tasks`, `PUT /groups/task/{id}/modifyStatus`, `GET /groups/task/{id}/canEdit` |
| **Notas** | `/groups/note`, `/groups/notes`, `GET /groups/note/{id}/canDelete` |
| **Arquivos** | `POST /files/upload`, `/files/filesByUrl`, `/files/getInfo`, `/files/getVersions`, `/files/searchByCodeAndVersion`, `/files/groupsAndUsers`, CRUD em `/files` |
| **Calendário** | `/issues` (CRUD), `/issues/events`, `/issues/group/{groupId}`, `/issues/author/{authorId}` |
| **Chat (REST)** | `GET /chat/conversations`, `/chat/messages`, `/chat/groups/{groupCode}/messages`, `/chat/contacts/{userUrl}` |

### Chat em tempo real (STOMP)

| Direção | Destino |
| --- | --- |
| Conexão | `ws://localhost:8080/livechat` |
| Enviar mensagem privada | `/app/chat.send` |
| Enviar mensagem de grupo | `/app/chat.group.send` |
| Receber mensagens | `/user/queue/messages` |
| Receber erros | `/user/queue/errors` |

## Segurança

- Sessão sem estado (`STATELESS`). O JWT vai no cookie `token` (`HttpOnly`, `SameSite=Lax`, 24 horas).
- O cookie está com `secure(false)`, o que é adequado só para desenvolvimento. Em produção, use HTTPS e ative `secure`.
- O CSRF está desabilitado. Isso é comum em APIs com JWT, mas, como o token vai em cookie, vale reavaliar junto com a política de `SameSite`.
- **Antes de publicar**, troque `jwt.secret`, `application.security.encrypt.*` e as credenciais do banco, e tire os valores do `application.properties` (use variáveis de ambiente).

## Autores

Desenvolvido por [RapolleN](https://github.com/RapolleN) e RapovaraT.

## Licença

Ainda não há um arquivo de licença neste repositório. O front-end do projeto usa a licença MIT.