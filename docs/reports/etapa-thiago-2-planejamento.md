# Relatório de Auditoria — Etapa T2, Validação do Planejamento — `F003 — Gestão de pedidos` (`adm`)

- **Data:** 02/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** artefatos da Etapa 1 (`architect` + `designer`) da T2 de Thiago Medeiros
- **Parecer:** ✅ **APROVADO COM CONDIÇÕES**. A Etapa 3 só começa depois que o integrante responder às decisões D1 a D6 do [plano](../plans/etapa-thiago-2-gestao-de-pedidos.md#9-decisões-para-o-integrante-gate-antes-da-etapa-3) (gate obrigatório de [docs/team-thiago.md](../team-thiago.md)).

## 1. Gate de confirmação
✅ O integrante pediu explicitamente: "vamos pra feature 2". Nenhum código Java ou React foi produzido (0 arquivos alterados em `src/main` e em `frontend/src`).

## 2. Artefatos auditados

| Artefato | Local | Resultado |
| :--- | :--- | :--- |
| Especificação funcional | [tcghub/docs/adm/funcionalidades/F003.md](../../tcghub/docs/adm/funcionalidades/F003.md) | ✅ RN001–RN009 numeradas, ciclo de vida com tabela de status (pedido, pagamento e custódia) e tabela do Strategy; sem contradição com `F002` (a devolução de estoque reaproveita a RN007 da T1) |
| Modelo relacional | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) | ✅ 5 tabelas novas, nomes maiúsculos, prefixos de 3 letras, IDs autoincrementados, colunas de índice nas listas e índices únicos de idempotência |
| Plano técnico | [docs/plans/etapa-thiago-2-gestao-de-pedidos.md](../plans/etapa-thiago-2-gestao-de-pedidos.md) | ✅ Escopo, Strategy, modelo tático, contrato REST, integração, frontend, inventário, testes, decisões, riscos e commits |
| User Story Map | [docs/user-story-map/README.md §3.9](../user-story-map/README.md) | ✅ US-76 a US-85, sem colidir com US-1 a US-75 |
| Protótipos | [docs/prototipos/README.md §6.10](../prototipos/README.md) | ✅ T-P09 a T-P15. O PDF não tem telas desta funcionalidade; as telas foram desenhadas no padrão visual da T1, e isso está declarado na seção |
| Linguagem onipresente | [docs/linguagem-onipresente/README.md §13](../linguagem-onipresente/README.md) | ⏳ Reservada para o integrante (decisão da Onda 1) |
| Modelo Context Mapper | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | ⏳ Provisório e inalterado; as 6 diferenças estão listadas no plano, §3 |

## 3. Verificações objetivas

| Verificação | Comando / método | Resultado |
| :--- | :--- | :--- |
| Sintaxe do `.cml` do `adm` | `mvn exec:java -f .agents/skills/validar-modelo/scripts/pom.xml -Dexec.args="validate --input docs/adm/projeto.cml"` | ✅ "The CML file 'docs/adm/projeto.cml' has been validated without errors." |
| Colisão de prefixos | Prefixos duplicados entre `docs/*/projeto.dbml` | ✅ 0 duplicados. Novos: `PAD_`, `RAS_`, `CVD_`, `LCV_`, `EPA_`. O `EVP_` (eventos do pedido da loja) foi evitado |
| Convenção de chave estrangeira | Nome da FK = nome da PK referenciada | ✅ 3/3 FKs conformes (`PAD_ID` ×2, `CVD_ID`) |
| Código de negócio | `git status` | ✅ Só documentação alterada |
| Cenários rastreados | `gestao-de-pedidos.feature` contra o plano e o User Story Map | ✅ 24/24 cenários (34 execuções) associados a uma história e a uma RN |

## 4. Rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas

| RN | Cenários | Histórias | Protótipos | Tabelas |
| :--- | :---: | :--- | :--- | :--- |
| RN001 Detalhes do pedido | 2 | US-77 | T-P10 | `PAD_PEDIDO_ADM`, `RAS_EVENTO_RASTREIO` + SPI `IPedidoLojaConsulta` (`PED_`, `IPE_`, `USR_`, `PCM_`) |
| RN002 Listagem por status | 3 (5 execuções) | US-76 | T-P09 | Índice `(PAD_STATUS, PAD_CRIADO_EM)` + consulta CQRS |
| RN003 Transição e despacho | 5 (11 execuções) | US-79, US-80, US-81 | T-P11, T-P12 | `PAD_TRANSPORTADORA`…`PAD_PREVISAO_ENTREGA`, `RAS_` |
| RN004 Entrega pelo admin | 4 (6 execuções) | US-81 | T-P13 | `PAD_RECEBEDOR`, `PAD_ENTREGUE_EM`, `PAD_ASSINATURA` |
| RN005 Reembolso e estorno | 3 | US-83, US-84 | T-P14, T-P15 | `PAD_MOTIVO_ENCERRAMENTO`, `EPA_` (único por pedido e tipo), `AJE_` da T1 |
| RN006 Entregue não volta | 2 | US-82, US-83 | T-P14 | `LCV_` (`DEBITO_REEMBOLSO`) |
| RN007 Custódia | 3 | US-81, US-82, US-85 | T-P09, T-P13 | `PAD_CUSTODIA_*`, `CVD_`, `LCV_` + `IExecutorTransacional` |
| RN008 Prazo de despacho | 1 | US-78 | T-P09, T-P10 | `PAD_PAGO_EM` (prioridade calculada) |
| RN009 Autorização | 1 (+1 compartilhado com a RN004: cliente não marca entrega) | US-76 a US-83 | Todas | Flags `pedidoAdm` em `GET /backend/autenticacao` |

**Total:** 24/24 cenários, 9/9 RNs, 10 histórias, 7 protótipos.

## 5. Trava GoF

| Item | Resultado |
| :--- | :--- |
| Padrão do integrante | ✅ `Strategy`: `IEncerramentoFinanceiroPedidoStrategy` com `Cancelamento`, `Reembolso` e `Estorno`, escolhidos por mapa em `EncerramentoFinanceiroPedidoServico` (sem `switch`). As estratégias variam pré-condição, status finais e evento, exatamente como a justificativa do [AGENTS.md §5](../../AGENTS.md) |
| `Observer` em código de Thiago | ✅ Nenhum. Os eventos `PedidoReembolsado` e `TransacaoRevogada` vão para uma única SPI (`IEventoPedidoAdmRegistro`) por chamada direta |
| `Proxy` ou `Template Method` próprios | ✅ Nenhum previsto. Os repositórios seguem os abstratos D5 da camada transversal |
| **Ponte `PedidoAdmPedidoObserver` (D1-A)** | ⚠️ **Aceita com condição.** Mesmo arranjo da ponte de estoque da T1 e da ponte `CompraVerificadaPedidoObserver` do Lucas: implementa a interface do Ricardo, fica em `infraestrutura.loja.compra` e chama serviços explícitos do `adm`. **Condição:** registrar a ciência do Ricardo no relatório final, junto com a pendência da T1 |

## 6. Arquitetura e grafo acíclico
✅ Todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`. Os dados e as operações da loja são acessados por duas SPIs, `IPedidoLojaConsulta` e `IPedidoLojaSincronizacao`, implementadas em `infraestrutura`. A "mesma transação" da RN007 usa a SPI `IExecutorTransacional`, implementada com Spring em `infraestrutura`. Assim, o domínio não depende de Spring e o controlador não usa `@Transactional`.

## 7. Apontamentos (não impeditivos)

1. **Laço loja ↔ `adm`:** o plano resolve gravando o `PedidoAdm` antes de chamar a loja e tornando a ponte idempotente. Esse caminho precisa de um teste de integração na Etapa 4, previsto na §8 do plano.
2. **Mapeamento de status assimétrico:** cancelamento de pedido pago e estorno aparecem como `REEMBOLSADO` na loja, porque o domínio do Ricardo não tem esses estados. A escolha evita mexer em outra equipe, mas deve ser comunicada a ele.
3. **Sem protótipo oficial:** as telas T-P09 a T-P15 são proposta do `designer`. O integrante pode pedir ajustes no gate.
4. **`.cml` provisório:** reconciliar com o `.cml` do integrante usando a lista do plano (§3).

## 8. Próximo passo
O integrante responde às decisões **D1 a D6**. Com as respostas, a Etapa 3 segue o inventário da §7 do plano, e as Etapas 4 e 5 seguem os critérios da §8.

## 9. Gate do integrante — decisões registradas (02/12/2026)

| # | Resposta | Efeito |
| :---: | :--- | :--- |
| D1 | Espelhar a loja | Ponte `PedidoAdmPedidoObserver` + SPI `IPedidoLojaSincronizacao`. Condição da §5: registrar a ciência do Ricardo no relatório final |
| D2 | Ler da loja | Cliente, itens, frete e endereço pela SPI `IPedidoLojaConsulta`; nenhuma tabela copiada |
| D3 | Botão de simulação | `POST adm/pedido/{numero}/revogar-transacao` e tela T-P15; o método de domínio não exige administrador |
| D4 | Assinatura desenhada | `SignaturePad` gera PNG (data URL) gravado em `PAD_ASSINATURA` |
| D5 | Carteira única | Agregado `CarteiraVendedor` com código `TCGHUB` |
| D6 | Enviado só é reembolsado | `CancelamentoPedidoStrategy` aceita apenas `CRIADO` e `PAGO` |
