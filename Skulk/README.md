# Skulk

> **Fluxo inteligente, TCC em sincronia.**
> Plataforma web para organizar o Trabalho de Conclusão de Curso: calendário compartilhado, versionamento de arquivos, chat com o orientador e acompanhamento do progresso dos grupos.

Este repositório contém o **front-end** do Skulk (HTML, CSS e JavaScript puros, sem build). Ele consome uma API REST + WebSocket que **não** faz parte deste repositório.

## O problema

Muitas instituições ainda controlam a orientação de TCC com planilhas e e-mails, o que causa:

- **Prazos perdidos**: não há lembretes centralizados para entregas parciais.
- **Versões desorganizadas**: o orientador recebe várias versões do mesmo documento por e-mail.
- **Falta de visibilidade**: a instituição não enxerga o andamento dos projetos em tempo real.

## Funcionalidades

| Página | O que faz |
| --- | --- |
| **Landing page** (`pages/ladingPage.html`) | Apresentação do produto, com links para cadastro e login. |
| **Cadastro e login** (`pages/auth/`) | Cadastro por perfil (aluno, professor ou instituição). O aluno e o professor escolhem a instituição por busca. |
| **Página inicial** (`pages/dashboard.html`) | Resumo com estatísticas (entregas, grupos, mensagens), a semana do usuário e as próximas entregas. |
| **Grupos** (`pages/group.html`) | Lista dos grupos do usuário, criação de grupo e entrada por código da sala. |
| **TCC** (`pages/tcc.html`) | Página de cada grupo: atalhos (arquivos, chat, calendário), código de convite, tarefas, mural de recados com notas coloridas e lista de membros. |
| **Arquivos** (`pages/files.html`) | Upload de arquivos para grupos ou pessoas, histórico de versões e visualizador no navegador (usa SheetJS, JSZip e Mammoth para planilhas, ZIPs e `.docx`). |
| **Calendário** (`pages/calendar.html`) | Visão mensal e semanal dos eventos e entregas (issues), pessoais ou do grupo. |
| **Conversas** (`pages/chat.html`) | Chat em tempo real, privado ou em grupo, via STOMP sobre WebSocket. |
| **Pesquisa** (`pages/search.html`) | Busca de usuários e grupos. |
| **Perfil** (`pages/profile.html`) | Visualização e edição de perfil de aluno, professor ou instituição, com foto. |
| **Painel administrativo** (`admin/`) | Área restrita ao perfil `ADMIN`, com ferramentas para popular e testar a API (gera dados fictícios e envia requisições a um endpoint informado). |

### Perfis de usuário

`STUDENT`, `TEACHER`, `INSTITUTE` e `ADMIN`. A autenticação usa cookies de sessão (`credentials: "include"`). Cada página privada chama `GET /users/me` ao carregar (e a cada 15 minutos) e redireciona para o login se a sessão não for válida.

## Tecnologias

- HTML5, CSS3 e JavaScript (ES Modules), sem framework e sem etapa de build
- [`@stomp/stompjs`](https://github.com/stomp-js/stompjs) 7.0.0 (carregado via jsDelivr) para o chat em tempo real
- [SheetJS](https://sheetjs.com/), [JSZip](https://stuk.github.io/jszip/) e [Mammoth](https://github.com/mwilliamson/mammoth.js) (via CDN) para visualizar arquivos
- Fontes Bebas Neue e Montserrat (Google Fonts)

## Estrutura do projeto

```
skulk/
├── admin/                 # Painel administrativo e seu login
│   ├── adm.html / adm.js / adm.css
│   └── login/
├── assets/
│   ├── css/               # Um estilo por página + common/ (base, menu, caixas de mensagem)
│   ├── js/                # Um script por página + common/ (rotas protegidas, menu, mensagens) e auth/
│   └── images/            # Ícones e imagens (SVG/PNG) agrupados por tela
├── pages/
│   ├── auth/              # login.html e subscribe.html
│   ├── common/menu.html   # Menu lateral, carregado dinamicamente nas páginas privadas
│   └── *.html             # dashboard, group, tcc, files, calendar, chat, search, profile, landing page
└── LICENSE
```

## Como rodar

### Pré-requisitos

- Um navegador moderno
- Qualquer servidor de arquivos estáticos (Node.js, Python, extensão Live Server do VS Code etc.)
- A API do Skulk rodando em `http://127.0.0.1:8080/api/v1`

### Passo a passo

1. Clone o repositório:
   ```bash
   git clone https://github.com/RapolleN/skulk.git
   cd skulk
   ```
2. Sirva a **raiz** do projeto como site estático. Isso é obrigatório, porque o código usa caminhos absolutos como `/pages/common/menu.html`:
   ```bash
   # com Python
   python3 -m http.server 5500

   # ou com Node.js
   npx serve -l 5500 .
   ```
3. Abra `http://127.0.0.1:5500/pages/ladingPage.html`.

### Configurando a API

A URL da API fica em um único lugar, `assets/js/common/commonScript.js`:

```js
export const urlApi = "http://127.0.0.1:8080/api/v1";
```

Altere esse valor para apontar para outro ambiente. O endereço do WebSocket do chat é derivado dele (`ws://<host>:<porta>/livechat`).

Como o front-end usa cookies de sessão entre origens diferentes, o back-end precisa permitir a origem do front (CORS com credenciais).

## Endpoints consumidos

Todos relativos a `urlApi`.

| Área | Endpoints |
| --- | --- |
| Autenticação | `/auth/subscribe`, `/auth/logout`, `/auth/institutes`, `/users/me` |
| Usuários e perfis | `/users`, `/users/{url}`, `/users/{url}/picture`, `/students/...`, `/teachers/...`, `/institutes/...` |
| Grupos | `/groups`, `/groups/user`, `/groups/search`, `/groups/join`, `/groups/tcc`, `/groups/{code}/members`, `/groups/removeMember`, `/groups/{code}/picture`, `/groups/contacts` |
| Tarefas e notas | `/groups/task`, `/groups/tasks`, `/groups/note`, `/groups/notes` (com `canEdit`, `canDelete` e `modifyStatus`) |
| Arquivos | `/files/upload`, `/files/filesByUrl`, `/files/getInfo`, `/files/getVersions`, `/files/searchByCodeAndVersion`, `/files/groupsAndUsers` |
| Calendário | `/issues`, `/issues/events` |
| Chat | `/chat`, `/chat/conversations` e WebSocket STOMP em `/livechat` |

No chat, o cliente assina `/user/queue/messages` e `/user/queue/errors`, e envia para `/app/chat.send` (conversa privada) e `/app/chat.group.send` (grupo).

## Status do projeto

Versão inicial (v1) em desenvolvimento. Pontos ainda em aberto:

- A seção "Funcionalidades" da landing page ainda tem texto provisório.
- Os filtros da página de arquivos foram retirados do escopo.

## Autores

Desenvolvido por [RapolleN](https://github.com/RapolleN) e RapovaraT.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.