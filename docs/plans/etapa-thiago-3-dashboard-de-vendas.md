# Plano Técnico — Etapa T3: `F004 — Dashboard de vendas` (`adm`) — Thiago Medeiros

- **Etapa:** 1 (Planejar) — `architect` + `designer`
- **Data:** 04/12/2026
- **Especificação:** [tcghub/docs/adm/funcionalidades/F004.md](../../tcghub/docs/adm/funcionalidades/F004.md) (RN001–RN009)
- **Cenários:** [dashboard-de-vendas.feature](../../tcghub/dominio-adm/src/test/resources/features/dashboard-de-vendas.feature) (19 cenários, 20 execuções)
- **Banco:** [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) (bloco "THIAGO MEDEIROS — F004")
- **Telas de referência:** o PDF ([TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 7 e 8) traz só a tabela de RNs, **sem protótipos**. As telas T-P16 a T-P20 são desenhadas neste plano no estilo Stitch da T1 e da T2.
- **Padrão GoF:** `Strategy` (travado no [AGENTS.md](../../AGENTS.md))

> Nenhum código Java ou React é escrito nesta etapa. A §9 lista as **decisões que dependem do integrante** antes da Etapa 3.

---

## 1. Escopo

**Dentro da T3:**
- Receita líquida do período, por dia e por semana, comparada ao período anterior de mesma duração (RN001).
- Taxas de falha de pagamento e de reembolso (RN002).
- Ranking de produtos com crescimento, vendas por coleção e distribuição da receita por categoria (RN003).
- Gráfico de oscilação de preço por produto (RN004).
- Filtros combinados de período, coleção, tipo de evento e categoria (RN005).
- Ticket médio (RN006).
- Exportação de snapshot imutável com hash SHA-256 e comparação de dois snapshots do mesmo tipo (RN007, RN008).

**Fora da T3 (com justificativa):**

| Elemento | Motivo | Onde entra |
| :--- | :--- | :--- |
| Edição ou exclusão de eventos de negócio | Os eventos são fatos derivados das fontes (T1, T2 e loja); editar quebraria a rastreabilidade e o hash dos snapshots | Não entra |
| Exportação em CSV ou PDF | Nenhuma RN pede; o snapshot da RN007 é a exportação | Evolução futura |
| Alertas automáticos de queda de receita | Não consta nas RNs | Evolução futura |

## 2. Padrão Strategy na T3

```
dominio-adm / com.cesar.tgchub.tcghub.dominio.adm.dashboard
├── IGranularidadeTemporalStrategy               (interface da estratégia)
│     Granularidade tipo()                           ← DIA ou SEMANA
│     LocalDate grupo(LocalDate data)                ← a data ou a segunda-feira da semana
│     List<LocalDate> grupos(Periodo periodo)        ← todos os grupos do período, inclusive vazios
│     LocalDate grupoAnterior(LocalDate grupo, Periodo atual)
│                                                    ← grupo correspondente no período anterior de mesma duração
├── PorDiaGranularidadeStrategy
├── PorSemanaGranularidadeStrategy
└── DashboardVendasServico                       (contexto: Map<Granularidade, estratégia>)
      1. valida o filtro (RN005) e a autorização (RN009)
      2. sincroniza a projeção analítica (§5)
      3. lê os eventos do período e do período anterior (Periodo.anterior())
      4. estrategia.grupos(...) monta a série da receita líquida com o valor anterior de cada grupo (RN001)
      5. ranking com crescimento (RN003) e preço por grupo (RN004) reaproveitam a mesma estratégia
```

- A estratégia decide **só o que varia** com a granularidade: agrupar datas, listar os grupos e achar o correspondente anterior. As métricas totais (receita líquida, taxas, ticket médio) não dependem dela. Isso segue a justificativa do [AGENTS.md §5](../../AGENTS.md): "cada granularidade define o agrupamento e o cálculo do período anterior, reaproveitados por RN3 e RN4".
- **Teste de conformidade GoF (Etapa 4):** uma estratégia por granularidade, duplicata e ausência recusadas, `DashboardVendasServico` sem `switch` nem comparação com `Granularidade`, zero classes `*Observer` em `dominio-adm`.
- **Sem `Observer`:** a projeção analítica é alimentada por **contrato explícito**: o `SincronizacaoAnaliticaServico` lê as fontes por SPI, a partir da marca d'água de cada uma (§5). Nenhuma lista de assinantes, nenhum evento publicado.

## 3. Modelo de domínio (DDD tático)

| Agregado (raiz) | Identificador | Objetos de valor | Comportamentos (modelo rico) | RNs |
| :--- | :--- | :--- | :--- | :--- |
| `EventoNegocio` | `OrigemEvento` (ex.: `EPA:15:PRD-OP01-001-NM`) | `TipoEventoNegocio`, `ProdutoAnalitico` (SKU, nome, coleção, categoria) | `efeitoNaReceita()` (+ venda, − reembolso e estorno, 0 nos demais), `efeitoNasUnidades()`, `atende(FiltroDashboard)` | RN001–RN006 |
| `SnapshotDashboard` | `CodigoSnapshot` (`SNAP-001`) | `TipoDashboard`, `FiltroDashboard`, `Metrica` (nome, valor), `TabelaDestino` (`analitico.<nome>`), `HashIntegridade` (SHA-256), `versaoEsquema` | `exportar(...)` calcula o hash; `alterarMetricas(...)` sempre rejeita ("o snapshot … é imutável"); `compararCom(outro)` → `ComparacaoSnapshots` | RN007, RN008 |

**Objetos de valor de consulta:** `Periodo` (valida início ≤ fim; `anterior()`; `dias()`), `FiltroDashboard` (período + opcionais), `Granularidade` (`DIA`, `SEMANA`), `PainelVendas` (resumo), `PontoReceita` (grupo, receita, receita anterior), `Taxa` (ocorrências, total, percentual), `ItemRanking` (posição, produto, unidades, unidades anteriores, crescimento), `VendaPorColecao`, `FatiaCategoria`, `PontoPreco`, `VariacaoMetrica`, `ComparacaoSnapshots`.

**Serviços de domínio:**

| Serviço | Responsabilidade | Autorização |
| :--- | :--- | :--- |
| `DashboardVendasServico` | Painel (RN001–RN003, RN005, RN006) e histórico de preço (RN004); contexto do Strategy | `ADMINISTRADOR` |
| `SnapshotDashboardServico` | Exportar (RN007), rejeitar alteração (RN007), listar e comparar (RN008) | `ADMINISTRADOR` |
| `SincronizacaoAnaliticaServico` | Converte as fontes em eventos de negócio, de forma idempotente (§5) | Sistema |

**SPIs em `dominio-adm`** (implementadas em `infraestrutura`):
- `IEventoNegocioRepositorio`: incluir em lote ignorando origens já gravadas; listar por período.
- `IMarcaSincronizacaoRepositorio`: última posição lida de cada fonte.
- `IFonteEventoNegocio`: lê, a partir de uma posição, os eventos do pedido (T2) com os itens da loja, as tentativas recusadas da loja e as alterações de preço (T1).
- `ISnapshotDashboardRepositorio`: incluir, buscar por código, existe por hash, listar e próximo código. **Sem `alterar` nem `excluir`.**

**Reaproveitamento no mesmo módulo:** `IProdutoRepositorio` (T1) dá categoria e coleção de cada SKU e os indicadores do dashboard `CATALOGO_ESTOQUE`; `IPedidoAdmRepositorio` (T2) dá o total de pedidos criados no período (RN002).

**Diferenças em relação ao `.cml` provisório** (aplicar quando chegar o `.cml` do integrante):
1. `ProjecaoPedido`, `ProjecaoProduto` e `ProjecaoColecao` deixam de existir: o `PedidoAdm` (T2) e o `Produto` (T1) já estão no `adm`.
2. `ProjecaoServico` (empurrado por T1 e T2) vira `SincronizacaoAnaliticaServico` (puxado das fontes por SPI), sem alterar os serviços da T1 e da T2 (decisão D1).
3. Os métodos de agregação do `EventoNegocioRepository` (`receitaPorData`, `rankingProdutos`…) viram cálculo no `DashboardVendasServico`, para a granularidade ficar na estratégia.
4. Entra o agregado `SnapshotDashboard`, que o `.cml` não tinha.
5. `EventoNegocio` não tem `alterar` nem `excluir`.

**Grafo acíclico:** todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`.

## 4. Contrato REST (BFF `ui-backend`)

Prefixo `Backend.PREFIXO + "adm/dashboard/…"`. Toda rota exige `ADMINISTRADOR` (RN009) e responde 403 sem a autorização. Valores monetários e percentuais são strings decimais (`"1200.00"`, `"20.00"`); variações não calculáveis vêm como `null`.

| Método e rota | Uso (tela) | RN |
| :--- | :--- | :--- |
| `GET adm/dashboard/painel?inicio&fim&colecao&tipoEvento&categoria&granularidade` → `{periodo, periodoAnterior, receitaLiquida, receitaLiquidaAnterior, variacao, ticketMedio, taxaFalha, taxaReembolso, pedidos, pedidosPagos, serie[], ranking[], colecoes[], categorias[]}` | Painel (T-P16) | RN001–RN003, RN005, RN006 |
| `GET adm/dashboard/preco/{sku}?inicio&fim&granularidade` → `{produto, pontos[]}` | Histórico de preço (T-P17) | RN004 |
| `GET adm/dashboard/opcoes` → `{colecoes[], categorias[], tiposEvento[], produtos[]}` | Combos dos filtros | RN005 |
| `POST adm/dashboard/snapshot/exportar` `{tipo, inicio, fim, colecao, tipoEvento, categoria, granularidade, tabelaDestino}` | Exportar (T-P18). As métricas são recalculadas no servidor a partir dos filtros: o cliente não envia valores | RN007 |
| `GET adm/dashboard/snapshot/pesquisa?tipo` | Lista de snapshots (T-P19) | RN007 |
| `GET adm/dashboard/snapshot/{codigo}` | Detalhe com métricas e hash | RN007 |
| `GET adm/dashboard/snapshot/comparacao?codigos=SNAP-001&codigos=SNAP-002` | Comparação (T-P20); 422 se não forem exatamente dois ou se os tipos diferirem | RN008 |

`GET /backend/autenticacao` ganha as flags `dashboardAdm.{buscar, exportar}`. Não há rota de alteração de snapshot: a imutabilidade é do agregado e do repositório.

## 5. Projeção analítica e integração

```
 T2  EPA_EVENTO_PEDIDO_ADM ─┐  PedidoPago → VENDA · PedidoReembolsado/PedidoCancelado(pago) → REEMBOLSO
     + IPE_ITEM_PEDIDO (loja)│  TransacaoRevogada → TRANSACAO_REVOGADA        (um evento por item)
 loja TPA_TENTATIVA (RECUSADA)┼─▶ IFonteEventoNegocio ─▶ SincronizacaoAnaliticaServico ─▶ EVN_EVENTO_NEGOCIO
 T1  HPR_HISTORICO_PRECO ───┘  PRECO_ALTERADO                                   (SAN_ = marca d'água)
```

1. **Quando sincroniza:** na partida da aplicação e no início de cada consulta do painel ou exportação. Cada fonte é lida a partir do último ID convertido (`SAN_ULTIMO_ID`); o índice único em `EVN_ORIGEM` garante que nada seja gravado duas vezes, mesmo com consultas simultâneas.
2. **Valor do item (decisão D2):** subtotal do item (quantidade × preço unitário) menos a parte proporcional do desconto do pedido; o frete fica fora da receita.
3. **Coleção e categoria:** vêm do `Produto` do catálogo (T1) pelo SKU, no momento da sincronização, e ficam congeladas no evento.
4. **Cancelamento de pedido pago:** devolve dinheiro ao comprador, então entra como `REEMBOLSO`. Cancelamento de pedido não pago não gera evento.
5. **Leitura da loja (Ricardo):** só leitura de `TPA_` e `IPE_`, por consulta JPQL no adaptador, como a `PedidoLojaConsultaInfra` da T2. Nenhum arquivo do Ricardo é alterado.

## 6. Frontend (`frontend/src/features/adm/dashboard/`)

| Id | Tela | Rota / componente | Dados |
| :--- | :--- | :--- | :--- |
| **T-P16** | Dashboard de Vendas (filtros, indicadores, série, ranking, coleções, categorias) | `/adm/dashboard` · `pages/AdminDashboardPage.tsx`, `components/DashboardFilterBar.tsx`, `KpiCard.tsx`, `RevenueChart.tsx`, `ProductRankingTable.tsx`, `CollectionSalesChart.tsx`, `CategoryShareChart.tsx` | `painel`, `opcoes` |
| **T-P17** | Histórico de Preço | Cartão na mesma página · `components/PriceHistoryChart.tsx` | `preco/{sku}` |
| **T-P18** | Exportar Snapshot (modal) | `components/ExportSnapshotModal.tsx` | `snapshot/exportar` |
| **T-P19** | Snapshots Exportados | `/adm/dashboard/snapshots` · `pages/AdminSnapshotsPage.tsx` | `snapshot/pesquisa`, `snapshot/{codigo}` |
| **T-P20** | Comparação de Snapshots | Painel na página T-P19 · `components/SnapshotComparison.tsx` | `snapshot/comparacao` |

- **Gráficos:** SVG próprio em React, sem biblioteca nova (a stack do [AGENTS.md §2](../../AGENTS.md) fica intacta). Paleta e formas seguem a skill `dataviz` e os tokens do Stitch.
- Estado de UI em `stores/dashboardUiStore.ts` (Zustand): filtros, granularidade, produto do gráfico de preço, modal e snapshots selecionados (no máximo 2). Dados via TanStack Query.
- **Layout:** igual à T1 e à T2; a barra `AdminNavbar` ganha o link "Dashboard".

## 7. Inventário da Etapa 3 por módulo

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacotes `dashboard` (+ `spi`) e `dashboard.snapshot` (+ `spi`) com `@NullMarked`; 2 estratégias; 3 serviços; `DashboardDeVendasStepDefinitions` real, com SPIs em memória; `ConformidadeStrategyDashboardTest`; tag `@esqueleto` removida |
| `infraestrutura` | `EventoNegocioJpa`, `MarcaSincronizacaoJpa`, `SnapshotDashboardJpa`, `SnapshotMetricaJpa` e repositórios; `FonteEventoNegocioInfra` (leitura de `EPA_`, `IPE_`, `TPA_`, `HPR_`); `@DataJpaTest` |
| `ui-backend` | `DashboardAdmControlador`, `SnapshotDashboardControlador`, `DashboardAdmConfiguracao` (estratégias, serviços, sincronização na partida, semente de demonstração conforme D6), flags em `AutenticacaoRecurso`, `@SpringBootTest` |
| `frontend` | `features/adm/dashboard/**`, `stores/dashboardUiStore.ts`, rotas `/adm/dashboard` e `/adm/dashboard/snapshots`, link "Dashboard" no `AdminNavbar`, testes Vitest |

## 8. Testes e critérios de aceite (Etapa 4)

1. `dashboard-de-vendas.feature`: **20/20 execuções aprovadas** e tag `@esqueleto` removida.
2. Regressão: catálogo (T1), pedidos (T2), aberturas, `comunidade` e `loja` sem falhas novas; as falhas já conhecidas são documentadas, não corrigidas.
3. `@DataJpaTest`: idempotência por origem, marca d'água, snapshot sem alteração e hash único.
4. `@SpringBootTest`: 403 sem administrador, 422 nas regras, painel depois de uma compra e um reembolso reais.
5. `pnpm test` e `pnpm build` verdes; testes das páginas do dashboard e dos snapshots.
6. Teste de conformidade GoF (§2).
7. Ponta a ponta no Docker:
   1. Comprar como `ricardo` e conferir a venda no painel, por dia e por semana.
   2. Reembolsar no `adm` e conferir a receita líquida e a taxa de reembolso.
   3. Recusar um pagamento na loja e conferir a taxa de falha.
   4. Alterar um preço no catálogo e conferir o gráfico de preço.
   5. Exportar dois snapshots e compará-los; tentar exportar de novo sem mudança (rejeitado pelo hash).

## 9. Decisões para o integrante (gate antes da Etapa 3)

| # | Decisão | Recomendação |
| :---: | :--- | :--- |
| **D1** | Origem dos eventos de negócio: **(A)** projeção gravada em `EVN_`, puxada das fontes (T1, T2 e loja) por SPI com marca d'água; **(B)** calcular tudo na hora, juntando as tabelas das fontes; **(C)** os serviços da T1 e da T2 empurram cada evento para a projeção | **A**: é o `EventoNegocio` que o PDF e o `.cml` pedem, guarda coleção e categoria do momento da venda, cobre o histórico já existente e não exige mexer na T1, na T2 nem no código do Ricardo. B espalha joins por quatro esquemas; C não capta as falhas de pagamento da loja. |
| **D2** | O que entra na receita: **(A)** só os produtos (subtotal do item com o desconto rateado), sem frete; **(B)** o total do pedido, com frete | **A**: o frete é repassado à transportadora. Com B, a distribuição por categoria e as vendas por coleção não somariam a receita do período. |
| **D3** | Ticket médio: **(A)** receita líquida ÷ pedidos pagos; **(B)** vendas brutas ÷ pedidos pagos | **A**: é o que os cenários usam (a mesma receita de 1200,00 da RN1 dividida por 8 pedidos pagos) e mantém o ticket coerente com o painel. |
| **D4** | Banco analítico do snapshot: **(A)** tabelas `SNP_` e `SNM_` no mesmo PostgreSQL, com a tabela de destino gravada como metadado validado (`analitico.<nome>`); **(B)** criar um esquema `analitico` de verdade e gravar uma tabela física por destino | **A**: atende a RN7 (métricas, destino, total de registros, hash e versão) sem DDL dinâmico, que o JPA não gerencia. B pode vir depois sem mudar o domínio. |
| **D5** | Tipos de dashboard: **(A)** `VENDAS_RECEITA` e `CATALOGO_ESTOQUE` (indicadores do catálogo da T1); **(B)** só `VENDAS_RECEITA` | **A**: o cenário da RN8 compara tipos diferentes, e os indicadores do catálogo já existem na T1. Com B, o tipo `CATALOGO_ESTOQUE` existiria só no teste. |
| **D6** | Dados para demonstrar o painel: **(A)** nenhum, só compras reais; **(B)** semente de demonstração só na projeção analítica (8 semanas de eventos com origem `DEMO:`), ligada por propriedade e nunca na loja; **(C)** semente de pedidos de verdade na loja | **B**: o painel fica apresentável sem criar pedidos falsos para o Ricardo e sem afetar os testes da loja. A origem `DEMO:` deixa claro o que é demonstração, e a propriedade permite desligar. |

## 10. Riscos

| Risco | Mitigação |
| :--- | :--- |
| Sincronização concorrente gravar o mesmo evento duas vezes | Índice único em `EVN_ORIGEM`; inclusão em lote ignora duplicatas |
| Produto excluído do catálogo depois da venda | Coleção e categoria ficam congeladas no evento; sem produto, o evento guarda só o nome do item da loja |
| Volume de eventos crescer | Índices por data, SKU e coleção; o painel lê só o período e o anterior |
| Fuso horário nos agrupamentos | `EVN_DATA` gravada na data local `America/Sao_Paulo`; o `Clock` do domínio é injetado para os testes |
| Hash diferente para o mesmo painel por ordem das métricas | Serialização canônica (métricas ordenadas por nome, valores com 2 casas) |
| `.cml` definitivo do integrante divergir | A §3 lista as 5 diferenças |

## 11. Commits previstos (Conventional Commits, em inglês)

1. `docs: add T3 sales dashboard planning artifacts`
2. `feat(dominio-adm): add business event projection, dashboard and snapshot aggregates with time granularity strategy`
3. `feat(infraestrutura): add dashboard JPA persistence and analytic source adapter`
4. `feat(ui-backend): add dashboard and snapshot REST controllers, sync and admin flags`
5. `feat(frontend): add admin sales dashboard and snapshot pages`
6. `docs(reports): add T3 final audit report and AI interaction log`
