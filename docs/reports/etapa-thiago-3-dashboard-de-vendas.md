# Relatório de Auditoria — Etapas 3 a 5: Implementação e Validação de `T3 — Dashboard de vendas` (`adm / F004`)

- **Data:** 04/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** implementação da T3 de Thiago Medeiros, conforme o [plano](../plans/etapa-thiago-3-dashboard-de-vendas.md) aprovado em [etapa-thiago-3-planejamento.md](etapa-thiago-3-planejamento.md)
- **Decisões do integrante (gate):**
  - D1: projeção analítica puxada (sincronização antes de cada consulta).
  - D2: receita só de produtos, com o desconto rateado e sem o frete.
  - D3: ticket médio = receita líquida ÷ pedidos pagos.
  - D4: tabelas `SNP_`/`SNM_` no mesmo PostgreSQL, com o destino lógico `analitico.*`.
  - D5: dois tipos de dashboard, `VENDAS_RECEITA` e `CATALOGO_ESTOQUE`.
  - D6: semente de demonstração só na projeção analítica (origem `DEMO:`), ligada por propriedade.
- **Parecer:** ✅ **APROVADO COM RESSALVAS.** Nenhuma ressalva bloqueia a T3:
  - uma pede ciência de outra equipe: o recurso compartilhado de autenticação (§5);
  - as demais são falhas de outras equipes que já existiam antes da T3 (§3.2).

## 1. Resumo

O Dashboard de vendas funciona de ponta a ponta:

- **Projeção:** os eventos de negócio (`EVN_`) vêm dos pedidos da T2, das tentativas recusadas da loja e do histórico de preço da T1. São lidos por SPI a partir de uma marca d'água por fonte (`SAN_`), sem Observer.
- **Painel:** receita líquida por dia ou semana contra o período anterior, ticket médio, taxas de falha e reembolso, ranking com crescimento, receita por coleção, distribuição por categoria (100%) e histórico de preço.
- **Snapshots:** imutáveis, com hash SHA-256 conferido ao ler, exportados uma única vez por hash e comparáveis só entre dois do mesmo tipo.
- **Frontend:** telas T-P16 a T-P20 com gráficos SVG próprios, sem biblioteca nova.

## 2. Inventário

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacote `dashboard`: `EventoNegocio`, `Periodo`, `FiltroDashboard`, `PainelVendas`, `DashboardVendasServico`, `SincronizacaoAnaliticaServico`, `IGranularidadeTemporalStrategy` com `PorDia`/`PorSemana`, e SPIs. Pacote `dashboard.snapshot`: agregado `SnapshotDashboard`, `SnapshotDashboardServico`, VOs `CodigoSnapshot`, `TabelaDestino`, `Metrica`, `ComparacaoSnapshots`, e SPI. Todos `@NullMarked`. |
| `dominio-adm` (testes) | `DashboardDeVendasStepDefinitions` real, com SPIs em memória; `@esqueleto` removido da `.feature`; `ConformidadeStrategyDashboardTest` (5); `SincronizacaoAnaliticaServicoTest` (3) |
| `infraestrutura` | `EventoNegocioJpa`, `MarcaSincronizacaoJpa`, `SnapshotDashboardJpa`, `SnapshotMetricaJpa` (todas as colunas `updatable = false`) e seus repositórios; `FonteEventoNegocioInfra`; `DashboardInfraConfiguracao`; `DashboardRepositorioTest` (4) |
| `ui-backend` | `DashboardAdmControlador` (9 rotas em `/backend/adm/dashboard`), `DashboardAdmConfiguracao` (sincronização na partida), `DemonstracaoDashboard` (D6); flag `dashboardAdm` em `AutenticacaoRecurso`; `DashboardAdmControladorTest` (5) |
| `frontend` | `features/adm/dashboard/**` (tipos, API, consultas, 11 componentes, 2 páginas), `stores/dashboardUiStore.ts`, rotas `/adm/dashboard` e `/adm/dashboard/snapshots`, link "Dashboard" no `AdminNavbar`, `AdminDashboardPage.test.tsx` (6) |
| Documentação | F004 (`PEDIDO_CRIADO` e sincronização puxada), `projeto.dbml` (`EVN_ORIGEM` 120, `EVN_COLECAO` 50, sem `EVN_OCORRIDO_EM`, fontes de `SAN_`), `projeto.cml` (enums alinhados), [AGENTS.md](../../AGENTS.md) §4 (status "Implementado") |

## 3. Testes verificados

### 3.1 Testes da T3

| Suíte | Resultado |
| :--- | :--- |
| Cucumber `dashboard-de-vendas.feature` | 20/20 execuções passando, sem `PendingException` |
| `ConformidadeStrategyDashboardTest` + `SincronizacaoAnaliticaServicoTest` | 8/8 |
| `DashboardRepositorioTest` (`@DataJpaTest`, H2) | 4/4 |
| `DashboardAdmControladorTest` (`@SpringBootTest`) | 5/5: flags, 403, 422 de período, compra paga + reembolso (+270,00 e volta), exportação / 409 / 422 / comparação |
| Vitest `AdminDashboardPage.test.tsx` | 6/6 |

### 3.2 Regressão completa

`mvn test` em todos os módulos, com `-Dmaven.test.failure.ignore=true`:

| Módulo | Testes | Falhas / erros | Situação |
| :--- | :---: | :---: | :--- |
| `dominio-adm` | 147 | 0 | 17 ignorados: Avise-me, `@esqueleto` |
| `dominio-comunidade` | 82 | 0 | ✅ |
| `dominio-loja` | 47 | 11 erros | Já existia: Wishlist de Ricardo em `PendingException` |
| `aplicacao` | 9 | 0 | ✅ |
| `infraestrutura` | 73 | 1 | Já existia: `PedidoRepositorioTest.garanteRestricoesUnicas…` (PED-1001) |
| `ui-backend` | 48 | 1 | Já existia: `LojaControladoresTest.checkoutPix…F003` (precisão de `Instant`) |

Frontend: **34 arquivos, 107 testes passando**; `npm run build` sem erros.

### 3.3 Ponta a ponta no Docker (PostgreSQL)

Ambiente: `docker compose build backend` e `up -d backend`, com o Vite em `127.0.0.1:5173` e o Edge sem interface, conduzido por Playwright.

1. **Partida:** 26 eventos sincronizados das fontes reais e 883 eventos de demonstração gravados.
2. **Acesso:** `ricardo` recebe 403 em `/painel`. O administrador `a` vê o painel dos últimos 30 dias:
   - receita líquida R$ 48.893,70, +67,11% sobre o período anterior;
   - ticket médio R$ 254,65;
   - taxa de falha 8,56% (19 de 222);
   - taxa de reembolso 6,31%.
3. **Interação:** a cruz de leitura funciona, o alternador Dia/Semana troca a série, o ranking mostra crescimento negativo em vermelho com seta, e a distribuição por categoria soma 100,00%.
4. **Exportação:**
   - O SNAP-001 foi exportado para `analitico.vendas_receita`.
   - Exportar de novo com os mesmos filtros mostra, no modal, "já existe um snapshot com o mesmo hash de integridade" (409).
   - O SNAP-002, filtrado pela coleção OP-01, foi exportado para `analitico.vendas_op01`.
5. **Comparação SNAP-001 → SNAP-002:** variações por métrica, com "—" quando o primeiro valor é zero. O detalhe é somente leitura e mostra o hash completo e os filtros.

## 4. Conformidade

| Regra | Onde é garantida | Evidência |
| :--- | :--- | :--- |
| RN001 Receita líquida, dia/semana, período anterior | `DashboardVendasServico`, estratégias, `Percentual.variacao` | Cucumber, teste do controlador e E2E |
| RN002 Taxas de falha e reembolso | `consultar()`: base `PEDIDO_CRIADO` | Cucumber e E2E (19/222) |
| RN003 Ranking, coleções, categorias = 100% | `ranking`, `colecoes`, `categorias` (o resto do arredondamento vai para a maior fatia) | Cucumber e Vitest |
| RN004 Histórico de preço | `historicoPreco` e `historicoPrecoAgrupado` | Cucumber e E2E |
| RN005/RN006 Filtros e período inválido | `FiltroDashboard`, `Periodo` (422); a tela não consulta | Cucumber, teste do controlador e Vitest |
| RN007 Snapshot imutável, hash único, destino `analitico.*` | `SnapshotDashboard`, `TabelaDestino`, `updatable = false` | Cucumber, `@DataJpaTest`, teste do controlador e E2E |
| RN008 Comparação de exatamente 2 do mesmo tipo | `compararCom` e `comparar` | Cucumber, teste do controlador, Vitest e E2E |
| RN009 Só ADMINISTRADOR | `validarAdministrador` (403); flag `dashboardAdm` | Teste do controlador e Vitest |
| Clean Architecture | `dominio-adm` sem Spring, JPA ou loja: as fontes entram por `IFonteEventoNegocio` | Compilação do módulo isolado |

## 5. Trava GoF e as pontes com outras equipes

- **Strategy (Thiago):** `IGranularidadeTemporalStrategy`, com `PorDiaGranularidadeStrategy` e `PorSemanaGranularidadeStrategy`. O serviço escolhe a estratégia num `EnumMap`, sem `switch`. `ConformidadeStrategyDashboardTest` verifica a duplicada, a ausente e o fato de cada granularidade definir o agrupamento e o período anterior.
- **Sem Observer:** a projeção é puxada por contrato explícito (`SincronizacaoAnaliticaServico.sincronizar()`, chamado pelo BFF). Nenhuma lista de assinantes foi criada.
- **Leitura de dados da loja:** `FonteEventoNegocioInfra` lê `TentativaPagamentoJpa` (recusadas) e usa a SPI `IPedidoLojaConsulta` da T2 para os itens e o desconto. É só leitura, sem alterar tabelas nem classes de Ricardo.
- ⚠️ **Contrato compartilhado:** `AutenticacaoRecurso` e `AutenticacaoControlador` ganharam o campo `dashboardAdm` (`buscar`, `exportar`). É um campo novo e opcional no JSON de `/backend/autenticacao`, que não muda os campos existentes, mas o arquivo é comum às três equipes. **Ação:** dar ciência ao `Supervisor` das equipes de Lucas e Ricardo.

## 6. Desvios em relação ao plano

| Desvio | Motivo |
| :--- | :--- |
| Novo tipo de evento `PEDIDO_CRIADO` (fonte `PAD`) | RN002 divide pelo total de pedidos criados, e nenhum dos cinco tipos planejados contava pedidos não pagos. F004, DBML e CML foram atualizados. |
| A sincronização é chamada no controlador, não dentro de `DashboardVendasServico` | Mantém o serviço de consulta puro e testável com SPIs em memória. A autorização é verificada antes de sincronizar. |
| Rota nova `GET snapshot/previa` | O modal T-P18 mostra a prévia das métricas antes de exportar. |
| `GET preco/{sku}` devolve `pontos` e `agrupados` | A tela usa os pontos de alteração (degrau). O agrupado por granularidade fica disponível para RN004. |
| `EVN_OCORRIDO_EM` removida; `EVN_ORIGEM` passou para 120 e `EVN_COLECAO` para 50 | Os agrupamentos só usam a data local, e as origens com índice de item (`EPA:id:idx:sku`) passam de 80. |
| Flags do dashboard lidas por `useAutorizacoesDashboard()`, não por `autorizacoesDe` | O agregado não tem incluir/alterar/excluir. Assim o tipo compartilhado `IAgregadoAutorizacoes` do frontend não precisou mudar. |

## 7. Pendências e recomendações

1. Dar ciência às outras equipes do campo `dashboardAdm` (§5).
2. Falhas que já existiam e não são da T3: a Wishlist de Ricardo (11), `PedidoRepositorioTest` e `LojaControladoresTest`.
3. A semente de demonstração (D6) está ligada só no perfil `docker` (`TCGHUB_DASHBOARD_DEMO`, padrão `true`). Para uma base limpa, use `TCGHUB_DASHBOARD_DEMO=false`.
4. Próxima funcionalidade: T4 — Avise-me (`avise-me.feature`, ainda `@esqueleto`).
