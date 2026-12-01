# Plano Técnico de Implementação — Etapa R2: `F001 — Comprar produto` (`loja`)

> [!IMPORTANT]
> Este plano consolida a arquitetura, a matriz de rastreabilidade 100%, a trava rígida GoF (`Observer` exclusivo), a prova de grafo acíclico, o contrato `https://optcgapi.com`, os contratos BFF REST/JSON, a arquitetura React Stitch, a ponte `PedidoEventoObserver` → `CompraVerificada` (`F003`) em `infraestrutura.loja` e a estratégia de testes e commits da funcionalidade **`R2 — Comprar produto`** (`loja / F001`), em estrita conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [F001.md](../../tcghub/docs/loja/funcionalidades/F001.md), [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) e [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx).
> **Restrição desta etapa (Etapa 1/2):** Nenhuma linha de código Java, migração SQL ou React/TypeScript deve ser criada ou alterada antes da validação do `Supervisor` (Etapa 2) e da confirmação explícita do usuário no Gate.

---

## 1. Escopo, Trava GoF, Grafo Acíclico e Padrões D5

### 1.1 Escopo Estrito de `R2 — Comprar produto`
- **Incluído em `R2` (`loja / F001`):**
  - **5 Requisitos Funcionais:** `RF001 Catálogo` (filtros por coleção, cor, raridade, tipo, preço e variantes comerciais de uma mesma carta), `RF002 Carrinho` (sem reserva antecipada, consolidação e edição/remoção), `RF003 Checkout` (endereços salvos com snapshot no pedido, simulação `PAC`/`SEDEX`, prévia de valores com desconto de 5% no `PIX` sobre o subtotal e criação do pedido `PENDENTE` com reserva de 30 min e preço congelado), `RF004 Pagamento` (tentativas `CARTAO`/`PIX`, retentativa sem reinício do prazo, invalidação da tentativa anterior, confirmação idempotente e conciliação/estorno para pagamento tardio ou divergente) e `RF005 Pedidos` (histórico privado do usuário, detalhes, timeline de eventos e rastreamento de `Envio`).
  - **10 Regras de Negócio (`RN001`–`RN010`)**, **21 cenários BDD** (97 métodos de passo — `31` `@Dado`, `28` `@Quando`, `38` `@Entao` — em [ComprarProdutoStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/compra/ComprarProdutoStepDefinitions.java)), **13 tabelas DBML (`PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_`)** e **9 protótipos oficiais (`R-P01`–`R-P09`)**.
- **Explicitamente fora de escopo:**
  - **Boleto** e **Escrow** (eventualmente ilustrados nos protótipos visuais originais, mas fora de escopo funcional de `R2`);
  - **`R3 — Recomendação de cartas`** e **`R4 — Wishlist`** (preservados intactos em `tcghub/docs/loja/projeto.cml` e suas respectivas `.feature`, sem implementação nesta etapa);
  - **Entregas de Lucas Menezes (`92/92` cenários BDD + `AvaliacaoProdutoControladorTest` + `CardReviewDetailPage.test.tsx`), `R1 — Minha coleção` (`9/9` cenários BDD) e espaço reservado de Thiago Medeiros (`adm`)**, que permanecem 100% preservados.

### 1.2 Trava Rígida de Padrões GoF (`Observer` Exclusivo)
- **Padrão GoF exclusivo de Ricardo Freitas (`Observer`):**
  1. **`IPedidoEventoObserver` / `PedidoEventoObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.compra`): publica os eventos `notificarPedidoCriado`, `notificarPagamentoAprovado`, `notificarPedidoCanceladoOuExpirado` e `notificarPedidoReembolsado` para lista de observadores registrados em configuração Spring (`LojaConfiguracao` / `LojaInfraConfiguracao`).
  2. **`IDisponibilidadeEstoqueObserver` / `DisponibilidadeEstoqueObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.estoque`): observa eventos do ciclo de vida do pedido para coordenar `reservar` (30 min), `efetivarReserva` (baixa definitiva idempotente) e `liberarReserva` (expiração/cancelamento).
  3. **Ponte `CompraVerificadaPedidoObserver`** (`com.cesar.tgchub.tcghub.infraestrutura.loja.compra`): listener registrado via `observadoresAdicionais` no `PedidoEventoObserver` para alimentar `CompraVerificada` (`F003`), mantendo `dominio-loja` livre de acoplamento com regras de avaliação de comunidade.
- **Proibições absolutas da Trava GoF:**
  - **ZERO `Proxy`** em qualquer classe criada ou alterada por Ricardo Freitas (`dominio-loja`, `aplicacao.loja`, `infraestrutura.loja`, `ui.backend.loja`).
  - **ZERO `Observer`** nos pacotes de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`).
  - **`Template Method`** permanece restrito às superclasses transversais do framework **D5** (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`).

### 1.3 Prova de Grafo Acíclico e Regras D5 / `@NullMarked`
- **Grafo acíclico oficial:** `loja → comunidade → adm → compartilhado`.
  - Em `ContextMap` (`tcghub/docs/loja/projeto.cml`): `loja Downstream-Upstream {compartilhado, adm, comunidade}`.
  - Em Maven (`tcghub/dominio-loja/pom.xml`): `tcghub-dominio-loja` passará na Etapa 3 a depender de `tcghub-dominio-compartilhado`, `tcghub-dominio-adm` (`ColecaoIdentificador`) e `tcghub-dominio-comunidade` (`CartaIdentificador`, `ICatalogoCartaConsulta` se necessário ou metadados via `infraestrutura`). Nenhum módulo upstream (`dominio-comunidade`, `dominio-adm`, `dominio-compartilhado`) depende de `tcghub-dominio-loja`.
  - **Identificadores em CML vs. Java:**
    - Em `.cml`, `loja/projeto.cml` referencia `UsuarioIdentificador` (`compartilhado`), `ColecaoIdentificador` (`adm`), `CartaIdentificador` (`comunidade`), `ProdutoIdentificador` e `PedidoIdentificador` (`comunidade.compraverificada`), evitando redeclarações ambíguas entre Bounded Contexts.
    - Em Java (`dominio-loja`), `ProdutoLoja` utiliza `com.cesar.tgchub.tcghub.dominio.loja.catalogo.ProdutoIdentificador` (e mapeamento opcional `CartaIdentificador` → `card_set_id`), e `Pedido` utiliza `com.cesar.tgchub.tcghub.dominio.loja.compra.PedidoIdentificador`; na camada `infraestrutura.loja`, a ponte traduz explicitamente para `com.cesar.tgchub.tcghub.dominio.comunidade.compraverificada.PedidoIdentificador` e `ProdutoIdentificador` (usando `card_set_id` quando produto de carta).
- **Qualidade D5 obrigatória:**
  - `@NullMarked` em `package-info.java` de todos os pacotes Java (validado com ErrorProne `2.50.0` + NullAway `0.14.1`).
  - **ZERO anotações Spring** nos módulos `dominio-*`.
  - **ZERO `@Transactional` manual** em controladores `ui-backend` (`PostMappingTransactionAttributeSource` envolve todos os `@PostMapping`).
  - **ZERO modelo anêmico:** todas as invariantes e cálculos ficam em `ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `Pedido`, `DisponibilidadeProduto` e seus VOs (`ItemPedido`, `TentativaPagamento`, `ConciliacaoPagamento`, `TarifaFrete`, `EnderecoEntrega`, `Envio`, `ReservaEstoque`).
  - **Monetário em `BigDecimal`:** escala `2` com `RoundingMode.HALF_UP` para `precoAtual`, `precoUnitario`, `subtotalProdutos`, `valorFrete`, `valorDesconto` (5% sobre `subtotalProdutos` no `PIX`), `valorTotal`, `valor` da tentativa e `valorRecebido`/`valorEsperado` da conciliação.
  - **Persistência JPA com listas `@OneToMany`:** repositórios com listas filhas (`CarrinhoRepositorio`, `PedidoRepositorio`, `DisponibilidadeProdutoRepositorio`) seguem o padrão validado de `R1` (`ColecaoPessoalRepositorio`) injetando `PlatformTransactionManager` (`TransactionTemplate`) e executando `existente.getItens().clear(); repositorioJpa.flush();` antes de repovoar filhos com `*_INDICE` único, evitando violações de índice único durante o flush do Hibernate.
  - **Consultas de agregado único:** `buscarPor*` nos repositórios nunca retorna `Optional`; lança `AgregadoInexistenteExcecao`.

---

## 2. Matriz de Rastreabilidade Rigorosa (100%)

Todas as **10 Regras de Negócio (`RN001`–`RN010`)**, os **21 Cenários BDD** de [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) (linhas `14–194`), todos os agregados/serviços/observers de [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), todas as **13 tabelas** de [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) e os **9 protótipos (`R-P01`–`R-P09`)** estão rastreados 1:1 abaixo:

| Regra de Negócio (`F001.md`) | Cenários BDD (`comprar-produto.feature` — 21 cenários, linhas exatas) e `ComprarProdutoStepDefinitions.java` | Modelo CML (`tcghub/docs/loja/projeto.cml`) | Modelo DBML (`tcghub/docs/loja/projeto.dbml`) | Protótipos (`R-P01`–`R-P09`) & Rotas Frontend |
| :--- | :--- | :--- | :--- | :--- |
| **RF001 / RN001 — Catálogo, variantes e quantidade positiva ≤ disponível** | **Cenário 1** (`14–17`): Filtros catálogo (`OP-01`, `Vermelho`, `SR`, `Character`, `10.00`–`100.00`; steps `20–33`)<br>**Cenário 2** (`19–22`): Variantes `Near Mint` (`45.00`, `3`) vs. `Played` (`30.00`, `2`) (steps `35–48`)<br>**Cenário 5** (`39–45`): Alterar e remover do carrinho (steps `100–118`)<br>**Cenário 6** (`49–55`): Rejeitar `0` e `-2` no carrinho (steps `120–128`)<br>**Cenário 7** (`57–61`): Rejeitar `4 > disponível (5 - 2 = 3)` (steps `55–58, 120–133`) | `ProdutoLoja` (`FiltroCatalogoLoja`, `CatalogoLojaServico`), `DisponibilidadeProduto.quantidadeDisponivel()`, `Carrinho.{adicionarProduto, alterarQuantidade, removerProduto}`, `CarrinhoServico` | `PRD_PRODUTO` (`PRD_CARTA_ID`, `PRD_CONDICAO`, `PRD_PRECO_ATUAL`, `PRD_ATIVO`), `EST_DISPONIBILIDADE_PRODUTO` (`EST_QUANTIDADE_TOTAL`), `RES_RESERVA_ESTOQUE`, `CAR_CARRINHO`, `ICA_ITEM_CARRINHO` | `R-P01` (`/loja/catalogo`), `R-P02` (`/loja/produtos/:produtoId`), `/loja/carrinho` |
| **RF002 / RN002 — Carrinho sem reserva; reserva 30 min e preço congelado no pedido** | **Cenário 3** (`24–30`): Adicionar `2` ao carrinho mantendo `reservado = 0`, `disponível = 5` (steps `50–78`)<br>**Cenário 4** (`32–37`): Consolidar `2 + 1 = 3` em 1 item (steps `80–98`)<br>**Cenário 8** (`65–72`): Criar pedido `PENDENTE` com prazo `30` min, `reservado = 2`, `disponível = 3`, `precoUnitario = 50.00` congelado (steps `135–168`)<br>**Cenário 9** (`74–79`): Impedir `cliente-2` de comprar unidades reservadas por `cliente-1` (steps `170–188`) | `Carrinho` (sem reserva), `Pedido` (`ItemPedido.precoUnitario`, `criadoEm`, `expiraEm`), `DisponibilidadeProduto.reservar`, `DisponibilidadeEstoqueObserver.aoCriarPedido`, `PedidoEventoObserver.notificarPedidoCriado`, `CompraServico.criarPedido` | `CAR_CARRINHO`, `ICA_ITEM_CARRINHO` (unique `(CAR_ID, ICA_PRODUTO_ID)`), `PED_PEDIDO` (`PED_STATUS`, `PED_CRIADO_EM`, `PED_EXPIRA_EM`), `IPE_ITEM_PEDIDO` (`IPE_PRECO_UNITARIO`), `RES_RESERVA_ESTOQUE` (`RES_STATUS`, `RES_EXPIRA_EM`) | `R-P02`, `R-P03` (`/loja/carrinho`, `/loja/checkout`) |
| **RN003 — Cálculo de frete (`PAC` / `SEDEX`) por CEP e peso** | **Cenário 10** (`83–91`): `2×200g = 400g`, CEP `01310-100` → `PAC` `18.00` (`5` dias) e `SEDEX` `32.00` (`2` dias) (steps `190–208`)<br>**Cenário 11** (`93–97`): Rejeitar `50000g` / CEP `99999-999` sem tarifa aplicável (steps `210–223`) | `RegraTarifaFrete` (`aplicaPara`), `TarifaFrete` (`modalidade`, `valor`, `prazoDias`), `FreteServico.calcular` | `TRF_TARIFA_FRETE` (`TRF_CEP_INICIO`, `TRF_CEP_FIM`, `TRF_PESO_MAXIMO_GRAMAS`, `TRF_MODALIDADE`, `TRF_VALOR`, `TRF_PRAZO_DIAS`, `TRF_ATIVA`), `PRD_PRODUTO.PRD_PESO_GRAMAS`, `PED_PEDIDO.{PED_FRETE_MODALIDADE, PED_VALOR_FRETE, PED_FRETE_PRAZO_DIAS}` | `R-P02` (simulador na página do produto), `R-P03` (escolha `PAC`/`SEDEX` no checkout) |
| **RN004 — Valor do pedido e desconto de 5% no PIX sobre subtotal** | **Cenário 12** (`101–110`): `2×100.00 = 200.00`, frete `20.00`: `CARTAO` (`desconto 0.00`, `total 220.00`) → `PIX` (`desconto 10.00`, `total 210.00`) → `CARTAO` (`220.00`) (steps `225–258`) | `Pedido.{calcularSubtotal, calcularDesconto, calcularTotal}`, atributos explícitos `subtotalProdutos`, `valorFrete`, `valorDesconto`, `valorTotal`, `metodoPagamentoAtual` | `PED_PEDIDO` (`PED_SUBTOTAL_PRODUTOS`, `PED_VALOR_FRETE`, `PED_VALOR_DESCONTO`, `PED_VALOR_TOTAL`, `PED_METODO_PAGAMENTO`) | `R-P03` (resumo checkout), `R-P06` (seleção `CARTAO`/`PIX` com cálculo ao vivo) |
| **RN005 — Snapshot do endereço de entrega no pedido** | **Cenário 13** (`114–119`): Editar `end-1` de `Av. Paulista, 1000, 01310-100` para `Rua Augusta, 500, 01305-000` preserva endereço em `ped-1` (steps `260–278`) | `EnderecoCliente` (`paraSnapshotEntrega()`, `EnderecoClienteServico`), `EnderecoEntrega` (VO imutável em `Pedido`) | `END_ENDERECO_ENTREGA` (endereços salvos) e colunas snapshot em `PED_PEDIDO` (`PED_ENDERECO_CEP`, `PED_ENDERECO_LOGRADOURO`, `PED_ENDERECO_NUMERO`, `PED_ENDERECO_COMPLEMENTO`, `PED_ENDERECO_BAIRRO`, `PED_ENDERECO_CIDADE`, `PED_ENDERECO_UF`) | `R-P03`, `R-P04` (Selecionar endereço), `R-P05` (Novo/editar endereço) |
| **RN006 — Pagamento aprovado idempotente e ponte `CompraVerificada`** | **Cenário 14** (`123–133`): Confirmação válida dentro dos `30` min → `PAGO` com `pagoEm`, `tent-1` `APROVADA`, reserva `EFETIVADA`, estoque `5→3` e `reservado 2→0`; reenvio idempotente não duplica baixa (steps `280–318`) | `Pedido.confirmarPagamento`, `CompraServico.confirmarPagamento`, `DisponibilidadeProduto.efetivarReserva`, `DisponibilidadeEstoqueObserver.aoAprovarPagamento`, `PedidoEventoObserver.notificarPagamentoAprovado` | `PED_PEDIDO` (`PED_STATUS`, `PED_PAGO_EM`), `TPA_TENTATIVA_PAGAMENTO` (`TPA_STATUS`, `TPA_FINALIZADO_EM`), `RES_RESERVA_ESTOQUE` (`EFETIVADA`), `EST_DISPONIBILIDADE_PRODUTO` (`EST_QUANTIDADE_TOTAL`), `EVP_EVENTO_PEDIDO` | `R-P06` (confirmação pagamento), `R-P09` (status `PAGO` + `CompraVerificada` em `F003`) |
| **RN007 — Falha de pagamento e retentativa sem reiniciar prazo** | **Cenário 15** (`137–145`): `tent-1` (`CARTAO 120.00`) recusada às `10:10` → `RECUSADA`, pedido `PENDENTE`, `expiraEm 10:30` mantido; `tent-2` (`PIX`) às `10:15` recalcula para `115.00` sem alterar `10:30` (steps `320–353`) | `Pedido.{recusarTentativa, iniciarTentativa}`, `CompraServico.{recusarPagamento, iniciarNovaTentativa}`, `TentativaPagamento` | `PED_PEDIDO` (`PED_EXPIRA_EM` imutável, `PED_TENTATIVA_VIGENTE_ID`), `TPA_TENTATIVA_PAGAMENTO` (`RECUSADA` vs. nova `PENDENTE`) | `R-P07` (Falha de pagamento + retentativa com troca de método e cronômetro restante) |
| **RN008 — Expiração após 30 min e liberação de reservas** | **Cenário 16** (`147–154`): Job às `10:31` cancela `ped-1` (`CANCELADO`), reserva `LIBERADA`, estoque volta para `total 5, reservado 0, disponível 5` (steps `355–378`)<br>**Cenário 17** (`156–160`): Rejeitar nova tentativa às `10:31` após expiração (steps `380–393`) | `Pedido.{estaExpirado, expirar}`, `CompraServico.expirarPedidosPendentes`, `DisponibilidadeProduto.liberarReserva`, `DisponibilidadeEstoqueObserver.aoCancelarOuExpirarPedido`, `PedidoEventoObserver.notificarPedidoCanceladoOuExpirado` | `PED_PEDIDO` (`PED_STATUS = CANCELADO`, `PED_EXPIRA_EM`), `RES_RESERVA_ESTOQUE` (`LIBERADA`), `EVP_EVENTO_PEDIDO` | `R-P07` (estado expirado), `R-P08` (`CANCELADO`), `R-P09` |
| **RN009 / RF005 — Privacidade do histórico e rastreamento** | **Cenário 21** (`185–194`): Listar apenas pedidos de `cliente-1` (`ped-1`, omitindo `ped-99`), detalhar itens/valores/rastreio `BR123456789`, e rejeitar consulta de `ped-99` por autorização (steps `455–493`) | `Pedido.envio` (`Envio`), `EventoPedido`, `CompraServico.{listarPedidosUsuario, consultarPedidoUsuario}`, validação de proprietário (`comprador == solicitante`) | `PED_PEDIDO.PED_COMPRADOR_ID`, `IPE_ITEM_PEDIDO`, `ENV_ENVIO` (`ENV_STATUS`, `ENV_CODIGO_RASTREIO`, `ENV_POSTADO_EM`, `ENV_ENTREGUE_EM`), `EVP_EVENTO_PEDIDO` | `R-P08` (`/loja/pedidos`), `R-P09` (`/loja/pedidos/:pedidoId`) |
| **RN010 — Invalidação de tentativa e conciliação tardia/divergente** | **Cenário 18** (`164–171`): Criar `tent-2` marca `tent-1` como `INVALIDADA`; confirmação tardia para `tent-1` não aprova `ped-1` e registra conciliação/estorno (steps `395–423`)<br>**Cenário 19** (`173–176`): Valor divergente (`100.00` vs `120.00`) não aprova e registra conciliação (steps `425–438`)<br>**Cenário 20** (`178–181`): Confirmação tardia para `ped-2` `CANCELADO` mantém `CANCELADO` e registra conciliação/estorno (steps `440–453`) | `Pedido.{iniciarTentativa, confirmarPagamento, registrarConciliacao}`, `ConciliacaoPagamento`, `CompraServico.confirmarPagamento` | `PED_PEDIDO.PED_TENTATIVA_VIGENTE_ID`, `TPA_TENTATIVA_PAGAMENTO` (`TPA_STATUS = INVALIDADA`), `CPA_CONCILIACAO_PAGAMENTO` (`CPA_CODIGO`, `CPA_TENTATIVA_ID`, `CPA_VALOR_RECEBIDO`, `CPA_VALOR_ESPERADO`, `CPA_MOTIVO`, `CPA_STATUS`), `EVP_EVENTO_PEDIDO` | `R-P06` / `R-P07` / `R-P09` (histórico de tentativas e avisos de conciliação/estorno no detalhe do pedido) |

---

## 3. Contratos BFF REST / JSON (`ui-backend` ↔ `frontend`)

Todos os controladores ficam em `com.cesar.tgchub.tcghub.ui.backend.loja.*` sob `Backend.PREFIXO + "loja/..."` (`/backend/loja/...`), sem `@Transactional` manual (D5 envolve `@PostMapping` via `PostMappingTransactionAttributeSource`), com erros de domínio mapeados pelo D5 (`422 Unprocessable Content` para validações/invariantes/estoque/expiração, `403 Forbidden` para acesso não autorizado a pedido/endereço de terceiro, `404` / `422` conforme `AgregadoInexistenteExcecao` no D5).

### 3.1 Autorizações em `AutenticacaoRecurso` (`GET /backend/autenticacao`)
Estender `AutenticacaoRecurso` e `AutenticacaoControlador.recurso()` adicionando os campos planos de autorização no nível raiz do JSON (compatível com `autorizacoesDe(agregado)` em `frontend/src/features/auth/api/authApi.ts` e com os campos existentes `perfilComunitario`, `colecaoPessoal`, etc.):
```json
"produtoLoja": { "incluir": false, "buscar": true, "alterar": false, "excluir": false },
"disponibilidadeProduto": { "incluir": false, "buscar": true, "alterar": false, "excluir": false },
"carrinho": { "incluir": true, "buscar": true, "alterar": true, "excluir": true },
"enderecoCliente": { "incluir": true, "buscar": true, "alterar": true, "excluir": true },
"pedido": { "incluir": true, "buscar": true, "alterar": true, "excluir": false, "reembolsar": true }
```
*(Todos os blocos são populados para `Autorizacao.USUARIO` e `Autorizacao.ADMINISTRADOR` autenticados por meio de `ProdutoLojaAutorizacoes`, `DisponibilidadeProdutoAutorizacoes`, `CarrinhoAutorizacoes`, `EnderecoClienteAutorizacoes` e `PedidoAutorizacoes`.)*

### 3.2 Catálogo e Produtos (`/backend/loja/catalogo/produtos`)
1. **`GET /backend/loja/catalogo/produtos`**
   - **Query params opcionais:** `termo`, `colecao` (`OP-01`, ...), `cor` (`Vermelho`/`Red`, ...), `raridade` (`SR`, `SEC`, ...), `tipo` (`CARTA_AVULSA`, `BOOSTER_BOX`, `DECK`, ou tipo da carta como `Character`/`Leader`), `precoMin`, `precoMax`, `ordenacao` (`RECENTES`, `MENOR_PRECO`, `MAIOR_PRECO`, `NOME_AZ`).
   - **Response `200 OK`:**
     ```json
     {
       "produtos": [
         {
           "produtoId": "PRD-OP01-003-NM",
           "cartaId": "OP01-003",
           "colecaoId": "OP-01",
           "nome": "Monkey.D.Luffy (Near Mint)",
           "tipoProduto": "CARTA_AVULSA",
           "condicao": "Near Mint",
           "cor": "Vermelho",
           "raridade": "L",
           "tipoCarta": "Leader",
           "precoAtual": 45.00,
           "pesoGramas": 10,
           "ativo": true,
           "quantidadeTotal": 5,
           "quantidadeReservada": 2,
           "quantidadeDisponivel": 3,
           "card_set_id": "OP01-003",
           "card_name": "Monkey.D.Luffy",
           "set_id": "OP-01",
           "set_name": "Romance Dawn",
           "rarity": "L",
           "card_color": "Red",
           "card_type": "Leader",
           "card_cost": "0",
           "card_power": "5000",
           "sub_types": "Supernovas Straw Hat Crew",
           "counter_amount": 0,
           "attribute": "Strike",
           "market_price": 140.00,
           "inventory_price": 125.00,
           "card_image_id": "OP01-003",
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-003.jpg"
         }
       ],
       "filtrosDisponiveis": {
         "colecoes": ["OP-01", "OP-02", "OP-03", "OP-05", "OP-07"],
         "cores": ["Vermelho", "Verde", "Azul", "Roxo", "Amarelo"],
         "raridades": ["UC", "R", "SR", "SEC", "L"],
         "tipos": ["Leader", "Character", "Booster Box", "Starter Deck"]
       }
     }
     ```
2. **`GET /backend/loja/catalogo/produtos/{produtoId}`**
   - **Response `200 OK`:** retorna o item `produto` completo acima + `"variantes": [ ... ]` (todas as variantes ativas do mesmo `cartaId`, ex.: `Near Mint` e `Played`, cada uma com `produtoId`, `condicao`, `precoAtual`, `quantidadeDisponivel`).

### 3.3 Carrinho (`/backend/loja/carrinho`)
1. **`GET /backend/loja/carrinho`**
   - **Response `200 OK` (`CarrinhoRecurso`):**
     ```json
     {
       "carrinhoId": "1",
       "usuario": "ricardo",
       "quantidadeTotalItens": 3,
       "pesoTotalGramas": 220,
       "subtotalProdutos": 135.00,
       "itens": [
         {
           "produtoId": "PRD-OP01-003-NM",
           "cartaId": "OP01-003",
           "nome": "Monkey.D.Luffy (Near Mint)",
           "tipoProduto": "CARTA_AVULSA",
           "condicao": "Near Mint",
           "precoUnitario": 45.00,
           "quantidade": 2,
           "subtotalItem": 90.00,
           "pesoGramas": 10,
           "quantidadeDisponivel": 3,
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-003.jpg"
         }
       ]
     }
     ```
2. **`POST /backend/loja/carrinho/itens/incluir`** — Request `{ "produtoId": "PRD-OP01-003-NM", "quantidade": 2 }` → `200 OK` com `CarrinhoRecurso` (`422` se `quantidade <= 0` ou `quantidadeResultante > quantidadeDisponivel`).
3. **`POST /backend/loja/carrinho/itens/alterar`** — Request `{ "produtoId": "PRD-OP01-003-NM", "quantidade": 4 }` → `200 OK` com `CarrinhoRecurso` (`422` se `quantidade <= 0` ou `> quantidadeDisponivel`).
4. **`POST /backend/loja/carrinho/itens/excluir`** — Request `{ "produtoId": "PRD-OP01-003-NM" }` → `200 OK` com `CarrinhoRecurso`.

### 3.4 Endereços de Entrega (`/backend/loja/enderecos`)
1. **`GET /backend/loja/enderecos`** — Lista apenas os endereços do usuário autenticado (`RN009`).
   - Item JSON (`EnderecoClienteRecurso`): `{ "enderecoId": "1", "destinatario": "Ricardo Freitas", "cep": "01310-100", "logradouro": "Av. Paulista", "numero": "1000", "complemento": "Apto 42", "bairro": "Bela Vista", "cidade": "São Paulo", "uf": "SP", "principal": true }`.
2. **`POST /backend/loja/enderecos/incluir`** — Request `{ destinatario, cep, logradouro, numero, complemento?, bairro, cidade, uf, principal }` → `200 OK` com `EnderecoClienteRecurso`.
3. **`POST /backend/loja/enderecos/{enderecoId}/alterar`** — Atualiza o endereço salvo do próprio usuário (`403` se de terceiro; pedidos anteriores mantêm snapshot `RN005`).
4. **`POST /backend/loja/enderecos/{enderecoId}/excluir`** — Remove o endereço do próprio usuário (`403` se de terceiro).
5. **`POST /backend/loja/enderecos/{enderecoId}/principal`** — Define o endereço como principal do usuário.

### 3.5 Simulação de Frete (`/backend/loja/frete/simular`)
1. **`GET /backend/loja/frete/simular?cep={cep}&modalidade={opcional:PAC|SEDEX}&produtoId={opcional}&quantidade={opcional}&pesoGramas={opcional}`**
   - Resolução de peso: quando `produtoId` é informado (`R-P02`), calcula sobre `produto.pesoGramas * (quantidade ?? 1)` (ou `pesoGramas` quando informado explicitamente); quando ambos são omitidos (`R-P03`), calcula sobre `pesoTotalGramas` do carrinho do usuário autenticado (`SUM(pesoGramas * quantidade)`).
   - Quando `modalidade` é omitida, retorna todas as opções válidas (`PAC` e `SEDEX`) no array `opcoes[]`, usando a primeira opção como resumo principal (`modalidade`, `valor`, `prazoDias`).
   - **Response `200 OK`:**
     ```json
     {
       "cep": "01310-100",
       "pesoTotalGramas": 400,
       "modalidade": "PAC",
       "valor": 18.00,
       "prazoDias": 5,
       "opcoes": [
         { "modalidade": "PAC", "valor": 18.00, "prazoDias": 5 },
         { "modalidade": "SEDEX", "valor": 32.00, "prazoDias": 2 }
       ]
     }
     ```
   - Retorna **`422 Unprocessable Content`** com `{"mensagem": "Não existe tarifa disponível para o CEP e peso informados"}` quando não houver tarifa aplicável (`RN003`).

### 3.6 Pedidos, Checkout e Pagamentos (`/backend/loja/pedidos`)
1. **`POST /backend/loja/pedidos/resumo`**
   - Request `{ "enderecoId"?: "1", "cep"?: "01310-100", "modalidadeFrete": "PAC", "metodoPagamento": "PIX" }`.
   - **Response `200 OK` (`ResumoCheckoutRecurso`):** `{ "subtotalProdutos": 200.00, "valorFrete": 20.00, "valorDesconto": 10.00, "valorTotal": 210.00, "prazoEntregaDias": 5, "metodoPagamento": "PIX", "modalidadeFrete": "PAC" }`.
2. **`POST /backend/loja/pedidos/incluir`**
   - Request `{ "enderecoId": "1", "modalidadeFrete": "PAC", "metodoPagamento": "CARTAO" }`.
   - Executa criação atômica de `Pedido` (`PENDENTE`, `expiraEm = criadoEm + 30 min`, snapshot de `EnderecoEntrega`, congelamento de `ItemPedido`, limpeza do `Carrinho`), reserva estoque via `DisponibilidadeEstoqueObserver` (`RN002`) e inicia a primeira `TentativaPagamento` vigente.
   - **Response `200 OK` (`PedidoDetalheRecurso`):**
     ```json
     {
       "pedidoId": "PED-1001",
       "comprador": "ricardo",
       "tipo": "COMPRA_DIRETA",
       "status": "PENDENTE",
       "metodoPagamentoAtual": "CARTAO",
       "tentativaVigenteId": "TENT-1",
       "subtotalProdutos": 200.00,
       "valorFrete": 20.00,
       "valorDesconto": 0.00,
       "valorTotal": 220.00,
       "criadoEm": "2026-11-30T17:00:00Z",
       "expiraEm": "2026-11-30T17:30:00Z",
       "pagoEm": null,
       "enderecoEntrega": {
         "cep": "01310-100",
         "logradouro": "Av. Paulista",
         "numero": "1000",
         "complemento": null,
         "bairro": "Bela Vista",
         "cidade": "São Paulo",
         "uf": "SP"
       },
       "frete": { "modalidade": "PAC", "valor": 20.00, "prazoDias": 5 },
       "envio": { "status": "AGUARDANDO_PAGAMENTO", "codigoRastreio": null, "postadoEm": null, "entregueEm": null },
       "itens": [
         {
           "produtoId": "PRD-OP01-003-NM",
           "cartaId": "OP01-003",
           "nomeProduto": "Monkey.D.Luffy (Near Mint)",
           "quantidade": 2,
           "precoUnitario": 100.00,
           "subtotalItem": 200.00,
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-003.jpg"
         }
       ],
       "tentativas": [
         {
           "tentativaId": "TENT-1",
           "metodo": "CARTAO",
           "valor": 220.00,
           "status": "PENDENTE",
           "referenciaExterna": null,
           "criadoEm": "2026-11-30T17:00:00Z",
           "finalizadoEm": null
         }
       ],
       "eventos": [
         { "tipoEvento": "PEDIDO_CRIADO", "descricao": "Pedido criado com reserva válida por 30 minutos.", "ocorridoEm": "2026-11-30T17:00:00Z" }
       ],
       "conciliacoes": []
     }
     ```
3. **`GET /backend/loja/pedidos`** (query params opcionais: `status`, `termo`, `ordenacao`) — Retorna `List<PedidoResumoRecurso>` contendo apenas pedidos do usuário autenticado (`RN009`).
4. **`GET /backend/loja/pedidos/{pedidoId}`** — Retorna `PedidoDetalheRecurso` se `comprador == usuarioAutenticado`; caso contrário retorna **`403 Forbidden`** (`RN009`).
5. **`POST /backend/loja/pedidos/{pedidoId}/tentativas`**
   - Request `{ "metodo": "PIX" }`.
   - Invalida tentativa ativa anterior (`INVALIDADA`), recalcula `valorDesconto` e `valorTotal` (`RN004`) mantendo `expiraEm` inalterado (`RN007`), cria nova `TentativaPagamento` vigente (`422` se expirado/cancelado/pago, `403` se outro usuário).
   - **Response `200 OK`:** `PedidoDetalheRecurso` atualizado.
6. **`POST /backend/loja/pedidos/{pedidoId}/confirmar-pagamento`**
   - Request `{ "tentativaId": "TENT-2", "metodo": "PIX", "valor": 210.00, "referenciaExterna"?: "GW-9988" }`.
   - Se tentativa vigente + dentro do prazo + método/valor exatos: aprova idempotente (`PAGO`, `APROVADA`, `EFETIVADA`, `CompraVerificada` via `PedidoEventoObserver`).
   - Se tentativa `INVALIDADA`, valor divergente ou pedido `CANCELADO`: registra `ConciliacaoPagamento` sem aprovar/reativar (`RN010`).
   - **Response `200 OK`:** `PedidoDetalheRecurso` atualizado.
7. **`POST /backend/loja/pedidos/{pedidoId}/recusar-pagamento`**
   - Request `{ "tentativaId": "TENT-1", "motivo"?: "Saldo insuficiente" }`.
   - Marca tentativa como `RECUSADA`, mantendo `Pedido` em `PENDENTE` e `expiraEm` intacto (`RN007`).
   - **Response `200 OK`:** `PedidoDetalheRecurso` atualizado.
8. **`POST /backend/loja/pedidos/{pedidoId}/cancelar`** — Cancela pedido `PENDENTE` do próprio usuário e libera reservas.
9. **`POST /backend/loja/pedidos/{pedidoId}/reembolsar`**
   - Transiciona pedido `PAGO` para `REEMBOLSADO` (ou registra estorno/reembolso) e dispara `PedidoEventoObserver.notificarPedidoReembolsado`, acionando `AvaliacaoProdutoServico.invalidarPorReembolso` em `infraestrutura.loja`.
10. **`POST /backend/loja/pedidos/expirar`** — Executa expiração em lote (`CompraServico.expirarPedidosPendentes()`).

---

## 4. Arquitetura Frontend (`/frontend/`) & Design System Stitch

### 4.1 Estrutura de Arquivos (`frontend/src/features/store/checkout/` + Store UI)
- **`frontend/src/stores/storeUiStore.ts`** (`useStoreUiStore` — apenas estado efêmero de UI): `termoBuscaCatalogo`, `tipoFiltro`, `colecaoFiltro`, `corFiltro`, `raridadeFiltro`, `precoMin`, `precoMax`, `ordenacaoCatalogo`, `cepSimulacao`, `modalSelecionarEnderecoAberto`, `modalNovoEnderecoAberto`, `enderecoEditandoId`, `enderecoSelecionadoId`, `modalidadeFrete` (`'PAC' | 'SEDEX'`), `metodoPagamento` (`'PIX' | 'CARTAO'`), `pedidoAtivoId`, `filtroStatusPedidos`, `termoBuscaPedidos`, `feedbackRecente`, ações de controle e `resetarEstadoUi()`.
- **`frontend/src/features/store/checkout/`**:
  - `types/store.types.ts` (tipos alinhados aos DTOs REST acima + campos `optcgapi.com`).
  - `api/storeApi.ts` e `api/storeQueries.ts` (`chamarApi`, `queryOptions`, loaders `carregarCatalogoLoja`, `carregarProdutoLoja`, `carregarCarrinho`, `carregarCheckout`, `carregarMeusPedidos`, `carregarDetalhePedido`, `useMutation` com invalidação das chaves `['loja', ...]` e, após confirmação/reembolso de pagamento, `['comunidade', 'avaliacao-produto']`).
  - `components/`:
    - `StoreFilterSidebar.tsx` (`R-P01`: coleção, cor, raridade, tipo, faixa de preço).
    - `ProductCard.tsx` (`R-P01`: imagem `aspect-[2.5/3.5]` com fallback náutico, badge de raridade/condição/disponibilidade, preço tabular e CTA `+ Adicionar`).
    - `ProductVariantsSelector.tsx` (`R-P02`: seleção entre variantes ex.: `Near Mint` vs `Played`, preço e estoque independentes).
    - `ShippingSimulatorCard.tsx` (`R-P02` / `R-P03`: input CEP + seleção `PAC`/`SEDEX`).
    - `CartItemsList.tsx` (`R-P03`: itens do carrinho com miniatura, condição, estoque disponível, stepper `- Qtd +` e remoção).
    - `OrderSummaryCard.tsx` (`R-P03`: subtotal, frete `PAC`/`SEDEX`, desconto 5% `PIX` sobre subtotal e total final).
    - `AddressSelectorModal.tsx` (`R-P04` — selecionar endereço salvo) e `AddressFormModal.tsx` (`R-P05` — criar/editar endereço).
    - `PaymentMethodPanel.tsx` (`R-P06` — exclusivamente `CARTAO` e `PIX` com selo `-5% no subtotal`, **sem Boleto**).
    - `PaymentFailureBanner.tsx` (`R-P07` — aviso de recusa/expiração, cronômetro regressivo de `expiraEm` e retentativa com troca de método).
    - `OrderTimelineCard.tsx` (`R-P09` — status, linha do tempo `EventoPedido` e rastreamento `Envio`, **sem Escrow**).
  - `pages/`:
    - `StoreCatalogPage.tsx` (**`R-P01`** — `/loja/catalogo`)
    - `ProductDetailPage.tsx` (**`R-P02`** — `/loja/produtos/:produtoId`)
    - `CartPage.tsx` (**`R-P03` (etapa carrinho)** — `/loja/carrinho` — itens do carrinho com `CartItemsList`, alteração de quantidade, remoção, simulação de frete, `OrderSummaryCard` e CTA `Ir para Checkout`)
    - `CheckoutPage.tsx` (**`R-P03` (etapa checkout) + `R-P04`–`R-P07`** — `/loja/checkout` — revisão, seleção/cadastro de endereço, escolha `PAC`/`SEDEX`, seleção `PIX`/`CARTAO`, criação do pedido, confirmação de pagamento e painel de falha/retentativa)
    - `MyOrdersPage.tsx` (**`R-P08`** — `/loja/pedidos`)
    - `OrderTrackingPage.tsx` (**`R-P09`** — `/loja/pedidos/:pedidoId`)

### 4.2 Rotas, `HeaderNavbar.tsx`, `authApi.ts` e Compatibilidade com `F003`
- **`frontend/src/routes/index.tsx`**:
  - Registrar rotas protegidas (`ProtectedRoute`): `/loja/catalogo`, `/loja/produtos/:produtoId`, `/loja/carrinho`, `/loja/checkout`, `/loja/pedidos`, `/loja/pedidos/:pedidoId`.
- **`frontend/src/features/auth/api/authApi.ts`**:
  - Estender a interface `Usuario` com os campos opcionais planos `produtoLoja?: IAgregadoAutorizacoes`, `disponibilidadeProduto?: IAgregadoAutorizacoes`, `carrinho?: IAgregadoAutorizacoes`, `enderecoCliente?: IAgregadoAutorizacoes` e `pedido?: PedidoAutorizacoes` (`extends IAgregadoAutorizacoes { reembolsar: boolean }`), preservando integralmente `autorizacoesDe(agregado)`.
- **`frontend/src/components/layout/HeaderNavbar.tsx`**:
  - Adicionar `const emLojaCatalogo = pathname.startsWith('/loja/catalogo') || pathname.startsWith('/loja/produtos') || pathname.startsWith('/loja/carrinho') || pathname.startsWith('/loja/checkout');`, `const emMeusPedidos = pathname.startsWith('/loja/pedidos');`, `const emLoja = pathname.startsWith('/loja');` e atualizar `emComunidade = !emAdmAberturas && !emCatalogo && !emDecks && !emLoja;` para que `/loja/*` não destaque `Comunidade`.
  - Adicionar na barra superior e no drawer mobile (`lg:hidden`) os links **`Loja`** (`/loja/catalogo`) e **`Meus Pedidos`** (`/loja/pedidos`), preservando **`Catálogo`** (`/comunidade/avaliacoes` — `F003`), `Decks`, `Comunidade`, `Wishlist` (stub `R4`) e `Aberturas (Adm)` intactos.
  - Conectar o ícone de sacola (`aria-label="Carrinho de Compras"`) a `/loja/carrinho` substituindo o badge hardcoded `3` pelo contador real `quantidadeTotalItens` obtido via TanStack Query (`GET /backend/loja/carrinho`) **habilitado somente quando `autenticado && Boolean(autorizacoesDe('carrinho')?.buscar)`** (e tratando ausência/erro silenciosamente), garantindo zero regressões em testes existentes como `CardReviewDetailPage.test.tsx` (cujo stub `/backend/autenticacao` retorna apenas `avaliacaoProduto`).
- **Design System Stitch (`frontend/src/styles/tokens.css`):**
  - 100% Tailwind CSS v4 + tokens náuticos (`--color-deep-navy`, `--color-ocean-blue`, `--color-cobalt-accent`, `--color-sky-tint`, `--color-surface`, `.tabular-price`, `Montserrat` + `Inter`), zero Bootstrap e zero Angular.
- **Preservação de `F003` (`CardReviewsCatalogPage` / `CardReviewDetailPage`):**
  - Os testes existentes `CardReviewDetailPage.test.tsx` e `AvaliacaoProdutoControladorTest.java` são mantidos intactos; opcionalmente `ProductDetailPage` exibe link cruzado `Ver avaliações da comunidade` → `/comunidade/avaliacoes/:card_set_id` e `CardReviewDetailPage` pode exibir atalho `Comprar na Loja` → `/loja/catalogo?termo=:card_set_id` sem remover o painel de compatibilidade testado em `CardReviewDetailPage.test.tsx`.

---

## 5. Ponte `PedidoEventoObserver` → `CompraVerificada` (`F003`) em `infraestrutura.loja`

Conforme a Seção 5 de [docs/team-ricardo.md](../team-ricardo.md) e a Trava GoF:

```
Pedido (dominio-loja)
  └─▶ CompraServico.confirmarPagamento / reembolsarPedido
        └─▶ PedidoEventoObserver (dominio-loja — Observer de Ricardo)
              ├─▶ DisponibilidadeEstoqueObserver (dominio-loja.estoque)
              └─▶ CompraVerificadaPedidoObserver (infraestrutura.loja.compra)
                    ├─ notificarPagamentoAprovado(pedido):
                    │    para cada ItemPedido:
                    │      chaveF003 = produtoLoja.getCarta() != null ? carta.toString() : item.getProduto().toString()
                    │      compraVerificadaServico.registrarCompraPaga(comprador, pedIdF003, prodIdF003)
                    └─ notificarPedidoReembolsado(pedido):
                         para cada ItemPedido:
                           se compraVerificadaRepositorio.existePorUsuarioEPedidoEProduto(comprador, pedIdF003, prodIdF003):
                             avaliacaoProdutoServico.invalidarPorReembolso(comprador, pedIdF003, prodIdF003)
```

- **Por que esta arquitetura garante 100% de conformidade:**
  1. **Zero `Observer` nos pacotes de Lucas:** `CompraVerificada`, `CompraVerificadaServico`, `AvaliacaoProdutoServico` e `AvaliacaoElegibilidadeProxy` em `dominio-comunidade` não sofrem **nenhuma** alteração e mantêm zero referências a `Observer`.
  2. **Mapeamento de variantes de carta para `card_set_id` (`F003`):** na loja, a carta `OP05-119` pode ser vendida nas variantes `PRD-OP05-119-NM` (`Near Mint`) ou `PRD-OP05-119-PL` (`Played`), ambas ligadas a `CartaIdentificador("OP05-119")`. Ao propagar `cartaId` (`card_set_id`) para `CompraVerificadaServico.registrarCompraPaga`, o comprador torna-se elegível imediatamente em `F003` para avaliar `OP05-119`, independentemente da condição adquirida, e um reembolso do pedido aciona `AvaliacaoProdutoServico.invalidarPorReembolso` invalidando a avaliação se não houver outro pedido pago e não reembolsado.
  3. **Registro via `observadoresAdicionais`:** `PedidoEventoObserver` aceita `List<IPedidoEventoObserver>` (mesmo padrão validado de `ColecaoPessoalObserver` em `R1`), permitindo testes unitários/BDD puros em `dominio-loja` e injeção da ponte Spring em `LojaInfraConfiguracao` / `LojaConfiguracao`.

---

## 6. Inventário por Módulo (Etapa 3)

1. **`tcghub/dominio-loja` (`@NullMarked`, zero anotações Spring):**
   - Ajustar `tcghub/dominio-loja/pom.xml` adicionando dependências unidirecionais `tcghub-dominio-adm` e `tcghub-dominio-comunidade` (respeitando `loja → comunidade → adm → compartilhado`).
   - `com.cesar.tgchub.tcghub.dominio.loja.catalogo` (+ `.spi`): `ProdutoIdentificador`, `TipoProdutoLoja`, `FiltroCatalogoLoja`, `ProdutoLoja`, `ProdutoLojaAutorizacoes`, `IProdutoLojaRepositorio`, `CatalogoLojaServico`.
   - `com.cesar.tgchub.tcghub.dominio.loja.endereco` (+ `.spi`): `EnderecoClienteIdentificador`, `EnderecoCliente`, `EnderecoClienteAutorizacoes`, `IEnderecoClienteRepositorio`, `EnderecoClienteServico`.
   - `com.cesar.tgchub.tcghub.dominio.loja.frete` (+ `.spi`): `RegraTarifaFreteIdentificador`, `ModalidadeFrete`, `TarifaFrete`, `RegraTarifaFrete`, `IRegraTarifaFreteRepositorio`, `FreteServico`.
   - `com.cesar.tgchub.tcghub.dominio.loja.carrinho` (+ `.spi`): `CarrinhoIdentificador`, `ItemCarrinho`, `Carrinho`, `CarrinhoAutorizacoes`, `ICarrinhoRepositorio`, `CarrinhoServico`.
   - `com.cesar.tgchub.tcghub.dominio.loja.estoque` (+ `.spi`): `DisponibilidadeProdutoIdentificador`, `StatusReservaEstoque`, `ReservaEstoque`, `DisponibilidadeProduto`, `DisponibilidadeProdutoAutorizacoes`, `IDisponibilidadeProdutoRepositorio`, `IDisponibilidadeEstoqueObserver`, `DisponibilidadeEstoqueObserver`.
   - `com.cesar.tgchub.tcghub.dominio.loja.compra` (+ `.spi`): `PedidoIdentificador`, `TentativaPagamentoIdentificador`, `ConciliacaoPagamentoIdentificador`, `TipoPedido`, `StatusPedido`, `MetodoPagamento`, `StatusTentativaPagamento`, `StatusEnvio`, `StatusConciliacao`, `ItemPedido`, `EnderecoEntrega`, `Envio`, `TentativaPagamento`, `EventoPedido`, `ConciliacaoPagamento`, `Pedido`, `PedidoAutorizacoes`, `IPedidoRepositorio`, `IPedidoEventoObserver`, `PedidoEventoObserver`, `CompraServico`.
   - BDD (`src/test/java/.../loja/compra/ComprarProdutoStepDefinitions.java`): automação completa dos **97 métodos de passo** (`31` `@Dado`, `28` `@Quando`, `38` `@Entao`, `21/21` cenários, **zero `PendingException`**).
2. **`tcghub/aplicacao` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.aplicacao.loja.compra` (+ `.spi`): `PedidoProjecao`, `ItemPedidoProjecao`, `PedidoConsulta`, `IPedidoAplicacaoRepositorio`, `PedidoAplicacaoServico` (restrito ao próprio usuário ou `ADMINISTRADOR`).
3. **`tcghub/infraestrutura` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.infraestrutura.loja.*`: entidades JPA e repositórios para todas as **13 tabelas (`PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_`)**, `TransactionTemplate` + `clear(); flush();` para agregados com `@OneToMany`, `CompraVerificadaPedidoObserver` (`PedidoEventoObserver` → `CompraVerificadaServico` / `AvaliacaoProdutoServico`), `LojaInfraConfiguracao` e testes `@DataJpaTest`.
4. **`tcghub/ui-backend` (`@NullMarked`, zero `@Transactional` manual):**
   - `com.cesar.tgchub.tcghub.ui.backend.loja.*`: `CatalogoLojaControlador`, `CarrinhoControlador`, `EnderecoClienteControlador`, `FreteControlador`, `PedidoCompraControlador` (incluindo criação, listagem, detalhes, tentativas, confirmação, recusa, cancelamento, reembolso e expiração sob `/backend/loja/pedidos`), `LojaConfiguracao` (beans + seeds idempotentes de produtos com variantes `Near Mint`/`Played`, estoque inicial e tarifas `PAC`/`SEDEX`).
   - `AutenticacaoRecurso` + `AutenticacaoControlador`: expor autorizações planas `produtoLoja`, `disponibilidadeProduto`, `carrinho`, `enderecoCliente` e `pedido`.
   - Testes `@SpringBootTest` (`LojaControladoresTest` + verificação da ponte `Pedido` → `CompraVerificada` → `AvaliacaoProduto`).
5. **`/frontend/` (`React 19 + Tailwind CSS v4 Stitch + TanStack Query + Zustand + Vitest`):**
   - `storeUiStore.ts`, `features/store/checkout/*`, `routes/index.tsx`, `HeaderNavbar.tsx`, `authApi.ts` e testes Vitest (`*.test.ts(x)`).

---

## 7. Plano de Testes e Critérios de Aceite (Etapa 4)

1. **Validação CML (`validar-modelo`):** `compartilhado`, `adm`, `comunidade`, `loja` e `projeto.cml` validados com Context Mapper CLI `6.12.0` sem erros.
2. **Testes BDD (`dominio-loja`, `dominio-comunidade`, `dominio-adm`):**
   - `comprar-produto.feature`: **`21/21` cenários verdes** (`0` `PendingException`).
   - Regressão completa: **`92/92` Lucas + `9/9` R1 (`101/101`) + `21/21` R2 = `122/122` cenários reais verdes**.
   - Dry-run global Cucumber (`dominio-adm,dominio-comunidade,dominio-loja`): **`250/250`** verde.
3. **Testes JPA & Integração BFF:**
   - `@DataJpaTest` em `infraestrutura` validando unicidades, snapshots, reservas, tentativas e conciliações.
   - `@SpringBootTest` em `ui-backend` validando todos os endpoints REST, `403` de privacidade (`RN009`), `422` de invariantes/estoque/frete/expiração, fluxo real `Pedido` (`PAGO` e `REEMBOLSADO`) → `CompraVerificada` → `AvaliacaoProduto`, mantendo `ComunidadeControladoresTest` e `AvaliacaoProdutoControladorTest` 100% verdes.
4. **Testes e Build Frontend (`/frontend/`):**
   - `pnpm --dir frontend test && pnpm --dir frontend build` com código de saída `0`.
5. **Smoke Test Docker Compose + Vite:**
   - `tcghub/compose.yaml` (`POSTGRES_PORT=15432`, `BACKEND_PORT=18080`) + Vite (`:5173`), testando fluxo ponta a ponta com persistência real em PostgreSQL e autenticação real, **sem executar `docker compose down`**.

---

## 8. Estratégia de Commits Incrementais (Conventional Commits em Inglês)

Sem `git push` e sem incluir `.env`, `target/` ou `node_modules/`:
1. *(Etapa 1 — Planejamento)* `docs(plan): add R2 Comprar produto spec, CML/DBML models, prototypes, and technical plan`
2. *(Etapa 2 — Auditoria Planejamento)* `docs(reports): add R2 planning audit report and AI interaction log`
3. *(Etapa 3 — Implementação)*:
   - `feat(loja): implement R2 domain aggregates, services, and Observer pattern`
   - `test(bdd): automate R2 Comprar produto Cucumber StepDefinitions`
   - `feat(aplicacao): add CQRS projections and queries for R2 orders`
   - `feat(infraestrutura): add R2 JPA persistence and CompraVerificada observer bridge`
   - `feat(ui-backend): add R2 store REST controllers, auth flags, and seed catalog`
   - `feat(frontend): implement R2 Stitch catalog, cart, checkout, and order tracking pages`
4. *(Etapas 4/5 — QA e Auditoria Final)* `docs(reports): add R2 final audit report and AI interaction log`
