# Governança e Orquestração de Agentes — Equipe Lucas Menezes (`docs/team-lucas.md`)

> [!IMPORTANT]
> Este arquivo (`docs/team-lucas.md`, antigo `.agents.md`) é o **arquivo de orquestração pertencente exclusivamente a Lucas Menezes e seus agentes**, definindo o processo de execução, o controle de papéis, o monitoramento contínuo via `repo-guardian` e a evolução progressiva para MVP total.
> - Convenções técnicas compartilhadas do monorepo: [tcghub/AGENTS.md](../tcghub/AGENTS.md)
> - Orquestração das equipes paralelas: [docs/team-ricardo.md](team-ricardo.md) | [docs/team-thiago.md](team-thiago.md)

---

## 1. Visão Geral, Equipe e Escopo de Lucas Menezes

### 1.1 Integrantes e Distribuição de Funcionalidades (12 no Total)
O projeto completo exige funcionalidades **completas** (operações de escrita, validação, regras de negócio e consulta — nunca apenas leitura), persistência em banco de dados relacional e interface web.

| Integrante | Escopo / Área | Funcionalidades | Subdomínios | Padrão GoF Exclusivo | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Lucas Menezes** | Comunidade e interação | 1. Perfil e amigos (`F001`)<br>2. Decks favoritos (`F002`)<br>3. Avaliação de cartas (`F003`)<br>4. Abertura preferida do anime One Piece (`F004` + `adm/F001`) | `comunidade` + `adm` | **Proxy** *(exclusivo)* | **100% Concluído (`92/92` BDD reais)** — em manutenção evolutiva rumo ao MVP total |
| **Ricardo Freitas** | Compras e organização de cartas | 1. Minha coleção<br>2. Comprar produto<br>3. Recomendação de cartas<br>4. Wishlist | `comunidade` (1) e `loja` (2–4) | **Observer** *(exclusivo)* | Pronto para implementação fatiada ([team-ricardo.md](team-ricardo.md)) |
| **Thiago Medeiros** | Operação comercial e notificações | 1. Gestão do catálogo<br>2. Gestão de pedidos<br>3. Dashboard de vendas<br>4. Avise-me | `adm` | **1 padrão reservado** (`Strategy`, `Decorator` ou `Iterator`) | Pronto para implementação fatiada ([team-thiago.md](team-thiago.md)) |
| **Camada Compartilhada** | Fluxos estruturais D5 | Superclasses de serviço, consulta e persistência | `dominio-compartilhado`, `aplicacao`, `infraestrutura` | **Template Method** *(exclusivo transversal)* | Ativo |

### 1.2 Entregas Concluídas de Lucas Menezes (`92/92` Cenários BDD Reais)
1. **Etapa 3.1 — `comunidade / F001 — Perfil e amigos`** (+ Autenticação e Cadastro reais em `USR_USUARIO_CONTA`): `26/26` cenários em [perfil-e-amigos.feature](../tcghub/dominio-comunidade/src/test/resources/features/perfil-e-amigos.feature) — `PerfilComunitarioVisibilidadeProxy`.
2. **Etapa 3.2 — `comunidade / F002 — Decks favoritos`**: `15/15` cenários em [decks-favoritos.feature](../tcghub/dominio-comunidade/src/test/resources/features/decks-favoritos.feature) — `CatalogoDeckProxy`.
3. **Etapa 3.3 — `adm / F001` + `comunidade / F004 — Abertura preferida do anime One Piece`**: `19/19` em [abertura.feature](../tcghub/dominio-adm/src/test/resources/features/abertura.feature) + `16/16` em [abertura-preferida.feature](../tcghub/dominio-comunidade/src/test/resources/features/abertura-preferida.feature) — `AberturaPreferidaPrivacidadeProxy`.
4. **Etapa 3.4 — `comunidade / F003 — Avaliação de cartas`**: `16/16` cenários em [avaliacao-de-cartas.feature](../tcghub/dominio-comunidade/src/test/resources/features/avaliacao-de-cartas.feature) — `AvaliacaoElegibilidadeProxy` (com `RN005` via colaboração síncrona direta, **zero `Observer`**).

---

## 2. Stack Tecnológica Obrigatória

- **Linguagem e Runtime**: Java 25
- **Backend / Framework**: Spring Boot `4.1.1` + Framework D5 (`1.0.0-SNAPSHOT`)
- **Persistência**: JPA / ORM com **PostgreSQL** (Docker em `tcghub/compose.yaml`) e **H2** (testes `@DataJpaTest`), modelado em DBML `10.1.1`
- **Frontend** (`/frontend/`, standalone e desacoplado do reator Maven `tcghub/`): React `19.3.0` + **Vite** (`8.3.0`, porta padrão `5173`) + **Tailwind CSS v4** (Design System Stitch *Nautical Blue & White Marketplace*, projeto `18247718655827442438`, tokens em `src/styles/tokens.css`, sem Bootstrap e sem Angular) + **TanStack Query** (`5.104.0`) + **React Router** (`8.5.0`) + **Zustand** + React Hook Form (`7.90.0`). **Fidelidade visual obrigatória** às telas de [docs/requisitos/TCGHub_Funcionalidades_Lucas.docx](requisitos/TCGHub_Funcionalidades_Lucas.docx) e ao match correspondente no Stitch.
- **Autenticação e Cadastro Reais**: `USR_USUARIO_CONTA` (`POST /backend/autenticacao/cadastro` criando conta com hash de senha + `PerfilComunitario` automático; login em `POST /backend/autenticacao` por usuário ou e-mail)
- **APIs Externas Oficiais**:
  - **One Piece TCG API (`https://optcgapi.com`)**: cartas e decks (`/api/sets/card/{card_set_id}/`, `/api/allSetCards/`, `/api/allDecks/`, `/api/decks/{st_id}/`)
  - **AnimeThemes API (`https://api.animethemes.moe`)**: aberturas de One Piece (`/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos,images`)
- **Modelagem & Qualidade**: Context Mapper `6.12.0` (`.cml`), DBML `10.1.1` (`.dbml`), Cucumber `7.34.8`, Mockito `5.23.0`, JSpecify `1.0` (`@NullMarked` em todos os pacotes)
- **Idioma**: Português do Brasil em toda documentação, modelos, código, testes e comentários; **mensagens de commit em inglês** no padrão **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`, `build:`, `ci:`).

---

## 3. Arquitetura: Clean Architecture + DDD (4 Níveis) e Grafo Acíclico

1. **DDD Preliminar**: [Linguagem Onipresente](linguagem-onipresente/README.md), [User Story Map](user-story-map/README.md) e [Protótipos Stitch](prototipos/README.md).
2. **DDD Estratégico**: Subdomínios (`adm`, `comunidade`, `loja`, `compartilhado`) em grafo estritamente acíclico: `loja -> comunidade -> adm -> compartilhado`.
   - `dominio-adm` nunca depende de `dominio-comunidade` nem de `dominio-loja`.
   - `dominio-comunidade` nunca depende de `dominio-loja` (integrações intercontextos via SPIs e projeções locais como `CompraVerificada`).
3. **DDD Tático**: Agregados ricos (`IAgregado`, 1 raiz por agregado), Objetos de Valor, Serviços de Domínio (`AgregadoServicoAbstrato`) e SPIs (`IAgregadoRepositorio`), **sem anotações Spring** nos módulos `dominio-*`.
4. **DDD Operacional**: CQRS em `aplicacao`, JPA/adapters em `infraestrutura`, BFF REST em `ui-backend` (sem `@Transactional` manual em controladores), apresentação React em `/frontend/` e programação defensiva ([programar-defensivamente](../tcghub/.agents/skills/programar-defensivamente/SKILL.md)).

---

## 4. Trava Rígida de Padrões de Projeto GoF

1. **SOMENTE 1 padrão GoF exclusivo por integrante** e **ZERO repetição**.
2. **Lucas Menezes**: **`Proxy`** exclusivo (`PerfilComunitarioVisibilidadeProxy`, `CatalogoDeckProxy`, `AvaliacaoElegibilidadeProxy`, `AberturaPreferidaPrivacidadeProxy`).
3. **PROIBIDO para Lucas**: `Observer` (exclusivo de Ricardo Freitas), `@EventListener` / `ApplicationEventPublisher` simulando Observer, `Template Method` individual (exclusivo transversal do D5) e o padrão reservado de Thiago Medeiros.

---

## 5. Workflow Obrigatório de 5 Etapas (por Funcionalidade ou Adaptação)

> [!IMPORTANT]
> **GATE OBRIGATÓRIO DE CONFIRMAÇÃO COM O USUÁRIO**: Antes de iniciar o planejamento (Etapa 1) de qualquer nova funcionalidade ou grande refatoração manual, solicitar confirmação explícita do usuário. (No modo agendado do `repo-guardian`, executar automaticamente apenas quando houver impacto confirmado ou substituição concreta de mock por integração real dos colegas.)

| Etapa | Fase | Agentes Responsáveis | Entregas e Skills |
| :--- | :--- | :--- | :--- |
| **1** | **Planejar** | `Architect` + `Designer` | Plano técnico (`docs/plans/`), RNs (`tcghub/docs/S/funcionalidades/`), CML, DBML, Linguagem Onipresente, User Story Map e Protótipos Stitch. |
| **2** | **Validar planejamento** | `Supervisor` | Auditoria de rastreabilidade (`RNs ↔ .feature ↔ CML ↔ DBML`), trava GoF, grafo acíclico, D5 e relatório em `docs/reports/`. |
| **3** | **Implementar** | `Backend Developer` + `Frontend Developer` | Domínio D5 (`dominio-S`), Step Definitions + Mockito, `aplicacao`, `infraestrutura` (JPA + `@DataJpaTest`), `ui-backend` (REST + `@SpringBootTest`) e `/frontend/` (React + Vitest + build). |
| **4** | **Validar cenários BDD no Cucumber** | `QA Engineer` | Execução dos cenários Cucumber (`92/92` Lucas + dry-run global), testes backend/frontend e smoke test no Docker/Vite. |
| **5** | **Auditar conformidade e relatar** | `Supervisor` + `Repo-Guardian` | Auditoria final, relatório em `docs/reports/`, log de IA em `docs/ai-interactions/` e commits pequenos Conventional Commits em inglês (**sem `git push`**). |

---

## 6. Repo Guardian Contínuo e Evolução para MVP Total

- **Monitoramento agendado**: automação **`Repo Guardian — Monitoramento TCGHub`** executando a cada **1 hora das 08:00 às 22:00** (`America/Recife`) até **07/12/2026** conforme [.agents/skills/repo-guardian/SKILL.md](../.agents/skills/repo-guardian/SKILL.md).
- **Remoção progressiva de mocks e atalhos demonstrativos** (conforme Ricardo e Thiago entregam seus módulos):
  - Remover atalhos **"Acesso Rápido (Demonstração)"** de `frontend/src/features/auth/pages/LoginPage.tsx` assim que o fluxo de contas reais do MVP estiver consolidado entre todas as áreas.
  - Conectar `IColecaoCartaConsulta` (`F001`) à **Minha Coleção** real de Ricardo e ao catálogo oficial de Thiago.
  - Conectar `ICatalogoDeckConsulta` / `CatalogoDeckProxy` (`F002`) ao módulo real de **Decks / Catálogo** de Thiago (mantendo `Proxy` e zero acoplamento ao banco de `loja`).
  - Conectar `CompraVerificada` (`F003`) aos **Pedidos / Pagamento / Reembolso** reais de Ricardo/Thiago (mantendo **zero `Observer`** no código de Lucas) e remover o painel demonstrativo de simulação manual em `CardReviewDetailPage.tsx` e os endpoints provisórios correspondentes.
- **Regras inflexíveis de Git e Docker**:
  - Commits atômicos em inglês (Conventional Commits); nunca commitar `target/`, `node_modules/`, `dist/`, `.env` ou `.DS_Store`.
  - **NUNCA** executar `git push` sem pedido explícito do usuário.
  - **NUNCA** executar `docker compose down` sem pedido explícito; manter `tcghub/compose.yaml` saudável (`up -d --build --wait`).

---

## 7. Mapa de Skills (Raiz `.agents/skills/`) e Execução Local

- **Skills de Papéis**: [architect](../.agents/skills/architect/SKILL.md), [designer](../.agents/skills/designer/SKILL.md), [backend-developer](../.agents/skills/backend-developer/SKILL.md), [frontend-developer](../.agents/skills/frontend-developer/SKILL.md), [qa-engineer](../.agents/skills/qa-engineer/SKILL.md), [supervisor](../.agents/skills/supervisor/SKILL.md), [repo-guardian](../.agents/skills/repo-guardian/SKILL.md).
- **Ambiente local**:
  - Backend + PostgreSQL: `docker compose -f tcghub/compose.yaml up -d --build --wait`
  - Frontend standalone: `cd frontend && pnpm dev` (porta `5173`)
  - Testes BDD: `cd tcghub && mvn test -pl dominio-adm,dominio-comunidade,dominio-loja`
  - Testes/build Frontend: `cd frontend && pnpm test && pnpm build`
