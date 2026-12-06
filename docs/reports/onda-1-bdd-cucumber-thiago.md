# Relatório de Auditoria — Onda 1 (BDD e Cucumber) — Thiago Medeiros (`adm`)

- **Data:** 02/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Escopo:** governança de agentes (`AGENTS.md` e skills), trava de padrões GoF, cenários BDD e automação Cucumber das 4 funcionalidades de Thiago Medeiros: Gestão do catálogo, Gestão de pedidos, Dashboard de vendas e Avise-me.
- **Fonte das RNs:** [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf) (versão atualizada: RN6 do catálogo **nova**, RN1 do dashboard **alterada**).
- **Parecer:** ✅ **APROVADO**, com as observações da §7.

> Nota de nomenclatura: o relatório geral da Onda 1 de Lucas Menezes e Ricardo Freitas já existe em [onda-1-bdd-cucumber.md](onda-1-bdd-cucumber.md) e foi preservado. Este relatório cobre a Onda 1 de Thiago Medeiros.

---

## 1. Resumo

| Item auditado | Resultado |
| :--- | :--- |
| `AGENTS.md` na raiz, para agentes de todas as equipes | ✅ Criado: [AGENTS.md](../../AGENTS.md) |
| Skills dos 6 papéis em `.agents/skills/` (+ `repo-guardian`) | ✅ Existentes e atualizadas para a equipe ativa e a trava `Strategy` |
| Trava GoF: mínimo de 4 padrões, sem repetição | ✅ 4 padrões distintos, 0 repetições |
| `Observer` exclusivo de Ricardo Freitas | ✅ 0 ocorrências de `Observer` em `tcghub/dominio-adm/src` |
| Cobertura das RNs de Thiago nos `.feature` | ✅ 29/29 RNs (100%) |
| Cucumber configurado e esqueletos executáveis | ✅ Dry-run com `BUILD SUCCESS` e 0 steps indefinidos ou ambíguos |
| Nenhum código de negócio implementado | ✅ 0 arquivos alterados em `src/main` |
| Registro da interação com IA | ✅ [onda-1-thiago-interacao-ia.md](../ai-interactions/onda-1-thiago-interacao-ia.md) |

## 2. Trava de padrões GoF

| Dono | Padrão | Funcionalidades | Conferência |
| :--- | :---: | :--- | :--- |
| Ricardo Freitas | `Observer` | Comprar produto, Recomendação de cartas, Wishlist, Minha coleção | Exclusivo; bloqueado para os demais |
| Lucas Menezes | `Proxy` | Perfil e amigos, Decks favoritos, Avaliação de cartas, Abertura preferida | Exclusivo |
| **Thiago Medeiros** | **`Strategy`** | Gestão do catálogo, Gestão de pedidos, Dashboard de vendas, Avise-me | **Travado nesta onda** |
| Camada transversal D5 | `Template Method` | Fluxos base de serviço, repositório e aplicação | Exclusivo transversal |
| — | `Iterator`, `Decorator` | — | Livres, não alocados |

**Estratégias alocadas pelo `Architect` para Thiago:**

| Funcionalidade | Família `Strategy` | RNs atendidas |
| :--- | :--- | :--- |
| Gestão do catálogo | `ValidacaoCategoriaProdutoStrategy` (`CartaAvulsa`, `BoosterBox`, `Deck`) | RN1, RN2, RN4 |
| Gestão de pedidos | `EncerramentoFinanceiroPedidoStrategy` (`Cancelamento`, `Reembolso`, `Estorno`) | RN5, RN6, RN7 |
| Dashboard de vendas | `GranularidadeTemporalStrategy` (`PorDia`, `PorSemana`) | RN1 (alterada), RN3, RN4 |
| Avise-me | `CanalNotificacaoStrategy` (`Plataforma`, `Email`, `Push`) | RN3, RN5 |

**Ponto de atenção registrado no `AGENTS.md`:** as RNs de Thiago citam eventos (`PrecoAlterado`, `ProdutoEsgotado`, `EstoqueReposto`, `PedidoReembolsado`, `TransacaoRevogada`). Para não violar a exclusividade do `Observer`, esses eventos devem ser propagados por **contratos explícitos** (`ProjecaoServico`, `SincronizacaoServico`), já previstos no `.cml` provisório.

A tabela de trava está igual em [AGENTS.md](../../AGENTS.md) §5, [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [docs/team-thiago.md](../team-thiago.md) §2, [docs/context-mapper/README.md](../context-mapper/README.md) §3.3 e nas skills `architect`, `backend-developer`, `supervisor` e `repo-guardian`.

## 3. Requisitos do professor ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf))

| Requisito | Situação para Thiago na Onda 1 |
| :--- | :--- |
| 4 funcionalidades de complexidade baixa | ✅ As 4 funcionalidades estão marcadas como "Fácil" no PDF |
| Funcionalidade completa, não apenas leitura | ✅ Os cenários cobrem escrita (cadastro, edição, esgotamento, despacho, entrega, reembolso, exportação, inscrição) e leitura |
| Java, Spring Boot, JPA, banco relacional, web | ✅ Definidos como stack obrigatória no `AGENTS.md`; implementação prevista para a Etapa 3 |
| DDD (preliminar, estratégico, tático, operacional) e arquitetura limpa | ✅ Definidos no `AGENTS.md` §3 |
| 4 ou mais padrões da lista | ✅ Observer, Proxy, Strategy e Template Method |
| Linguagem onipresente | ⏳ Seção reservada, aguardando envio do integrante |
| Modelo Context Mapper (CML) | ⏳ Bloco provisório em `tcghub/docs/adm/projeto.cml`, a ser substituído pelo modelo do integrante |
| Mapa da história do usuário e protótipos | ⏳ Etapa 1 (Planejar) de cada funcionalidade |
| Cenários BDD | ✅ 4 `.feature` com 93 cenários |
| Automação com Cucumber | ✅ Configurada; Step Definitions em esqueleto, conforme a restrição desta onda |
| Interações com IA | ✅ Registradas em `docs/ai-interactions/` |

## 4. Rastreabilidade RN ↔ cenários BDD

### 4.1 Gestão do catálogo — [gestao-do-catalogo.feature](../../tcghub/dominio-adm/src/test/resources/features/gestao-do-catalogo.feature) (32 cenários, 36 execuções)

| RN | Cenários |
| :--- | :--- |
| Coleções (descrição) | Cadastrar, editar e listar coleções · Excluir coleção sem vínculos · Bloquear exclusão de coleção com vínculos · Rejeitar usuário sem autorização |
| RN1 Código único | Cadastrar carta com código inédito · Rejeitar código duplicado · Buscar por código ou nome |
| RN2 Composição de deck | Deck válido · Sem líder · Diferente de 50 cartas · Mais de 4 cópias · DON!! diferente de 10 |
| Produtos (descrição) | Cadastrar carta avulsa, booster box e deck · Editar produto · Listar com filtros |
| RN3 Histórico de preço | Alteração gera histórico e `PrecoAlterado` · Consultar histórico ordenado |
| RN4 Preço e estoque válidos | Preço zero · Abaixo do mínimo de segurança · Estoque negativo · **Editar quantidade gera ajuste (novo)** · **Editar quantidade para valor negativo (novo)** · Ativo com estoque zero vira Esgotado |
| RN5 Produto vendido não é apagado | Excluir produto nunca vendido · Vendido vira Oculto · Ocultar e reexibir |
| RN6 Esgotar com auditoria (NOVA) | Esquema com 3 motivos e Avise-me habilitado ou desabilitado · Rejeitar sem motivo |
| RN7 Movimentação automática | Pedido pago baixa estoque · Esquema: cancelamento, reembolso ou estorno devolve unidades · Venda que zera vira Esgotado · Reposição gera `EstoqueReposto` |

### 4.2 Gestão de pedidos — [gestao-de-pedidos.feature](../../tcghub/dominio-adm/src/test/resources/features/gestao-de-pedidos.feature) (24 cenários, 34 execuções)

| RN | Cenários |
| :--- | :--- |
| RN1 Detalhes | Detalhes completos (cliente, itens, frete, pagamento, custódia, rastreio) · Pedido inexistente · Sem autorização |
| RN2 Listagem por status | Abas com contagem · Filtro por período · Esquema de busca por número, nome ou e-mail |
| RN3 Transição de status | Despachar pedido pago · Esquema: despachar pedido não pago (4 status) · Esquema: dados de envio obrigatórios (4 campos) · Não pular etapas · Registrar evento de rastreio |
| RN4 Entrega só pelo admin | Entregar com comprovante · Esquema: comprovante incompleto (3 campos) · Pedido não enviado · Cliente não pode marcar entrega |
| RN5 Reembolso e estorno | Reembolso com `PedidoReembolsado` · Transação revogada com `TransacaoRevogada` · Reembolso duplicado |
| RN6 Entregue não volta | Não cancelar pedido entregue · Reembolsar pedido entregue |
| RN7 Custódia | Retida no pagamento · Liberada na entrega para a carteira do vendedor · Devolvida no cancelamento, na mesma transação |
| RN8 Prazo de despacho | Pago há mais de 24h sem despacho vira prioridade alta |

### 4.3 Dashboard de vendas — [dashboard-de-vendas.feature](../../tcghub/dominio-adm/src/test/resources/features/dashboard-de-vendas.feature) (19 cenários, 20 execuções)

| RN | Cenários |
| :--- | :--- |
| Acesso | Rejeitar usuário sem autorização |
| RN1 Receita líquida (ALTERADA) | Receita líquida por dia e por semana · **Esquema: comparação com o período anterior de mesma duração, para 7 e 30 dias (ampliado)** |
| RN2 Taxas | Taxas de falha e de reembolso · Taxas zeradas sem pedidos |
| RN3 Ranking | Crescimento em relação ao período anterior · Vendas por coleção e distribuição por categoria |
| RN4 Histórico de preço | Gráfico de oscilação ordenado por data |
| RN5 Filtros combinados | Filtros combinados · Filtros opcionais · Período inválido |
| RN6 Ticket médio | Ticket médio · Ticket zero sem pedidos pagos |
| RN7 Snapshot | Exportar com hash SHA-256 e versão do esquema · Snapshot imutável · Hash duplicado |
| RN8 Comparação | Variação percentual por métrica · Tipos diferentes · Quantidade diferente de dois |

### 4.4 Avise-me — [avise-me.feature](../../tcghub/dominio-adm/src/test/resources/features/avise-me.feature) (18 cenários, 20 execuções)

| RN | Cenários |
| :--- | :--- |
| RN1 Só produto esgotado | Exibir botão · Esquema: não exibir (3 condições) · Rejeitar inscrição com estoque disponível |
| RN2 Um aviso por produto | Inscrever-se · Rejeitar duplicidade · Cancelar a própria inscrição |
| RN3 Notificação na reposição | Atender por ordem até a quantidade reposta, com 3 canais e reserva de 30 min · Gravar `LoteDisparo` · Reposição maior que a fila · Reserva expira |
| RN4 Notificações no menu | Contador de não lidas · Marcar como lida · Dispensar |
| RN5 Produto oculto cancela avisos | Ocultar apaga a fila sem e-mail · Rejeitar inscrição em produto oculto |
| RN6 Conversão pós-aviso | Convertida em até 24h · Não convertida após 24h · Taxa de conversão |

**Total:** 93 cenários (110 execuções com exemplos expandidos), cobrindo 29 de 29 RNs.

## 5. Alterações feitas pelo `qa-engineer` nesta onda

1. **Tag `@adm @thiago @esqueleto`** no cabeçalho dos 4 `.feature`, para separar os esqueletos pendentes das suítes já implementadas.
2. **Gestão do catálogo:** 2 cenários novos para a edição da quantidade em estoque (tela "Editar Produto & Quantidade" do PDF; RN4 e RN7 "toda movimentação gera um AjusteEstoque"), com 2 esqueletos de step novos em `GestaoDoCatalogoStepDefinitions.java`.
3. **Dashboard de vendas:** o cenário de comparação com o período anterior virou **Esquema do Cenário** com um período de 30 dias, para que a regra "mesma duração" da RN1 alterada não fique restrita à semana. Nenhum step novo foi necessário.

Nenhuma regra de negócio foi enfraquecida para "fazer passar" testes.

## 6. Configuração e execução do Cucumber

**Configuração (já existente e conferida):**
- Dependências: `dev.sauloaraujo:d5-framework-dominio-teste` (Cucumber 7.34.8, JUnit Platform Suite, Mockito), escopo `test`, em [tcghub/dominio-adm/pom.xml](../../tcghub/dominio-adm/pom.xml).
- Runner: [CucumberTests.java](../../tcghub/dominio-adm/src/test/java/com/cesar/tgchub/tcghub/dominio/adm/CucumberTests.java) (`@Suite`, `@IncludeEngines("cucumber")`, glue `com.cesar.tgchub.tcghub.dominio.adm`, `@SelectDirectories("src/test/resources")`).
- Esqueletos: `GestaoDoCatalogoStepDefinitions` (87 steps), `GestaoDePedidosStepDefinitions` (66), `DashboardDeVendasStepDefinitions` (58) e `AviseMeStepDefinitions` (46), todos lançando `PendingException`.

**Execuções reais** (Maven 3.9.11 e JDK 25.0.5, em `tcghub/`; Docker não foi usado porque o daemon estava parado):

| # | Comando | Resultado |
| :---: | :--- | :--- |
| 1 | `mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am -fae -Dcucumber.execution.dry-run=true` | **BUILD SUCCESS**. `adm`: 129 cenários reconhecidos; `comunidade`: 82; `loja`: 42. 0 steps indefinidos e 0 ambíguos. |
| 2 | `mvn test -pl dominio-adm -am "-Dcucumber.filter.tags=not @esqueleto"` | **BUILD SUCCESS**. 19/19 cenários de `abertura.feature` (Lucas) passaram e 110 foram filtrados. Mais 3/3 em `AnimeThemesCatalogoProxyTest`. |
| 3 | `mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am -Dmaven.test.failure.ignore=true` | `adm`: 129 executados, 19 aprovados e **110 `PendingException`** (todos de Thiago, esperado na Onda 1). `comunidade`: **82/82 aprovados**. `loja`: 42 executados, 31 aprovados e 11 `PendingException` (`wishlist.feature`, Ricardo, situação anterior a esta onda). |

## 7. Observações e pendências

1. **Execução padrão vermelha por desenho:** `mvn test` sem filtro falha no `dominio-adm` enquanto os esqueletos de Thiago estiverem pendentes, e o Maven pula `comunidade` e `loja`, que dependem dele. Use o filtro `not @esqueleto` (comando 2) para regressões. **Remova a tag `@esqueleto` de cada `.feature` ao implementá-lo na Etapa 3.**
2. **Wishlist (Ricardo):** 11 cenários pendentes e sem a tag `@esqueleto`. Não foram alterados porque pertencem a outra equipe. Recomenda-se que a equipe de Ricardo aplique a mesma tag.
3. **Pendências de Thiago para a Etapa 1:** linguagem onipresente e `.cml` definitivo (espaços reservados), especificações `tcghub/docs/adm/funcionalidades/F002–F005.md`, `.dbml` com prefixos únicos, User Story Map e protótipos.
4. **Escolha do padrão:** `Strategy` foi alocado pelo `Architect`, conforme pedido nesta onda. Pode ser trocado por `Decorator` ou `Iterator` até o início da Etapa 3 da `T1`, atualizando todas as tabelas listadas na §2.

## 8. Arquivos alterados nesta onda

- **Novos:** `AGENTS.md`, `docs/requisitos/TCGHub_Funcionalidades_Thiago.pdf`, este relatório e o registro de IA.
- **Governança:** `tcghub/AGENTS.md`, `.agents/skills/{architect,backend-developer,frontend-developer,supervisor,repo-guardian}/SKILL.md`, `docs/team-thiago.md`, `docs/thiago-pendente/README.md`, `docs/requisitos/README.md`.
- **Documentação reservada:** `docs/linguagem-onipresente/README.md` (§13), `docs/context-mapper/README.md` (§3.3 e link corrigido para `AGENTS.md`) e o comentário do bloco de Thiago em `tcghub/docs/adm/projeto.cml`.
- **BDD:** os 4 `.feature` de Thiago e `GestaoDoCatalogoStepDefinitions.java` (+2 esqueletos).
- **Código de negócio (`src/main`):** nenhum.
