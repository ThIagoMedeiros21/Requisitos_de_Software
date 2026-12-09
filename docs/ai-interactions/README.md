# Governança de IA e Registro de Interações — TCGHub

> [!IMPORTANT]
> Este índice atende explicitamente ao requisito **IA** do **Slide 7** de [Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf) (*"Declaração de não uso — Caso contrário, entregar interações com IAs"*), reunindo a declaração transparente de uso de Inteligência Artificial e o catálogo completo de **todos os registros de sessões** do projeto **TCGHub**.

---

## 1. Declaração Transparente de Uso de Inteligência Artificial

Os integrantes do grupo (**Lucas Menezes**, **Ricardo Freitas** e **Thiago Medeiros**) declaram de forma transparente que **utilizaram ferramentas de Inteligência Artificial** como apoio ao longo do planejamento, modelagem, desenvolvimento, especificação/execução de testes e auditoria arquitetural do sistema **TCGHub**.

### 1.1 Ferramentas e Papéis Empregados

- **Plataformas e modelos utilizados:**
  - **Antigravity** com orquestração multiagente (*Teamwork / enxame coordenado*), empregada nas Ondas iniciais, nas entregas de **Lucas Menezes**, nas entregas de **Ricardo Freitas (`R1`–`R4`)** e nas integrações e auditorias transversais;
  - **Claude Code** (extensão do VS Code, modelo *Claude Opus 5.5*), empregado nas entregas de **Thiago Medeiros (`T1`–`T4` e Onda 1)**, no ajuste pós-entrega do *Avise-me* e na geração do Mapa de Histórias interativo em HTML.
- **Papéis especializados definidos em [AGENTS.md](../../AGENTS.md) e [`.agents/skills/`](../../.agents/skills/):**
  - `architect` — DDD estratégico/tático, Context Mapper (`.cml`), DBML (`.dbml`), Clean Architecture e trava rígida GoF;
  - `designer` — Linguagem Onipresente, User Story Map e fidelidade visual aos protótipos de alta fidelidade;
  - `backend-developer` — Java 25, Spring Boot 4.1.1, Framework D5, JPA/ORM e Step Definitions Cucumber/Mockito;
  - `frontend-developer` — React 19, Vite, Tailwind CSS v4 (Design System Stitch *Nautical Blue & White Marketplace*), TanStack Query, React Router e Zustand;
  - `qa-engineer` — Especificação BDD em Gherkin (`# language: pt`) e validação da suíte Cucumber;
  - `supervisor` — Auditoria independente de planejamento (Etapa 2) e conformidade final (Etapa 5), emissão de relatórios em [docs/reports/](../reports/README.md) e governança de IA;
  - `repo-guardian` — Monitoramento de mudanças entre equipes, análise de impacto entre subdomínios e preparação de entregas incrementais.

### 1.2 Revisão Humana e Validação Automatizada Obrigatória

O uso de IAs no TCGHub seguiu governança estrita ([AGENTS.md](../../AGENTS.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md) e `docs/team-{lucas,ricardo,thiago}.md`):

1. **Supervisão e gates humanos:** cada funcionalidade respeitou o workflow obrigatório de 5 etapas (*Planejar → Validar planejamento → Gate humano → Implementar → Validar BDD → Auditar e relatar*), com aprovação explícita do integrante responsável antes da implementação e revisão das regras de negócio, telas e decisões arquiteturais.
2. **Validação automatizada independente:** nenhum artefato produzido por IA foi aceito sem verificação objetiva por ferramentas determinísticas:
   - **Context Mapper CLI `v6.12.0`** para sintaxe e aciclicidade dos arquivos `.cml` (`loja → comunidade → adm → compartilhado`);
   - **Cucumber `7.34.8` + JUnit Platform Suite + Mockito `5.23.0`** para execução dos cenários BDD em português;
   - **JUnit 5 (`@DataJpaTest` em H2 e `@SpringBootTest`) + ErrorProne / NullAway (`@NullMarked`)** no backend Maven;
   - **Vitest (`pnpm test`) e TypeScript / Vite (`pnpm build`)** no frontend standalone em `frontend/`;
   - **Docker Compose (`tcghub/compose.yaml`) com PostgreSQL 17** e smoke tests HTTP ao vivo contra `tcghub/ui-backend`.
3. **Rastreabilidade integral:** toda sessão relevante gerou um registro dedicado nesta pasta (`docs/ai-interactions/`) vinculado ao respectivo relatório de auditoria em [docs/reports/README.md](../reports/README.md).

---

## 2. Índice Completo de Registros de Interação com IA

> [!NOTE]
> Total catalogado nesta pasta: **36 registros consolidados** + **1 registro final em preparação** (`auditoria-geral-final-ia.md`).

### 2.1 Ondas Iniciais e Equipe Lucas Menezes (`14` registros)

| Data | Fase / Funcionalidade | Escopo Resumido | Registro de IA | Relatório Correspondente |
| :---: | :--- | :--- | :--- | :--- |
| 21/11/2026 | Onda 1 — Governança e BDD | Governança raiz, trava GoF, `.feature` e esqueletos Cucumber (Lucas + Ricardo) | [onda-1-interacao-ia.md](onda-1-interacao-ia.md) | [onda-1-bdd-cucumber.md](../reports/onda-1-bdd-cucumber.md) |
| 21/11/2026 | Onda 2 — Planejamento Lucas | DDD preliminar, especificações `F001`–`F004`/`adm/F001`, `.cml`, `.dbml` e protótipos | [onda-2-planejamento-ia.md](onda-2-planejamento-ia.md) | [onda-2-planejamento.md](../reports/onda-2-planejamento.md) |
| 21/11/2026 | Onda 2 — Incorporação CML | Adaptação e incorporação dos modelos `.cml` de Ricardo e Thiago ao padrão D5 | [onda-2-incorporacao-cml-ia.md](onda-2-incorporacao-cml-ia.md) | [onda-2-incorporacao-cml.md](../reports/onda-2-incorporacao-cml.md) |
| 21/11/2026 | Etapa 3.0 — Docker e Governança | Ambiente Docker (`PostgreSQL 17` + `ui-backend`), `pnpm dev` e governança técnica | [etapa-3-0-docker-e-governanca-ia.md](etapa-3-0-docker-e-governanca-ia.md) | [etapa-3-0-docker-e-governanca.md](../reports/etapa-3-0-docker-e-governanca.md) |
| 21/11/2026 | Etapa 3.1 — Planejamento (`F001`) | Planejamento técnico fatiado de `comunidade / F001 — Perfil e amigos` | [etapa-3-1-planejamento-ia.md](etapa-3-1-planejamento-ia.md) | [etapa-3-1-planejamento.md](../reports/etapa-3-1-planejamento.md) |
| 21/11/2026 | Etapa 3.1 — Implementação (`F001`) | Implementação, BDD e auditoria de `comunidade / F001 — Perfil e amigos` | [etapa-3-1-perfil-e-amigos-ia.md](etapa-3-1-perfil-e-amigos-ia.md) | [etapa-3-1-perfil-e-amigos.md](../reports/etapa-3-1-perfil-e-amigos.md) |
| 21/11/2026 | Etapa 3.1 — Frontend Stitch e Auth | Desacoplamento `/frontend/`, Design System Stitch, cadastro/login real e contratos `optcgapi.com`/`animethemes.moe` | [etapa-3-1-correcao-frontend-stitch-ia.md](etapa-3-1-correcao-frontend-stitch-ia.md) | [etapa-3-1-correcao-frontend-stitch.md](../reports/etapa-3-1-correcao-frontend-stitch.md) |
| 21/11/2026 | Etapa 3.2 — Planejamento (`F002`) | Planejamento e validação de `comunidade / F002 — Decks favoritos` | [etapa-3-2-planejamento-ia.md](etapa-3-2-planejamento-ia.md) | [etapa-3-2-planejamento.md](../reports/etapa-3-2-planejamento.md) |
| 21/11/2026 | Etapa 3.2 — Implementação (`F002`) | Implementação, BDD e auditoria de `comunidade / F002 — Decks favoritos` | [etapa-3-2-decks-favoritos-ia.md](etapa-3-2-decks-favoritos-ia.md) | [etapa-3-2-decks-favoritos.md](../reports/etapa-3-2-decks-favoritos.md) |
| 21/11/2026 | Etapa 3.3 — Planejamento (Aberturas) | Planejamento de `adm / F001` e `comunidade / F004 — Aberturas de One Piece` | [etapa-3-3-planejamento-ia.md](etapa-3-3-planejamento-ia.md) | [etapa-3-3-planejamento.md](../reports/etapa-3-3-planejamento.md) |
| 21/11/2026 | Etapa 3.3 — Implementação (Aberturas) | Implementação, BDD e auditoria de `adm / F001` + `comunidade / F004` | [etapa-3-3-aberturas-ia.md](etapa-3-3-aberturas-ia.md) | [etapa-3-3-aberturas.md](../reports/etapa-3-3-aberturas.md) |
| 23/11/2026 | Etapa 3.4 — Planejamento (`F003`) | Planejamento e validação de `comunidade / F003 — Avaliação de cartas` | [etapa-3-4-planejamento-ia.md](etapa-3-4-planejamento-ia.md) | [etapa-3-4-planejamento.md](../reports/etapa-3-4-planejamento.md) |
| 23/11/2026 | Etapa 3.4 — Implementação (`F003`) | Implementação, BDD e fechamento das 4 funcionalidades de Lucas Menezes | [etapa-3-4-avaliacao-de-cartas-ia.md](etapa-3-4-avaliacao-de-cartas-ia.md) | [etapa-3-4-avaliacao-de-cartas.md](../reports/etapa-3-4-avaliacao-de-cartas.md) |
| 28/11/2026 | Auditoria Visual — Telas Lucas | Comparação e adaptação visual das 19 telas oficiais de Lucas Menezes | [auditoria-visual-telas-lucas-ia.md](auditoria-visual-telas-lucas-ia.md) | [auditoria-visual-telas-lucas.md](../reports/auditoria-visual-telas-lucas.md) |

---

### 2.2 Equipe Ricardo Freitas — `R1` a `R4` (`8` registros)

| Data | Etapa / Funcionalidade | Escopo Resumido | Registro de IA | Relatório Correspondente |
| :---: | :--- | :--- | :--- | :--- |
| 28/11/2026 | `R1` — Planejamento (`comunidade/F005`) | Planejamento e validação de `Minha coleção` (padrão `Observer`) | [etapa-ricardo-1-planejamento-ia.md](etapa-ricardo-1-planejamento-ia.md) | [etapa-ricardo-1-planejamento.md](../reports/etapa-ricardo-1-planejamento.md) |
| 30/11/2026 | `R1` — Implementação (`comunidade/F005`) | Backend, frontend, BDD (`9/9`) e auditoria de `Minha coleção` | [etapa-ricardo-1-minha-colecao-ia.md](etapa-ricardo-1-minha-colecao-ia.md) | [etapa-ricardo-1-minha-colecao.md](../reports/etapa-ricardo-1-minha-colecao.md) |
| 30/11/2026 | `R2` — Planejamento (`loja/F001`) | Planejamento e validação de `Comprar produto` (checkout, frete, reserva, `Observer`) | [etapa-ricardo-2-planejamento-ia.md](etapa-ricardo-2-planejamento-ia.md) | [etapa-ricardo-2-planejamento.md](../reports/etapa-ricardo-2-planejamento.md) |
| 30/11–01/12/2026 | `R2` — Implementação (`loja/F001`) | Backend, frontend, BDD (`21/21`), ponte `CompraVerificada` e auditoria | [etapa-ricardo-2-comprar-produto-ia.md](etapa-ricardo-2-comprar-produto-ia.md) | [etapa-ricardo-2-comprar-produto.md](../reports/etapa-ricardo-2-comprar-produto.md) |
| 01/12/2026 | `R3` — Planejamento (`loja/F002`) | Planejamento e validação de `Recomendação de cartas` | [etapa-ricardo-3-planejamento-ia.md](etapa-ricardo-3-planejamento-ia.md) | [etapa-ricardo-3-planejamento.md](../reports/etapa-ricardo-3-planejamento.md) |
| 01–02/12/2026 | `R3` — Implementação (`loja/F002`) | Backend, frontend, BDD (`10/10`), perfil de consumo `Observer` e auditoria | [etapa-ricardo-3-recomendacao-de-cartas-ia.md](etapa-ricardo-3-recomendacao-de-cartas-ia.md) | [etapa-ricardo-3-recomendacao-de-cartas.md](../reports/etapa-ricardo-3-recomendacao-de-cartas.md) |
| 02/12/2026 | `R4` — Planejamento (`loja/F003`) | Planejamento, reconciliação Iteração 2 e validação de `Wishlist` | [etapa-ricardo-4-planejamento-ia.md](etapa-ricardo-4-planejamento-ia.md) | [etapa-ricardo-4-planejamento.md](../reports/etapa-ricardo-4-planejamento.md) |
| 05/12/2026 | `R4` — Implementação (`loja/F003`) | Integração final, presentes/alertas `Observer`, BDD (`11/11`) e fechamento de Ricardo | [etapa-ricardo-4-wishlist-ia.md](etapa-ricardo-4-wishlist-ia.md) | [etapa-ricardo-4-wishlist.md](../reports/etapa-ricardo-4-wishlist.md) |

---

### 2.3 Equipe Thiago Medeiros — `T1` a `T4` (`10` registros)

| Data | Etapa / Funcionalidade | Escopo Resumido | Registro de IA | Relatório Correspondente |
| :---: | :--- | :--- | :--- | :--- |
| 02/12/2026 | Onda 1 — BDD Thiago (`adm`) | Governança, trava `Strategy`, 4 `.feature` e esqueletos Cucumber de `T1`–`T4` | [onda-1-thiago-interacao-ia.md](onda-1-thiago-interacao-ia.md) | [onda-1-bdd-cucumber-thiago.md](../reports/onda-1-bdd-cucumber-thiago.md) |
| 02/12/2026 | `T1` — Planejamento (`adm/F002`) | Planejamento de `Gestão do catálogo` (`ValidacaoCategoriaProdutoStrategy`) | [etapa-thiago-1-planejamento-ia.md](etapa-thiago-1-planejamento-ia.md) | [etapa-thiago-1-planejamento.md](../reports/etapa-thiago-1-planejamento.md) |
| 02/12/2026 | `T1` — Implementação (`adm/F002`) | Implementação backend/frontend, BDD e auditoria de `Gestão do catálogo` | [etapa-thiago-1-gestao-do-catalogo-ia.md](etapa-thiago-1-gestao-do-catalogo-ia.md) | [etapa-thiago-1-gestao-do-catalogo.md](../reports/etapa-thiago-1-gestao-do-catalogo.md) |
| 02/12/2026 | `T2` — Planejamento (`adm/F003`) | Planejamento de `Gestão de pedidos` (`EncerramentoFinanceiroPedidoStrategy`) | [etapa-thiago-2-planejamento-ia.md](etapa-thiago-2-planejamento-ia.md) | [etapa-thiago-2-planejamento.md](../reports/etapa-thiago-2-planejamento.md) |
| 02/12/2026 | `T2` — Implementação (`adm/F003`) | Implementação backend/frontend, BDD e auditoria de `Gestão de pedidos` | [etapa-thiago-2-gestao-de-pedidos-ia.md](etapa-thiago-2-gestao-de-pedidos-ia.md) | [etapa-thiago-2-gestao-de-pedidos.md](../reports/etapa-thiago-2-gestao-de-pedidos.md) |
| 04/12/2026 | `T3` — Planejamento (`adm/F004`) | Planejamento de `Dashboard de vendas` (`GranularidadeTemporalStrategy`) | [etapa-thiago-3-planejamento-ia.md](etapa-thiago-3-planejamento-ia.md) | [etapa-thiago-3-planejamento.md](../reports/etapa-thiago-3-planejamento.md) |
| 04/12/2026 | `T3` — Implementação (`adm/F004`) | Implementação backend/frontend, BDD e auditoria de `Dashboard de vendas` | [etapa-thiago-3-dashboard-de-vendas-ia.md](etapa-thiago-3-dashboard-de-vendas-ia.md) | [etapa-thiago-3-dashboard-de-vendas.md](../reports/etapa-thiago-3-dashboard-de-vendas.md) |
| 04/12/2026 | `T4` — Planejamento (`adm/F005`) | Planejamento de `Avise-me` (`CanalNotificacaoStrategy`) | [etapa-thiago-4-planejamento-ia.md](etapa-thiago-4-planejamento-ia.md) | [etapa-thiago-4-planejamento.md](../reports/etapa-thiago-4-planejamento.md) |
| 06/12/2026 | `T4` — Implementação (`adm/F005`) | Implementação backend/frontend, BDD e fechamento das 4 entregas de Thiago | [etapa-thiago-4-avise-me-ia.md](etapa-thiago-4-avise-me-ia.md) | [etapa-thiago-4-avise-me.md](../reports/etapa-thiago-4-avise-me.md) |
| 08/12/2026 | Ajuste pós-entrega (`T1`/`T4`) | Ajuste para habilitar `Avise-me` por padrão no cadastro de produtos (`AVISE_ME_PADRAO = true`) | [ajuste-avise-me-habilitado-por-padrao-ia.md](ajuste-avise-me-habilitado-por-padrao-ia.md) | — *(validação registrada no próprio log)* |

---

### 2.4 Integração, Reestruturação de Plataformas, De-mocking e Auditorias Transversais (`4` consolidados + `1` final)

| Data | Atividade Transversal | Escopo Resumido | Registro de IA | Relatório Correspondente |
| :---: | :--- | :--- | :--- | :--- |
| 01/12/2026 | Reestruturação de Plataformas e 2 Shells | Unificação de rotas (`AppShell` + `AdminShell`), Homepage pública, Waifus e Autocomplete AnimeThemes (`Proxy`) | [reestruturacao-plataformas-homepage-autocomplete-ia.md](reestruturacao-plataformas-homepage-autocomplete-ia.md) | [reestruturacao-plataformas-homepage-autocomplete.md](../reports/reestruturacao-plataformas-homepage-autocomplete.md) |
| 01/12/2026 | Integração `R1`/`R2` e De-mocking `F003` | Sincronização `repo-guardian` das entregas `R1`/`R2` e remoção de endpoints/botões demo em `F003` | [repo-guardian-integracao-r1-r2-ia.md](repo-guardian-integracao-r1-r2-ia.md) | [repo-guardian-integracao-r1-r2.md](../reports/repo-guardian-integracao-r1-r2.md) |
| 06/12/2026 | Mapa de Histórias Completo (HTML) | Construção do quadro interativo unificado (`12` objetivos, `46` atividades, `154` cartões) em [mapa-de-historias.html](../user-story-map/mapa-de-historias.html) | [mapa-de-historias-completo-ia.md](mapa-de-historias-completo-ia.md) | — *(artefato validado via Playwright no próprio log)* |
| 06/12/2026 | Integração `T1`–`T4` e De-mocking MVP | Análise de impacto do PR `T1`–`T4` + `R3`/`R4`, integração real de `F002` ao catálogo `adm` e limpeza de `LoginPage` | [repo-guardian-integracao-t1-t4-mvp-ia.md](repo-guardian-integracao-t1-t4-mvp-ia.md) | [repo-guardian-integracao-t1-t4-mvp.md](../reports/repo-guardian-integracao-t1-t4-mvp.md) |
| 08/12/2026 | Auditoria Geral Final (Fechamento) | Registro consolidado da rodada final de higiene documental, revalidação completa e fechamento do projeto | [auditoria-geral-final-ia.md](auditoria-geral-final-ia.md) | [auditoria-geral-final.md](../reports/auditoria-geral-final.md) |

---

### 2.5 Históricos Completos de Conversas por Integrante

| Integrante | Pasta | Histórico Exportado |
| :--- | :--- | :--- |
| **Lucas Menezes** | `conversas/lucas/` | [conversa-antigravity-tcghub.md](conversas/lucas/conversa-antigravity-tcghub.md) *(160 interações, 21/11/2026 a 08/12/2026)* |
| **Ricardo Freitas** | `conversas/ricardo/` | *A adicionar pelo integrante* |
| **Thiago Medeiros** | `conversas/thiago/` | *A adicionar pelo integrante* |

---

## 3. Links Relacionados

- [AGENTS.md](../../AGENTS.md) — Governança raiz, stack, Clean Architecture, trava rígida GoF e workflow obrigatório
- [docs/reports/README.md](../reports/README.md) — Índice completo de relatórios de planejamento e auditoria
- [docs/requisitos/Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf) — Enunciado oficial da disciplina (Slide 7: Governança de IA)
