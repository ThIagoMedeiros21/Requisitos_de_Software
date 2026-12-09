# Mapa da História do Usuário (User Story Map) — TCGHub

> [!NOTE]
> Artefato de **DDD Preliminar (Etapa 1 — Planejar)** cobrindo integralmente todas as **12 funcionalidades do TCGHub**: as **4 funcionalidades de Lucas Menezes** (`Onda 2`: `Perfil e amigos`, `Decks favoritos`, `Avaliação de cartas` e `Abertura preferida do anime One Piece`, incluindo `adm / F001`), as **4 entregas de Ricardo Freitas** (`R1 — Minha coleção` em `comunidade / F005`, `R2 — Comprar produto` em `loja / F001`, `R3 — Recomendação de cartas` em `loja / F002` e `R4 — Wishlist` em `loja / F003`) e as **4 entregas de Thiago Medeiros** (`T1 — Gestão do catálogo` em `adm / F002`, `T2 — Gestão de pedidos` em `adm / F003`, `T3 — Dashboard de vendas` em `adm / F004` e `T4 — Avise-me` em `adm / F005`), em conformidade com [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [docs/team-lucas.md](../team-lucas.md), [docs/team-ricardo.md](../team-ricardo.md) e [docs/team-thiago.md](../team-thiago.md).

> [!TIP]
> Versão visual do mapa completo, com os 12 objetivos das três equipes, atividades numeradas e histórias por fatia: [mapa-de-historias.html](mapa-de-historias.html). Abra o arquivo no navegador.

---

## 1. Visão Geral e Princípios do Mapa

Todas as funcionalidades mapeadas entregam ciclos completos de **escrita (criação, edição, ativação/inativação, remoção), validação de invariantes de domínio e leitura/consulta**, vedando entregas exclusivamente de leitura:

- **Escopo Completo (12 Funcionalidades)**:
  1. `comunidade / F001`: **Perfil comunitário e rede de amigos** *(Lucas Menezes)* — `PerfilComunitario`, `Amizade`, `PerfilComunitarioVisibilidadeProxy`
  2. `comunidade / F002`: **Decks favoritos** *(Lucas Menezes)* — `DeckFavorito`, `CatalogoDeckProxy`
  3. `comunidade / F003`: **Avaliação de cartas** *(Lucas Menezes)* — `AvaliacaoProduto`, projeção `CompraVerificada`, `AvaliacaoElegibilidadeProxy`
  4. `adm / F001` + `comunidade / F004`: **Abertura preferida do anime One Piece** *(Lucas Menezes)* — `Abertura`, `AberturaPreferida`, `AnimeThemesCatalogoProxy`, `AberturaPreferidaPrivacidadeProxy`
  5. `comunidade / F005`: **Minha coleção (`R1` — Ricardo Freitas)** — `ColecaoPessoal`, `CotacaoReferencia`, `ColecaoPessoalObserver`
  6. `loja / F001`: **Comprar produto (`R2` — Ricardo Freitas)** — `Carrinho`, `Pedido`, `DisponibilidadeProduto`, `FreteServico`, `CompraServico`, `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver`
  7. `loja / F002`: **Recomendação de cartas (`R3` — Ricardo Freitas)** — `PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `RecomendacaoServico`, `RecomendacaoPerfilObserver`
  8. `loja / F003`: **Wishlist (`R4` — Ricardo Freitas)** — `Wishlist`, `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver`
  9. `adm / F002`: **Gestão do catálogo (`T1` — Thiago Medeiros)** — `Colecao`, `Carta`, `Deck`, `Produto`, `ProdutoServico`, `MovimentacaoEstoqueServico`, `IValidacaoCategoriaProdutoStrategy`
  10. `adm / F003`: **Gestão de pedidos (`T2` — Thiago Medeiros)** — `PedidoAdm`, `CarteiraVendedor`, `PedidoAdmServico`, `EncerramentoFinanceiroPedidoServico`, `IEncerramentoFinanceiroPedidoStrategy`
  11. `adm / F004`: **Dashboard de vendas (`T3` — Thiago Medeiros)** — `EventoNegocio`, `SnapshotDashboard`, `SincronizacaoAnaliticaServico`, `DashboardVendasServico`, `SnapshotDashboardServico`, `IGranularidadeTemporalStrategy`
  12. `adm / F005`: **Avise-me (`T4` — Thiago Medeiros)** — `AvisoReposicao`, `LoteDisparo`, `Notificacao`, `AviseMeServico`, `ReposicaoAvisoServico`, `NotificacaoServico`, `ConversaoAvisoServico`, `ICanalNotificacaoStrategy`
- **Glossário base**: [docs/linguagem-onipresente/README.md](../linguagem-onipresente/README.md).
- **Protótipos e rotas canônicas**: [docs/prototipos/README.md](../prototipos/README.md) e [frontend/src/routes/index.tsx](../../frontend/src/routes/index.tsx).

---

## 2. Backbone e Fluxo de Atividades

```mermaid
flowchart LR
    A1["1. Construir Presenca Social (Perfil e Destaques)"] --> A2["2. Conectar Rede de Amigos"]
    A2 --> A3["3. Exibir e Inspecionar Decks Favoritos"]
    A3 --> A4["4. Avaliar Cartas Compradas"]
    A4 --> A5["5. Administrar Aberturas (Admin)"]
    A5 --> A6["6. Escolher Abertura e Ver Ranking"]
    A6 --> A7["7. Gerenciar Colecao Pessoal e Acompanhar Valuation"]
    A7 --> A8["8. Explorar Catalogo, Gerenciar Carrinho e Comprar Produto (R2)"]
    A8 --> A9["9. Personalizar Preferencias e Descobrir Cartas Recomendadas (R3)"]
    A9 --> A10["10. Gerenciar Wishlist, Alertas, Compartilhamento e Presentes (R4)"]
    A10 --> A11["11. Gestao do Catalogo (T1)"]
    A11 --> A12["12. Gestao de Pedidos & Custodia (T2)"]
    A12 --> A13["13. Dashboard Analitico & Snapshots (T3)"]
    A13 --> A14["14. Avise-me & Reservas (T4)"]
```

| Coluna do Backbone | Atividade do Usuário / Administrador | Subdomínio / Funcionalidade | Operações de Escrita & Validação | Operações de Leitura & Privacidade |
| :--- | :--- | :--- | :--- | :--- |
| **A1** | Construir presença social, editar dados e gerenciar destaques de cartas | `comunidade / F001` | Editar perfil, validar apelido único (*case-insensitive*), fixar/remover até 4 cartas | Visualizar próprio perfil, visualizar perfil público via Proxy |
| **A2** | Buscar colecionadores e administrar conexões bilaterais | `comunidade / F001` | Enviar solicitação, aceitar, recusar, cancelar, remover bilateralmente | Buscar colecionadores, listar amigos e solicitações pendentes/enviadas |
| **A3** | Selecionar até 4 decks favoritos e explorar composição | `comunidade / F002` | Adicionar deck ativo (máx. 4, sem duplicata), remover deck, ocultar/reexibir | Pesquisar decks ativos, expandir composição (líder, cartas, preços via SPI `adm/catalogo` + fallback `optcgapi.com`) |
| **A4** | Registrar e atualizar avaliações confiáveis de cartas | `comunidade / F003` | Avaliar (nota 1–5 + comentário), reavaliar, invalidar após reembolso | Consultar média, distribuição 5★–1★, selo *Compra Verificada* em `/catalogo/:produtoId` |
| **A5** | Manter base canônica de aberturas de One Piece | `adm / F001` | Cadastrar abertura (nº único), editar, inativar/reativar, excluir se sem uso | Pesquisar/filtrar por status (`Todas`, `Ativas`, `Inativas`), busca AnimeThemes via Proxy, prévia de imagem |
| **A6** | Escolher abertura preferida e acompanhar comunidade/amigos | `comunidade / F004` | Escolher/substituir abertura ativa (1 por usuário), ocultar/reexibir no perfil | Listar ativas com contagem de amigos, ranking Top 5, detalhes e correspondência |
| **A7** | Gerenciar acervo pessoal (*Binder*), progresso e valuation (`R1`) | `comunidade / F005` | Cadastrar/consolidar `(carta, idioma, condicao)`, editar/zerar (`0` remove), remover, alternar `resumoPublico` | Consultar binder, progresso por coleção (`COUNT DISTINCT`), valuation (com sinalização parcial), resumo público autorizado e aviso de posse na Wishlist |
| **A8** | Explorar catálogo, gerenciar carrinho, pagar e acompanhar pedidos (`R2`) | `loja / F001` | Adicionar/consolidar/editar/remover item do carrinho (`RN001`), cadastrar/selecionar endereço (`RN005`), criar pedido `PENDENTE` com reserva de 30 min (`RN002`), iniciar/repetir pagamento (`PIX`/`CARTAO` — `RN004`, `RN007`), confirmar pagamento idempotente (`RN006`), expirar/cancelar pedido (`RN008`) e conciliar divergências (`RN010`) | Filtrar catálogo (`/catalogo`) e variantes (`/catalogo/:produtoId`) com estoque disponível (`RN001`), simular frete `PAC`/`SEDEX` (`RN003`), consultar resumo de valores e prazo, listar histórico próprio (`/pedidos`) e rastreamento `Envio` (`/pedidos/:pedidoId`) com privacidade (`RN009`) |
| **A9** | Personalizar preferências e descobrir cartas recomendadas (`R3`) | `loja / F002` | Cadastrar, consultar, alterar e remover `PreferenciasUsuario` (`colecoes`, `cores`, `tipos`, `raridades` múltiplos e `FaixaPreco` `0 <= min <= max` — `RF001`, `RN002`); atualizar/reverter `PerfilConsumoCarta` de forma idempotente via `RecomendacaoPerfilObserver` (`RF002`, `RN001`, `RN007`); adicionar carta recomendada ao carrinho com revalidação de estoque ao vivo (`RF005`, `RN005`) | Consultar recomendações `Para Você` (`40% H / 60% P`, pesos `30/25/15/15/15`, unicidade por `Carta`, penalização `-0,10` para já compradas, disponibilidade ativa — `RF003`, `RF004`, `RF005`, `RN003`, `RN004`, `RN005`), inspecionar breakdown `Por quê?`, e consultar fallback/aba `Populares` (`CartaPopular` — `RF006`, `RN006`) |
| **A10** | Organizar wishlist, alertas reativos, compartilhamento por token e presentes (`R4`) | `loja / F003` | Cadastrar, editar e remover `ItemWishlist` com unicidade `(carta, condicao)` e `quantidadeDesejada > 0` (`RN001`, `RN002`); habilitar, rotacionar e desabilitar compartilhamento por token revogando acesso (`RN003`); disparar `NotificacaoWishlist` (`PRECO`/`ESTOQUE`) via `WishlistAlertaObserver` com histerese `false -> true` e marcar alertas como lidos (`RN005`, `RN006`, `RN011`); criar pedido de presente (`TipoPedido.PRESENTE`) validando endereço do destinatário e limite `SUM(RESERVADA)+SUM(ADQUIRIDA) <= quantidadeDesejada` (`RN007`–`RN009`); atualizar `ReservaPresente` (`RESERVADA`/`ADQUIRIDA`/`LIBERADA` — `RN010`) | Consultar própria wishlist (`/loja/wishlist`) com `quantidadeRestante`, menor preço compatível e disponibilidade ao vivo (`RN001`, `RN004`); exibir aviso não bloqueante de posse na coleção (`R1 RN007`); consultar alertas gerados (`PRECO`/`ESTOQUE`); visualizar wishlist pública via token (`/loja/wishlist/publica/:token`) em modo somente leitura ocultando integralmente o endereço do destinatário no público, checkout, detalhes e rastreamento (`RN003`, `RN007`) |
| **A11** | **Gestão do Catálogo** — coleções, cartas, decks, produtos, preços e estoque auditado (`T1`) | `adm / F002` | Cadastrar/editar/excluir coleções sem vínculos (`RN008`), cartas com código único (`RN001`) e decks validados (`RN002`); cadastrar produtos via `IValidacaoCategoriaProdutoStrategy`; alterar preço com `HistoricoPreco` e `precoMinimo` (`RN003`, `RN004`); editar, esgotar com motivo/auditoria (`RN006`), repor, ocultar/reexibir e excluir/ocultar produtos (`RN005`); baixar e devolver estoque por pedidos (`RN007`) | Pesquisar e filtrar catálogo administrativo (`/adm/catalogo`) por termo, coleção, categoria e visibilidade; consultar indicadores de inventário, histórico de preços e log auditável de `AjusteEstoque` (restrito a `ADMINISTRADOR` — `RN009`) |
| **A12** | **Gestão de Pedidos & Custódia** — expedição, rastreio, entrega, carteira e encerramento (`T2`) | `adm / F003` | Despachar pedido `PAGO` (`RN003`), registrar eventos de rastreio (`RN003`), confirmar entrega com `ComprovanteEntrega` e assinatura digital liberando custódia para `CarteiraVendedor` (`RN004`, `RN007`); cancelar, reembolsar ou estornar via `IEncerramentoFinanceiroPedidoStrategy` devolvendo custódia e estoque na mesma transação (`RN005`, `RN006`, `RN007`) | Listar pedidos por abas de status com contadores, período inclusivo e busca por número/nome/e-mail (`/adm/pedidos` — `RN002`); consultar detalhes completos via `IPedidoLojaConsulta` (`/adm/pedidos/:numero` — `RN001`), saldo/lançamentos da carteira e prioridade `ALTA` após 24h (`RN008`, `RN009`) |
| **A13** | **Dashboard Analítico & Snapshots** — receita líquida, rankings, preços e comparativos (`T3`) | `adm / F004` | Sincronizar eventos analíticos puxados via `SincronizacaoAnaliticaServico` (`PAD`/`EPA`/`TPA`/`HPR`); exportar `SnapshotDashboard` imutável para `analitico.<tabela>` com hash SHA-256 único (`RN007`) | Consultar painel em `/adm/dashboard` com filtros combinados (`RN005`), receita líquida `DIA`/`SEMANA` via `IGranularidadeTemporalStrategy` (`RN001`), taxas (`RN002`), ranking/coleções/categorias (`RN003`), histórico de preço (`RN004`), ticket médio (`RN006`); listar e comparar 2 snapshots do mesmo tipo em `/adm/dashboard/snapshots` (`RN008`, `RN009`) |
| **A14** | **Avise-me & Reservas** — fila FIFO, disparos multicanal, reservas de 30 min e conversão (`T4`) | `adm / F005` | Inscrever e cancelar aviso em produto esgotado com Avise-me habilitado (`RN001`, `RN002`); na reposição, atender fila FIFO gravando `LoteDisparo`, enviando por `PLATAFORMA`/`EMAIL`/`PUSH` via `ICanalNotificacaoStrategy` e criando `ReservaAviso` de 30 min (`RN003`); marcar como lida, dispensar e usar reserva (`RN003`, `RN004`); apagar avisos sem envio ao ocultar produto (`RN005`); marcar conversão em até 24h (`RN006`) | Consultar situação do botão em `/catalogo/:produtoId`, sino/contador de não lidas em `HeaderNavbar` e página `/notificacoes` (`RN001`, `RN004`); consultar prévia de reposição no catálogo e filas, lotes, envios por canal e taxa de conversão em `/adm/avise-me` (`RN003`, `RN006`, `RN007`) |

---

## 3. Mapa Detalhado por Funcionalidade e Fatia de Entrega

### 3.1 `comunidade / F001` — Perfil Comunitário e Rede de Amigos

| Atividade | Fatia 1 — Núcleo Funcional (Escrita + Leitura) | Fatia 2 — Vitrine Social e Validações | Fatia 3 — Privacidade e Proxy |
| :--- | :--- | :--- | :--- |
| **Perfil Comunitário** | **US-01**: Como usuário, quero consultar meu próprio perfil comunitário (`/comunidade/perfil`, alias legado `/comunidade/perfil-comunitario/visualizacao`) para visualizar apelido, cidade, descrição, foto, destaques e métricas.<br>**US-02**: Como usuário, quero editar meu perfil (modal em `/comunidade/perfil`, compatível com `/comunidade/perfil-comunitario/:id/alteracao`) atualizando foto, apelido, cidade, descrição e preferências públicas, ou cancelar preservando os dados anteriores. | **US-03**: Como usuário, quero que o sistema rejeite apelidos vazios ou já usados por outro usuário (inclusive variando maiúsculas/minúsculas, ex.: `ZoroTC` vs. `zorotc`).<br>**US-04**: Como usuário, quero gerenciar meus **4 destaques de cartas favoritas** fixando cartas da minha coleção e removendo destaques para liberar espaço (sem duplicatas e com atalho `Ver no Catálogo` → `/catalogo/:produtoId`). | **US-05**: Como visitante, quero consultar o perfil público de outro colecionador (`/comunidade/perfil/:id`) mediado pelo `PerfilComunitarioVisibilidadeProxy`.<br>**US-06**: Como usuário, quero alternar preferências de visibilidade (ex.: *Wishlist pública com token seguro* e *Exibir Decks Favoritos no perfil*) e impedir edições não autorizadas em perfis alheios. |
| **Rede de Amigos** | **US-07**: Como usuário, quero buscar colecionadores (`/comunidade/colecionadores`) e enviar solicitação de amizade, ficando com status `PENDENTE`.<br>**US-08**: Como destinatário, quero aceitar uma solicitação pendente em `/comunidade/amigos` para estabelecer amizade bilateral entre os dois perfis. | **US-09**: Como destinatário, quero recusar uma solicitação recebida sem criar vínculo.<br>**US-10**: Como solicitante, quero cancelar uma solicitação pendente enviada.<br>**US-11**: Como usuário, quero impedir autoamizade, solicitações duplicadas ou solicitações para usuários inexistentes/já amigos. | **US-12**: Como usuário, quero remover um amigo e apagar a relação bilateralmente dos dois lados.<br>**US-13**: Como sistema, quero bloquear aceitação ou cancelamento por usuários que não sejam parte autorizada da solicitação. |

### 3.2 `comunidade / F002` — Decks Favoritos (Detalhamento Etapa 3.2)

> [!NOTE]
> Detalhamento operacional da **Etapa 3.2 (`F002 — Decks favoritos`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`), ao padrão GoF exclusivo **`Proxy`** (`CatalogoDeckProxy` + `PerfilComunitarioVisibilidadeProxy`, **zero `Observer`**), à SPI real `ICatalogoDeckConsulta` (`CatalogoDeckConsultaInfra` conectada aos repositórios de `adm/catalogo` com enriquecimento/fallback `optcgapi.com`), às regras oficiais Bandai (`1 Líder + 50 Cartas`, máximo de `4 cópias` por carta) e aos **15 cenários** de [decks-favoritos.feature](../../tcghub/dominio-comunidade/src/test/resources/features/decks-favoritos.feature).

```mermaid
flowchart LR
    D1["1. Buscar Decks Ativos no Catalogo (Filtro Nome/Cor/Lider)"] --> D2["2. Favoritar ate 4 Decks (Sem Duplicata / Apenas Ativos)"]
    D2 --> D3["3. Gerenciar Lista e Remover para Liberar Vaga"]
    D3 --> D4["4. Expandir Composição via CatalogoDeckProxy (Lider + 50 Cartas + Precos)"]
    D4 --> D5["5. Exportar/Copiar Decklist (Formato Bandai)"]
    D5 --> D6["6. Controlar Visibilidade Publica e Tratar Deck Inativo"]
```

| Atividade | Fatia 1 — Gestão dos Favoritos (Escrita + Leitura) | Fatia 2 — Integração Proxy (`adm/catalogo` + fallback `optcgapi.com`) & Composição Bandai | Fatia 3 — Privacidade, Inativação e Autorização |
| :--- | :--- | :--- | :--- |
| **Catálogo e Inclusão (`P08`)** | **US-14**: Como usuário, quero abrir o modal/drawer de busca em `/comunidade/perfil` ou `/comunidade/decks-favoritos`, pesquisar decks **ativos** por nome, código, cor ou líder (via `CatalogoDeckProxy`) e clicar em **Favoritar** até atingir o limite de **4 decks** (`RN001`, `RN002`).<br>**US-15**: Como usuário, quero remover um deck favorito da minha lista para liberar uma vaga e adicionar outro deck (`RN001`). | **US-16**: Como sistema, quero validar via `CatalogoDeckProxy` que o deck existe, está `ATIVO` e não está duplicado na lista do usuário, rejeitando o 5º deck, decks duplicados, decks inativos ou inexistentes (`RN001`, `RN002`). | **US-19**: Como sistema, quero bloquear qualquer inclusão, remoção ou alteração de visibilidade dos decks favoritos de outro usuário, rejeitando por falta de autorização (`RN005`). |
| **Composição e Exportação (`P09`)** | **US-17**: Como usuário ou visitante autorizado, quero expandir a composição de um deck favorito em modal dedicado (Stitch `d26c9d5f978f422fa021153ec9cfe885`) vendo líder, 50 cartas agrupadas por **tipo** ou **custo**, quantidades (máx. 4 cópias), preços unitários (`market_price`) e custo total estimado no mercado via `CatalogoDeckProxy` (`RN003`). | **US-17b**: Como usuário, quero **copiar/exportar a decklist no formato oficial Bandai** (ex.: `1xOP01-001`, `4xOP01-016`) e abrir cada carta diretamente na página do catálogo (`/catalogo/:produtoId`).<br>**US-17c**: Como sistema, quero tratar de forma graciosa e explícita a indisponibilidade temporária da SPI do Catálogo (`CatalogoDeckProxy`), exibindo feedback claro sem quebrar a página (`RN003`). | **US-18**: Como usuário, quero **ocultar ou reexibir** meus decks favoritos no perfil público (persistido em `PCM_DECKS_FAVORITOS_VISIVEIS`) sem perder minha lista cadastrada — visitantes não veem decks ocultos enquanto eu continuo gerenciando-os (`RN004`).<br>**US-19b**: Como usuário, quero visualizar um badge **Descontinuado / Inativo no Catálogo** caso um deck já favoritado se torne inativo posteriormente, preservando minha lista e bloqueando apenas novas inclusões por outros usuários (`RN002`). |

#### Rastreabilidade de Histórias da Etapa 3.2 ↔ Regras de Negócio ↔ Cenários BDD

| História | Regras (`comunidade/F002`) | Cenários de `decks-favoritos.feature` (15/15) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-14**, **US-15** | `RN001`, `RN002` | Adicionar um deck favorito; Pesquisar decks disponíveis; Adicionar até o limite de 4; Remover libera vaga; Rejeitar remoção de deck não favoritado | `P06`, `P07`, `P08` |
| **US-16** | `RN001`, `RN002` | Rejeitar 5º deck favorito; Rejeitar deck duplicado; Rejeitar deck inativo; Rejeitar deck inexistente | `P08` |
| **US-17**, **US-17b**, **US-17c** | `RN003` | Visualizar composição via interface do Catálogo; Tratar indisponibilidade da interface do Catálogo | `P09` |
| **US-18** | `RN004` | Ocultar decks favoritos no perfil público sem perder lista; Reexibir decks favoritos no perfil público | `P06`, `P07` |
| **US-19**, **US-19b** | `RN002`, `RN005` | Deck tornado inativo não fica disponível para novas escolhas; Rejeitar gestão de decks favoritos de outro usuário | `P07`, `P08` |

### 3.3 `comunidade / F003` — Avaliação de Cartas (Detalhamento Etapa 3.4)

> [!NOTE]
> Detalhamento operacional da **Etapa 3.4 (`comunidade / F003 — Avaliação de cartas`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`), ao catálogo unificado (`/catalogo` e `/catalogo/:produtoId`, com aliases/redirects `/comunidade/avaliacoes` e `/comunidade/avaliacoes/:produtoId`), ao desacoplamento total de `dominio-loja` via projeção local **`CompraVerificada`** (`CVE_COMPRA_VERIFICADA`), ao padrão GoF exclusivo **`Proxy`** (`AvaliacaoElegibilidadeProxy`, **zero `Observer`** inclusive na invalidação por reembolso da `RN005`), ao contrato **`https://optcgapi.com`** e aos **16 cenários BDD** de [avaliacao-de-cartas.feature](../../tcghub/dominio-comunidade/src/test/resources/features/avaliacao-de-cartas.feature).

```mermaid
flowchart LR
    R1["1. Consultar Cartas e Resumo de Avaliacoes (/catalogo e /catalogo/:produtoId)"] --> R2["2. Verificar Elegibilidade via CompraVerificada e Proxy"]
    R2 --> R3["3. Registrar Avaliacao (Nota 1-5 + Comentario Opcional)"]
    R3 --> R4["4. Exibir Selo Compra Verificada e Distribuicao 5★-1★"]
    R4 --> R5["5. Reavaliar ou Cancelar Edicao Preservando Estado"]
    R5 --> R6["6. Invalidar Avaliacao e Recalcular Media apos Reembolso"]
```

| Atividade | Fatia 1 — Escrita: Avaliar e Reavaliar (`P13`, `P14`) | Fatia 2 — Elegibilidade Proxy e Selo (`P10`, `P11`, `P12`) | Fatia 3 — Média Comunitária, Reembolso e Segurança (`P12`, `P14`) |
| :--- | :--- | :--- | :--- |
| **Catálogo de Cartas e Avaliações** | **US-20**: Como comprador elegível, quero acessar `/catalogo` e `/catalogo/:produtoId` (ou os aliases `/comunidade/avaliacoes*`) e registrar avaliação com **nota inteira de 1 a 5** (`NotaAvaliacao`) e comentário opcional (`RN001`, `RN003`).<br>**US-21**: Como comprador que já avaliou a carta, quero abrir `Editar Minha Avaliação` e atualizar nota ou comentário de forma idempotente (sem duplicar minha contagem na média) ou clicar em `Cancelar` preservando integralmente a versão anterior (`RN002`, `RN003`). | **US-22**: Como sistema, quero interceptar inclusão e edição via **`AvaliacaoElegibilidadeProxy`** sobre a projeção local `CompraVerificada` (`CVE_COMPRA_VERIFICADA`), permitindo avaliar apenas quem possui ao menos um **pedido pago e não reembolsado** (`CVE_PAGA = true`, `CVE_REEMBOLSADA = false`) — rejeitando sem compra, pagamento pendente ou único pedido reembolsado (`RN001`).<br>**US-23**: Como visitante, quero visualizar o selo **`Compra Verificada`** (`AVA_COMPRA_VERIFICADA = true`) em todas as avaliações válidas exibidas na comunidade (`RN006`). | **US-24**: Como visitante ou usuário, quero consultar o resumo de avaliações de qualquer carta (`ResumoAvaliacoesProduto`), exibindo média aritmética com 1 casa decimal (ou `0.0` quando vazia), contagem de avaliações válidas e histograma de distribuição `5★–1★` (`RN004`).<br>**US-25**: Como sistema, quero que o reembolso do **único** pedido válido marque a avaliação como inválida (`AVA_VALIDA = false`) e recalcule a média/contagem (mantendo válida caso haja outra compra elegível), e quero bloquear qualquer edição de avaliação pertencente a outro usuário (`RN002`, `RN005`). |

#### Rastreabilidade Completa da Etapa 3.4 ↔ Regras de Negócio ↔ Cenários BDD (16/16)

| História | Regras (`comunidade/F003`) | Cenários de `avaliacao-de-cartas.feature` (16/16) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-20** | `RN001`, `RN003`, `RN006` | Registrar avaliação por comprador com pedido pago e não reembolsado; Registrar avaliação sem comentário opcional; Registrar avaliação com nota mínima válida 1; Rejeitar nota menor que 1; Rejeitar nota maior que 5 | `P10`, `P11`, `P13` (`/catalogo`, `/catalogo/:produtoId`) |
| **US-21** | `RN002`, `RN003` | Reavaliar uma carta atualiza a nota existente sem duplicar a contagem; Cancelar edição da avaliação preserva a nota e o comentário anteriores; Não é possível atualizar a avaliação de outro usuário | `P10`, `P14` (`/catalogo/:produtoId`) |
| **US-22**, **US-23** | `RN001`, `RN006` | Rejeitar avaliação sem compra; Rejeitar com pedido ainda não pago; Rejeitar quando o único pedido foi reembolsado; Permitir quando há um pedido reembolsado e outro pago não reembolsado | `P12`, `P13` (`/catalogo/:produtoId`) |
| **US-24** | `RN004`, `RN006` | Consultar média e contagem de avaliações da carta no catálogo (com selo compra verificada); Consultar resumo de uma carta ainda sem avaliações (`0.0` e `0`) | `P11`, `P12` (`/catalogo`, `/catalogo/:produtoId`) |
| **US-25** | `RN005` | Reembolso do único pedido válido invalida a avaliação e recalcula a média; Reembolso de apenas um pedido mantém a avaliação válida se houver outra compra elegível | `P12`, `P14` (`/catalogo/:produtoId`) |

### 3.4 `adm / F001` e `comunidade / F004` — Abertura Preferida do Anime One Piece (Detalhamento Etapa 3.3)

> [!NOTE]
> Detalhamento operacional da **Etapa 3.3 (`adm / F001` + `comunidade / F004`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`), ao grafo acíclico **`comunidade → adm`** (SPI em `dominio-adm` implementada em `infraestrutura`, zero ciclo), ao padrão GoF exclusivo **`Proxy`** (`AberturaPreferidaPrivacidadeProxy` e `AnimeThemesCatalogoProxy`, **zero `Observer`**), ao contrato oficial **`https://api.animethemes.moe`** (`/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos,images`) e aos **35 cenários BDD** (**19** em [abertura.feature](../../tcghub/dominio-adm/src/test/resources/features/abertura.feature) + **16** em [abertura-preferida.feature](../../tcghub/dominio-comunidade/src/test/resources/features/abertura-preferida.feature)).

```mermaid
flowchart LR
    O1["1. Administrar Base Canonica de Aberturas (/adm/aberturas)"] --> O2["2. Controlar Ciclo de Vida (Ativar, Inativar, Excluir sem Vinculo)"]
    O2 --> O3["3. Explorar Aberturas Ativas e Buscar por Nome/Artista (/comunidade/aberturas)"]
    O3 --> O4["4. Escolher ou Substituir Abertura Preferida Unica"]
    O4 --> O5["5. Consultar Ranking Top 5 e Detalhes (Video + Amigos)"]
    O5 --> O6["6. Controlar Visibilidade Publica via Proxy no Perfil"]
```

| Atividade | Fatia 1 — Base Administrativa (`adm / F001`) | Fatia 2 — Escolha, Detalhes e Ranking (`comunidade / F004`) | Fatia 3 — Privacidade Proxy, Inativação e Segurança |
| :--- | :--- | :--- | :--- |
| **Gestão Admin (`P15`, `P16`)** | **US-26**: Como administrador, quero cadastrar aberturas (`número > 0`, `nome`, `artista`, `episódios`, `imagem`, `vídeo`, `status` ativa ou inativa) em `/adm/aberturas` com campos compatíveis com `api.animethemes.moe` (via `AnimeThemesCatalogoProxy`), prévia da imagem e validação de número único (`RN001`, `RN003`).<br>**US-27**: Como administrador, quero consultar por número, pesquisar por número/nome, filtrar por status (`Todas`, `Ativas`, `Inativas`) e editar dados/número (rejeitando número duplicado ou inexistente) (`RN001`, `RN003`). | **US-28**: Como administrador, quero **inativar e reativar** aberturas sem apagar escolhas existentes na comunidade (`RN004`, `RN005`).<br>**US-29**: Como administrador, quero **excluir fisicamente** uma abertura apenas quando ela nunca foi escolhida por nenhum usuário; caso já possua escolhas em `APR_ABERTURA_PREFERIDA`, o sistema rejeita a exclusão e orienta usar a inativação (`RN006`). | **US-30**: Como sistema, quero restringir o painel `/adm/aberturas` e todas as operações de escrita (`cadastrar`, `editar`, `inativar`, `reativar`, `excluir`) exclusivamente a usuários com autorização `ADMINISTRADOR`, rejeitando terceiros (`RN002`). |
| **Escolha, Ranking e Perfil (`P17`, `P18`, `P01`)** | **US-31**: Como usuário, quero acessar `/comunidade/aberturas` para listar apenas aberturas **ativas** (com contagem de amigos que escolheram cada uma), pesquisar por nome/artista e **escolher ou substituir** minha única abertura preferida (`RN001`, `RN002`, `RN005`).<br>**US-32**: Como usuário, quero consultar o **Ranking Top 5 da Comunidade** com quantidade de votos e percentual sobre o total geral — exibindo lista vazia e `0` quando não há escolhas (`RN004`). | **US-33**: Como usuário, quero abrir os detalhes de uma abertura (modal `OpeningDetailsModal` em `/comunidade/aberturas` e `/comunidade/perfil`) vendo artista, episódios, posição no ranking, player/link oficial de vídeo (`AnimeThemes`) e amigos com a mesma preferência (`RN004`, `RN005`).<br>**US-34**: Como usuário cuja abertura escolhida foi inativada no `adm`, quero manter minha escolha salva no perfil (bloqueando apenas novas escolhas por outros usuários) e poder substituí-la por outra abertura ativa (`RN006`). | **US-35**: Como usuário, quero **ocultar ou reexibir** minha abertura preferida no perfil público (`/comunidade/perfil` e `/comunidade/aberturas`) mediado pelo **`AberturaPreferidaPrivacidadeProxy`**, mantendo a escolha salva e contabilizada anonimamente no Top 5 sem expor meu nome (`RN003`, `RN004`).<br>**US-36**: Como amigo visitante em `/comunidade/perfil/:id`, quero ver o selo de correspondência quando compartilhamos a mesma abertura preferida pública — sem nunca expor a abertura ou correspondência quando o amigo a ocultou (`RN003`, `RN005`). |

#### Rastreabilidade Completa da Etapa 3.3 ↔ Regras de Negócio ↔ Cenários BDD (35/35)

| História | Subdomínio / Regras | Cenários BDD Cobertos | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-26**, **US-27** | `adm/F001`: `RN001`, `RN003` | `abertura.feature` (`10` cenários): Cadastrar ativa; Cadastrar inativa; Rejeitar número já existente; Rejeitar número inválido/dados vazios; Consultar por número; Rejeitar consulta inexistente; Filtrar por status; Editar dados; Rejeitar edição inexistente; Rejeitar alteração para número duplicado | `P15`, `P16` (`/adm/aberturas`) |
| **US-28**, **US-29** | `adm/F001`: `RN004`, `RN005`, `RN006` | `abertura.feature` (`5` cenários): Inativar abertura existente; Reativar abertura inativa; Rejeitar inativação inexistente; Excluir abertura nunca escolhida; Rejeitar exclusão de abertura já escolhida | `P15` (`/adm/aberturas`) |
| **US-30** | `adm/F001`: `RN002` | `abertura.feature` (`4` cenários): Rejeitar cadastro sem admin; Rejeitar edição sem admin; Rejeitar inativação sem admin; Rejeitar exclusão sem admin | `P15`, `P16` (`/adm/aberturas`) |
| **US-31**, **US-34** | `comunidade/F004`: `RN001`, `RN002`, `RN006` | `abertura-preferida.feature` (`8` cenários): Listar apenas ativas com contagem de amigos; Pesquisar por nome/artista; Escolher ativa; Rejeitar inativa; Rejeitar inexistente; Substituir por outra ativa; Manter escolha quando inativada bloqueando novas; Substituir abertura inativada por outra ativa | `P17` (`/comunidade/aberturas`) |
| **US-32**, **US-33** | `comunidade/F004`: `RN004`, `RN005` | `abertura-preferida.feature` (`3` cenários): Consultar Ranking Top 5 com percentuais e ocultas contabilizadas; Consultar ranking vazio (`0`); Consultar detalhes com posição e amigos | `P17`, `P18` (`/comunidade/aberturas`) |
| **US-35**, **US-36** | `comunidade/F004`: `RN003`, `RN005` | `abertura-preferida.feature` (`5` cenários): Ocultar do perfil público sem perder escolha; Reexibir no perfil público; Indicar correspondência no perfil do amigo; Não indicar quando diferente; Não expor correspondência quando amigo ocultou | `P01`, `P17`, `P18` (`/comunidade/perfil`, `/comunidade/perfil/:id`, `/comunidade/aberturas`) |

### 3.5 `comunidade / F005` — Minha Coleção (Detalhamento Etapa `R1` — Ricardo Freitas)

> [!NOTE]
> Detalhamento operacional da **Etapa `R1` (`comunidade / F005 — Minha coleção`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`, zero Bootstrap/Angular), ao padrão GoF exclusivo **`Observer`** (`ColecaoPessoalObserver`, **zero `Proxy`** nos pacotes de Ricardo), ao grafo acíclico **`comunidade → adm → compartilhado`**, à integração real de `IColecaoCartaConsulta` (com `ICatalogoCartaConsulta` para metadados globais `https://optcgapi.com`), aos protótipos oficiais **`R-P15`** (`image15.png`) e **`R-P16`** (`image16.png`) e aos **9 cenários BDD** de [minha-colecao.feature](../../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature).

```mermaid
flowchart LR
    C1["1. Buscar Carta no Catalogo optcgapi.com (/comunidade/colecao)"] --> C2["2. Cadastrar ou Consolidar Exemplar (Carta + Idioma + Condicao)"]
    C2 --> C3["3. Editar Observacoes/Quantidade (Stepper 0 Remove)"]
    C3 --> C4["4. Acompanhar Progresso por Colecao (COUNT DISTINCT)"]
    C4 --> C5["5. Calcular Valuation Estimado via Observer (Sinalizar Parcial)"]
    C5 --> C6["6. Configurar Resumo Publico e Consultar Posse na Wishlist"]
```

| Atividade | Fatia 1 — Escrita, Consolidação e Edição (`R-P15`, `R-P16`) | Fatia 2 — Progresso, Valuation e `Observer` (`R-P16`, `R-P15`) | Fatia 3 — Privacidade Pública e Posse Wishlist (`R-P16`, `ProfilePage.tsx`) |
| :--- | :--- | :--- | :--- |
| **Acervo Pessoal (`/comunidade/colecao`)** | **US-37**: Como usuário autenticado, quero abrir o modal **`Adicionar Carta à Coleção`** (`R-P15`), buscar cartas do catálogo (`optcgapi.com` via `Auto-completar`), selecionar coleção, carta, idioma, condição, quantidade inteira positiva (`> 0`) e observações opcionais para registrar cartas no meu binder — rejeitando quantidade `<= 0` (`RN001`, `RN002`).<br>**US-38**: Como usuário, quero que ao adicionar novamente uma carta com o **mesmo idioma e condição**, o sistema **consolide** somando as quantidades em um único registro, mantendo combinações com idioma ou condição diferentes separadas (`RN003`). | **US-40**: Como colecionador, quero acompanhar o **Progresso por Coleção** (`ProgressoColecao` por `ColecaoIdentificador`) contando apenas cartas **distintas** possuídas sobre o total catalogado (`(COUNT DISTINCT carta / totalCatalogado) × 100`), sem inflar o percentual por cópias extras ou múltiplos idiomas/condições (`RN004`).<br>**US-41**: Como colecionador, quero visualizar o **Valuation Estimado** (`Valuation`) multiplicando quantidades pela `CotacaoReferencia` por `(carta, idioma, condicao)` com atualização reativa via **`ColecaoPessoalObserver`** — e ser explicitamente informado com **valuation parcial** / rótulo **`Sem cotação`** quando faltar cotação, sem atribuir valor zero (`RN005`). | **US-42**: Como proprietário, quero ativar/desativar o toggle **`Resumo no Perfil Público`** (`resumoPublico`, padrão `false`) para que visitantes em `/comunidade/perfil/:id` vejam apenas progresso e valuation autorizado (`CollectionSummaryProfileCard`), mantendo a listagem detalhada de cartas e minhas observações estritamente privadas (`RN006`). |
| **Manutenção e Integração (`Wishlist` & `Perfil`)** | **US-39**: Como usuário, quero editar quantidade e observações de um item existente (ou reduzir pelo stepper `- / +` até **`0`**) para atualizar meu binder ou remover automaticamente o registro ao zerar a quantidade, rejeitando quantidades negativas (`-1`) (`RN001`, `RN002`). | — | **US-43**: Como usuário adicionando cartas à Wishlist (e ao fixar destaques em `F001`), quero que o sistema consulte a soma total de exemplares possuídos na `Coleção Pessoal` (`AvisoPosseColecao` / `IColecaoCartaConsulta` real), exibindo aviso informativo não bloqueante quando já possuir cópias (`RN007`) e sem aviso quando tiver `0`. |

#### Rastreabilidade Completa da Etapa `R1` ↔ Regras de Negócio ↔ Cenários BDD (9/9)

| História | Regras (`comunidade/F005`) | Cenários de `minha-colecao.feature` (9/9) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-37**, **US-39** | `RN001`, `RN002` | `Cadastrar, consultar, editar e remover carta na coleção pessoal`; `Não é possível cadastrar carta na coleção com quantidade zero ou negativa` | `R-P15`, `R-P16` (`/comunidade/colecao`) |
| **US-39** | `RN002` | `Remover automaticamente o item ao reduzir a quantidade para zero`; `Não é possível alterar a quantidade de um item da coleção para valor negativo` | `R-P16` (stepper `- / +` e edição) |
| **US-38** | `RN003` | `Consolidar quantidade ao adicionar novamente carta com mesmo idioma e condição e separar combinações distintas` | `R-P15`, `R-P16` (banner de consolidação) |
| **US-40** | `RN004` | `Calcular progresso por coleção contando apenas cartas distintas independentemente de cópias, idiomas e condições` | `R-P16` (`CollectionProgressCards`) |
| **US-41** | `RN005` | `Calcular valuation estimado com cotação por idioma e condição e sinalizar ausência de cotação` | `R-P15`, `R-P16` (badge parcial + `"Sem cotação"`) |
| **US-42** | `RN006` | `Controlar a exibição do resumo da coleção no perfil público sem expor a listagem detalhada` | `R-P16` + `ProfilePage.tsx` (`CollectionSummaryProfileCard`) |
| **US-43** | `RN007` | `Exibir aviso informativo na wishlist com a soma de cópias já possuídas sem impedir o cadastro` | `R-P16` / consulta SPI `GET .../posse/{cartaId}` |

### 3.6 `loja / F001` — Comprar Produto (Detalhamento Etapa `R2` — Ricardo Freitas)

> [!NOTE]
> Detalhamento operacional da **Etapa `R2` (`loja / F001 — Comprar produto`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`, `tokens.css`, zero Bootstrap/Angular), ao padrão GoF exclusivo **`Observer`** (`PedidoEventoObserver` e `DisponibilidadeEstoqueObserver`, **zero `Proxy`** nos pacotes de Ricardo), ao grafo acíclico **`loja → comunidade → adm → compartilhado`**, à ponte desacoplada para `CompraVerificada` (`F003`), aos protótipos oficiais **`R-P01`–`R-P09`** (`image1.png`–`image9.png` de `TCGHub_Funcionalidades_Ricardo.docx`, excluindo Boleto e Escrow conforme nota de escopo) e aos **21 cenários BDD** de [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature).

```mermaid
flowchart LR
    L1["1. Explorar Catalogo e Variantes (R-P01, R-P02)"] --> L2["2. Gerenciar Carrinho sem Reserva (R-P02, R-P03)"]
    L2 --> L3["3. Calcular Frete e Escolher/Salvar Endereco (R-P03, R-P04, R-P05)"]
    L3 --> L4["4. Finalizar Pedido Pendente (Reserva 30 min) e Pagar PIX/Cartao (R-P03, R-P06, R-P07)"]
    L4 --> L5["5. Acompanhar Pedidos, Rastreamento e Conciliacao (R-P08, R-P09)"]
```

| Atividade | Fatia 1 — Núcleo MVP (Escrita + Leitura) | Fatia 2 — Regras de Pagamento, Retentativa e Expiração | Fatia 3 — Conciliação, Privacidade e Integração `CompraVerificada` |
| :--- | :--- | :--- | :--- |
| **Explorar Catálogo (`R-P01`, `R-P02`)** | **US-44**: Como cliente ou visitante, quero navegar em `/catalogo` (alias `/loja/catalogo`) filtrando produtos ativos por coleção (`OP-01`), cor (`Vermelho`), raridade (`SR`), tipo (`Character`) e faixa de preço (`10.00`–`100.00`) para localizar ofertas disponíveis (`RN001`, `R-P01`).<br>**US-45**: Como cliente ou visitante, quero abrir `/catalogo/:produtoId` (alias `/loja/produtos/:produtoId`) para comparar variantes de condição (`Near Mint` vs. `Played`) com preço, estoque disponível (`total - reservada`) e simulação prévia de frete (`RN001`, `RN003`, `R-P02`). | — | — |
| **Gerenciar Carrinho (`R-P02`, `R-P03`)** | **US-46**: Como cliente, quero adicionar produtos ao carrinho consolidando automaticamente itens iguais em um único `ItemCarrinho`, alterar quantidades e remover itens sem reservar estoque nem congelar preço (`RN001`, `R-P02`, `R-P03`). | **US-47**: Como sistema, quero rejeitar adições ou atualizações no carrinho com quantidade `<= 0` ou superior ao estoque disponível (`total - reservado`) (`RN001`, `R-P02`, `R-P03`). | — |
| **Calcular Frete & Endereço (`R-P03`, `R-P04`, `R-P05`)** | **US-48**: Como cliente, quero simular e selecionar `PAC` ou `SEDEX` informando CEP e considerando o peso total do carrinho via `TarifaFrete` — rejeitando CEP/peso sem tarifa aplicável (`RN003`, `R-P02`, `R-P03`).<br>**US-49**: Como cliente, quero selecionar um endereço salvo (`R-P04`) ou cadastrar um novo endereço (`R-P05`) no checkout, garantindo que um snapshot imutável (`EnderecoEntrega`) seja salvo no pedido (`RN005`). | **US-50**: Como sistema, quero preservar integralmente os dados de `EnderecoEntrega` no pedido já criado mesmo quando o cliente alterar seu endereço cadastrado posteriormente (`RN005`, `R-P03`, `R-P04`). | — |
| **Finalizar Pedido & Pagar (`R-P03`, `R-P06`, `R-P07`)** | **US-51**: Como cliente, quero escolher entre `PIX` (5% de desconto **exclusivamente sobre o subtotal**, nunca sobre o frete) e `CARTAO` (0% desconto) com recálculo dinâmico de totais (`RN004`) e confirmar o pedido `PENDENTE`, congelando preços em `ItemPedido` e reservando estoque por **30 minutos** (`RN002`, `R-P03`).<br>**US-52**: Como cliente/sistema, quero que a confirmação válida do pagamento marque o pedido como `PAGO` (`pagoEm`), efetive a tentativa e a reserva de estoque de forma **idempotente** sem duplicar a baixa de estoque (`RN006`, `R-P06`). | **US-53**: Como cliente, quero que uma tentativa recusada registre `RECUSADA` sem cancelar o pedido imediatamente, permitindo novas tentativas (inclusive trocando `CARTAO` ↔ `PIX` com recálculo do valor) dentro dos **30 minutos originais** de `expiraEm` (`RN007`, `R-P07`).<br>**US-54**: Como sistema, quero cancelar pedidos não pagos após `30` minutos (`CANCELADO`), liberar suas reservas de estoque (`LIBERADA`) via `DisponibilidadeEstoqueObserver` e rejeitar novas tentativas após a expiração (`RN008`, `R-P07`). | **US-55**: Como sistema, quero invalidar (`INVALIDADA`) a tentativa anterior ao criar nova tentativa e encaminhar confirmações tardias (tentativa invalidada ou pedido já `CANCELADO`) ou com valor divergente para `ConciliacaoPagamento` / estorno, sem jamais aprovar ou reativar o pedido automaticamente (`RN010`, `R-P06`, `R-P07`).<br>**US-56**: Como sistema, quero publicar via `PedidoEventoObserver` a aprovação e o reembolso de pedido para atualizar a projeção `CompraVerificada` (`F003`) em `infraestrutura.loja` sem colocar `Observer` nos pacotes de Lucas. |
| **Acompanhar Pedido/Conciliação (`R-P08`, `R-P09`)** | **US-57**: Como cliente autenticado, quero consultar meu histórico em `/pedidos` (`R-P08`, alias `/loja/pedidos`) e abrir os detalhes em `/pedidos/:pedidoId` (`R-P09`, alias `/loja/pedidos/:pedidoId`) para acompanhar itens congelados, valores, linha do tempo (`EventoPedido`) e rastreamento de entrega (`Envio.codigo_rastreio`, ex.: `BR123456789`) (`RN009`). | — | **US-58**: Como sistema, quero garantir privacidade estrita (`RN009`), listando apenas pedidos do próprio usuário autenticado e rejeitando com falta de autorização qualquer tentativa de consultar detalhes ou rastreamento de pedido de terceiro (`R-P08`, `R-P09`). |

#### Rastreabilidade Completa da Etapa `R2` ↔ Regras de Negócio ↔ Cenários BDD (21/21)

| História | Regras (`loja / R2`) | Cenários de `comprar-produto.feature` (21/21) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-44**, **US-45** | `RF Catálogo`, `RN001` | `Consultar catálogo filtrando produtos por coleção, cor, raridade, tipo e faixa de preço` (linhas `14–17`); `Consultar detalhes de variantes distintas de uma mesma carta` (linhas `19–22`) | `R-P01`, `R-P02` (`/catalogo`, `/catalogo/:produtoId`) |
| **US-46**, **US-47** | `RF Carrinho`, `RN001` | `Adicionar produto ao carrinho sem reservar estoque` (linhas `24–30`); `Consolidar quantidade ao adicionar novamente o mesmo produto ao carrinho` (linhas `32–37`); `Alterar quantidade e remover produto do carrinho` (linhas `39–45`); `Não é possível adicionar ao carrinho produto com quantidade zero ou negativa` (linhas `49–55`); `Não é possível adicionar ao carrinho ou criar pedido com quantidade superior ao estoque disponível` (linhas `57–61`) | `R-P02`, `R-P03` (`/catalogo/:produtoId`, `/carrinho`) |
| **US-51** | `RN002` | `Criar pedido pendente reservando estoque por 30 minutos` (linhas `65–72`); `Impedir que outro cliente compre unidades já reservadas em pedido pendente` (linhas `74–79`) | `R-P03` (`/checkout`) |
| **US-45**, **US-48** | `RN003` | `Calcular frete pela tabela de tarifas considerando CEP, peso total e modalidade PAC ou Sedex` (linhas `83–91`); `Não é possível calcular frete para CEP ou peso sem tarifa aplicável` (linhas `93–97`) | `R-P02`, `R-P03` (`/catalogo/:produtoId`, `/checkout`) |
| **US-51** | `RN004` | `Calcular total do pedido no cartão e aplicar 5 por cento de desconto apenas sobre o subtotal no PIX` (linhas `101–110`) | `R-P03`, `R-P06` (`/checkout`) |
| **US-49**, **US-50** | `RN005` | `Preservar os dados do endereço de entrega do pedido mesmo após alteração cadastral do cliente` (linhas `114–119`) | `R-P03`, `R-P04`, `R-P05` (`/checkout` + modais) |
| **US-52**, **US-56** | `RN006` | `Aprovar pagamento dentro do prazo efetivando a venda sem duplicar a baixa de estoque` (linhas `123–133`) | `R-P06`, `R-P09` (`/checkout`, `/pedidos/:pedidoId`) |
| **US-53**, **US-54** | `RN007`, `RN008` | `Permitir nova tentativa de pagamento inclusive trocando de método sem reiniciar o prazo de 30 minutos` (linhas `137–145`); `Cancelar pedido expirado após 30 minutos liberando as reservas de estoque` (linhas `147–154`); `Não é possível iniciar nova tentativa de pagamento após a expiração do pedido` (linhas `156–160`) | `R-P06`, `R-P07` (`/checkout`) |
| **US-55** | `RN010` | `Invalidar tentativa anterior ao criar nova tentativa e encaminhar pagamento tardio para conciliação` (linhas `164–171`); `Encaminhar para conciliação pagamento com valor divergente do autorizado` (linhas `173–176`); `Encaminhar para conciliação pagamento tardio referente a pedido já cancelado` (linhas `178–181`) | `R-P06`, `R-P07`, `R-P09` (`/checkout`, `/pedidos/:pedidoId`) |
| **US-57**, **US-58** | `RN009`, `RF Pedidos` | `Consultar somente os próprios pedidos e acompanhar rastreamento da entrega` (linhas `185–194`) | `R-P08`, `R-P09` (`/pedidos`, `/pedidos/:pedidoId`) |

### 3.7 `loja / F002` — Recomendação de Cartas (Detalhamento Etapa `R3` — Ricardo Freitas)

> [!NOTE]
> Detalhamento operacional da **Etapa `R3` (`loja / F002 — Recomendação de cartas`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`, `tokens.css`, zero Bootstrap/Angular), ao padrão GoF exclusivo **`Observer`** (`RecomendacaoPerfilObserver` conectado ao `PedidoEventoObserver` em `LojaInfraConfiguracao`), ao grafo acíclico **`loja → comunidade → adm → compartilhado`**, à especificação [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) (`RF001`–`RF007`, `RN001`–`RN007`), ao protótipo oficial **`R-P10`** (`Protótipo 10 — Aba de recomendações` / `image10.png` de `TCGHub_Funcionalidades_Ricardo.docx`, com **exclusão explícita** de `Compatíveis com seu Deck`, `Tenho Interesse` / `R4 Wishlist` e itens selados sem `Carta`) e aos **10 cenários BDD** de [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature).

```mermaid
flowchart LR
    R3_1["1. Configurar Preferencias Personalizadas (RF001 / RN002)"] --> R3_2["2. Consolidar Perfil Pago via Observer Idempotente (RF002 / RN001, RN007)"]
    R3_2 --> R3_3["3. Calcular Compatibilidade 40% H / 60% P + Penalizacao -0.10 (RF003, RF004 / RN003, RN004)"]
    R3_3 --> R3_4["4. Filtrar Disponiveis, Garantir Unicidade ou Fallback Popular (RF005, RF006 / RN005, RN006)"]
    R3_4 --> R3_5["5. Exibir R-P10 e Adicionar ao Carrinho com Revalidacao ao Vivo (RF005, RF007 / RN005)"]
```

| Atividade | Fatia 1 — Preferências e Fallback Popular (`R-P10`) | Fatia 2 — Motor de Compatibilidade & Penalização (`R-P10`) | Fatia 3 — Disponibilidade ao Vivo & `Observer` Idempotente |
| :--- | :--- | :--- | :--- |
| **Preferências & Populares (`RF001`, `RF006`)** | **US-59**: Como cliente autenticado, quero cadastrar, consultar, alterar e remover minhas preferências (`coleções`, `cores`, `tipos`, `raridades` múltiplos e `FaixaPreco` opcional) no modal `Personalizar Recomendações` (`/loja/recomendacoes`) (`RF001`, `RN002`).<br>**US-60**: Como sistema, quero rejeitar `FaixaPreco` negativa ou invertida (`minimo > maximo`, HTTP `422`) preservando as preferências válidas existentes (`RF001`, `RN002`). | **US-61**: Como cliente sem histórico de compras pagas e sem preferências cadastradas, quero visualizar a lista manual de `CartaPopular` ativa ordenada por `posicao` (omitindo itens indisponíveis) como fallback automático na aba `Para Você` e na aba dedicada `Populares` (`RF006`, `RN005`, `RN006`). | — |
| **Motor de Compatibilidade & Penalização (`RF003`, `RF004`)** | — | **US-62**: Como cliente autenticado, quero visualizar em `/loja/recomendacoes` recomendações ordenadas por compatibilidade combinando `40% H + 60% P` (ou `100%` da única fonte existente) com pesos `30/25/15/15/15`, excluindo atributos não informados da normalização de `P`, usando lógica `OU`, limitando multicoloridas a `25%` e inspecionando os subescores em `Por quê?` (`RF003`, `RN001`, `RN003`).<br>**US-63**: Como cliente autenticado, quero que cartas já compradas permaneçam elegíveis com redução fixa de `0,10` (piso `0,00`, independente da quantidade) e que cada `Carta` apareça uma única vez mesmo com múltiplas variantes (`RF003`, `RF004`, `RN003`, `RN004`). | — |
| **Disponibilidade & `Observer` (`RF002`, `RF005`, `RF007`)** | — | — | **US-64**: Como cliente autenticado, quero visualizar apenas cartas com variante ativa e `disponivel > 0`, e que ao clicar `+ Adicionar` (`RF007`) o sistema revalide o estoque ao vivo rejeitando (`422`) caso a última unidade tenha acabado (`RF005`, `RN005`).<br>**US-65**: Como sistema, quero atualizar `PerfilConsumoCarta` via `RecomendacaoPerfilObserver` apenas em pagamento aprovado (`PAGO`), ignorar `PENDENTE`, reverter quantidades em reembolso confirmado e deduplicar eventos repetidos via `EventoPerfilRecomendacao` (`RF002`, `RN001`, `RN007`). |

#### Rastreabilidade Completa da Etapa `R3` ↔ Requisitos (`RF001`–`RF007`) ↔ Regras (`RN001`–`RN007`) ↔ Cenários BDD (10/10)

| História | Requisitos / Regras (`loja / F002`) | Cenários de `recomendacao-de-cartas.feature` (10/10) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-59** | `RF001`, `RN002` | `Cadastrar, consultar, alterar e remover preferências personalizadas de recomendação` (linhas `13–20`) | `R-P10` (`/loja/recomendacoes`, modal `Personalizar Recomendações`) |
| **US-60** | `RF001`, `RN002` | `Não é possível cadastrar faixa de preço inválida nas preferências` (linhas `22–27`) | `R-P10` (validação `FaixaPreco` no modal) |
| **US-61** | `RF006`, `RN005`, `RN006` | `Exibir cartas populares disponíveis quando não há histórico nem preferências` (linhas `31–38`) | `R-P10` (fallback `Para Você` + aba `Populares`) |
| **US-62** | `RF003`, `RN001`, `RN003` | `Calcular recomendações combinando 40 por cento histórico e 60 por cento preferências com pesos por atributo` (linhas `42–51`); `Utilizar 100 por cento da fonte existente quando apenas histórico ou apenas preferências existirem` (linhas `53–58`); `Pontuar carta multicolorida e múltiplas preferências sem duplicar pontuação artificialmente` (linhas `76–80`) | `R-P10` (`/loja/recomendacoes` + painel `Por quê?`) |
| **US-63** | `RF003`, `RF004`, `RN003`, `RN004`, `RN005` | `Exibir cada carta apenas uma vez mesmo com múltiplas variantes de produto e filtrar indisponíveis` (linhas `60–67`); `Penalizar cartas já compradas em 10 pontos percentuais sem gerar pontuação negativa` (linhas `84–91`) | `R-P10` (`/loja/recomendacoes`, grid + badge `-0,10`) |
| **US-64** | `RF005`, `RF007`, `RN005` | `Revalidar disponibilidade ao tentar adicionar carta recomendada cujo estoque acabou` (linhas `69–74`) | `R-P10` (CTA `+ Adicionar` + erro `422` ao vivo) |
| **US-65** | `RF002`, `RN001`, `RN007` | `Atualizar perfil de consumo apenas em pagamento aprovado e reverter em reembolso sem duplicar eventos` (linhas `95–107`) | `R-P10` (cards de insight atualizados via `RecomendacaoPerfilObserver`) |

### 3.8 `loja / F003` — Wishlist (Detalhamento Etapa `R4` — Ricardo Freitas)

> [!NOTE]
> Detalhamento operacional da **Etapa `R4` (`loja / F003 — Wishlist`)** alinhado ao frontend standalone `/frontend/` (Design System Stitch *Nautical Blue & White Marketplace*, `projects/18247718655827442438`, `tokens.css`, zero Bootstrap/Angular), ao padrão GoF exclusivo **`Observer`** (`WishlistAlertaObserver` conectado a `PedidoEventoObserver` e aos eventos de alteração de preço/disponibilidade em `LojaInfraConfiguracao`, **zero `Proxy`**), ao grafo acíclico **`loja → comunidade → adm → compartilhado`**, à integração `R1 RN007` (`ColecaoPessoalServico` / `AvisoPosseColecao`), aos protótipos oficiais **`R-P11`–`R-P14`** (`image11.png`–`image14.png` de `TCGHub_Funcionalidades_Ricardo.docx`, com exclusão explícita de Escrow e Boleto) e aos **11 cenários BDD** de [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature).

```mermaid
flowchart LR
    W1["1. Adicionar, Editar e Remover Itens + Aviso R1 RN007 (/loja/wishlist)"] --> W2["2. Controlar Privacidade Padrao, Token Publico e Revogacao (RN003)"]
    W2 --> W3["3. Receber Alertas de Preco e Reposicao via Observer com Histerese (RN005, RN006, RN011)"]
    W3 --> W4["4. Visitante Acessa Wishlist Compartilhada (/loja/wishlist/publica/:token)"]
    W4 --> W5["5. Comprar Presente Validando Endereco, Limite e Sigilo (RN007, RN008, RN009)"]
    W5 --> W6["6. Ciclo ReservaPresente: RESERVADA -> LIBERADA ou ADQUIRIDA (RN010)"]
```

| Atividade | Fatia 1 — CRUD, Posse `R1` e Token de Privacidade (`R-P11`, `R-P12`) | Fatia 2 — Disponibilidade e Alertas Reativos `Observer` (`R-P11`, `R-P13`) | Fatia 3 — Wishlist Pública, Presente e Reservas (`R-P14`) |
| :--- | :--- | :--- | :--- |
| **Gestão da Wishlist (`/loja/wishlist`)** | **US-66**: Como colecionador autenticado, quero adicionar, consultar, editar (`quantidadeDesejada`, `precoAlvo`, flags de alerta) e remover itens da minha wishlist definindo `condicaoDesejada` e `quantidadeDesejada > 0` (`RN001`, rejeitando `<= 0`).<br>**US-67**: Como sistema, quero impedir cadastro duplicado da mesma `(carta, condicaoDesejada)` na wishlist, permitindo condições distintas para a mesma carta (`RN002`), e exibir aviso informativo não bloqueante com o total de cópias já possuídas na `Coleção Pessoal` (`R1 RN007`). | **US-69**: Como colecionador, quero visualizar todos os meus itens (inclusive os atualmente sem variante compatível ou sem estoque, sinalizados como indisponíveis — `RN004`), além de acompanhar o menor preço compatível atual e o saldo `quantidadeRestante`.<br>**US-70**: Como sistema, quero gerar `NotificacaoWishlist` (`PRECO` quando `precoAlvo >= MIN(precoAtual compatível em estoque)` e `ESTOQUE` na reposição de item indisponível) via **`WishlistAlertaObserver`** somente na transição `falso -> verdadeiro` sem spam repetido, rearmando após retorno a `falso`, permitindo ao usuário marcar alertas como lidos (`RN005`, `RN006`, `RN011`). | — |
| **Compartilhamento & Presentes (`/loja/wishlist/publica/:token`)** | **US-68**: Como colecionador, quero que minha wishlist seja **privada por padrão**, podendo habilitar compartilhamento com token único imprevisível, **rotacionar** o token ou **desabilitar** revogando imediatamente o acesso anterior — bloqueando leitura sem token e qualquer edição/remoção por visitantes (`RN003`). | — | **US-71**: Como visitante autorizado pelo token público, quero visualizar os itens desejados (inclusive indisponíveis, com botão de presente bloqueado — `RN004`), iniciar compra de presente (`TipoPedido.PRESENTE`) somente quando o dono possuir `EnderecoCliente` válido (`RN008`) e dentro do limite `SUM(RESERVADA)+SUM(ADQUIRIDA) <= quantidadeDesejada` ignorando compras pessoais do dono (`RN009`), mantendo o **endereço completo do destinatário oculto** na visualização pública, no checkout, nos detalhes do pedido e no rastreamento (`RN007`).<br>**US-72**: Como sistema, quero manter `ReservaPresente` como `RESERVADA` em falha isolada de pagamento dentro dos 30 minutos, mudar para `LIBERADA` em cancelamento/expiração (devolvendo a unidade à `quantidadeRestante`) e efetivar para `ADQUIRIDA` somente após aprovação do pagamento via `PedidoEventoObserver` → `WishlistAlertaObserver` (`RN010`). |

#### Rastreabilidade Completa da Etapa `R4` ↔ Regras (`RN001`–`RN011`, `R1 RN007`) ↔ Cenários BDD (11/11)

| História | Regras (`loja / F003` + `R1`) | Cenários de `wishlist.feature` (11/11) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-66** | `RN001` | `Adicionar, consultar, editar e remover item da wishlist` (linhas `13–23`); `Não é possível adicionar item à wishlist com quantidade desejada menor ou igual a zero` (linhas `33–36`) | `R-P11`, `R-P12`, `R-P13` (`/loja/wishlist` + modal) |
| **US-67** | `RN002`, `R1 RN007` | `Impedir cadastro duplicado da mesma carta com a mesma condição mas permitir condições distintas` (linhas `25–31`) + integração `R1 RN007` (`minha-colecao.feature`: aviso não bloqueante) | `R-P12` (modal adicionar + banner de posse) |
| **US-68** | `RN003` | `Controlar privacidade padrão, compartilhamento por token único e revogação de acesso` (linhas `40–53`) | `R-P11`, `R-P14` (toggle/rotação/revogação + visão pública) |
| **US-69** | `RN004` | `Manter item indisponível visível na wishlist porém impedir sua compra como presente` (linhas `57–63`) | `R-P11`, `R-P14` (selo indisponível + CTA bloqueado) |
| **US-70** | `RN005`, `RN006`, `RN011` | `Gerar alerta de preço considerando o menor preço compatível apenas na transição sem repetição` (linhas `67–78`); `Gerar alerta de reposição apenas na transição de indisponível para disponível sem repetição` (linhas `80–86`) | `R-P11`, `R-P13` (alertas + central `NotificacaoWishlist`) |
| **US-71** | `RN007`, `RN008`, `RN009` | `Não é possível iniciar compra de presente quando o proprietário não possui endereço válido` (linhas `90–95`); `Comprar presente pela wishlist compartilhada mantendo endereço completo do destinatário oculto` (linhas `97–104`); `Limitar reservas e presentes adquiridos à quantidade desejada ignorando compras pessoais` (linhas `108–116`) | `R-P14` + `R-P08`/`R-P09` (`/loja/wishlist/publica/:token`, checkout de presente, `/pedidos/:pedidoId`) |
| **US-72** | `RN010` | `Efetivar presente no pagamento e liberar reserva apenas no cancelamento ou expiração` (linhas `118–127`) | `R-P14` + `R-P06`/`R-P07` (checkout/status `ReservaPresente`) |

---

### 3.9 `adm / F002` — Gestão do Catálogo (Detalhamento Etapa `T1` — Thiago Medeiros)

> [!NOTE]
> Detalhamento operacional da **Etapa `T1` (`adm / F002 — Gestão do catálogo`)**. Telas de referência: [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 3 a 5 (protótipos `T-P01` a `T-P08` em `/adm/catalogo`). Plano técnico: [etapa-thiago-1-gestao-do-catalogo.md](../plans/etapa-thiago-1-gestao-do-catalogo.md). Padrão GoF exclusivo: **`Strategy`** (`IValidacaoCategoriaProdutoStrategy`).

```mermaid
flowchart LR
    T1_1["1. Manter colecoes, cartas e decks (RN001, RN002, RN008)"] --> T1_2["2. Cadastrar produto pela categoria - Strategy (RN004)"]
    T1_2 --> T1_3["3. Ajustar preco e estoque com historico (RN003, RN004)"]
    T1_3 --> T1_4["4. Esgotar, repor, ocultar e excluir com auditoria (RN005, RN006, RN007)"]
    T1_4 --> T1_5["5. Estoque movido sozinho pelos pedidos da loja (RN007)"]
```

| Atividade | Fatia 1 — Base do catálogo | Fatia 2 — Produtos e preços | Fatia 3 — Estoque auditado e integração |
| :--- | :--- | :--- | :--- |
| **Coleções, cartas e decks** | **US-73**: Como administrador, quero cadastrar, editar, listar e excluir coleções, sem poder excluir coleção com cartas ou produtos vinculados.<br>**US-74**: Como administrador, quero cadastrar cartas com código oficial único e buscá-las por código ou nome.<br>**US-75**: Como administrador, quero cadastrar decks e ter a composição validada (1 líder, 50 cartas, até 4 cópias, 10 DON!!). | — | — |
| **Produtos** | — | **US-76**: Como administrador, quero cadastrar um produto de carta avulsa, booster box ou deck em duas etapas (dados e confirmação) em `/adm/catalogo`, com estoque, preço e preço mínimo de segurança (`T-P06`, `T-P07`, `T-P08`).<br>**US-77**: Como administrador, quero listar os produtos filtrando por busca, coleção, categoria e status, com indicadores do catálogo (`T-P01`).<br>**US-78**: Como administrador, quero alterar o preço e ver o histórico de preços, sem aceitar preço abaixo do mínimo de segurança (`T-P03`). | — |
| **Estoque e visibilidade** | — | — | **US-79**: Como administrador, quero editar a quantidade em estoque e ter cada mudança registrada em um ajuste auditado (`T-P03`, `T-P02`).<br>**US-80**: Como administrador, quero esgotar um produto informando o motivo e escolhendo se o Avise-me fica habilitado, recebendo o código de auditoria (`T-P04`, `T-P05`).<br>**US-81**: Como administrador, quero repor, ocultar, reexibir e excluir produtos, sendo que um produto já vendido é ocultado em vez de apagado.<br>**US-82**: Como administrador, quero que pedidos pagos baixem o estoque e que cancelamentos, reembolsos e estornos o devolvam automaticamente. |

#### Rastreabilidade da Etapa `T1` ↔ Regras (`RN001`–`RN009`) ↔ Cenários BDD (33 cenários, 37 execuções)

| História | Regras (`adm / F002`) | Cenários de `gestao-do-catalogo.feature` (33 cenários) | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-73** | `RN008`, `RN009` | Cadastrar, editar e listar coleções · Excluir coleção sem vínculos · Bloquear exclusão com vínculos · Sem autorização de administrador | Filtro "Coleção" de `T-P01` (`/adm/catalogo`) |
| **US-74** | `RN001` | Cadastrar carta com código inédito · Código duplicado · Buscar por código ou nome | Busca "Identificador Oficial" de `T-P06` (`/adm/catalogo`) |
| **US-75** | `RN002` | Deck válido · Sem líder · Diferente de 50 cartas · Mais de 4 cópias · DON!! diferente de 10 | Seleção de deck em `T-P06` (`/adm/catalogo`) |
| **US-76** | `RN004` + Strategy | Cadastrar carta avulsa, booster box e deck · Preço zero · Estoque negativo · Ativo com estoque zero vira Esgotado | `T-P06`, `T-P07`, `T-P08` (`/adm/catalogo`) |
| **US-77** | — | Listar produtos filtrando por categoria, coleção e visibilidade · Editar dados do produto | `T-P01` (`/adm/catalogo`) |
| **US-78** | `RN003`, `RN004` | Alterar preço gera histórico e `PrecoAlterado` · Consultar histórico · Preço abaixo do mínimo | `T-P03` (`/adm/catalogo`) |
| **US-79** | `RN004`, `RN007` | Editar quantidade gera ajuste · Editar quantidade negativa · Produto que esgota pela edição do estoque já aceita o Avise-me | `T-P03`, `T-P02` (`/adm/catalogo`) |
| **US-80** | `RN006` | Esquema de esgotamento com 3 motivos · Esgotar sem motivo | `T-P04`, `T-P05` (`/adm/catalogo`) |
| **US-81** | `RN005`, `RN007` | Excluir produto nunca vendido · Vendido vira Oculto · Ocultar e reexibir · Repor gera `EstoqueReposto` | Ações rápidas de `T-P01` (`/adm/catalogo`) |
| **US-82** | `RN007` | Pedido pago baixa estoque · Esquema de devolução (cancelamento, reembolso, estorno) · Venda que zera vira Esgotado | — (automático via `EstoqueCatalogoPedidoObserver`) |

### 3.10 `adm / F003` — Gestão de Pedidos (Detalhamento Etapa `T2` — Thiago Medeiros)

> [!NOTE]
> Detalhamento operacional da **Etapa `T2` (`adm / F003 — Gestão de pedidos`)**. Telas de referência: [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), **página 7** (4 telas: `Gestão de Pedidos`, `Atualizar Situação do Pedido`, `Pedido Enviado & Em Trânsito` e `Pedido Entregue & Finalizado`), desdobradas nos protótipos `T-P09` a `T-P15` (§6.10 de [protótipos](../prototipos/README.md)) nas rotas `/adm/pedidos` e `/adm/pedidos/:numero`. Plano técnico: [etapa-thiago-2-gestao-de-pedidos.md](../plans/etapa-thiago-2-gestao-de-pedidos.md). Padrão GoF exclusivo: **`Strategy`** (`IEncerramentoFinanceiroPedidoStrategy`).

```mermaid
flowchart LR
    T2_1["1. Encontrar o pedido por aba, periodo ou busca (RN002, RN008)"] --> T2_2["2. Consultar detalhes, pagamento e custodia (RN001)"]
    T2_2 --> T2_3["3. Despachar e acompanhar o rastreio (RN003)"]
    T2_3 --> T2_4["4. Confirmar entrega e liberar custodia (RN004, RN007)"]
    T2_2 --> T2_5["5. Cancelar, reembolsar ou estornar - Strategy (RN005, RN006, RN007)"]
```

| Atividade | Fatia 1 — Consulta | Fatia 2 — Expedição | Fatia 3 — Encerramento financeiro |
| :--- | :--- | :--- | :--- |
| **Encontrar e consultar pedidos** | **US-83**: Como administrador, quero ver os pedidos em abas por status em `/adm/pedidos`, com a quantidade em cada aba, filtro por período e busca por número, nome ou e-mail do cliente (`T-P09`).<br>**US-84**: Como administrador, quero ver os detalhes completos do pedido em `/adm/pedidos/:numero`: cliente, itens, valores, endereço, pagamento, custódia, envio e rastreio (`T-P10`).<br>**US-85**: Como administrador, quero que pedidos pagos há mais de 24 horas sem despacho apareçam com prioridade alta (`T-P09`, `T-P10`). | — | — |
| **Expedir pedidos** | — | **US-86**: Como administrador, quero despachar um pedido pago informando transportadora, código de rastreio, data de envio e previsão de entrega (`T-P11`).<br>**US-87**: Como administrador, quero registrar os eventos de rastreio do pedido em trânsito (`T-P12`).<br>**US-88**: Como administrador, quero confirmar a entrega com recebedor, data e hora e assinatura digital, liberando a custódia para a carteira do vendedor (`T-P13`). | — |
| **Encerrar financeiramente** | — | — | **US-89**: Como administrador, quero cancelar um pedido pago, devolvendo custódia e estoque na mesma transação (`T-P14`).<br>**US-90**: Como administrador, quero reembolsar um pedido pago, enviado ou entregue informando o motivo, devolvendo custódia e estoque (`T-P14`).<br>**US-91**: Como sistema, quero estornar o pedido quando o meio de pagamento revogar a transação (`T-P15`).<br>**US-92**: Como sistema, quero criar o pedido administrativo e reter a custódia quando o pagamento for aprovado na loja. |

#### Rastreabilidade da Etapa `T2` ↔ Regras (`RN001`–`RN009`) ↔ Cenários BDD (24 cenários, 34 execuções)

| História | Regras (`adm / F003`) | Cenários de `gestao-de-pedidos.feature` | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-83** | `RN002`, `RN009` | Listar por aba com contagem · Filtrar por período · Buscar por número, nome ou e-mail (3 exemplos) | `T-P09` (`/adm/pedidos`) |
| **US-84** | `RN001`, `RN009` | Consultar detalhes completos · Pedido inexistente · Sem autorização de administrador | `T-P10` (`/adm/pedidos/:numero`) |
| **US-85** | `RN008` | Pago há mais de 24 horas aparece com prioridade alta | `T-P09`, `T-P10` (`/adm/pedidos`, `/adm/pedidos/:numero`) |
| **US-86** | `RN003` | Despachar pedido pago · Despachar fora de `PAGO` (4 exemplos) · Dados de envio incompletos (4 exemplos) | `T-P11` (modal em `/adm/pedidos/:numero`) |
| **US-87** | `RN003` | Registrar evento de rastreio | `T-P12` (modal em `/adm/pedidos/:numero`) |
| **US-88** | `RN003`, `RN004`, `RN007` | Confirmar entrega com comprovante · Comprovante incompleto (3 exemplos) · Entregar pedido não enviado · Pular etapas · Cliente não marca entrega · Entrega libera custódia para a carteira | `T-P13` (modal em `/adm/pedidos/:numero`) |
| **US-89** | `RN006`, `RN007` + Strategy | Cancelar pedido pago devolve custódia na mesma transação · Não cancelar pedido entregue | `T-P14` (modal em `/adm/pedidos/:numero`) |
| **US-90** | `RN005`, `RN006` + Strategy | Reembolsar repõe estoque e dispara `PedidoReembolsado` · Não reembolsar duas vezes · Reembolsar pedido entregue | `T-P14` (modal em `/adm/pedidos/:numero`) |
| **US-91** | `RN005` + Strategy | Transação revogada estorna e dispara `TransacaoRevogada` | `T-P15` (modal em `/adm/pedidos/:numero`) |
| **US-92** | `RN007` | Valor fica retido em custódia a partir do pagamento | — (automático via `PedidoAdmPedidoObserver`) |

### 3.11 `adm / F004` — Dashboard de Vendas (Detalhamento Etapa `T3` — Thiago Medeiros)

> [!NOTE]
> Detalhamento operacional da **Etapa `T3` (`adm / F004 — Dashboard de vendas`)**. Telas de referência: [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), **página 9** (4 telas: `Dashboard de Vendas`, `Exportação para Banco de Dados`, `Escolher Dashboards` e `Comparativo de Dashboards do Banco de Dados`), desdobradas nos protótipos `T-P16` a `T-P20` (§6.11 de [protótipos](../prototipos/README.md)) nas rotas `/adm/dashboard` e `/adm/dashboard/snapshots`. Plano técnico: [etapa-thiago-3-dashboard-de-vendas.md](../plans/etapa-thiago-3-dashboard-de-vendas.md). Padrão GoF exclusivo: **`Strategy`** (`IGranularidadeTemporalStrategy`).

```mermaid
flowchart LR
    T3_1["1. Filtrar periodo, colecao, tipo de evento e categoria (RN005)"] --> T3_2["2. Ler receita, ticket e taxas com o periodo anterior (RN001, RN002, RN006)"]
    T3_2 --> T3_3["3. Alternar dia e semana - Strategy (RN001, RN003, RN004)"]
    T3_3 --> T3_4["4. Analisar ranking, colecoes, categorias e preco (RN003, RN004)"]
    T3_2 --> T3_5["5. Exportar snapshot imutavel (RN007)"]
    T3_5 --> T3_6["6. Comparar dois snapshots (RN008)"]
```

| Atividade | Fatia 1 — Indicadores | Fatia 2 — Análise de produtos | Fatia 3 — Snapshots |
| :--- | :--- | :--- | :--- |
| **Acompanhar a receita** | **US-93**: Como administrador, quero filtrar o painel em `/adm/dashboard` por período, coleção, tipo de evento e categoria, combinando os filtros (`T-P16`).<br>**US-94**: Como administrador, quero ver a receita líquida do período, já descontados reembolsos e estornos, por dia ou por semana, comparada ao período anterior de mesma duração (`T-P16`).<br>**US-95**: Como administrador, quero ver as taxas de falha de pagamento e de reembolso e o ticket médio do período (`T-P16`). | — | — |
| **Analisar produtos** | — | **US-96**: Como administrador, quero ver o ranking de produtos por unidades vendidas com o crescimento em relação ao período anterior (`T-P16`).<br>**US-97**: Como administrador, quero ver a receita por coleção e a distribuição da receita por categoria (`T-P16`).<br>**US-98**: Como administrador, quero ver o gráfico de oscilação de preço de um produto (`T-P17`). | — |
| **Guardar e comparar resultados** | — | — | **US-99**: Como administrador, quero exportar o painel como snapshot imutável, com hash de integridade, para o banco analítico (`T-P18`, `T-P19`).<br>**US-100**: Como administrador, quero comparar dois snapshots do mesmo tipo métrica a métrica em `/adm/dashboard/snapshots` (`T-P20`).<br>**US-101**: Como sistema, quero converter vendas, reembolsos, estornos, falhas de pagamento e alterações de preço em eventos de negócio, sem duplicar nenhum. |

#### Rastreabilidade da Etapa `T3` ↔ Regras (`RN001`–`RN009`) ↔ Cenários BDD (19 cenários, 20 execuções)

| História | Regras (`adm / F004`) | Cenários de `dashboard-de-vendas.feature` | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-93** | `RN005`, `RN009` | Aplicar filtros combinados · Filtros opcionais não informados não restringem · Período inválido · Sem autorização de administrador | `T-P16` (`/adm/dashboard`) |
| **US-94** | `RN001` + Strategy | Calcular receita líquida descontando reembolsos e estornos · Comparar com o período anterior de mesma duração (2 exemplos) | `T-P16` (`/adm/dashboard`) |
| **US-95** | `RN002`, `RN006` | Calcular taxas de falha e de reembolso · Taxas zeradas sem pedidos · Calcular ticket médio · Ticket médio zero sem pedidos pagos | `T-P16` (`/adm/dashboard`) |
| **US-96** | `RN003` + Strategy | Exibir ranking de produtos com crescimento | `T-P16` (`/adm/dashboard`) |
| **US-97** | `RN003` | Exibir vendas por coleção e distribuição da receita por categoria | `T-P16` (`/adm/dashboard`) |
| **US-98** | `RN004` + Strategy | Exibir gráfico de oscilação de preço de um produto | `T-P17` (`/adm/dashboard`) |
| **US-99** | `RN007` | Exportar como snapshot imutável · Não alterar snapshot exportado · Não exportar hash já existente | `T-P18`, `T-P19` (`/adm/dashboard`, `/adm/dashboard/snapshots`) |
| **US-100** | `RN008` | Comparar dois snapshots do mesmo tipo · Tipos diferentes · Quantidade diferente de dois | `T-P20` (`/adm/dashboard/snapshots`) |
| **US-101** | `RN001`–`RN004` | Pré-condição de todos os cenários (eventos de negócio) | — (sincronização puxada via `SincronizacaoAnaliticaServico`) |

### 3.12 `adm / F005` — Avise-me (Detalhamento Etapa `T4` — Thiago Medeiros)

> [!NOTE]
> Detalhamento operacional da **Etapa `T4` (`adm / F005 — Avise-me`)**. Telas de referência: [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), **páginas 10 e 11** (4 telas: `Repor Estoque: Seleção de Quantidade`, `Reposição de Estoque Concluída & Fila`, `Avisos de Reposição de Estoque` e `Catálogo: Carta de Volta ao Estoque`), desdobradas nos protótipos `T-P21` a `T-P25` (§6.12 de [protótipos](../prototipos/README.md)) nas rotas `/catalogo/:produtoId`, `/notificacoes`, `/adm/avise-me` e `/adm/catalogo`. Plano técnico: [etapa-thiago-4-avise-me.md](../plans/etapa-thiago-4-avise-me.md). Padrão GoF exclusivo: **`Strategy`** (`ICanalNotificacaoStrategy`).

```mermaid
flowchart LR
    T4_1["1. Ver o botao Avise-me no produto esgotado (RN001)"] --> T4_2["2. Entrar na fila ou cancelar (RN002)"]
    T4_2 --> T4_3["3. Admin repoe o estoque - Strategy de canais (RN003)"]
    T4_3 --> T4_4["4. Ler a notificacao e usar a reserva de 30 min (RN003, RN004)"]
    T4_4 --> T4_5["5. Pagar em ate 24 h - conversao (RN006)"]
    T4_2 --> T4_6["6. Admin oculta o produto - avisos apagados sem envio (RN005)"]
```

| Atividade | Fatia 1 — Fila de aviso | Fatia 2 — Reposição e notificação | Fatia 3 — Acompanhamento |
| :--- | :--- | :--- | :--- |
| **Pedir aviso** | **US-102**: Como cliente, quero ver o botão "Avise-me" em `/catalogo/:produtoId` só nos produtos esgotados com o aviso habilitado (`T-P21`).<br>**US-103**: Como cliente, quero entrar na fila de aviso de um produto esgotado uma única vez e poder cancelar minha inscrição (`T-P21`). | — | — |
| **Ser avisado** | — | **US-104**: Como sistema, quero atender a fila por ordem de inscrição até a quantidade reposta, notificando cada cliente na plataforma, por e-mail e por push e reservando 1 unidade por 30 minutos (`T-P25`).<br>**US-105**: Como cliente, quero ver no menu (`HeaderNavbar`) quantas notificações não li e, em `/notificacoes`, marcá-las como lidas ou dispensá-las (`T-P22`, `T-P23`).<br>**US-106**: Como cliente, quero usar a minha reserva antes que ela expire (`T-P21`, `T-P23`). | — |
| **Administrar avisos** | **US-107**: Como administrador, quero que ocultar um produto apague os avisos pendentes sem enviar nada aos clientes. | — | **US-108**: Como administrador, quero ver em `/adm/avise-me` as filas, os lotes de disparo com os envios por canal e, em `/adm/catalogo`, a prévia do atendimento ao repor (`T-P24`, `T-P25`).<br>**US-109**: Como administrador, quero ver a taxa de conversão das notificações em pedidos pagos em até 24 horas (`T-P24`). |

#### Rastreabilidade da Etapa `T4` ↔ Regras (`RN001`–`RN007`) ↔ Cenários BDD (18 cenários, 20 execuções)

| História | Regras (`adm / F005`) | Cenários de `avise-me.feature` | Protótipos / Telas |
| :--- | :--- | :--- | :--- |
| **US-102** | `RN001` | Exibir o botão Avise-me para produto esgotado · Não exibir fora das condições (3 exemplos) | `T-P21` (`/catalogo/:produtoId`) |
| **US-103** | `RN001`, `RN002`, `RN007` | Não entrar na fila de produto com estoque · Entrar na fila · Não criar dois avisos · Cancelar a própria inscrição | `T-P21` (`/catalogo/:produtoId`) |
| **US-104** | `RN003` + Strategy | Reposição atende a fila por ordem · Cada reposição grava um registro de disparo · Reposição maior que a fila · Reserva expira após 30 minutos | `T-P25` (`/adm/catalogo`) |
| **US-105** | `RN004`, `RN007` | Exibir a quantidade de não lidas · Marcar como lida · Dispensar notificação | `T-P22`, `T-P23` (`HeaderNavbar`, `/notificacoes`) |
| **US-106** | `RN003` | Reserva expira após 30 minutos (caminho oposto: uso dentro do prazo) | `T-P21`, `T-P23` (`/catalogo/:produtoId`, `/notificacoes`) |
| **US-107** | `RN005` | Ocultar produto apaga os avisos sem enviar e-mail · Não entrar na fila de produto oculto | — (ação em `/adm/catalogo`) |
| **US-108** | `RN003`, `RN007` | Cada reposição grava um registro de disparo | `T-P24`, `T-P25` (`/adm/avise-me`, `/adm/catalogo`) |
| **US-109** | `RN006`, `RN007` | Convertida em até 24 horas · Não convertida depois de 24 horas · Calcular a taxa de conversão | `T-P24` (`/adm/avise-me`) |

---

## 4. Resumo de Cobertura Escrita vs. Leitura (Sem Funcionalidades Read-Only)

| Funcionalidade | Operações de Escrita / Mutação | Operações de Leitura / Consulta |
| :--- | :--- | :--- |
| `comunidade / F001` (Perfil e amigos) | Editar perfil; fixar/remover carta destaque; enviar, aceitar, recusar, cancelar e remover amizade bilateralmente | Consultar próprio perfil; consultar perfil público (Proxy); buscar colecionadores; listar amigos e solicitações |
| `comunidade / F002` (Decks favoritos) | Adicionar deck favorito; remover deck favorito; ocultar/reexibir lista no perfil público | Pesquisar decks ativos; listar favoritos; expandir composição detalhada via `CatalogoDeckProxy` |
| `comunidade / F003` (Avaliação de cartas) | Registrar avaliação (1–5 + comentário); atualizar avaliação; invalidar por reembolso | Consultar resumo (média, total, histograma) e lista de avaliações com selo *Compra Verificada* em `/catalogo/:produtoId` |
| `adm / F001` (Abertura admin) | Cadastrar abertura; editar abertura; inativar; reativar; excluir abertura sem escolhas | Pesquisar e filtrar aberturas por status e termo; consultar AnimeThemes via `AnimeThemesCatalogoProxy`; consultar detalhes e contagem de preferências |
| `comunidade / F004` (Abertura preferida) | Escolher abertura ativa; substituir preferência; ocultar/reexibir visibilidade pública | Listar aberturas ativas com filtros e contagem de amigos; consultar ranking Top 5; consultar detalhes e correspondência entre amigos |
| `comunidade / F005` (Minha coleção — `R1`) | Cadastrar/consolidar item `(carta, idioma, condicao)`; editar quantidade/observações (`0` remove); remover item; registrar/atualizar cotação (`ColecaoPessoalObserver`); alternar `resumoPublico` | Consultar binder pessoal e catálogo `optcgapi.com`; calcular progresso por coleção (`COUNT DISTINCT`) e valuation (com sinalização parcial); consultar resumo público autorizado; consultar posse total para Wishlist (`RN007`) e destaques (`IColecaoCartaConsulta`) |
| `loja / F001` (Comprar produto — `R2`) | Adicionar/consolidar/editar/remover item no carrinho (`RN001`); cadastrar/selecionar endereço de entrega (`RN005`); criar pedido `PENDENTE` com snapshot de endereço, preço congelado e reserva de 30 min (`RN002`); iniciar/trocar tentativa de pagamento `PIX`/`CARTAO` com recálculo (`RN004`, `RN007`, `RN010`); aprovar pagamento com baixa idempotente (`RN006`); expirar/cancelar pedidos liberando reservas (`RN008`); registrar conciliação para confirmações tardias/divergentes (`RN010`) | Consultar catálogo (`/catalogo`) com filtros (`colecao`, `cor`, `raridade`, `tipo`, `preco`) e variantes/disponibilidade (`/catalogo/:produtoId`); simular frete `PAC`/`SEDEX` por CEP e peso (`RN003`); visualizar resumo financeiro e prazo restante; listar histórico próprio (`/pedidos`) e rastreamento `Envio` (`/pedidos/:pedidoId`) com isolamento por usuário (`RN009`) |
| `loja / F002` (Recomendação de cartas — `R3`) | Cadastrar, atualizar e remover `PreferenciasUsuario` com múltiplos valores e `FaixaPreco` validada (`0 <= min <= max`) (`RF001`, `RN002`); atualizar e reverter `PerfilConsumoCarta` de forma idempotente via `RecomendacaoPerfilObserver` + `EventoPerfilRecomendacao` (`RF002`, `RN007`); adicionar carta recomendada ao carrinho com revalidação de estoque ao vivo (`RF005`, `RN005`) | Consultar recomendações `Para Você` (`40% H / 60% P`, pesos `30/25/15/15/15`, penalização `-0,10` para já compradas, unicidade por `Carta`, disponibilidade ativa — `RF003`, `RF004`, `RF005`), inspecionar justificativa `Por quê?`, e consultar fallback/aba `Populares` (`CartaPopular` — `RF006`, `RN006`) |
| `loja / F003` (Wishlist — `R4`) | Adicionar, editar (`quantidadeDesejada > 0`, `precoAlvo`, alertas) e remover `ItemWishlist` com unicidade `(carta, condicao)` (`RN001`, `RN002`); habilitar, rotacionar e desabilitar compartilhamento por token (`RN003`); emitir `NotificacaoWishlist` (`PRECO`/`ESTOQUE`) com histerese `false -> true` via `WishlistAlertaObserver` e marcar alertas como lidos (`RN005`, `RN006`, `RN011`); criar pedido de presente (`TipoPedido.PRESENTE`) com `ReservaPresente(RESERVADA)`, efetivar para `ADQUIRIDA` no pagamento ou liberar para `LIBERADA` no cancelamento/expiração (`RN007`–`RN010`) | Consultar própria wishlist (`/loja/wishlist`) com `quantidadeRestante`, menor preço compatível e disponibilidade (`RN001`, `RN004`); consultar aviso não bloqueante de posse na coleção (`R1 RN007`); consultar alertas gerados; consultar wishlist pública (`/loja/wishlist/publica/:token`) em modo somente leitura ocultando endereço completo do destinatário no público, checkout, detalhes e rastreamento (`RN003`, `RN007`) |
| `adm / F002` (Gestão do catálogo — `T1`) | Cadastrar, editar e excluir coleções sem vínculos (`RN008`); cadastrar cartas com código único (`RN001`) e decks com composição oficial (`RN002`); cadastrar produtos validados via `IValidacaoCategoriaProdutoStrategy`; alterar preço gravando `HistoricoPreco` (`RN003`, `RN004`); editar estoque, esgotar com motivo/auditoria (`RN006`), repor, ocultar, reexibir e excluir/ocultar produtos (`RN005`); baixar e devolver estoque por pedidos (`RN007`) | Pesquisar e filtrar catálogo administrativo (`/adm/catalogo`) por termo, coleção, categoria e visibilidade; consultar indicadores de inventário, histórico de preços e log auditável de `AjusteEstoque` (restrito a `ADMINISTRADOR` — `RN009`) |
| `adm / F003` (Gestão de pedidos — `T2`) | Registrar criação e aprovação de pagamento retendo custódia (`RN007`); despachar pedido `PAGO` (`RN003`); registrar eventos de rastreio (`RN003`); confirmar entrega com `ComprovanteEntrega` e assinatura digital liberando custódia para `CarteiraVendedor` (`RN004`, `RN007`); cancelar, reembolsar ou estornar via `IEncerramentoFinanceiroPedidoStrategy` devolvendo custódia e estoque na mesma transação (`RN005`, `RN006`, `RN007`) | Listar pedidos em `/adm/pedidos` por abas de status com contadores, período inclusivo e busca por número/nome/e-mail (`RN002`); consultar detalhes completos em `/adm/pedidos/:numero` via `IPedidoLojaConsulta` (`RN001`), saldo/lançamentos da carteira e prioridade `ALTA` após 24h (`RN008`, `RN009`) |
| `adm / F004` (Dashboard de vendas — `T3`) | Sincronizar eventos analíticos puxados de `PAD`/`EPA`/`TPA`/`HPR` via `SincronizacaoAnaliticaServico`; exportar `SnapshotDashboard` imutável para `analitico.<tabela>` com hash SHA-256 único (`RN007`) | Consultar painel em `/adm/dashboard` com filtros combinados (`RN005`), receita líquida `DIA`/`SEMANA` via `IGranularidadeTemporalStrategy` (`RN001`), taxas (`RN002`), ranking/coleções/categorias (`RN003`), histórico de preço (`RN004`), ticket médio (`RN006`); listar e comparar 2 snapshots do mesmo tipo em `/adm/dashboard/snapshots` (`RN008`, `RN009`) |
| `adm / F005` (Avise-me — `T4`) | Inscrever e cancelar aviso de reposição em produto esgotado com Avise-me habilitado (`RN001`, `RN002`); atender fila FIFO na reposição gravando `LoteDisparo`, enviando por `PLATAFORMA`/`EMAIL`/`PUSH` via `ICanalNotificacaoStrategy` e criando `ReservaAviso` de 30 min (`RN003`); marcar notificação como lida, dispensar e usar/expirar reserva (`RN003`, `RN004`); apagar avisos sem envio ao ocultar produto (`RN005`); registrar conversão em até 24h (`RN006`) | Consultar situação do botão em `/catalogo/:produtoId`, sino/contador de não lidas em `HeaderNavbar` e lista em `/notificacoes` (`RN001`, `RN004`); consultar prévia de reposição em `/adm/catalogo` e filas, lotes de disparo, envios por canal e taxa de conversão em `/adm/avise-me` (`RN003`, `RN006`, `RN007`) |
