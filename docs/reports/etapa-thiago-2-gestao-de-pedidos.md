# Relatório de Auditoria — Etapas 3 a 5: Implementação e Validação de `T2 — Gestão de pedidos` (`adm / F003`)

- **Data:** 02/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** implementação da T2 de Thiago Medeiros, conforme o [plano](../plans/etapa-thiago-2-gestao-de-pedidos.md) aprovado em [etapa-thiago-2-planejamento.md](etapa-thiago-2-planejamento.md)
- **Decisões do integrante (gate):**
  - D1: espelhar o pedido da loja.
  - D2: ler da loja, por SPI, os dados que o `adm` não copia.
  - D3: botão de simulação para a transação revogada.
  - D4: assinatura desenhada num quadro (PNG).
  - D5: carteira única `TCGHUB`.
  - D6: pedido `ENVIADO` só é reembolsado.
- **Parecer:** ✅ **APROVADO COM RESSALVAS.** Nenhuma ressalva bloqueia a T2:
  - duas dependem de ciência de outras equipes (§5);
  - as demais são falhas de outras equipes que já existiam antes da T2 (§3.2).

## 1. Resumo

A Gestão de pedidos funciona de ponta a ponta:

- Cada pedido criado na loja ganha a sua visão administrativa (`PedidoAdm`), que acompanha pagamento, custódia, despacho, rastreio, entrega e encerramento financeiro. Os dados ficam em 5 tabelas JPA novas.
- Os pedidos que a loja já tinha entram por carga retroativa na inicialização.
- O administrador despacha, registra rastreio, confirma a entrega com assinatura digital, cancela, reembolsa e simula a transação revogada pelo meio de pagamento.
- Cada ação é levada à loja: postagem, entrega, reembolso ou cancelamento.
- A entrega libera a custódia para a carteira do vendedor.
- Reembolso, estorno e cancelamento de pedido pago devolvem a custódia, debitam a carteira quando ela já tinha sido creditada e devolvem o estoque ao catálogo da T1.
- Os três encerramentos financeiros são estratégias (**Strategy**) escolhidas em tempo de execução, sem `switch`.
- As telas `/adm/pedidos` e `/adm/pedidos/:numero` cobrem os protótipos T-P09 a T-P15.

## 2. Inventário

| Módulo | Arquivos novos | Conteúdo |
| :--- | :---: | :--- |
| `dominio-adm` | 43 | Pacotes `pedido` e `pedido.spi`:<br>• agregado `PedidoAdm` e objetos de valor<br>• 3 estratégias de encerramento<br>• `PedidoAdmServico` e `EncerramentoFinanceiroPedidoServico`<br>• 4 SPIs<br><br>Pacotes `carteira` e `carteira.spi`: `CarteiraVendedor` e `CarteiraVendedorServico`.<br><br>Testes: `ConformidadeStrategyPedidoTest` |
| `infraestrutura` | 17 | Entidades `PAD_`, `RAS_`, `CVD_`, `LCV_` e `EPA_` com seus repositórios.<br><br>Adaptadores da loja:<br>• `PedidoLojaConsultaInfra` (itens, valores, endereço, cliente)<br>• `PedidoLojaSincronizacaoInfra`<br><br>Ponte `PedidoAdmPedidoObserver` e `PedidoAdmRepositorioTest` |
| `ui-backend` | 4 | `PedidoAdmControlador` (9 rotas), `PedidoAdmConfiguracao` (estratégias, carteira, serviço de encerramento e carga retroativa), `package-info` e `PedidoAdmControladorTest` |
| `frontend` | 12 | `features/adm/orders/**`:<br>• 2 páginas<br>• modais, quadro de assinatura e cartão da carteira<br>• API, consultas, tipos e teste<br><br>`stores/ordersUiStore.ts` (+ teste) |

**Arquivos existentes alterados:**

| Arquivo | Dono | Alteração |
| :--- | :--- | :--- |
| `infraestrutura/.../loja/LojaInfraConfiguracao.java` | Ricardo | Registra `PedidoAdmPedidoObserver` como **último** item da lista do `PedidoEventoObserver`, depois da ponte da T1 |
| `ui-backend/.../seguranca/AutenticacaoRecurso.java` e `AutenticacaoControlador.java` | Transversal | Novo grupo de flags `pedidoAdm` (`buscar`, `alterar`, `despachar`, `entregar`, `encerrar`) |
| `frontend/src/features/store/checkout/components/OrderTimelineCard.tsx` e `utils/storeFormatters.ts` (+ `OrderTimelineCard.test.tsx`) | Ricardo | Correção apontada pelo integrante no teste manual: o rastreamento do cliente só reconhecia `ENVIADO`, mas o `StatusEnvio` da loja é `POSTADO`. O pedido despachado pelo admin (e o PED-1001 da semente) ficava em "Em Preparação". Agora `POSTADO` aparece como "Enviado". Na mesma rodada, o "Registrar rastreio" do admin passou a levar o envio da loja a `EM_TRANSITO` ("Em Transporte"): a loja não tem essa transição, então `PedidoLojaSincronizacaoInfra.registrarTransito` refaz o `Envio` pelos construtores públicos, sem alterar o domínio do Ricardo |
| `frontend/src/components/layout/AdminNavbar.tsx` e `frontend/src/routes/index.tsx` | Lucas | Link "Pedidos" e rotas `/adm/pedidos` e `/adm/pedidos/:numero` |
| `gestao-de-pedidos.feature` e `GestaoDePedidosStepDefinitions.java` | Thiago | Tag `@esqueleto` removida; passos reais |
| `tcghub/docs/adm/projeto.dbml` | Thiago | Coluna `PAD_TIPO_ENCERRAMENTO` (desvio 3) |
| `AGENTS.md` §4 | Supervisor | Status da Gestão de pedidos: "Implementado" |

## 3. Testes verificados

### 3.1 Testes da T2

| Suíte | Resultado |
| :--- | :--- |
| Cucumber `gestao-de-pedidos.feature` | ✅ 24 cenários (4 esquemas), 34 execuções passando, sem `PendingException` |
| `ConformidadeStrategyPedidoTest` | ✅ 5/5:<br>• uma estratégia por tipo<br>• duplicata recusada<br>• tipo sem estratégia recusado<br>• estratégias diferem em pré-condição, status e evento<br>• nenhum `switch` nem comparação com `TipoEncerramentoFinanceiro` no contexto de pedidos |
| `PedidoAdmRepositorioTest` (`@DataJpaTest`, H2) | ✅ 4/4:<br>• ciclo completo com rastreio, comprovante e encerramento<br>• listagem por período<br>• carteira sem lançamento duplicado<br>• evento gravado uma vez por tipo |
| `PedidoAdmControladorTest` (`@SpringBootTest`) | ✅ 6/6:<br>• flags<br>• 403 para usuário comum<br>• carga retroativa do PED-1001<br>• ciclo despacho, rastreio, entrega e reembolso, com carteira, estoque e loja<br>• transação revogada<br>• cancelamento, abas e busca |
| Vitest `ordersUiStore.test.ts` + `AdminOrdersPage.test.tsx` | ✅ 7/7:<br>• RN009<br>• abas com contadores, carteira e selo ALTA<br>• despacho com 4 campos<br>• reembolso com motivo e impacto<br>• entrega exige assinatura |

### 3.2 Regressão completa

Comando: `mvn test -pl ui-backend -am -Dmaven.test.failure.ignore=true "-Dcucumber.filter.tags=not @esqueleto"`. Ele cobre todos os módulos.

| Módulo | Resultado | Observação |
| :--- | :--- | :--- |
| `dominio-adm` | ✅ 142 executados, 0 falhas, 40 ignorados | Os ignorados são T3 e T4 (`@esqueleto`). Aberturas (Lucas) e catálogo (T1) continuam verdes |
| `dominio-comunidade` | ✅ 82/82 | — |
| `dominio-loja` | ⚠️ 47 executados, 11 erros | **Já existia** (relatório da T1, §3.2): `wishlist.feature` sem `@esqueleto` |
| `aplicacao` | ✅ 9/9 | — |
| `infraestrutura` | ⚠️ 69 executados, 1 falha | **Já existia:** `PedidoRepositorioTest` espera `PED-1001` e depende da ordem dos testes |
| `ui-backend` | ⚠️ 43 executados, 1 falha | **Já existia:** `LojaControladoresTest` compara `expiraEm` em nanossegundos com o valor do banco em microssegundos |

**Frontend:**

- `pnpm build` (`tsc -b` + Vite) passou sem erros.
- `pnpm test`: 98/100 e 97/100 em duas execuções. As falhas vêm de testes de checkout e de avaliações (Ricardo e Lucas), e o conjunto que falha muda a cada execução.
- Sem os testes da T2, também falharam 3 de 93. Rodados isoladamente, os mesmos arquivos passam 12/12.
- Conclusão: é intermitência de tempo já existente nessas suítes sob carga, não efeito da T2.

### 3.3 Ponta a ponta no Docker (PostgreSQL)

Após `docker compose build backend` e `up -d`, o contêiner ficou saudável e o `ddl-auto=update` criou as 5 tabelas. A carga retroativa trouxe o `PED-1001` da semente da loja como `PAGO`, com custódia retida.

Na sequência, o cliente `ricardo` comprou pela API da loja e o administrador `a` agiu pela API do `adm`. Ambos usaram sessão e `X-XSRF-TOKEN`.

| Passo | Pedido `adm` | Efeitos |
| :--- | :--- | :--- |
| Compra paga na loja (PED-1002) | `PAGO`, pagamento `APROVADO`, custódia `RETIDA` R$ 288,00; cliente com apelido e e-mail do perfil | Estoque do catálogo 5 → 3 (2 unidades no carrinho) |
| Entregar antes de enviar | 409, "Apenas pedidos com status ENVIADO podem ser entregues" | — |
| Despachar só com a transportadora | 422, mensagem da RN003 | — |
| Despachar | `ENVIADO` | Loja: envio `POSTADO` |
| Registrar rastreio | 1 evento | Loja: envio `EM_TRANSITO`, com o evento `ENVIO_EM_TRANSITO` no histórico do cliente (verificado no PED-1010, após ajuste pedido pelo integrante) |
| Cancelar pedido enviado | 409, "Pedido enviado só pode ser reembolsado" (D6) | — |
| Confirmar entrega | `ENTREGUE`, custódia `LIBERADA` | Carteira R$ 0,00 → R$ 288,00; loja: envio `ENTREGUE` |
| Reembolsar sem motivo | 422, "O motivo do reembolso é obrigatório" | — |
| Reembolsar | `REEMBOLSADO`, custódia `DEVOLVIDA` | Carteira → R$ 0,00; estoque → 5; loja `REEMBOLSADO` |
| Reembolsar de novo | 409, "O pedido PED-1002 já foi reembolsado" | — |
| Simular transação revogada (PED-1003) | `ESTORNADO`, pagamento `REVOGADO`, encerramento `ESTORNO` | Estoque devolvido; loja `REEMBOLSADO` |
| Cancelar pedido pago (PED-1004) | `CANCELADO`, pagamento `REEMBOLSADO` | Estoque devolvido; loja `REEMBOLSADO` |
| Cliente cancela pedido pendente na loja (PED-1005) | `CRIADO` → `CANCELADO` pela ponte | — |
| Cliente reembolsa na loja (PED-1006) | `REEMBOLSADO`, motivo "Reembolso solicitado na loja", sem responsável | — |
| `GET adm/pedido/pesquisa` como usuário comum | 403 | — |

## 4. Conformidade

| Item | Resultado |
| :--- | :--- |
| Clean Architecture | ✅ `dominio-adm` depende só de `dominio-compartilhado`. Loja e comunidade são lidas e alteradas apenas por SPIs implementadas em `infraestrutura` (D2) |
| Grafo acíclico | ✅ Sem dependência nova entre subdomínios. `carteira` referencia o pedido por `String`, para evitar ciclo de pacotes com `pedido` |
| D5 | ✅ `PedidoAdmServico` e os repositórios são registrados pelo `AgregadoRegistrador`. Os demais serviços são `@Bean`. Fluxo base por Template Method (transversal) |
| Modelo anêmico | ✅ `PedidoAdm` e `CarteiraVendedor` são imutáveis, com transições e invariantes no próprio agregado (sem pular etapas, custódia, idempotência dos lançamentos) |
| Dinheiro | ✅ `BigDecimal` no domínio; strings decimais no BFF |
| `@Transactional` em controlador | ✅ Nenhum. Cada `POST` roda numa transação do D5 (`PostMappingTransactionAttributeSource`) |
| Funcionalidade completa | ✅ Escrita, validação, regras, transições de estado, consulta, persistência relacional e telas web |
| RN001 a RN009 | ✅ Cobertas por cenários BDD e expostas no BFF e nas telas |

## 5. Trava GoF e as pontes com outras equipes

| Item | Resultado |
| :--- | :--- |
| Padrão de Thiago | ✅ **Strategy**: `IEncerramentoFinanceiroPedidoStrategy`, implementada por:<br>• `CancelamentoPedidoStrategy`<br>• `ReembolsoPedidoStrategy`<br>• `EstornoPedidoStrategy`<br><br>As três são beans indexados por `EnumMap` no `EncerramentoFinanceiroPedidoServico`. Diferem em pré-condição, status final do pedido e do pagamento e evento (`PedidoCancelado`, `PedidoReembolsado`, `TransacaoRevogada`) |
| `Observer` em código de Thiago | ✅ Nenhum em `dominio-adm`. Os eventos do pedido são gravados por chamada direta à SPI `IEventoPedidoAdmRegistro` |
| Ponte `PedidoAdmPedidoObserver` | ⚠️ Mesmo arranjo da T1. A classe implementa a interface de Ricardo `IPedidoEventoObserver` e só chama os contratos explícitos `PedidoAdmServico` e `EncerramentoFinanceiroPedidoServico`, cujas operações de sistema são idempotentes. **Pendente: ciência do Ricardo** (edição em `LojaInfraConfiguracao`) |
| Sincronização adm → loja | ⚠️ `PedidoLojaSincronizacaoInfra` usa a API pública do `Pedido` da loja (`postarEnvio`, `marcarEntregue`, `reembolsar`, `cancelar`) e notifica o assunto do Observer do Ricardo. A loja não tem status para cancelamento de pedido pago nem para estorno: nesses casos ela mostra `REEMBOLSADO`, e o status exato fica no `adm`. **Pendente: ciência do Ricardo** |
| Leitura do perfil comunitário | ⚠️ O nome do cliente vem do apelido em `PCM_` (Lucas), só leitura. **Pendente: ciência do Lucas**, junto com o link "Pedidos" na `AdminNavbar` |

## 6. Desvios em relação ao plano

| # | Plano | Implementado | Motivo |
| :---: | :--- | :--- | :--- |
| 1 | SPI `IExecutorTransacional` para a RN007 ("mesma transação") | Sem SPI: cada `POST` do BFF já é uma transação do D5, e os serviços rodam dentro dela | O D5 já entrega a atomicidade. Uma SPI só repetiria esse comportamento |
| 2 | Listagem por projeção CQRS em `aplicacao` | `PedidoAdmServico.pesquisar` no domínio, com contagem por status e ordenação por prioridade; o repositório filtra o período em Java | RN008 (prioridade por tempo desde o pagamento) e a busca por cliente na loja ficam no domínio. O volume de pedidos da disciplina não exige uma projeção |
| 3 | — | Coluna extra `PAD_TIPO_ENCERRAMENTO` (DBML atualizado) | Guardar qual estratégia encerrou o pedido |
| 4 | — | A carga retroativa ignora pedidos que a loja já tinha reembolsado | O estoque deles já voltou. Encerrá-los no `adm` devolveria o estoque de novo |
| 5 | Um arquivo por modal (`DispatchOrderModal.tsx`, …) | Os 5 modais ficam em `components/OrderModals.tsx`, e a casca comum em `OrderUi.tsx` | Os modais compartilham casca, botões e campos. Os nomes de componente são os do protótipo |
| 6 | Coluna "Custódia" na tabela T-P09 | A custódia aparece no detalhe (T-P10). Na tabela ficam pagamento, status e prioridade | Evita mais uma consulta por linha. Pode voltar se o integrante pedir |
| 7 | Erros de regra com 422 | 422 para dado inválido e 409 para transição de estado proibida | Mapeamento padrão do D5 (`IllegalArgumentException` → 422, `IllegalStateException` → 409) |

## 7. Pendências e recomendações

1. **Ricardo:** registrar a ciência da segunda ponte em `LojaInfraConfiguracao` e da sincronização adm → loja (§5), além da correção de `POSTADO` no `OrderTimelineCard` (§2).
2. **Ricardo:** as recomendações da T1 continuam valendo:
   - `@esqueleto` em `wishlist.feature`;
   - `PedidoRepositorioTest` independente da ordem;
   - `expiraEm` truncado em `LojaControladoresTest`.

   Também vale aumentar o tempo limite dos testes de checkout do frontend, que falham de forma intermitente na suíte completa.
3. **Lucas:** registrar a ciência do link "Pedidos" na `AdminNavbar` e da leitura do apelido em `PCM_`.
4. **Commits:** nada foi commitado. Os commits ficam a cargo do `repo-guardian`, quando o integrante pedir.
