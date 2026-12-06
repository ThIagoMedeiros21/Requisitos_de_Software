# Relatório de Auditoria — Etapas 3 a 5: Implementação e Validação de `T1 — Gestão do catálogo` (`adm / F002`)

- **Data:** 02/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** implementação da T1 de Thiago Medeiros, conforme o [plano](../plans/etapa-thiago-1-gestao-do-catalogo.md) aprovado em [etapa-thiago-1-planejamento.md](etapa-thiago-1-planejamento.md)
- **Decisões do integrante (gate):** D1 integrar com a loja · D2 usar a conta de administrador existente · D3 alinhar com o layout do Lucas (barra superior com link "Catálogo", sem barra lateral) · D4 omitir itens de tela sem RN
- **Parecer:** ✅ **APROVADO COM RESSALVAS.** As ressalvas não bloqueiam a T1: uma depende do Ricardo (ciência da ponte, §5) e três são falhas de outras equipes, que já existiam antes da T1 (§3.2).

## 1. Resumo

A Gestão do Catálogo funciona de ponta a ponta:

- Coleções, cartas, decks e produtos ficam persistidos em JPA, com 9 tabelas novas.
- As escritas passam pelo `ProdutoServico`, que exige `ADMINISTRADOR`, escolhe a validação da categoria por **Strategy** e registra histórico de preço, ajustes de estoque com código de auditoria e eventos do catálogo.
- O catálogo `adm` passou a ser a fonte da verdade de preço, estoque e visibilidade (D1). Cada escrita é refletida na vitrine da loja.
- O pagamento de um pedido baixa o estoque do catálogo. O cancelamento e o reembolso o devolvem, de forma idempotente.
- A tela `/adm/catalogo` cobre as 8 telas do PDF (T-P01 a T-P08).

## 2. Inventário

| Módulo | Arquivos novos | Conteúdo |
| :--- | :---: | :--- |
| `dominio-adm` | 54 | Pacotes `colecao`, `carta`, `deck` e `produto` (+ `spi`) com `@NullMarked`; 3 estratégias; `MovimentacaoEstoqueServico`; Step Definitions reais; `ContextoUsuarioAdm`; `ConformidadeStrategyCatalogoTest` |
| `aplicacao` | 8 | Projeção, consulta, ordenação e indicadores do catálogo (CQRS) |
| `infraestrutura` | 26 | Entidades `CLC_`, `CRT_`, `CCR_`, `DCK_`, `DCP_`, `PCT_`, `HPR_`, `AJE_`, `EVC_`; repositórios; `EventoCatalogoRegistroInfra`, `HistoricoVendaConsultaInfra`, `VitrineLojaSincronizacaoInfra`; ponte `EstoqueCatalogoPedidoObserver`; `CatalogoAdmRepositorioTest` |
| `ui-backend` | 7 | `ColecaoControlador`, `CartaControlador`, `DeckControlador`, `ProdutoCatalogoControlador`, `CatalogoAdmConfiguracao` (estratégias, serviço de movimentação, semente) e `CatalogoAdmControladoresTest` |
| `frontend` | 15 | `features/adm/catalog/**` (página, 8 componentes, API, consultas, tipos, teste) e `stores/catalogUiStore.ts` (+ teste) |

**Arquivos existentes alterados (contratos compartilhados):**

| Arquivo | Dono | Alteração |
| :--- | :--- | :--- |
| `infraestrutura/.../loja/LojaInfraConfiguracao.java` | Ricardo | Registra a ponte como **último** item da lista do `PedidoEventoObserver` |
| `ui-backend/.../seguranca/AutenticacaoRecurso.java` e `AutenticacaoControlador.java` | Transversal | Novo grupo de flags `catalogoAdm` (`incluir`, `buscar`, `alterar`, `excluir`, `esgotar`, `repor`) |
| `frontend/src/components/layout/AdminNavbar.tsx` e `frontend/src/routes/index.tsx` | Lucas | Link "Catálogo" e rota `/adm/catalogo` (decisão D3) |
| `dominio-adm/src/test/.../abertura/AberturaStepDefinitions.java` | Lucas | Os 2 passos de administrador também atualizam `ContextoUsuarioAdm` (estado compartilhado entre classes de passos, sem mudar cenários) |
| `gestao-do-catalogo.feature` | Thiago | Tag `@esqueleto` removida |

## 3. Testes verificados

### 3.1 Testes da T1

| Suíte | Resultado |
| :--- | :--- |
| Cucumber `gestao-do-catalogo.feature` | ✅ 32 cenários (36 execuções) passando, sem `PendingException` |
| `ConformidadeStrategyCatalogoTest` | ✅ 5/5 (uma estratégia por categoria; duplicata recusada; categoria sem estratégia recusada; `ProdutoServico` sem `switch` e sem citar categorias; nenhum tipo `Observer` em `dominio-adm`) |
| `CatalogoAdmRepositorioTest` (`@DataJpaTest`, H2) | ✅ 6/6 (cores da carta, composição do deck, histórico e ajustes sem duplicar, pesquisa paginada e indicadores, evento em JSON, sincronização da vitrine) |
| `CatalogoAdmControladoresTest` (`@SpringBootTest`) | ✅ 5/5 (flags, semente, 403 para usuário comum, ciclo completo com vitrine, pagamento e reembolso idempotentes pela ponte) |
| Vitest `catalogUiStore.test.ts` + `AdminCatalogPage.test.tsx` | ✅ 8/8 (RN009, listagem e indicadores, esgotar com motivo e código de auditoria, preço abaixo do mínimo, cadastro em 2 etapas) |

### 3.2 Regressão completa

Comando: `mvn test -Dmaven.test.failure.ignore=true "-Dcucumber.filter.tags=not @esqueleto"`.

| Módulo | Resultado | Observação |
| :--- | :--- | :--- |
| `dominio-adm` | ✅ 119 executados, 0 falhas, 56 ignorados | Os ignorados são T2 a T4 (`@esqueleto`). Aberturas (Lucas) continua verde |
| `dominio-comunidade` | ✅ 82/82 | — |
| `dominio-loja` | ⚠️ 47 executados, 11 erros | **Já existia.** `wishlist.feature` (Ricardo) não tem `@esqueleto` e os passos lançam `PendingException`. Nenhum arquivo da loja foi tocado |
| `aplicacao` | ✅ 9/9 | — |
| `infraestrutura` | ⚠️ 65 executados, 1 falha | **Já existia.** `PedidoRepositorioTest` espera `PED-1001`, mas o código vem do id IDENTITY, que o H2 não desfaz no rollback. `PedidoAplicacaoRepositorioTest` roda antes e consome os ids. A falha continua com o teste da T1 excluído e o teste passa sozinho |
| `ui-backend` | ⚠️ 37 executados, 1 falha intermitente | **Já existia.** `LojaControladoresTest` compara `expiraEm` em nanossegundos (relógio do Windows) com o valor relido do banco em microssegundos. Passou em uma das três execuções |

Uma falha foi **causada pela T1 e corrigida**. `VitrinePublicaControladorTest` contava 5 produtos numa seção e encontrou 4, porque o teste da T1 deixava "Uta" oculto no contexto Spring compartilhado. O teste da T1 agora reexibe o produto ao final.

**Frontend:** `pnpm test` passou com 93/93 em 30 arquivos, em três execuções seguidas. Uma execução anterior falhou enquanto o Maven rodava em paralelo e não se repetiu. `pnpm build` (`tsc -b` + Vite) passou sem erros.

### 3.3 Ponta a ponta no Docker (PostgreSQL, pelo proxy do Vite)

Após `docker compose up -d --build backend`, o contêiner ficou saudável e o `ddl-auto=update` criou as tabelas novas. A semente espelhou os 20 produtos ativos da loja no catálogo `adm`. Sequência executada como administrador, com sessão e `X-XSRF-TOKEN`:

| Passo | Catálogo `adm` | Vitrine da loja |
| :--- | :--- | :--- |
| Cadastrar booster box OP-02 (3 un., R$ 520,00) | 200, SKU `PRD-BOX-OP02`, ATIVO | Ativa, preço 520,00, 3 disponíveis |
| Preço R$ 350,00 (mínimo 400,00) | 422, mensagem da RN003 | Sem mudança |
| Preço R$ 540,00 | 200 | Preço 540,00 |
| Esgotar sem motivo | 422, "O motivo do esgotamento é obrigatório" | Sem mudança |
| Esgotar com motivo | 200, ESGOTADO, código `AUD-…` | Visível, 0 disponíveis |
| Repor 4 | 200, ATIVO, 4 un. | 4 disponíveis |
| Auditar log | 3 ajustes: CADASTRO, ESGOTAMENTO (com motivo), REPOSICAO | — |
| Excluir (nunca vendido) | `{"resultado":"EXCLUIDO"}` | Inativa |
| `POST adm/produto/incluir` como usuário comum | 403 | — |

## 4. Conformidade

| Item | Resultado |
| :--- | :--- |
| Clean Architecture | ✅ `dominio-adm` depende só de `dominio-compartilhado`. A loja é acessada apenas por SPIs implementadas em `infraestrutura` |
| Grafo acíclico | ✅ Sem dependência nova entre subdomínios. A ponte fica em `infraestrutura.loja.compra` |
| D5 | ✅ Serviços e repositórios registrados automaticamente pelo `AgregadoRegistrador`. Fluxo base por Template Method (transversal), sem Template Method próprio |
| Modelo anêmico | ✅ `Produto`, `Deck`, `Carta` e `Colecao` imutáveis, com invariantes e transições no próprio agregado |
| Dinheiro | ✅ `BigDecimal` com 2 casas e `HALF_UP`; strings decimais no BFF |
| `@Transactional` em controlador | ✅ Nenhum. Trocas de filhos usam `TransactionTemplate` no repositório |
| Funcionalidade completa | ✅ Escrita, validação, regras, transições de estado, consulta, persistência relacional e tela web |
| RN001 a RN009 | ✅ Cobertas por cenários BDD e expostas no BFF e na tela |

## 5. Trava GoF e a ponte com a loja

| Item | Resultado |
| :--- | :--- |
| Padrão de Thiago | ✅ **Strategy**: `IValidacaoCategoriaProdutoStrategy` com `CartaAvulsaValidacaoStrategy`, `BoosterBoxValidacaoStrategy` e `DeckValidacaoStrategy`, registradas como beans e escolhidas por `EnumMap` no `ProdutoServico`, sem `switch` (verificado por teste) |
| `Observer` em código de Thiago | ✅ Nenhum em `dominio-adm` (verificado por teste). Os eventos `PrecoAlterado`, `ProdutoEsgotado` e `EstoqueReposto` são gravados por chamada direta à SPI `IEventoCatalogoRegistro` |
| Ponte `EstoqueCatalogoPedidoObserver` | ⚠️ Mesma condição do planejamento. A classe implementa a interface de Ricardo `IPedidoEventoObserver` e só chama o contrato explícito `MovimentacaoEstoqueServico`. **Pendente: ciência do Ricardo**, porque `LojaInfraConfiguracao` foi alterada e os cenários dele entram na regressão |

## 6. Desvios em relação ao plano

| # | Plano | Implementado | Motivo |
| :---: | :--- | :--- | :--- |
| 1 | Registrar a ponte em `observadoresAdicionais` | A ponte entra como quarto item de `List.of(...)` em `LojaInfraConfiguracao` | `observadoresAdicionais` não existe no código do Ricardo |
| 2 | SKU `BB-<coleção>` e `DK-<deck>` | `PRD-BOX-<coleção>` e `PRD-DECK-<nome>`; carta avulsa `PRD-<código>-<sigla do acabamento>` | Com D1, o SKU é o código do produto da loja. O formato da loja mantém as sementes e a vitrine iguais |
| 3 | `AdminShell` com barra lateral | Barra superior do Lucas com o link "Catálogo" | Decisão D3 do integrante |
| 4 | — | O botão "Zerar" do painel abre o modal "Esgotar Estoque" | Zerar sem motivo violaria a RN006 |
| 5 | Sementes com os mesmos SKUs da loja | Na inicialização (`ApplicationReadyEvent`), cada produto ativo da loja sem par no `adm` ganha um produto com o mesmo preço e estoque; preço mínimo = 60% do preço; deck ST-01 com líder ST01-001 e 13 personagens (12 × 4 + 1 × 2) | Os nomes das cartas do deck semeado são ilustrativos |
| 6 | — | Produto excluído do catálogo continua em `PRD_PRODUTO` com `ativo = false` | Itens de pedido e avaliações da loja referenciam o código do produto |

## 7. Pendências e recomendações

1. **Ricardo:** registrar a ciência da ponte e da edição em `LojaInfraConfiguracao` (condição do §5).
2. **Ricardo:** marcar `wishlist.feature` com `@esqueleto` enquanto os passos lançarem `PendingException`. Tornar `PedidoRepositorioTest` independente da ordem dos testes e comparar `expiraEm` truncado em microssegundos em `LojaControladoresTest`.
3. **Lucas:** registrar a ciência do link novo na `AdminNavbar` e do `ContextoUsuarioAdm` em `AberturaStepDefinitions`.
4. **Thiago:** a substituição dos catálogos provisórios do Lucas (`CatalogoDeckConsultaInfra` e cartas avaliáveis), prevista em `docs/team-thiago.md`, não entrou nesta etapa e fica para uma tarefa própria, com validação do Lucas.
5. **Commits:** nada foi commitado. Os commits ficam a cargo do `repo-guardian`, quando o integrante pedir.
