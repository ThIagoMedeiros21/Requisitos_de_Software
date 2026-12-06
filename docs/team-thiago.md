# Governança e Orquestração de Agentes — Equipe Thiago Medeiros (`docs/team-thiago.md`)

> [!IMPORTANT]
> Este arquivo (`docs/team-thiago.md`) é o **arquivo de orquestração pertencente exclusivamente a Thiago Medeiros e seus agentes**, estruturado para conduzir a implementação **funcionalidade por funcionalidade** das 4 entregas de Thiago no subdomínio **`adm`** do **TCGHub**, preservando o grafo acíclico, o trabalho já concluído de Lucas Menezes e o desenvolvimento paralelo de Ricardo Freitas.
> - Convenções técnicas compartilhadas do monorepo: [tcghub/AGENTS.md](../tcghub/AGENTS.md)
> - Orquestração das equipes paralelas: [docs/team-lucas.md](team-lucas.md) | [docs/team-ricardo.md](team-ricardo.md)

---

## 1. Escopo Exclusivo de Thiago Medeiros (4 Funcionalidades no Subdomínio `adm`)

Todas as funcionalidades devem ser **completas** (escrita, validações, regras de negócio, consulta, persistência relacional JPA e interface administrativa React Stitch em `/frontend/`). Os arquivos `.feature`, os esqueletos `*StepDefinitions.java` e o modelo Context Mapper `.cml` já estão incorporados ao repositório em `tcghub/docs/adm/projeto.cml`.

| Ordem Sugerida | Etapa | Funcionalidade | Subdomínio | Agregados `.cml` já Modelados ([adm/projeto.cml](../tcghub/docs/adm/projeto.cml)) | Arquivo `.feature` & StepDefinitions | Cenários BDD |
| :---: | :---: | :--- | :---: | :--- | :--- | :---: |
| **1** | **T1** | **Gestão do catálogo** | `adm` | `Admin`, `Colecao`, `Carta`, `Deck`, `Produto` | [gestao-do-catalogo.feature](../tcghub/dominio-adm/src/test/resources/features/gestao-do-catalogo.feature) / `GestaoDoCatalogoStepDefinitions.java` | **32** |
| **2** | **T2** | **Gestão de pedidos** | `adm` | `PedidoAdm`, `GestaoPedidoServico`, `PagamentoAdmServico`, `ConsultaVendaServico` | [gestao-de-pedidos.feature](../tcghub/dominio-adm/src/test/resources/features/gestao-de-pedidos.feature) / `GestaoDePedidosStepDefinitions.java` | **24** |
| **3** | **T3** | **Dashboard de vendas** | `adm` | `EventoNegocio`, `ProjecaoPedido`, `ProjecaoProduto`, `ProjecaoColecao`, `SnapshotDashboard` | [dashboard-de-vendas.feature](../tcghub/dominio-adm/src/test/resources/features/dashboard-de-vendas.feature) / `DashboardDeVendasStepDefinitions.java` | **19** |
| **4** | **T4** | **Avise-me** | `adm` | `ProdutoDisponibilidade`, `AvisoReposicao`, `LoteDisparo`, `Notificacao` | [avise-me.feature](../tcghub/dominio-adm/src/test/resources/features/avise-me.feature) / `AviseMeStepDefinitions.java` | **18** |

> [!TIP]
> **Por que seguir a ordem `T1 -> T2 -> T3 -> T4`?**
> - `Gestão do catálogo` (`T1`) fornece `Colecao`, `Carta`, `Deck` e `Produto` — base upstream para `T2`, `T3`, `T4`, para a loja de Ricardo e para substituir os stubs de catálogo/decks de Lucas (`F001`, `F002`, `F003`).
> - `Gestão de pedidos` (`T2`) alimenta as vendas do `Dashboard de vendas` (`T3`) e o status real de pagamento/reembolso (`CompraVerificada`).
> - `Avise-me` (`T4`) usa diretamente `Produto` e `ProdutoDisponibilidade` de `T1`.

---

## 2. Trava Rígida de Padrões de Projeto GoF — **`Strategy` TRAVADO (Onda 1, 02/12/2026)**

1. **Padrão exclusivo de Thiago Medeiros: `Strategy`**, alocado pelo `Architect` na Onda 1 e registrado no [AGENTS.md da raiz](../AGENTS.md) e em [tcghub/AGENTS.md](../tcghub/AGENTS.md). A troca por `Decorator` ou `Iterator` só é possível até o início da Etapa 3 da `T1`, com aprovação do `Supervisor` e atualização das duas tabelas.
2. Estratégias previstas (1 família por funcionalidade, mesmo padrão em todas):
   | Funcionalidade | Família `Strategy` | Implementações concretas |
   | :--- | :--- | :--- |
   | Gestão do catálogo | `ValidacaoCategoriaProdutoStrategy` | `CartaAvulsa`, `BoosterBox`, `Deck` |
   | Gestão de pedidos | `EncerramentoFinanceiroPedidoStrategy` | `Cancelamento`, `Reembolso`, `Estorno` |
   | Dashboard de vendas | `GranularidadeTemporalStrategy` | `PorDia`, `PorSemana` |
   | Avise-me | `CanalNotificacaoStrategy` | `Plataforma`, `Email`, `Push` |
3. **Padrões ESTRITAMENTE BLOQUEADOS para Thiago Medeiros:**
   - **`Observer`** (exclusivo de **Ricardo Freitas** — **PROIBIDO** inclusive em `Dashboard de vendas` e `Avise-me`! Usar serviços/projeções diretas ou filas explícitas sem padrão Observer).
   - **`Proxy`** (exclusivo de **Lucas Menezes** — **PROIBIDO**).
   - **`Template Method` individual** (exclusivo transversal das superclasses abstratas do framework D5).

---

## 3. Stack, Arquitetura D5, Grafo Acíclico e Artefatos Pendentes por Feature

- **Grafo Acíclico Crítico (`adm` é Upstream!)**:
  - `loja -> comunidade -> adm -> compartilhado`.
  - **`dominio-adm` NUNCA pode depender de `dominio-comunidade` nem de `dominio-loja`!**
  - Sempre que uma regra em `adm` precisar consultar dados de outro contexto (ex.: vínculos externos), definir uma **SPI** em `dominio-adm` e implementar o adapter em `infraestrutura` (seguindo exatamente o exemplo de `AberturaRepositorio` em `adm / F001` de Lucas).
- **Backend (`tcghub/`)**: Java 25, Spring Boot `4.1.1`, Framework D5 `1.0.0-SNAPSHOT`, JPA/ORM (**PostgreSQL** via Docker `tcghub/compose.yaml`, **H2** em `@DataJpaTest`), `@NullMarked` em **todos os pacotes**, Cucumber `7.34.8`, Mockito `5.23.0`, **zero Spring em `dominio-adm`**, **zero `@Transactional` manual** em controladores `ui-backend`, valores monetários em `BigDecimal`.
- **Artefatos de Planejamento a Completar Feature por Feature** (ver [docs/thiago-pendente/README.md](thiago-pendente/README.md)):
  - Especificação funcional em `tcghub/docs/adm/funcionalidades/F002.md` até `F005.md` (`F001.md` já pertence às Aberturas de Lucas).
  - Expansão do banco em `tcghub/docs/adm/projeto.dbml` usando **prefixos únicos de 3 letras** sem colidir com `USR_`, `ABR_`, `PCM_`, `PCF_`, `AMI_`, `DFA_`, `CVE_`, `AVA_`, `APR_` nem com os prefixos de Ricardo.
  - Glossário em `docs/linguagem-onipresente/README.md`, User Story Map em `docs/user-story-map/README.md` e protótipos Stitch em `docs/prototipos/README.md`.
- **Frontend Standalone (`/frontend/`)**:
  - React `19.3.0` + Vite (`8.3.0`, porta `5173`) + Tailwind CSS v4 (**Design System Stitch *Nautical Blue & White Marketplace***, projeto `https://stitch.google.com/projects/18247718655827442438`, tokens em `frontend/src/styles/tokens.css`, **ZERO Bootstrap e ZERO Angular**) + TanStack Query + React Router + Zustand + React Hook Form.
  - **Fidelidade Visual Obrigatória às Telas do Documento**: antes de iniciar a Etapa 1, incluir o documento de funcionalidades/telas de Thiago em `docs/requisitos/TCGHub_Funcionalidades_Thiago.docx` (ou `.pdf`); todas as telas implementadas devem seguir fielmente essas telas de referência e o match no projeto Stitch (`https://stitch.google.com/projects/18247718655827442438`).
  - Estruturar telas administrativas em `frontend/src/features/adm/` (`catalog`, `orders`, `dashboard`, `restock-alerts`) com guarda `ADMINISTRADOR` (padrão já implementado em `frontend/src/features/adm/openings/pages/AdminOpeningsPage.tsx`), rotas `/adm/catalogo`, `/adm/pedidos`, `/adm/dashboard`, `/adm/avise-me` e integração ao `HeaderNavbar` condicional para `ADMINISTRADOR`.
- **Contratos Externos & Autenticação Real**:
  - Cartas e decks seguem contrato oficial `https://optcgapi.com` (`card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `market_price`, `inventory_price`, `card_image`).
  - Autenticação real já persistida em `USR_USUARIO_CONTA` (conta admin seed: `a:a` / `admin@tcghub.com`); expor novas autorizações em `AutenticacaoRecurso` (`GET /backend/autenticacao`).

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

## 5. Diretrizes do `Repo Guardian` e Evolução para MVP Total

- **Sincronização e proteção contra regressões**: antes de cada etapa, rodar `git fetch origin`, `git status -u`, `git log HEAD..origin/main --oneline`; preservar integralmente `adm / F001 — Aberturas` (Lucas) e não quebrar nenhum teste já verde.
- **Evolução progressiva para MVP Total (eliminação de mocks/atalhos)**:
  - Ao concluir **Gestão do catálogo (`T1`)**: conectar os adaptadores reais de `Carta`, `Deck` e `Produto` em `infraestrutura` para substituir os catálogos/seeds provisórios usados por Lucas (`CatalogoDeckConsultaInfra` em `F002` via `CatalogoDeckProxy`, e lista de cartas avaliáveis em `F003`).
  - Ao concluir **Gestão de pedidos (`T2`)**: alinhar estados reais de pagamento/reembolso com `CompraVerificada` (Lucas) e `Pedido` (Ricardo) sem introduzir `Observer` nos pacotes de Thiago ou Lucas.
  - Conforme o MVP completo consolidar todas as áreas: remover os atalhos de **"Acesso Rápido (Demonstração)"** de `LoginPage.tsx` e quaisquer dados/painéis puramente demonstrativos.
- **Commits**: pequenos, atômicos, em **inglês** seguindo Conventional Commits (`feat(adm): ...`, `test(bdd): ...`, `feat(frontend): ...`, `docs(reports): ...`).

---

## 6. Prompt Inicial Pronto para Thiago Medeiros (Copiar e Usar com `/teamwork`)

> Copie o bloco abaixo para iniciar sua sessão de agentes e começar a implementar **funcionalidade por funcionalidade** a partir da `T1 — Gestão do catálogo`:

```markdown
/teamwork

Vamos iniciar a implementação **funcionalidade por funcionalidade** das minhas **4 funcionalidades administrativas do TCGHub (Thiago Medeiros)** no subdomínio **`adm`**, reutilizando toda a infraestrutura, arquitetura D5, Docker, autenticação real, Design System Stitch e skills já configuradas no repositório.

Antes de propor ou alterar qualquer arquivo, leiam obrigatoriamente:
- `docs/team-thiago.md` (minha governança e escopo completo)
- `docs/requisitos/Trabalho_em_grupo.pdf` e meu documento de funcionalidades/telas em `docs/requisitos/TCGHub_Funcionalidades_Thiago.docx` (ou arquivo que eu anexar) — **todas as telas implementadas DEVEM estar fielmente de acordo com as telas desse documento e com o match no Stitch**
- `docs/thiago-pendente/README.md` (checklist dos artefatos pendentes por feature)
- `tcghub/AGENTS.md` (convenções compartilhadas do monorepo)
- `.agents/skills/*/SKILL.md` (os 7 papéis: `architect`, `designer`, `backend-developer`, `frontend-developer`, `qa-engineer`, `supervisor` e `repo-guardian`)
- `tcghub/docs/adm/projeto.cml` (meus agregados já modelados em `adm`)
- Meus 4 arquivos `.feature` e esqueletos `*StepDefinitions.java` já existentes em `tcghub/dominio-adm`:
  1. `gestao-do-catalogo.feature` (32 cenários) — `GestaoDoCatalogoStepDefinitions.java`
  2. `gestao-de-pedidos.feature` (24 cenários) — `GestaoDePedidosStepDefinitions.java`
  3. `dashboard-de-vendas.feature` (19 cenários) — `DashboardDeVendasStepDefinitions.java`
  4. `avise-me.feature` (18 cenários) — `AviseMeStepDefinitions.java`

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
