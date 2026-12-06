# Protótipos de Alta Fidelidade, Design System e Fluxos de Tela — TCGHub

> [!NOTE]
> Artefato de **DDD Preliminar, Design System e UX** cobrindo integralmente as **4 funcionalidades de Lucas Menezes** (`Onda 2`: `Perfil e amigos`, `Decks favoritos`, `Avaliação de cartas` e `Abertura preferida do anime One Piece`, incluindo `adm`) e as **4 entregas de Ricardo Freitas** (**`R1 — Minha coleção`** em `comunidade / F005`, **`R2 — Comprar produto`** em `loja / F001`, **`R3 — Recomendação de cartas`** em `loja / F002` e **`R4 — Wishlist`** em `loja / F003`), em conformidade com [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [docs/team-ricardo.md](../team-ricardo.md), [frontend-developer](../../.agents/skills/frontend-developer/SKILL.md) e o Design System Stitch **`Nautical Blue & White Marketplace`** (`https://stitch.google.com/projects/18247718655827442438`).

---

## 1. Arquitetura Frontend Standalone (`/frontend`) e Design System Stitch

### 1.1 Stack e Estrutura Feature-Based (`/frontend/src/`)
- **Aplicação Desacoplada**: O frontend vive na raiz em `/frontend/` (independente do módulo Maven `tcghub/`), construído com **React 19.3.0**, **Vite 8.3.0**, **Tailwind CSS v4 (`@tailwindcss/vite`)**, **React Router 8.5.0**, **TanStack Query 5.104.0**, **React Hook Form 7.90.0** e **Zustand 5.1.0** — **sem Bootstrap** e **sem Angular**.
- **Organização de Diretórios**:
  - `src/styles/` — Design tokens CSS + `@theme` Tailwind v4 ([tokens.css](../../frontend/src/styles/tokens.css)) e estilos globais ([globals.css](../../frontend/src/styles/globals.css)).
  - `src/lib/` — Cliente HTTP (`fetch` + CSRF/sessão para `/backend/...`), instância do `QueryClient` e utilitários compartilhados.
  - `src/stores/` — Stores Zustand exclusivamente para estado efêmero de UI (abas ativas, modais abertos, filtros locais).
  - `src/components/layout/` — `AppHeader` (navegação principal + busca global `⌘K` + badge de carrinho + menu do perfil), `MobileDrawer`, `CommunitySubNav` (pílulas da comunidade) e banners de notificação.
  - `src/features/auth/` — Autenticação (`/login`, contexto de sessão e `RequireAuth`).
  - `src/features/community/` — Componentes, hooks TanStack Query e formulários de `PerfilComunitario`, `Amizade`, `DeckFavorito`, `AvaliacaoProduto`, `AberturaPreferida` e `ColecaoPessoal` (`collection/`, `R1`).
  - `src/features/store/checkout/` — Componentes, hooks TanStack Query, formulários e páginas de `Comprar produto` (`R2`: catálogo, detalhes de variantes/simulação de frete, carrinho, checkout, endereços, pagamento `PIX`/`CARTAO`, retentativa/expiração, histórico e rastreamento de pedidos).
  - `src/features/store/recommendations/` — Componentes, hooks TanStack Query, modal `Personalizar Recomendações`, painel `Por quê?` e página de `Recomendação de cartas` (`R3`: `Para Você` + `Populares`).
  - `src/features/store/wishlist/` — Componentes, hooks TanStack Query, modais (`Adicionar Carta à Wishlist` + `Checkout de Presente`), central de alertas (`NotificacaoWishlist`) e páginas de `Wishlist` (`R4`: `/loja/wishlist` e `/loja/wishlist/publica/:token`).
  - `src/routes/` — Mapeamento de rotas de mercado em React Router (`lazy` + `ErrorBoundary`).
- **Integração com BFF (`/backend/...`)**: O servidor Vite (`pnpm dev` na porta `5173`) faz proxy para o `ui-backend` Spring Boot (`http://localhost:8080/backend/...`), preservando os endpoints REST do BFF sem acoplar o roteamento visual do React às convenções internas de backend.

### 1.2 Tabela Completa de Tokens CSS — *Nautical Blue & White Marketplace*

Fonte oficial: Stitch (`projects/18247718655827442438/screens/9084713632167662986` — `DESIGN.md`), implementados em [tokens.css](../../frontend/src/styles/tokens.css) (`:root` + `@theme` Tailwind v4) e [globals.css](../../frontend/src/styles/globals.css).

#### Cores Semânticas e de Marca

| Categoria | Token CSS (`:root` / `@theme`) | Valor Hex | Papel na Interface |
| :--- | :--- | :--- | :--- |
| **Marca Náutica** | `--color-deep-navy` | `#0a2540` | Âncora estrutural: cabeçalhos, abas ativas, texto principal, pílulas de raridade (`LÍDER / SEC`, `SR`) |
| **Marca Náutica** | `--color-ocean-blue` | `#0f4c81` | Ação primária (CTAs: *Adicionar*, *Ver Perfil*, *Salvar Avaliação*), anéis de foco, ícones de destaque |
| **Marca Náutica** | `--color-primary` | `#00355f` | Estado ativo no header superior (`Comunidade`), marca *TCGHub* |
| **Marca Náutica** | `--color-cobalt-accent` | `#2563eb` | Micro-acentos, indicador de aba ativa, indicador online, tendências e links (`Mkt Base`) |
| **Marca Náutica** | `--color-sky-tint` | `#e0ecf8` | Hover suave de botões secundários, badges informativos (`4 de 4 slots preenchidos`, `Colecionador Verificado`) |
| **Superfícies** | `--color-surface` / `--color-background` | `#f6fafe` | Canvas principal da aplicação (`bg-surface`) |
| **Superfícies** | `--color-pure-white` / `--color-surface-container-lowest` | `#ffffff` | Cards de perfil/colecionador/carta, modais, barra de subnavegação (`bg-pure-white`) |
| **Superfícies** | `--color-off-white-bg` / `--color-surface-container-low` | `#f0f4f8` | Campos internos, placeholders de imagem, botões neutros e caixas de resumo |
| **Superfícies** | `--color-surface-container` | `#eaeef2` | Hover de superfícies neutras, badges secundários |
| **Superfícies** | `--color-surface-container-high` / `-highest` | `#e4e9ed` / `#dfe3e7` | Containers terciários e estados pressionados |
| **Superfícies** | `--color-surface-dim` | `#d6dade` | Divisores de baixa ênfase |
| **Superfícies** | `--color-inverse-surface` / `--color-inverse-on-surface` | `#2c3134` / `#edf1f5` | Tooltips e toasts escuros |
| **Texto & Bordas** | `--color-text-primary` / `--color-on-surface` | `#0a2540` / `#171c1f` | Títulos e texto principal |
| **Texto & Bordas** | `--color-text-muted` / `--color-on-surface-variant` | `#475569` / `#42474f` | Bios, subtítulos, metadados e rótulos secundários |
| **Texto & Bordas** | `--color-secondary` | `#49607e` | Ícones auxiliares e textos de apoio na subnavegação |
| **Texto & Bordas** | `--color-outline` / `--color-outline-variant` | `#727780` / `#c2c7d1` | Placeholders e contornos de suporte |
| **Texto & Bordas** | `--color-ice-border` / `--color-steel-border` | `#e2e8f0` / `#cbd5e1` | Bordas 1px de cards (`border-ice-border`) e anéis de inputs (`ring-steel-border`) |
| **Status Monocromático** | `--color-status-positive-bg` / `-text` | `#ebf5ff` / `#1d4ed8` | Elegível, *Amigo Mútuo*, *Compra Verificada*, *Em Estoque* |
| **Status Monocromático** | `--color-status-warning-bg` / `-text` | `#f0f7ff` / `#1e40af` | Avisos de duplicidade já existente, baixa disponibilidade |
| **Status Monocromático** | `--color-status-critical-bg` / `-text` | `#0a2540` / `#ffffff` | Alertas críticos de alto contraste |
| **Erro de Domínio** | `--color-error` / `-container` / `--color-on-error-container` | `#ba1a1a` / `#ffdad6` / `#93000a` | Validações rejeitadas (autoamizade, apelido em uso, nota inválida) |

#### Tipografia, Espaçamento, Raios e Elevação

| Grupo | Tokens Principais | Valores | Uso |
| :--- | :--- | :--- | :--- |
| **Famílias** | `--font-display`, `--font-sans` | `Montserrat`, `Inter` | Títulos geométricos (`Montserrat`) + corpo/UI/tabelas (`Inter`) |
| **Display & Títulos** | `display-lg`, `headline-xl`, `headline-lg`, `headline-md`, `headline-sm` | `48/56px (800)`, `36/44px (700)`, `24/32px (700)`, `20/28px (600)`, `16/24px (600)` | Títulos de página, seções, modais e cards |
| **Corpo & Rótulos** | `body-lg`, `body-md`, `body-sm`, `label-md`, `label-sm` | `16/24px (400)`, `14/20px (400)`, `12/16px (400)`, `14/20px (500)`, `12/16px (600)` | Descrições, abas, botões, chips e mensagens de erro |
| **Numéricos Tabulares** | `tabular-price`, `tabular-stat`, `.tabular-nums` | `18/24px (700)`, `14/20px (600)` + `tabular-nums` | Preços (`R$ 1.850,00`), códigos (`OP01-001`), contagens e rankings |
| **Espaçamento (Base 8pt)** | `space-xs..xxl`, `gutter`, `gutter-md`, `margin`, `margin-md`, `margin-lg` | `0.25rem` (`4px`), `0.5rem`, `1rem`, `1.5rem`, `2rem`, `3rem` | Ritmo interno de cards, grids (`gap-space-md`) e container (`max-w-7xl px-margin md:px-margin-lg`) |
| **Raios** | `--radius-sm`, `--radius-md`, `--radius-lg`, `--radius-xl`, `--radius-2xl`, `--radius-full` | `0.25rem`, `0.375rem` (`6px`), `0.5rem` (`8px`), `0.75rem` (`12px`), `1rem` (`16px`), `9999px` | Molduras de cartas (`6px`), botões/inputs (`8px`), cards (`12px`/`16px`), chips (`full`) |
| **Sombras Náuticas** | `--shadow-level-1` .. `--shadow-level-4` | Níveis 1–4 com tint `#0a2540` | Repouso de card, hover elevado, drawer lateral e backdrop/modal |

---

## 2. Mapeamento: Telas do Drive (`requisitos`) ↔ Stitch Screen IDs ↔ Rotas/Componentes `/frontend/src/`

| Protótipo (Drive) | Título / Fluxo | Stitch Screen ID (`projects/18247718655827442438/screens/...`) | Rota Frontend (`/frontend`) | Componente(s) React (`src/...`) & Endpoints BFF |
| :--- | :--- | :--- | :--- | :--- |
| *(Acesso)* | Autenticação do usuário | — | `/login` | `features/auth/LoginPage.tsx` (`GET/POST /backend/autenticacao`) |
| **P01** | Visão geral do perfil (próprio e público) | `a20513d71abd449ba2b482f6bcc24089` (`comunidade_perfil_rede_amigos.html`) / `9b383bb48db94fe485d3e71979323c57` (`perfil_mugiwara_luffy.html`) | `/comunidade/perfil`<br>`/comunidade/perfil/:id` | `features/community/profile/ProfilePage.tsx`, `ProfileHeaderCard.tsx`, `CommunitySubNav.tsx`<br>BFF: `GET /backend/comunidade/perfil-comunitario/visualizacao`, `GET .../:id/visualizacao` |
| **P02** | Edição do perfil (Modal) | `14474086553e45008b8331db0009b212` (`meu_perfil_modal_editar.html`) | Modal em `/comunidade/perfil` | `features/community/profile/EditProfileModal.tsx`<br>BFF: `GET .../:id/alteracao`, `POST .../:id/alterar` |
| **P03** | Cartas favoritas preenchidas (4 slots) | `a20513d71abd449ba2b482f6bcc24089` | `/comunidade/perfil` | `features/community/profile/FavoriteCardsGrid.tsx`<br>BFF: `POST .../:id/remover-destaque` |
| **P04** | Espaço disponível nas cartas favoritas | `a20513d71abd449ba2b482f6bcc24089` (estado `< 4` slots) | `/comunidade/perfil` | `features/community/profile/FavoriteCardsGrid.tsx` |
| **P05** | Seleção de carta favorita (Modal) | `a20513d71abd449ba2b482f6bcc24089` (modal *Escolher Carta Favorita*) | Modal em `/comunidade/perfil` | `features/community/profile/SelectFavoriteCardModal.tsx`<br>BFF: `POST .../:id/fixar-destaque` |
| **P19** | Buscar colecionadores e solicitar amizade | `41b6841da5df4aa1933c977876f1b673` (`buscar_colecionadores.html`) | `/comunidade/colecionadores` | `features/community/friends/FindCollectorsPage.tsx`<br>BFF: `GET /backend/comunidade/amizade/inclusao`, `POST /backend/comunidade/amizade/incluir` |
| **P20** | Rede de amigos e solicitações pendentes | `f30b49e5ac5b47f793be5f623ad26d43` (`rede_de_amigos.html`) | `/comunidade/amigos` | `features/community/friends/FriendsNetworkPage.tsx`<br>BFF: `GET /backend/comunidade/amizade/pesquisa`, `POST .../aceitar`, `recusar`, `cancelar`, `remover` |
| **P06** | Perfil com decks e wishlist | `a778927205374bb68481d5bb1f1dc11d` / `9b383bb48db94fe485d3e71979323c57` | `/comunidade/perfil`<br>`/comunidade/perfil/:id` | `features/community/decks/components/FavoriteDecksProfileCard.tsx` (em `ProfilePage.tsx`)<br>BFF: `GET /backend/comunidade/deck-favorito/perfil/{perfilId}` |
| **P07** | Lista de decks favoritos | `a778927205374bb68481d5bb1f1dc11d` | `/comunidade/decks-favoritos` | `features/community/decks/pages/FavoriteDecksPage.tsx`, `stores/decksUiStore.ts`<br>BFF: `GET /backend/comunidade/deck-favorito/pesquisa`, `POST .../{deckId}/excluir`, `POST .../ocultar`, `POST .../reexibir` |
| **P08** | Adicionar deck favorito (Modal/Drawer) | `a778927205374bb68481d5bb1f1dc11d` (modal *Adicionar Deck Favorito*) | Modal em `/comunidade/decks-favoritos` e `/comunidade/perfil` | `features/community/decks/components/AddFavoriteDeckModal.tsx`<br>BFF: `GET /backend/comunidade/deck-favorito/catalogo?termo=&cor=`, `POST /backend/comunidade/deck-favorito/incluir` |
| **P09** | Composição do deck favorito (Modal) | `d26c9d5f978f422fa021153ec9cfe885` | Modal em `/comunidade/decks-favoritos` e `/comunidade/perfil/:id` | `features/community/decks/components/DeckCompositionModal.tsx`, `utils/bandaiExport.ts`<br>BFF: `GET /backend/comunidade/deck-favorito/{deckId}/composicao` |
| **P10** | Catálogo/Coleção como entrada de avaliações | `7e79485c587349ceab386d8665df5bbc` / `8bd5dfb86e354c6ab97f7f7e8b426090` | `/comunidade/avaliacoes` | `features/community/reviews/pages/CardReviewsCatalogPage.tsx`, `stores/reviewsUiStore.ts`<br>BFF: `GET /backend/comunidade/avaliacao-produto/catalogo?termo=` |
| **P11** | Detalhes da carta e avaliações | `21c3501f0e844d2388377f55414687b4` | `/comunidade/avaliacoes/:produtoId` | `features/community/reviews/pages/CardReviewDetailPage.tsx`<br>BFF: `GET /backend/comunidade/avaliacao-produto/{produtoId}/pesquisa` |
| **P12** | Avaliações da comunidade (média, distribuição e selo) | `21c3501f0e844d2388377f55414687b4` | `/comunidade/avaliacoes/:produtoId` | `features/community/reviews/components/StarRating.tsx`, `RatingDistributionBars.tsx`<br>BFF: `GET /backend/comunidade/avaliacao-produto/{produtoId}/pesquisa`, `POST .../compras/registrar`, `POST .../compras/{pedidoId}/reembolsar` |
| **P13** | Nova avaliação (Modal) | `c10dd91737b54bf49b75fb52fefae957` | Modal em `/comunidade/avaliacoes` e `/comunidade/avaliacoes/:produtoId` | `features/community/reviews/components/ReviewFormModal.tsx`<br>BFF: `POST /backend/comunidade/avaliacao-produto/{produtoId}/avaliar` |
| **P14** | Atualização da avaliação (Modal) | `233e6f9b6f424215954a85c92d59f53e` | Modal em `/comunidade/avaliacoes` e `/comunidade/avaliacoes/:produtoId` | `features/community/reviews/components/ReviewFormModal.tsx`<br>BFF: `POST /backend/comunidade/avaliacao-produto/{produtoId}/avaliar` |
| **P15** | Gestão administrativa das aberturas | `b2a45fd86fd84870b32e71fbd1c43fc4` | `/adm/aberturas` | `features/adm/openings/pages/AdminOpeningsPage.tsx`, `stores/openingsUiStore.ts`<br>BFF: `GET /backend/adm/abertura/pesquisa`, `POST .../{id}/{inativar,reativar,excluir}` |
| **P16** | Cadastro/edição administrativo de abertura (Modal) | `b2a45fd86fd84870b32e71fbd1c43fc4` (modal *Cadastrar abertura*) | Modal em `/adm/aberturas` | `features/adm/openings/components/AdminOpeningFormModal.tsx`<br>BFF: `POST /backend/adm/abertura/incluir`, `POST .../{id}/alterar` |
| **P17** | Catálogo, ranking Top 5 e card no perfil | `4734db8f5e32474ca6da6c27f95b7ada` / `8a09531ad18f495bbc2f422ed9d3f34d` | `/comunidade/aberturas`<br>Card em `/comunidade/perfil` e `/comunidade/perfil/:id` | `features/community/openings/pages/FavoriteOpeningsPage.tsx`, `components/FavoriteOpeningProfileCard.tsx`, `stores/openingsUiStore.ts`<br>BFF: `GET /backend/comunidade/abertura-preferida/{pesquisa,ranking,perfil/:id}`, `POST .../{escolher,ocultar,reexibir}` |
| **P18** | Detalhes da abertura preferida (Modal/Visualização) | `eb3be1f6e46e4ad8ae22f2fb8b39731e` | Modal em `/comunidade/aberturas` (e `/comunidade/perfil`) | `features/community/openings/components/OpeningDetailsModal.tsx`<br>BFF: `GET /backend/comunidade/abertura-preferida/{id}/visualizacao` |
| **R-P15** | **Protótipo 15 (Ricardo)** — Adicionar Carta à Coleção (Modal) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image15.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | Modal em `/comunidade/colecao` | `features/community/collection/components/AddCollectionCardModal.tsx`, `stores/collectionUiStore.ts`<br>BFF: `GET /backend/comunidade/colecao-pessoal/catalogo?termo=&colecao=`, `POST .../itens/incluir`, `POST .../itens/alterar` |
| **R-P16** | **Protótipo 16 (Ricardo)** — Minha Coleção (Binder, Progresso, Valuation e Resumo Público) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image16.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/comunidade/colecao`<br>Card resumo em `/comunidade/perfil` e `/comunidade/perfil/:id` | `features/community/collection/pages/MyCollectionPage.tsx`, `CollectionProgressCards.tsx`, `CollectionBinderGrid.tsx`, `CollectionSummaryProfileCard.tsx`<br>BFF: `GET /backend/comunidade/colecao-pessoal/pesquisa`, `GET .../perfil/{usuarioId}/resumo`, `GET .../posse/{cartaId}`, `POST .../itens/{alterar,excluir}`, `POST .../visibilidade` |
| **R-P01** | **Protótipo 1 (Ricardo)** — Catálogo de Cartas (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image1.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/catalogo` *(link `Loja` em `HeaderNavbar`)* | `features/store/checkout/pages/StoreCatalogPage.tsx`, `StoreFilterSidebar.tsx`, `ProductCard.tsx`, `stores/storeUiStore.ts`<br>BFF: `GET /backend/loja/catalogo/produtos`, `POST /backend/loja/carrinho/itens/incluir` |
| **R-P02** | **Protótipo 2 (Ricardo)** — Carta em Foco (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image2.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/produtos/:produtoId` | `features/store/checkout/pages/ProductDetailPage.tsx`, `ProductVariantsSelector.tsx`, `ShippingSimulatorCard.tsx`<br>BFF: `GET /backend/loja/catalogo/produtos/{produtoId}`, `GET /backend/loja/frete/simular`, `POST /backend/loja/carrinho/itens/incluir` |
| **R-P03** | **Protótipo 3 (Ricardo)** — Carrinho e Checkout (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image3.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/carrinho`, `/loja/checkout` | `features/store/checkout/pages/CartPage.tsx`, `pages/CheckoutPage.tsx`, `components/CartItemsList.tsx`, `components/OrderSummaryCard.tsx`, `components/ShippingSimulatorCard.tsx`<br>BFF: `GET /backend/loja/carrinho`, `POST .../carrinho/itens/{alterar,excluir}`, `GET /backend/loja/frete/simular`, `POST /backend/loja/pedidos/{resumo,incluir}` |
| **R-P04** | **Protótipo 4 (Ricardo)** — Selecionar Endereço (Modal) (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image4.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | Modal/Drawer em `/loja/checkout` | `features/store/checkout/components/AddressSelectorModal.tsx`<br>BFF: `GET /backend/loja/enderecos`, `POST /backend/loja/enderecos/{enderecoId}/{alterar,principal,excluir}` |
| **R-P05** | **Protótipo 5 (Ricardo)** — Novo Endereço (Modal) (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image5.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | Modal em `/loja/checkout` | `features/store/checkout/components/AddressFormModal.tsx`<br>BFF: `POST /backend/loja/enderecos/incluir`, `POST /backend/loja/enderecos/{enderecoId}/alterar` |
| **R-P06** | **Protótipo 6 (Ricardo)** — Forma de Pagamento (`PIX` / `CARTAO`) (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image6.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/checkout` (etapa pagamento do pedido) | `features/store/checkout/components/PaymentMethodPanel.tsx`<br>BFF: `POST /backend/loja/pedidos/{pedidoId}/tentativas`, `POST /backend/loja/pedidos/{pedidoId}/confirmar-pagamento` |
| **R-P07** | **Protótipo 7 (Ricardo)** — Falha de Pagamento e Retentativa (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image7.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/checkout` (estado recusa/expiração) | `features/store/checkout/components/PaymentFailureBanner.tsx`<br>BFF: `GET /backend/loja/pedidos/{pedidoId}`, `POST /backend/loja/pedidos/{pedidoId}/tentativas`, `POST /backend/loja/pedidos/{pedidoId}/recusar-pagamento` |
| **R-P08** | **Protótipo 8 (Ricardo)** — Meus Pedidos (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image8.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/pedidos` | `features/store/checkout/pages/MyOrdersPage.tsx`<br>BFF: `GET /backend/loja/pedidos` |
| **R-P09** | **Protótipo 9 (Ricardo)** — Acompanhar Pedido (`R2`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image9.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/pedidos/:pedidoId` | `features/store/checkout/pages/OrderTrackingPage.tsx`, `components/OrderTimelineCard.tsx`<br>BFF: `GET /backend/loja/pedidos/{pedidoId}`, `POST /backend/loja/pedidos/{pedidoId}/reembolsar` |
| **R-P10** | **Protótipo 10 (Ricardo)** — Aba de Recomendações (`Minhas Recomendações` + modal `Personalizar Recomendações`) (`R3`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image10.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/recomendacoes` (+ modal `Personalizar Recomendações`) | `features/store/recommendations/pages/RecommendationsPage.tsx`, `RecommendationInsightsRow.tsx`, `RecommendationFilterBar.tsx`, `RecommendationCard.tsx`, `RecommendationReasonPopover.tsx`, `PreferencesModal.tsx`, `stores/recommendationsUiStore.ts`<br>BFF: `GET /backend/loja/recomendacoes`, `GET /backend/loja/recomendacoes/populares`, `GET/PUT/POST/DELETE /backend/loja/recomendacoes/preferencias`, `POST /backend/loja/recomendacoes/preferencias/excluir`, `POST /backend/loja/carrinho/itens/incluir` |
| **R-P11** | **Protótipo 11 (Ricardo)** — Minha Wishlist (`R4`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image11.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/wishlist` | `features/store/wishlist/pages/MyWishlistPage.tsx`, `WishlistCardItem.tsx`, `WishlistSharingBar.tsx`, `stores/wishlistUiStore.ts`<br>BFF: `GET /backend/loja/wishlist`, `POST /backend/loja/wishlist/itens/{itemId}/alterar`, `POST .../excluir`, `POST /backend/loja/wishlist/compartilhamento/{habilitar,desabilitar,rotacionar}`, `POST /backend/loja/carrinho/itens/incluir` |
| **R-P12** | **Protótipo 12 (Ricardo)** — Adicionar Carta à Wishlist (Modal + Aviso `R1 RN007`) (`R4`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image12.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | Modal em `/loja/wishlist` (e atalhos em `/catalogo/:produtoId` / `/catalogo`) | `features/store/wishlist/components/AddWishlistCardModal.tsx`<br>BFF: `GET /backend/loja/catalogo/produtos`, `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`, `POST /backend/loja/wishlist/itens/incluir`, `POST /backend/loja/wishlist/itens/{itemId}/alterar` |
| **R-P13** | **Protótipo 13 (Ricardo)** — Wishlist Atualizada & Alertas (`NotificacaoWishlist`) (`R4`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image13.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/wishlist` (banner pós-mutação + gaveta/painel de alertas) | `features/store/wishlist/pages/MyWishlistPage.tsx`, `WishlistAlertsDrawer.tsx`<br>BFF: `GET /backend/loja/wishlist`, `GET /backend/loja/wishlist/alertas`, `POST /backend/loja/wishlist/alertas/verificar`, `POST /backend/loja/wishlist/alertas/{notificacaoId}/ler` |
| **R-P14** | **Protótipo 14 (Ricardo)** — Wishlist Compartilhada & Compra de Presente (`R4`) | Projeto Stitch `18247718655827442438` + `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (`image14.png`) + [tokens.css](../../frontend/src/styles/tokens.css) | `/loja/wishlist/publica/:token` (+ card `ProfileWishlistPreview.tsx` em `/comunidade/perfil` e aviso `RN003` para visitantes) | `features/store/wishlist/pages/SharedWishlistPage.tsx`, `GiftCheckoutModal.tsx`, `features/community/profile/components/ProfileWishlistPreview.tsx`, `features/store/checkout/pages/CheckoutPage.tsx` (retentativa `PRESENTE`), `OrderTrackingPage.tsx`<br>BFF: `GET /backend/loja/wishlist/publica/{token}`, `POST /backend/loja/wishlist/publica/{token}/presentes/resumo`, `POST /backend/loja/wishlist/publica/{token}/presentes` |

---

## 3. Protótipos de Alta Fidelidade — `comunidade / F001`: Perfil e Amigos

### Protótipo 1 — Visão Geral do Perfil (`P01`)
- **Rota Frontend**: `/comunidade/perfil` (próprio) e `/comunidade/perfil/:id` (visitante, ex.: `@MugiwaraLuffy` em `perfil_mugiwara_luffy.html`).
- **Operações BFF**: `GET /backend/comunidade/perfil-comunitario/visualizacao` | `GET /backend/comunidade/perfil-comunitario/:id/visualizacao`.
- **Layout e Componentes (Tailwind v4 + Nautical Design System)**:
  - **Barra Superior (`AppHeader`)**: Fundo `bg-pure-white/90 backdrop-blur-xl`, logo `TCGHub`, links (`Catálogo`, `Decks`, `Comunidade` ativo em `bg-primary text-pure-white` com sublinhado `bg-cobalt-accent`, `Wishlist`), busca global `⌘K`, carrinho e botão de avatar; no mobile, menu abre `MobileDrawer`.
  - **Sub-navegação Comunitária (`CommunitySubNav`)**: Pílulas em container `bg-pure-white rounded-xl p-space-sm border-ice-border/60`: `Meu Perfil` (ativo em `bg-deep-navy text-pure-white`), `Minha Coleção`, `Rede de Amigos (N)`, `Buscar Colecionadores`, `Abertura Preferida`.
  - **Card de Cabeçalho do Perfil**: `bg-pure-white rounded-xl p-space-lg shadow-sm border-ice-border/60`, avatar circular `w-20 h-20` com indicador online `bg-cobalt-accent`, `h1` `font-headline-lg text-deep-navy` (`TrafalgarAce_99`) + pílula `bg-sky-tint text-ocean-blue` (`Colecionador Verificado`), bio em `text-text-muted`, metadados (`Membro desde ...`, `Cidade`, `Avaliação`), e à direita botões `Editar Perfil` + `share` (ou, para visitante, badge `Amigo Mútuo` / ações de amizade e `Ver Wishlist`).
  - **Seção `Cartas Favoritas`**: Subtítulo `"Destaques da coleção pessoal expostos na comunidade (Máximo de 4 slots estritos)"`, badge `X de 4 slots preenchidos`, botão `Gerenciar Slots` (proprietário) e grid responsivo `grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-space-md`.
  - **Seção Inferior 2 Colunas**: Esquerda `Decks Favoritos`; Direita `Wishlist Pública` (quando habilitada).
- **Estados**:
  - **Principal**: Todos os blocos visíveis conforme autorização.
  - **Vazio**: Bio vazia exibe placeholder suave; 0 destaques exibe 4 slots pontilhados para o proprietário ou estado informativo para visitante.
  - **Carregamento**: Skeleton em `bg-surface-container-low` enquanto TanStack Query carrega.
  - **Erro**: `:id` inexistente exibe tela de erro tratada (`Perfil comunitário não encontrado`) com atalho de retorno.
  - **Privacidade / Proxy (`PerfilComunitarioVisibilidadeProxy`)**: Visitante não visualiza controles de edição, remoção de destaque nem `Gerenciar Slots`. Se `decksFavoritosVisiveis == false` ou `aberturaPreferida == OCULTA`, o Proxy omite esses blocos para visitantes.

### Protótipo 2 — Edição do Perfil (`P02`)
- **Rota Frontend**: Modal aberto sobre `/comunidade/perfil` (Stitch `meu_perfil_modal_editar.html` — `14474086553e45008b8331db0009b212`).
- **Operações BFF**: `GET /backend/comunidade/perfil-comunitario/:id/alteracao` e `POST /backend/comunidade/perfil-comunitario/:id/alterar`.
- **Layout e Campos (`React Hook Form`)**:
  - Modal sobre backdrop `bg-deep-navy/55 backdrop-blur-sm` (`shadow-level-4`), título `Editar Perfil`.
  - **Foto de Perfil**: Prévia circular, aviso `"PNG, JPG ou GIF recomendados até 5MB"`, botões `Alterar Foto` e `Remover`.
  - **Apelido Comunitário** (`@`): Campo texto obrigatório com prefixo `@` e helper `"Seu identificador único para amigos, trocas e cotações."`.
  - **Cidade e Estado**: Input com ícone de localização (`São Paulo, SP`).
  - **Bio / Descrição de Perfil**: `textarea` com contador ao vivo `X / 200`.
  - **Visibilidade e Preferências**: Checkboxes `Wishlist pública com token seguro` e `Exibir Decks Favoritos no perfil`.
  - **Rodapé**: `Cancelar` (ghost, fecha sem mutação preservando estado anterior) e `Salvar Alterações` (`bg-ocean-blue hover:bg-deep-navy text-pure-white`).
- **Validações e Erros**:
  - Apelido vazio → erro em linha (`text-error`).
  - Apelido já usado por outro usuário (inclusive variação de caixa, ex.: `ZoroTC` vs. `zorotc`) → banner/toast em `bg-error-container text-on-error-container`.
  - Tentativa de editar `:id` de outro usuário → rejeitada pelo `PerfilComunitarioVisibilidadeProxy` (`403`).

### Protótipo 3 — Cartas Favoritas Preenchidas (`P03`)
- **Rota Frontend**: Seção `Cartas Favoritas` em `/comunidade/perfil`.
- **Operações BFF**: `POST /backend/comunidade/perfil-comunitario/:id/remover-destaque`.
- **Layout e Componentes**:
  - 4 cards com proporção `aspect-[2.5/3.5]` (`rounded-lg`), chip top-left `bg-deep-navy text-pure-white` (`LÍDER / SEC`, `SR`, `SEC`), chip top-right `bg-pure-white/95 text-ocean-blue` (`Edição Colecionador`, `Holo Foil`, `Art Alternativa`, `Near Mint`), botão circular `×` (hover `bg-error`, somente proprietário), tag de cor bottom-left (`Vermelho`, `Verde`, `Azul`), nome em `font-headline-sm`, código (`OP01-001`), preço em `font-tabular-price` (`R$ 1.850,00`), selo `Mkt Base`, botão `Ver no Catálogo` e atalho de bookmark.

### Protótipo 4 — Espaço Disponível nas Cartas Favoritas (`P04`)
- **Rota Frontend**: Seção `Cartas Favoritas` em `/comunidade/perfil` quando há `< 4` slots ocupados.
- **Layout e Componentes**:
  - Contador atualizado para `X de 4 slots preenchidos`.
  - Slots livres renderizam card pontilhado (`border-2 border-dashed border-steel-border bg-surface-container-low/60`) com ícone `+`, título `"Slot Disponível"`, subtítulo `"Toque para adicionar da coleção"` e CTA `+ Adicionar Carta` em `bg-ocean-blue text-pure-white`.

### Protótipo 5 — Seleção de Carta Favorita (`P05`)
- **Rota Frontend**: Modal `Escolher Carta Favorita` acionado em `/comunidade/perfil`.
- **Operações BFF**: `POST /backend/comunidade/perfil-comunitario/:id/fixar-destaque`.
- **Layout e Componentes**:
  - Banner informativo `bg-status-positive-bg text-status-positive-text`: `"Regra de Negócio (4 Slots Estritos): Selecione uma carta da sua coleção para alocar no slot disponível da vitrine comunitária."`
  - Lista `CARTAS DISPONÍVEIS DA COLEÇÃO` com miniatura, código • raridade • cor • preço tabular e botão `Fixar Slot`.
  - Rodapé `Cancelar`.
- **Validações e Erros**: Rejeita se limite de 4 já atingido ou carta duplicada (`bg-error-container text-on-error-container`).

### Protótipo 19 — Buscar Colecionadores e Solicitar Amizade (`P19`)
- **Rota Frontend**: `/comunidade/colecionadores` (Stitch `buscar_colecionadores.html` — `41b6841da5df4aa1933c977876f1b673`).
- **Operações BFF**: `GET /backend/comunidade/amizade/inclusao?termo=...` e `POST /backend/comunidade/amizade/incluir`.
- **Layout e Componentes**:
  - Layout em 12 colunas (`lg:col-span-7` busca + painel dinâmico de validação + explicação de conexão bilateral; `lg:col-span-5` sugestões/resultados).
  - Input de busca por `@apelido` ou cidade com botão `Adicionar` (`bg-ocean-blue text-pure-white`) e lista de sugestões com avatar, apelido, cidade e status da relação (`NENHUMA`, `PENDENTE_ENVIADA`, `PENDENTE_RECEBIDA`, `AMIGO`).
  - Painel de regras/feedback usando os tokens semânticos Stitch:
    - Auto-adição bloqueada: `bg-error-container text-on-error-container` (`block`)
    - Solicitação duplicada ou amizade já existente: `bg-status-warning-bg text-status-warning-text` (`warning`)
    - Colecionador elegível: `bg-status-positive-bg text-status-positive-text` (`check_circle`)
- **Estados**: Estado vazio quando nenhum colecionador corresponde ao termo; rejeição explícita para usuário inexistente.

### Protótipo 20 — Rede de Amigos e Solicitações Pendentes (`P20`)
- **Rota Frontend**: `/comunidade/amigos` (Stitch `rede_de_amigos.html` — `f30b49e5ac5b47f793be5f623ad26d43`).
- **Operações BFF**: `GET /backend/comunidade/amizade/pesquisa`, `POST /backend/comunidade/amizade/:id/{aceitar,recusar,cancelar,remover}`.
- **Layout e Componentes**:
  - Barra de filtros em pílulas (`Meus Amigos (N)`, `Solicitações Recebidas (N)`, `Solicitações Enviadas (N)`), filtro por `@apelido` e seletor de ordenação.
  - Grid `grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6` de cards `rounded-2xl bg-pure-white p-5 shadow-sm`:
    - **Meus Amigos**: Avatar, `@apelido`, selo `verified`, botão `Ver Perfil` (`bg-ocean-blue text-pure-white`) e ícone `person_remove` (`hover:bg-error-container/30 hover:text-error`) abrindo modal de confirmação de **remoção bilateral** (apaga vínculo dos dois lados).
    - **Recebidas**: Botões `Aceitar` (`bg-ocean-blue text-pure-white`) e `Recusar` (ghost/outline).
    - **Enviadas**: Status `Pendente` e botão `Cancelar Solicitação`.
- **Estados**: Estados vazios distintos por sub-aba; erros de autorização (ex.: aceitar/cancelar solicitação de terceiro) exibidos em `bg-error-container`.

---

## 4. Protótipos de Alta Fidelidade — `comunidade / F002`: Decks Favoritos (Etapa 3.2)

> [!NOTE]
> Especificação detalhada alinhada ao plano técnico [etapa-3-2-decks-favoritos.md](../plans/etapa-3-2-decks-favoritos.md), ao Design System Stitch *Nautical Blue & White Marketplace* (`projects/18247718655827442438`), ao padrão GoF exclusivo **`Proxy`** (`CatalogoDeckProxy` + `PerfilComunitarioVisibilidadeProxy`, **zero `Observer`**) e aos contratos `https://optcgapi.com` (`/api/allDecks/`, `/api/decks/{st_id}/`).

### 4.1 Inventário de Componentes e Estado Efêmero (`frontend/src/`)
- **Store Zustand (`src/stores/decksUiStore.ts`)**: `modalAdicionarAberto`, `deckIdComposicaoAberta`, `termoBuscaCatalogo`, `corFiltroCatalogo`, `filtroTipoComposicao` (`'TODOS' | 'Leader' | 'Character' | 'Event' | 'Stage'`), `ordenacaoComposicao` (`'TIPO' | 'CUSTO'`), ações de controle e `resetarEstadoUi()`.
- **Camada de Dados (`src/features/community/decks/`)**: `types/decks.types.ts`, `api/decksApi.ts`, `api/decksQueries.ts` (`queryOptions` + `useSuspenseQuery` + `useMutation` invalidando `['comunidade', 'deck-favorito']` e `['comunidade', 'perfil-comunitario']`), `utils/bandaiExport.ts`.
- **Navegação (`src/components/layout/CommunitySubNav.tsx` e `src/routes/index.tsx`)**: habilita a pílula **`Decks Favoritos`** apontando para `/comunidade/decks-favoritos` (com redirect legado `/comunidade/deck-favorito/pesquisa` → `/comunidade/decks-favoritos`).

### Protótipo 6 — Perfil com Decks e Wishlist (`P06`)
- **Telas Stitch**: `a778927205374bb68481d5bb1f1dc11d` (*Comunidade: Decks Favoritos & Perfil*) e `9b383bb48db94fe485d3e71979323c57` (*Perfil de @MugiwaraLuffy*).
- **Rota Frontend**: `/comunidade/perfil` e `/comunidade/perfil/:id` (componente `FavoriteDecksProfileCard.tsx` integrado a `ProfilePage.tsx`).
- **Operação BFF**: `GET /backend/comunidade/deck-favorito/perfil/{perfilId}`.
- **Layout e Tokens Stitch**:
  - Abaixo de `Cartas Favoritas`, seção de 2 colunas (`grid-cols-1 lg:grid-cols-12 gap-space-lg`): esquerda `Decks Favoritos` (`bg-pure-white rounded-xl border border-ice-border/60 p-space-lg shadow-sm`), direita `Wishlist Pública`.
  - Cabeçalho com ícone `view_carousel` (`text-ocean-blue`), título `Decks Favoritos` (`font-headline-md text-deep-navy`), pílula `X/4 decks favoritos` (`bg-sky-tint text-ocean-blue`), subtítulo `"Formato Oficial: 1 Líder + 50 Cartas"`, atalho `Gerenciar Decks` (`/comunidade/decks-favoritos`) e botão `+ Adicionar deck favorito` (somente dono, desabilitado em `4/4`).
  - Lista compacta (ou grade 2×2 na visualização pública de amigo) exibindo até 4 decks com miniatura do líder (`aspect-[2.5/3.5]` com fallback SVG náutico), nome, badge `50 + 1`, `Líder: <nome> (<código>)`, custo estimado em `font-tabular-price text-deep-navy`, botão `Ver Composição` / `Visualizar deck` (`bg-ocean-blue hover:bg-deep-navy text-pure-white`) e botão `Remover` (somente dono).
- **Privacidade / Proxy (`PerfilComunitarioVisibilidadeProxy` — `RN004`)**:
  - Quando `PCM_DECKS_FAVORITOS_VISIVEIS == false`, o Proxy retorna lista vazia/oculta para visitantes e o card não expõe os decks a terceiros; para o proprietário, exibe os decks com badge informativo `Oculto no perfil público` (`bg-surface-container text-secondary`) e o toggle de reexibição.

### Protótipo 7 — Lista e Gestão de Decks Favoritos (`P07`)
- **Tela Stitch**: `a778927205374bb68481d5bb1f1dc11d`.
- **Rota Frontend**: `/comunidade/decks-favoritos` (`FavoriteDecksPage.tsx`).
- **Operações BFF**: `GET /backend/comunidade/deck-favorito/pesquisa`, `POST /backend/comunidade/deck-favorito/{deckId}/excluir`, `POST /backend/comunidade/deck-favorito/ocultar`, `POST /backend/comunidade/deck-favorito/reexibir`.
- **Layout e Componentes**:
  - `CommunitySubNav` com aba `Decks Favoritos` ativa (`bg-deep-navy text-pure-white`).
  - **Cabeçalho Operacional**: Contador `X/4 decks favoritos`, **Toggle de Visibilidade Pública** (`role="switch"`, `aria-checked={decksFavoritosVisiveis}`, rótulo `"Exibir no Perfil Público"` com legenda `"Visível para visitantes"` / `"Oculto no perfil público — somente você vê"` disparando `POST /ocultar` ou `POST /reexibir`), e CTA `+ Adicionar deck favorito` (`bg-ocean-blue text-pure-white`, desabilitado quando `total >= 4` com tooltip `"Limite de 4 decks favoritos atingido"`).
  - **Cards de Deck Favorito**: Miniatura do líder, nome (`Straw Hat Aggro Red`), badge `50 + 1`, código/cor do líder (`OP01-001 • Vermelho`), `Custo Estimado` em `font-tabular-price`, botões `Visualizar deck` (abre `P09`) e `Remover` (`text-error hover:bg-error-container/30`).
  - **Badge de Deck Descontinuado / Inativo no Catálogo (`RN002`)**: Quando um deck já favoritado se torna inativo (`ativo === false`), exibe pílula destacada **`Descontinuado / Inativo no Catálogo`** (`bg-status-warning-bg text-status-warning-text border border-steel-border`, ícone `inventory_2`) preservando visualização e remoção pelo dono, enquanto novas inclusões são bloqueadas.
- **Estados**:
  - **Vazio (`0/4`)**: Card pontilhado náutico `"Você ainda não favoritou nenhum deck. Explore o catálogo oficial e fixe até 4 decks competitivos."` + botão `+ Adicionar deck favorito`.
  - **Carregamento**: Skeleton em `bg-surface-container-low` via `Suspense`.
  - **Erro**: Rejeições (`403` usuário não proprietário, `404` deck não favoritado) publicadas no `#tcg-toast` (`useToastStore`).

### Protótipo 8 — Modal/Drawer de Busca de Decks Ativos no Catálogo (`P08`)
- **Tela Stitch**: `a778927205374bb68481d5bb1f1dc11d` (modal *Adicionar Deck Favorito*).
- **Rota Frontend**: Modal/Drawer `AddFavoriteDeckModal.tsx` acionado a partir de `/comunidade/decks-favoritos` ou `/comunidade/perfil`.
- **Operações BFF**: `GET /backend/comunidade/deck-favorito/catalogo?termo=&cor=` (via `CatalogoDeckProxy` / `optcgapi.com/api/allDecks/`) e `POST /backend/comunidade/deck-favorito/incluir` (`{ deckId }`).
- **Layout e Componentes**:
  - Backdrop náutico (`bg-deep-navy/55 backdrop-blur-sm`) e container `bg-pure-white rounded-2xl shadow-level-4`.
  - Cabeçalho: título `Adicionar Deck Favorito`, subtítulo `"Pesquise decks ativos no catálogo oficial Bandai e fixe nos seus favoritos"`, botão fechar (`×`).
  - Banner de limite: `bg-status-positive-bg text-status-positive-text` (ou `bg-status-warning-bg text-status-warning-text` quando `4/4`) exibindo `"Limite oficial: máximo de 4 decks favoritos • X de 4 slots ocupados"`.
  - **Filtros em Tempo Real**:
    - Input de busca: `"Buscar deck por nome, líder ou código (ex: ST-01, Zoro)..."` (`ring-1 ring-steel-border focus:ring-2 focus:ring-ocean-blue`).
    - Chips de filtro por **Cor**: `Todas`, `Vermelho`, `Verde`, `Azul`, `Roxo`, `Preto`, `Amarelo` (ativo em `bg-deep-navy text-pure-white`, padrão em `bg-surface-container-low text-secondary`).
  - **Lista de Decks Ativos**: Cada item exibe miniatura do líder (fallback SVG náutico), nome do deck, código (`ST-01`), cor, `Líder: <nome> (<card_set_id>)`, custo estimado em `font-tabular-price` e ação contextual:
    - Se `jaFavoritado === true`: botão desabilitado `✓ Adicionado` (`bg-sky-tint text-ocean-blue`).
    - Se `total >= 4`: botão desabilitado `Limite 4/4`.
    - Caso contrário: CTA **`Favoritar`** (`+ Adicionar`, `bg-ocean-blue hover:bg-deep-navy text-pure-white`).
  - Rodapé: `"Formato Oficial: 1 Líder + 50 Cartas"` e botão `Cancelar`.
- **Estados e Proxy (`CatalogoDeckProxy` — `RN001`, `RN002`, `RN003`)**:
  - Decks inativos não aparecem na lista de escolha; tentativas diretas de inclusão de deck inativo/inexistente/duplicado/5º deck exibem mensagem clara no toast (`bg-error-container text-on-error-container`).
  - **Indisponibilidade do Catálogo (`503`)**: Exibe banner tratável `"Serviço de Catálogo temporariamente indisponível. Tente novamente em instantes."` com botão `Tentar novamente`.

### Protótipo 9 — Modal de Expansão da Composição do Deck (`P09`)
- **Tela Stitch**: `d26c9d5f978f422fa021153ec9cfe885` (*Comunidade: Modal Visualizar Deck*).
- **Rota Frontend**: Modal amplo `DeckCompositionModal.tsx` acionado de `P06`, `P07` ou perfil de amigo (`/comunidade/perfil/:id`).
- **Operação BFF**: `GET /backend/comunidade/deck-favorito/{deckId}/composicao` (via `CatalogoDeckProxy` / `optcgapi.com/api/decks/{st_id}/`).
- **Layout e Componentes**:
  - **Cabeçalho**: Nome do deck (`font-headline-lg text-deep-navy`), subtítulo `Líder: Monkey D. Luffy (OP01-001)`, badge `51 cartas (1 Líder + 50 Cartas)` (`bg-sky-tint text-ocean-blue`), badge `Descontinuado / Inativo` quando aplicável, e botão fechar (`×`).
  - **Faixa de Resumo e Custo**: Pílulas de filtro/contagem por tipo (`Todos`, `1 Líder`, `Personagens`, `Eventos`, `Estágios`), seletor de agrupamento **`Agrupar por Tipo` | `Agrupar por Custo`** e destaque à direita `Custo Estimado no Mercado: R$ 890,00` (`font-tabular-price text-deep-navy`).
  - **Barra de Conformidade Bandai**: `"COMPOSIÇÃO DETALHADA E AGRUPADA"` + selo verde/náutico `bg-status-positive-bg text-status-positive-text`: **`Conformidade Estrita (1 Líder + 50 Cartas • Máx 4 cópias)`**.
  - **Lista Agrupada de Cartas (`ItemComposicaoDeck`)**: Para cada carta (`card_set_id`, `card_name`, `card_type`, `card_color`, `card_cost`, `card_power`, `rarity`, `market_price`, `card_image`):
    - Miniatura `aspect-[2.5/3.5]` com fallback SVG náutico quando imagem indisponível;
    - Badges de raridade (`bg-deep-navy text-pure-white`), código `card_set_id` e tipo/cor;
    - Nome da carta + metadados (`Custo: X • Poder: Y`);
    - Badge de quantidade (`x1 Líder` ou `x4 no Deck`), preço unitário (`market_price`) + subtotal em `font-tabular-price` e link `Ver no Catálogo →` (`/catalogo/cartas/:card_set_id`).
  - **Rodapé**: Selo `"Deck válido de 50 cartas • Estrutura oficial Bandai TCG"`, botão `Fechar` (ghost) e botão primário **`Copiar Decklist (Formato Bandai)`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, ícone `content_copy`), que usa `bandaiExport.ts` para copiar linhas `1xST01-001\n4xOP01-016...` na área de transferência e dispara toast `"Decklist copiada no formato Bandai!"`.
- **Estados e Proxy (`CatalogoDeckProxy` — `RN003`)**:
  - **Carregamento**: Skeleton de cabeçalho + 6 linhas enquanto `GET /{deckId}/composicao` carrega.
  - **Indisponibilidade do Catálogo (`503`)**: Estado de erro amigável dentro do modal `"Não foi possível carregar a composição porque o serviço de Catálogo está indisponível."` com botões `Tentar novamente` e `Fechar`, sem quebrar o restante da página.

---

## 5. Protótipos de Alta Fidelidade — `comunidade / F003`: Avaliação de Cartas (Etapa 3.4)

> [!NOTE]
> Especificação detalhada alinhada ao plano técnico [etapa-3-4-avaliacao-de-cartas.md](../plans/etapa-3-4-avaliacao-de-cartas.md), ao Design System Stitch *Nautical Blue & White Marketplace* (`projects/18247718655827442438`, zero Bootstrap), ao padrão GoF exclusivo **`Proxy`** (`AvaliacaoElegibilidadeProxy`, **zero `Observer`** inclusive na invalidação por reembolso da `RN005`), à projeção local desacoplada **`CompraVerificada`** (`CVE_COMPRA_VERIFICADA`) e ao contrato oficial **`https://optcgapi.com`**.

### 5.1 Inventário de Componentes, Store e Rotas (`frontend/src/`)
- **Store Zustand (`src/stores/reviewsUiStore.ts`)**: `termoBusca`, `filtroElegibilidade` (`'todas' | 'elegiveis' | 'avaliadas'`), `produtoModalAberto: string | null`, `modalAvaliacaoAberto: boolean`, `notaHover: number | null`, `painelPedidosAberto: boolean`, ações e `resetarEstadoUi()`.
- **Feature (`src/features/community/reviews/`)**: `types/reviews.types.ts`, `api/reviewsApi.ts`, `api/reviewsQueries.ts` (`queryOptions` + `useSuspenseQuery` + `useMutation` invalidando `['comunidade', 'avaliacao-produto']`), `pages/CardReviewsCatalogPage.tsx`, `pages/CardReviewDetailPage.tsx`, `components/ReviewFormModal.tsx`, `components/StarRating.tsx`, `components/RatingDistributionBars.tsx`.
- **Navegação (`CommunitySubNav.tsx` e `routes/index.tsx`)**: adiciona a aba **`Avaliações`** (`/comunidade/avaliacoes`), a rota de detalhe `/comunidade/avaliacoes/:produtoId` e o redirect legado `/comunidade/avaliacao-produto/pesquisa` → `/comunidade/avaliacoes`.

### Protótipo 10 — Vitrine de Cartas e Entrada da Avaliação (`P10`)
- **Telas Stitch**: `7e79485c587349ceab386d8665df5bbc` (*Minha Coleção & Progresso*) / `8bd5dfb86e354c6ab97f7f7e8b426090` (*Avaliar Cartas*).
- **Rota Frontend**: `/comunidade/avaliacoes` (`CardReviewsCatalogPage.tsx`).
- **Operação BFF**: `GET /backend/comunidade/avaliacao-produto/catalogo?termo=`.
- **Layout e Tokens Stitch**:
  - `CommunitySubNav` com aba `Avaliações` ativa (`bg-deep-navy text-pure-white`).
  - Barra de busca por nome ou código (`OP05-119`, `OP01-001`) + pílulas de filtro (`Todas`, `Elegíveis para Avaliar`, `Minhas Avaliações`).
  - Grid responsivo (`grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-space-md`) de cards `bg-pure-white rounded-xl border border-ice-border p-space-sm shadow-sm`:
    - Imagem `aspect-[2.5/3.5]` via `optcgapi.com` (com fallback SVG náutico), chips de raridade (`bg-deep-navy text-pure-white`) e cor, código `card_set_id`, nome (`font-headline-sm`), preço (`font-tabular-price`);
    - Linha de resumo comunitário: `StarRating` + média com 1 casa decimal e contagem (`★ 4.5 (2)`) ou estado neutro `☆ Sem avaliações (0.0)`;
    - Ação contextual de avaliação: se o usuário já avaliou, badge `(Sua: 5.0)` + botão `Editar` (abre `P14`); se `podeAvaliar === true`, botão primário `Avaliar` (`bg-ocean-blue text-pure-white`, abre `P13`); se não elegível, badge informativo `Requer compra paga` + link `Ver Avaliações` (`/comunidade/avaliacoes/:produtoId`).

### Protótipo 11 — Detalhes da Carta e Avaliações (`P11`)
- **Tela Stitch**: `21c3501f0e844d2388377f55414687b4` (*Detalhes da Carta*).
- **Rota Frontend**: `/comunidade/avaliacoes/:produtoId` (`CardReviewDetailPage.tsx`).
- **Operação BFF**: `GET /backend/comunidade/avaliacao-produto/{produtoId}/pesquisa`.
- **Layout e Componentes**:
  - Link `← Voltar para Avaliações` (`/comunidade/avaliacoes`).
  - Ficha superior da carta (`optcgapi.com`): imagem em destaque (`aspect-[2.5/3.5]`), badges `rarity` / `set_id`, título `card_name` (`font-headline-lg text-deep-navy`), atributos (`TIPO`, `COR`, `PODER`, `CUSTO`), `market_price` em `font-tabular-price` e resumo rápido `★ 4.5 (2 avaliações válidas)`.
  - Seção inferior `Avaliações da Comunidade` (`P12`) + **Painel colapsável de Compras Verificadas (`CompraVerificada`)** para demonstração integrada: exibe os pedidos do usuário autenticado para aquela carta (`Pago`, `Pendente`, `Reembolsado`), permitindo registrar compra paga/pendente (`POST /compras/registrar`) ou reembolsar (`POST /compras/{pedidoId}/reembolsar`) e observar a atualização imediata de elegibilidade (`RN001`) e invalidação/recálculo de média (`RN005`) sem uso de `Observer`.

### Protótipo 12 — Avaliações da Comunidade (`P12`)
- **Tela Stitch**: `21c3501f0e844d2388377f55414687b4` (seção *Avaliações da Comunidade*).
- **Rota Frontend**: Seção integrada em `/comunidade/avaliacoes/:produtoId` (`StarRating.tsx` + `RatingDistributionBars.tsx`).
- **Layout e Tokens Stitch**:
  - Cabeçalho `Avaliações da Comunidade` + botão CTA `Avaliar Carta` (ou `Editar Minha Avaliação` quando `minhaAvaliacao != null`).
  - **Card Resumo (Esquerda)**: fundo `bg-surface-container-low rounded-xl p-space-lg`, média grande em `font-display-lg text-deep-navy tabular-nums` (`4.5` ou `0.0`), 5 estrelas (`StarRating`), `"Baseado em X avaliações válidas"` (`RN004`) e, quando existente, `"• Sua nota: 5.0"` + botão `Editar Minha Avaliação`.
  - **Histograma (`RatingDistributionBars.tsx` — Direita)**: 5 barras (`5 ★` a `1 ★`) preenchidas em `bg-ocean-blue` sobre trilho `bg-surface-container` com contagem tabular à direita.
  - **Lista de Avaliações Válidas**: Cada item (`bg-pure-white rounded-xl border border-ice-border p-space-md`) exibe apelido do autor, **selo obrigatório `✓ Compra Verificada`** (`bg-status-positive-bg text-status-positive-text`, ícone `verified`, `RN006`), data relativa, estrelas e comentário (quando informado).
- **Estados**:
  - **Vazio (0 avaliações)**: Exibe média `0.0`, `0 avaliações válidas`, histograma zerado e mensagem `"Esta carta ainda não possui avaliações da comunidade."`
  - **Invalidação por Reembolso (`RN005`)**: Quando o único pedido válido é reembolsado, a avaliação deixa de constar na lista pública e a média/histograma é recalculada automaticamente (mantendo-se visível caso exista outro pedido pago e não reembolsado).

### Protótipo 13 — Nova Avaliação (`P13`)
- **Tela Stitch**: `c10dd91737b54bf49b75fb52fefae957` (*Modal Adicionar Avaliação*).
- **Rota Frontend**: Modal `ReviewFormModal.tsx` (modo criação) aberto de `P10` ou `P11`/`P12`.
- **Operação BFF**: `POST /backend/comunidade/avaliacao-produto/{produtoId}/avaliar` (`{ nota, comentario? }`).
- **Campos e Validações (`React Hook Form` + `AvaliacaoElegibilidadeProxy`)**:
  - Resumo da carta (`card_set_id`, `card_name`, cor, `market_price`) e média atual da comunidade.
  - Seletor interativo de **1 a 5 estrelas** (`notaHover` via `reviewsUiStore`, obrigatório `1 <= nota <= 5`, legenda dinâmica `"1 estrela"`..`"5 estrelas"` — `RN003`).
  - Campo opcional `Seu Comentário (opcional)` (`textarea` até 1000 caracteres).
  - Rodapé: `Cancelar` (ghost, descarta rascunho sem enviar requisição) e `Salvar Avaliação` (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, desabilitado enquanto nenhuma nota válida `1..5` for selecionada).
  - **Proteção Proxy (`RN001`)**: Se o usuário não possuir compra paga e não reembolsada (`!podeAvaliar`), exibe alerta em `bg-status-warning-bg text-status-warning-text` e qualquer submissão direta é rejeitada pelo `AvaliacaoElegibilidadeProxy` (`bg-error-container text-on-error-container` no `#tcg-toast`).

### Protótipo 14 — Atualização da Avaliação (`P14`)
- **Tela Stitch**: `233e6f9b6f424215954a85c92d59f53e` (*Modal de Avaliação / Edição*).
- **Rota Frontend**: Modal `ReviewFormModal.tsx` (modo edição) aberto de `P10` ou `P11`/`P12`.
- **Operação BFF**: `POST /backend/comunidade/avaliacao-produto/{produtoId}/avaliar` (`{ nota, comentario? }`).
- **Layout e Regras (`RN002`, `RN003`, `RN005`)**:
  - Cabeçalho `Sua Avaliação da Carta`, badge `✓ Avaliação Enviada` + nota atual (`5.0 ★`) + data, estrelas pré-preenchidas e editáveis, campo `Seu Comentário` pré-preenchido (`Editável`).
  - Botão **`Cancelar`** fecha o modal descartando alterações não salvas e **preservando integralmente a nota e comentário anteriores** (`RN002`).
  - Botão **`Atualizar Avaliação`** atualiza o registro existente de forma idempotente (sem duplicar contagem na média); `AvaliacaoElegibilidadeProxy` bloqueia tentativas de alterar avaliação de outro usuário (`403`) ou após reembolso de todas as compras elegíveis.

---

## 6. Protótipos de Alta Fidelidade — `adm / F001` e `comunidade / F004`: Abertura Preferida de One Piece (Etapa 3.3)

> [!NOTE]
> Especificação detalhada alinhada ao plano técnico [etapa-3-3-aberturas.md](../plans/etapa-3-3-aberturas.md), ao Design System Stitch *Nautical Blue & White Marketplace* (`projects/18247718655827442438`), ao padrão GoF exclusivo **`Proxy`** (`AberturaPreferidaPrivacidadeProxy`, **zero `Observer`**), ao grafo acíclico **`comunidade → adm`** e ao contrato oficial **`https://api.animethemes.moe`** (`/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos,images`).

### 6.1 Inventário de Componentes, Store e Rotas (`frontend/src/`)
- **Store Zustand (`src/stores/openingsUiStore.ts`)**:
  - Comunidade: `termoBusca`, `filtroComunidade` (`'todas' | 'amigos' | 'ranking'`), `aberturaDetalheId`, `modalDetalhesAberto`.
  - Admin: `termoBuscaAdmin`, `filtroStatusAdmin` (`'todas' | 'ativas' | 'inativas'`), `modalAdminAberto`, `aberturaEmEdicao`, `alvoExclusaoAdmin`.
- **Feature Comunidade (`src/features/community/openings/`)**: `types/openings.types.ts`, `api/openingsApi.ts`, `api/openingsQueries.ts`, `pages/FavoriteOpeningsPage.tsx`, `components/OpeningDetailsModal.tsx`, `components/FavoriteOpeningProfileCard.tsx`.
- **Feature Admin (`src/features/adm/openings/`)**: `types/adminOpenings.types.ts`, `api/adminOpeningsApi.ts`, `api/adminOpeningsQueries.ts`, `pages/AdminOpeningsPage.tsx`, `components/AdminOpeningFormModal.tsx`.
- **Navegação (`CommunitySubNav.tsx`, `HeaderNavbar.tsx` e `routes/index.tsx`)**:
  - Aba **`Abertura Preferida`** em `CommunitySubNav.tsx` apontando para `/comunidade/aberturas` (com redirect legado `/comunidade/abertura-preferida` → `/comunidade/aberturas`).
  - Item **`Admin • Aberturas`** (`/adm/aberturas`) exibido no cabeçalho **somente** quando `autorizacoesDe('abertura')?.incluir === true` (`ADMINISTRADOR`).

### Protótipo 15 — Gestão Administrativa das Aberturas (`P15`)
- **Tela Stitch**: `b2a45fd86fd84870b32e71fbd1c43fc4` (*TCGHub Admin - Gerenciamento de Aberturas de One Piece*).
- **Rota Frontend**: `/adm/aberturas` (`AdminOpeningsPage.tsx`, protegida por papel `ADMINISTRADOR`).
- **Operações BFF**: `GET /backend/adm/abertura/pesquisa?termo=&status=`, `GET /backend/adm/abertura/{id}/visualizacao`, `POST /backend/adm/abertura/{id}/{inativar,reativar,excluir}`.
- **Layout e Tokens Stitch**:
  - Breadcrumb `Início > Mídia & Catálogo > Aberturas de One Piece`, título `Aberturas` (`font-headline-lg text-deep-navy`), subtítulo `"Gerenciamento do catálogo oficial de temas musicais de One Piece"` e botão primário `+ Cadastrar abertura` (`bg-ocean-blue hover:bg-deep-navy text-pure-white`).
  - Pílulas de filtro com contadores dinâmicos: `Todas (N)`, `Ativas (N)` e `Inativas (N)` (ativo em `bg-deep-navy text-pure-white`, padrão em `bg-surface-container-low text-secondary`) + busca `"Buscar por número, nome ou artista (ex: Hope, 20)..."`.
  - Tabela (`bg-pure-white rounded-xl border border-ice-border shadow-sm`) com cabeçalho `bg-deep-navy text-pure-white` e colunas: `MÍDIA` (miniatura 16:9 com fallback náutico), `Nº` (`#01` em `font-tabular-stat`), `NOME DA ABERTURA`, `ARTISTA`, `EPISÓDIOS`, `PREFERÊNCIAS` (contagem de escolhas na comunidade), `STATUS` (`• Ativa` em `bg-status-positive-bg text-status-positive-text` / `• Inativa` em `bg-status-warning-bg text-status-warning-text`), `AÇÕES` (`Editar`, `Inativar` / `Reativar`, `Excluir`).
- **Regras, Alerta `RN006` e Estados**:
  - **Proteção contra exclusão (`adm/F001 RN006`)**: Quando `preferencias > 0`, a ação `Excluir` exibe alerta informativo claro no modal de confirmação (e rejeição no backend `409`/`400`): `"Esta abertura já foi escolhida por usuários na comunidade e não pode ser excluída — utilize a opção Inativar para preservar as escolhas existentes."`
  - **Autorização (`RN002`)**: Acesso direto por usuário `USUARIO` (sem `ADMINISTRADOR`) exibe estado de acesso restrito (`403`) sem expor controles de escrita.
  - **Vazio / Carregamento**: Skeleton de tabela durante carregamento; estado vazio `"Nenhuma abertura encontrada para os filtros selecionados."`.

### Protótipo 16 — Modal Administrativo Criar/Editar Abertura (`P16`)
- **Tela Stitch**: `b2a45fd86fd84870b32e71fbd1c43fc4` (modal *Cadastrar abertura*).
- **Rota Frontend**: Modal `AdminOpeningFormModal.tsx` em `/adm/aberturas`.
- **Operações BFF**: `POST /backend/adm/abertura/incluir` e `POST /backend/adm/abertura/{id}/alterar`.
- **Campos (`React Hook Form` + Contrato `api.animethemes.moe`)**:
  - `Número da Abertura *` (`sequence`, inteiro `> 0`, único — `RN003`).
  - `Nome da Abertura *` (`song.title`, obrigatório — ex.: `"We Are!"`).
  - `Artista / Intérprete *` (`song.artists[].name`, obrigatório — ex.: `"Hiroshi Kitadani"`).
  - `Episódios de Exibição *` (`animethemeentries[].episodes`, obrigatório — ex.: `"1 a 47"`).
  - `URL da Imagem de Capa (Aspecto 16:9)` (`images[].link`) + botão **`Testar Prévia`** + caixa de pré-visualização 16:9 com fallback náutico caso a URL falhe.
  - `URL de Vídeo Público (AnimeThemes / YouTube)` (`videos[].link`).
  - Checkbox `Ativa para novas escolhas` (`ativa: true | false`).
  - Rodapé: `Cancelar` (ghost) e `Cadastrar abertura` / `Salvar alterações` (`bg-ocean-blue text-pure-white`).
- **Validações e Erros**: Rejeita número `<= 0` ou campos obrigatórios vazios (`text-error`); número duplicado na inclusão ou edição retorna `409` publicado no `#tcg-toast` (`bg-error-container text-on-error-container`).

### Protótipo 17 — Página `/comunidade/aberturas` (Catálogo Ativo, Ranking Top 5) e Card no Perfil (`P17`)
- **Telas Stitch**: `4734db8f5e32474ca6da6c27f95b7ada` / `8a09531ad18f495bbc2f422ed9d3f34d` (*Aberturas de One Piece & Ranking Oficial*) e integração no Perfil (`a20513d71abd449ba2b482f6bcc24089` / `9b383bb48db94fe485d3e71979323c57`).
- **Rotas Frontend**: `/comunidade/aberturas` (`FavoriteOpeningsPage.tsx`) + Card integrado em `/comunidade/perfil` e `/comunidade/perfil/:id` (`FavoriteOpeningProfileCard.tsx`).
- **Operações BFF**: `GET /backend/comunidade/abertura-preferida/pesquisa?termo=&filtro=`, `GET /backend/comunidade/abertura-preferida/ranking`, `GET /backend/comunidade/abertura-preferida/perfil/{perfilId}`, `POST /backend/comunidade/abertura-preferida/escolher`, `POST .../ocultar`, `POST .../reexibir`.
- **Layout da Página `/comunidade/aberturas`**:
  - **Banner Superior da Preferência Atual**: Miniatura 16:9, badge `ABERTURA ESCOLHIDA` + `X amigos também escolheram`, título `Op. 01 — We Are!`, artista • episódios, badge `Inativa para novas escolhas` (caso a abertura atual tenha sido inativada no `adm` — `RN006`, preservada até substituição), botão `Ver Detalhes` e **Toggle `Exibir no Perfil Público`** (`role="switch"`, controla `APR_VISIVEL_NO_PERFIL` via `POST /ocultar` e `POST /reexibir`).
  - **Área Principal (Esquerda — Catálogo de Aberturas Ativas)**:
    - Busca em tempo real: `"Filtrar por nome, número ou artista..."` (`RN001`).
    - Pílulas de filtro: `Todas as Aberturas`, `Escolhidas por Amigos`, `Top Ranking`.
    - Grid apenas com aberturas **`ATIVAS`** (`bg-pure-white rounded-xl border border-ice-border shadow-sm`): capa 16:9 (fallback SVG náutico), badges `★ SUA PREFERIDA` / `#N NO RANKING` / `Op. XX`, título, artista • episódios, contagem de votos e **contagem de amigos que escolheram cada abertura** (`X amigos`), botão **`Escolher como Preferida`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`) ou estado `✓ Ativa no Perfil`, e botão de abrir detalhes (`P18`).
  - **Sidebar Direita (`RANKING DA COMUNIDADE — Top 5 Escolhas Oficiais`)**:
    - Card `Total de Votos Ativos` (`font-tabular-stat`), lista ordenada `#1` a `#5` com barra proporcional (`bg-ocean-blue`), percentual exato (ex.: `40,0%`) e quantidade de votos (`RN004`).
    - Nota de privacidade: `"Preferências ocultas no perfil público somam normalmente no cálculo proporcional sem expor a identidade do usuário."`
    - **Estado Vazio do Ranking**: Exibe `Total de Votos Ativos: 0` e mensagem `"Nenhuma escolha registrada na comunidade ainda."`
- **Card da Abertura Preferida no Perfil Comunitário (`FavoriteOpeningProfileCard.tsx`)**:
  - **Visão do Proprietário (`/comunidade/perfil`)**: Exibe capa 16:9, `Op. XX — <Nome>`, artista, episódios, player/link de vídeo AnimeThemes, toggle de visibilidade pública (`Oculto no perfil público` / `Visível no perfil público`) e atalho `Trocar Abertura` (`/comunidade/aberturas`).
  - **Visão de Visitante / Amigo (`/comunidade/perfil/:id`, mediado por `AberturaPreferidaPrivacidadeProxy`)**:
    - Se pública: exibe a abertura, link/player AnimeThemes e, quando o visitante é amigo com a mesma abertura preferida, exibe badge destacado **`Mesma abertura preferida que você!`** (`bg-status-positive-bg text-status-positive-text`, `RN005`).
    - Se oculta (`visivelNoPerfil === false`): o Proxy omite completamente a abertura e **não** exibe correspondência pública (`RN003`, `RN005`).

### Protótipo 18 — Modal de Detalhes da Abertura Preferida (`P18`)
- **Tela Stitch**: `eb3be1f6e46e4ad8ae22f2fb8b39731e` (*Detalhes da Abertura — Modo Foco*).
- **Rota Frontend**: Modal `OpeningDetailsModal.tsx` aberto em `/comunidade/aberturas` ou a partir do card no Perfil.
- **Operação BFF**: `GET /backend/comunidade/abertura-preferida/{id}/visualizacao`.
- **Layout e Componentes**:
  - Hero 16:9 com capa (ou fallback SVG náutico), overlay escuro, badge `OP. XX`, título, artista • episódios, **player embutido/link oficial de vídeo (`AnimeThemes`)** (`▶ Assistir Abertura`) e CTA `Escolher como Preferida` / `★ Sua Preferida (Ativa)` + toggle de visibilidade pública quando for a escolha do usuário.
  - 3 cards informativos inferiores:
    1. **`Amigos que Escolheram`**: Contagem total + apelidos dos amigos com visibilidade pública (filtrados pelo `AberturaPreferidaPrivacidadeProxy`, sem jamais vazar amigos com escolha oculta).
    2. **`Posição Global`**: `#N no Ranking Oficial` + votos e percentual.
    3. **`Cronologia do Anime`**: Faixa de episódios (`Ep. 1 a 47`) e status administrativo.

---

## 6.5 Protótipos de Alta Fidelidade — `comunidade / F005`: Minha Coleção (`R1` — Ricardo Freitas)

> [!NOTE]
> Especificação detalhada alinhada à especificação [F005.md](../../tcghub/docs/comunidade/funcionalidades/F005.md) (`RN001`–`RN007`), aos **9 cenários** de [minha-colecao.feature](../../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature), ao projeto Stitch (`https://stitch.google.com/projects/18247718655827442438`), às telas oficiais de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) (**Protótipo 15** / `image15.png` e **Protótipo 16** / `image16.png`), aos tokens de [tokens.css](../../frontend/src/styles/tokens.css) (*Nautical Blue & White Marketplace*, **zero Bootstrap/Angular**), ao padrão GoF exclusivo **`Observer`** (`ColecaoPessoalObserver`, **zero `Proxy`**) e ao contrato oficial **`https://optcgapi.com`**. Os IDs **`R-P15`** e **`R-P16`** preservam integralmente os IDs **`P01`–`P20`** de Lucas Menezes sem colisão.

### 6.5.1 Inventário de Componentes, Store e Rotas (`frontend/src/`)
- **Store Zustand (`frontend/src/stores/collectionUiStore.ts` — `useCollectionUiStore`)** *(somente estado efêmero de UI)*:
  - `modalAdicionarAberto: boolean`, `itemEmEdicao: ItemColecaoEditavel | null`, `termoBuscaCatalogo: string`, `filtroColecaoCatalogo: string`, `termoFiltroBinder: string`, `filtroColecaoBinder: string`, `filtroIdiomaBinder: string`, `filtroCondicaoBinder: string`, `bannerFeedback: BannerFeedbackColecao | null`, ações de controle e `resetarEstadoUi()`.
- **Feature (`frontend/src/features/community/collection/`)**:
  - `types/collection.types.ts` (contratos alinhados ao BFF e aos metadados `optcgapi.com`: `card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `attribute`, `market_price`, `inventory_price`, `card_image`).
  - `api/collectionApi.ts` e `api/collectionQueries.ts` (`queryOptions`, loader `carregarMinhaColecao` para `routes/index.tsx`, `useSuspenseQuery` + `useMutation` invalidando conjuntamente `['comunidade', 'colecao-pessoal']` e `['comunidade', 'perfil-comunitario']` para manter os destaques de `F001` sincronizados via `IColecaoCartaConsulta`).
  - `components/AddCollectionCardModal.tsx` (**`R-P15`**).
  - `components/CollectionProgressCards.tsx` (cards por coleção + card/resumo de Valuation Total com sinalização parcial).
  - `components/CollectionBinderGrid.tsx` (grid do binder com stepper inline `- / +`, editar/remover e estado de cotação).
  - `components/CollectionSummaryProfileCard.tsx` (card compacto integrado em `ProfilePage.tsx` — `RN006`).
  - `pages/MyCollectionPage.tsx` (**`R-P16`**).
- **Rotas e Navegação**:
  - `frontend/src/routes/index.tsx`: adiciona rota protegida `/comunidade/colecao` com `loader: carregarMinhaColecao` e redirect legado `comunidade/colecao-pessoal/pesquisa` → `/comunidade/colecao`.
  - `frontend/src/features/community/profile/stores/useProfileUiStore.ts`: adiciona `'minha-colecao'` ao tipo `AbaComunidade`.
  - `frontend/src/components/layout/CommunitySubNav.tsx`: atualiza o botão **`Minha Coleção`** (`<Icon nome="auto_stories" />`) para `to="/comunidade/colecao"`, `definirAbaAtiva('minha-colecao')` e `classeAba(abaAtiva === 'minha-colecao')`.
  - `frontend/src/components/layout/HeaderNavbar.tsx`: adiciona `<Link to="/comunidade/colecao">` com `<Icon nome="auto_stories" />` `"Minha Coleção"` no drawer mobile (`lg:hidden`).
  - `frontend/src/features/community/profile/pages/ProfilePage.tsx`: integra `CollectionSummaryProfileCard` respeitando `resumoPublico` (`RN006`).

### Protótipo 15 (Ricardo) — Adicionar Carta à Coleção (`R-P15`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 15 — Adicionar carta à coleção*, `image15.png`), Stitch `https://stitch.google.com/projects/18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: Modal `AddCollectionCardModal.tsx` aberto sobre `/comunidade/colecao`.
- **Operações BFF**: `GET /backend/comunidade/colecao-pessoal/catalogo?termo=&colecao=`, `POST /backend/comunidade/colecao-pessoal/itens/incluir`, `POST /backend/comunidade/colecao-pessoal/itens/alterar`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`React Hook Form` + `optcgapi.com`)**:
  - **Overlay & Container**: Backdrop escuro translúcido (`bg-deep-navy/55 backdrop-blur-sm`) e modal `bg-pure-white rounded-2xl shadow-level-4` com botão fechar (`×`) no canto superior direito.
  - **Cabeçalho**: Eyebrow com ícone `library_add` + `ENTRADA DE ESTOQUE • TCGHUB MESH` (`font-label-sm uppercase text-ocean-blue`), `h2` **`Adicionar Carta à Coleção`** (`font-headline-lg text-deep-navy`, ou `Editar Item da Coleção` no modo edição) e subtítulo `"Adicione uma nova carta ao seu binder digital e acompanhe sua coleção em tempo real."`.
  - **Layout Interno em 2 Colunas (`grid-cols-1 lg:grid-cols-12 gap-space-lg`)**:
    - **Coluna Esquerda (Formulário)**:
      1. Campo `Buscar carta` com ícone `search`, input (`"Monkey D. Luffy OP01-003"`) e botão inline à direita **`Auto-completar`** (consulta `/catalogo` com metadados `optcgapi.com` e preenche automaticamente coleção, carta e metadados).
      2. Grid 2 colunas: `Coleção` (select, ex.: `Romance Dawn [OP-01]`) + `Carta` (select/campo, ex.: `Monkey D. Luffy`).
      3. Faixa de metadados *readonly* (`bg-surface-container-low rounded-xl p-3`): 4 colunas — `Número / Código` (`OP01-003` em `tabular-stat`), `Raridade` (`Líder (L)` em `text-ocean-blue`), `Cor` (indicador colorido + `Vermelho`) e `Tipo` (`Líder`).
      4. Linha 4 colunas: `Idioma` (valores padronizados: `Português` / `PT-BR`, `Inglês` / `EN`, `Japonês` / `JP`), `Condição` (valores padronizados: `Near Mint` / `NM`, `Mint`, `Slightly Played` / `SP`, `Moderately Played` / `MP`, `Played`), `Qtd` (stepper `-  1  +` + campo numérico editável) e **`Cotação Média`** (pílula *readonly* `bg-status-positive-bg text-ocean-blue font-tabular-price`, ex.: `R$ 480,00`; quando não existir `CotacaoReferencia` para `(carta, idioma, condicao)`, exibe badge explícito **`Sem cotação`** em `bg-status-warning-bg text-status-warning-text` — **nunca** `R$ 0,00` como cotação válida, `RN005`).
      5. `Observações` (`textarea` opcional, até 500 caracteres, placeholder `"Ex: Código foil em estado impecável guardada no binder principal sleeve duplo..."`).
    - **Coluna Direita (`PRÉ-VISUALIZAÇÃO • Ao Vivo`)**:
      - Card `bg-surface-container-low rounded-xl p-4`: topo `PRÉ-VISUALIZAÇÃO` + indicador `● Ao Vivo`.
      - Card interno `bg-pure-white rounded-xl border border-ice-border p-3`: imagem `aspect-[2.5/3.5]` com fallback SVG náutico e badges flutuantes: top-left (`LÍDER`, `bg-deep-navy text-pure-white`), top-right (`NM • PT-BR` refletindo condição + idioma selecionados, `bg-pure-white/95 text-ocean-blue`).
      - Abaixo da imagem: `OP01-003 • Romance Dawn` (esq.) + `Valor Ref.` (`R$ 480,00` em `font-tabular-price text-deep-navy`, ou `Sem cotação` quando ausente — `RN005`), e linha `Líder • Strike` (`card_type • attribute`).
      - Nota informativa com ícone `info`: *"Pré-visualização da carta que será adicionada à sua coleção."*
      - **Banner Contextual de Consolidação (`RN003`)**: quando a combinação `(carta, idioma, condicao)` selecionada **já existir** no binder do usuário no modo inclusão, exibe alerta informativo em `bg-status-warning-bg text-status-warning-text border border-steel-border`: *"Você já possui X exemplar(es) desta carta neste idioma e condição — ao confirmar, a quantidade será consolidada para X + Qtd."*
  - **Rodapé**: Alinhado à direita — `Cancelar` (ghost, fecha sem mutação) e **`+ Adicionar à Coleção`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, ou `Salvar Alterações` no modo edição).
- **Estados e Validações (`RN001`, `RN002`, `RN003`, `RN005`)**:
  - **Carregamento**: Skeleton/spinner no dropdown de busca ao consultar `/catalogo`.
  - **Quantidade Inválida (`RN002`)**: No cadastro inicial, `quantidade <= 0` exibe erro inline (`text-error`: `"A quantidade deve ser inteira e positiva."`) e rejeição no `#tcg-toast` (`bg-error-container text-on-error-container`). Na edição, valores `< 0` (`-1`) são bloqueados (`"A quantidade não pode ser negativa."`), enquanto alterar para `0` aciona remoção automática da coleção ativa com aviso claro.
  - **Sem Cotação (`RN005`)**: Exibe `"Sem cotação"` de forma explícita na pílula e na prévia sem atribuir zero.
  - **Erro de Rede / BFF**: Publicado no `#tcg-toast` sem perder os campos preenchidos no modal.

### Protótipo 16 (Ricardo) — Minha Coleção (`R-P16`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 16 — Minha coleção*, `image16.png`), Stitch `https://stitch.google.com/projects/18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rotas / Componentes**: `/comunidade/colecao` (`MyCollectionPage.tsx`, `CollectionProgressCards.tsx`, `CollectionBinderGrid.tsx`) e resumo público em `/comunidade/perfil` e `/comunidade/perfil/:id` (`CollectionSummaryProfileCard.tsx` dentro de `ProfilePage.tsx`).
- **Operações BFF**: `GET /backend/comunidade/colecao-pessoal/pesquisa`, `GET /backend/comunidade/colecao-pessoal/perfil/{usuarioId}/resumo`, `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`, `POST /backend/comunidade/colecao-pessoal/itens/alterar`, `POST /backend/comunidade/colecao-pessoal/itens/excluir`, `POST /backend/comunidade/colecao-pessoal/visibilidade`.
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - **Navegação (`CommunitySubNav`)**: Pílula **`Minha Coleção`** ativa (`bg-deep-navy text-pure-white`) ao lado das demais abas comunitárias, com selo à direita `• Sincronizado via TCGHub Ledger`.
  - **Banner de Feedback (Condicional após inclusão ou consolidação — `RN001`, `RN003`)**: Alert dismissível (`bg-status-positive-bg border border-sky-tint rounded-xl`) com ícone `check_circle`, mensagem principal (ex.: `Boa Hancock (OP07-038) adicionada com sucesso à sua Coleção!` ou `Quantidade consolidada para N exemplares!`), sublinha com quantidade, cotação de referência (ou `Sem cotação`) e condição, e botão `×` para dispensar.
  - **Cabeçalho da Página**:
    - Eyebrow `COLEÇÃO ATIVA • One Piece Card Game` (`font-label-sm text-ocean-blue`).
    - Título `h1` **`Minha Coleção`** (`font-headline-xl text-deep-navy`) + subtítulo `"Monitore a evolução dos seus conjuntos selados, singles catalogados e valuation de mercado em tempo real."`.
    - Controles à direita:
      1. Card compacto **`Resumo no Perfil Público`** (`RN006`): `role="switch"` (`aria-checked={resumoPublico}`) controlando `POST /visibilidade` (padrão `false`), com sublabel dinâmica `"Público para a comunidade"` (quando ativo) ou `"Privado — oculto no perfil"` (quando inativo).
      2. CTA primário **`+ Adicionar Carta`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`) abrindo `R-P15`.
  - **Faixa de Progresso por Coleção & Valuation (`CollectionProgressCards.tsx` — `RN004`, `RN005`)**:
    - **Card/Banner de Valuation Total da Coleção**: Exibe `Valuation Total Estimado` em `font-tabular-price text-deep-navy` (ex.: `R$ 180,00`); quando `valuation.parcial === true` (`RN005`), exibe badge explícito **`Valuation Parcial (N item(ns) sem cotação)`** em `bg-status-warning-bg text-status-warning-text border border-steel-border` e lista/sinaliza os itens sem cotação sem atribuir valor zero.
    - **Grid 3 Colunas (`grid-cols-1 md:grid-cols-3 gap-space-md`) por Coleção (`OP-01`, `OP-02`, `OP-03`, ...)**:
      - Topo: badge numérico (`01`, `02`, `03` em `bg-surface-container-low text-deep-navy`), eyebrow `BOOSTER PACK` + nome da coleção (`Romance Dawn`, `Paramount War`, `Pillars of Strength`), e pílula de percentual à direita (`56.5%` em `bg-sky-tint text-ocean-blue font-tabular-stat`).
      - Meio: `Progresso da Coleção` (esq.) e **`87 / 154`** (dir., cartas distintas possuídas / total catalogado — `RN004`, sem contar cópias ou variantes de idioma/condição), seguido de barra horizontal (`bg-surface-container` com preenchimento `bg-ocean-blue` / `bg-cobalt-accent`).
      - Base: `Valuation estimado` (esq.) e valor em `font-tabular-price text-deep-navy` (ou sinalização parcial quando aplicável — `RN005`).
  - **Seção `Cards Recentes no Binder` (`CollectionBinderGrid.tsx` — `RN001`, `RN002`, `RN003`, `RN005`)**:
    - Cabeçalho com título `Cards Recentes no Binder`, subtítulo `"Últimas adições ao seu catálogo pessoal de colecionador."`, contador `N Cards Registrados` e barra de filtros rápidos (termo por nome/código, coleção, idioma e condição).
    - Grid 4 colunas (`grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-space-md`) de cards `bg-pure-white rounded-2xl border border-ice-border p-space-sm shadow-sm`:
      - Imagem `aspect-[2.5/3.5]` (fallback SVG náutico) com badges flutuantes: top-left raridade (`bg-deep-navy text-pure-white`), top-right condição + idioma (`NM • PT-BR` em `bg-pure-white/95 text-ocean-blue`), e opcional bottom-left `RECÉM-ADICIONADO` (`bg-ocean-blue text-pure-white`).
      - Corpo: `<card_set_id> • <Cor>`, nome `h3`, atalho de avaliações (`★` / `Avaliar` → `/comunidade/avaliacoes/:card_set_id`), observações pessoais (quando preenchidas) e rodapé com cotação em `font-tabular-price` (ou badge explícito **`Sem cotação`** em `bg-status-warning-bg text-status-warning-text` — `RN005`, nunca `0`).
      - **Stepper Inline `-  Qtd  +` (`RN002`)**: Permite incrementar ou decrementar a quantidade diretamente no card; ao reduzir de `1` para **`0`**, dispara `POST /itens/alterar` (`quantidade = 0`) e **remove o item da coleção ativa** com feedback visual. Inclui também ações rápidas de **Editar** (abre `R-P15` em modo edição para alterar quantidade/observações) e **Remover** (`POST /itens/excluir`).
  - **Resumo Público Integrado ao Perfil (`CollectionSummaryProfileCard.tsx` em `ProfilePage.tsx` — `RN006`)**:
    - **Visitante (`/comunidade/perfil/:id`)**: Renderiza somente quando `resumoPublico === true` (retornado por `GET /perfil/{usuarioId}/resumo`). Exibe **exclusivamente** progresso por coleção e valuation autorizado (com sinalização parcial se aplicável) — **nunca** exibe listagem de cartas do binder nem observações privadas. Quando `resumoPublico === false`, o bloco fica completamente oculto para visitantes.
    - **Proprietário (`/comunidade/perfil`)**: Exibe o resumo + badge de status (`Público no perfil` / `Privado — oculto para visitantes`) e link `Gerenciar Coleção` (`/comunidade/colecao`).
- **Estados Obrigatórios**:
  - **Carregamento**: Skeleton em `bg-surface-container-low` via `Suspense` / TanStack Query.
  - **Binder Vazio**: Card pontilhado náutico (`border-2 border-dashed border-steel-border bg-surface-container-low/60`) com ícone `auto_stories`, mensagem `"Sua coleção pessoal ainda está vazia. Adicione sua primeira carta para acompanhar progresso e valuation."` e CTA **`+ Adicionar Primeira Carta`**.
  - **Erro (`#tcg-toast`)**: Qualquer rejeição de domínio (`quantidade <= 0` no cadastro, `< 0` na edição, acesso não autorizado ou erro HTTP) é publicada no `#tcg-toast` (`bg-error-container text-on-error-container`).
  - **Consulta de Posse na Wishlist (`RN007`)**: Endpoint `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}` retorna `{ cartaId, totalExemplares, avisoPosse }`, somando todas as cópias da carta independentemente de idioma e condição para exibição informativa e não bloqueante ao adicionar item na Wishlist.

---

## 6.6 Protótipos de Alta Fidelidade — `loja / F001`: Comprar Produto (`R2` — Ricardo Freitas)

> [!NOTE]
> Especificação detalhada alinhada às **10 Regras de Negócio (`RN001`–`RN010`)** e aos **5 Requisitos Funcionais** de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx), aos **21 cenários BDD** de [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature), ao projeto Stitch **`Nautical Blue & White Marketplace`** (`https://stitch.google.com/projects/18247718655827442438`), às **9 telas oficiais** (`Protótipo 1`–`Protótipo 9` / `image1.png`–`image9.png`), aos tokens de [tokens.css](../../frontend/src/styles/tokens.css) (**zero Bootstrap/Angular**), ao padrão GoF exclusivo **`Observer`** (`PedidoEventoObserver` e `DisponibilidadeEstoqueObserver`, **zero `Proxy`**) e ao contrato oficial **`https://optcgapi.com`**. Os IDs **`R-P01`–`R-P09`** não colidem com `P01`–`P20` (Lucas) nem com `R-P15`–`R-P16` (Ricardo `R1`).
> **Exclusões Explícitas de Escopo (`.docx`)**: **Boleto Bancário** e **Custódia Escrow** eventualmente visíveis nas imagens de referência não fazem parte de `R2`; o botão **Adicionar à Wishlist** em `R-P02` pertence à entrega futura **`R4`**.

### 6.6.1 Inventário de Componentes, Store e Rotas (`frontend/src/`)
- **Store Zustand (`frontend/src/stores/storeUiStore.ts` — `useStoreUiStore`)** *(somente estado efêmero de UI)*:
  - `termoBuscaCatalogo: string`, `tipoFiltro: 'TODOS' | 'CARTA_AVULSA' | 'BOOSTER_BOX' | 'DECK'`, `colecaoFiltro: string`, `corFiltro: string`, `raridadeFiltro: string`, `precoMin: string`, `precoMax: string`, `ordenacaoCatalogo: string`, `cepSimulacao: string`, `modalSelecionarEnderecoAberto: boolean`, `modalNovoEnderecoAberto: boolean`, `enderecoEditandoId: string | null`, `enderecoSelecionadoId: string | null`, `modalidadeFrete: 'PAC' | 'SEDEX'`, `metodoPagamento: 'PIX' | 'CARTAO'`, `pedidoAtivoId: string | null`, `filtroStatusPedidos: string`, `termoBuscaPedidos: string`, `feedbackRecente: string | null`, ações de controle e `resetarEstadoUi()`.
- **Feature (`frontend/src/features/store/checkout/`)**:
  - `types/store.types.ts` (contratos alinhados ao BFF e aos metadados `optcgapi.com`: `card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `sub_types`, `counter_amount`, `attribute`, `market_price`, `inventory_price`, `card_image`).
  - `api/storeApi.ts` e `api/storeQueries.ts` (`queryOptions`, loaders `carregarCatalogoLoja`, `carregarProdutoLoja`, `carregarCarrinho`, `carregarCheckout`, `carregarMeusPedidos`, `carregarDetalhePedido` para `routes/index.tsx`, `useSuspenseQuery` + `useMutation` invalidando `['loja', 'catalogo']`, `['loja', 'carrinho']`, `['loja', 'enderecos']`, `['loja', 'pedidos']` e `['comunidade', 'avaliacao-produto']` após pagamento/reembolso).
  - `pages/StoreCatalogPage.tsx`, `components/StoreFilterSidebar.tsx`, `components/ProductCard.tsx` (**`R-P01`** — `/loja/catalogo`).
  - `pages/ProductDetailPage.tsx`, `components/ProductVariantsSelector.tsx`, `components/ShippingSimulatorCard.tsx` (**`R-P02`** — `/loja/produtos/:produtoId`).
  - `pages/CartPage.tsx` (**`R-P03` (etapa carrinho)** — `/loja/carrinho`), `pages/CheckoutPage.tsx` (**`R-P03` (etapa checkout) + `R-P04`–`R-P07`** — `/loja/checkout`), `components/CartItemsList.tsx`, `components/OrderSummaryCard.tsx`.
  - `components/AddressSelectorModal.tsx` (**`R-P04`**).
  - `components/AddressFormModal.tsx` (**`R-P05`**).
  - `components/PaymentMethodPanel.tsx` (**`R-P06`**).
  - `components/PaymentFailureBanner.tsx` (**`R-P07`**).
  - `pages/MyOrdersPage.tsx` (**`R-P08`** — `/loja/pedidos`).
  - `pages/OrderTrackingPage.tsx`, `components/OrderTimelineCard.tsx` (**`R-P09`** — `/loja/pedidos/:pedidoId`).
- **Rotas, Navegação e `AutenticacaoRecurso`**:
  - `frontend/src/routes/index.tsx`: adiciona rotas protegidas `/loja/catalogo`, `/loja/produtos/:produtoId`, `/loja/carrinho`, `/loja/checkout`, `/loja/pedidos` e `/loja/pedidos/:pedidoId` (preservando `/comunidade/avaliacoes` intacto para `F003`).
  - `frontend/src/components/layout/HeaderNavbar.tsx`: preserva o link **`Catálogo`** (`/comunidade/avaliacoes` — `F003`), adiciona navegação para **`Loja`** (`/loja/catalogo`) e **`Meus Pedidos`** (`/loja/pedidos`) na barra superior e no drawer mobile (`lg:hidden`, junto de `Carrinho` em `/loja/carrinho`), ajusta `emComunidade` para não marcar `Comunidade` em rotas `/loja/*`, e conecta o botão de **Carrinho** (`shopping_bag`, `aria-label="Carrinho de Compras"`) a `/loja/carrinho` com badge dinâmico (`quantidadeTotalItens`) consultado via TanStack Query **somente quando `autenticado && Boolean(autorizacoesDe('carrinho')?.buscar)`** (evitando regressões em testes como `CardReviewDetailPage.test.tsx`).
  - `AutenticacaoRecurso` (`GET /backend/autenticacao`) e `frontend/src/features/auth/api/authApi.ts`: expõem campos planos no nível raiz do JSON — `produtoLoja`, `disponibilidadeProduto`, `carrinho`, `enderecoCliente` e `pedido` (alinhado a `autorizacoesDe(agregado)` e ao padrão de `perfilComunitario` / `colecaoPessoal`).

### Protótipo 1 (Ricardo) — Catálogo de Cartas (`R-P01`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 1 — Catálogo de cartas*, `image1.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/catalogo` (`StoreCatalogPage.tsx`, `StoreFilterSidebar.tsx`, `ProductCard.tsx`), integrado ao link `Loja` em `HeaderNavbar.tsx`.
- **Operações BFF**: `GET /backend/loja/catalogo/produtos?termo=&tipo=&colecao=&cor=&raridade=&precoMin=&precoMax=&ordenacao=`, `POST /backend/loja/carrinho/itens/incluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`optcgapi.com`)**:
  - **Cabeçalho**: Breadcrumb `Início / Catálogo`, `h1` **`Catálogo de Cartas`** (`font-headline-xl text-deep-navy`), pílula contadora `N cartas encontradas` (`bg-sky-tint text-ocean-blue font-label-sm`) e seletor à direita `Ordenar por:` (`Mais Recentes`, `Menor Preço`, `Maior Preço`, `Nome A-Z`).
  - **Layout 2 Colunas (`grid-cols-1 lg:grid-cols-12 gap-space-lg`)**:
    - **Sidebar Esquerda (`lg:col-span-3`, card `bg-pure-white rounded-xl border border-ice-border p-space-md`)**:
      - Cabeçalho `Filtros` + botão `Limpar Filtros`.
      - Busca por texto (`Código (ex: OP01) ou nome...`).
      - **`TIPO DE PRODUTO`**: opções `Todos`, `Cartas Avulsas`, `Booster Box`, `Starter Deck` com contadores tabulares.
      - **`COLEÇÃO`**: checkboxes `OP-01 Romance Dawn`, `OP-02 Paramount War`, `OP-03 Pillars of Strength`, `ST-01 Straw Hat Crew`, etc.
      - **`COR DA CARTA`**: pílulas clicáveis `Todas`, `Vermelho`, `Azul`, `Verde`, `Roxo`, `Preto`, `Amarelo` (ativo em `bg-deep-navy text-pure-white`).
      - **`RARIDADE`**: checkboxes `Líder (L)`, `Secreta (SEC)`, `Super Rara (SR)`, `Rara (R)`, `Incomum (UC)`, `Comum (C)`.
      - **`PREÇO (R$)`**: campos numéricos `Mín` até `Máx` (`BigDecimal`).
    - **Grid Principal (`lg:col-span-9`, `grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-space-md`)**:
      - Card `bg-pure-white rounded-xl border border-ice-border p-space-sm shadow-sm`:
        - Imagem `aspect-[2.5/3.5]` (`card_image` com fallback SVG náutico); badge top-left de raridade (`SEC`, `SR`, `R`, `LÍDER` em `bg-deep-navy text-pure-white`); badge top-right de condição/disponibilidade (`Near Mint`, `Played`, `Em estoque` em `bg-pure-white/95 text-ocean-blue` ou **`Esgotado`** quando `estoqueDisponivel === 0`).
        - Linha de avaliação comunitária (`★ 4.9 (42)`), nome do produto (`font-headline-sm text-deep-navy`), código + cor (`OP01-001 • Vermelho`), preço unitário (`R$ 180,00` em `font-tabular-price text-deep-navy`) e botão primário **`+ Adicionar`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, ou botão desabilitado **`Esgotado`** em `bg-surface-container text-outline` quando `estoqueDisponivel === 0`).
        - Clicar na imagem ou título abre `R-P02` (`/loja/produtos/:produtoId`).
      - Paginação inferior (`< 1 2 3 ... >`).
- **Estados e Regras (`RN001`)**:
  - **Vazio**: `"Nenhum produto encontrado para os filtros aplicados."` com botão `Limpar Filtros`.
  - **Carregamento**: Skeleton de sidebar e cards em `bg-surface-container-low`.
  - **Inclusão no Carrinho (`+ Adicionar`)**: adiciona `1` unidade ao carrinho **sem reservar estoque**; se já existir no carrinho, consolida a quantidade respeitando `estoqueDisponivel`.

### Protótipo 2 (Ricardo) — Carta em Foco (`R-P02`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 2 — Carta em foco*, `image2.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/produtos/:produtoId` (`ProductDetailPage.tsx`, `ProductVariantsSelector.tsx`, `ShippingSimulatorCard.tsx`).
- **Operações BFF**: `GET /backend/loja/catalogo/produtos/{produtoId}`, `GET /backend/loja/frete/simular?cep=&modalidade=&produtoId=&quantidade=&pesoGramas=`, `POST /backend/loja/carrinho/itens/incluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`optcgapi.com`)**:
  - Breadcrumb `Início / Catálogo / <card_set_id> — <card_name>`.
  - **Grid Superior 2 Colunas (`grid-cols-1 lg:grid-cols-12 gap-space-lg`)**:
    - **Coluna Esquerda (`lg:col-span-5`)**:
      - Card da imagem (`aspect-[2.5/3.5]` com fallback SVG náutico), badges `rarity / card_type`, condição da variante selecionada (`Near Mint`, `Played`), rodapé com `set_id set_name` e identificador do produto.
      - Card opcional informativo `Histórico de Mercado` (variação recente).
    - **Coluna Direita (`lg:col-span-7`)**:
      - Cabeçalho: pílula `card_set_id • One Piece Card Game`, nota comunitária `★ média (qtd)` à direita, `h1` `card_name` (`font-headline-xl text-deep-navy`).
      - **Grade de 4 Mini-Cards `optcgapi.com`**: `TIPO` (`card_type`), `COR` (`card_color`), `PODER` (`card_power`), `VIDA / CUSTO` (`card_cost`), mais linha `Atributo` (`attribute`), `Subtipo` (`sub_types`) e `Peso` (`pesoGramas` em `g`).
      - **Seletor de Variantes / Condição** *(Cenário 2 de `comprar-produto.feature`)*: pílulas/cards selecionáveis para alternar entre variantes ativas da mesma carta (ex.: `Near Mint — R$ 45,00 (3 disp.)` vs. `Played — R$ 30,00 (2 disp.)`), atualizando preço, condição e estoque exibidos sem alterar a rota base ou navegando para o `produtoId` da variante.
      - **Bloco de Compra & Estoque (`RN001`)**:
        - `Valor Unitário` em `font-display-lg text-deep-navy tabular-nums` + subtexto `5% de desconto à vista no PIX` (`RN004`);
        - Indicador de disponibilidade à direita: `● N unidades em estoque` (`quantidadeDisponivel = quantidadeTotal - quantidadeReservada` em `text-status-positive-text`) ou `Esgotado` (`text-error`);
        - Stepper `-  Qtd  +` (mínimo `1`, validando inteiro positivo `> 0` e `<= quantidadeDisponivel` — `RN001`) + botão primário **`Adicionar ao Carrinho`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`).
        - **Escopo `R2` vs. `R4` (Wishlist)**: o botão **`Adicionar à Wishlist`** presente no mockup conceitual pertence exclusivamente à funcionalidade futura **`R4 — Wishlist`**; em `R2` fica **omitido** (ou exibido apenas como placeholder desabilitado `"Wishlist (R4 em breve)"`), sem ação de negócio.
      - **Simulação de Envio (`RN003`)**:
        - Campo CEP (`00000-000`) + botão **`Calcular`** (`bg-sky-tint text-ocean-blue`).
        - Exibe opções retornadas por `FreteServico`: `Correios SEDEX` (valor `BigDecimal` + prazo em dias úteis) e `Correios PAC` (valor `BigDecimal` + prazo em dias úteis). Caso CEP ou peso total não tenham tarifa aplicável, exibe alerta explícito em `bg-error-container text-on-error-container`.
  - **Seção Inferior**: `Avaliações da Comunidade` (resumo e atalho para `/comunidade/avaliacoes/:card_set_id` da `F003`).
- **Estados e Validações (`RN001`, `RN003`)**:
  - Tentativa de adicionar `<= 0` ou `> quantidadeDisponivel` exibe erro inline (`text-error`) e toast no `#tcg-toast`.
  - Adição ao carrinho exibe confirmação sem reservar estoque.

### Protótipo 3 (Ricardo) — Carrinho e Checkout (`R-P03`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 3 — Página de checkout*, `image3.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rotas / Componentes**: `/loja/carrinho` (`CartPage.tsx`) e `/loja/checkout` (`CheckoutPage.tsx`), compartilhando `CartItemsList.tsx`, `ShippingSimulatorCard.tsx` e `OrderSummaryCard.tsx`.
- **Operações BFF**: `GET /backend/loja/carrinho`, `POST /backend/loja/carrinho/itens/alterar`, `POST /backend/loja/carrinho/itens/excluir`, `GET /backend/loja/frete/simular?cep=&modalidade=`, `GET /backend/loja/enderecos`, `POST /backend/loja/pedidos/resumo`, `POST /backend/loja/pedidos/incluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - Breadcrumb `Início / Carrinho & Fechamento de Pedido` + **Stepper de 3 Etapas** à direita (`1 Revisão` — `2 Entrega` — `3 Pagamento`).
  - **Coluna Esquerda (`lg:col-span-8`, blocos empilhados)**:
    1. **Card `Itens no Carrinho`** (`N linhas • M itens`):
       - Cada linha exibe miniatura `aspect-[2.5/3.5]` com badge de raridade (`SEC`, `SR`, `SEALED`), nome do produto + pílula de condição (`Near Mint`), `<card_set_id> • <set_name>`, indicação de estoque disponível e peso unitário;
       - Stepper `-  Qtd  +` (dispara `POST /carrinho/itens/alterar`, validando inteiro `> 0` e `<= estoqueDisponivel` — `RN001`);
       - Subtotal da linha + preço unitário (`un: R$ ...`) em `font-tabular-price` e botão lixeira (`POST /carrinho/itens/excluir`).
    2. **Card `Cálculo de Frete & Envio`** (`Peso estimado total: Xg` calculado como `SUM(pesoGramas * quantidade)`):
       - Input CEP (pré-preenchido pelo endereço selecionado ou digitado) + botão `Calcular`;
       - Cards de rádio selecionáveis **`Envio Econômico (PAC)`** (prazo em dias úteis + valor `BigDecimal`) e **`Expresso (SEDEX)`** (prazo em dias úteis + valor `BigDecimal`) (`RN003`).
    3. **Card `Endereço de Entrega Cadastrado`** (`RN005`):
       - Exibe endereço ativo (`PADRÃO` quando `principal === true`, destinatário, logradouro, número, complemento, bairro, cidade - UF, CEP) e botão **`Alterar`** (abre `R-P04 — Selecionar endereço`), ou botão **`+ Cadastrar Endereço`** (`R-P05`) caso o usuário ainda não tenha nenhum endereço salvo.
  - **Coluna Direita (`lg:col-span-4` — `Resumo do Pedido`)**:
    - Linhas financeiras tabulares (`font-tabular-stat` / `font-tabular-price`):
      - `Subtotal (N itens)` (`subtotalProdutos`);
      - `Frete (PAC / SEDEX)` (`valorFrete`);
      - `Desconto PIX (5% sobre o subtotal)` (`- R$ ...` em `text-status-positive-text` quando `PIX`, ou `R$ 0,00` quando `CARTAO` — **regra estrita `RN004`**: `desconto = 5% * subtotalProdutos`, nunca incidindo sobre o frete);
      - **`Total Final`**: `subtotalProdutos + valorFrete - valorDesconto`.
    - Nota informativa de reserva: `"Ao finalizar o pedido, o preço dos itens é congelado e o estoque fica reservado por 30 minutos para conclusão do pagamento."` (`RN002` — destacando que no carrinho, antes de finalizar o pedido, o estoque não é reservado).
    - **Seletor de Forma de Pagamento (`RN004`)**: apenas **`PIX (5% OFF no subtotal)`** e **`Cartão de Crédito`** (trocar entre `PIX` e `CARTAO` recalcula imediatamente `valorDesconto` e `Total Final`). **Boleto Bancário e Garantia Escrow do mockup são explicitamente excluídos do escopo R2**.
    - CTA primário: **`Finalizar Pedido • R$ ...`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`) — cria o `Pedido` `PENDENTE` com snapshot do endereço (`RN005`), preços congelados em `ItemPedido`, reserva de estoque por **30 minutos** (`RN002`) e avança para `R-P06`.
    - Link inferior `← Continuar Comprando no Catálogo` (`/loja/catalogo`).
- **Estados Obrigatórios**:
  - **Carrinho Vazio**: Card pontilhado náutico com mensagem `"Seu carrinho está vazio."` e CTA `Explorar Catálogo` (`/loja/catalogo`).
  - **Erros (`#tcg-toast`)**: Quantidade `<= 0` ou acima do estoque disponível (`RN001`), CEP/peso sem tarifa (`RN003`), ou ausência de endereço selecionado bloqueiam a criação do pedido com feedback claro.

### Protótipo 4 (Ricardo) — Selecionar Endereço (`R-P04`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 4 — Selecionar endereço*, `image4.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: Modal `AddressSelectorModal.tsx` aberto a partir de `R-P03` (`/loja/checkout`).
- **Operações BFF**: `GET /backend/loja/enderecos`, `POST /backend/loja/enderecos/{enderecoId}/alterar`, `POST /backend/loja/enderecos/{enderecoId}/principal`, `POST /backend/loja/enderecos/{enderecoId}/excluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - Overlay `bg-deep-navy/55 backdrop-blur-sm` + container `bg-pure-white rounded-2xl shadow-level-4 max-w-2xl`.
  - Cabeçalho: ícone pin (`text-ocean-blue`) + `h2` **`Selecionar Endereço de Entrega`**, subtítulo `"Escolha onde você deseja receber o seu pedido ou adicione um novo local de entrega."`, botão fechar (`×`).
  - Lista de cards de rádio selecionáveis (`border-2 border-ocean-blue bg-status-positive-bg/30` quando selecionado; `border-ice-border` nos demais):
    - Nome do destinatário + badge **`Padrão`** (`bg-sky-tint text-ocean-blue`) quando `principal === true`;
    - Logradouro, número, complemento, bairro, cidade - UF, CEP;
    - Ação `Editar` à direita de cada item (abre `R-P05` em modo edição — lembrando `RN005`: editar um endereço salvo nunca altera pedidos já criados!).
  - Botão pontilhado full-width **`+ Adicionar Novo Endereço`** (`border-2 border-dashed border-steel-border`, abre `R-P05`).
  - Rodapé: `Cancelar` (ghost) e **`Confirmar Endereço`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`).
- **Estados**: Lista vazia exibe atalho direto para `+ Adicionar Novo Endereço`; confirmar recalcula automaticamente o frete `PAC`/`SEDEX` pelo novo CEP selecionado (`RN003`).

### Protótipo 5 (Ricardo) — Novo Endereço (`R-P05`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 5 — Novo endereço*, `image5.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: Modal `AddressFormModal.tsx` aberto sobre `/loja/checkout` (a partir de `R-P03` ou `R-P04`).
- **Operações BFF**: `POST /backend/loja/enderecos/incluir` (e `POST /backend/loja/enderecos/{enderecoId}/alterar` na edição).
- **Layout Pixel-a-Pixel e Campos (`React Hook Form`)**:
  - Cabeçalho: ícone pin `+` + `h2` **`Novo Endereço de Entrega`** (ou `Editar Endereço`), subtítulo `"Cadastre um novo endereço para o envio seguro dos seus cards e colecionáveis."`, botão `×`.
  - Formulário:
    - `Nome do Destinatário *` (full-width)
    - Grid 2 colunas: `CEP *` (formato `00000-000` com atalho `Buscar CEP`) + `Telefone de Contato (opcional)`
    - Grid 3 colunas (`2 + 1`): `Rua / Avenida (Logradouro) *` + `Número *`
    - Grid 2 colunas: `Complemento (opcional)` + `Bairro *`
    - Grid 2 colunas: `Cidade *` + `Estado / UF *` (select com UFs)
    - Checkbox `Definir como endereço padrão de entrega` (`principal`)
  - Rodapé: `Cancelar` (ghost) e **`✓ Salvar Endereço`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`).
- **Validações e Erros (`RN005`)**: Campos obrigatórios vazios e formato de CEP/UF inválido exibem erro inline (`text-error`); ao salvar, o novo endereço é selecionado automaticamente no checkout.

### Protótipo 6 (Ricardo) — Forma de Pagamento (`R-P06`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 6 — Forma de pagamento*, `image6.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/checkout` (etapa de pagamento de pedido `PENDENTE` — `PaymentMethodPanel.tsx`).
- **Operações BFF**: `POST /backend/loja/pedidos/{pedidoId}/tentativas`, `POST /backend/loja/pedidos/{pedidoId}/confirmar-pagamento`, `POST /backend/loja/pedidos/{pedidoId}/recusar-pagamento`.
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - Stepper superior: `ETAPA 1 Revisão do Pedido (✓)` → `ETAPA 2 Entrega Segura (✓)` → `ETAPA ATUAL Pagamento` *(sem menção a Escrow)*.
  - Cabeçalho: `h1` **`Forma de Pagamento`**, subtítulo `"Selecione o método de pagamento para concluir seu pedido dentro do prazo da reserva."` + contador regressivo ao vivo dos **30 minutos** (`expiraEm` — `RN002`, `RN007`).
  - **Coluna Esquerda (`lg:col-span-8`)**:
    - **Card Rádio 1 — `PIX Instantâneo`**: badges `5% OFF no subtotal` (`bg-status-positive-bg text-status-positive-text`) + `Aprovação imediata`, valor total recalculado com desconto de 5% apenas sobre o subtotal (`RN004`). Quando selecionado, expande caixa interna com QR Code dinâmico, campo `CÓDIGO PIX COPIA E COLA`, botão `Copiar` e prazo restante até `expiraEm` (sem reiniciar os 30 min — `RN007`, `RN008`).
    - **Card Rádio 2 — `Cartão de Crédito`**: valor integral (`subtotal + frete`, desconto `0.00` — `RN004`), seleção/identificação de tentativa vigente (`TentativaPagamento` — `RN010`).
    - **Exclusão Explícita de Escopo (`.docx`)**: **`Boleto Bancário`** e **`Retenção em Custódia Escrow`** exibidos na imagem de referência **NÃO** são renderizados nem suportados em `R2`.
    - Rodapé: `← Voltar para Entrega` e CTA **`Confirmar Pagamento & Concluir Pedido`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white` — dispara confirmação da tentativa vigente `RN006`, garantindo idempotência contra duplo clique/reenvio).
  - **Coluna Direita (`lg:col-span-4` — `Resumo Financeiro`)**:
    - Miniaturas dos itens do pedido + contagem (`N Itens`);
    - `Subtotal`, `Frete (PAC/SEDEX)`, `Desconto PIX (5% sobre subtotal)`, **`TOTAL A PAGAR`** (`valorTotal` autorizado da tentativa vigente);
    - Bloco **`DESTINATÁRIO & ENTREGA`** exibindo o snapshot imutável gravado no pedido (`RN005`).
- **Regras Críticas (`RN004`, `RN006`, `RN010`)**:
  - Trocar entre `PIX` e `CARTAO` cria uma nova `TentativaPagamento` vigente com o valor recalculado e marca automaticamente a tentativa anterior como **`INVALIDADA`** (`RN010`).
  - Confirmação válida muda `Pedido` para `PAGO` (com `pagoEm`), `TentativaPagamento` para `APROVADA` e `ReservaEstoque` para `EFETIVADA`, baixando estoque sem duplicidade (`RN006`).

### Protótipo 7 (Ricardo) — Falha de Pagamento (`R-P07`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 7 — Falha de pagamento*, `image7.png` + nota explícita do documento: *"A falha da tentativa não cancela imediatamente o pedido"*), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/checkout` (estado de falha de tentativa / expiração — `PaymentFailureBanner.tsx`).
- **Operações BFF**: `GET /backend/loja/pedidos/{pedidoId}`, `POST /backend/loja/pedidos/{pedidoId}/tentativas`, `POST /backend/loja/pedidos/{pedidoId}/recusar-pagamento`, `POST /backend/loja/pedidos/{pedidoId}/cancelar`.
- **Layout Pixel-a-Pixel e Conformidade Estrita (`RN007`, `RN008`, `RN010`)**:
  - Stepper superior: `ETAPA 1 • Aprovada` → `ETAPA 2 • Entrega` → `ETAPA 3 • Recusado / Expirado` (`bg-error-container text-on-error-container`).
  - **Banner Principal de Falha**:
    - Quando `!pedido.estaExpirado()` (`status === 'PENDENTE'` dentro dos 30 min — `RN007`): badge `PAGAMENTO NÃO CONCLUÍDO`, timestamp da tentativa `RECUSADA`, título `Falha na Tentativa de Pagamento`, explicação clara de que **o pedido permanece `PENDENTE` e o estoque continua reservado até `expiraEm` (sem reiniciar o prazo de 30 min)**, e botão **`Repetir Pagamento`** (`bg-deep-navy text-pure-white`).
    - Quando `pedido.estaExpirado()` ou `status === 'CANCELADO'` (`> 30 min` — `RN008`): badge `PEDIDO EXPIRADO / CANCELADO`, explicação de que o prazo de 30 minutos expirou e as reservas foram liberadas (`ReservaEstoque = LIBERADA`), bloqueando novas tentativas de pagamento e oferecendo `Voltar ao Catálogo`.
  - **Coluna Esquerda (`lg:col-span-7`)**:
    - Card **`Diagnóstico da Transação`**: status da tentativa (`RECUSADA` ou `INVALIDADA`), duas caixas informativas alinhadas às regras reais (`Reserva Mantida até expiraEm` vs. `Reserva Liberada após Expiração`, `Sem Cobrança Concluída` — sem menção a Escrow ou janela de 15 min).
    - Card **`O que pode ter acontecido?`**: 4 cartões de causas (1. Tempo limite expirado, 2. Bloqueio preventivo, 3. Instabilidade de rede, 4. Dados divergentes / tentativa invalidada ou encaminhada para conciliação `RN010`).
  - **Coluna Direita (`lg:col-span-5` — `Tentativa de Compra`)**:
    - Lista dos itens do pedido (`ItemPedido` com preço congelado), `Subtotal`, `Frete`, `Desconto PIX` (se aplicável) e `Valor da Tentativa` *(excluindo `Taxa de Custódia Escrow` do mockup)*;
    - Ações enquanto dentro de `expiraEm`: **`Tentar Pagamento Novamente`** (mesmo método) e **`Trocar para PIX / Cartão`** (recalcula o valor autorizado e invalida a tentativa anterior sem reiniciar `expiraEm` — `RN007`, `RN010`), além de `Continuar Comprando no Catálogo`.

### Protótipo 8 (Ricardo) — Meus Pedidos (`R-P08`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 8 — Meus pedidos*, `image8.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/pedidos` (`MyOrdersPage.tsx`).
- **Operação BFF**: `GET /backend/loja/pedidos?status=&termo=&ordenacao=` (filtrado estritamente pelo `UsuarioIdentificador` autenticado — `RN009`).
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - Breadcrumb `Início / Minha Conta / Meus Pedidos`.
  - **Cabeçalho + KPIs Superiores**: `h1` **`Meus Pedidos`**, subtítulo `"Acompanhe suas compras, pagamentos e rastreamento de entregas vinculados à sua conta."`, e cartões resumidos (`Total Comprado`, `Pedidos Ativos / Em Trânsito` — **excluindo** o cartão `Custódia Escrow` da imagem conceitual).
  - **Barra de Busca & Filtros**: campo `Buscar por número do pedido (#...) ou nome da carta...`, ordenação (`Mais recentes`, `Maior valor`) e pílulas de status com contadores (`Todos`, `Pendente`, `Pago / Em Preparação`, `Em Transporte`, `Entregues`, `Cancelados`).
  - **Lista de Cards de Pedido (`bg-pure-white rounded-2xl border border-ice-border p-space-md shadow-sm`)**:
    - Topo: `Pedido #<id>`, data de realização, badge de status (`PENDENTE`, `PAGO`, `Em Preparação`, `Em Transporte`, `Entregue`, `CANCELADO`) e, quando existente, pílula copiável do código de rastreio (`BR123456789` — `Envio`);
    - Quando em transporte, mini linha do tempo de envio (`Postado`, `Em Trânsito`, `Saiu para Entrega`, `Entregue`);
    - Lista de `ItemPedido` (miniatura, código `card_set_id`, condição, coleção, nome, `Qtd: N`, valor unitário congelado);
    - Rodapé: `Volume` (`N itens`), `Modalidade de Frete` (`PAC` ou `SEDEX`), `Valor Total` (`font-tabular-price text-deep-navy`), botão **`Ver Detalhes`** / **`Acompanhar Pedido`** (`bg-ocean-blue text-pure-white`, navega para `R-P09`) e, se `PENDENTE` dentro do prazo, atalho **`Concluir Pagamento`** (`R-P06`).
    - **Exclusão Explícita de Escopo**: não exibir badges `Proteção Escrow Ativa`, `Custódia Liberada` nem o banner inferior `Garantia Escrow TCGHub de 7 Dias`.
- **Estados e Privacidade (`RN009`)**:
  - **Vazio**: `"Você ainda não realizou nenhum pedido."` + CTA `Explorar Catálogo`.
  - **Privacidade (`RN009`)**: A listagem retorna exclusivamente os pedidos do usuário autenticado (nunca expondo pedidos de outros compradores).

### Protótipo 9 (Ricardo) — Acompanhar Pedido (`R-P09`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 9 — Acompanhar pedido*, `image9.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/pedidos/:pedidoId` (`OrderTrackingPage.tsx`, `OrderTimelineCard.tsx`).
- **Operação BFF**: `GET /backend/loja/pedidos/{pedidoId}`, `POST /backend/loja/pedidos/{pedidoId}/reembolsar` (autorização estrita do proprietário `RN009`).
- **Layout Pixel-a-Pixel e Tokens Stitch**:
  - Breadcrumb `Início / Minha Conta / Meus Pedidos / Pedido #<id>` + link `← Voltar para Meus Pedidos` (`/loja/pedidos`).
  - **Cabeçalho do Pedido**: `h1` `Pedido #<id>`, badge de status (`PAGO` / `Em Preparação` / `Em Transporte` / `Entregue` / `PENDENTE` / `CANCELADO` / `REEMBOLSADO`), data/hora e quantidade de itens.
  - **Card `Rastreamento do Envio` (`Envio` — `OrderTimelineCard.tsx`)**:
    - Stepper horizontal de 5 marcos (`Pedido Confirmado`, `Em Preparação`, `Enviado`, `Em Transporte`, `Entregue`) + prazo estimado em dias úteis (`TarifaFrete.prazoDias`).
  - **Grid 2 Colunas (`grid-cols-1 lg:grid-cols-12 gap-space-lg`)**:
    - **Coluna Esquerda (`lg:col-span-8`)**:
      1. **Card `Itens do Pedido (N)`**: lista de `ItemPedido` com miniatura `aspect-[2.5/3.5]`, nome, badges de raridade e condição, coleção, `Qtd: N`, preço unitário congelado e rodapé `Total de produtos: N unidades` / `Subtotal dos Itens`.
      2. **Card `Histórico do Pedido` (`EventoPedido`)**: timeline vertical cronológica com eventos de criação, aprovações, recusas/invalidações de tentativa (`RN007`, `RN010`), conciliações registradas (`ConciliacaoPagamento` — `RN010`), expiração/cancelamento (`RN008`), postagem e entrega.
    - **Coluna Direita (`lg:col-span-4`)**:
      1. **Card `Informações de Entrega`**: snapshot imutável do destinatário e endereço salvo no pedido (`RN005`: nome, logradouro, número, complemento, bairro, cidade - UF, CEP), modalidade (`PAC` / `SEDEX`) e campo **`Código de Rastreamento`** (`Envio.codigo_rastreio`, ex.: `BR123456789` com botão copiar, ou `"Aguardando postagem"`).
      2. **Card `Resumo do Pagamento`**: `Subtotal dos Produtos`, `Frete`, `Desconto PIX (5%)` (quando `PIX`), **`Total Pago / Autorizado`** (`font-display-lg text-deep-navy tabular-nums`), método (`PIX` ou `CARTAO`) e status da tentativa (`APROVADA`, etc.).
      3. **Exclusão Explícita de Escopo (`.docx`)**: o card **`Garantia Escrow`** e a linha **`Taxa de Custódia Escrow`** presentes na imagem de referência são **excluídos** em `R2`.
- **Estados e Segurança (`RN009`)**:
  - Tentativa de acessar `/loja/pedidos/:pedidoId` pertencente a outro usuário é rejeitada pelo backend (`403 Forbidden`) e exibe tela tratada de acesso não autorizado com retorno para `/loja/pedidos`.

---

## 6.7 Protótipos de Alta Fidelidade — `loja / F002`: Recomendação de Cartas (`R3` — Ricardo Freitas)

> [!NOTE]
> Especificação detalhada alinhada à especificação oficial [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) (**`RF001`–`RF007`** e **`RN001`–`RN007`**) e a [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx), aos **10 cenários BDD** de [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature), ao projeto Stitch **`Nautical Blue & White Marketplace`** (`https://stitch.google.com/projects/18247718655827442438`), à tela oficial **`Protótipo 10 — Aba de recomendações`** (`image10.png`), aos tokens de [tokens.css](../../frontend/src/styles/tokens.css) (**zero Bootstrap/Angular**), ao padrão GoF exclusivo **`Observer`** (`RecomendacaoPerfilObserver` conectado ao `PedidoEventoObserver` em `LojaInfraConfiguracao`) e ao contrato oficial **`https://optcgapi.com`**. O ID **`R-P10`** não colide com `P01`–`P20` (Lucas), `R-P15`–`R-P16` (Ricardo `R1`) nem `R-P01`–`R-P09` (Ricardo `R2`).
> **Exclusões Explícitas de Escopo (`.docx`)**: A aba **`Compatíveis com seu Deck`**, a aba/sinalização de **`Wishlist` (`Tenho Interesse` e ícone de coração nos cards, exclusivos de `R4`)** e **itens selados sem vínculo `Carta`** (*Booster Boxes* e *Decks* como `OP01-BOX` visíveis no mockup conceitual) são **explicitamente omitidos** em `R3`.

### 6.7.1 Inventário de Componentes, Store, Rotas e Autorizações (`frontend/src/`)
- **Store Zustand (`frontend/src/stores/recommendationsUiStore.ts` — `useRecommendationsUiStore`)** *(somente estado efêmero de UI, sem duplicar dados do servidor)*:
  - `abaAtiva: 'PARA_VOCE' | 'POPULARES'`, `modalPreferenciasAberto: boolean`, `cartaMotivoAbertaId: string | null`, `colecaoFiltro: string`, `corFiltro: string`, `tipoFiltro: string`, `raridadeFiltro: string`, `faixaPrecoFiltro: string`, `ordenacao: 'RELEVANCIA' | 'MENOR_PRECO' | 'MAIOR_PRECO' | 'NOME_AZ'`, ações de filtro/abertura e `resetarEstadoUi()`.
- **Feature (`frontend/src/features/store/recommendations/`)**:
  - `types/recommendations.types.ts` (contratos alinhados ao BFF e aos metadados `optcgapi.com`: `cartaId`, `colecaoId`, `nome`, `cor`, `raridade`, `tipoCarta`, `card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `sub_types`, `counter_amount`, `attribute`, `market_price`, `inventory_price`, `card_image_id`, `card_image`, `produtoId`, `condicao`, `precoAtual`, `quantidadeDisponivel`, `pontuacao`, `pontuacaoHistorico`, `pontuacaoPreferencias`, `jaComprada`, `fonte` [`COMBINADO` | `HISTORICO` | `PREFERENCIAS` | `POPULARES`], `motivo`, `criteriosAtendidos`, `insights` [`colecaoFavorita`, `categoriaMaisComprada`, `faixaPrecoPreferida`], `preferencias`, `recomendacoes`, `opcoesFiltro`).
  - `api/recommendationsApi.ts` e `api/recommendationsQueries.ts` (`queryOptions`, loader `carregarRecomendacoes` para `routes/index.tsx`, `useSuspenseQuery` / `useQuery` + `useMutation` invalidando `['loja', 'recomendacoes']`, `['loja', 'recomendacoes', 'populares']`, `['loja', 'preferencias']` e, ao acionar `+ Adicionar`, invalidando `['loja', 'carrinho']` e `['loja', 'recomendacoes']`).
  - `pages/RecommendationsPage.tsx`, `components/RecommendationInsightsRow.tsx`, `components/RecommendationFilterBar.tsx`, `components/RecommendationCard.tsx`, `components/RecommendationReasonPopover.tsx`, `components/PreferencesModal.tsx` (**`R-P10`** — `/loja/recomendacoes`).
- **Rotas, Navegação e `AutenticacaoRecurso`**:
  - `frontend/src/routes/index.tsx`: adiciona rota protegida lazy `/loja/recomendacoes` (`carregarRecomendacoes`, `exigirAutenticacao`), mantendo intactas as rotas de Lucas, `R1` e `R2`.
  - `frontend/src/components/layout/HeaderNavbar.tsx`: adiciona item de navegação **`Recomendações`** (`/loja/recomendacoes`) na barra superior e no drawer mobile (`lg:hidden`), atualizando `emLojaRecomendacoes = pathname.startsWith('/loja/recomendacoes')` e `emLojaCatalogo = pathname.startsWith('/loja') && !emLojaPedidos && !emLojaRecomendacoes` para destacar `Loja` e `Recomendações` independentemente, mantendo intacto o botão placeholder `Wishlist` (`R4`) e preservando a guarda `autenticado && Boolean(autorizacoesDe('carrinho')?.buscar)` em `consultaCarrinho()`.
  - `frontend/src/features/store/checkout/pages/StoreCatalogPage.tsx`: adiciona link/atalho `Ver Minhas Recomendações` (`/loja/recomendacoes`) no cabeçalho do catálogo.
  - `AutenticacaoRecurso` (`GET /backend/autenticacao`) e `frontend/src/features/auth/api/authApi.ts`: expõem objetos planos no nível raiz do JSON — `preferenciasUsuario` (`incluir`, `buscar`, `alterar`, `excluir`) e `recomendacao` (`buscar`).

### Protótipo 10 (Ricardo) — Aba de Recomendações (`R-P10`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 10 — Aba de recomendações*, `image10.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componentes**: `/loja/recomendacoes` (`RecommendationsPage.tsx` + `PreferencesModal.tsx` + `RecommendationReasonPopover.tsx`).
- **Operações BFF (`RF001`, `RF003`–`RF007`)**:
  - `GET /backend/loja/recomendacoes` — retorna recomendações personalizadas `Para Você` (`RecomendacoesPaginaRecurso` / `ResultadoRecomendacao` com `fonte`, `pesoHistorico`, `pesoPreferencias`, `insights`, `preferencias`, `opcoesFiltro` e `recomendacoes` únicas por `Carta` ativas com `disponivel > 0`), ou fallback manual de `CartaPopular` quando `H` e `P` estiverem ausentes (`RN006`).
  - `GET /backend/loja/recomendacoes/populares` — retorna a lista manual `CartaPopular` ativa e com `disponivel > 0`, ordenada por `posicao` ascendente (`RN005`, `RN006`).
  - `GET /backend/loja/recomendacoes/preferencias` — consulta as preferências personalizadas (`PreferenciasUsuario`) do usuário autenticado (`RN002`).
  - `PUT /backend/loja/recomendacoes/preferencias` e `POST /backend/loja/recomendacoes/preferencias` — cadastra ou altera `PreferenciasUsuario` (`colecoes`, `cores`, `tipos`, `raridades`, `precoMinimo`, `precoMaximo`) validando `0 <= minimo <= maximo` (`422` se inválido — `RN002`).
  - `DELETE /backend/loja/recomendacoes/preferencias` e `POST /backend/loja/recomendacoes/preferencias/excluir` — remove todas as preferências personalizadas do usuário (`RN002`).
  - `POST /backend/loja/carrinho/itens/incluir` — adiciona a variante recomendada ao carrinho com revalidação ao vivo de estoque (`RN005`, retornando `422` se esgotada).
- **Layout Pixel-a-Pixel e Tokens Stitch (`tokens.css`)**:
  - **Cabeçalho**:
    - Eyebrow `✦ ALGORITMO PREDITIVO • HUB COLLECTOR` (`font-label-sm uppercase text-ocean-blue`);
    - `h1` **`Minhas Recomendações`** (`font-headline-xl text-deep-navy`);
    - Subtítulo `"Descubra cartas selecionadas com base no seu histórico de compras e nas suas preferências."` (`text-text-muted`);
    - Botão primário à direita **`Personalizar Recomendações`** (`bg-deep-navy hover:bg-ocean-blue text-pure-white rounded-xl`, ícone `tune`), que abre `PreferencesModal.tsx`.
  - **3 Cards de Insight (`RecommendationInsightsRow.tsx` — `grid-cols-1 md:grid-cols-3 gap-space-md`)**:
    - Container `bg-pure-white rounded-2xl border border-ice-border p-space-md shadow-level-1`:
      1. **`COLEÇÃO FAVORITA`**: pílula `• Relevância` (`bg-sky-tint text-ocean-blue font-label-sm`), nome da coleção predominante (ou `"Nenhuma definida"`) e subtexto de aquisições pagas vinculadas (`font-tabular-stat`);
      2. **`CATEGORIA MAIS COMPRADA`**: pílula `Padrão de Consumo` (`bg-surface-container-low text-secondary font-label-sm`), tipo/raridade predominante (ou `"Aguardando compras pagas"`) e taxa de correspondência (`font-tabular-stat`);
      3. **`FAIXA DE PREÇO PREFERIDA`**: pílula `Média de mercado` (`bg-surface-container-low text-secondary font-label-sm`), intervalo em `R$` (`R$ min – R$ max` ou `"Livre"`) e ticket médio calculado sobre pedidos `PAGO` (`font-tabular-stat`).
  - **Abas (`Para Você (N)` e `Populares (M)`)**:
    - Aba ativa em `bg-deep-navy text-pure-white rounded-xl`; aba inativa em `bg-pure-white border border-ice-border text-text-muted rounded-xl`.
    - **Exclusão Explícita**: Abas `Compatíveis com seu Deck` e `Tenho Interesse` presentes no mockup `image10.png` **não** são renderizadas.
    - **Banner de Fallback (`RN006`)**: Quando `fonte === 'POPULARES'` na aba `Para Você` (ausência simultânea de histórico pago `H` e preferências explícitas `P`), exibe banner informativo (`bg-status-positive-bg text-status-positive-text border border-sky-tint rounded-xl`): *"Você ainda não possui histórico de compras pagas nem preferências cadastradas. Exibindo cartas populares disponíveis — personalize suas preferências para recomendações sob medida."* + atalho `Personalizar Recomendações`.
  - **Barra de Filtros & Ordenação (`RecommendationFilterBar.tsx`)**:
    - Seletores efêmeros de UI (`COLEÇÃO`, `COR`, `TIPO`, `RARIDADE`, `FAIXA DE PREÇO`), ordenação `ORDENAR POR` (`Maior Afinidade` [padrão], `Menor Preço`, `Maior Preço`, `Nome A-Z`) e botão `Limpar filtros` (filtram a visualização atual sem mutar `PreferenciasUsuario`).
  - **Grid 4 Colunas de Cartas (`RecommendationCard.tsx` — `grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-space-md`)**:
    - Card `bg-pure-white rounded-2xl border border-ice-border shadow-level-1 hover:shadow-level-2 overflow-hidden`:
      - **Faixa Superior de Motivo**: `bg-surface-container-low border-b border-ice-border px-3 py-2 flex items-center justify-between gap-2` exibindo o motivo principal (`Combina com suas preferências`, `Baseado no histórico pago`, `Popular na loja`), badge opcional **`Já adquirida (-0,10)`** (`bg-status-warning-bg text-status-warning-text font-label-sm`) quando `jaComprada === true` (`RN004`), e botão **`Por quê?`** (`text-ocean-blue font-label-sm`).
      - **Painel / Popover `Por quê?` (`RecommendationReasonPopover.tsx`)**: Detalha a fonte aplicada (`40% Histórico + 60% Preferências` / `100% Histórico` / `100% Preferências` / `Lista Manual de Populares`), subescores `H` e `P`, pesos por atributo (`Coleção 30%`, `Cor 25%`, `Tipo 15%`, `Raridade 15%`, `Preço 15%`), nota explícita de que atributos não informados em `P` são excluídos da normalização e multicoloridas não ultrapassam o teto de `25%` (`RN003`), eventual dedução fixa `-0,10` com piso `0,00` (`RN004`) e **Pontuação Final** (`font-tabular-stat text-deep-navy`).
      - **Área da Carta (`aspect-[2.5/3.5]`)**: Imagem `card_image` (`optcgapi.com`) com `CardFallbackIllustration`, badge top-left de raridade/tipo (`bg-deep-navy text-pure-white font-label-sm`). **Sem** ícone de coração (`Wishlist` `R4` excluído) e **sem** itens selados sem `Carta`. Clique na imagem ou título navega para `/loja/produtos/:produtoId` (`R-P02`).
      - **Corpo & Rodapé**: `card_set_id` + pílula de condição da variante selecionada (`Near Mint`, `bg-sky-tint text-ocean-blue font-label-sm`), título `h3` (`font-headline-sm text-deep-navy`), linha `set_name • card_color` (`text-text-muted`), disponibilidade (`N disponível(is)` em `text-status-positive-text`), preço (`font-tabular-price text-deep-navy`) e botão primário **`+ Adicionar`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white rounded-lg`, acionando `POST /backend/loja/carrinho/itens/incluir`).
  - **Modal `Personalizar Recomendações` (`PreferencesModal.tsx` — `RF001`, `RN002`)**:
    - Overlay `bg-deep-navy/55 backdrop-blur-sm` + container `bg-pure-white rounded-2xl shadow-level-4`.
    - Seleção múltipla (chips/checkboxes com semântica `OU` na correspondência) para `Coleções`, `Cores`, `Tipos de Carta` e `Raridades`, além dos campos numéricos `Preço Mínimo (R$)` e `Preço Máximo (R$)` (`FaixaPreco` opcional em `BigDecimal`).
    - Rodapé: `Remover Tudo` (`DELETE /backend/loja/recomendacoes/preferencias` / `POST .../preferencias/excluir`), `Cancelar` (ghost) e **`Salvar Preferências`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, `PUT /backend/loja/recomendacoes/preferencias`).
- **Estados Obrigatórios, Validações e Erros (`RN002`, `RN005`, `RN006`)**:
  - **Carregamento**: Skeleton em `bg-surface-container-low animate-pulse` (3 insight cards + 4 cards em grade) durante `GET /backend/loja/recomendacoes` e `GET /backend/loja/recomendacoes/populares`.
  - **Estado Vazio — Sem Histórico e Sem Preferências (`RN006`)**: Exibe automaticamente na aba `Para Você` a lista manual `CartaPopular` ativa e disponível ordenada por `posicao` (omitindo itens indisponíveis); se também não houver nenhuma carta popular disponível, exibe card pontilhado (`border-2 border-dashed border-steel-border bg-surface-container-low rounded-2xl`) com convite e CTA `Personalizar Recomendações`.
  - **Estado Vazio — Filtros da Barra sem Correspondência**: Mensagem `"Nenhuma recomendação encontrada para os filtros selecionados."` com botão `Limpar filtros`.
  - **Validação de Formulário (`FaixaPreco` — `RN002`)**: Validação inline (`text-error`) e feedback `422` no `#tcg-toast` (`bg-error-container text-on-error-container`) quando `minimo < 0`, `maximo < 0` ou `minimo > maximo` (ex.: `"O preço mínimo não pode ser negativo."` e `"O preço mínimo não pode ser maior que o preço máximo."`).
  - **Erro de Estoque Esgotado na Revalidação (`RN005`)**: Ao clicar `+ Adicionar` em uma carta cujo estoque foi consumido por outro cliente entre o carregamento da página e o clique, `POST /backend/loja/carrinho/itens/incluir` retorna `422 Unprocessable Content`, publicado no `#tcg-toast` (`bg-error-container text-on-error-container`), e invalida `['loja', 'recomendacoes']` e `['loja', 'recomendacoes', 'populares']` para remover a carta indisponível da listagem.

---

## 6.8 Protótipos de Alta Fidelidade — `loja / F003`: Wishlist (`R4` — Ricardo Freitas)

> [!NOTE]
> Especificação detalhada alinhada às **11 Regras de Negócio (`RN001`–`RN011`)**, à integração **`R1 RN007`** (`AvisoPosseColecao`), aos **11 cenários BDD** de [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature), ao projeto Stitch **`Nautical Blue & White Marketplace`** (`https://stitch.google.com/projects/18247718655827442438`), às **4 telas oficiais** (**`Protótipo 11`**–**`Protótipo 14`** / `image11.png`–`image14.png` de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx)), aos tokens de [tokens.css](../../frontend/src/styles/tokens.css) (**zero Bootstrap/Angular**), ao padrão GoF exclusivo **`Observer`** (`WishlistAlertaObserver` conectado a `PedidoEventoObserver` e aos eventos de alteração de preço/disponibilidade em `LojaInfraConfiguracao`) e ao contrato oficial **`https://optcgapi.com`**. Os IDs **`R-P11`–`R-P14`** não colidem com `P01`–`P20` (Lucas), `R-P15`–`R-P16` (Ricardo `R1`), `R-P01`–`R-P09` (Ricardo `R2`) nem `R-P10` (Ricardo `R3`).
> **Exclusões Explícitas de Escopo (`TCGHub_Funcionalidades_Ricardo.docx`):** Menções conceituais a **Custódia Escrow** (*"proteção escrow TCGHub"*, *"garantia Escrow"*) e **Boleto Bancário** presentes no texto ilustrativo das imagens `image11.png`, `image13.png` e `image14.png` são **explicitamente excluídas** de `R4`; toda compra de presente utiliza o fluxo nativo de pedidos do TCGHub (`PIX` 5% no subtotal / `CARTAO` + roteamento seguro via token sem expor o endereço completo do destinatário). O atalho *"Painel do Administrador"* ilustrado no rodapé conceitual também não integra o escopo de `R4`.

### 6.8.1 Inventário de Componentes, Store, Rotas e Integrações (`frontend/src/`)
- **Store Zustand (`frontend/src/stores/wishlistUiStore.ts` — `useWishlistUiStore`)** *(somente estado efêmero de UI, sem duplicar dados do servidor)*:
  - `filtroDisponibilidade: 'TODOS' | 'EM_ESTOQUE' | 'ESGOTADOS' | 'COM_ALERTA'`, `ordenacao: 'RECENTES' | 'MENOR_PRECO' | 'MAIOR_PRECO' | 'NOME_AZ'`, `modalAdicionarAberto: boolean`, `itemEmEdicaoId: string | null`, `cartaPreSelecionadaId: string | null`, `gavetaAlertasAberta: boolean`, `modalPresenteItemId: string | null`, `filtroPublica: 'TODOS' | 'DISPONIVEIS' | 'ESGOTADOS'`, `bannerFeedback: BannerFeedbackWishlist | null`, ações de controle e `resetarEstadoUi()`.
- **Feature (`frontend/src/features/store/wishlist/`)**:
  - `types/wishlist.types.ts`: contratos alinhados ao BFF e aos metadados **`optcgapi.com`** (`card_name`, `card_set_id`, `rarity`, `card_type`, `card_color`, `card_cost`, `card_power`, `sub_types`, `card_image`), além de `condicaoDesejada`, `quantidadeDesejada`, `quantidadeReservada`, `quantidadeAdquirida`, `quantidadeRestante`, `precoAlvo`, `alertaPrecoAtivo`, `alertaEstoqueAtivo`, `precoCondicaoAtendida`, `estoqueCondicaoAtendida`, `disponivelParaCompra`, `menorPrecoCompativel`, `variantesCompativeis`, `notificacoes` (`NotificacaoWishlist`), `avisoPosse` (`R1 RN007`) e `WishlistPublicaDto` (sem campos de endereço completo).
  - `api/wishlistApi.ts` e `api/wishlistQueries.ts`: `queryOptions`, loaders `carregarMinhaWishlist` e `carregarWishlistPublica`, `useSuspenseQuery` / `useQuery` + `useMutation` invalidando `['loja', 'wishlist']`, `['loja', 'wishlist', 'alertas']`, `['comunidade', 'perfil-comunitario']` e, em compras de presente, `['loja', 'pedidos']` e `['loja', 'catalogo']`.
  - `pages/MyWishlistPage.tsx` (**`R-P11`** e **`R-P13`** — `/loja/wishlist`).
  - `components/WishlistSharingBar.tsx` (controle `Privada`/`Pública`, link copiável e rotação de token — `RN003`).
  - `components/WishlistCardItem.tsx` (card de item desejado com badges `optcgapi.com`, estoque compatível, preço alvo, alertas e contadores de presente).
  - `components/AddWishlistCardModal.tsx` (**`R-P12`** — inclusão/edição + busca de cartas + banner não bloqueante `R1 RN007`).
  - `components/WishlistAlertsDrawer.tsx` (**`R-P13`** — histórico de `NotificacaoWishlist` `PRECO`/`ESTOQUE`, marcar como lida e histerese `RN011`).
  - `pages/SharedWishlistPage.tsx` (**`R-P14`** — `/loja/wishlist/publica/:token`).
  - `components/GiftCheckoutModal.tsx` (**`R-P14`** — checkout de presente `TipoPedido.PRESENTE` via `PresenteServico`, simulador `PAC`/`SEDEX`, `PIX`/`CARTAO`, validação de endereço do destinatário `RN008`, limite `RN009` e sigilo integral de endereço `RN007`).
- **Rotas, Navegação e Integrações Reais (Evolução MVP)**:
  - `frontend/src/routes/index.tsx`:
    - Adiciona rota protegida **`/loja/wishlist`** (`exigirAutenticacao`, `carregarMinhaWishlist` -> `MyWishlistPage.tsx`);
    - Adiciona rota pública de leitura **`/loja/wishlist/publica/:token`** (`carregarWishlistPublica` -> `SharedWishlistPage.tsx`, permitindo leitura por visitante com token válido sem exigir login prévio; iniciar compra de presente redireciona/exige autenticação `visitante` conforme `RN007` e `wishlist.feature`).
  - `frontend/src/components/layout/HeaderNavbar.tsx`: cobre explicitamente **ambas** as superfícies de navegação — (1) na barra principal desktop (`linhas 141–147`), substitui o botão provisório `Wishlist` (`publicar('info', 'Wishlist disponível em breve.')`) por `<Link to="/loja/wishlist">` com estado ativo `emLojaWishlist` e badge opcional de alertas não lidos; e (2) no drawer mobile `lg:hidden` (`linhas 268–373`), **adiciona** a entrada `<Link to="/loja/wishlist">` (ícone `bookmark`, fechando o drawer ao navegar), pois o drawer mobile ainda não possui o item `Wishlist`.
  - `frontend/src/features/community/profile/components/ProfileWishlistPreview.tsx` (`ProfilePage.tsx`): substitui o card estático `tcghub.com/w/${perfil.usuario}` mantendo intacto `PerfilVisualizacaoRecurso` (sem alterações no pacote de Lucas) e respeitando estritamente a `RN003` (*"wishlist não pode ser consultada por terceiros sem um token público válido"*):
    - **No próprio perfil** (`usuarioAutenticado?.usuario === perfil.usuario`): consulta `GET /backend/loja/wishlist` para exibir o status real de compartilhamento (`Pública` / `Privada`), o link `/loja/wishlist/publica/${tokenPublico}` quando compartilhada, o botão copiar link e o atalho direto para `/loja/wishlist`;
    - **Na visão de visitante** (`/comunidade/perfil/:id`): **não** expõe nem consulta automaticamente `tokenPublico` por nome de usuário; exibe um aviso claro de privacidade informando que wishlists compartilhadas são acessadas exclusivamente através do link com token público `/loja/wishlist/publica/:token` compartilhado diretamente pelo colecionador.
  - `frontend/src/features/store/checkout/pages/ProductDetailPage.tsx`, `frontend/src/features/community/profile/components/FavoriteCardsSection.tsx` (`linhas 244–252`) e (opcionalmente) `frontend/src/features/store/checkout/pages/StoreCatalogPage.tsx`: integra o atalho real **`Adicionar à Wishlist`** (`R-P12` pré-selecionando a carta/condição atual e consultando `R1 RN007`), removendo a restrição provisória `"sem Wishlist R4"` em `ProductDetailPage.tsx` e substituindo em `FavoriteCardsSection.tsx` (`linhas 244–252`) o botão stub/toast de bookmark (`aria-label="Salvar ... na Wishlist"`, toast `"Carta salva na sua Wishlist!"`) pela integração real com `R4`.
  - `frontend/src/features/store/checkout/pages/OrderTrackingPage.tsx` (`R-P09`), `MyOrdersPage.tsx` (`R-P08`) e **`frontend/src/features/store/checkout/pages/CheckoutPage.tsx` (`linhas 266–283`)**: quando `pedido.tipo === 'PRESENTE'` (inclusive na retentativa de pagamento de pedido `PENDENTE` via `/loja/checkout?pedidoId=...` acionada por `Concluir Pagamento` no Cenário 11) e o usuário autenticado é o comprador (`comprador != destinatario`), `CheckoutPage.tsx` (`linhas 266–283`) e `OrderTrackingPage.tsx` **DEVEM** exibir apenas o card/indicação de privacidade mascarada **`Entrega direcionada ao destinatário via token (endereço completo oculto por privacidade — RN007)`**, em vez dos campos crus de `pedidoAtivo.enderecoEntrega` (`logradouro`, `numero`, `complemento`, `bairro`, `cidade`, `uf`, `cep`).
  - `AutenticacaoRecurso` (`GET /backend/autenticacao`) e `frontend/src/features/auth/api/authApi.ts`: expõem objeto plano `wishlist` (`incluir`, `buscar`, `alterar`, `excluir`) no nível raiz do JSON.

### Protótipo 11 (Ricardo) — Minha Wishlist (`R-P11`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 11 — Minha wishlist*, `image11.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/wishlist` (`MyWishlistPage.tsx`, `WishlistSharingBar.tsx`, `WishlistCardItem.tsx`).
- **Operações BFF**: `GET /backend/loja/wishlist`, `POST /backend/loja/wishlist/itens/{itemId}/alterar`, `POST /backend/loja/wishlist/itens/{itemId}/excluir`, `POST /backend/loja/wishlist/compartilhamento/habilitar`, `POST /backend/loja/wishlist/compartilhamento/desabilitar`, `POST /backend/loja/wishlist/compartilhamento/rotacionar`, `POST /backend/loja/carrinho/itens/incluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`tokens.css` + `optcgapi.com`)**:
  - **Cabeçalho da Página**:
    - Esquerda: ícone `bookmark` (`text-ocean-blue`) + `h1` **`Minha Wishlist`** (`font-headline-xl text-deep-navy`) + subtítulo tabular **`N itens monitorados em tempo real • M alertas de preço configurados`** (`font-tabular-stat text-text-muted`).
    - Direita (`WishlistSharingBar.tsx` — `RN003`):
      - Quando `publica === false` (**padrão inicial**): pílula `Privada (somente você)` (`bg-surface-container-low text-text-muted`), toggle `role="switch"` (`aria-checked="false"`, rótulo `Privada`) que habilita o compartilhamento gerando token único imprevisível;
      - Quando `publica === true`: caixa com link público **`/loja/wishlist/publica/<tokenPublico>`** (`bg-surface-container-low rounded-lg font-mono text-xs text-deep-navy`), botão **`Copiar Link`**, botão secundário **`Rotacionar Token`** (gera novo token invalidando imediatamente o anterior), toggle **`Pública`** (`aria-checked="true"`, `bg-ocean-blue text-pure-white`, desabilitar revoga o token) e atalho para **Alertas (`N`)** (`gavetaAlertasAberta`);
      - CTA primário à direita: **`+ Adicionar Carta à Wishlist`** (`bg-deep-navy hover:bg-ocean-blue text-pure-white rounded-xl`, abre `R-P12`).
  - **Barra de Filtros e Ordenação**:
    - Pílulas: `Todos (N)` (ativo em `bg-deep-navy text-pure-white`), `Em Estoque (X)`, `Esgotados (Y)` e `Com Alerta Ativo` (inativos em `bg-pure-white border border-ice-border text-text-muted`).
    - Seletor à direita: `Ordenar:` (`Menor Preço`, `Maior Preço`, `Recentes`, `Nome A-Z`).
  - **Grid 3 Colunas de Itens (`grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-space-md` — `WishlistCardItem.tsx`)**:
    - Card `bg-pure-white rounded-2xl border border-ice-border p-space-md shadow-level-1 hover:shadow-level-2`:
      - Topo: miniatura `aspect-[2.5/3.5]` (`card_image` `optcgapi.com` com fallback SVG náutico) + badge de raridade top-left (`SEC`, `SR`, `L` em `bg-deep-navy text-pure-white font-label-sm`);
      - Cabeçalho do card: `card_name` (`font-headline-sm text-deep-navy`), linha `<card_set_id> • <condicaoDesejada>` (`text-text-muted`), e ações top-right `Editar` (abre `R-P12` preenchido) e ícone `delete` (`Remover`, `hover:text-error`, `POST .../excluir`);
      - **Progresso de Quantidade e Presentes (`RN001`, `RN009`)**: chips compactos `Desejado: Q`, `Restante: R`, `Adquirido/Reservado: A` (`font-tabular-stat`);
      - **Disponibilidade e Preço Compatível (`RN004`)**:
        - Quando há variante ativa compatível com `condicaoDesejada` e `disponivel > 0`: indicador `● Em Estoque (N variantes/lojas)` (`text-status-positive-text`) + menor preço compatível em `font-tabular-price text-deep-navy` (`R$ 180,00`);
        - Quando **não** há variante compatível com `disponivel > 0` (mesmo que haja estoque em outra condição, ex.: `Played` quando o item deseja `Near Mint` — `RN004`): indicador `● Esgotado / Indisponível para Compra` (`text-error`), preço de referência informativo (`Preços a partir de` / `Ref.`) e item mantido visível na lista;
      - **Faixa de Monitoramento (`RN005`, `RN006`)**:
        - Com alerta de preço ativo: `Alerta: Ativo (Meta: R$ XX,XX)` (`bg-surface-container-low text-ocean-blue`) + link `Editar`;
        - Com alerta desativado: `Alerta de Preço Desativado` + link `Ativar`;
        - Item esgotado: botão/toggle `Avise-me quando chegar` (`alertaEstoqueAtivo`) em `bg-surface-container-low text-deep-navy`;
      - **CTA Inferior**: `Adicionar ao Carrinho` (`bg-ocean-blue hover:bg-deep-navy text-pure-white rounded-lg`) quando disponível, ou botão desabilitado **`Indisponível para Compra`** (`bg-surface-container text-outline cursor-not-allowed`) quando sem variante compatível em estoque (`RN004`).
  - **Faixa Inferior `Diretriz Operacional da Wishlist`** *(adaptada sem Escrow e sem Boleto)*:
    - Card `bg-surface-container-low border border-ice-border rounded-xl p-space-md` com ícone `verified_user`: *"Sua wishlist é privada por padrão. Ao ativar o link público, amigos podem comprar presentes pelo checkout seguro do TCGHub sem jamais visualizar seu endereço completo. Alertas de preço e reposição disparam automaticamente nas transições de mercado."*
- **Estados Obrigatórios**:
  - **Principal**: Grid com itens, contadores, estado de compartilhamento e preços em tempo real.
  - **Vazio (`0` itens)**: Card pontilhado náutico (`border-2 border-dashed border-steel-border bg-surface-container-low/60 rounded-2xl`) com ícone `bookmark_add`, título `"Sua wishlist ainda está vazia"`, descrição `"Adicione cartas para acompanhar cotações, receber alertas de preço/reposição e compartilhar com amigos."` e CTA **`+ Adicionar Carta à Wishlist`**.
  - **Carregamento**: Skeleton em `bg-surface-container-low animate-pulse` (cabeçalho + 6 cards em grid 3 colunas).
  - **Privacidade & Segurança (`RN003`)**: Wishlist privada por padrão (`publica = false`, `tokenPublico = null`); ao desabilitar compartilhamento ou rotacionar token, o token anterior é revogado imediatamente; notificações de confirmação e erro exibidas no `#tcg-toast`.
  - **Erro**: Falha de API/validação exibida no `#tcg-toast` (`bg-error-container text-on-error-container`) preservando o estado anterior.

### Protótipo 12 (Ricardo) — Adicionar Carta à Wishlist (`R-P12`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 12 — Adicionar carta à wishlist*, `image12.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: Modal `AddWishlistCardModal.tsx` aberto sobre `/loja/wishlist` (ou via atalho `Adicionar à Wishlist` em `ProductDetailPage.tsx`, `FavoriteCardsSection.tsx` e, opcionalmente, `StoreCatalogPage.tsx`), suportando **inclusão** e **edição** (`RN001`).
- **Operações BFF**: `GET /backend/loja/catalogo/produtos?termo=&colecao=`, `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}` (`R1 RN007`), `POST /backend/loja/wishlist/itens/incluir`, `POST /backend/loja/wishlist/itens/{itemId}/alterar`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`React Hook Form` + `optcgapi.com`)**:
  - **Overlay & Container**: Backdrop `bg-deep-navy/55 backdrop-blur-sm` + modal `bg-pure-white rounded-2xl shadow-level-4 max-w-3xl` com botão fechar (`×`).
  - **Cabeçalho**: Ícone `bookmark_add` (`bg-sky-tint text-ocean-blue rounded-xl`), título `Adicionar Carta à Wishlist` (`Editar Item da Wishlist` no modo edição) e subtítulo `"Busque pelo nome da carta ou código oficial (ex: OP01-001) para monitorar e receber alertas"`.
  - **Busca e Filtros por Coleção**:
    - Input de busca por nome ou `card_set_id` + chips de coleção (`Todas`, `OP-01`, `OP-02`, `OP-03`, ...; ativo em `bg-deep-navy text-pure-white`) + contador `N resultados encontrados`.
  - **Grade 2×2 de Seleção de Carta (`SELECIONE UMA CARTA DOS RESULTADOS`)**:
    - Cards selecionáveis exibindo `card_image` (`aspect-[2.5/3.5]` + fallback SVG náutico), badge de raridade (`L`, `SR`, `SEC`), `card_name`, `<card_set_id> • <card_type> / <card_color>`, `market_price` / menor preço atual em `font-tabular-price` e radio/check (`ring-2 ring-ocean-blue bg-status-positive-bg/30` quando selecionado).
  - **Banner Informativo Não Bloqueante de Posse na Coleção (`R1 RN007`)**:
    - Ao selecionar uma carta, consulta `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`; quando `totalExemplares > 0`, exibe banner informativo em `bg-status-positive-bg text-status-positive-text border border-sky-tint rounded-xl p-3`: **`"Você já possui X exemplar(es) desta carta na sua coleção pessoal."`** (somando todos os idiomas e condições, **sem bloquear** a inclusão na wishlist). Quando `totalExemplares === 0`, o banner não é exibido.
  - **Painel `Parâmetros de Monitoramento: <card_name> (<card_set_id>)` + badge `Cotação R$ ...`**:
    - **Estado de Conservação Desejado (`condicaoDesejada`)**: pílulas selecionáveis (`Near Mint`, `Mint`, `Slightly Played`, `Moderately Played`, `Played` — ativo em `bg-deep-navy text-pure-white`).
    - **Quantidade Desejada (`quantidadeDesejada` — `RN001`)**: campo inteiro / stepper (`>= 1`).
    - **Preço Alvo / Meta (`precoAlvo`, opcional em `R$`)**: input numérico (`BigDecimal`) com dica `Preço atual: R$ XX,XX`.
    - **Checkboxes de Alerta**:
      - `Ativar alerta no app quando atingir o preço-alvo` (`alertaPrecoAtivo`);
      - `Notificar reposição de estoque` (`alertaEstoqueAtivo`).
  - **Rodapé**: Nota `"Acompanhamento integrado com cotações e disponibilidade em tempo real."`, botão `Cancelar` (ghost) e CTA primário **`Adicionar à Wishlist`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white`, ou `Salvar Alterações` no modo edição).
- **Estados Obrigatórios e Validações (`RN001`, `RN002`, `R1 RN007`)**:
  - **Carregamento**: Skeleton nos cards de busca e no badge `R1 RN007`.
  - **Busca Vazia**: `"Nenhuma carta encontrada para o termo informado."`
  - **Validação `quantidadeDesejada <= 0` (`RN001`)**: erro inline em `text-error` (`"A quantidade desejada deve ser maior que zero."`) e rejeição `422` no `#tcg-toast`.
  - **Validação de Duplicidade `(carta, condicaoDesejada)` (`RN002`)**: tentativa de cadastrar a mesma carta com a mesma condição já existente exibe erro `422` claro (`"Esta carta já está cadastrada na sua wishlist com a condição selecionada. Escolha outra condição ou edite o item existente."`), permitindo cadastrar normalmente a mesma carta com outra condição (ex.: `Played` além de `Near Mint`).

### Protótipo 13 (Ricardo) — Wishlist Atualizada & Alertas (`R-P13`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 13 — Wishlist atualizada*, `image13.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/wishlist` (`MyWishlistPage.tsx` em estado pós-mutação + `WishlistAlertsDrawer.tsx`).
- **Operações BFF**: `GET /backend/loja/wishlist`, `GET /backend/loja/wishlist/alertas`, `POST /backend/loja/wishlist/alertas/verificar`, `POST /backend/loja/wishlist/alertas/{notificacaoId}/ler`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`RN005`, `RN006`, `RN011`)**:
  - **Banner de Sucesso Pós-Mutação**: Faixa superior dismissível (`bg-status-positive-bg border border-sky-tint rounded-xl p-space-md`) com ícone `check_circle`: ex. **`"Monkey D. Luffy (OP01-003) adicionado com sucesso! Alerta ativo de menor preço configurado para R$ 40,00."`** e botão fechar (`×`).
  - **Destaque Visual no Card Atualizado**: Pílula **`RECÉM-ADICIONADO`** (`bg-cobalt-accent text-pure-white font-label-sm`) e borda destacada (`ring-1 ring-cobalt-accent/40`), além da atualização imediata dos contadores do cabeçalho (`N itens monitorados • M alertas de preço configurados`) e das pílulas de filtro.
  - **Central / Gaveta de Alertas (`WishlistAlertsDrawer.tsx` — `NotificacaoWishlist`)**:
    - Lista notificações persistidas de tipo **`PRECO`** (ex.: *"Menor preço compatível de Sanji (Near Mint) caiu para R$ 48,00 — abaixo da meta de R$ 50,00"*) e **`ESTOQUE`** (ex.: *"Robin (Near Mint) voltou ao estoque em variante compatível"*), exibindo data/hora e estado `Não lida` / `Lida` com botão `Marcar como lida`.
    - **Histerese de Transição (`RN011`)**: Exibe estado de monitoramento por item (`Monitorando` / `Condição Atendida`) refletindo a regra de disparo exclusivo na transição `falso -> verdadeiro` — enquanto a condição permanecer atendida (ex.: segundo lojista reduz preço para `45,00` ou adiciona mais `4` unidades), **não** gera alertas duplicados; só volta a notificar se a condição retornar para `falso` e cruzar novamente para `verdadeiro`.
- **Estados**:
  - **Sem Notificações**: `"Nenhum alerta disparado até o momento. Você será notificado assim que uma meta de preço ou reposição for atingida."`
  - **Carregamento / Erro**: Skeleton na gaveta de alertas; falhas publicadas no `#tcg-toast`.

### Protótipo 14 (Ricardo) — Wishlist Compartilhada & Compra de Presente (`R-P14`)
- **Referência Oficial**: `docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx` (*Protótipo 14 — Wishlist compartilhada*, `image14.png`), Stitch `18247718655827442438` e [tokens.css](../../frontend/src/styles/tokens.css).
- **Rota / Componente**: `/loja/wishlist/publica/:token` (`SharedWishlistPage.tsx` + `GiftCheckoutModal.tsx`), com gestão/cópia do link no card `ProfileWishlistPreview.tsx` do próprio perfil em `/comunidade/perfil` (na visão de visitante em `/comunidade/perfil/:id`, exibe apenas aviso de privacidade `RN003` informando acesso exclusivo via link `/loja/wishlist/publica/:token`, sem expor `tokenPublico` por nome de usuário) e mascaramento na retentativa de pagamento em `CheckoutPage.tsx` (`/loja/checkout?pedidoId=...`) e em `OrderTrackingPage.tsx` (`/loja/pedidos/:pedidoId`).
- **Operações BFF**: `GET /backend/loja/wishlist/publica/{token}`, `POST /backend/loja/wishlist/publica/{token}/presentes/resumo`, `POST /backend/loja/wishlist/publica/{token}/presentes`, `POST /backend/loja/carrinho/itens/incluir`.
- **Layout Pixel-a-Pixel e Tokens Stitch (`tokens.css` + `optcgapi.com`)**:
  - **Cabeçalho Público do Proprietário (`bg-pure-white rounded-2xl border border-ice-border p-space-lg shadow-level-1`)**:
    - Avatar circular com selo de verificação, `@apelido`, badge `Colecionador Verificado` (`bg-sky-tint text-ocean-blue`), chip `Token: <token>`, selo `Wishlist Pública Autenticada` e botão **`Compartilhar`** (`bg-deep-navy text-pure-white`).
    - **Sigilo Absoluto (`RN007`)**: **Zero** campos de endereço físico (nem cidade/CEP/logradouro completo) são renderizados ou retornados pela API pública da wishlist.
  - **Barra de Resumo e Filtros**:
    - Esquerda: `Total de Desejos: N • Prontos para Envio: X • Aguardando Reposição: Y` (`font-tabular-stat`).
    - Direita: pílulas `Todos (N)`, `Disponíveis (X)`, `Esgotados (Y)`.
  - **Grid 3 Colunas de Presentes (`grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-space-lg`)**:
    - Card `bg-pure-white rounded-2xl border border-ice-border overflow-hidden shadow-level-1`:
      - Imagem grande `aspect-[2.5/3.5]` (`card_image` `optcgapi.com` + fallback SVG náutico; imagem atenuada em `opacity-60 grayscale-[35%]` quando indisponível ou esgotada para presente);
      - Badges flutuantes: top-left **`rarity`** (`bg-deep-navy text-pure-white`), top-right **`condicaoDesejada`** (`Near Mint`, `Played`, etc., ou `Esgotado no Catálogo` / `Aguardando Lojistas` em `bg-surface-container text-text-muted`), bottom-left **`card_color • set_name`** (`bg-deep-navy/85 text-pure-white`);
      - Corpo com metadados `optcgapi.com`: `card_name` (`font-headline-sm text-deep-navy`), `card_set_id` (`tabular-stat`), linha **`Custo <card_cost> • Poder <card_power> • <sub_types>`** (`text-text-muted`), e indicador **`Restante para presentear: <quantidadeRestante> de <quantidadeDesejada>`** (`RN009`);
      - Preço: `Menor Cotação TCGHub` + valor em `font-tabular-price text-deep-navy` (ex.: `R$ 180,00`), ou `Preço Médio Registrado` quando indisponível;
      - **CTA Primário (`RN004`, `RN008`, `RN009`)**:
        - Quando disponível (`disponivelParaCompra && quantidadeRestante > 0`): **`Comprar para @<apelido>`** / **`Comprar para este Colecionador`** (`bg-ocean-blue hover:bg-deep-navy text-pure-white rounded-xl`, abre `GiftCheckoutModal.tsx`);
        - Quando sem variante compatível com estoque (`RN004`) ou com `quantidadeRestante === 0` (`RN009`): botão desabilitado **`Indisponível no Momento`** (`bg-surface-container text-outline cursor-not-allowed`, ou `Meta já atendida`).
      - **CTA Secundário**: `Adicionar ao Meu Carrinho` (fluxo normal de compra pessoal, quando houver estoque — `R2`).
  - **Modal / Fluxo de Compra de Presente (`GiftCheckoutModal.tsx` — `RN007`, `RN008`, `RN009`, `RN010`)**:
    - Exige visitante autenticado (`comprador != destinatario`); se anônimo, direciona para `/login` mantendo retorno para `/loja/wishlist/publica/:token`;
    - Seleciona variante compatível ativa, quantidade (`1 .. quantidadeRestante`), modalidade de frete (`PAC` ou `SEDEX` calculada no servidor via `POST /backend/loja/wishlist/publica/{token}/presentes/resumo`, retornando `ResumoCheckoutPresenteRecurso` com `destinoMascarado` sem expor o CEP/endereço do destinatário ao comprador) e método de pagamento (`PIX` com 5% de desconto sobre o subtotal ou `CARTAO` — sem Boleto e sem Escrow);
    - Exibe caixa explícita de sigilo (`RN007`): *"Envio confidencial para @<apelido>: o endereço completo do destinatário permanece protegido e oculto no checkout, nos detalhes do pedido e no rastreamento."*
    - Ao confirmar, cria atomicamente `Pedido(tipo = PRESENTE, comprador, destinatario)` + `ReservaPresente(status = RESERVADA)` + reserva de estoque de `30` minutos (`RN009`, `RN010`) e segue para confirmação/pagamento (`R-P06`/`R-P07`); em retentativa de pagamento de pedido `PENDENTE` via `/loja/checkout?pedidoId=...` (`CheckoutPage.tsx`, linhas `266–283`), mantém o mesmo card mascarado sem exibir `enderecoEntrega` cru;
    - **Ciclo `RN010`**: falha isolada de pagamento dentro dos `30` minutos mantém `ReservaPresente = RESERVADA` e o estoque reservado; cancelamento ou expiração após `30` minutos transiciona `ReservaPresente` para `LIBERADA` (devolvendo a unidade para `quantidadeRestante`); aprovação do pagamento efetiva `ReservaPresente` para `ADQUIRIDA`.
  - **Banner Inferior de Privacidade** *(adaptado sem Escrow e sem Boleto)*:
    - Card `bg-surface-container-low border border-ice-border rounded-xl p-space-md` com selo `Privacidade 100% Preservada`: **`"Compra Protegida por Token Seguro — Ao comprar um presente nesta wishlist, a entrega é roteada diretamente pela etiqueta autenticada do token <token>, mantendo logradouro, número, complemento e CEP do destinatário 100% ocultos em todas as etapas."`**
- **Estados Obrigatórios**:
  - **Token Inválido, Wishlist Privada ou Compartilhamento Revogado (`RN003`)**: Tela tratada (`403`/`404`) com ícone `lock`, mensagem `"Esta wishlist é privada ou teve o link de compartilhamento revogado pelo proprietário."` e retorno seguro para `/catalogo`.
  - **Visitante Somente Leitura (`RN003`)**: Nenhum controle de adicionar, editar, remover ou alternar token é exibido ao visitante; tentativas diretas via API retornam `403`.
  - **Destinatário sem Endereço Válido (`RN008`)**: Rejeição explícita (`422`) com mensagem clara `"Não é possível iniciar compra de presente porque o destinatário ainda não possui endereço de entrega válido cadastrado."` sem criar pedido.
  - **Limite de Presentes Excedido (`RN009`)**: Bloqueia quantidades acima de `quantidadeRestante` (`422`), informando exatamente quantas unidades restam e **ignorando** compras pessoais normais feitas pelo próprio dono fora da wishlist.
  - **Carregamento / Vazio**: Skeleton em grid 3 colunas durante `GET /publica/{token}`; wishlist compartilhada vazia exibe `"Esta wishlist pública ainda não possui cartas cadastradas."`.

---

## 6.9 Protótipos de Alta Fidelidade — `adm / F002`: Gestão do Catálogo (`T1` — Thiago Medeiros)

> [!NOTE]
> Fonte: [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 3 a 5. Todas as telas usam a mesma barra superior do painel administrativo do Lucas (`AdminNavbar`), com o link "Catálogo" ao lado de "Aberturas" (decisão D3 do [plano T1](../plans/etapa-thiago-1-gestao-do-catalogo.md)); a barra lateral do PDF não é reproduzida e somente os tokens de `frontend/src/styles/tokens.css`. Itens das telas sem RN correspondente (margem estimada, índice de giro, cotação recente, exportar lista, relatórios fiscais) ficam fora da T1 para não exibir dados inventados.

| Id | Tela do PDF | Rota / componente (`frontend/src/features/adm/catalog/`) | Elementos obrigatórios | RNs |
| :--- | :--- | :--- | :--- | :--- |
| **T-P01** | Gestão do Catálogo One Piece TCG | `/adm/catalogo` · `pages/AdminCatalogPage.tsx` | Título e subtítulo; cartões "Total cadastrado" e "Valor em estoque"; botão "+ Cadastrar Novo Produto"; faixa "Integridade Transacional Ativa"; busca por código ou nome; filtros Coleção, Tipo e Status; tabela (Código & Produto, Coleção/Categoria, Estoque vigente com selo Normal/Baixo estoque/Sem estoque, Preço vigente com "N ajustes registrados", Status marketplace, Ações rápidas); paginação "Exibindo X de N" | RN005, RN008 |
| **T-P02** | Produto atualizado com sucesso | Mesma página + `CatalogResultBanner.tsx` | Faixa com produto, novo estoque (+ diferença) e novo preço; selo "Sincronizado"; cartão "Alerta de estoque baixo" (estoque de 1 a 4) | RN003, RN004 |
| **T-P03** | Editar Produto & Quantidade | `components/EditProductDrawer.tsx` | Cabeçalho com código, coleção e tipo; quantidade com −/+, incrementos +1/+5/+10 e "Zerar"; preço de venda unitário; preço mínimo travado; visibilidade Ativo/Esgotado/Oculto; "Cancelar" e "Salvar Alterações" | RN003, RN004, RN005 |
| **T-P04** | Esgotar Estoque do Produto | `components/SoldOutProductModal.tsx` | Rótulo "Ação crítica de estoque"; aviso de impacto na loja; resumo (SKU, coleção, preço, saldo atual); 3 motivos obrigatórios; caixa "Habilitar botão Avise-me"; "Cancelar e Manter Estoque" e "Confirmar e Zerar Estoque (Esgotar)" | RN006 |
| **T-P05** | Carta esgotada com sucesso | `CatalogResultBanner.tsx` + `components/StockAuditLogModal.tsx` | Faixa "Estoque de … zerado com sucesso" com o código de auditoria; botão "Auditar Log" listando os ajustes de estoque | RN006 |
| **T-P06** | Cadastrar Novo Produto (etapa 1 de 2) | `components/NewProductDrawer.tsx` | "Identificador Oficial (Código da Carta)" com estado "Encontrado"; prévia da carta (código, raridade, tipo, coleção, categoria); quantidade inicial (+1/+5/+10); preço unitário; preço mínimo de segurança; visibilidade inicial; "Avançar para Confirmação" | RN001, RN002, RN004 |
| **T-P07** | Confirmar Cadastro no Catálogo (etapa 2 de 2) | `components/ConfirmNewProductModal.tsx` | Resumo (item, edição e raridade, quantidade, preço, status inicial); "Valor total em inventário" = quantidade × preço; "Voltar e Editar" e "Confirmar e Publicar Produto" | RN004 |
| **T-P08** | Produto adicionado ao catálogo | `CatalogResultBanner.tsx` | Faixa de sucesso com o novo produto destacado na tabela | — |

## 6.10 Protótipos de Alta Fidelidade — `adm / F003`: Gestão de Pedidos (`T2` — Thiago Medeiros)

> [!NOTE]
> O [PDF de Thiago](../requisitos/TCGHub_Funcionalidades_Thiago.pdf) não traz telas desta funcionalidade, só o item "Gestão de Pedidos — Status, Envios e Reembolsos" na barra lateral (página 5). As telas abaixo foram desenhadas na Etapa T2 seguindo o padrão visual da T1:
> - barra superior `AdminNavbar` com o link "Pedidos";
> - cartões brancos com borda `outline-variant`, selos de status e faixas de resultado;
> - modais com rótulo de ação crítica;
> - somente os tokens de `frontend/src/styles/tokens.css`.
>
> Plano: [etapa-thiago-2-gestao-de-pedidos.md](../plans/etapa-thiago-2-gestao-de-pedidos.md).

| Id | Tela | Rota / componente (`frontend/src/features/adm/orders/`) | Elementos obrigatórios | RNs |
| :--- | :--- | :--- | :--- | :--- |
| **T-P09** | Gestão de Pedidos | `/adm/pedidos` · `pages/AdminOrdersPage.tsx` | Título "Gestão de Pedidos" e subtítulo "Status, envios e reembolsos"; cartão "Carteira do vendedor" (saldo e últimos lançamentos); abas Pagos, Enviados, Entregues, Reembolsados e Outros, cada uma com contador; período (de/até) e busca por número, nome ou e-mail; tabela (Pedido, Cliente e e-mail, Criado em, Total, Pagamento, Custódia, Prioridade com selo vermelho "ALTA · despacho vencido", Ações); paginação | RN002, RN007, RN008 |
| **T-P10** | Detalhes do Pedido | `/adm/pedidos/:numero` · `pages/AdminOrderDetailPage.tsx` | Cabeçalho com número, status e selo de prioridade; cartão Cliente (nome, e-mail); tabela de itens (produto, quantidade, preço unitário, subtotal); valores (subtotal, frete, total); endereço de entrega; cartão Pagamento (método e status); cartão Custódia (status e valor, com a explicação "retida até a entrega"); cartão Envio (transportadora, rastreio, envio, previsão); linha do tempo de rastreio; comprovante de entrega; botões de ação por status | RN001, RN003, RN004, RN007, RN008 |
| **T-P11** | Despachar Pedido | `components/DispatchOrderModal.tsx` | Transportadora (Correios, Jadlog, Loggi, Total Express); código de rastreio; data de envio; previsão de entrega (não anterior ao envio); "Cancelar" e "Confirmar despacho"; botão desabilitado até os 4 campos estarem preenchidos | RN003 |
| **T-P12** | Registrar Evento de Rastreio | `components/TrackingEventModal.tsx` | Descrição (com sugestões "Objeto postado", "Objeto em trânsito", "Saiu para entrega"); data e hora; cidade e UF; "Registrar evento" | RN003 |
| **T-P13** | Confirmar Entrega | `components/ConfirmDeliveryModal.tsx` + `SignaturePad.tsx` | Rótulo "Ação crítica"; aviso "a custódia de R$ X será liberada para a carteira do vendedor"; nome do recebedor; data e hora da entrega; quadro de assinatura com "Limpar"; "Confirmar entrega" desabilitado sem os 3 dados | RN004, RN007 |
| **T-P14** | Encerrar Pedido (Cancelar ou Reembolsar) | `components/CloseOrderModal.tsx` | Título conforme a ação; resumo do impacto: custódia devolvida ao comprador, unidades que voltam ao estoque e, no pedido entregue, débito na carteira do vendedor; motivo (obrigatório no reembolso); aviso de RN006 no pedido entregue ("só pode ser reembolsado"); "Voltar" e "Confirmar" | RN005, RN006, RN007 |
| **T-P15** | Aviso do Meio de Pagamento | `components/RevokeTransactionModal.tsx` | Faixa "Simulação do gateway: transação revogada"; referência da transação; explicação do efeito (pedido `ESTORNADO`, pagamento `REVOGADO`, custódia e estoque devolvidos); "Registrar estorno" | RN005 |

**Faixas de resultado:** reaproveitam o componente de faixa da T1, com selo de status. Exemplos de texto: "Pedido PED-1003 despachado pela Correios (BR123456789BR)", "Entrega confirmada: R$ 68,00 liberados para a carteira" e "Pedido reembolsado: R$ 68,00 devolvidos ao comprador e 2 unidades ao estoque".

## 6.11 Protótipos de Alta Fidelidade — `adm / F004`: Dashboard de Vendas (`T3` — Thiago Medeiros)

> [!NOTE]
> O [PDF de Thiago](../requisitos/TCGHub_Funcionalidades_Thiago.pdf) traz só a tabela de regras desta funcionalidade (páginas 7 e 8), sem telas. As telas abaixo foram desenhadas na Etapa T3 seguindo o padrão visual da T1 e da T2:
> - barra superior `AdminNavbar` com o link "Dashboard";
> - cartões brancos com borda `outline-variant`;
> - indicadores com variação em selo `status-positive` (alta) ou `status-critical` (queda);
> - gráficos em SVG próprio, sem biblioteca nova, com paleta validada pela skill `dataviz`;
> - somente os tokens de `frontend/src/styles/tokens.css`.
>
> Plano: [etapa-thiago-3-dashboard-de-vendas.md](../plans/etapa-thiago-3-dashboard-de-vendas.md).

| Id | Tela | Rota / componente (`frontend/src/features/adm/dashboard/`) | Elementos obrigatórios | RNs |
| :--- | :--- | :--- | :--- | :--- |
| **T-P16** | Dashboard de Vendas | `/adm/dashboard` · `pages/AdminDashboardPage.tsx` | Título "Dashboard de Vendas" e subtítulo com o período e o período anterior comparado; barra de filtros (de/até, coleção, tipo de evento, categoria, "Limpar filtros") com a mensagem de período inválido; alternador "Dia / Semana"; indicadores Receita líquida (com variação), Ticket médio, Taxa de falha e Taxa de reembolso; gráfico da receita líquida por grupo com a série do período anterior em traço mais claro; tabela de ranking (posição, produto, coleção, unidades, crescimento ou "—"); barras de receita por coleção; distribuição por categoria somando 100%; botão "Exportar snapshot" | RN001, RN002, RN003, RN005, RN006, RN009 |
| **T-P17** | Histórico de Preço | Cartão na mesma página · `components/PriceHistoryChart.tsx` | Seletor de produto; linha em degrau com um ponto por alteração; rótulo do último preço e da data; mensagem "Sem alterações de preço no período" quando vazio | RN004 |
| **T-P18** | Exportar Snapshot | `components/ExportSnapshotModal.tsx` | Tipo de dashboard (Vendas e receita / Catálogo e estoque); resumo dos filtros aplicados; tabela de destino com o prefixo fixo `analitico.`; prévia das métricas; aviso "o snapshot não poderá ser alterado depois de exportado"; "Cancelar" e "Exportar"; erro de hash duplicado em faixa | RN007 |
| **T-P19** | Snapshots Exportados | `/adm/dashboard/snapshots` · `pages/AdminSnapshotsPage.tsx` | Filtro por tipo; tabela (código, tipo, período, destino, registros, exportado em, por, hash abreviado com botão de copiar, versão do esquema); seleção por caixa de marcação limitada a 2; botão "Comparar" ativo só com 2 do mesmo tipo; detalhe com todas as métricas e o hash completo, sem nenhum campo editável | RN007, RN008 |
| **T-P20** | Comparação de Snapshots | Painel na página T-P19 · `components/SnapshotComparison.tsx` | Cabeçalho "SNAP-001 → SNAP-002"; tabela por métrica (valor no primeiro, valor no segundo, variação com seta e cor, ou "—" quando o primeiro é zero); mensagens de RN008 para tipos diferentes ou quantidade diferente de dois | RN008 |

**Faixas de resultado:** reaproveitam o componente de faixa da T1. Exemplos de texto: "Snapshot SNAP-003 exportado para analitico.vendas_receita (9 métricas)" e "Já existe um snapshot com o mesmo hash de integridade".

## 6.12 Protótipos de Alta Fidelidade — `adm / F005`: Avise-me (`T4` — Thiago Medeiros)

> [!NOTE]
> O [PDF de Thiago](../requisitos/TCGHub_Funcionalidades_Thiago.pdf) traz só a tabela de regras desta funcionalidade (páginas 9 e 10), sem telas. As telas abaixo foram desenhadas na Etapa T4 seguindo o padrão visual das etapas anteriores:
> - o botão e o sino são componentes autocontidos da T4, inseridos na página de produto da loja e no menu compartilhado (decisão D4 do plano);
> - cartões brancos com borda `ice-border`;
> - estados com ícone e texto, nunca só cor;
> - somente os tokens de `frontend/src/styles/tokens.css`.
>
> Plano: [etapa-thiago-4-avise-me.md](../plans/etapa-thiago-4-avise-me.md).

| Id | Tela | Rota / componente (`frontend/src/features/`) | Elementos obrigatórios | RNs |
| :--- | :--- | :--- | :--- | :--- |
| **T-P21** | Botão Avise-me | Área "Esgotado" da página `/catalogo/:produtoId` · `aviseme/components/AviseMeButton.tsx` | Quatro estados: "Avise-me quando chegar" (produto esgotado com aviso habilitado); "Você está na fila · posição N" com "Cancelar aviso"; "Reservado para você até HH:MM" com "Usar minha reserva"; "Entre para ser avisado" para visitante. Oculto quando o produto não é elegível. Erros de RN001 e RN002 em faixa | RN001, RN002, RN003 |
| **T-P22** | Sino de notificações | `HeaderNavbar` · `aviseme/components/NotificationBell.tsx` | Ícone de sino com selo numérico de não lidas (oculto quando zero, "9+" acima de 9); painel com as 5 mais recentes (produto, data, prazo da reserva, "Marcar como lida", "Dispensar") e "Ver todas" | RN004 |
| **T-P23** | Minhas notificações | `/notificacoes` · `aviseme/pages/NotificationsPage.tsx` | Lista com produto, mensagem, data, link "Ver produto", situação da reserva (ativa com contagem regressiva, usada, expirada, encerrada), "Usar minha reserva", "Marcar como lida" e "Dispensar"; estado vazio | RN003, RN004 |
| **T-P24** | Avise-me (administrador) | `/adm/avise-me` · `adm/aviseme/pages/AdminAviseMePage.tsx` | Indicadores: aguardando na fila, produtos com fila, notificações enviadas, convertidas e taxa de conversão (com período); tabela de produtos com fila (estoque, visibilidade, inscritos) que expande a fila em ordem; tabela de lotes de disparo (produto, quantidade reposta, atendidos, restantes, data) com detalhe das notificações e dos envios por canal | RN003, RN005, RN006, RN007 |
| **T-P25** | Prévia da reposição | Bloco no `EditProductDrawer` do catálogo · `adm/catalog/components/RestockAlertPreview.tsx` | Ao digitar a quantidade a repor: "N clientes na fila; X serão avisados (nomes em ordem), Y continuam na fila, Z unidades ficam livres" | RN003 |

**Faixas de resultado:** reaproveitam o componente de faixa da T1. Exemplos de texto: "Você entrou na fila do Avise-me de Booster Box OP-01 (posição 3)", "O cliente já possui aviso para este produto" e "Reposição de 2 unidades: 2 clientes avisados, 2 continuam na fila".


## 7. Matriz de Rastreabilidade (Protótipos ↔ Especificações `RN00X` ↔ Cenários BDD)

| Protótipo | Funcionalidade / Subdomínio | Rota Frontend (`/frontend`) | Regras de Negócio (`tcghub/docs/.../funcionalidades/`) | Cenários BDD (`.feature`) Relacionados |
| :--- | :--- | :--- | :--- | :--- |
| **P01** — Visão geral do perfil | `comunidade / F001` | `/comunidade/perfil`, `/comunidade/perfil/:id` | `comunidade/F001`: `RN001`, `RN002`, `RN003` | `perfil-e-amigos.feature`: Consultar próprio perfil, Consultar perfil público, Rejeitar perfil inexistente |
| **P02** — Edição do perfil | `comunidade / F001` | Modal em `/comunidade/perfil` | `comunidade/F001`: `RN001`, `RN002` | `perfil-e-amigos.feature`: Editar dados, Cancelar edição, Manter próprio apelido, Rejeitar apelido duplicado (*case-insensitive*), Rejeitar apelido vazio, Rejeitar edição de outro usuário |
| **P03** — Cartas favoritas preenchidas | `comunidade / F001` | `/comunidade/perfil` | `comunidade/F001`: `RN002`, `RN003` | `perfil-e-amigos.feature`: Não fixar mais de 4 cartas, Remover carta dos destaques |
| **P04** — Espaço disponível nas cartas favoritas | `comunidade / F001` | `/comunidade/perfil` | `comunidade/F001`: `RN003` | `perfil-e-amigos.feature`: Remover carta libera espaço para fixar outra |
| **P05** — Seleção de carta favorita | `comunidade / F001` | Modal em `/comunidade/perfil` | `comunidade/F001`: `RN002`, `RN003` | `perfil-e-amigos.feature`: Fixar carta da coleção, Rejeitar >4 ou duplicata |
| **P19** — Buscar colecionadores e solicitar amizade | `comunidade / F001` | `/comunidade/colecionadores` | `comunidade/F001`: `RN004` | `perfil-e-amigos.feature`: Enviar solicitação, Rejeitar autoamizade, Rejeitar inexistente, Rejeitar solicitação duplicada, Rejeitar amizade já ativa |
| **P20** — Rede de amigos e solicitações pendentes | `comunidade / F001` | `/comunidade/amigos` | `comunidade/F001`: `RN005`, `RN006` | `perfil-e-amigos.feature`: Aceitar solicitação (bilateral), Rejeitar aceitação por terceiro, Recusar, Cancelar, Rejeitar cancelamento por terceiro, Remover bilateralmente, Rejeitar remoção de não amigo |
| **P06** — Perfil com decks e wishlist | `comunidade / F001` + `F002` | `/comunidade/perfil`, `/comunidade/perfil/:id` | `comunidade/F001`: `RN002`; `comunidade/F002`: `RN001`, `RN003`, `RN004` | `decks-favoritos.feature`: Ocultar e reexibir decks favoritos no perfil público |
| **P07** — Lista de decks favoritos | `comunidade / F002` | `/comunidade/decks-favoritos` | `comunidade/F002`: `RN001`, `RN002`, `RN004`, `RN005` | `decks-favoritos.feature`: Remover deck libera vaga, Rejeitar remoção de não favorito, Preservar deck tornado inativo, Ocultar/reexibir, Rejeitar gestão de outro usuário |
| **P08** — Adicionar deck favorito | `comunidade / F002` | Modal em `/comunidade/decks-favoritos` | `comunidade/F002`: `RN001`, `RN002`, `RN005` | `decks-favoritos.feature`: Pesquisar decks disponíveis, Adicionar até 4, Rejeitar 5º deck, Rejeitar duplicata, Rejeitar deck inativo/inexistente |
| **P09** — Composição do deck favorito | `comunidade / F002` | Modal em `/comunidade/decks-favoritos` | `comunidade/F002`: `RN003` | `decks-favoritos.feature`: Visualizar composição via interface do Catálogo, Tratar indisponibilidade do Catálogo |
| **P10** — Vitrine/Coleção como entrada de avaliações | `comunidade / F003` | `/comunidade/avaliacoes` | `comunidade/F003`: `RN001`, `RN002`, `RN004` | `avaliacao-de-cartas.feature`: Registrar avaliação, Reavaliar carta existente, Consultar resumo sem avaliações |
| **P11** — Detalhes da carta e avaliações | `comunidade / F003` | `/comunidade/avaliacoes/:produtoId` | `comunidade/F003`: `RN001`, `RN004`, `RN005`, `RN006` | `avaliacao-de-cartas.feature`: Consultar média e contagem no catálogo, Reembolso invalidando ou mantendo avaliação |
| **P12** — Avaliações da comunidade | `comunidade / F003` | `/comunidade/avaliacoes/:produtoId` | `comunidade/F003`: `RN004`, `RN005`, `RN006` | `avaliacao-de-cartas.feature`: Média e contagem, Carta sem avaliações (`0.0`), Selo compra verificada, Invalidação e recálculo após reembolso |
| **P13** — Nova avaliação | `comunidade / F003` | Modal em `/comunidade/avaliacoes` e `/comunidade/avaliacoes/:produtoId` | `comunidade/F003`: `RN001`, `RN003`, `RN006` | `avaliacao-de-cartas.feature`: Registrar avaliação (com/sem comentário, nota 1–5), Rejeitar sem compra/não pago/reembolsado, Permitir se houver outro pedido pago, Rejeitar nota `<1` ou `>5` |
| **P14** — Atualização da avaliação | `comunidade / F003` | Modal em `/comunidade/avaliacoes` e `/comunidade/avaliacoes/:produtoId` | `comunidade/F003`: `RN002`, `RN003`, `RN005` | `avaliacao-de-cartas.feature`: Reavaliar sem duplicar contagem, Cancelar edição preserva anterior, Rejeitar alteração de outro usuário, Manter válida se houver outra compra |
| **P15** — Gestão administrativa das aberturas | `adm / F001` | `/adm/aberturas` | `adm/F001`: `RN001`, `RN002`, `RN004`, `RN005`, `RN006` | `abertura.feature`: Consultar por número, Pesquisar/filtrar por status, Inativar, Reativar, Excluir nunca escolhida, Rejeitar exclusão de já escolhida, Rejeitar sem autorização `ADMINISTRADOR` |
| **P16** — Cadastro administrativo de abertura | `adm / F001` | Modal em `/adm/aberturas` | `adm/F001`: `RN001`, `RN002`, `RN003` | `abertura.feature`: Cadastrar ativa/inativa, Editar dados, Rejeitar sem autorização, Rejeitar número duplicado (cadastro/edição), Rejeitar dados inválidos, Rejeitar edição inexistente |
| **P17** — Catálogo, ranking Top 5 e card no perfil | `comunidade / F004` | `/comunidade/aberturas`, `/comunidade/perfil`, `/comunidade/perfil/:id` | `comunidade/F004`: `RN001`, `RN002`, `RN003`, `RN004`, `RN005`, `RN006` | `abertura-preferida.feature`: Listar apenas ativas com contagem de amigos, Pesquisar por nome/artista, Escolher/substituir preferida, Rejeitar inativa/inexistente, Ocultar/reexibir, Ranking Top 5 (com ocultas e vazio), Manter escolha inativada e permitir troca, Correspondência no perfil do amigo |
| **P18** — Detalhes da abertura preferida | `comunidade / F004` | Modal em `/comunidade/aberturas` (e `/comunidade/perfil`) | `comunidade/F004`: `RN003`, `RN004`, `RN005` | `abertura-preferida.feature`: Consultar detalhes com posição e amigos, Indicar/não indicar/ocultar correspondência no perfil do amigo |
| **R-P15** — Adicionar carta à coleção *(Protótipo 15 — `image15.png`)* | `comunidade / F005` (`R1`) | Modal em `/comunidade/colecao` | `comunidade/F005`: `RN001`, `RN002`, `RN003`, `RN005` | `minha-colecao.feature`: Cadastrar, consultar, editar e remover carta; Rejeitar quantidade zero ou negativa; Rejeitar alteração para negativo; Consolidar mesma `(carta, idioma, condicao)` e separar combinações distintas; Sinalizar ausência de cotação sem atribuir zero |
| **R-P16** — Minha coleção *(Protótipo 16 — `image16.png`)* | `comunidade / F005` (`R1`) | `/comunidade/colecao`, `/comunidade/perfil`, `/comunidade/perfil/:id` | `comunidade/F005`: `RN001`, `RN002`, `RN003`, `RN004`, `RN005`, `RN006`, `RN007` | `minha-colecao.feature` (`9/9`): Cadastrar/editar/remover; Remover automaticamente ao zerar stepper (`0`); Consolidar exemplares; Calcular progresso por coleção (`COUNT DISTINCT`); Calcular valuation estimado e sinalizar parcialidade sem zero; Controlar resumo público sem expor listagem/observações; Expor consulta de posse total (`RN007`) |
| **R-P01** — Catálogo de cartas *(Protótipo 1 — `image1.png`)* | `loja / F001` (`R2`) | `/loja/catalogo` | `loja`: `RF Catálogo`, `RN001` | `comprar-produto.feature`: Consultar catálogo filtrando por coleção, cor, raridade, tipo e faixa de preço; Adicionar ao carrinho sem reservar estoque; Rejeitar quantidade superior ao estoque disponível |
| **R-P02** — Carta em foco *(Protótipo 2 — `image2.png`)* | `loja / F001` (`R2`) | `/loja/produtos/:produtoId` | `loja`: `RF Catálogo`, `RF Carrinho`, `RN001`, `RN003` | `comprar-produto.feature`: Consultar detalhes de variantes distintas (`Near Mint` vs. `Played`); Adicionar produto ao carrinho sem reservar estoque; Consolidar quantidade; Rejeitar `0`/`-2` ou acima do estoque; Simular frete `PAC`/`SEDEX` e rejeitar CEP/peso sem tarifa |
| **R-P03** — Carrinho e Checkout *(Protótipo 3 — `image3.png`)* | `loja / F001` (`R2`) | `/loja/carrinho`, `/loja/checkout` | `loja`: `RF Carrinho`, `RF Checkout`, `RN001`, `RN002`, `RN003`, `RN004`, `RN005` | `comprar-produto.feature`: Alterar quantidade e remover do carrinho; Criar pedido `PENDENTE` reservando estoque por 30 min com preço congelado; Impedir compra de estoque reservado; Calcular frete `PAC`/`SEDEX`; Calcular total `CARTAO` vs. `PIX` (5% sobre subtotal); Preservar endereço |
| **R-P04** — Selecionar endereço *(Protótipo 4 — `image4.png`)* | `loja / F001` (`R2`) | Modal em `/loja/checkout` | `loja`: `RF Checkout`, `RN005` | `comprar-produto.feature`: Preservar os dados do endereço de entrega do pedido mesmo após alteração cadastral do cliente |
| **R-P05** — Novo endereço *(Protótipo 5 — `image5.png`)* | `loja / F001` (`R2`) | Modal em `/loja/checkout` | `loja`: `RF Checkout`, `RN005` | `comprar-produto.feature`: Cadastrar endereço de entrega para seleção e snapshot no pedido |
| **R-P06** — Forma de pagamento *(Protótipo 6 — `image6.png`)* | `loja / F001` (`R2`) | `/loja/checkout` | `loja`: `RF Pagamento`, `RN004`, `RN006`, `RN007`, `RN010` | `comprar-produto.feature`: Recalcular total `PIX` (5% subtotal) vs. `CARTAO`; Aprovar pagamento dentro do prazo com baixa idempotente de estoque; Invalidar tentativa anterior e encaminhar tardio/divergente para conciliação |
| **R-P07** — Falha de pagamento *(Protótipo 7 — `image7.png`)* | `loja / F001` (`R2`) | `/loja/checkout` | `loja`: `RF Pagamento`, `RN007`, `RN008`, `RN010` | `comprar-produto.feature`: Permitir nova tentativa inclusive trocando de método sem reiniciar prazo de 30 min; Cancelar pedido expirado após 30 min liberando reservas; Rejeitar nova tentativa após expiração; Encaminhar pagamento tardio de pedido cancelado para conciliação |
| **R-P08** — Meus pedidos *(Protótipo 8 — `image8.png`)* | `loja / F001` (`R2`) | `/loja/pedidos` | `loja`: `RF Pedidos`, `RN009` | `comprar-produto.feature`: Consultar somente os próprios pedidos (omitindo pedidos de outro usuário) e acessar rastreamento |
| **R-P09** — Acompanhar pedido *(Protótipo 9 — `image9.png`)* | `loja / F001` (`R2`) | `/loja/pedidos/:pedidoId` | `loja`: `RF Pedidos`, `RN005`, `RN006`, `RN009`, `RN010` | `comprar-produto.feature`: Exibir itens, valores congelados, histórico e código de rastreio (`Envio`); Rejeitar consulta de pedido de terceiro por falta de autorização |
| **R-P10** — Aba de recomendações *(Protótipo 10 — `image10.png` + modal `Personalizar Recomendações` + painel `Por quê?`)* | `loja / F002` (`R3`) | `/loja/recomendacoes` | `loja/F002`: `RF001`, `RF002`, `RF003`, `RF004`, `RF005`, `RF006`, `RF007`; `RN001`, `RN002`, `RN003`, `RN004`, `RN005`, `RN006`, `RN007` | `recomendacao-de-cartas.feature` (`10/10`):<br>• `Cadastrar, consultar, alterar e remover preferências personalizadas de recomendação` (linhas `13–20`, `RF001`, `RN002`)<br>• `Não é possível cadastrar faixa de preço inválida nas preferências` (linhas `22–27`, `RF001`, `RN002`)<br>• `Exibir cartas populares disponíveis quando não há histórico nem preferências` (linhas `31–38`, `RF006`, `RN005`, `RN006`)<br>• `Calcular recomendações combinando 40 por cento histórico e 60 por cento preferências com pesos por atributo` (linhas `42–51`, `RF003`, `RN001`, `RN003`)<br>• `Utilizar 100 por cento da fonte existente quando apenas histórico ou apenas preferências existirem` (linhas `53–58`, `RF003`, `RN001`, `RN003`, `RN006`)<br>• `Exibir cada carta apenas uma vez mesmo com múltiplas variantes de produto e filtrar indisponíveis` (linhas `60–67`, `RF003`, `RF005`, `RN003`, `RN005`)<br>• `Revalidar disponibilidade ao tentar adicionar carta recomendada cujo estoque acabou` (linhas `69–74`, `RF005`, `RF007`, `RN005`)<br>• `Pontuar carta multicolorida e múltiplas preferências sem duplicar pontuação artificialmente` (linhas `76–80`, `RF003`, `RN003`)<br>• `Penalizar cartas já compradas em 10 pontos percentuais sem gerar pontuação negativa` (linhas `84–91`, `RF004`, `RN004`)<br>• `Atualizar perfil de consumo apenas em pagamento aprovado e reverter em reembolso sem duplicar eventos` (linhas `95–107`, `RF002`, `RN007`) |
| **R-P11** — Minha wishlist *(Protótipo 11 — `image11.png`)* | `loja / F003` (`R4`) | `/loja/wishlist` | `loja/F003`: `RN001`, `RN003`, `RN004`, `RN005`, `RN006`, `RN009` | `wishlist.feature`:<br>• `Adicionar, consultar, editar e remover item da wishlist` (linhas `13–23`, `RN001`)<br>• `Controlar privacidade padrão, compartilhamento por token único e revogação de acesso` (linhas `40–53`, `RN003`)<br>• `Manter item indisponível visível na wishlist porém impedir sua compra como presente` (linhas `57–63`, `RN004`) |
| **R-P12** — Adicionar carta à wishlist *(Protótipo 12 — `image12.png` + aviso `R1 RN007`)* | `loja / F003` (`R4`) + `comunidade / F005` (`R1`) | Modal em `/loja/wishlist` (e atalhos em `ProductDetailPage.tsx` / `FavoriteCardsSection.tsx` / `StoreCatalogPage.tsx`) | `loja/F003`: `RN001`, `RN002`, `RN005`, `RN006`; `comunidade/F005`: `RN007` | `wishlist.feature` + `minha-colecao.feature`:<br>• `Adicionar, consultar, editar e remover item da wishlist` (linhas `13–23`, `RN001`)<br>• `Impedir cadastro duplicado da mesma carta com a mesma condição mas permitir condições distintas` (linhas `25–31`, `RN002`)<br>• `Não é possível adicionar item à wishlist com quantidade desejada menor ou igual a zero` (linhas `33–36`, `RN001`)<br>• `Exibir aviso informativo na wishlist com a soma de cópias já possuídas sem impedir o cadastro` (`R1 RN007`) |
| **R-P13** — Wishlist atualizada & alertas *(Protótipo 13 — `image13.png` + central `NotificacaoWishlist`)* | `loja / F003` (`R4`) | `/loja/wishlist` | `loja/F003`: `RN001`, `RN004`, `RN005`, `RN006`, `RN011` | `wishlist.feature`:<br>• `Adicionar, consultar, editar e remover item da wishlist` (linhas `13–23`, `RN001`)<br>• `Gerar alerta de preço considerando o menor preço compatível apenas na transição sem repetição` (linhas `67–78`, `RN005`, `RN011`)<br>• `Gerar alerta de reposição apenas na transição de indisponível para disponível sem repetição` (linhas `80–86`, `RN006`, `RN011`) |
| **R-P14** — Wishlist compartilhada & compra de presente *(Protótipo 14 — `image14.png` + checkout de presente + retentativa/rastreamento mascarados)* | `loja / F003` (`R4`) | `/loja/wishlist/publica/:token` (+ checkout de presente, `/loja/checkout?pedidoId=...`, `/pedidos/:pedidoId` e `ProfileWishlistPreview` dono/aviso `RN003`) | `loja/F003`: `RN003`, `RN004`, `RN007`, `RN008`, `RN009`, `RN010` | `wishlist.feature`:<br>• `Controlar privacidade padrão, compartilhamento por token único e revogação de acesso` (linhas `40–53`, `RN003`)<br>• `Manter item indisponível visível na wishlist porém impedir sua compra como presente` (linhas `57–63`, `RN004`)<br>• `Não é possível iniciar compra de presente quando o proprietário não possui endereço válido` (linhas `90–95`, `RN007`, `RN008`)<br>• `Comprar presente pela wishlist compartilhada mantendo endereço completo do destinatário oculto` (linhas `97–104`, `RN007`)<br>• `Limitar reservas e presentes adquiridos à quantidade desejada ignorando compras pessoais` (linhas `108–116`, `RN009`)<br>• `Efetivar presente no pagamento e liberar reserva apenas no cancelamento ou expiração` (linhas `118–127`, `RN010`) |

---

## 8. Fluxo de Cadastro/Login Real e Contratos de APIs Externas

### 8.1 Autenticação e Cadastro de Conta (`/login` e `/cadastro`)
- **Rotas Frontend**: `/login` (`LoginPage.tsx`) e `/cadastro` (`RegisterPage.tsx`) com alternância por abas no card náutico (`Entrar` ↔ `Criar Conta`).
- **Operações BFF e Persistência (`USR_USUARIO_CONTA` + `PCM_PERFIL_COMUNITARIO`)**:
  - `POST /backend/autenticacao/cadastro`: recebe `{ usuario, apelido, email, senha, cidade?, descricao? }`, valida unicidade case-insensitive de `usuario`, `email` e `apelido` (`RN001`), grava `UsuarioContaJpa` (`USR_USUARIO_CONTA`) com senha codificada (`PasswordEncoder`) e provisiona automaticamente o `PerfilComunitario` (`PCM_PERFIL_COMUNITARIO`), autenticando a sessão em seguida.
  - `POST /backend/autenticacao` / `GET /backend/autenticacao`: autentica no banco relacional por `usuario` ou `email`.

### 8.2 Contratos Oficiais de Dados Externos
- **Cartas e Decks — One Piece TCG API (`https://optcgapi.com`)**:
  - Endpoints de referência: `/api/sets/card/{card_set_id}/`, `/api/allSetCards/`, `/api/allDecks/`, `/api/decks/{st_id}/`.
  - Campos exibidos nos cards e modais (`P03`–`P05`, `P07`–`P14`): `card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `sub_types`, `counter_amount`, `attribute`, `market_price`, `inventory_price`, `card_image_id`, `card_image` (com fallback SVG náutico offline).
- **Aberturas de One Piece — AnimeThemes API (`https://api.animethemes.moe`)**:
  - Endpoint de referência: `/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos,images`.
  - Campos exibidos em `P15`–`P18`: `slug`, `sequence`, `song.title`, `song.artists[].name`, `animethemeentries[].episodes`, `animethemeentries[].videos[].link`, `images[].link`.

---

## 9. Checklist de Fidelidade Visual (19 Telas Oficiais `TCGHub_Funcionalidades_Lucas.docx` ↔ `/frontend/src/`)

Auditoria visual consolidada comparando as **19 telas oficiais** (`image1.png`–`image19.png` de `docs/requisitos/TCGHub_Funcionalidades_Lucas.docx`) e o projeto Stitch `18247718655827442438` frente aos componentes em `/frontend/src/`:

1. **Navegação Global (`HeaderNavbar.tsx` + `CommunitySubNav.tsx`)**:
   - Topbar enxuta com os 4 itens principais (`Catálogo`, `Decks`, `Comunidade`, `Wishlist`) + atalho exclusivo `Aberturas (Adm)` para `ADMINISTRADOR` (com contexto visual `TCGHub Admin • Produção` quando em `/adm/aberturas`), evitando duplicação das sub-abas comunitárias no cabeçalho principal.
2. **F001 — Perfil e Amigos (`image1`–`image5` + Stitch)**:
   - `EditProfileModal.tsx` (`image2`): rótulos `uppercase` (`label-sm`), avatar com botão de câmera sobreposto + `Alterar Foto`/`Remover`, seção `VISIBILIDADE E PREFERÊNCIAS` e botão `✓ Salvar Alterações`.
   - `FavoriteCardsSection.tsx` (`image3`–`image4`): slot disponível pontilhado na área da carta com botão `+ Adicionar Carta` alinhado na base à mesma altura de `Ver no Catálogo`; botão `Ver no Catálogo` navegando para `/comunidade/avaliacoes/:cartaId`.
   - `SelectFavoriteCardModal.tsx` (`image5`): modal compacto `max-w-lg`, banner azul suave `Regra de Negócio (4 Slots Estritos)`.
   - `FriendsNetworkPage.tsx`: seletor de ordenação ao lado do filtro por `@apelido`.
3. **F002 — Decks Favoritos (`image6`–`image9`)**:
   - `FavoriteDecksProfileCard.tsx` (`image6`–`image7`): botão primário `+ Adicionar deck favorito` no **canto superior direito** do cabeçalho; botão `Remover` com ícone `delete` + borda suave; preço com `• Base do Mercado`; barra inferior com link `Gerenciar Decks`.
   - `AddFavoriteDeckModal.tsx` (`image8`): modal centrado `max-w-xl`, banner com texto à esquerda e `X de 4 slots ocupados` à direita.
   - `DeckCompositionModal.tsx` (`image9`): bloco de ícone azul no cabeçalho; **botão `Ver no Catálogo →`** em cada linha de carta navegando para `/comunidade/avaliacoes/:card_set_id`; selo `check_circle` no rodapé.
4. **F003 — Avaliação de Cartas (`image10`–`image15`)**:
   - `CardReviewsCatalogPage.tsx` (`image10`): grid vertical **4 colunas estilo Binder** (`aspect-[2.5/3.5]` no topo com badges flutuantes, `★ média (qtd)` + `(Sua: X.0)` / `Avaliar`, preço tabular e atalho `Ver Avaliações`).
   - `CardReviewDetailPage.tsx` (`image11`–`image12`): ficha superior em 2 colunas (`lg:col-span-5` imagem grande + `lg:col-span-7` título, nota no topo direito, **grade 4 mini-cards** `TIPO`, `COR`, `PODER`, `CUSTO`, bloco `Valor Unitário`); bloco `Avaliações da Comunidade` com card cinza esquerdo (`4.9` + `Sua nota` + link `Editar Minha Avaliação`), histograma em fundo branco à direita e cards de comentário com pílula `✓ Compra Verificada`.
   - `ReviewFormModal.tsx` (`image13`–`image15`): 3 blocos internos empilhados — (1) miniatura `aspect-[2.5/3.5]` + dados/preço da carta, (2) card resumo `X.X de 5.0` da comunidade, (3) caixa centralizada com 5 estrelas grandes, legenda dinâmica, data/tag `Editável` no modo edição e comentário opcional; rodapé com `Cancelar` à esquerda e CTA à direita.
5. **F004 + `adm / F001` — Aberturas de One Piece (`image16`–`image19`)**:
   - `FavoriteOpeningsPage.tsx` (`image16`): contagem `X amigos também escolheram` no banner superior; busca full-width na linha 1 e chips `rounded-full` na linha 2; cards com badge `★ SUA PREFERIDA`/`#N NO RANKING` top-left e `Op. XX` top-right, título `Op. XX — Nome`, linha de votos + amigos e ícone `visibility` para detalhes; sidebar Top 5 com `Total de Votos Ativos` alinhado esquerda/direita, barra de progresso entre título e subtítulo e ícone `lock` na nota de privacidade.
   - `OpeningDetailsModal.tsx` (`image17`): tag `Reprodução Oficial • Modo Foco` no topo, hero com texto no canto inferior esquerdo e CTAs no canto inferior direito, e 3 cards inferiores com ícones e valores em `text-ocean-blue`.
   - `AdminOpeningsPage.tsx` & `AdminOpeningFormModal.tsx` (`image18`–`image19`): cabeçalho limpo sobre `bg-surface` (`Início > Mídia & Catálogo > Aberturas de One Piece`, título `Aberturas`), controle segmentado com badges internos de contagem, subtítulo na coluna nome + rodapé `Exibindo 1-N de N aberturas`, e modal com ícone quadrado no cabeçalho + ícone `image` na prévia vazia.
