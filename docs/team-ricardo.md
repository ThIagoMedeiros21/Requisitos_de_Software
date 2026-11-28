# Governança e Orquestração de Agentes — Equipe Ricardo Freitas (`docs/team-ricardo.md`)

> [!IMPORTANT]
> Este arquivo (`docs/team-ricardo.md`) é o **arquivo de orquestração pertencente exclusivamente a Ricardo Freitas e seus agentes**, estruturado para conduzir a implementação **funcionalidade por funcionalidade** das 4 entregas de Ricardo no **TCGHub**, com total compatibilidade com o código já entregue por Lucas Menezes e o trabalho paralelo de Thiago Medeiros.
> - Convenções técnicas compartilhadas do monorepo: [tcghub/AGENTS.md](../tcghub/AGENTS.md)
> - Orquestração das equipes paralelas: [docs/team-lucas.md](team-lucas.md) | [docs/team-thiago.md](team-thiago.md)

---

## 1. Escopo Exclusivo de Ricardo Freitas (4 Funcionalidades — 51 Cenários BDD)

Todas as funcionalidades devem ser **completas** (escrita, validações, regras de negócio, consulta, persistência relacional JPA e interface React Stitch em `/frontend/`). Os arquivos `.feature`, os esqueletos `*StepDefinitions.java` e o modelo Context Mapper `.cml` já estão incorporados ao repositório.

| Ordem Sugerida | Etapa | Funcionalidade | Subdomínio | Agregados `.cml` já Modelados | Arquivo `.feature` & StepDefinitions | Cenários BDD |
| :---: | :---: | :--- | :---: | :--- | :--- | :---: |
| **1** | **R1** | **Minha coleção** | `comunidade` | `ColecaoPessoal`, `ColecaoPessoalServico`, `ColecaoPessoalObserver` ([comunidade/projeto.cml](../tcghub/docs/comunidade/projeto.cml)) | [minha-colecao.feature](../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature) / `MinhaColecaoStepDefinitions.java` | **9** |
| **2** | **R2** | **Comprar produto** | `loja` | `Carrinho`, `Pedido`, `DisponibilidadeProduto`, `CompraServico`, `FreteServico`, `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [comprar-produto.feature](../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) / `ComprarProdutoStepDefinitions.java` | **21** |
| **3** | **R3** | **Recomendação de cartas** | `loja` | `PreferenciasUsuario`, `RecomendacaoServico`, `RecomendacaoPerfilObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [recomendacao-de-cartas.feature](../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) / `RecomendacaoDeCartasStepDefinitions.java` | **10** |
| **4** | **R4** | **Wishlist** | `loja` | `Wishlist`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver` ([loja/projeto.cml](../tcghub/docs/loja/projeto.cml)) | [wishlist.feature](../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) / `WishlistStepDefinitions.java` | **11** |

> [!TIP]
> **Por que começar por `Minha coleção` (`R1`) ou `Comprar produto` (`R2`)?**
> - `Minha coleção` (`comunidade`, 9 cenários) é menor, já se integra diretamente ao perfil comunitário de Lucas (`IColecaoCartaConsulta`) e valida todo o pipeline D5 + JPA + Stitch + Cucumber rapidamente.
> - `Comprar produto` (`loja`, 21 cenários) estabelece `Carrinho`, `Pedido` e `DisponibilidadeProduto`, que são a base de eventos (`PedidoEventoObserver`) para `Recomendação de cartas` (`R3`), `Wishlist` (`R4`) e integração real de `CompraVerificada` na `F003` de Lucas.

---

## 2. Trava Rígida de Padrões de Projeto GoF (Obrigatória)

1. **Padrão GoF EXCLUSIVO de Ricardo Freitas:** **`Observer`** (aplicado nas 4 funcionalidades).
   - `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver` (*Comprar produto*)
   - `RecomendacaoPerfilObserver` (*Recomendação de cartas*)
   - `WishlistAlertaObserver` (*Wishlist*)
   - `ColecaoPessoalObserver` (*Minha coleção*)
2. **Padrões BLOQUEADOS para Ricardo Freitas:**
   - **`Proxy`** (exclusivo de **Lucas Menezes** — **PROIBIDO** em qualquer classe de Ricardo).
   - **`Template Method` individual** (exclusivo transversal das superclasses abstratas do framework D5).
   - Padrão reservado de **Thiago Medeiros** (`Strategy`, `Decorator` ou `Iterator`).
3. **Isolamento do `Observer`:** o padrão `Observer` de Ricardo deve permanecer estritamente nos pacotes de Ricardo (`dominio-loja` e `comunidade.colecaopessoal`), **sem jamais contaminar** os pacotes de Lucas (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`) nem quebrar a auditoria de zero `Observer` nos arquivos de Lucas.

---

## 3. Stack, Arquitetura D5, Grafo Acíclico e Convenções do Repositório

- **Backend (`tcghub/`)**: Java 25, Spring Boot `4.1.1`, Framework D5 `1.0.0-SNAPSHOT`, JPA/ORM (**PostgreSQL** via Docker `tcghub/compose.yaml`, **H2** em `@DataJpaTest`), JSpecify `@NullMarked` em **todos os pacotes**, Cucumber `7.34.8`, Mockito `5.23.0`.
- **Grafo Acíclico de Subdomínios**: `loja -> comunidade -> adm -> compartilhado`.
  - `dominio-loja` pode depender de `dominio-comunidade`, `dominio-adm` e `dominio-compartilhado`.
  - `dominio-comunidade` (`ColecaoPessoal`) pode depender de `dominio-adm` e `dominio-compartilhado`, **NUNCA** de `dominio-loja`.
  - **ZERO anotações Spring** nos módulos `dominio-*`; **ZERO `@Transactional` manual** em controladores `ui-backend`; **ZERO modelo anêmico**; valores monetários sempre em `BigDecimal`.
- **Banco de Dados (DBML `10.1.1`)**:
  - Modelar tabelas de `loja` em `tcghub/docs/loja/projeto.dbml` e `ColecaoPessoal` em `tcghub/docs/comunidade/projeto.dbml`, usando **prefixos únicos de 3 letras** sem colidir com os já existentes (`USR_`, `ABR_`, `PCM_`, `PCF_`, `AMI_`, `DFA_`, `CVE_`, `AVA_`, `APR_`).
- **Frontend Standalone (`/frontend/`)**:
  - React `19.3.0` + Vite (`8.3.0`, porta `5173`) + Tailwind CSS v4 (**Design System Stitch *Nautical Blue & White Marketplace***, projeto `https://stitch.google.com/projects/18247718655827442438`, tokens em `frontend/src/styles/tokens.css`, **ZERO Bootstrap e ZERO Angular**) + TanStack Query + React Router + Zustand + React Hook Form.
  - **Fidelidade Visual Obrigatória às Telas do Documento**: todas as telas de Ricardo devem corresponder fielmente às telas e fluxos especificados em [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](requisitos/TCGHub_Funcionalidades_Ricardo.docx) (consultando o match direto no projeto Stitch em caso de dúvida visual).
  - Estruturar novas telas em `frontend/src/features/store/` (`checkout`, `recommendations`, `wishlist`) e `frontend/src/features/community/collection/` (`Minha coleção`), integrando no `HeaderNavbar` / `CommunitySubNav` e rotas de mercado (`/loja/carrinho`, `/loja/checkout`, `/loja/recomendacoes`, `/loja/wishlist`, `/comunidade/colecao`).
- **Contratos Externos & Autenticação Real**:
  - Cartas seguem contrato `https://optcgapi.com` (`card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `market_price`, `inventory_price`, `card_image`).
  - Autenticação real já persistida em `USR_USUARIO_CONTA` (`/login` e `/cadastro`); expor novas autorizações em `AutenticacaoRecurso` (`GET /backend/autenticacao`).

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

## 5. Diretrizes do `Repo Guardian` e Evolução para MVP Total

- **Sincronização e proteção contra regressões**: antes de cada etapa, rodar `git fetch origin`, `git status -u`, `git log HEAD..origin/main --oneline`; nunca quebrar testes ou contratos de Lucas (`92/92` BDD) ou Thiago.
- **Evolução progressiva para MVP Total (eliminação de mocks/atalhos)**:
  - Ao concluir **Minha coleção (`R1`)**: integrar `ColecaoPessoal` ao adapter real de `IColecaoCartaConsulta` em `infraestrutura` (substituindo o stub local usado pelo perfil comunitário de Lucas).
  - Ao concluir **Comprar produto (`R2`)**: conectar a confirmação de pagamento e reembolso de `Pedido` à projeção `CompraVerificada` de Lucas (em `infraestrutura`/`aplicacao`, respeitando o desacoplamento e sem introduzir `Observer` dentro dos pacotes de Lucas) para evoluir a `F003 — Avaliação de cartas` para fluxo 100% real.
  - Conforme o MVP completo consolidar todas as áreas: remover os atalhos de **"Acesso Rápido (Demonstração)"** de `LoginPage.tsx` e quaisquer painéis/fallbacks provisórios de demonstração.
- **Commits**: pequenos, atômicos, em **inglês** seguindo Conventional Commits (`feat(loja): ...`, `test(bdd): ...`, `feat(frontend): ...`, `docs(reports): ...`).

---

## 6. Prompt Inicial Pronto para Ricardo Freitas (Copiar e Usar com `/teamwork`)

> Copie o bloco abaixo para iniciar sua sessão de agentes e começar a implementar **funcionalidade por funcionalidade** a partir da primeira feature escolhida:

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
