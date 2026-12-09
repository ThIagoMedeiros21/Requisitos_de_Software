# Context Mapper e Arquitetura Unificada — TCGHub

Este documento consolida o modelo estratégico e tático unificado (**DDD Estratégico + Tático + Clean Architecture**) de **todos os integrantes do TCGHub** (**Lucas Menezes**, **Ricardo Freitas** e **Thiago Medeiros**) no padrão **D5**, em estrita conformidade com [AGENTS.md](../../AGENTS.md) e [tcghub/AGENTS.md](../../tcghub/AGENTS.md).

---

## 1. Modelos CML e DBML do Monorepo

| Artefato | Caminho | Escopo |
| :--- | :--- | :--- |
| **Raiz CML** | [tcghub/docs/projeto.cml](../../tcghub/docs/projeto.cml) | Importação global dos bounded contexts (`compartilhado`, `adm`, `comunidade`, `loja`) |
| **Compartilhado CML** | [tcghub/docs/compartilhado/projeto.cml](../../tcghub/docs/compartilhado/projeto.cml) | Domínio, subdomínios, `Autorizacao`, `UsuarioIdentificador` |
| **Administração CML** | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | **Lucas** (`Abertura`, `AnimeThemesCatalogoProxy`, `IAnimeThemesConsulta`) + **Thiago** (`Colecao`, `Carta`, `Deck`, `Produto`, `CarteiraVendedor`, `PedidoAdm`, `EventoNegocio`, `MarcaSincronizacao`, `SnapshotDashboard`, `AvisoReposicao`, `LoteDisparo`, `Notificacao` e as 4 famílias `Strategy`) |
| **Comunidade CML** | [tcghub/docs/comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) | **Lucas** (`PerfilComunitario`, `Amizade`, `DeckFavorito`, `CompraVerificada`, `AvaliacaoProduto`, `AberturaPreferida`) + **Ricardo** (`ColecaoPessoal`, `CotacaoReferencia`) |
| **Loja CML** | [tcghub/docs/loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) | **Ricardo** (`ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `Pedido`, `DisponibilidadeProduto` em `R2` + `PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `Recomendacao`, `RecomendacaoServico`, `RecomendacaoPerfilObserver` em `R3` + `Wishlist`, `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver` em `R4`) |
| **Banco DBML** | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml), [tcghub/docs/comunidade/projeto.dbml](../../tcghub/docs/comunidade/projeto.dbml), [tcghub/docs/loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) | Esquema relacional consolidado (**59 tabelas / 59 prefixos únicos**: `23` `adm`, `11` `comunidade`, `25` `loja`, zero colisão) — **`adm` (`23`)**: **Lucas (`F001`)** `ABR_`; **Thiago (`T1`–`T4`)** `CLC_`, `CRT_`, `CCR_`, `DCK_`, `DCP_`, `PCT_`, `HPR_`, `AJE_`, `EVC_` (`T1`), `PAD_`, `RAS_`, `CVD_`, `LCV_`, `EPA_` (`T2`), `EVN_`, `SAN_`, `SNP_`, `SNM_` (`T3`), `AVR_`, `LDS_`, `NTF_`, `ECN_` (`T4`); **`comunidade` (`11`)**: **Lucas (`F001`–`F004` + conta)** `USR_`, `PCM_`, `PCF_`, `AMI_`, `DFA_`, `CVE_`, `AVA_`, `APR_`; **Ricardo (`R1`)** `CPE_`, `ICP_`, `COT_`; **`loja` (`25`)**: **Ricardo (`R2`)** `PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_`; **Ricardo (`R3`)** `PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`; **Ricardo (`R4`)** `WIS_`, `IWL_`, `RPR_`, `NWL_` |

---

## 2. Diagrama de Contextos Delimitados (Grafo Acíclico D5)

```mermaid
flowchart TD
    COMPARTILHADO["BoundedContext compartilhado\n(Autorizacao, UsuarioIdentificador)\n[GoF Transversal: Template Method D5]"]
    ADM["BoundedContext adm\nLucas: Abertura (AnimeThemesCatalogoProxy) [GoF: Proxy]\nThiago: Colecao, Carta, Deck, Produto, CarteiraVendedor,\nPedidoAdm, EventoNegocio, MarcaSincronizacao,\nSnapshotDashboard, AvisoReposicao, LoteDisparo, Notificacao\n[GoF exclusivo Thiago: Strategy]"]
    COMUNIDADE["BoundedContext comunidade\nLucas: PerfilComunitario, Amizade, DeckFavorito,\nCompraVerificada, AvaliacaoProduto, AberturaPreferida [GoF: Proxy]\nRicardo: ColecaoPessoal, CotacaoReferencia [GoF: Observer]"]
    LOJA["BoundedContext loja\nRicardo: ProdutoLoja, EnderecoCliente, RegraTarifaFrete,\nCarrinho, Pedido, DisponibilidadeProduto,\nPreferenciasUsuario, CartaPopular, PerfilConsumoCarta, Wishlist\n[GoF exclusivo Ricardo: Observer]"]

    ADM -->|"Downstream-Upstream"| COMPARTILHADO
    COMUNIDADE -->|"Downstream-Upstream"| COMPARTILHADO
    COMUNIDADE -->|"Downstream-Upstream\n(AberturaIdentificador, ColecaoIdentificador,\nCatalogoDeckConsultaInfra)"| ADM
    LOJA -->|"Downstream-Upstream"| COMPARTILHADO
    LOJA -->|"Downstream-Upstream\n(ColecaoIdentificador; pontes infra loja <-> adm)"| ADM
    LOJA -->|"Downstream-Upstream\n(ProdutoIdentificador, PedidoIdentificador,\nCartaIdentificador, ColecaoPessoal)"| COMUNIDADE
```

> [!IMPORTANT]
> - **Grafo estritamente acíclico**: `loja → comunidade → adm → compartilhado`. Nenhum módulo `dominio-*` upstream importa ou depende de um módulo `dominio-*` downstream; toda coordenação reversa `adm ↔ loja` ocorre exclusivamente por SPIs definidas em `dominio-adm` e implementadas na camada `infraestrutura`.
> - **Padrão D5 em 100% dos agregados**: cada `Aggregate` possui exatamente **uma única `Entity` `aggregateRoot`** com o mesmo nome do agregado e seu `Repository` declarado internamente (respeitando imutabilidade onde a regra de negócio proíbe mutação/exclusão, como `SnapshotDashboardRepository` na `RN007`, `LoteDisparoRepository` na `RN003` e `EventoNegocioRepository` append-only). Sub-estruturas internas são modeladas como `ValueObject`s imutáveis ou agregados independentes, com valores monetários em `BigDecimal`.
> - **Isolamento de banco**: referências inter-subdomínios ocorrem via objetos de valor de identidade e contratos/SPIs (`Proxy` para Lucas, `Observer` para Ricardo e contratos explícitos de sincronização/projeção + `Strategy` para Thiago).

---

## 3. Mapa Completo de Agregados e Trava Rígida GoF

### 3.1 Lucas Menezes — GoF Exclusivo: **Proxy** *(ZERO `Observer`)*

| Subdomínio | Funcionalidade | Agregado (Entidade Raiz) | Identificador | Proxy Arquitetural / Papel |
| :--- | :--- | :--- | :--- | :--- |
| `adm` | [F001](../../tcghub/docs/adm/funcionalidades/F001.md) — Gestão de Aberturas | `Abertura` | `AberturaIdentificador` | **`AnimeThemesCatalogoProxy`** (proxy de cache com TTL de 30 min, controle `ADMINISTRADOR` e fallback canônico offline de 26 aberturas sobre `IAnimeThemesConsulta` / `AnimeThemesConsultaInfra`) + base de aberturas consumida por `AberturaPreferidaPrivacidadeProxy` |
| `comunidade` | [F001](../../tcghub/docs/comunidade/funcionalidades/F001.md) — Perfil e amigos | `PerfilComunitario` | `PerfilComunitarioIdentificador` | `PerfilComunitarioVisibilidadeProxy` (visibilidade pública vs. dono e bloqueio de mutação por terceiros) |
| `comunidade` | [F001](../../tcghub/docs/comunidade/funcionalidades/F001.md) — Perfil e amigos | `Amizade` | `AmizadeIdentificador` | Solicitações, aceite, recusa, cancelamento e remoção bilateral |
| `comunidade` | [F002](../../tcghub/docs/comunidade/funcionalidades/F002.md) — Decks favoritos | `DeckFavorito` | `DeckFavoritoIdentificador` | `CatalogoDeckProxy` (integração ACL sobre `ICatalogoDeckConsulta`, implementada em infraestrutura por **`CatalogoDeckConsultaInfra`** conectada exclusivamente aos repositórios de `adm` — `IDeckRepositorio`, `ICartaRepositorio`, `IColecaoRepositorio`, `IProdutoRepositorio` — e `ICatalogoCartaConsulta`, sem acoplamento ao banco de `loja`) |
| `comunidade` | [F003](../../tcghub/docs/comunidade/funcionalidades/F003.md) — Avaliação de cartas | `AvaliacaoProduto`, `CompraVerificada` | `AvaliacaoProdutoIdentificador`, `CompraVerificadaIdentificador` | `AvaliacaoElegibilidadeProxy` (valida compra paga e não reembolsada antes da avaliação) |
| `comunidade` | [F004](../../tcghub/docs/comunidade/funcionalidades/F004.md) — Abertura preferida | `AberturaPreferida` | `AberturaPreferidaIdentificador` | `AberturaPreferidaPrivacidadeProxy` (oculta escolha no perfil/amigos mantendo cômputo anônimo no ranking Top 5) |

### 3.2 Ricardo Freitas — GoF Exclusivo: **Observer** *(BLOQUEADO para Lucas e Thiago)*

| Subdomínio | Funcionalidade | Agregado (Entidade Raiz) | Identificador | Observer Arquitetural / Papel |
| :--- | :--- | :--- | :--- | :--- |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho` | `ProdutoIdentificador`, `EnderecoClienteIdentificador`, `RegraTarifaFreteIdentificador`, `CarrinhoIdentificador` | Catálogo com variantes e vínculo `CartaIdentificador` (`card_set_id`), endereços salvos (`RN005`), tabela de frete `PAC`/`SEDEX` (`RN003`) e carrinho sem reserva de estoque |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `Pedido` | `PedidoIdentificador` | `PedidoEventoObserver` (publica criação, aprovação de pagamento, cancelamento/expiração e reembolso para observadores em `infraestrutura.loja`, incluindo pontes para `CompraVerificada` de `F003`, `RecomendacaoPerfilObserver`, `WishlistAlertaObserver` e pontes `loja → adm`) |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `DisponibilidadeProduto` | `DisponibilidadeProdutoIdentificador` | `DisponibilidadeEstoqueObserver` (observa eventos de pedido e coordena reservas por 30 min, efetivação idempotente e liberação automática) |
| `loja` | [F002](../../tcghub/docs/loja/funcionalidades/F002.md) — Recomendação de cartas (`R3`) | `PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta`, `EventoPerfilRecomendacao` | `PreferenciasUsuarioIdentificador`, `CartaPopularIdentificador`, `PerfilConsumoCartaIdentificador`, `EventoPerfilRecomendacaoIdentificador` | `RecomendacaoPerfilObserver` (inscrito no `PedidoEventoObserver` em `LojaInfraConfiguracao`: atualiza perfil de consumo em pagamento aprovado, reverte em reembolso confirmado e deduplica eventos via `EPR_` sem duplicidade; fallback manual de `CartaPopular`) |
| `loja` | [F003](../../tcghub/docs/loja/funcionalidades/F003.md) — Wishlist (`R4`) | `Wishlist` *(com `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico` e `PresenteServico`)* | `WishlistIdentificador` | `WishlistAlertaObserver` (observa alterações de preço/estoque com histerese sem repetição e eventos de `PedidoEventoObserver` para efetivação/liberação de `ReservaPresente`; consulta `ColecaoPessoal` para aviso não bloqueante `R1 RN007`) |
| `comunidade` | [F005](../../tcghub/docs/comunidade/funcionalidades/F005.md) — Minha coleção (`R1`) | `ColecaoPessoal`, `CotacaoReferencia` *(usa `ColecaoIdentificador` de `adm`)* | `ColecaoPessoalIdentificador`, `CotacaoReferenciaIdentificador` | `ColecaoPessoalObserver` (exclusivo em `comunidade.colecaopessoal`: reage a atualizações de `CotacaoReferencia` via `aoAtualizarCotacao` e eventos de alteração do acervo via `aoAlterarAcervo`, sustentando `Valuation`, `ProgressoColecao`, `ResumoPublicoColecao` e `AvisoPosseColecao`) |

> [!NOTE]
> **Desacoplamento SPI (`ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta`) na Etapa `R1`, Ponte `CompraVerificada` na Etapa `R2`, Ponte `RecomendacaoPerfilObserver` na Etapa `R3` e Ponte `WishlistAlertaObserver` na Etapa `R4`**:
> - **`ICatalogoCartaConsulta` (`R1`)**: fornece metadados globais das cartas (`optcgapi.com` e total catalogado por `ColecaoIdentificador`) para `AvaliacaoProdutoControlador` (`F003`), enriquecimento de cartas já fixadas no perfil (`F001`), busca/auto-completar do modal de `Minha coleção` (`F005`) e enriquecimento de decks em `CatalogoDeckConsultaInfra` (`F002`).
> - **`IColecaoCartaConsulta` (`R1`)**: adapter real em `infraestrutura` (`ColecaoCartaConsultaInfra`) conectado ao repositório JPA de `ColecaoPessoal`, respondendo `usuarioPossuiCarta` e `listarCartasDisponiveis` exclusivamente a partir do acervo real do usuário.
> - **Ponte `PedidoEventoObserver` → `CompraVerificada` (`R2`)**: implementada em `infraestrutura.loja.compra` (`CompraVerificadaPedidoObserver`), traduzindo `aoAprovarPagamento` e `aoReembolsarPedido` para `CompraVerificadaServico.registrarCompraPaga` e `AvaliacaoProdutoServico.invalidarPorReembolso` via `cartaId` (`card_set_id`), sem acoplar bancos e sem introduzir `Observer` nos pacotes de Lucas (`F003`).
> - **Ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` (`R3`)**: registrada como `@Bean` em `LojaInfraConfiguracao`, consumindo aprovação e reembolso para atualizar/reverter `PCC_PERFIL_CONSUMO_CARTA` com idempotência estrita por evento em `EPR_EVENTO_PERFIL_RECOMENDACAO` (`RN007`).
> - **Ponte `PedidoEventoObserver` & Preço/Estoque → `WishlistAlertaObserver` (`R4`)**: registrada como `@Bean` em `LojaInfraConfiguracao` e acionada por alterações de preço (`CatalogoLojaServico`) e disponibilidade (`DisponibilidadeProdutoServico` / `DisponibilidadeEstoqueObserver`), gerando `NWL_NOTIFICACAO_WISHLIST` exclusivamente na transição `false -> true` (`RN011`) e efetivando/liberando `RPR_RESERVA_PRESENTE` conforme o pagamento (`RN010`).

### 3.3 Thiago Medeiros — GoF Exclusivo: **Strategy** *(PROIBIDO `Observer` e `Proxy`)*

Modelo definitivo de `T1`–`T4` sincronizado 100% com o código implementado em `dominio-adm` e formalizado em [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) e [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml).

| Subdomínio | Funcionalidade | Agregados (Entidade Raiz) | Família `Strategy` (GoF Exclusivo) | Serviços & SPIs Explícitos (sem `Observer`) |
| :--- | :--- | :--- | :--- | :--- |
| `adm` | [F002](../../tcghub/docs/adm/funcionalidades/F002.md) — Gestão do catálogo (`T1`) | `Colecao`, `Carta`, `Deck`, `Produto` | **`IValidacaoCategoriaProdutoStrategy`** (`CartaAvulsaValidacaoStrategy`, `BoosterBoxValidacaoStrategy`, `DeckValidacaoStrategy`) — contexto: `ProdutoServico` | `ColecaoServico`, `CartaServico`, `DeckServico`, `ProdutoServico`, `MovimentacaoEstoqueServico`; SPIs `IEventoCatalogoRegistro`, `IHistoricoVendaConsulta`, `IVitrineLojaSincronizacao`, `IAvisoReposicaoGatilho` |
| `adm` | [F003](../../tcghub/docs/adm/funcionalidades/F003.md) — Gestão de pedidos (`T2`) | `PedidoAdm`, `CarteiraVendedor` | **`IEncerramentoFinanceiroPedidoStrategy`** (`CancelamentoPedidoStrategy`, `ReembolsoPedidoStrategy`, `EstornoPedidoStrategy`) — contexto: `EncerramentoFinanceiroPedidoServico` | `PedidoAdmServico`, `EncerramentoFinanceiroPedidoServico`, `CarteiraVendedorServico`; SPIs `IEventoPedidoAdmRegistro`, `IPedidoLojaConsulta`, `IPedidoLojaSincronizacao` |
| `adm` | [F004](../../tcghub/docs/adm/funcionalidades/F004.md) — Dashboard de vendas (`T3`) | `EventoNegocio` *(append-only)*, `MarcaSincronizacao`, `SnapshotDashboard` *(imutável — RN007, sem `alterar`/`excluir`)* | **`IGranularidadeTemporalStrategy`** (`PorDiaGranularidadeStrategy`, `PorSemanaGranularidadeStrategy`) — contexto: `DashboardVendasServico` | `DashboardVendasServico`, `SincronizacaoAnaliticaServico`, `SnapshotDashboardServico`; SPI `IFonteEventoNegocio` |
| `adm` | [F005](../../tcghub/docs/adm/funcionalidades/F005.md) — Avise-me (`T4`) | `AvisoReposicao`, `LoteDisparo` *(imutável — RN003)*, `Notificacao` | **`ICanalNotificacaoStrategy`** (`PlataformaCanalNotificacaoStrategy`, `EmailCanalNotificacaoStrategy`, `PushCanalNotificacaoStrategy`) — contexto: `ReposicaoAvisoServico` | `AviseMeServico`, `ReposicaoAvisoServico` *(implementa `IAvisoReposicaoGatilho`)*, `NotificacaoServico`, `ConversaoAvisoServico`; SPIs `IContatoClienteConsulta`, `ICaixaSaidaEmail`, `ICaixaSaidaPush` |

> [!NOTE]
> **Pontes de Infraestrutura `loja ↔ adm` e `comunidade → adm` (sem ciclos de domínio e respeitando a trava GoF)**:
> - **`CatalogoDeckConsultaInfra` (`infraestrutura.comunidade.deckfavorito`)**: implementa `ICatalogoDeckConsulta` sob o `CatalogoDeckProxy` (`F002 — Decks favoritos`), lendo decks, cartas, coleções e preços ativos exclusivamente dos repositórios de `adm` (`IDeckRepositorio`, `ICartaRepositorio`, `IColecaoRepositorio`, `IProdutoRepositorio` + `ICatalogoCartaConsulta`), sem acoplamento ao banco de `loja`.
> - **`AnimeThemesConsultaInfra` (`infraestrutura.adm.abertura`)**: implementa `IAnimeThemesConsulta` sob o `AnimeThemesCatalogoProxy` (`adm/F001`), combinando consulta HTTP à API AnimeThemes com fallback canônico offline de 26 aberturas.
> - **Pontes `adm → loja` (SPIs definidas em `dominio-adm`, implementadas em `infraestrutura.adm`, mantendo `dominio-adm` livre de dependência sobre `dominio-loja`)**:
>   - `VitrineLojaSincronizacaoInfra` (`IVitrineLojaSincronizacao`): sincroniza preço, estoque livre (descontadas reservas vigentes do Avise-me) e visibilidade de `PCT_PRODUTO_CATALOGO` para `PRD_PRODUTO` e `EST_DISPONIBILIDADE_PRODUTO`.
>   - `HistoricoVendaConsultaInfra` (`IHistoricoVendaConsulta`): consulta se o SKU já consta em item de pedido da loja (`F002 RN005`).
>   - `PedidoLojaConsultaInfra` (`IPedidoLojaConsulta`): lê cliente, itens, valores e endereço da loja em modo somente leitura sem replicá-los em `adm` (`F003 RN001`–`RN002`).
>   - `PedidoLojaSincronizacaoInfra` (`IPedidoLojaSincronizacao`): propaga postagem, rastreio em trânsito, entrega e encerramento financeiro administrativo para `Pedido` da loja (`F003`).
>   - `FonteEventoNegocioInfra` (`IFonteEventoNegocio`): leitura puxada e idempotente por marca d'água (`SAN_`) das fontes `PAD_`, `EPA_`, `TPA_` e `HPR_` para `SincronizacaoAnaliticaServico` (`F004`, sem `Observer`).
>   - `ContatoClienteConsultaInfra` (`IContatoClienteConsulta`): consulta e-mail na conta (`USR_USUARIO_CONTA`) no momento do disparo do Avise-me (`F005`).
> - **Pontes `loja → adm` (assinantes do `PedidoEventoObserver` de Ricardo em `infraestrutura.loja.compra`, invocando contratos explícitos de `dominio-adm` sem introduzir `Observer` em `adm`)**:
>   - `EstoqueCatalogoPedidoObserver`: aciona `MovimentacaoEstoqueServico.baixarPorVenda` e `devolverPorPedido` (`T1 RN007`).
>   - `PedidoAdmPedidoObserver`: aciona `PedidoAdmServico.registrarCriacao` / `aprovarPagamento`, `EncerramentoFinanceiroPedidoServico.sincronizarEncerramentoDaLoja` (`T2`) e `ConversaoAvisoServico.registrarPagamento` (`T4 RN006`).
> - **Validação CML**: todos os `5/5` arquivos `.cml` (`projeto.cml`, `compartilhado/projeto.cml`, `adm/projeto.cml`, `comunidade/projeto.cml`, `loja/projeto.cml`) validados pelo Context Mapper CLI `v6.12.0` (`0` erros).

### 3.4 Camada Compartilhada / Transversal — GoF Exclusivo: **Template Method**
- Aplicado exclusivamente na camada compartilhada/transversal do framework **D5** (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato` e `AgregadoAplicacaoRepositorioAbstrato`), padronizando o esqueleto invariante de autorização → existência → invariantes/estado → persistência/projeção e delegando extensões aos hooks das subclasses.
