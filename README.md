# Skulk

> **Fluxo inteligente, TCC em sincronia.**
> Plataforma web para organizar o Trabalho de Conclusão de Curso (TCC): grupos, tarefas, mural de recados, arquivos versionados, calendário compartilhado e chat em tempo real entre alunos, orientadores e instituições.

## O problema

Muitas instituições ainda controlam a orientação de TCC com planilhas e e-mails, o que causa:

- **Prazos perdidos**: não há lembretes centralizados para entregas parciais.
- **Versões desorganizadas**: o orientador recebe várias versões do mesmo documento por e-mail.
- **Falta de visibilidade**: a instituição não enxerga o andamento dos projetos em tempo real.

## Visão geral

Este repositório reúne as duas partes do projeto:

| Pasta | O que é | Tecnologias | Documentação |
| --- | --- | --- | --- |
| [`Skulk/`](Skulk/) | Front-end (site estático, sem build) | HTML, CSS e JavaScript puros (ES Modules), STOMP.js | [README do front-end](Skulk/README.md) |
| [`Skulk.cms/`](Skulk.cms/) | Back-end (API REST + WebSocket) | Java 21, Spring Boot 4, MariaDB, Flyway, JWT | [README do back-end](Skulk.cms/README.md) |

```
.
├── Skulk/        # Front-end: páginas, estilos, scripts e painel administrativo
└── Skulk.cms/    # Back-end: API em arquitetura hexagonal (portas e adaptadores)
```

## Funcionalidades

- **Perfis**: aluno, professor, instituição e administrador, cada um com seus dados e foto de perfil.
- **Grupos de TCC**: criação, código de sala, convites, entrada por código e gestão de membros pelo líder.
- **Tarefas e mural**: tarefas do grupo e notas coloridas.
- **Arquivos**: upload para grupos ou pessoas, histórico de versões, hash SHA-256 e visualizador no navegador (planilhas, ZIPs e `.docx`).
- **Calendário**: eventos e entregas com visão mensal e semanal.
- **Chat**: conversas privadas e de grupo em tempo real.
- **Painel administrativo**: ferramentas para popular e testar a API.

## Como rodar

Você precisa subir o back-end e o front-end, nessa ordem.

### Pré-requisitos

- JDK 21
- MariaDB (ou MySQL) em `localhost:3306`
- Um servidor de arquivos estáticos (Python, Node.js ou a extensão Live Server do VS Code)

### 1. Back-end

1. Abra `Skulk.cms/src/main/resources/application.properties` e preencha os valores marcados com `<!!!>`: usuário e senha do banco, `jwt.secret` (mínimo de 32 caracteres) e `application.security.encrypt.password` e `salt`.
2. Suba o servidor:
   ```bash
   cd Skulk.cms
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

O Flyway cria as tabelas na primeira execução. A API fica em `http://localhost:8080/api/v1` e o WebSocket do chat em `ws://localhost:8080/livechat`.

### 2. Front-end

Sirva a **raiz da pasta `Skulk/`** como site estático na porta **5500**. Isso é obrigatório, porque o código usa caminhos absolutos como `/pages/common/menu.html`, e o back-end só aceita as origens `http://127.0.0.1:5500` e `http://localhost:5500` (CORS e WebSocket).

```bash
cd Skulk
python3 -m http.server 5500
# ou: npx serve -l 5500 .
```

Abra `http://127.0.0.1:5500/pages/ladingPage.html`.

A URL da API fica em `Skulk/assets/js/common/commonScript.js` (`urlApi`). Se mudar a origem do front ou a porta, ajuste também `SecurityConfig` e `WebSocketConfig` no back-end.

## Segurança

Os valores padrão servem só para desenvolvimento. Antes de publicar, troque o segredo do JWT, a chave e o salt de criptografia e as credenciais do banco (de preferência por variáveis de ambiente), use HTTPS e ative a flag `secure` do cookie. Mais detalhes no [README do back-end](Skulk.cms/README.md#segurança).

## Status

Versão inicial (v1) em desenvolvimento. O back-end tem apenas o teste de carga de contexto, e a seção "Funcionalidades" da landing page ainda tem texto provisório.

## Autores

Desenvolvido por [RapolleN](https://github.com/RapolleN) e RapovaraT.

## Licença

O front-end é distribuído sob a licença MIT (veja [`Skulk/LICENSE`](Skulk/LICENSE)). O back-end ainda não tem arquivo de licença.