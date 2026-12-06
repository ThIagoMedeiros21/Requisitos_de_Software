# Plano Técnico — Análise de Impacto T1–T4 / R3–R4 e Evolução para MVP Total (`F002` + `LoginPage`)

- **Data:** 06/12/2026
- **Base Sincronizada:** `origin/main` (`d6a1fef`, PR #1 `ThIagoMedeiros21/feat/thiago`)
- **Escopo:** Funcionalidades de Lucas Menezes (`F001`, `F002`, `F003`, `F004 + adm/F001`) e fluxo de autenticação MVP

---

## 1. Análise de Impacto (R3/R4 + T1–T4)

| Área | Entrega Recebida em `main` | Impacto / Oportunidade | Decisão Técnica |
| :--- | :--- | :--- | :--- |
| **`F001` — Perfil e amigos** | R1 (`Minha coleção`), R4 (`Wishlist`) | `ColecaoCartaConsultaInfra` já conectada à `IColecaoPessoalRepositorio` e `ICatalogoCartaConsulta`. Sem regressões. | Preservar integralmente. |
| **`F002` — Decks favoritos** | T1 (`adm/catalogo`: `IDeckRepositorio`, `ICartaRepositorio`, `IColecaoRepositorio`, `IProdutoRepositorio`) | `CatalogoDeckConsultaInfra` ainda operava sobre lista estática hardcoded de 6 decks. | Substituir o catálogo estático por consulta real aos repositórios de `adm` (`IDeckRepositorio`, `ICartaRepositorio`, `IColecaoRepositorio`, `IProdutoRepositorio`) + enriquecimento `ICatalogoCartaConsulta`, mantendo `CatalogoDeckProxy` (Proxy exclusivo) e semeando/migrando os 6 decks oficiais em `DCK_DECK` (`ComunidadeConfiguracao`). |
| **`F003` — Avaliação de cartas** | R2 (`CompraVerificadaPedidoObserver`), T2 (`PedidoLojaSincronizacaoInfra.encerrar`) | Fluxo real de compra/reembolso já ativo; apenas comentário/teste residual citava "pedidos demonstrativos" em `reviewsUiStore`. | Atualizar descrição residual em `reviewsUiStore.ts` e `reviewsUiStore.test.ts` para "pedidos verificados". |
| **`F004` + `adm/F001` — Aberturas** | T1–T4 no `AdminNavbar` e `docs/adm/projeto.cml` | `AdminNavbar` preserva `/adm/aberturas`; `Abertura` e `AnimeThemesCatalogoProxy` intactos; 5 `.cml` válidos. | Preservar integralmente. |
| **Autenticação (`LoginPage.tsx`)** | Todas as 12 funcionalidades do MVP integradas em `main` | Bloco **"Acesso Rápido (Demonstração)"** (`CONTAS_DEMO`) ainda presente na tela de login. | Remover `CONTAS_DEMO`, `acessoRapido` e o painel demonstrativo de `LoginPage.tsx`, mantendo apenas autenticação real por credenciais e cadastro real. |

---

## 2. Conformidade Arquitetural & Trava GoF

- **Lucas Menezes:** Exclusivamente **`Proxy`** (`PerfilComunitarioVisibilidadeProxy`, `CatalogoDeckProxy`, `AvaliacaoElegibilidadeProxy`, `AberturaPreferidaPrivacidadeProxy`, `AnimeThemesCatalogoProxy`). **Zero `Observer`**.
- **Grafo Acíclico:** `loja -> comunidade -> adm -> compartilhado` mantido estritamente, sem acesso de `F002` ao banco de `loja`.
- **Preservação de Equipes:** Nenhum arquivo de domínio/aplicação/infraestrutura/frontend de Ricardo Freitas ou Thiago Medeiros alterado.
