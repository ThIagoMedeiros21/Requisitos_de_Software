# Context Mapper e Arquitetura Unificada — TCGHub

Este documento consolida o modelo estratégico e tático unificado (**DDD Estratégico + Tático + Clean Architecture**) de **todos os integrantes do TCGHub** (**Lucas Menezes**, **Ricardo Freitas** e **Thiago Medeiros**) no padrão **D5**, em estrita conformidade com [AGENTS.md](../../AGENTS.md) e [tcghub/AGENTS.md](../../tcghub/AGENTS.md).

---

## 1. Modelos CML e DBML do Monorepo

| Artefato | Caminho | Escopo |
| :--- | :--- | :--- |
| **Raiz CML** | [tcghub/docs/projeto.cml](../../tcghub/docs/projeto.cml) | Importação global dos bounded contexts (`compartilhado`, `adm`, `comunidade`, `loja`) |
| **Compartilhado CML** | [tcghub/docs/compartilhado/projeto.cml](../../tcghub/docs/compartilhado/projeto.cml) | Domínio, subdomínios, `Autorizacao`, `UsuarioIdentificador` |
| **Administração CML** | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | **Lucas** (`Abertura`) + **Thiago** (`Admin`, `Colecao`, `Carta`, `Deck`, `Produto`, `PedidoAdm`, `EventoNegocio`, `ProjecaoPedido`, `ProjecaoProduto`, `ProjecaoColecao`, `SnapshotDashboard`, `ProdutoDisponibilidade`, `AvisoReposicao`, `LoteDisparo`, `Notificacao`) |
| **Comunidade CML** | [tcghub/docs/comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) | **Lucas** (`PerfilComunitario`, `Amizade`, `DeckFavorito`, `CompraVerificada`, `AvaliacaoProduto`, `AberturaPreferida`) + **Ricardo** (`ColecaoPessoal`, `CotacaoReferencia`) |
| **Loja CML** | [tcghub/docs/loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) | **Ricardo** (`ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `Pedido`, `DisponibilidadeProduto` em `R2` + `PreferenciasUsuario`, `CartaPopular`, `Recomendacao`, `RecomendacaoServico`, `RecomendacaoPerfilObserver` em `R3` + `Wishlist`, `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver` em `R4`) |
| **Banco DBML** | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml), [tcghub/docs/comunidade/projeto.dbml](../../tcghub/docs/comunidade/projeto.dbml), [tcghub/docs/loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) | Esquema relacional consolidado (37 prefixos únicos) — **Lucas**: `ABR_`, `PCM_`, `PCF_`, `AMI_`, `DFA_`, `CVE_`, `AVA_`, `APR_`; **Ricardo (`R1`)**: `CPE_`, `ICP_`, `COT_` (`comunidade/projeto.dbml`); **Ricardo (`R2`)**: `PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_` (`loja/projeto.dbml`); **Ricardo (`R3`)**: `PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_` (`loja/projeto.dbml`); **Ricardo (`R4`)**: `WIS_`, `IWL_`, `RPR_`, `NWL_` (`loja/projeto.dbml`) |

---

## 2. Diagrama de Contextos Delimitados (Grafo Acíclico D5)

```mermaid
flowchart TD
    COMPARTILHADO["BoundedContext compartilhado\n(Autorizacao, UsuarioIdentificador)\n[GoF Transversal: Template Method D5]"]
    ADM["BoundedContext adm\nLucas: Abertura\nThiago: Admin, Colecao, Carta, Deck, Produto,\nPedidoAdm, EventoNegocio, Projecao*, SnapshotDashboard,\nProdutoDisponibilidade, AvisoReposicao, LoteDisparo, Notificacao\n[GoF Thiago: Strategy]"]
    COMUNIDADE["BoundedContext comunidade\nLucas: PerfilComunitario, Amizade, DeckFavorito,\nCompraVerificada, AvaliacaoProduto, AberturaPreferida [GoF: Proxy]\nRicardo: ColecaoPessoal, CotacaoReferencia [GoF: Observer]"]
    LOJA["BoundedContext loja\nRicardo: ProdutoLoja, EnderecoCliente, RegraTarifaFrete,\nCarrinho, Pedido, DisponibilidadeProduto,\nPreferenciasUsuario, Wishlist\n[GoF exclusivo Ricardo: Observer]"]

    ADM -->|"Downstream-Upstream"| COMPARTILHADO
    COMUNIDADE -->|"Downstream-Upstream"| COMPARTILHADO
    COMUNIDADE -->|"Downstream-Upstream\n(AberturaIdentificador, ColecaoIdentificador)"| ADM
    LOJA -->|"Downstream-Upstream"| COMPARTILHADO
    LOJA -->|"Downstream-Upstream\n(ColecaoIdentificador)"| ADM
    LOJA -->|"Downstream-Upstream\n(ProdutoIdentificador, PedidoIdentificador,\nCartaIdentificador, ColecaoPessoal)"| COMUNIDADE
```

> [!IMPORTANT]
> - **Grafo estritamente acíclico**: `loja → comunidade → adm → compartilhado`. Nenhum subdomínio upstream importa ou depende de um downstream.
> - **Padrão D5 em 100% dos agregados**: cada `Aggregate` possui exatamente **uma única `Entity` `aggregateRoot`** com o mesmo nome do agregado e seu `Repository` declarado internamente com as operações D5 (`incluir`, `existePorIdentificador`, `buscarPorIdentificador`, `alterar`, `excluir`) além das consultas de negócio. Sub-entidades internas de modelos originais foram convertidas em `ValueObject`s imutáveis ou agregados independentes, com valores monetários em `BigDecimal`.
> - **Isolamento de banco**: referências inter-subdomínios ocorrem via objetos de valor de identidade e contratos/serviços de domínio (Proxies/SPIs para Lucas, Observers para Ricardo e contratos explícitos de sincronização/projeção para Thiago).

---

## 3. Mapa Completo de Agregados e Trava Rígida GoF

### 3.1 Lucas Menezes — GoF Exclusivo: **Proxy** *(ZERO `Observer`)*

| Subdomínio | Funcionalidade | Agregado (Entidade Raiz) | Identificador | Proxy Arquitetural / Papel |
| :--- | :--- | :--- | :--- | :--- |
| `adm` | [F001](../../tcghub/docs/adm/funcionalidades/F001.md) — Gestão de Aberturas | `Abertura` | `AberturaIdentificador` | Base de aberturas consumida por `AberturaPreferidaPrivacidadeProxy` |
| `comunidade` | [F001](../../tcghub/docs/comunidade/funcionalidades/F001.md) — Perfil e amigos | `PerfilComunitario` | `PerfilComunitarioIdentificador` | `PerfilComunitarioVisibilidadeProxy` (visibilidade pública vs. dono e bloqueio de mutação) |
| `comunidade` | [F001](../../tcghub/docs/comunidade/funcionalidades/F001.md) — Perfil e amigos | `Amizade` | `AmizadeIdentificador` | Solicitações, aceite, recusa, cancelamento e remoção bilateral |
| `comunidade` | [F002](../../tcghub/docs/comunidade/funcionalidades/F002.md) — Decks favoritos | `DeckFavorito` | `DeckFavoritoIdentificador` | `CatalogoDeckProxy` (integração ACL com Catálogo sem acesso ao banco externo) |
| `comunidade` | [F003](../../tcghub/docs/comunidade/funcionalidades/F003.md) — Avaliação de cartas | `AvaliacaoProduto`, `CompraVerificada` | `AvaliacaoProdutoIdentificador`, `CompraVerificadaIdentificador` | `AvaliacaoElegibilidadeProxy` (valida compra paga e não reembolsada antes da avaliação) |
| `comunidade` | [F004](../../tcghub/docs/comunidade/funcionalidades/F004.md) — Abertura preferida | `AberturaPreferida` | `AberturaPreferidaIdentificador` | `AberturaPreferidaPrivacidadeProxy` (oculta escolha no perfil/amigos mantendo cômputo anônimo no ranking Top 5) |

### 3.2 Ricardo Freitas — GoF Exclusivo: **Observer** *(BLOQUEADO para Lucas e Thiago)*

| Subdomínio | Funcionalidade | Agregado (Entidade Raiz) | Identificador | Observer Arquitetural / Papel |
| :--- | :--- | :--- | :--- | :--- |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho` | `ProdutoIdentificador`, `EnderecoClienteIdentificador`, `RegraTarifaFreteIdentificador`, `CarrinhoIdentificador` | Catálogo com variantes e vínculo `CartaIdentificador` (`card_set_id`), endereços salvos (`RN005`), tabela de frete `PAC`/`SEDEX` (`RN003`) e carrinho sem reserva de estoque |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `Pedido` | `PedidoIdentificador` | `PedidoEventoObserver` (publica criação, aprovação de pagamento, cancelamento/expiração e reembolso para observadores, incluindo ponte em `infraestrutura.loja` para `CompraVerificada` de `F003`) |
| `loja` | [F001](../../tcghub/docs/loja/funcionalidades/F001.md) — Comprar produto (`R2`) | `DisponibilidadeProduto` | `DisponibilidadeProdutoIdentificador` | `DisponibilidadeEstoqueObserver` (observa eventos de pedido e coordena reservas por 30 min, efetivação idempotente e liberação automática) |
| `loja` | [F002](../../tcghub/docs/loja/funcionalidades/F002.md) — Recomendação de cartas (`R3`) | `PreferenciasUsuario` *(usa `CartaPopular`, `PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `Recomendacao`, `ResultadoRecomendacao` e `RecomendacaoServico`)* | `PreferenciasUsuarioIdentificador` | `RecomendacaoPerfilObserver` (inscrito no `PedidoEventoObserver` em `LojaInfraConfiguracao`: atualiza perfil de consumo em pagamento aprovado, reverte em reembolso confirmado e deduplica eventos via `EPR_` sem duplicidade; fallback manual de `CartaPopular`) |
| `loja` | [F003](../../tcghub/docs/loja/funcionalidades/F003.md) — Wishlist (`R4`) | `Wishlist` *(com `ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`, `WishlistServico` e `PresenteServico`)* | `WishlistIdentificador` | `WishlistAlertaObserver` (observa alterações de preço/estoque com histerese sem repetição e eventos de `PedidoEventoObserver` para efetivação/liberação de `ReservaPresente`; consulta `ColecaoPessoal` para aviso não bloqueante `R1 RN007`) |
| `comunidade` | [F005](../../tcghub/docs/comunidade/funcionalidades/F005.md) — Minha coleção (`R1`) | `ColecaoPessoal`, `CotacaoReferencia` *(usa `ColecaoIdentificador` de `adm`)* | `ColecaoPessoalIdentificador`, `CotacaoReferenciaIdentificador` | `ColecaoPessoalObserver` (exclusivo em `comunidade.colecaopessoal`: reage a atualizações de `CotacaoReferencia` via `aoAtualizarCotacao` e eventos de alteração do acervo via `aoAlterarAcervo`, sustentando `Valuation`, `ProgressoColecao`, `ResumoPublicoColecao` e `AvisoPosseColecao`) |

> [!NOTE]
> **Desacoplamento SPI (`ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta`) na Etapa `R1`, Ponte `CompraVerificada` na Etapa `R2` e Ponte `RecomendacaoPerfilObserver` na Etapa `R3`**:
> - **`ICatalogoCartaConsulta` (`R1`)**: fornece metadados globais das cartas (`optcgapi.com` e total catalogado por `ColecaoIdentificador`) para `AvaliacaoProdutoControlador` (`F003`), enriquecimento de cartas já fixadas no perfil (`F001`) e busca/auto-completar do modal de `Minha coleção` (`F005`).
> - **`IColecaoCartaConsulta` (`R1`)**: adapter real em `infraestrutura` conectado ao repositório JPA de `ColecaoPessoal`, respondendo `usuarioPossuiCarta` e `listarCartasDisponiveis` exclusivamente a partir do acervo real do usuário (com seeds compatíveis em `ComunidadeConfiguracao`, preservando 100% dos fluxos de `F001` e `F003`).
> - **Ponte `PedidoEventoObserver` → `CompraVerificada` (`R2`)**: implementada em `infraestrutura.loja` (`observadoresAdicionais` do `PedidoEventoObserver`), traduzindo `notificarPagamentoAprovado` e `notificarPedidoReembolsado` para `CompraVerificadaServico.registrarCompraPaga` e `AvaliacaoProdutoServico.invalidarPorReembolso` via `cartaId` (`card_set_id`), sem acoplar bancos e sem introduzir `Observer` nos pacotes de Lucas (`F003`).
> - **Ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` (`R3`)**: registrada como `@Bean` em `LojaInfraConfiguracao` dentro de `observadoresAdicionais` do `PedidoEventoObserver`, consumindo `notificarPagamentoAprovado` e `notificarPedidoReembolsado` para atualizar/reverter `PCC_PERFIL_CONSUMO_CARTA` com idempotência estrita por evento em `EPR_EVENTO_PERFIL_RECOMENDACAO` (`RN007`), sem alterar pacotes de Lucas.
> - **Ponte `PedidoEventoObserver` & Preço/Estoque → `WishlistAlertaObserver` (`R4`)**: registrada como `@Bean` em `LojaInfraConfiguracao` dentro de `observadoresAdicionais` do `PedidoEventoObserver` e acionada por alterações de preço (`CatalogoLojaServico`) e disponibilidade (`DisponibilidadeProdutoServico` / `DisponibilidadeEstoqueObserver`), gerando `NWL_NOTIFICACAO_WISHLIST` exclusivamente na transição `false -> true` (`RN011`) e efetivando/liberando `RPR_RESERVA_PRESENTE` conforme o pagamento (`RN010`). Todos os `5/5` arquivos `.cml` (`projeto.cml`, `compartilhado/projeto.cml`, `adm/projeto.cml`, `comunidade/projeto.cml`, `loja/projeto.cml`) validados pelo Context Mapper CLI `v6.12.0` (`0` erros).

### 3.3 Thiago Medeiros — GoF Exclusivo: **Strategy** *(PROIBIDO `Observer` e `Proxy`)*

> [!NOTE]
> **Espaço reservado:** o modelo Context Mapper definitivo de Thiago Medeiros será enviado pelo integrante e substituirá o bloco "THIAGO MEDEIROS" de [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) e a tabela abaixo. Estratégias travadas: `ValidacaoCategoriaProdutoStrategy`, `EncerramentoFinanceiroPedidoStrategy`, `GranularidadeTemporalStrategy` e `CanalNotificacaoStrategy`.

| Subdomínio | Escopo Incorporado no CML | Agregados (Entidade Raiz) | Contratos Explícitos (sem `Observer`) |
| :--- | :--- | :--- | :--- |
| `adm` | Gestão do catálogo | `Admin`, `Colecao`, `Carta`, `Deck`, `Produto` | `VendasGateway`, `EstoqueServico` |
| `adm` | Gestão de pedidos | `PedidoAdm` | `GestaoPedidoServico`, `PagamentoAdmServico`, `ConsultaVendaServico` |
| `adm` | Dashboard de vendas | `EventoNegocio`, `ProjecaoPedido`, `ProjecaoProduto`, `ProjecaoColecao`, `SnapshotDashboard` | `DashboardServico`, `SnapshotServico`, `ProjecaoServico` |
| `adm` | Avise-me | `ProdutoDisponibilidade`, `AvisoReposicao`, `LoteDisparo`, `Notificacao` | `AviseMeServico`, `FilaReposicaoServico`, `SincronizacaoServico`, `NotificacaoServico` |

### 3.4 Camada Compartilhada / Transversal — GoF Exclusivo: **Template Method**
- Aplicado exclusivamente na camada compartilhada/transversal do framework **D5** (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato` e `AgregadoAplicacaoRepositorioAbstrato`), padronizando o esqueleto invariante de autorização → existência → invariantes/estado → persistência/projeção e delegando extensões aos hooks das subclasses.
