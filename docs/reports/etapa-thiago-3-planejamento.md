# Relatório de Auditoria — Etapa T3, Validação do Planejamento — `F004 — Dashboard de vendas` (`adm`)

- **Data:** 04/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** artefatos da Etapa 1 (`architect` + `designer`) da T3 de Thiago Medeiros
- **Parecer:** ✅ **APROVADO COM CONDIÇÕES**. A Etapa 3 só começa depois que o integrante responder às decisões D1 a D6 do [plano](../plans/etapa-thiago-3-dashboard-de-vendas.md#9-decisões-para-o-integrante-gate-antes-da-etapa-3) (gate obrigatório de [docs/team-thiago.md](../team-thiago.md)).

## 1. Gate de confirmação
✅ O integrante pediu explicitamente: "bora pra feature 3". Nenhum código Java ou React foi produzido (0 arquivos alterados em `src/main` e em `frontend/src`).

## 2. Artefatos auditados

| Artefato | Local | Resultado |
| :--- | :--- | :--- |
| Especificação funcional | [tcghub/docs/adm/funcionalidades/F004.md](../../tcghub/docs/adm/funcionalidades/F004.md) | ✅ RN001–RN009 numeradas e ligadas às RNs do PDF; tabela de tipos de evento com origem e granularidade; tabela do Strategy; tipos de dashboard e métricas exportáveis. Sem contradição com `F002` (o `PRECO_ALTERADO` vem do histórico de preço da T1) nem com `F003` (venda, reembolso e estorno vêm dos eventos da T2) |
| Modelo relacional | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) | ✅ 4 tabelas novas, nomes maiúsculos, prefixos de 3 letras, IDs autoincrementados, coluna de índice na lista de métricas, índices únicos de idempotência (`EVN_ORIGEM`) e de integridade (`SNP_HASH`) |
| Plano técnico | [docs/plans/etapa-thiago-3-dashboard-de-vendas.md](../plans/etapa-thiago-3-dashboard-de-vendas.md) | ✅ Escopo, Strategy, modelo tático, contrato REST, projeção analítica, frontend, inventário, testes, decisões, riscos e commits |
| User Story Map | [docs/user-story-map/README.md §3.10](../user-story-map/README.md) | ✅ US-86 a US-94, sem colidir com US-1 a US-85 |
| Protótipos | [docs/prototipos/README.md §6.11](../prototipos/README.md) | ✅ T-P16 a T-P20. O PDF não tem telas desta funcionalidade; as telas foram desenhadas no padrão visual da T1 e da T2, e isso está declarado na seção |
| Linguagem onipresente | [docs/linguagem-onipresente/README.md](../linguagem-onipresente/README.md) | ⏳ Reservada para o integrante ([AGENTS.md §8](../../AGENTS.md)) |
| Modelo Context Mapper | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | ⏳ Provisório e inalterado; as 5 diferenças estão listadas no plano, §3 |

## 3. Verificações objetivas

| Verificação | Comando / método | Resultado |
| :--- | :--- | :--- |
| Sintaxe do `.cml` do `adm` | `mvn exec:java -f .agents/skills/validar-modelo/scripts/pom.xml -Dexec.args="validate --input docs/adm/projeto.cml"` | ✅ "The CML file 'docs/adm/projeto.cml' has been validated without errors." |
| Colisão de prefixos | Prefixos do `.dbml` contra os nomes de coluna das entidades JPA de todo o `tcghub` | ✅ 0 colisões. Novos: `EVN_`, `SAN_`, `SNP_`, `SNM_` (nenhum usado nas 61 famílias de colunas existentes; `EVP_`, `EVC_` e `EPA_` foram evitados) |
| Convenção de chave estrangeira | Nome da FK = nome da PK referenciada | ✅ 1/1 FK conforme (`SNP_ID` em `SNM_SNAPSHOT_METRICA`) |
| Código de negócio | `git status` | ✅ Só documentação alterada (`F004.md`, `projeto.dbml`, plano, User Story Map e protótipos) |
| Cenários rastreados | `dashboard-de-vendas.feature` contra o plano e o User Story Map | ✅ 19/19 cenários (20 execuções) associados a uma história e a uma RN |

## 4. Rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas

| RN | Cenários | Histórias | Protótipos | Tabelas |
| :--- | :---: | :--- | :--- | :--- |
| RN001 Receita líquida | 2 (3 execuções) | US-87, US-94 | T-P16 | `EVN_` (índice `EVN_DATA, EVN_TIPO`) + SPI `IFonteEventoNegocio` (`EPA_`, `IPE_`) |
| RN002 Falha e reembolso | 2 | US-88 | T-P16 | `EVN_` (`FALHA_PAGAMENTO` de `TPA_`) + `PAD_` (pedidos do período) |
| RN003 Ranking | 2 | US-89, US-90 | T-P16 | `EVN_` (índices por SKU e por coleção e categoria) |
| RN004 Histórico de preço | 1 | US-91 | T-P17 | `EVN_` (`PRECO_ALTERADO` de `HPR_`) |
| RN005 Filtros combinados | 3 | US-86 | T-P16 | Objetos de valor `Periodo` e `FiltroDashboard` |
| RN006 Ticket médio | 2 | US-88 | T-P16 | `EVN_` |
| RN007 Snapshot | 3 | US-92 | T-P18, T-P19 | `SNP_`, `SNM_` (sem rota nem método de alteração) |
| RN008 Comparação | 3 | US-93 | T-P20 | `SNP_`, `SNM_` |
| RN009 Autorização | 1 | US-86 a US-93 | Todas | Flags `dashboardAdm` em `GET /backend/autenticacao` |

**Total:** 19/19 cenários, 9/9 RNs, 9 histórias, 5 protótipos.

## 5. Trava GoF

| Item | Resultado |
| :--- | :--- |
| Padrão do integrante | ✅ `Strategy`: `IGranularidadeTemporalStrategy` com `PorDia` e `PorSemana`, escolhidas por mapa em `DashboardVendasServico` (sem `switch`). A estratégia define o agrupamento e o grupo correspondente no período anterior, reaproveitados por RN001, RN003 e RN004, exatamente como a justificativa do [AGENTS.md §5](../../AGENTS.md) |
| `Observer` em código de Thiago | ✅ Nenhum. A projeção é **puxada** por `SincronizacaoAnaliticaServico` através da SPI `IFonteEventoNegocio`, com marca d'água por fonte. Nenhuma lista de assinantes e nenhuma nova ponte que implemente interface do Ricardo |
| `Proxy` ou `Template Method` próprios | ✅ Nenhum previsto. Os repositórios seguem os abstratos D5 da camada transversal |

## 6. Arquitetura e grafo acíclico
✅ Todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`. Os dados da loja (`IPE_`, `TPA_`) são lidos por uma SPI implementada em `infraestrutura`, como a `PedidoLojaConsultaInfra` da T2; o catálogo (T1) e os pedidos administrativos (T2) são lidos pelas SPIs que já estão no `adm`. Nenhum arquivo de Lucas ou de Ricardo é alterado.

## 7. Apontamentos (não impeditivos)

1. **Consistência eventual:** a projeção é sincronizada na partida e antes de cada consulta, então uma venda aparece na próxima abertura do painel. O teste ponta a ponta da §8 do plano deve confirmar isso.
2. **Exportação recalculada no servidor:** o cliente não envia valores de métricas, o que impede um snapshot com números forjados. O hash de dois painéis iguais coincide, e a RN007 rejeita o segundo: o comportamento é esperado e deve aparecer na faixa de erro da T-P18.
3. **Sem protótipo oficial:** as telas T-P16 a T-P20 são proposta do `designer`. O integrante pode pedir ajustes no gate.
4. **`.cml` provisório:** reconciliar com o `.cml` do integrante usando a lista do plano (§3).
5. **Gráficos sem biblioteca:** a decisão mantém a stack do [AGENTS.md §2](../../AGENTS.md). A Etapa 3 deve ler a skill `dataviz` antes de escrever o primeiro gráfico.

## 8. Próximo passo
O integrante responde às decisões **D1 a D6**. Com as respostas, a Etapa 3 segue o inventário da §7 do plano, e as Etapas 4 e 5 seguem os critérios da §8.

## 9. Gate do integrante — decisões registradas (04/12/2026)

| # | Resposta | Efeito |
| :---: | :--- | :--- |
| D1 | Projeção puxada | `SincronizacaoAnaliticaServico` + SPI `IFonteEventoNegocio` (leitura de `EPA_`, `IPE_`, `TPA_` e `HPR_`), marca d'água em `SAN_` e origem única em `EVN_` |
| D2 | Só produtos, sem frete | Valor do evento = subtotal do item menos o desconto rateado |
| D3 | Receita líquida ÷ pedidos pagos | Ticket médio coerente com a receita do painel |
| D4 | Tabelas próprias no PostgreSQL | `SNP_` e `SNM_`; destino `analitico.<nome>` validado e gravado como metadado |
| D5 | Vendas e catálogo | `TipoDashboard` com `VENDAS_RECEITA` e `CATALOGO_ESTOQUE` (indicadores da T1) |
| D6 | Semente só analítica | Eventos com origem `DEMO:` em `EVN_`, ligados por propriedade; nada é criado na loja |
