# Plano Técnico — Etapa T2: `F003 — Gestão de pedidos` (`adm`) — Thiago Medeiros

- **Etapa:** 1 (Planejar) — `architect` + `designer`
- **Data:** 02/12/2026
- **Especificação:** [tcghub/docs/adm/funcionalidades/F003.md](../../tcghub/docs/adm/funcionalidades/F003.md) (RN001–RN009)
- **Cenários:** [gestao-de-pedidos.feature](../../tcghub/dominio-adm/src/test/resources/features/gestao-de-pedidos.feature) (24 cenários, 34 execuções)
- **Banco:** [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) (bloco "THIAGO MEDEIROS — F003")
- **Telas de referência:** o PDF ([TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 5 e 6) **não tem protótipos da Gestão de pedidos**; só cita o item "Gestão de Pedidos — Status, Envios e Reembolsos" na barra lateral. As telas T-P09 a T-P15 são desenhadas neste plano no estilo Stitch já usado na T1.
- **Padrão GoF:** `Strategy` (travado no [AGENTS.md](../../AGENTS.md))

> Nenhum código Java ou React é escrito nesta etapa. A §9 lista as **decisões que dependem do integrante** antes da Etapa 3.

---

## 1. Escopo

**Dentro da T2:**
- Listagem por abas de status com contagem, filtro de período e busca (RN002).
- Detalhes completos do pedido (RN001).
- Despacho, eventos de rastreio e confirmação de entrega com comprovante (RN003, RN004).
- Cancelamento, reembolso e estorno por transação revogada, com devolução de custódia e estoque (RN005, RN006).
- Custódia retida no pagamento e liberada para a carteira do vendedor na entrega (RN007).
- Prioridade `ALTA` por prazo de despacho vencido (RN008).

**Fora da T2 (com justificativa):**

| Elemento | Motivo | Onde entra |
| :--- | :--- | :--- |
| Gráficos de receita, taxa de reembolso e transações revogadas | Regras da Funcionalidade 7 | T3 — Dashboard de vendas. A T2 só grava os eventos em `EPA_EVENTO_PEDIDO_ADM`. |
| `PAGAMENTO_FALHOU` como status do pedido | Nenhum cenário da T2 o usa; a falha de pagamento já é tratada na loja (Ricardo), que mantém o pedido `PENDENTE` | T3 lê as falhas da loja, se precisar |
| Notificação ao comprador ("notificarComprador" do `.cml` provisório) | Não consta nas RNs da T2 | Omitido |
| Parcelas, telefone do cliente | A loja não grava esses dados | Omitido; sem dado inventado |

## 2. Padrão Strategy na T2

```
dominio-adm / com.cesar.tgchub.tcghub.dominio.adm.pedido
├── IEncerramentoFinanceiroPedidoStrategy        (interface da estratégia)
│     TipoEncerramentoFinanceiro tipo()
│     void validarPreCondicao(PedidoAdm pedido)      ← RN005/RN006: quais status podem ser encerrados
│     StatusPedidoAdm statusFinal()                  ← CANCELADO, REEMBOLSADO ou ESTORNADO
│     StatusPagamentoAdm statusPagamentoFinal(PedidoAdm pedido)
│     Optional<TipoEventoPedidoAdm> evento()         ← PedidoCancelado, PedidoReembolsado ou TransacaoRevogada
├── CancelamentoPedidoStrategy    (CRIADO ou PAGO; ENTREGUE → "pedido entregue só pode ser reembolsado"; ENVIADO → reembolsar)
├── ReembolsoPedidoStrategy       (PAGO, ENVIADO ou ENTREGUE; motivo obrigatório; já encerrado → "já foi reembolsado")
├── EstornoPedidoStrategy         (PAGO, ENVIADO ou ENTREGUE; sem administrador; pagamento REVOGADO)
└── EncerramentoFinanceiroPedidoServico          (contexto: Map<TipoEncerramentoFinanceiro, estratégia>)
      1. escolhe a estratégia pelo tipo (sem switch/if por tipo)
      2. estrategia.validarPreCondicao(pedido)
      3. pedido.encerrar(estrategia, motivo, quem, agora)   → devolve a custódia RETIDA ou LIBERADA
      4. se a custódia estava LIBERADA (RN006): carteira.debitar(pedido, valor)
      5. movimentacaoEstoque.devolverPorPedido(pedido, skus)  (T1, idempotente)
      6. grava pedido, carteira e evento na mesma transação (RN007)
      7. sincroniza a loja (SPI, §5)
```

- O **efeito comum** (devolver custódia e estoque) fica no contexto e no agregado; as estratégias só decidem o que varia: pré-condição, status finais e evento. Isso segue a justificativa do [AGENTS.md §5](../../AGENTS.md).
- **Autorização fora da estratégia:** os métodos do serviço chamados pelo administrador (`cancelar`, `reembolsar`) exigem `ADMINISTRADOR`; os chamados pelo sistema (`registrarTransacaoRevogada`, `sincronizarEncerramentoDaLoja`) não exigem (RN009).
- **Teste de conformidade GoF (Etapa 4):** `EncerramentoFinanceiroPedidoServico` sem `switch` nem `if` sobre `TipoEncerramentoFinanceiro`; zero classes `*Observer` em `dominio-adm`.
- **Sem `Observer`:** os eventos `PedidoPago`, `PedidoEntregue`, `PedidoCancelado`, `PedidoReembolsado` e `TransacaoRevogada` são devolvidos pelo agregado e entregues a uma única SPI, `IEventoPedidoAdmRegistro`, que grava em `EPA_EVENTO_PEDIDO_ADM`. É uma chamada direta, sem lista de assinantes.

## 3. Modelo de domínio (DDD tático)

| Agregado (raiz) | Identificador | Objetos de valor | Comportamentos (modelo rico) | RNs |
| :--- | :--- | :--- | :--- | :--- |
| `PedidoAdm` | `NumeroPedido` (`^PED-\d+$`) | `StatusPedidoAdm`, `StatusPagamentoAdm`, `MetodoPagamento`, `Custodia` (status + valor), `Despacho` (transportadora, rastreio, data de envio, previsão), `EventoRastreio`, `ComprovanteEntrega` (recebedor, data e hora, assinatura), `Encerramento` (tipo, motivo, quem, quando), `PrioridadeDespacho` | `aprovarPagamento`, `despachar`, `registrarRastreio`, `confirmarEntrega`, `encerrar`, `prioridade(agora)` | RN001, RN003–RN008 |
| `CarteiraVendedor` | `CodigoCarteira` (`TCGHUB`) | `LancamentoCarteira` (tipo, valor, pedido, data) | `creditarEntrega`, `debitarReembolso` (idempotentes por pedido) | RN006, RN007 |

- **Transições:** cada método valida o status de origem e lança `IllegalStateException` com a mensagem do cenário (por exemplo, "apenas pedidos com status PAGO podem ser despachados"). `confirmarEntrega` em `CRIADO` responde "o pedido deve seguir CRIADO, PAGO, ENVIADO e ENTREGUE sem pular etapas" (RN003); em `PAGO`, "apenas pedidos com status ENVIADO podem ser entregues" (RN004).
- **RN008:** `prioridade(agora)` devolve `ALTA` se o pedido está `PAGO` e `agora − pagoEm > 24 h`; o horário vem de `Clock`, injetado para o teste.
- **Dados da loja (decisão D2):** cliente, itens, frete, subtotal e endereço **não são copiados**. O serviço `ConsultaPedidoAdmServico.detalhar` junta o agregado com um `ResumoPedidoLoja` devolvido pela SPI `IPedidoLojaConsulta`.

**Serviços de domínio:**

| Serviço | Responsabilidade | Autorização |
| :--- | :--- | :--- |
| `ConsultaPedidoAdmServico` | Detalhar (RN001); pesquisar com abas, período e busca (RN002, RN008) | `ADMINISTRADOR` |
| `ExpedicaoPedidoServico` | Despachar, registrar rastreio e confirmar entrega, que libera a custódia para a carteira (RN003, RN004, RN007) | `ADMINISTRADOR` |
| `EncerramentoFinanceiroPedidoServico` | Contexto do Strategy (§2) | `ADMINISTRADOR` em `cancelar`/`reembolsar`; sistema em `registrarTransacaoRevogada` |
| `PagamentoPedidoAdmServico` | Criar o pedido `CRIADO` e aprovar o pagamento, que retém a custódia (RN007) | Sistema (ponte da §5) |

**SPIs em `dominio-adm`** (implementadas em `infraestrutura`):
- `IPedidoAdmRepositorio`.
- `ICarteiraVendedorRepositorio`.
- `IEventoPedidoAdmRegistro`.
- `IPedidoLojaConsulta`: dados do pedido na loja e busca por nome ou e-mail.
- `IPedidoLojaSincronizacao`: postar envio, marcar entrega e reembolsar na loja.
- `IExecutorTransacional`: `<T> T executar(Supplier<T>)`, para a "mesma transação" da RN007 sem Spring no domínio. Os repositórios atuais já usam `@Transactional` por método, então só uma transação externa garante a atomicidade.

**Diferenças em relação ao `.cml` provisório** (aplicar quando chegar o `.cml` do integrante):
1. `ClienteResumo`, `ItemPedidoAdm` e `EnderecoEntregaAdm` deixam de ser atributos do agregado. Passam a ser lidos da loja pela SPI (D2).
2. Saem `PAGAMENTO_FALHOU`, `FALHOU`, `parcelas`, `telefone` e `notificarComprador` (§1).
3. `Custodia.carteiraDestino` vira o agregado `CarteiraVendedor` (D5).
4. Entra o `Encerramento`, com motivo, responsável e data, para a auditoria da RN005.
5. `prazoDespacho` deixa de ser gravado e passa a ser calculado a partir de `pagoEm` (RN008).
6. `cancelar`, `reembolsar` e `registrarEstorno` viram um único `encerrar(estratégia, …)`.

**Grafo acíclico:** todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`. `MovimentacaoEstoqueServico` (T1) é do mesmo módulo.

## 4. Contrato REST (BFF `ui-backend`)

Prefixo `Backend.PREFIXO + "adm/pedido/…"`. Toda rota exige `ADMINISTRADOR` (RN009) e responde 403 sem a autorização. Valores monetários são strings decimais (`"68.00"`).

| Método e rota | Uso (tela) | RN |
| :--- | :--- | :--- |
| `GET adm/pedido/pesquisa?status&inicio&fim&termo&pagina&tamanho` → `{total, contagemPorStatus, itens[]}` | Abas com contagem, filtros e tabela (T-P09) | RN002, RN008 |
| `GET adm/pedido/{numero}/visualizacao` | Detalhes (T-P10); 404 com "não existe pedido com o número …" | RN001, RN008 |
| `GET adm/pedido/carteira` → `{saldo, lancamentos[]}` | Cartão "Carteira do vendedor" (T-P09) | RN007 |
| `POST adm/pedido/{numero}/despachar` `{transportadora, codigoRastreio, dataEnvio, previsaoEntrega}` | Modal de despacho (T-P11) | RN003 |
| `POST adm/pedido/{numero}/rastreio` `{descricao, ocorridoEm, local}` | Modal de rastreio (T-P12) | RN003 |
| `POST adm/pedido/{numero}/entregar` `{recebedor, entregueEm, assinatura}` | Modal de entrega (T-P13) | RN004, RN007 |
| `POST adm/pedido/{numero}/cancelar` `{motivo}` | Modal de encerramento (T-P14) | RN006, RN007 |
| `POST adm/pedido/{numero}/reembolsar` `{motivo}` | Modal de encerramento (T-P14) | RN005, RN006 |
| `POST adm/pedido/{numero}/revogar-transacao` `{referenciaGateway}` | Simulação do aviso do meio de pagamento (T-P15, decisão D3) | RN005 |

`GET /backend/autenticacao` ganha as flags `pedidoAdm.{buscar, despachar, entregar, encerrar}`, no mesmo padrão de `catalogoAdm`. Erros de regra respondem 422 com `{mensagem}`, como na T1.

## 5. Integração com a loja (Ricardo)

Hoje o pedido da loja tem quatro status (`PENDENTE`, `PAGO`, `CANCELADO`, `REEMBOLSADO`) e um `Envio` próprio (`AGUARDANDO_PAGAMENTO` → `POSTADO` → `ENTREGUE`). A loja não tem cancelamento de pedido pago nem transação revogada. Proposta (decisão D1, opção A, **sem alterar o domínio do Ricardo**):

1. **O `PedidoAdm` é a visão administrativa do mesmo pedido**, ligado pelo número (`PAD_NUMERO` = `PED_CODIGO`).
2. **Loja → `adm`:** nova ponte `PedidoAdmPedidoObserver` em `infraestrutura.loja.compra`, registrada ao fim da lista do `PedidoEventoObserver` em `LojaInfraConfiguracao`, ao lado da ponte da T1. Ela chama explicitamente `PagamentoPedidoAdmServico` e `EncerramentoFinanceiroPedidoServico`:
   - `aoCriarPedido` → cria o `PedidoAdm` `CRIADO`.
   - `aoAprovarPagamento` → `PAGO` + custódia `RETIDA` + `PedidoPago`.
   - `aoCancelarOuExpirarPedido` → `CANCELADO`, sem custódia.
   - `aoReembolsarPedido` → reembolso pela estratégia, com o motivo "Reembolso solicitado na loja".
   - Toda chamada é **idempotente**: um pedido já encerrado no `adm` é ignorado.
3. **`adm` → loja:** SPI `IPedidoLojaSincronizacao`, implementada em `infraestrutura.adm.pedido` sobre o `CompraServico` do Ricardo, para o cliente ver o andamento em "Acompanhar Pedido":
   - Despachar → `postarEnvio`.
   - Confirmar entrega → `marcarEntregue`.
   - Cancelar pedido pago, reembolsar ou estornar → `reembolsarPedido`. É o único encerramento de pedido pago que a loja conhece. No `adm` o status fica `CANCELADO`, `REEMBOLSADO` ou `ESTORNADO`.
   - O `PedidoAdm` é gravado **antes** da chamada à loja. Assim, quando a ponte do item 2 for acionada de volta, ela encontra o pedido já encerrado e não faz nada.
4. **Estoque:** a devolução usa o `MovimentacaoEstoqueServico` da T1. A ponte `EstoqueCatalogoPedidoObserver` também devolve quando a loja reembolsa, mas o serviço é idempotente por pedido (`AJE_PEDIDO_REFERENCIA`), então não há devolução dupla.
5. **Consulta:** `PedidoLojaConsultaInfra` lê `PED_PEDIDO`, `IPE_ITEM_PEDIDO` e `USR_USUARIO_CONTA`. O nome do cliente vem do apelido em `PCM_PERFIL_COMUNITARIO`, ou do destinatário do endereço se não houver perfil. A pesquisa da RN002 é uma consulta CQRS em `aplicacao` que junta `PAD_` com essas tabelas.
6. **Sementes e retroativo:** na partida, os pedidos da loja que ainda não têm `PedidoAdm` são criados com o status equivalente. Em ambiente de demonstração, a semente cria também os pedidos `PED-100`, `PED-101` e `PED-102` do cenário.

**Impacto em outras equipes:**
- Edição de `LojaInfraConfiguracao` (Ricardo) para registrar a ponte.
- Uso do `CompraServico` dele pela SPI.
- Leitura de `PCM_` (Lucas), só leitura.
- `comprar-produto.feature` e as suítes de `comunidade` entram na regressão obrigatória.

## 6. Frontend (`frontend/src/features/adm/orders/`)

| Id | Tela | Rota / componente | Dados |
| :--- | :--- | :--- | :--- |
| **T-P09** | Gestão de Pedidos (abas, filtros, tabela, carteira) | `/adm/pedidos` · `pages/AdminOrdersPage.tsx`, `components/OrderStatusTabs.tsx`, `OrderFilterBar.tsx`, `OrderTable.tsx`, `SellerWalletCard.tsx` | `pesquisa`, `carteira` |
| **T-P10** | Detalhes do Pedido | `/adm/pedidos/:numero` · `pages/AdminOrderDetailPage.tsx`, `components/OrderTimeline.tsx`, `CustodyCard.tsx` | `visualizacao` |
| **T-P11** | Despachar Pedido (modal) | `components/DispatchOrderModal.tsx` | `despachar` |
| **T-P12** | Registrar Evento de Rastreio (modal) | `components/TrackingEventModal.tsx` | `rastreio` |
| **T-P13** | Confirmar Entrega (modal com assinatura) | `components/ConfirmDeliveryModal.tsx`, `SignaturePad.tsx` | `entregar` |
| **T-P14** | Encerrar Pedido (cancelar ou reembolsar) | `components/CloseOrderModal.tsx` | `cancelar`, `reembolsar` |
| **T-P15** | Aviso do Meio de Pagamento (transação revogada) | `components/RevokeTransactionModal.tsx` | `revogar-transacao` |

- Estado de UI em `stores/ordersUiStore.ts` (Zustand): aba, filtros, modal aberto e faixa de resultado. Dados do servidor via TanStack Query (`api/adminOrdersQueries.ts`); formulários com React Hook Form.
- **Layout:** igual à T1. A barra superior `AdminNavbar` ganha o link "Pedidos" ao lado de "Catálogo" e "Aberturas".
- **Botões por status:**

  | Status | Botões |
  | :--- | :--- |
  | `PAGO` | Despachar, Cancelar, Reembolsar |
  | `ENVIADO` | Registrar rastreio, Confirmar entrega, Reembolsar |
  | `ENTREGUE` | Reembolsar |
  | Finais | Nenhum |

  "Simular transação revogada" aparece em `PAGO`, `ENVIADO` e `ENTREGUE`.
- Tokens exclusivamente de `tokens.css` (Stitch *Nautical Blue & White Marketplace*).

## 7. Inventário da Etapa 3 por módulo

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacotes `pedido` (+ `spi`) e `carteira` (+ `spi`) com `@NullMarked`; 3 estratégias; 4 serviços; `GestaoDePedidosStepDefinitions` real, com Mockito nas SPIs e `Clock` fixo; tag `@esqueleto` removida |
| `aplicacao` | `PedidoAdmResumo` (projeção da tabela), `PedidoAdmConsulta` com contagem por status e busca |
| `infraestrutura` | `PedidoAdmJpa`, `EventoRastreioJpa`, `CarteiraVendedorJpa`, `LancamentoCarteiraJpa`, `EventoPedidoAdmJpa` e repositórios; `PedidoLojaConsultaInfra`; `PedidoLojaSincronizacaoInfra`; `ExecutorTransacionalSpring`; `PedidoAdmPedidoObserver` (ponte em `infraestrutura.loja.compra`); `@DataJpaTest` |
| `ui-backend` | `PedidoAdmControlador`, `PedidoAdmConfiguracao` (mapa das estratégias), sementes, retroativo dos pedidos da loja, flags em `AutenticacaoRecurso`, `@SpringBootTest` |
| `frontend` | `features/adm/orders/**`, `stores/ordersUiStore.ts`, rotas `/adm/pedidos` e `/adm/pedidos/:numero`, link "Pedidos" no `AdminNavbar`, testes Vitest |

## 8. Testes e critérios de aceite (Etapa 4)

1. `gestao-de-pedidos.feature`: **34/34 execuções aprovadas** e tag `@esqueleto` removida.
2. Regressão: `gestao-do-catalogo.feature` 36/36, `abertura.feature`, `comunidade` e `loja` sem falhas novas. As falhas já conhecidas (Wishlist, `PedidoRepositorioTest`, `LojaControladoresTest`) são documentadas, não corrigidas.
3. `@DataJpaTest` dos novos repositórios e da consulta; `@SpringBootTest` do controlador, cobrindo 403 sem administrador e 422 nas regras.
4. `pnpm test` e `pnpm build` verdes; testes das páginas `/adm/pedidos` e `/adm/pedidos/:numero`.
5. Teste de conformidade GoF: sem `switch` por tipo em `EncerramentoFinanceiroPedidoServico`; zero `Observer` em `dominio-adm`.
6. Teste ponta a ponta no Docker:
   1. Comprar como `ricardo`, conferindo que o pedido aparece `PAGO` no `adm` com custódia `RETIDA`.
   2. Despachar, conferindo o rastreio em "Acompanhar Pedido".
   3. Entregar, conferindo o saldo da carteira.
   4. Reembolsar, conferindo a custódia `DEVOLVIDA`, o estoque de volta e o pedido `REEMBOLSADO` na loja.
   5. Repetir com estorno e com cancelamento.

## 9. Decisões para o integrante (gate antes da Etapa 3) — **respondidas em 02/12/2026**

> Respostas do integrante: **D1 = A** (espelhar a loja), **D2 = A** (ler da loja), **D3 = A** (botão de simulação), **D4 = A** (assinatura desenhada), **D5 = A** (carteira única TCGHub), **D6 = A** (pedido enviado só é reembolsado).

| # | Decisão | Recomendação |
| :---: | :--- | :--- |
| **D1** | Integração com a loja: **(A)** o `PedidoAdm` espelha o pedido real da loja nos dois sentidos (§5), sem mudar o domínio do Ricardo; **(B)** pedidos administrativos isolados, só com sementes | **A**: sem ela, o administrador gerencia pedidos que não existem e o cliente nunca vê o despacho. Exige avisar o Ricardo, como na T1. |
| **D2** | Dados do cliente, itens e endereço: **(A)** lidos da loja por SPI; **(B)** copiados para tabelas do `adm` | **A**: a loja já é dona desses dados e eles não mudam depois da compra. Copiar duplicaria 3 tabelas. |
| **D3** | Como disparar a "transação revogada" (não há gateway real): **(A)** botão "Simular aviso do meio de pagamento" no painel do administrador, que chama o método de sistema; **(B)** só por teste automatizado | **A**: deixa o fluxo do estorno demonstrável na apresentação. O método de domínio continua sem exigir administrador, como manda a RN005. |
| **D4** | Assinatura digital no comprovante: **(A)** desenhada com o mouse ou o dedo em um quadro, gravada como imagem PNG; **(B)** só o nome de um arquivo, digitado | **A**: é o que "assinatura digital" sugere na tela. O domínio só exige um texto não vazio, então o cenário com "assinatura-nami.png" continua valendo. |
| **D5** | Carteira do vendedor: **(A)** uma única carteira da loja, "TCGHub"; **(B)** uma carteira por vendedor | **A**: o TCGHub tem um só vendedor (a própria loja). Não há cadastro de vendedores em nenhuma RN. |
| **D6** | Cancelamento de pedido `ENVIADO`: **(A)** bloqueado, com orientação para reembolsar; **(B)** permitido | **A**: a mercadoria já saiu, e o PDF só autoriza cancelar antes do envio. Nenhum cenário cancela pedido enviado. |

## 10. Riscos

| Risco | Mitigação |
| :--- | :--- |
| Laço entre a ponte loja → `adm` e a sincronização `adm` → loja | O `PedidoAdm` é gravado antes da chamada à loja, e a ponte ignora pedidos já encerrados; um teste de integração cobre o reembolso feito pelo `adm` |
| Devolução dupla de estoque | Idempotência por pedido do `MovimentacaoEstoqueServico` (T1), já testada |
| `reembolsarPedido` da loja exige solicitante autenticado (dono ou administrador) | A SPI passa o administrador da sessão. Na simulação de estorno (D3) também há sessão de administrador. |
| A loja não tem cancelamento de pedido pago nem transação revogada | Os dois viram reembolso na loja, e o status preciso fica no `adm`. A diferença fica registrada para o Ricardo, sem mudar o domínio dele. |
| `.cml` definitivo do integrante divergir | A §3 lista as 6 diferenças |

## 11. Commits previstos (Conventional Commits, em inglês)

1. `docs(plan): add T2 order management spec, DBML, prototypes, and technical plan`
2. `docs(reports): add T2 planning audit report and AI interaction log`
3. `feat(adm): implement order aggregate, seller wallet, and financial closing strategies`
4. `test(bdd): automate T2 order management Cucumber step definitions`
5. `feat(infraestrutura): add T2 JPA persistence, store order bridge, and sync adapters`
6. `feat(aplicacao): add admin order projections and queries`
7. `feat(ui-backend): add admin order REST controller, auth flags, and seeds`
8. `feat(frontend): implement admin order pages and modals`
9. `docs(reports): add T2 final audit report and AI interaction log`
