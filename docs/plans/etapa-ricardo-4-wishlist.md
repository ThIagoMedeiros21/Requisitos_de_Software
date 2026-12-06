# Plano Técnico de Implementação — Etapa R4: `F003 — Wishlist compartilhável com presentes e alertas` (`loja`)

> [!IMPORTANT]
> Este plano consolida a arquitetura, a matriz de rastreabilidade 100%, a especificação de domínio (máquina de estados de histerese de alertas, ciclo de vida de `ReservaPresente`, cota de presentes e mascaramento de endereço), a trava rígida GoF (`Observer` exclusivo), a prova de grafo acíclico, o contrato `https://optcgapi.com`, os contratos BFF REST/JSON, a arquitetura React Stitch (`R-P11`–`R-P14`), a ponte `PedidoEventoObserver` / catálogo / estoque → `WishlistAlertaObserver` em `LojaInfraConfiguracao` e a estratégia de testes e commits da funcionalidade **`R4 — Wishlist`** (`loja / F003`), em estrita conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md), [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) e [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx).
> **Restrição das Etapas 1 e 2:** Nenhuma linha de código Java, migração SQL ou React/TypeScript deve ser criada ou alterada antes da validação do `Supervisor` (Etapa 2) e da aprovação de prosseguimento.

---

## 1. Escopo, Trava GoF, Grafo Acíclico e Padrões D5

### 1.1 Escopo Estrito de `R4 — Wishlist`
- **Incluído em `R4` (`loja / F003`):**
  - **7 Requisitos Funcionais (`RF001`–`RF007`):**
    - `RF001` — Gerenciamento e Unicidade de Itens (`Wishlist`, `ItemWishlist` — `RN001`, `RN002`);
    - `RF002` — Aviso Informativo de Posse Prévia (`ColecaoPessoal` — `R1 RN007`);
    - `RF003` — Privacidade Padrão, Compartilhamento por Token Único, Rotação e Revogação (`RN003`);
    - `RF004` — Disponibilidade de Itens e Bloqueio de Compra Indisponível (`RN004`);
    - `RF005` — Monitoramento Reativo e Notificações sem Repetição (`NotificacaoWishlist`, `WishlistAlertaObserver` — `RN005`, `RN006`, `RN011`);
    - `RF006` — Compra de Presente, Privacidade Integral de Endereço, Controle de Limite e Ciclo de Reserva (`PresenteServico`, `ReservaPresente`, `TipoPedido.PRESENTE` — `RN007`, `RN008`, `RN009`, `RN010`);
    - `RF007` — BFF REST (`/backend/loja/wishlist/**` + `AutenticacaoRecurso` + mascaramento em `/backend/loja/pedidos/**`) e Interface React Stitch (`R-P11`–`R-P14` em `/loja/wishlist` e `/loja/wishlist/publica/:token`).
  - **11 Regras de Negócio (`RN001`–`RN011`) + `R1 RN007`**, **11 cenários BDD** (`79` métodos de passo — `21` `@Dado`, `27` `@Quando`, `31` `@Entao` — em [WishlistStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/wishlist/WishlistStepDefinitions.java)), **4 novas tabelas DBML (`WIS_`, `IWL_`, `RPR_`, `NWL_`)** totalizando **37 prefixos únicos no monorepo** (zero colisão com os 33 preexistentes) e **4 protótipos oficiais (`R-P11`–`R-P14`)**.
- **Explicitamente fora de escopo:**
  - Custódia **Escrow** e pagamento via **Boleto** (excluídos conforme `TCGHub_Funcionalidades_Ricardo.docx` e especificações `R2`/`R4`, apesar de menções conceituais nos mockups visuais originais);
  - Sinais da Wishlist no motor de recomendação **`R3` (`F002`)**;
  - **Entregas preservadas:** `92/92` cenários BDD de Lucas Menezes, `9/9` de `R1 — Minha coleção`, `21/21` de `R2 — Comprar produto`, `10/10` de `R3 — Recomendação de cartas` e o espaço reservado de Thiago Medeiros (`adm`).

### 1.2 Trava Rígida de Padrões GoF (`Observer` Exclusivo)
- **Padrão GoF exclusivo de Ricardo Freitas (`Observer`):**
  1. **`IPedidoEventoObserver` / `PedidoEventoObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.compra`): sujeito publicador de eventos de pedido (`aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`, `aoReembolsarPedido`).
  2. **`WishlistAlertaObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.wishlist`): implementa integralmente `IPedidoEventoObserver` (`aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`, `aoReembolsarPedido` — sem os métodos legados `aoConfirmarPagamentoPresente`/`aoCancelarOuExpirarPresente`) além da interface SPI `IWishlistAlertaObserver` (`aoAlterarPrecoProduto`, `aoAlterarDisponibilidadeProduto`) em `dominio.loja.wishlist.spi`, e é conectado em `LojaInfraConfiguracao` (`infraestrutura.loja`) para:
     - Em `aoCriarPedido(pedidoId)`: operação *no-op* para `ReservaPresente` (pois `PresenteServico.comprarPresente` registra atomicamente a `ReservaPresente` inicial `RESERVADA`);
     - Reagir a `aoAprovarPagamento` efetivando `ReservaPresente` para `ADQUIRIDA` (`RN010`);
     - Reagir a `aoCancelarOuExpirarPedido` e `aoReembolsarPedido` liberando `ReservaPresente` para `LIBERADA` (`RN010`);
     - Reagir a `aoAlterarPrecoProduto` (disparado por `CatalogoLojaServico.atualizarPreco`) e `aoAlterarDisponibilidadeProduto` (disparado por `DisponibilidadeProdutoServico.atualizarQuantidadeTotal` e pela liberação de estoque em `DisponibilidadeEstoqueObserver`) avaliando `precoCondicaoAtendida` e `estoqueCondicaoAtendida` com histerese sem repetição (`RN005`, `RN006`, `RN011`).
- **Proibições absolutas da Trava GoF:**
  - **ZERO `Proxy`** em qualquer classe criada ou alterada por Ricardo Freitas (`dominio-loja`, `aplicacao.loja`, `infraestrutura.loja`, `ui.backend.loja`) e nos modelos `.cml` de `loja`.
  - **ZERO `Observer`** nos pacotes de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`).
  - **`Template Method`** permanece restrito às superclasses transversais do framework **D5** (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`).

### 1.3 Prova de Grafo Acíclico e Regras D5 / `@NullMarked`
- **Grafo acíclico oficial:** `loja → comunidade → adm → compartilhado`.
  - Em `ContextMap` (`tcghub/docs/loja/projeto.cml`): `loja Downstream-Upstream {compartilhado, adm, comunidade}`.
  - Em Maven (`tcghub/dominio-loja/pom.xml`): `tcghub-dominio-loja` depende unidirecionalmente de `tcghub-dominio-compartilhado`, `tcghub-dominio-adm` e `tcghub-dominio-comunidade`. Para `R1 RN007` (`ColecaoPessoal`), `WishlistServico` em `dominio-loja` consome `IColecaoPessoalRepositorio` / `ColecaoPessoalServico` (já em `dominio-comunidade`) ou uma porta SPI de domínio em `dominio-loja.wishlist.spi` adaptada em `infraestrutura.loja`, mantendo zero ciclos.
- **Qualidade D5 obrigatória:**
  - `@NullMarked` em `package-info.java` de todos os novos pacotes Java (`dominio.loja.wishlist`, `dominio.loja.wishlist.spi`, `aplicacao.loja.wishlist`, `aplicacao.loja.wishlist.spi`, `infraestrutura.loja.wishlist`, `ui.backend.loja.wishlist`).
  - **ZERO anotações Spring** nos módulos `dominio-*`.
  - **ZERO `@Transactional` manual** em controladores `ui-backend` (`PostMappingTransactionAttributeSource` gerencia transações em `@PostMapping`; expor endpoints `POST` para todas as mutações e usar `TransactionTemplate` nos repositórios/serviços de infraestrutura quando houver `PUT`/`DELETE` ou sincronização em observers).
  - **ZERO modelo anêmico:** invariantes de unicidade `(carta, condicaoDesejada)`, `quantidadeDesejada >= 1`, `precoAlvo > 0`, geração/rotação/revogação de token, histerese de `precoCondicaoAtendida`/`estoqueCondicaoAtendida`, cálculo de `quantidadeRestante()`, controle de cota e transições de `ReservaPresente` residem nas entidades e objetos de valor do agregado `Wishlist`.
  - **Precisão decimal (`BigDecimal`):** escala `2` e `RoundingMode.HALF_UP` para todos os valores monetários (`precoAlvo`, `menorPrecoCompativel`, valores de pedido e frete); `decimal(12,2)` no DBML.
  - **Persistência JPA com listas `@OneToMany`:** `WishlistRepositorioJpaImpl` (com `IWL_ITEM_WISHLIST`, `RPR_RESERVA_PRESENTE` e `NWL_NOTIFICACAO_WISHLIST`) injeta `PlatformTransactionManager` (`TransactionTemplate`) e executa `clear(); repositorioJpa.flush();` (de netos e filhos) antes de repovoar coleções ordenadas por `*_INDICE`, evitando violações de índice único durante o flush do Hibernate.
  - **Consultas de agregado único:** `buscarPor*` nos repositórios nunca retorna `Optional`; lança `AgregadoInexistenteExcecao` (precedida por `existePor*` quando a existência for opcional).

---

## 2. Matriz de Rastreabilidade Rigorosa (100%)

Todas as **11 Regras de Negócio (`RN001`–`RN011`) + `R1 RN007`**, os **7 Requisitos Funcionais (`RF001`–`RF007`)**, os **11 Cenários BDD** de [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) (`79` métodos de passo em [WishlistStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/wishlist/WishlistStepDefinitions.java), linhas `10–405`), o agregado e serviços de [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), todas as **4 novas tabelas** de [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) e os protótipos **`R-P11`–`R-P14`** estão rastreados 1:1 abaixo:

| Regra / RF (`F003.md`) | Cenários BDD (`wishlist.feature` — linhas exatas) e `WishlistStepDefinitions.java` | Modelo CML (`tcghub/docs/loja/projeto.cml`) | Modelo DBML (`tcghub/docs/loja/projeto.dbml`) | Protótipos (`R-P11`–`R-P14`) & Frontend |
| :--- | :--- | :--- | :--- | :--- |
| **`RN001` / `RF001` — CRUD de itens e quantidade positiva (`>= 1`)** | **Cenário 1** (`13–23`): Adicionar `"Nami OP-01"` (`Near Mint`, qtd `2`, alvo `40.00`, alertas ativos), consultar (`restante=2`), editar (`3`, `35.00`) e remover (steps `15–63`)<br>**Cenário 3** (`33–36`): Rejeitar quantidade `"0"` (steps `90–98`) | `Wishlist.{adicionarItem, editarItem, removerItem}`, `ItemWishlist`, `WishlistServico.{adicionarItem, editarItem, removerItem, consultarOuCriar}` | `WIS_WISHLIST`, `IWL_ITEM_WISHLIST` (`IWL_QUANTIDADE_DESEJADA`, `IWL_PRECO_ALVO`, `IWL_ALERTA_*`) | `R-P11` (`MyWishlistPage.tsx`), `R-P12` (`AddWishlistCardModal.tsx` em modo inclusão/edição) |
| **`RN002` / `RF001` — Unicidade `(carta, condicao)` permitindo condições distintas** | **Cenário 2** (`25–31`): Rejeitar duplicata `("Nami OP-01", "Near Mint")`, aceitar `("Nami OP-01", "Played")` (steps `65–88`) | `Wishlist.adicionarItem` (normalização de `condicaoDesejada` e verificação de duplicidade) | `IWL_ITEM_WISHLIST` índice único `(WIS_ID, IWL_CARTA_ID, IWL_CONDICAO_DESEJADA)` | `R-P12` exibe erro inline `422` se `(carta, condicao)` já existir e permite selecionar outra condição |
| **`R1 RN007` / `RF002` — Aviso não bloqueante de posse na coleção pessoal** | Integrado via `ColecaoPessoalServico.consultarAvisoPosseWishlist` (`SUM(quantidade)` todos idiomas/condições) | `WishlistServico.consultarQuantidadePossuida` (`comunidade`: `ColecaoPessoalServico` / `IColecaoPessoalRepositorio`) | `CPE_COLECAO_PESSOAL`, `ICP_ITEM_COLECAO_PESSOAL` (leitura desacoplada por SPI/repositório) | `R-P12` & `R-P11` exibem banner informativo `"Você já possui X exemplar(es) na sua coleção pessoal"` sem bloquear inclusão |
| **`RN003` / `RF003` — Privacidade padrão, token único, rotação, revogação e leitura restrita** | **Cenário 4** (`40–53`): Privada por padrão (`visitante-1` sem token rejeitado), habilitar -> `"tok-1"`, leitura por visitante, mutação rejeitada, desabilitar -> revoga `"tok-1"` (steps `100–163`) | `Wishlist.{habilitarCompartilhamento, rotacionarToken, desabilitarCompartilhamento}`, `WishlistRepository.buscarPorToken`, `WishlistServico.{habilitarCompartilhamento, rotacionarToken, desabilitarCompartilhamento, consultarPorToken}` | `WIS_WISHLIST` (`WIS_PUBLICA`, `WIS_TOKEN_PUBLICO [unique]`) | `R-P11` barra de compartilhamento (`Pública/Privada`, copiar link, rotacionar token) e `R-P14` (`/loja/wishlist/publica/:token`) somente leitura |
| **`RN004` / `RF004` — Item indisponível visível com compra bloqueada** | **Cenário 5** (`57–63`): `"Zoro"` (`Near Mint`) visível como indisponível quando só `"Played"` (`3`) tem estoque; compra rejeitada (steps `165–193`) | `ProdutoLoja` (`ativo && carta && condicao`), `DisponibilidadeProduto.quantidadeDisponivel()`, `PresenteServico.comprarPresente` | `IWL_ITEM_WISHLIST`, `PRD_PRODUTO`, `EST_DISPONIBILIDADE_PRODUTO`, `RES_RESERVA_ESTOQUE` | `R-P11` / `R-P14`: badge `Esgotado no Mercado` / botão `Indisponível para Compra` desabilitado |
| **`RN005`, `RN011` / `RF005` — Alerta de menor preço compatível com histerese `false -> true`** | **Cenário 6** (`67–78`): Alvo `50.00`; `60.00`/`55.00` -> `0` alertas; `48.00` -> `1` alerta (`48.00`); `45.00` -> `0` repetidos; `60.00` -> `49.00` -> `1` novo alerta (steps `195–243`) | `ItemWishlist.precoCondicaoAtendida`, `Wishlist.registrarNotificacao`, `WishlistServico.verificarAlertaPreco`, `WishlistAlertaObserver.aoAlterarPrecoProduto` | `IWL_ITEM_WISHLIST` (`IWL_PRECO_ALVO`, `IWL_ALERTA_PRECO_ATIVO`, `IWL_PRECO_CONDICAO_ATENDIDA`), `NWL_NOTIFICACAO_WISHLIST` (`NWL_TIPO = PRECO`) | `R-P11` / `R-P13`: banner de confirmação + painel de notificações com marcação de leitura e badge `Meta Atingida` |
| **`RN006`, `RN011` / `RF005` — Alerta de reposição com histerese `false -> true`** | **Cenário 7** (`80–86`): `"Robin"` (`Near Mint`) sem estoque -> recebe `2` -> `1` alerta; outra variante recebe `4` -> `0` repetidos (steps `245–268`) | `ItemWishlist.estoqueCondicaoAtendida`, `WishlistServico.verificarAlertaEstoque`, `WishlistAlertaObserver.aoAlterarDisponibilidadeProduto` | `IWL_ITEM_WISHLIST` (`IWL_ALERTA_ESTOQUE_ATIVO`, `IWL_ESTOQUE_CONDICAO_ATENDIDA`), `NWL_NOTIFICACAO_WISHLIST` (`NWL_TIPO = ESTOQUE`) | `R-P11` / `R-P13`: painel de notificações (`ESTOQUE`) e indicador `Em Estoque` |
| **`RN007`, `RN008` / `RF006` — Validação de endereço do destinatário e ocultação integral ao comprador** | **Cenário 8** (`90–95`): Dono sem endereço -> rejeição (steps `270–293`)<br>**Cenário 9** (`97–104`): Dono com `"Av. Brasil, 500..."` -> `Pedido(PRESENTE)` para `comprador="visitante-1"`, `destinatario="dono-1"`, endereço completo oculto no checkout, detalhe e rastreamento (steps `295–323`) | `PresenteServico.comprarPresente`, `EnderecoClienteRepository.listarPorUsuario`, `CompraServico.criarPedidoPresente`, `Pedido(tipo=PRESENTE, destinatario)` | `END_ENDERECO_ENTREGA`, `PED_PEDIDO` (`PED_COMPRADOR_ID`, `PED_DESTINATARIO_ID`, `PED_TIPO = PRESENTE`), `RPR_RESERVA_PRESENTE` | `R-P14` modal de checkout de presente (exibe apenas `@apelido` + aviso de entrega protegida) e `OrderTrackingPage.tsx` + `CheckoutPage.tsx` com endereço protegido |
| **`RN009` / `RF006` — Limite `RESERVADA + ADQUIRIDA <= desejada` ignorando pedidos pessoais** | **Cenário 10** (`108–116`): Desejada `2`; dono compra `3` em pedido normal (ignorado); `visitante-1` reserva `1`; `visitante-2` tenta `2` (rejeitado) e compra `1` (restante `0`) (steps `325–358`) | `ItemWishlist.{quantidadeReservada, quantidadeAdquirida, quantidadeRestante}`, `PresenteServico.comprarPresente` | `RPR_RESERVA_PRESENTE` (`RPR_STATUS`, `RPR_QUANTIDADE`), `PED_PEDIDO` (`PED_TIPO`) | `R-P14` exibe `Restam X para presentear` e bloqueia compra quando `quantidadeRestante == 0` |
| **`RN010` / `RF006` — Efetivação em `PAGO`, retenção em falha < 30 min e liberação em cancelamento/expiração** | **Cenário 11** (`118–127`): Falha de pagamento em `"ped-pres-1"` mantém `RESERVADA` + estoque reservado; expiração/cancelamento muda para `LIBERADA` (`restante=1`); aprovação de `"ped-pres-2"` muda para `ADQUIRIDA` (`1` adquirida, `0` restante) (steps `360–403`) | `WishlistAlertaObserver.{aoAprovarPagamento, aoCancelarOuExpirarPedido, aoReembolsarPedido}`, `Wishlist.{efetivarReservaPresente, liberarReservaPresente}`, `PedidoEventoObserver` | `RPR_RESERVA_PRESENTE` (`RESERVADA` / `ADQUIRIDA` / `LIBERADA`), `RES_RESERVA_ESTOQUE`, `PED_PEDIDO` | `R-P11` / `R-P14` refletem quantidades reservadas/adquiridas e `OrderTrackingPage` / `MyOrdersPage` refletem status do pedido de presente |
| **`RF007` — BFF, `AutenticacaoRecurso`, `HeaderNavbar`, `ProfileWishlistPreview`, atalhos na loja** | Integração ponta a ponta dos cenários `1–11` e navegação autenticada/pública | Todos os serviços do agregado `Wishlist` + `CompraServico` | `WIS_`, `IWL_`, `RPR_`, `NWL_` + tabelas de loja | `HeaderNavbar.tsx` (link real `/loja/wishlist`), `ProfileWishlistPreview.tsx`, `ProductDetailPage.tsx`, `FavoriteCardsSection.tsx`, `authApi.ts` |

---

## 3. Especificação de Domínio / Regras Críticas

### 3.1 Máquina de Estados de Histerese dos Alertas (`RN005`, `RN006`, `RN011`)
Para cada `ItemWishlist` pertencente a uma `Wishlist`:
- **Filtro canônico de variantes compatíveis:** considerar apenas instâncias de `ProdutoLoja` tais que:
  1. `produto.isAtivo() == true`;
  2. `produto.pertenceCarta() == true` (`tipoProduto == CARTA_AVULSA && produto.getCarta().isPresent()`) e `produto.getCarta().get().equals(item.getCarta())`;
  3. `produto.getCondicao()` presente e igual (case-insensitive / trim normalizado) a `item.getCondicaoDesejada()`;
  4. `disponibilidadeRepositorio.buscarPorProduto(produto.getIdentificador()).quantidadeDisponivel() > 0`.
- **Avaliação de Estoque (`RN006` + `RN011`):**
  - Seja `disponivelAgora = !variantesCompativeisDisponiveis.isEmpty()`.
  - Se `!item.isAlertaEstoqueAtivo()`: atualizar `estoqueCondicaoAtendida = disponivelAgora` (ou manter `false` quando desativado; ao reativar, inicializar com estado atual ou `false` conforme ação de edição — ver regra abaixo) sem gerar notificação.
  - Se `item.isAlertaEstoqueAtivo()`:
    - Se `!item.isEstoqueCondicaoAtendida() && disponivelAgora`: transiciona `estoqueCondicaoAtendida` para `true` e adiciona **1** `NotificacaoWishlist(ESTOQUE)` com mensagem informando a reposição da carta na condição desejada.
    - Se `item.isEstoqueCondicaoAtendida() && disponivelAgora`: **não** gera notificação (suprime spam).
    - Se `item.isEstoqueCondicaoAtendida() && !disponivelAgora`: rearma `estoqueCondicaoAtendida = false`.
- **Avaliação de Preço-Alvo (`RN005` + `RN011`):**
  - Seja `menorPrecoDisponivel = MIN(v.getPrecoAtual())` dentre `variantesCompativeisDisponiveis` (`Optional.empty()` se não houver variante disponível).
  - Seja `condicaoPrecoAgora = item.getPrecoAlvo().isPresent() && menorPrecoDisponivel.isPresent() && menorPrecoDisponivel.get().compareTo(item.getPrecoAlvo().get()) <= 0`.
  - Se `item.isAlertaPrecoAtivo()`:
    - Se `!item.isPrecoCondicaoAtendida() && condicaoPrecoAgora`: transiciona `precoCondicaoAtendida` para `true` e adiciona **1** `NotificacaoWishlist(PRECO)` informando o menor preço compatível formatado (ex.: `"48.00"` / `"R$ 48,00"`).
    - Se `item.isPrecoCondicaoAtendida() && condicaoPrecoAgora`: **não** gera notificação (mesmo se outra variante cair ainda mais, ex.: `48.00` -> `45.00`).
    - Se `item.isPrecoCondicaoAtendida() && !condicaoPrecoAgora`: rearma `precoCondicaoAtendida = false` (permitindo novo alerta em futura queda).
- **Ao editar item (`editarItem`):** se `precoAlvo` mudar ou `alertaPrecoAtivo` for ativado, rearmar `precoCondicaoAtendida = false` para permitir avaliação limpa no novo patamar; idem para `alertaEstoqueAtivo`.

### 3.2 Ciclo de Vida de `ReservaPresente`, Cota de Presentes e `TipoPedido.PRESENTE` (`RN007`–`RN010`)
1. **Extensão de `TipoPedido`, `Pedido` e `PedidoProjecao` (`dominio-loja.compra` e `aplicacao.loja.compra`):**
   - `TipoPedido`: adicionar `PRESENTE` ao enum (`COMPRA_DIRETA`, `PRESENTE`).
   - `Pedido`: adicionar fábrica estática `Pedido.criarPresente(comprador, destinatario, itens, enderecoEntrega, frete, metodoPagamento, criadoEm)`:
     - Exige `destinatario != null` e `!comprador.equals(destinatario)` (`Validate.isTrue(!comprador.equals(destinatario), "Não é permitido criar pedido de presente para si mesmo")`) — compras pessoais do proprietário utilizam exclusivamente `TipoPedido.COMPRA_DIRETA` via carrinho/checkout (`Pedido.criar`), reservando `TipoPedido.PRESENTE` estritamente a terceiros compradores (`RN007`, `RN009`).
     - Define `tipo = TipoPedido.PRESENTE`, `destinatario = Optional.of(destinatario)`, `status = StatusPedido.PENDENTE`, `expiraEm = criadoEm + 30 min`.
     - Mantém intacta `Pedido.criar(...)` para `TipoPedido.COMPRA_DIRETA` (`R2`).
   - `PedidoProjecao` e `IPedidoRepositorioJpa.pesquisar(...)`: incluir `p.destinatario` (`Optional<UsuarioIdentificador>`) na projeção para que `PedidoCompraControlador.paraResumoRecurso` devolva o destinatário real do pedido (em vez de repetir `p.getComprador()` na linha `207`) e aplique o mascaramento quando `tipo == PRESENTE`.
2. **Controle de Limite (`RN009`):**
   - Em `ItemWishlist`:
     - `quantidadeReservada() = SUM(r.quantidade para r em reservas onde r.status == StatusReservaPresente.RESERVADA)`
     - `quantidadeAdquirida() = SUM(r.quantidade para r em reservas onde r.status == StatusReservaPresente.ADQUIRIDA)`
     - `quantidadeRestante() = Math.max(0, quantidadeDesejada - quantidadeReservada() - quantidadeAdquirida())`
   - Pedidos `TipoPedido.COMPRA_DIRETA` nunca criam `ReservaPresente` em `ItemWishlist`, garantindo imunidade absoluta contra compras pessoais do dono (`RN009`).
3. **Criação Atômica do Presente (`PresenteServico.comprarPresente` — `RN004`, `RN007`, `RN008`, `RN009`):**
   - Verifica wishlist existente pelo `tokenPublico` e `wishlist.isPublica() == true` (`RN003`).
   - Rejeita explicitamente auto-presente quando `comprador.equals(wishlist.getUsuario())` (`Validate.isTrue(!comprador.equals(wishlist.getUsuario()), ...)`): compras pessoais do proprietário devem usar `TipoPedido.COMPRA_DIRETA` via carrinho/checkout; `TipoPedido.PRESENTE` é estritamente para terceiros compradores.
   - Localiza `ItemWishlist` pelo `itemId`.
   - Valida que o proprietário (`destinatario`) possui ao menos um `EnderecoCliente` válido cadastrado em `IEnderecoClienteRepositorio.listarPorUsuario(wishlist.getUsuario())` (`RN008`), selecionando o endereço principal (ou o primeiro válido).
   - Valida `quantidade >= 1` e `quantidade <= item.quantidadeRestante()` (`RN009`).
   - Valida `produto`: `produto.isAtivo()`, `produto.pertenceCarta()`, `produto.getCarta().get().equals(item.getCarta())`, mesma `condicaoDesejada` (normalizada), e `disponibilidade.quantidadeDisponivel() >= quantidade` (`RN004`).
   - Invoca `CompraServico.criarPedidoPresente(comprador, wishlist.getUsuario(), produtoId, quantidade, enderecoSnapshotDestinatario, modalidadeFrete, metodoPagamento)` — dentro da mesma transação, cria `Pedido(PRESENTE)` e publica `PedidoEventoObserver.notificarPedidoCriado(pedidoId)` (que reserva o estoque por 30 minutos via `DisponibilidadeEstoqueObserver`).
   - Registra `ReservaPresente(pedidoId, produtoId, quantidade, StatusReservaPresente.RESERVADA, agora, agora)` no `ItemWishlist` e persiste `wishlistRepositorio.alterar(wishlist)`.
4. **Transições Pós-Compra (`WishlistAlertaObserver` via `PedidoEventoObserver` — `RN010`):**
   - **Falha de tentativa de pagamento (`recusarPagamento`):** `Pedido` permanece `PENDENTE`; `PedidoEventoObserver` não dispara cancelamento; logo `ReservaPresente` permanece **`RESERVADA`** e `ReservaEstoque` permanece **`RESERVADA`** dentro dos 30 minutos.
   - **Pagamento aprovado (`aoAprovarPagamento(pedidoId)`):** se `wishlistRepositorio.existePorPedidoPresente(pedidoId)`, localiza a wishlist, transiciona `ReservaPresente` correspondente de `RESERVADA` para **`ADQUIRIDA`** de forma idempotente e persiste.
   - **Cancelamento, expiração ou reembolso (`aoCancelarOuExpirarPedido(pedidoId)` e `aoReembolsarPedido(pedidoId)`):** se `wishlistRepositorio.existePorPedidoPresente(pedidoId)`, transiciona `ReservaPresente` para **`LIBERADA`** de forma idempotente, restaura a cota `quantidadeRestante()` do item e reavalia disponibilidade (pois `DisponibilidadeEstoqueObserver` já liberou a reserva de estoque).

### 3.3 Mascaramento Integral de Endereço para o Comprador (`RN007`)
- **Regra de visibilidade:** Sempre que `Pedido.getTipo() == TipoPedido.PRESENTE`, o usuário autenticado for o `comprador` e `!comprador.equals(destinatario)` (e não for `ADMINISTRADOR`):
  - **Na Wishlist Pública (`GET /backend/loja/wishlist/publica/{token}`):** nunca incluir CEP, logradouro, número, complemento, bairro ou endereço completo do proprietário (expor apenas `proprietarioUsuario`, `proprietarioApelido` e boolean `destinatarioPossuiEnderecoValido`).
  - **No Resumo de Checkout de Presente (`POST /backend/loja/wishlist/publica/{token}/presentes/resumo`):** calcular o frete no backend usando o CEP real do `EnderecoCliente` do destinatário, retornando **apenas** `subtotalProdutos`, `valorFrete`, `valorDesconto`, `valorTotal`, `prazoEntregaDias`, `modalidadeFrete`, `metodoPagamento` e rótulo genérico `destinoMascarado: "Endereço protegido do destinatário"` — **jamais** retornar `cep`, `logradouro`, `numero`, `complemento` ou `bairro`.
  - **Nos Detalhes e Rastreamento de Pedido (`GET /backend/loja/pedidos/{pedidoId}` e demais respostas `PedidoDetalheRecurso`):** refatorar `PedidoCompraControlador.paraDetalheRecurso(Pedido pedido, UsuarioIdentificador solicitante, boolean ehAdmin)` (ou consultar `segurancaServico` / `usuarioAutenticado()` dentro do próprio método e expor o mesmo helper para `POST /backend/loja/wishlist/publica/{token}/presentes`), garantindo que **todos** os endpoints que devolvem `PedidoDetalheRecurso` (`incluir`, `detalhar`, `iniciarTentativa`, `confirmarPagamento`, `recusarPagamento`, `cancelar`, `reembolsar`, `expirar` e `POST /presentes`) apliquem o mascaramento `RN007` sempre que `pedido.getTipo() == TipoPedido.PRESENTE && !ehAdmin && !solicitante.equals(pedido.getDestinatario().orElse(null))`, retornando `EnderecoEntregaRecurso` mascarado:
    - `cep`: `"*****-***"`
    - `logradouro`: `"Endereço protegido do destinatário"`
    - `numero`: `"***"`
    - `complemento`: `null`
    - `bairro`: `"Protegido"`
    - `cidade`: `"Protegida"`
    - `uf`: `"**"`
    - Além disso, nos eventos e mensagens de rastreamento, nunca concatenar o endereço completo do destinatário.
  - *(Nota: como `PedidoResumoRecurso` de `GET /backend/loja/pedidos` não contém campos de endereço, basta preencher corretamente o campo `destinatario` com `p.getDestinatario()` e `tipo = "PRESENTE"`.)*

### 3.4 Integração `R1 RN007` (`ColecaoPessoal`)
- `WishlistServico.consultarQuantidadePossuida(usuario, carta)` consulta `ColecaoPessoalServico` / `IColecaoPessoalRepositorio` (`SUM(item.getQuantidade())` para todas as entradas com `item.getCarta().equals(carta)`).
- Quando `quantidadePossuida > 0`, o retorno da consulta de posse e dos itens da wishlist inclui `quantidadePossuidaColecao` e mensagem informativa não bloqueante (`"Você já possui X exemplar(es) desta carta na sua coleção pessoal"`), sem jamais impedir a inclusão na wishlist.

---

## 4. Contratos BFF REST / JSON (`ui-backend` ↔ `frontend`)

Todos os novos controladores residem em `com.cesar.tgchub.tcghub.ui.backend.loja.wishlist` sob `/backend/loja/wishlist/**`, sem `@Transactional` manual (todas as operações de escrita utilizam `@PostMapping` coberto por `PostMappingTransactionAttributeSource` do D5 e/ou `TransactionTemplate` em infraestrutura; endpoints `PUT`/`DELETE` opcionais delegam para os mesmos métodos de serviço).

### 4.1 Autorizações Planas em `AutenticacaoRecurso` e Política de Segurança (`SegurancaConfiguracao`)
1. **`AutenticacaoRecurso` (`GET /backend/autenticacao`):**
   Expor no nível raiz do JSON (compatível com `autorizacoesDe(...)` em `frontend/src/features/auth/api/authApi.ts`):
   ```json
   "wishlist": { "incluir": true, "buscar": true, "alterar": true, "excluir": true }
   ```
   *(Populado por `WishlistAutorizacoes` via `WishlistServico.criarAutorizacoes(Optional.empty())`, garantindo `false` para ações de escrita quando anônimo e `true` para `USUARIO`/`ADMINISTRADOR`.)*
2. **`SegurancaConfiguracao`:**
   - Adicionar `HttpMethod.GET` **`"/backend/loja/wishlist/publica/*"`** à lista `.permitAll()` para permitir leitura somente-leitura da wishlist compartilhada por visitantes (autenticados ou anônimos via link público).
   - Manter `/backend/loja/wishlist/**` (gerenciamento do proprietário) e `POST /backend/loja/wishlist/publica/*/presentes/**` (resumo e criação de pedido de presente) sob `.authenticated()`, exigindo usuário autenticado para comprar presente (`RN007`, `wishlist.feature` Cenários 8–10) ou alterar a wishlist (`RN003`).

### 4.2 Endpoints REST de Wishlist e Presentes

1. **`GET /backend/loja/wishlist`** *(proprietário autenticado)*
   - **Response `200 OK` (`WishlistVisaoRecurso`):**
     ```json
     {
       "wishlistId": "WIS-1",
       "usuario": "ricardo",
       "publica": true,
       "tokenPublico": "tok-ricardo-wishlist",
       "possuiEnderecoEntrega": true,
       "totalItens": 2,
       "totalAlertasAtivos": 2,
       "totalNotificacoesNaoLidas": 1,
       "itens": [
         {
           "itemWishlistId": "IWL-1",
           "cartaId": "OP01-016",
           "condicaoDesejada": "Near Mint",
           "quantidadeDesejada": 2,
           "quantidadeReservada": 1,
           "quantidadeAdquirida": 0,
           "quantidadeRestante": 1,
           "precoAlvo": 20.00,
           "alertaPrecoAtivo": true,
           "alertaEstoqueAtivo": true,
           "precoCondicaoAtendida": true,
           "estoqueCondicaoAtendida": true,
           "disponivel": true,
           "menorPrecoCompativel": 18.50,
           "quantidadeLojasDisponiveis": 1,
           "produtoSugeridoId": "PRD-OP01-016-NM",
           "quantidadePossuidaColecao": 2,
           "avisoPosseColecao": "Você já possui 2 exemplares desta carta na sua coleção pessoal",
           "criadoEm": "2026-12-02T14:00:00Z",
           "atualizadoEm": "2026-12-02T14:05:00Z",
           "notificacoes": [
             {
               "notificacaoId": "NWL-1",
               "tipo": "PRECO",
               "mensagem": "Nami (Near Mint) atingiu R$ 18,50 (abaixo da sua meta de R$ 20,00).",
               "criadoEm": "2026-12-02T14:05:00Z",
               "lidaEm": null
             }
           ],
           "card_set_id": "OP01-016",
           "card_name": "Nami",
           "set_id": "OP-01",
           "set_name": "Romance Dawn",
           "rarity": "R",
           "card_color": "Red",
           "card_type": "Character",
           "card_cost": "1",
           "card_power": "2000",
           "sub_types": "Straw Hat Crew",
           "counter_amount": 1000,
           "attribute": "Special",
           "market_price": 18.50,
           "inventory_price": 16.00,
           "card_image_id": "OP01-016",
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-016.jpg"
         }
       ]
     }
     ```
2. **`GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`** *(endpoint existente de `R1` em `ColecaoPessoalControlador`, opcionalmente espelhado em `GET /backend/loja/wishlist/posse/{cartaId}` — `R1 RN007`)*
   - Retorna `{ "cartaId": "OP01-016", "totalExemplares": 2, "possuiExemplares": true, "mensagem": "Você já possui 2 exemplares desta carta na sua coleção pessoal" }`.
3. **`POST /backend/loja/wishlist/itens/incluir`** *(proprietário autenticado)*
   - **Request:** `{ "cartaId": "OP01-003", "condicaoDesejada": "Near Mint", "quantidadeDesejada": 2, "precoAlvo": 40.00, "alertaPrecoAtivo": true, "alertaEstoqueAtivo": true }` (`precoAlvo` opcional/anulável).
   - **Response:** `200 OK` (`WishlistVisaoRecurso`) ou **`422 Unprocessable Content`** se `quantidadeDesejada <= 0`, `precoAlvo <= 0` ou duplicidade `(cartaId, condicaoDesejada)`.
4. **`POST /backend/loja/wishlist/itens/{itemId}/alterar`** *(e alias `PUT /backend/loja/wishlist/itens/{itemId}`)*
   - **Request:** `{ "quantidadeDesejada": 3, "precoAlvo": 35.00, "alertaPrecoAtivo": true, "alertaEstoqueAtivo": false }`.
   - **Response:** `200 OK` (`WishlistVisaoRecurso`) ou `422` se `quantidadeDesejada <= 0` (mantendo reservas existentes intactas, com `quantidadeRestante = max(0, desejado - reservada - adquirida)`).
5. **`POST /backend/loja/wishlist/itens/{itemId}/excluir`** *(e alias `DELETE /backend/loja/wishlist/itens/{itemId}`)*
   - Remove o item da wishlist do proprietário autenticado e retorna `200 OK` (`WishlistVisaoRecurso`).
6. **`POST /backend/loja/wishlist/compartilhamento/habilitar`**, **`POST .../compartilhamento/rotacionar`**, **`POST .../compartilhamento/desabilitar`**
   - Retornam `200 OK` (`WishlistVisaoRecurso`) com `publica` e `tokenPublico` atualizados (ou `null` ao desabilitar).
7. **`GET /backend/loja/wishlist/alertas`**, **`POST /backend/loja/wishlist/alertas/verificar`**, **`POST /backend/loja/wishlist/alertas/{notificacaoId}/ler`**
   - Listam as notificações persistidas (`NotificacaoWishlist`), executam verificação pontual de alertas sob histerese `RN011` e marcam `lidaEm = Instant.now()`, retornando os alertas/visão atualizados (`200 OK`).
8. **`GET /backend/loja/wishlist/publica/{token}`** *(público `permitAll`, somente leitura — `RN003`, `RN004`, `RN007`, `RN008`)*
   - **Response `200 OK` (`WishlistPublicaRecurso`):**
     ```json
     {
       "proprietarioUsuario": "ricardo",
       "proprietarioApelido": "Ricardo Freitas",
       "tokenPublico": "tok-ricardo-wishlist",
       "destinatarioPossuiEnderecoValido": true,
       "totalDesejos": 2,
       "prontosParaPresente": 1,
       "aguardandoReposicao": 1,
       "itens": [
         {
           "itemWishlistId": "IWL-1",
           "cartaId": "OP01-016",
           "condicaoDesejada": "Near Mint",
           "quantidadeDesejada": 2,
           "quantidadeReservada": 1,
           "quantidadeAdquirida": 0,
           "quantidadeRestante": 1,
           "disponivel": true,
           "podePresentear": true,
           "menorPrecoCompativel": 18.50,
           "variantesCompativeis": [
             {
               "produtoId": "PRD-OP01-016-NM",
               "nome": "Nami (Near Mint)",
               "condicao": "Near Mint",
               "precoAtual": 18.50,
               "quantidadeDisponivel": 8
             }
           ],
           "card_set_id": "OP01-016",
           "card_name": "Nami",
           "set_id": "OP-01",
           "set_name": "Romance Dawn",
           "rarity": "R",
           "card_color": "Red",
           "card_type": "Character",
           "card_cost": "1",
           "card_power": "2000",
           "sub_types": "Straw Hat Crew",
           "counter_amount": 1000,
           "attribute": "Special",
           "market_price": 18.50,
           "inventory_price": 16.00,
           "card_image_id": "OP01-016",
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-016.jpg"
         }
       ]
     }
     ```
   - **Nota estrita de privacidade (`RN007`):** **ZERO** campos de CEP, rua, número, bairro, cidade ou UF são incluídos em `WishlistPublicaRecurso`. Se o token for inválido, inexistente ou revogado, retorna **`404 Not Found`** / **`403 Forbidden`**.
9. **`POST /backend/loja/wishlist/publica/{token}/presentes/resumo`** *(autenticado)*
   - **Request:** `{ "itemWishlistId": "IWL-1", "produtoId": "PRD-OP01-016-NM", "quantidade": 1, "modalidadeFrete": "PAC", "metodoPagamento": "PIX" }`.
   - **Response `200 OK` (`ResumoCheckoutPresenteRecurso`):** `{ "subtotalProdutos": 18.50, "valorFrete": 18.00, "valorDesconto": 0.93, "valorTotal": 35.57, "prazoEntregaDias": 5, "metodoPagamento": "PIX", "modalidadeFrete": "PAC", "destinoMascarado": "Endereço protegido do destinatário" }`.
   - Retorna **`422`** se proprietário não possuir endereço válido (`RN008`), estoque incompatível/insuficiente (`RN004`) ou quantidade acima de `quantidadeRestante` (`RN009`).
10. **`POST /backend/loja/wishlist/publica/{token}/presentes`** *(autenticado)*
    - **Request:** `{ "itemWishlistId": "IWL-1", "produtoId": "PRD-OP01-016-NM", "quantidade": 1, "modalidadeFrete": "PAC", "metodoPagamento": "PIX" }`.
    - **Response `200 OK`:** `PedidoDetalheRecurso` (reutilizando o contrato de `PedidoCompraControlador`, com `tipo = "PRESENTE"`, `destinatario = "ricardo"` e `enderecoEntrega` integralmente mascarado).

---

## 5. Ponte Observers em `LojaInfraConfiguracao`

```text
1) Fluxo de Pedido (PedidoEventoObserver — Observer exclusivo de Ricardo)
CompraServico.{criarPedidoPresente, confirmarPagamento, cancelarPedido, expirarPedidosPendentes, reembolsarPedido}
  └─▶ PedidoEventoObserver (dominio-loja.compra)
        ├─▶ DisponibilidadeEstoqueObserver (dominio-loja.estoque)
        │     └─ em aoCancelarOuExpirarPedido -> se quantidadeDisponivel transicionar 0 -> >0:
        │          notifica IWishlistAlertaObserver.aoAlterarDisponibilidadeProduto(produtoId, novoDisp)
        ├─▶ CompraVerificadaPedidoObserver (infraestrutura.loja.compra -> F003)
        ├─▶ RecomendacaoPerfilObserver (dominio-loja.recomendacao -> R3)
        └─▶ WishlistAlertaObserver (dominio-loja.wishlist — @Bean em LojaInfraConfiguracao)
              ├─ aoCriarPedido(pedidoId):
              │    no-op para ReservaPresente (criada atomicamente em PresenteServico.comprarPresente)
              ├─ aoAprovarPagamento(pedidoId):
              │    se existePorPedidoPresente(pedidoId) -> ReservaPresente: RESERVADA -> ADQUIRIDA
              ├─ aoCancelarOuExpirarPedido(pedidoId):
              │    se existePorPedidoPresente(pedidoId) -> ReservaPresente: RESERVADA -> LIBERADA
              └─ aoReembolsarPedido(pedidoId):
                   se existePorPedidoPresente(pedidoId) -> ReservaPresente: ADQUIRIDA/RESERVADA -> LIBERADA
                   (métodos legados aoConfirmarPagamentoPresente / aoCancelarOuExpirarPresente removidos do modelo CML)

2) Fluxo de Preço e Reposição Manual de Estoque
CatalogoLojaServico.atualizarPreco(produtoId, novoPreco)
  └─▶ IWishlistAlertaObserver.aoAlterarPrecoProduto(produtoId, novoPreco)
        └─▶ avalia ItemWishlists da carta/condição com histerese (false -> true gera NWL PRECO)

DisponibilidadeProdutoServico.atualizarQuantidadeTotal(produtoId, novaQtd)
  └─▶ IWishlistAlertaObserver.aoAlterarDisponibilidadeProduto(produtoId, novoDisponivel)
        └─▶ avalia ItemWishlists da carta/condição com histerese (false -> true gera NWL ESTOQUE e reavalia PRECO)
```

- **Por que esta arquitetura preserva 100% de conformidade:**
  1. `WishlistAlertaObserver` reside em `dominio-loja.wishlist` como classe Java pura (`@NullMarked`, **0** anotações Spring, **0** `Proxy`), implementando `IPedidoEventoObserver` e `IWishlistAlertaObserver`.
  2. `LojaInfraConfiguracao` declara `@Bean WishlistAlertaObserver`, injeta-o na lista `observadoresAdicionais` do `@Bean PedidoEventoObserver` e o injeta nos serviços/observers interessados via SPI `IWishlistAlertaObserver` (com coleção opcional padrão vazia para não quebrar testes unitários isolados de `CatalogoLojaServico`/`DisponibilidadeProdutoServico`/`DisponibilidadeEstoqueObserver`).
  3. Zero alteração nos pacotes de Lucas Menezes (`comunidade.perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`).

---

## 6. Arquitetura Frontend (`/frontend/`) & Design System Stitch (`R-P11`–`R-P14`)

- **Rotas em `frontend/src/routes/index.tsx`:**
  - **`/loja/wishlist`** (protegida sob `ProtectedRoute` com `exigirAutenticacao`, lazy loading `MyWishlistPage.tsx` + `carregarMinhaWishlist`);
  - **`/loja/wishlist/publica/:token`** (rota pública no `AppShell`, lazy loading `SharedWishlistPage.tsx` + `carregarWishlistPublica`, permitindo visualização somente-leitura por visitantes anônimos e redirecionando para `/login?retorno=...` apenas se o visitante não autenticado clicar em comprar presente).
- **Substituição de Stubs e Integrações Existentes:**
  1. **`HeaderNavbar.tsx`:** substituir o botão stub `"Wishlist"` na barra desktop (`linhas 141–147`, que disparava toast `"Wishlist disponível em breve."`) por `<Link to="/loja/wishlist">` com indicador de página ativa (`emWishlist`), **E** adicionar explicitamente a entrada `<Link to="/loja/wishlist">` dentro da gaveta mobile `lg:hidden` (`linhas 268–373`, atualmente ausente), fechando a gaveta via `definirGavetaAberta(false)`.
  2. **`ProfileWishlistPreview.tsx` (`ProfilePage.tsx`):** substituir o link estático `tcghub.com/w/${perfil.usuario}` preservando integralmente `RN003` e sem alterar `PerfilVisualizacaoRecurso` / `PerfilComunitarioControlador` de Lucas Menezes:
     - Quando for o **próprio perfil** (`perfil.ehProprietario || usuarioAutenticado?.usuario === perfil.usuario`), consultar `GET /backend/loja/wishlist` e exibir o status real de compartilhamento (`Pública` / `Privada`), o link real `/loja/wishlist/publica/${tokenPublico}` (quando ativa), botão copiar e atalho `<Link to="/loja/wishlist">`;
     - Quando for **visitante** em `/comunidade/perfil/:id`, **NÃO** consultar nem expor `tokenPublico` por `usuario` (nem criar endpoint username → token), mantendo `RN003` inviolada; exibir apenas um aviso informativo claro de que wishlists compartilhadas são acessadas estritamente pelo link público secreto fornecido pelo proprietário (`/loja/wishlist/publica/:token`).
  3. **`ProductDetailPage.tsx` & `FavoriteCardsSection.tsx`:** adicionar botão/modal `"Adicionar à Wishlist"` abrindo o fluxo `R-P12` pré-selecionado na carta atual (e consumindo `R1 RN007` para exibir o aviso de exemplares já possuídos na coleção pessoal).
  4. **`OrderTrackingPage.tsx` (`linhas 160–174`) & `CheckoutPage.tsx` (`linhas 266–283`):** quando `pedido.tipo === 'PRESENTE'` (`pedidoAtivo.tipo === 'PRESENTE'`) e o endereço vier mascarado do backend (ou comprador não for o destinatário/admin), renderizar explicitamente o card de entrega protegida (`"Endereço protegido do destinatário"` + aviso de privacidade `RN007`) em vez de exibir campos crus de `enderecoEntrega` (`logradouro`, `numero`, `complemento`, `bairro`, `cidade`, `uf`, `cep`) — garantindo proteção inclusive na retomada de pagamento pendente dentro dos 30 minutos via `Concluir Pagamento` em `/loja/checkout?pedidoId=...` (Cenário 11).
  5. **`authApi.ts`:** estender `Usuario` com `wishlist?: IAgregadoAutorizacoes`.
- **Atualizações Obrigatórias em Testes Vitest Pré-R4 (Etapa 3b):**
  - `frontend/src/features/store/recommendations/pages/RecommendationsPage.test.tsx:238-239`: atualizar `getByRole('button', { name: 'Wishlist' })` para `getByRole('link', { name: 'Wishlist' })` com `href="/loja/wishlist"`.
  - `frontend/src/features/store/checkout/pages/ProductDetailPage.test.tsx:85,158`: atualizar a asserção `"sem Wishlist R4"` (`queryByText(/Wishlist/i)).not.toBeInTheDocument()`) para validar a presença do novo atalho `"Adicionar à Wishlist"`.
- **Estrutura de Arquivos (`frontend/src/features/store/wishlist/` e `stores/`):**
  - `frontend/src/stores/wishlistUiStore.ts` (`filtroDisponibilidade: 'TODOS' | 'EM_ESTOQUE' | 'ESGOTADOS' | 'COM_ALERTA'`, `ordenacao`, `modalAdicionarAberto`, `itemEmEdicaoId`, `cartaPreSelecionadaId`, `gavetaAlertasAberta`, `modalPresenteItemId`, `filtroPublica`, `bannerFeedback`, `resetarEstadoUi()`).
  - `types/wishlist.types.ts`, `api/wishlistApi.ts`, `api/wishlistQueries.ts` (`queryOptions`, `useSuspenseQuery`, `useMutation` invalidando `['loja', 'wishlist']`, `['loja', 'wishlist', 'alertas']`, `['loja', 'wishlist', 'publica']`, `['loja', 'pedidos']`, `['loja', 'catalogo']`).
  - `components/`: `WishlistCardItem.tsx`, `AddWishlistCardModal.tsx` (`R-P12` inclusão/edição + `R1 RN007`), `WishlistAlertsDrawer.tsx` (`R-P13`), `WishlistSharingBar.tsx`, `GiftCheckoutModal.tsx` (`R-P14` + `RN007`–`RN009`).
  - `pages/`: `MyWishlistPage.tsx` (`R-P11` & `R-P13`), `SharedWishlistPage.tsx` (`R-P14`).
- **Fidelidade Stitch e Exclusões:**
  - 100% Tailwind CSS v4 + `frontend/src/styles/tokens.css` (*Nautical Blue & White Marketplace*, `Montserrat` + `Inter`, `.tabular-price`), zero Bootstrap e zero Angular.
  - **Exclusões obrigatórias na UI:** NÃO exibir textos/badges de **Escrow**, **Boleto** ou `"Painel do Administrador"` fora de escopo nos cards/banners da wishlist (`R-P11`–`R-P14`).

---

## 7. Inventário por Módulo (Etapa 3) e Plano de Testes / Aceite (Etapa 4)

### 7.1 Inventário por Módulo (`Etapa 3`)
1. **`tcghub/dominio-loja` (`@NullMarked`, 0 Spring):**
   - `com.cesar.tgchub.tcghub.dominio.loja.wishlist` (+ `.spi`):
     - `WishlistIdentificador`, `ItemWishlistIdentificador`, `NotificacaoWishlistIdentificador`, `StatusReservaPresente` (`RESERVADA`, `ADQUIRIDA`, `LIBERADA`), `TipoNotificacaoWishlist` (`PRECO`, `ESTOQUE`), `ReservaPresente`, `NotificacaoWishlist`, `ItemWishlist`, `Wishlist`, `WishlistAutorizacoes`, `IWishlistRepositorio`, `IWishlistAlertaObserver`, `WishlistServico`, `PresenteServico`, `WishlistAlertaObserver`.
   - Extensões controladas em `dominio-loja`:
     - `compra/TipoPedido.java` (`PRESENTE`), `compra/Pedido.java` (`Pedido.criarPresente`), `compra/CompraServico.java` (`criarPedidoPresente`);
     - `catalogo/ProdutoLoja.java` + `CatalogoLojaServico.java` (`atualizarPreco` notificando `IWishlistAlertaObserver`);
     - `estoque/DisponibilidadeProduto.java` + `DisponibilidadeProdutoServico.java` + `DisponibilidadeEstoqueObserver.java` (`atualizarQuantidadeTotal` e disparo de reposição em liberação de reserva).
   - `src/test/java/com/cesar/tgchub/tcghub/dominio/loja/wishlist/WishlistStepDefinitions.java`: implementação integral dos **79 métodos de passo** (`21` `@Dado`, `27` `@Quando`, `31` `@Entao`, **0 `PendingException`**), usando serviços reais de domínio + SPIs mockadas com `LinkedHashMap` + `Clock.fixed(...)`.
2. **`tcghub/aplicacao` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.aplicacao.loja.compra`: estender `PedidoProjecao` com `Optional<UsuarioIdentificador> destinatario`.
   - `com.cesar.tgchub.tcghub.aplicacao.loja.wishlist` (+ `.spi`): `WishlistResumoProjecao`, `WishlistAplicacaoServico`, `IWishlistAplicacaoRepositorio`.
3. **`tcghub/infraestrutura` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.infraestrutura.loja.wishlist`: entidades JPA (`WishlistJpa` -> `WIS_WISHLIST`, `ItemWishlistJpa` -> `IWL_ITEM_WISHLIST`, `ReservaPresenteJpa` -> `RPR_RESERVA_PRESENTE`, `NotificacaoWishlistJpa` -> `NWL_NOTIFICACAO_WISHLIST`), `IWishlistRepositorioJpa`, `WishlistRepositorioJpaImpl` (com `PlatformTransactionManager` / `TransactionTemplate` + `clear(); flush();`), `WishlistAplicacaoRepositorio`, e `@DataJpaTest`.
   - `infraestrutura.loja.compra`: atualizar `IPedidoRepositorioJpa` para projetar `p.destinatario` em `PedidoProjecao`.
   - `LojaInfraConfiguracao.java`: registrar `@Bean WishlistAlertaObserver`, `@Bean WishlistServico`, `@Bean PresenteServico`, e incluir `wishlistAlertaObserver` no `@Bean PedidoEventoObserver`.
4. **`tcghub/ui-backend` (`@NullMarked`, 0 `@Transactional` manual):**
   - `com.cesar.tgchub.tcghub.ui.backend.loja.wishlist`: `WishlistControlador`, `WishlistPublicaControlador` + DTOs (`WishlistVisaoRecurso`, `WishlistPublicaRecurso`, `ItemWishlistRecurso`, `ItemWishlistPublicoRecurso`, `ResumoCheckoutPresenteRecurso`, requests).
   - `PedidoCompraControlador`: projetar `destinatario` real no `PedidoResumoRecurso` e refatorar `paraDetalheRecurso(Pedido pedido, UsuarioIdentificador solicitante, boolean ehAdmin)` para aplicar mascaramento integral de `EnderecoEntregaRecurso` em **todos** os endpoints que retornam `PedidoDetalheRecurso` (`incluir`, `detalhar`, `iniciarTentativa`, `confirmarPagamento`, `recusarPagamento`, `cancelar`, `reembolsar`, `expirar` e `POST /presentes`) quando `pedido.getTipo() == TipoPedido.PRESENTE && !ehAdmin && !solicitante.equals(pedido.getDestinatario().orElse(null))`.
   - `SegurancaConfiguracao`: liberar `GET /backend/loja/wishlist/publica/*` via `.permitAll()`, mantendo mutações e compra de presente autenticadas.
   - `AutenticacaoRecurso` + `AutenticacaoControlador`: expor `wishlist`.
   - `LojaConfiguracao.java`: seeds idempotentes para `ricardo` (ex.: wishlist compartilhada com token determinístico e itens de exemplo alinhados ao catálogo de `LojaConfiguracao`) preservando `PED-1001` e `CartaPopular`.
   - `@SpringBootTest`: testes de integração dos endpoints REST da wishlist privada/pública, `R1 RN007`, alertas sem repetição, checkout de presente, mascaramento de endereço para comprador, `422` por ausência de endereço/estoque/cota e autorizações em `/backend/autenticacao`.
5. **`frontend/`:** `features/store/wishlist/`, `stores/wishlistUiStore.ts`, `routes/index.tsx`, `HeaderNavbar.tsx` (desktop + gaveta mobile `lg:hidden`), `ProfileWishlistPreview.tsx`, `ProductDetailPage.tsx`, `FavoriteCardsSection.tsx`, `OrderTrackingPage.tsx`, `CheckoutPage.tsx` (mascaramento `RN007` na retomada de pagamento de presente), `authApi.ts`, atualização dos testes `RecommendationsPage.test.tsx` e `ProductDetailPage.test.tsx`, e novos testes Vitest da wishlist.

### 7.2 Plano de Testes e Critérios de Aceite (`Etapa 4`)
1. **Modelagem (`validar-modelo`):** `5/5` arquivos `.cml` validados com `has been validated without errors.` e `37/37` prefixos DBML únicos.
2. **Suíte BDD (`wishlist.feature`):** **`11/11` cenários verdes** com **0 `PendingException`**.
3. **Regressão Completa e Dry-Run:**
   - `92/92` cenários Lucas + `9/9` R1 + `21/21` R2 + `10/10` R3 + `11/11` R4 = **`143/143` cenários reais verdes** (`42/42` em `dominio-loja`).
   - Dry-run global Cucumber (`dominio-adm,dominio-comunidade,dominio-loja`): **`250/250` verde**.
4. **Compilação, JPA, Spring Boot e Frontend:**
   - `mvn -o -f tcghub/pom.xml clean test-compile -pl ui-backend -am` (ErrorProne `2.50.0` + NullAway `0.14.1` limpos).
   - `@DataJpaTest` em `infraestrutura` e `@SpringBootTest` em `ui-backend` 100% verdes.
   - `pnpm --dir frontend test && pnpm --dir frontend build` com código de saída `0`.
5. **Smoke Test Live (Docker + Vite):**
   - `tcghub/compose.yaml` (`POSTGRES_PORT=15432 BACKEND_PORT=18080`, **nunca executar `docker compose down`**) + Vite (`:5173`), validando persistência real em PostgreSQL, CRUD de wishlist, aviso `R1 RN007`, token público, compra de presente com mascaramento de endereço e transições de `ReservaPresente` + `NotificacaoWishlist`, com restauração limpa do banco após testes.

---

## 8. Estratégia de Commits Incrementais (Conventional Commits em Inglês)

> [!CAUTION]
> **Higiene de Git:** Existem 29 arquivos de metadados Eclipse IDE (`.project`, `.classpath`, `.settings/*.prefs`) atualmente staged no índice (`A`). Os commits da `R4` **DEVEM** ser feitos especificando explicitamente os caminhos de `R4` (ou removendo os arquivos de IDE do staging sem perder alterações de código), garantindo que **nenhum** arquivo `.project`/`.classpath`/`.settings/`, `.env`, `target/` ou `node_modules/` seja incluído. **Nunca** executar `git push` nem `docker compose down`.

1. *(Etapa 1 — Planejamento)* `docs(plan): add R4 Wishlist spec, CML/DBML models, prototypes, and technical plan`
2. *(Etapa 2 — Auditoria Planejamento)* `docs(reports): add R4 planning audit report and AI interaction log`
3. *(Etapa 3 — Implementação)*:
   - `feat(loja): implement R4 Wishlist aggregate, PresenteServico, and WishlistAlertaObserver`
   - `test(bdd): automate R4 Wishlist Cucumber StepDefinitions`
   - `feat(aplicacao): add R4 wishlist projections and PedidoProjecao destinatario`
   - `feat(infraestrutura): add R4 JPA persistence and WishlistAlertaObserver wiring`
   - `feat(ui-backend): add R4 wishlist REST endpoints, gift address masking, and auth flags`
   - `feat(frontend): implement R4 Stitch wishlist pages, public sharing, and gift checkout`
4. *(Etapas 4/5 — QA e Auditoria Final)* `docs(reports): add R4 final audit report and AI interaction log`
