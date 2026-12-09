# Governança e Orquestração de Agentes — Equipe Ricardo Freitas (`docs/team-ricardo.md`)

> [!IMPORTANT]
> Este arquivo (`docs/team-ricardo.md`) é o **arquivo de orquestração pertencente exclusivamente a Ricardo Freitas e seus agentes**, estruturado para conduzir a implementação **funcionalidade por funcionalidade** das 4 entregas de Ricardo no **TCGHub**, com total compatibilidade com o código já entregue por Lucas Menezes e o trabalho paralelo de Thiago Medeiros.
> - Convenções técnicas compartilhadas do monorepo: [tcghub/AGENTS.md](../tcghub/AGENTS.md)
> - Orquestração das equipes paralelas: [docs/team-lucas.md](team-lucas.md) | [docs/team-thiago.md](team-thiago.md)

---

## 1. Escopo Exclusivo de Ricardo Freitas (4 Funcionalidades — 51 Cenários / 51 Execuções BDD)

Todas as 4 funcionalidades de Ricardo estão **100% implementadas** (escrita, validações, regras de negócio, consulta, persistência relacional JPA, testes BDD Cucumber sem `@esqueleto` nem `PendingException` e interface React Stitch em `/frontend/`), integradas às demais 8 funcionalidades de Lucas Menezes e Thiago Medeiros (**12/12 funcionalidades completas**, **237 cenários / 254 execuções BDD** no monorepo).

| Ordem | Etapa | Funcionalidade | Subdomínio | Agregados `.cml` Modelados | Arquivo `.feature` & StepDefinitions | Cenários / Execuções BDD | Status |
| :---: | :---: | :--- | :---: | :--- | :--- | :---: | :---: |
| **1** | **R1** | **Minha coleção** (`comunidade/F005`) | `comunidade` | `ColecaoPessoal`, `CotacaoReferencia`, `ColecaoPessoalServico`, `ColecaoPessoalObserver` ([comunidade/projeto.cml](../tcghub/docs/comunidade/projeto.cml)) | [minha-colecao.feature](../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature) / `MinhaColecaoStepDefinitions.java` | **9 / 9** | **Implementado (100%)** |
| **2** | **R2** | **Comprar produto** (`loja/F001`) | `loja` | `ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `Pedido`, `DisponibilidadeProduto`, `CompraServico`, `FreteServico`, `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [comprar-produto.feature](../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) / `ComprarProdutoStepDefinitions.java` | **21 / 21** | **Implementado (100%)** |
| **3** | **R3** | **Recomendação de cartas** (`loja/F002`) | `loja` | `PreferenciasUsuario`, `CartaPopular`, `RecomendacaoServico`, `RecomendacaoPerfilObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [recomendacao-de-cartas.feature](../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) / `RecomendacaoDeCartasStepDefinitions.java` | **10 / 10** | **Implementado (100%)** |
| **4** | **R4** | **Wishlist** (`loja/F003`) | `loja` | `Wishlist`, `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [wishlist.feature](../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) / `WishlistStepDefinitions.java` | **11 / 11** | **Implementado (100%)** |

---

## 2. Trava Rígida de Padrões de Projeto GoF (Obrigatória)

1. **Padrão GoF EXCLUSIVO de Ricardo Freitas:** **`Observer`** (aplicado nas 4 funcionalidades).
   - `ColecaoPessoalObserver` (*Minha coleção*)
   - `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver` (*Comprar produto*, com pontes `CompraVerificadaPedidoObserver`, `EstoqueCatalogoPedidoObserver` e `PedidoAdmPedidoObserver` em `infraestrutura/loja/compra`)
   - `RecomendacaoPerfilObserver` (*Recomendação de cartas*)
   - `WishlistAlertaObserver` (*Wishlist*)
2. **Padrões BLOQUEADOS para Ricardo Freitas:**
   - **`Proxy`** (exclusivo de **Lucas Menezes** — **PROIBIDO** em qualquer classe de Ricardo).
   - **`Strategy`** (exclusivo de **Thiago Medeiros** — **PROIBIDO** em qualquer classe de Ricardo).
   - **`Template Method` individual** (exclusivo transversal das superclasses abstratas do framework D5).
3. **Isolamento do `Observer`:** o padrão `Observer` de Ricardo permanece estritamente nos pacotes de Ricardo (`dominio-loja`, `comunidade.colecaopessoal` e pontes em `infraestrutura/loja/compra`), **sem jamais contaminar** os pacotes de Lucas (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`) nem de Thiago (`dominio-adm`).

---

## 3. Stack, Arquitetura D5, Grafo Acíclico e Convenções do Repositório

- **Backend (`tcghub/`)**: Java 25, Spring Boot `4.1.1`, Framework D5 `1.0.0-SNAPSHOT`, JPA/ORM (**PostgreSQL** via Docker `tcghub/compose.yaml`, **H2** em `@DataJpaTest`), JSpecify `@NullMarked` em **todos os pacotes**, Cucumber `7.34.8`, Mockito `5.23.0`.
- **Grafo Acíclico de Subdomínios**: `loja -> comunidade -> adm -> compartilhado`.
  - `dominio-loja` pode depender de `dominio-comunidade`, `dominio-adm` e `dominio-compartilhado`.
  - `dominio-comunidade` (`ColecaoPessoal`) pode depender de `dominio-adm` e `dominio-compartilhado`, **NUNCA** de `dominio-loja`.
  - **ZERO anotações Spring** nos módulos `dominio-*`; **ZERO `@Transactional` manual** em controladores `ui-backend`; **ZERO modelo anêmico**; valores monetários sempre em `BigDecimal`.
- **Banco de Dados (DBML `10.1.1`)**:
  - Esquema consolidado em `tcghub/docs/loja/projeto.dbml` (`25` tabelas) e `tcghub/docs/comunidade/projeto.dbml` (`CPE_`, `ICP_`, `COT_` dentre `11` tabelas), somando **59 tabelas DBML ↔ 59 entidades JPA** com **59 prefixos únicos de 3 letras** no monorepo (zero colisão).
- **Frontend Standalone (`/frontend/`)**:
  - React `19.3.0` + Vite (`8.3.0`, porta `5173`, proxy `/backend` via `process.env.VITE_BACKEND_URL ?? 'http://localhost:18080'`) + Tailwind CSS v4 (**Design System Stitch *Nautical Blue & White Marketplace***, projeto `https://stitch.google.com/projects/18247718655827442438`, tokens em `frontend/src/styles/tokens.css`, **ZERO Bootstrap e ZERO Angular**) + TanStack Query + React Router + Zustand + React Hook Form.
  - **Fidelidade Visual Obrigatória às Telas do Documento**: todas as telas de Ricardo correspondem fielmente às telas e fluxos especificados em [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](requisitos/TCGHub_Funcionalidades_Ricardo.docx) e ao match correspondente no projeto Stitch.
  - Módulos e **rotas canônicas** implementadas em `frontend/src/routes/index.tsx`:
    - `R1 — Minha coleção` (`src/features/community/collection/`): `/comunidade/colecao`
    - `R2 — Comprar produto` (`src/features/store/home/` e `src/features/store/checkout/`): `/`, `/catalogo`, `/catalogo/:produtoId`, `/carrinho`, `/checkout`, `/pedidos`, `/pedidos/:pedidoId` *(aliases preservados: `/loja`, `/loja/catalogo`, `/loja/produtos/:produtoId`, `/loja/carrinho`, `/loja/checkout`, `/loja/pedidos`, `/loja/pedidos/:pedidoId`)*
    - `R3 — Recomendação de cartas` (`src/features/store/recommendations/`): `/loja/recomendacoes`
    - `R4 — Wishlist` (`src/features/store/wishlist/`): `/loja/wishlist`, `/loja/wishlist/publica/:token` *(aliases: `/wishlist`, `/wishlist/publica/:token`)*
- **Contratos Externos & Autenticação Real**:
  - Cartas seguem contrato `https://optcgapi.com` (`card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `market_price`, `inventory_price`, `card_image`).
  - Autenticação real persistida em `USR_USUARIO_CONTA` (`/login` e `/cadastro`); autorizações expostas em `AutenticacaoRecurso` (`GET /backend/autenticacao`).

---

## 4. Workflow Obrigatório de 5 Etapas (Feature por Feature)

> [!IMPORTANT]
> **GATE DE CONFIRMAÇÃO COM O USUÁRIO**: Sempre apresentar o escopo/plano e aguardar confirmação explícita de Ricardo antes de avançar da fase de planejamento para a implementação de cada funcionalidade, fazendo **1 funcionalidade por vez**.

| Etapa | Fase | Agentes Responsáveis | O que Produzir / Validar |
| :---: | :--- | :--- | :--- |
| **1** | **Planejar** | `Architect` + `Designer` | Especificação `tcghub/docs/<S>/funcionalidades/FXXX.md`, plano técnico em `docs/plans/etapa-ricardo-<N>-<slug>.md`, matriz de rastreabilidade (`RNs ↔ .feature ↔ .cml ↔ .dbml`), DBML, Linguagem Onipresente, User Story Map e mapeamento de telas Stitch em `docs/prototipos/README.md`. **Zero código Java/React nesta etapa.** |
| **2** | **Validar planejamento** | `Supervisor` | Auditar 100% rastreabilidade, trava GoF (`Observer` exclusivo, zero `Proxy`), grafo acíclico, D5, tokens Stitch e gerar relatório em `docs/reports/etapa-ricardo-<N>-planejamento.md` + `docs/ai-interactions/`. |
| **3** | **Implementar** | `Backend Developer` + `Frontend Developer` | Fechar contrato JSON BFF ↔ Frontend; implementar `dominio-*`, `*StepDefinitions.java` (0 `PendingException`), `aplicacao`, `infraestrutura` (JPA + `@DataJpaTest`), `ui-backend` (REST + `@SpringBootTest`) e `/frontend/` (React Stitch + Vitest + build). |
| **4** | **Validar BDD & Regressão** | `QA Engineer` | Executar os cenários Cucumber da feature implementada (**100% passando**) + **regressão obrigatória dos `92/92` cenários de Lucas** + dry-run global + `pnpm test && pnpm build` + smoke test no Docker (`tcghub/compose.yaml`) e Vite (`:5173`). |
| **5** | **Auditar e Consolidar** | `Supervisor` + `Repo-Guardian` | Auditoria final em `docs/reports/` e `docs/ai-interactions/` + commits pequenos e incrementais em **inglês (Conventional Commits)**, sem `.env`/`target/`/`node_modules/` e **sem `git push`** até confirmação do usuário. |

---

## 5. Diretrizes do `Repo Guardian` e Consolidação do MVP Total

- **Sincronização e proteção contra regressões**: antes de cada mudança evolutiva, rodar `git fetch origin`, `git status -u`, `git log HEAD..origin/main --oneline`; executar `cd tcghub && mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am` (e `mvn test`) e `cd frontend && pnpm test && pnpm build` preservando 100% dos cenários BDD (`237` cenários / `254` execuções no monorepo).
- **Eliminação de mocks e atalhos demonstrativos — CONCLUÍDA (MVP Total Integrado):**
  - **[Concluído — `R1`]** `ColecaoPessoal` integrado ao adapter real de `IColecaoCartaConsulta` em `infraestrutura` (substituindo o stub local usado pelo perfil comunitário de Lucas).
  - **[Concluído — `R2`]** Confirmação de pagamento, estoque e reembolso de `Pedido` conectados via `CompraVerificadaPedidoObserver`, `EstoqueCatalogoPedidoObserver` e `PedidoAdmPedidoObserver` em `infraestrutura/loja/compra` (sem introduzir `Observer` nos pacotes de Lucas ou Thiago).
  - **[Concluído — MVP Total]** Atalhos de **"Acesso Rápido (Demonstração)"** removidos de `LoginPage.tsx` (commit `aff4ea5`) e painel demonstrativo removido da `F003`.
- **Commits**: pequenos, atômicos, em **inglês** seguindo Conventional Commits (`feat(loja): ...`, `test(bdd): ...`, `feat(frontend): ...`, `docs(reports): ...`).

---

## 6. Prompt Inicial de Referência Histórica (Ricardo Freitas — `R1`–`R4` Concluídas)

> [!NOTE]
> Todas as 4 funcionalidades (`R1`–`R4`, `51/51` cenários BDD) já estão **100% implementadas e auditadas**. O bloco abaixo é mantido como registro histórico do prompt de governança usado na execução das entregas.

```markdown
/teamwork

Vamos iniciar a implementação **funcionalidade por funcionalidade** das minhas **4 funcionalidades do TCGHub (Ricardo Freitas)**, reutilizando toda a infraestrutura, arquitetura D5, Docker, autenticação real, Design System Stitch e skills já configuradas no repositório.

Antes de propor ou alterar qualquer arquivo, leiam obrigatoriamente:
- `docs/team-ricardo.md` (minha governança e escopo completo)
- `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` e `docs/requisitos/Trabalho_em_grupo.pdf` (**documento oficial com minhas RNs e as telas de referência — todas as telas implementadas DEVEM estar fielmente de acordo com essas telas e com o match no Stitch**)
- `tcghub/AGENTS.md` (convenções compartilhadas do monorepo)
- `.agents/skills/*/SKILL.md` (os 7 papéis: `architect`, `designer`, `backend-developer`, `frontend-developer`, `qa-engineer`, `supervisor` e `repo-guardian`)
- `tcghub/docs/loja/projeto.cml` e `tcghub/docs/comunidade/projeto.cml` (agregados já modelados para Ricardo)
- Meus 4 arquivos `.feature` e esqueletos `*StepDefinitions.java` já existentes:
  1. `tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature` (9 cenários)
  2. `tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature` (21 cenários)
  3. `tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature` (10 cenários)
  4. `tcghub/dominio-loja/src/test/resources/features/wishlist.feature` (11 cenários)

## Regras Inflexíveis
1. **Escopo estrito**: atuar **APENAS nas 4 funcionalidades de Ricardo Freitas**, preservando 100% das entregas e dos `92/92` cenários BDD reais já concluídos de Lucas Menezes e respeitando o espaço de Thiago Medeiros.
2. **Trava Rígida de Padrões GoF**: minhas funcionalidades DEVEM utilizar **exclusivamente o padrão `Observer`** (`PedidoEventoObserver`, `DisponibilidadeEstoqueObserver`, `RecomendacaoPerfilObserver`, `WishlistAlertaObserver`, `ColecaoPessoalObserver`). **PROIBIDO** usar `Proxy` (exclusivo de Lucas) ou `Template Method` individual (transversal D5).
3. **Arquitetura & Stack**: Clean Architecture + DDD (4 níveis), Java 25, Spring Boot 4.1.1, D5, `@NullMarked` em todos os pacotes, zero Spring nos módulos `dominio-*`, grafo acíclico (`loja -> comunidade -> adm -> compartilhado`), PostgreSQL via `tcghub/compose.yaml` e frontend standalone em `/frontend/` (React 19 + Vite `:5173` + Tailwind CSS v4 Stitch `tokens.css` — projeto Stitch `https://stitch.google.com/projects/18247718655827442438`, ZERO Bootstrap/Angular) + contratos `https://optcgapi.com`.
4. **Evolução para MVP Total (`repo-guardian`)**: conforme eu concluir cada funcionalidade, substituir gradualmente mocks/stubs provisórios por integrações reais (ex.: `Minha coleção` alimentando `IColecaoCartaConsulta`, `Comprar produto` alimentando `CompraVerificada` sem colocar `Observer` nos pacotes de Lucas) e eliminar atalhos de demonstração rumo ao MVP real.
5. **Commits e Segurança**: commits pequenos e incrementais em **inglês (Conventional Commits)** via `repo-guardian`; nunca commitar `.env`/`target/`/`node_modules/`; **nunca executar `git push` ou `docker compose down`** sem minha ordem explícita.
6. **Workflow obrigatório de 5 etapas (1 funcionalidade por vez)**:
   - Etapa 1 (Planejar): `Architect` + `Designer` (zero código Java/React)
   - Etapa 2 (Validar planejamento): `Supervisor`
   - **GATE**: apresentar o plano aprovado e aguardar meu "prossiga" antes de implementar
   - Etapa 3 (Implementar): `Backend Developer` + `Frontend Developer`
   - Etapa 4 (Validar BDD & Regressão): `QA Engineer` (cenários da feature 100% verdes + regressão `92/92` de Lucas + Vitest + Docker/Vite)
   - Etapa 5 (Auditar e Consolidar): `Supervisor` (relatórios em `docs/reports/` e `docs/ai-interactions/`) + `Repo-Guardian` (commits incrementais)

## Ação Inicial Agora
1. `Repo-Guardian`: inspecione `git status`, `git log -n 10 --oneline` e confirme a saúde do repositório e dos meus 4 arquivos `.feature` / `.cml`.
2. Inicie a **Etapa 1 (Planejar)** e **Etapa 2 (Validar Planejamento)** da **Funcionalidade 1 — `Minha coleção` (`comunidade`)** *(ou me pergunte se prefiro iniciar por `Comprar produto`)*, **sem escrever código Java/React ainda**, e pare após o parecer do `Supervisor` aguardando minha aprovação para implementar.
```

### Prompt Extra para Configurar o Agente `Repo Guardian` Recorrente (Opcional — Automação Diária)
```markdown
Configure uma automação agendada (`automation`) para o agente `repo-guardian` rodar todo dia às 11:00 e às 20:00 no meu fuso horário local:
- Verificar `git fetch origin`, `git status` e novos commits em `origin/main` feitos por Lucas Menezes ou Thiago Medeiros.
- Analisar impacto nas minhas 4 funcionalidades (`Minha coleção`, `Comprar produto`, `Recomendação de cartas`, `Wishlist`) e verificar se novas entregas dos colegas permitem substituir mocks/atalhos demonstrativos por integrações reais rumo ao MVP total.
- Se não houver impacto, apenas reportar o status sem editar arquivos.
- Se houver impacto ou oportunidade concreta de adaptação, executar o workflow de 5 etapas de `docs/team-ricardo.md` respeitando minha trava GoF (`Observer` exclusivo, zero `Proxy`), validar meus cenários BDD + regressão completa, auditar com `Supervisor` e criar commits incrementais locais em inglês (NUNCA fazer `git push` nem `docker compose down`).
```
