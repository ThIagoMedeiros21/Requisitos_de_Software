# Governança e Orquestração de Agentes — Equipe Thiago Medeiros (`docs/team-thiago.md`)

> [!IMPORTANT]
> Este arquivo (`docs/team-thiago.md`) é o **arquivo de orquestração pertencente exclusivamente a Thiago Medeiros e seus agentes**, estruturado para conduzir a implementação **funcionalidade por funcionalidade** das 4 entregas de Thiago no subdomínio **`adm`** do **TCGHub**, preservando o grafo acíclico, o trabalho já concluído de Lucas Menezes e o desenvolvimento paralelo de Ricardo Freitas.
> - Convenções técnicas compartilhadas do monorepo: [tcghub/AGENTS.md](../tcghub/AGENTS.md)
> - Orquestração das equipes paralelas: [docs/team-lucas.md](team-lucas.md) | [docs/team-ricardo.md](team-ricardo.md)

---

## 1. Escopo Exclusivo de Thiago Medeiros (4 Funcionalidades no Subdomínio `adm`)

Todas as 4 funcionalidades de Thiago estão **100% implementadas** (escrita, validações, regras de negócio, consulta, persistência relacional JPA, testes BDD Cucumber sem `@esqueleto` nem `PendingException` e interface administrativa/notificações React Stitch em `/frontend/`), integradas às demais 8 funcionalidades de Lucas Menezes e Ricardo Freitas (**12/12 funcionalidades completas**, **237 cenários / 254 execuções BDD** no monorepo).

| Ordem | Etapa | Funcionalidade | Subdomínio | Agregados `.cml` Modelados ([adm/projeto.cml](../tcghub/docs/adm/projeto.cml)) | Arquivo `.feature` & StepDefinitions | Cenários / Execuções BDD | Status |
| :---: | :---: | :--- | :---: | :--- | :--- | :---: | :---: |
| **1** | **T1** | **Gestão do catálogo** (`adm/F002`) | `adm` | `Admin`, `Colecao`, `Carta`, `Deck`, `Produto` | [gestao-do-catalogo.feature](../tcghub/dominio-adm/src/test/resources/features/gestao-do-catalogo.feature) / `GestaoDoCatalogoStepDefinitions.java` | **33 / 37** | **Implementado (100%)** |
| **2** | **T2** | **Gestão de pedidos** (`adm/F003`) | `adm` | `PedidoAdm`, `GestaoPedidoServico`, `PagamentoAdmServico`, `ConsultaVendaServico` | [gestao-de-pedidos.feature](../tcghub/dominio-adm/src/test/resources/features/gestao-de-pedidos.feature) / `GestaoDePedidosStepDefinitions.java` | **24 / 34** | **Implementado (100%)** |
| **3** | **T3** | **Dashboard de vendas** (`adm/F004`) | `adm` | `EventoNegocio`, `ProjecaoPedido`, `ProjecaoProduto`, `ProjecaoColecao`, `SnapshotDashboard` | [dashboard-de-vendas.feature](../tcghub/dominio-adm/src/test/resources/features/dashboard-de-vendas.feature) / `DashboardDeVendasStepDefinitions.java` | **19 / 20** | **Implementado (100%)** |
| **4** | **T4** | **Avise-me** (`adm/F005`) | `adm` | `ProdutoDisponibilidade`, `AvisoReposicao`, `LoteDisparo`, `Notificacao` | [avise-me.feature](../tcghub/dominio-adm/src/test/resources/features/avise-me.feature) / `AviseMeStepDefinitions.java` | **18 / 20** | **Implementado (100%)** |

> **Totais BDD:** **94 cenários / 111 execuções expandidas** de Thiago (`33/37` + `24/34` + `19/20` + `18/20`), somando **130 execuções** no módulo `dominio-adm` (com os `19` de `abertura.feature`) e **237 cenários / 254 execuções** no monorepo completo (`0 @esqueleto`, `0 PendingException`).

---

## 2. Trava Rígida de Padrões de Projeto GoF — **`Strategy` TRAVADO E IMPLEMENTADO**

1. **Padrão exclusivo de Thiago Medeiros: `Strategy`**, travado no [AGENTS.md da raiz](../AGENTS.md) e em [tcghub/AGENTS.md](../tcghub/AGENTS.md) e verificado pelos testes de conformidade em `dominio-adm`.
2. Famílias `Strategy` implementadas (1 família por funcionalidade, mesmo padrão em todas):
   | Funcionalidade | Interface `Strategy` | Implementações Concretas |
   | :--- | :--- | :--- |
   | Gestão do catálogo (`T1`) | `IValidacaoCategoriaProdutoStrategy` | `CartaAvulsaValidacaoStrategy`, `BoosterBoxValidacaoStrategy`, `DeckValidacaoStrategy` |
   | Gestão de pedidos (`T2`) | `IEncerramentoFinanceiroPedidoStrategy` | `CancelamentoPedidoStrategy`, `ReembolsoPedidoStrategy`, `EstornoPedidoStrategy` |
   | Dashboard de vendas (`T3`) | `IGranularidadeTemporalStrategy` | `PorDiaGranularidadeStrategy`, `PorSemanaGranularidadeStrategy` |
   | Avise-me (`T4`) | `ICanalNotificacaoStrategy` | `PlataformaCanalNotificacaoStrategy`, `EmailCanalNotificacaoStrategy`, `PushCanalNotificacaoStrategy` |
3. **Padrões ESTRITAMENTE BLOQUEADOS para Thiago Medeiros:**
   - **`Observer`** (exclusivo de **Ricardo Freitas** — **PROIBIDO** inclusive em `Dashboard de vendas` e `Avise-me`! Eventos de domínio são propagados por serviços/projeções explícitas sem padrão Observer).
   - **`Proxy`** (exclusivo de **Lucas Menezes** — **PROIBIDO**).
   - **`Template Method` individual** (exclusivo transversal das superclasses abstratas do framework D5).

---

## 3. Stack, Arquitetura D5, Grafo Acíclico e Artefatos Consolidados

- **Grafo Acíclico Crítico (`adm` é Upstream!)**:
  - `loja -> comunidade -> adm -> compartilhado`.
  - **`dominio-adm` NUNCA depende de `dominio-comunidade` nem de `dominio-loja`!**
  - Colaborações reversas utilizam SPIs definidas em `dominio-adm` com adapters implementados em `infraestrutura`.
- **Backend (`tcghub/`)**: Java 25, Spring Boot `4.1.1`, Framework D5 `1.0.0-SNAPSHOT`, JPA/ORM (**PostgreSQL** via Docker `tcghub/compose.yaml`, **H2** em `@DataJpaTest`), `@NullMarked` em **todos os pacotes**, Cucumber `7.34.8`, Mockito `5.23.0`, **zero Spring em `dominio-adm`**, **zero `@Transactional` manual** em controladores `ui-backend`, valores monetários em `BigDecimal`.
- **Artefatos Consolidados (`T1`–`T4`):**
  - Especificações funcionais: `tcghub/docs/adm/funcionalidades/F002.md` até `F005.md` (`F001.md` pertence às Aberturas de Lucas).
  - Modelo relacional em [tcghub/docs/adm/projeto.dbml](../tcghub/docs/adm/projeto.dbml) (`23` tabelas em `adm`, dentre **59 tabelas DBML ↔ 59 entidades JPA** com 59 prefixos únicos de 3 letras no monorepo).
  - Modelo Context Mapper em [tcghub/docs/adm/projeto.cml](../tcghub/docs/adm/projeto.cml) e visão unificada em [docs/context-mapper/README.md](context-mapper/README.md).
  - Glossário em [docs/linguagem-onipresente/README.md](linguagem-onipresente/README.md), User Story Map em [docs/user-story-map/README.md](user-story-map/README.md) e protótipos Stitch em [docs/prototipos/README.md](prototipos/README.md).
- **Frontend Standalone (`/frontend/`)**:
  - React `19.3.0` + Vite (`8.3.0`, porta `5173`, proxy `/backend` via `process.env.VITE_BACKEND_URL ?? 'http://localhost:18080'`) + Tailwind CSS v4 (**Design System Stitch *Nautical Blue & White Marketplace***, projeto `https://stitch.google.com/projects/18247718655827442438`, tokens em `frontend/src/styles/tokens.css`, **ZERO Bootstrap e ZERO Angular**) + TanStack Query + React Router + Zustand + React Hook Form.
  - **Fidelidade Visual Obrigatória às Telas do Documento**: telas implementadas em conformidade com [docs/requisitos/TCGHub_Funcionalidades_Thiago.pdf](requisitos/TCGHub_Funcionalidades_Thiago.pdf) e com o Design System Stitch.
  - Estrutura real de módulos e rotas em `frontend/src/routes/index.tsx`:
    - Administrativo (`frontend/src/features/adm/`, guarda `ADMINISTRADOR`): `catalog/` (`/adm/catalogo`), `orders/` (`/adm/pedidos`, `/adm/pedidos/:numero`), `dashboard/` (`/adm/dashboard`, `/adm/dashboard/snapshots`) e `aviseme/` (`/adm/avise-me`).
    - Cliente (`frontend/src/features/aviseme/`): central de notificações em `/notificacoes` e inscrição no Avise-me na página de produto (`/catalogo/:produtoId`).
- **Contratos Externos & Autenticação Real**:
  - Cartas e decks seguem contrato oficial `https://optcgapi.com` (`card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `market_price`, `inventory_price`, `card_image`).
  - Autenticação real persistida em `USR_USUARIO_CONTA` (conta admin seed: `a:a` / `admin@tcghub.com`); autorizações expostas em `AutenticacaoRecurso` (`GET /backend/autenticacao`).

---

## 4. Workflow Obrigatório de 5 Etapas (Feature por Feature)

> [!IMPORTANT]
> **GATE DE CONFIRMAÇÃO COM O USUÁRIO**: Sempre apresentar o escopo/plano (e, na T1, confirmar a escolha única do padrão GoF de Thiago) aguardando aprovação explícita antes de iniciar a implementação de cada funcionalidade, **1 funcionalidade por vez**.

| Etapa | Fase | Agentes Responsáveis | O que Produzir / Validar |
| :---: | :--- | :--- | :--- |
| **1** | **Planejar** | `Architect` + `Designer` | Especificação `tcghub/docs/adm/funcionalidades/F00X.md`, plano técnico em `docs/plans/etapa-thiago-<N>-<slug>.md`, confirmação do padrão GoF único (na T1), matriz de rastreabilidade (`RNs ↔ .feature ↔ .cml ↔ .dbml`), tabelas DBML, Linguagem Onipresente, User Story Map e mapeamento Stitch. **Zero código Java/React nesta etapa.** |
| **2** | **Validar planejamento** | `Supervisor` | Auditar 100% rastreabilidade, trava GoF (sem `Observer`, sem `Proxy`, sem `Template Method` individual), grafo acíclico (`dominio-adm` sem depender de `comunidade`/`loja`), D5, tokens Stitch e gerar relatório em `docs/reports/etapa-thiago-<N>-planejamento.md` + `docs/ai-interactions/`. |
| **3** | **Implementar** | `Backend Developer` + `Frontend Developer` | Fechar contrato JSON BFF ↔ Frontend; implementar `dominio-adm`, `*StepDefinitions.java` (0 `PendingException`), `aplicacao`, `infraestrutura` (JPA + `@DataJpaTest`), `ui-backend` (REST + `@SpringBootTest`) e `/frontend/` (React Stitch + Vitest + build). |
| **4** | **Validar BDD & Regressão** | `QA Engineer` | Executar os cenários Cucumber da feature implementada (**100% passando**) + **regressão obrigatória de `abertura.feature` (`19/19`) e demais cenários reais de Lucas (`92/92`) / Ricardo** + dry-run global + `pnpm test && pnpm build` + smoke test no Docker (`tcghub/compose.yaml`) e Vite (`:5173`). |
| **5** | **Auditar e Consolidar** | `Supervisor` + `Repo-Guardian` | Auditoria final em `docs/reports/` e `docs/ai-interactions/` + commits pequenos e incrementais em **inglês (Conventional Commits)**, sem `.env`/`target/`/`node_modules/` e **sem `git push`** até confirmação do usuário. |

---

## 5. Diretrizes do `Repo Guardian` e Consolidação do MVP Total

- **Sincronização e proteção contra regressões**: antes de cada mudança evolutiva, rodar `git fetch origin`, `git status -u`, `git log HEAD..origin/main --oneline`; executar `cd tcghub && mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am` (e `mvn test`) e `cd frontend && pnpm test && pnpm build` preservando integralmente `adm / F001 — Aberturas` (Lucas) e todas as suítes (`237` cenários / `254` execuções BDD).
- **Eliminação de mocks e atalhos demonstrativos — CONCLUÍDA (MVP Total Integrado):**
  - **[Concluído — `T1`]** Adaptadores reais de `Carta`, `Deck`, `Colecao` e `Produto` em `infraestrutura` conectados ao `CatalogoDeckConsultaInfra` / `CatalogoDeckProxy` de Lucas (`F002`, commits `c5ad3ba`, `7975f49`, relatório [repo-guardian-integracao-t1-t4-mvp.md](reports/repo-guardian-integracao-t1-t4-mvp.md)).
  - **[Concluído — `T2`]** Alinhamento entre pedidos da loja (`R2`) e gestão administrativa (`T2`) via `PedidoAdmPedidoObserver` em `infraestrutura/loja/compra` (sem introduzir `Observer` nos pacotes de Thiago ou Lucas).
  - **[Concluído — MVP Total]** Atalhos de **"Acesso Rápido (Demonstração)"** removidos de `LoginPage.tsx` (commit `aff4ea5`).
- **Commits**: pequenos, atômicos, em **inglês** seguindo Conventional Commits (`feat(adm): ...`, `test(bdd): ...`, `feat(frontend): ...`, `docs(reports): ...`).

---

## 6. Prompt Inicial de Referência Histórica (Thiago Medeiros — `T1`–`T4` Concluídas)

> [!NOTE]
> Todas as 4 funcionalidades (`T1`–`T4`, `94` cenários / `111` execuções BDD) já estão **100% implementadas e auditadas**. O bloco abaixo é mantido como registro histórico do prompt de governança usado na execução das entregas.

```markdown
/teamwork

Vamos iniciar a implementação **funcionalidade por funcionalidade** das minhas **4 funcionalidades administrativas do TCGHub (Thiago Medeiros)** no subdomínio **`adm`**, reutilizando toda a infraestrutura, arquitetura D5, Docker, autenticação real, Design System Stitch e skills já configuradas no repositório.

Antes de propor ou alterar qualquer arquivo, leiam obrigatoriamente:
- `docs/team-thiago.md` (minha governança e escopo completo)
- `docs/requisitos/Trabalho_em_grupo.pdf` e meu documento de funcionalidades/telas em `docs/requisitos/TCGHub_Funcionalidades_Thiago.pdf` — **todas as telas implementadas DEVEM estar fielmente de acordo com as telas desse documento e com o match no Stitch**
- `tcghub/AGENTS.md` (convenções compartilhadas do monorepo)
- `.agents/skills/*/SKILL.md` (os 7 papéis: `architect`, `designer`, `backend-developer`, `frontend-developer`, `qa-engineer`, `supervisor` e `repo-guardian`)
- `tcghub/docs/adm/projeto.cml` (meus agregados já modelados em `adm`)
- Meus 4 arquivos `.feature` e `*StepDefinitions.java` em `tcghub/dominio-adm`:
  1. `gestao-do-catalogo.feature` (33 cenários / 37 execuções) — `GestaoDoCatalogoStepDefinitions.java`
  2. `gestao-de-pedidos.feature` (24 cenários / 34 execuções) — `GestaoDePedidosStepDefinitions.java`
  3. `dashboard-de-vendas.feature` (19 cenários / 20 execuções) — `DashboardDeVendasStepDefinitions.java`
  4. `avise-me.feature` (18 cenários / 20 execuções) — `AviseMeStepDefinitions.java`

## Regras Inflexíveis
1. **Escopo estrito**: atuar **APENAS nas 4 funcionalidades de Thiago Medeiros** em `adm`, preservando 100% de `adm / F001 — Aberturas` e dos `92/92` cenários BDD reais de Lucas Menezes, bem como o espaço de Ricardo Freitas.
2. **Trava Rígida de Padrões GoF**: meu padrão GoF exclusivo é **`Strategy`** (travado na Onda 1 no `AGENTS.md` da raiz e em `tcghub/AGENTS.md`), usado em todas as minhas 4 funcionalidades. **`Observer`** (Ricardo), **`Proxy`** (Lucas) e **`Template Method` individual** (transversal D5) estão **TERMINANTEMENTE PROIBIDOS** (inclusive em `Dashboard de vendas` e `Avise-me`).
3. **Grafo Acíclico & Stack**: `dominio-adm` é Upstream (`adm -> compartilhado`) e **NUNCA** pode depender de `dominio-comunidade` ou `dominio-loja` (usar SPIs em `dominio-adm` implementadas em `infraestrutura`). Seguir Clean Architecture + DDD (4 níveis), Java 25, Spring Boot 4.1.1, D5, `@NullMarked` em todos os pacotes, zero Spring em `dominio-adm`, PostgreSQL via `tcghub/compose.yaml` e frontend standalone em `/frontend/` (React 19 + Vite `:5173` + Tailwind CSS v4 Stitch `tokens.css` — projeto Stitch `https://stitch.google.com/projects/18247718655827442438`, ZERO Bootstrap/Angular) + contratos `https://optcgapi.com`.
4. **Evolução para MVP Total (`repo-guardian`)**: conforme eu concluir cada funcionalidade, conectar os módulos reais (`Gestão do catálogo`, `Gestão de pedidos`) para eliminar mocks/fallbacks demonstrativos do app (ex.: catálogo real de cartas/decks para o `CatalogoDeckProxy` de Lucas) rumo a um MVP real completo.
5. **Commits e Segurança**: commits pequenos e incrementais em **inglês (Conventional Commits)** via `repo-guardian`; nunca commitar `.env`/`target/`/`node_modules/`; **nunca executar `git push` ou `docker compose down`** sem minha ordem explícita.
6. **Workflow obrigatório de 5 etapas (1 funcionalidade por vez)**:
   - Etapa 1 (Planejar): `Architect` + `Designer` (F00X.md, plano técnico, DBML com prefixos únicos de 3 letras, User Story Map, protótipos Stitch — zero código Java/React)
   - Etapa 2 (Validar planejamento): `Supervisor`
   - **GATE**: apresentar o plano aprovado (e a escolha única do meu padrão GoF) e aguardar meu "prossiga" antes de implementar
   - Etapa 3 (Implementar): `Backend Developer` + `Frontend Developer`
   - Etapa 4 (Validar BDD & Regressão): `QA Engineer` (cenários da feature 100% verdes + regressão `abertura.feature` e demais testes + Vitest + Docker/Vite)
   - Etapa 5 (Auditar e Consolidar): `Supervisor` (relatórios em `docs/reports/` e `docs/ai-interactions/`) + `Repo-Guardian` (commits incrementais)

## Ação Inicial Agora
1. `Repo-Guardian`: inspecione `git status`, `git log -n 10 --oneline` e confirme o estado atual de `dominio-adm` e `adm/projeto.cml`.
2. `Architect` + `Designer`: confirmem o desenho das estratégias do padrão `Strategy` já travado e iniciem a **Etapa 1 (Planejar)** e **Etapa 2 (Validar Planejamento)** da **Funcionalidade 1 — `Gestão do catálogo` (`adm / F002`)**, **sem escrever código Java/React ainda**, parando após o parecer do `Supervisor` para minha confirmação.
```

### Prompt Extra para Configurar o Agente `Repo Guardian` Recorrente (Opcional — Automação Diária)
```markdown
Configure uma automação agendada (`automation`) para o agente `repo-guardian` rodar todo dia às 11:00 e às 20:00 no meu fuso horário local:
- Verificar `git fetch origin`, `git status` e novos commits em `origin/main` feitos por Lucas Menezes ou Ricardo Freitas.
- Analisar impacto nas minhas 4 funcionalidades em `adm` (`Gestão do catálogo`, `Gestão de pedidos`, `Dashboard de vendas`, `Avise-me`) e verificar se novas entregas dos colegas permitem substituir mocks/atalhos demonstrativos por integrações reais rumo ao MVP total.
- Se não houver impacto, apenas reportar o status sem editar arquivos.
- Se houver impacto ou oportunidade concreta de adaptação, executar o workflow de 5 etapas de `docs/team-thiago.md` respeitando minha trava GoF (zero `Observer`, zero `Proxy`) e o grafo acíclico (`dominio-adm` sem depender de `comunidade`/`loja`), validar meus cenários BDD + regressão completa, auditar com `Supervisor` e criar commits incrementais locais em inglês (NUNCA fazer `git push` nem `docker compose down`).
```
