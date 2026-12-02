# Plano Técnico — Etapa T1: `F002 — Gestão do catálogo` (`adm`) — Thiago Medeiros

- **Etapa:** 1 (Planejar) — `architect` + `designer`
- **Data:** 02/12/2026
- **Especificação:** [tcghub/docs/adm/funcionalidades/F002.md](../../tcghub/docs/adm/funcionalidades/F002.md) (RN001–RN009)
- **Cenários:** [gestao-do-catalogo.feature](../../tcghub/dominio-adm/src/test/resources/features/gestao-do-catalogo.feature) (32 cenários, 36 execuções)
- **Banco:** [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) (bloco "THIAGO MEDEIROS — F002")
- **Telas de referência:** [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 3 a 5
- **Padrão GoF:** `Strategy` (travado no [AGENTS.md](../../AGENTS.md))

> Nenhum código Java ou React é escrito nesta etapa. A §9 lista as **decisões que dependem do integrante** antes da Etapa 3.

---

## 1. Escopo

**Dentro da T1:** coleções (cadastro, edição, listagem e exclusão protegida), cartas (cadastro com código único e busca), decks (cadastro com composição validada), produtos (cadastro nas 3 categorias, edição, listagem filtrada e paginada, preço com histórico, edição de estoque, esgotamento auditado, reposição, ocultar, reexibir e exclusão protegida) e movimentação automática de estoque por pedidos (RN007).

**Fora da T1 (com justificativa):**

| Elemento visto nas telas | Motivo | Onde entra |
| :--- | :--- | :--- |
| Fila e envio do Avise-me (cartão "Fila de Avise-me") | Regra da Funcionalidade 10 | T4 — Avise-me. A T1 só grava a flag `aviseMeHabilitado` (RN006). |
| "Índice de giro semanal" e "Cotação recente em transações" | Dependem de histórico de vendas agregado | T3 — Dashboard de vendas |
| "Margem estimada" | Não há custo de aquisição em nenhuma RN | Omitido; sem dado inventado |
| "Exportar lista" e "Relatórios fiscais" | Não constam nas RNs | Omitido |
| Consumo dos eventos `PrecoAlterado`, `ProdutoEsgotado` e `EstoqueReposto` | Os consumidores são o Dashboard e o Avise-me | A T1 grava os eventos em `EVC_EVENTO_CATALOGO`; T3 e T4 os leem |

## 2. Padrão Strategy na T1

```
dominio-adm / com.cesar.tgchub.tcghub.dominio.adm.produto
├── IValidacaoCategoriaProdutoStrategy      (interface da estratégia)
│     CategoriaProduto categoria()
│     void validar(NovoProduto dados)           ← RN001/RN002 + vínculo da categoria
│     ColecaoIdentificador colecaoDoProduto(NovoProduto dados)
│     String sugerirSku(NovoProduto dados)
├── CartaAvulsaValidacaoStrategy            (exige carta existente; coleção = coleção da carta; SKU = código da carta + acabamento)
├── BoosterBoxValidacaoStrategy             (exige coleção existente; proíbe carta e deck; SKU = "BB-" + coleção)
├── DeckValidacaoStrategy                   (exige deck existente e composição válida; coleção = coleção do líder; SKU = "DK-" + deck)
└── ProdutoServico                          (contexto: recebe Map<CategoriaProduto, IValidacaoCategoriaProdutoStrategy>
                                             e escolhe a estratégia pela categoria — sem switch/if por categoria)
```

- As estratégias consultam as SPIs `ICartaRepositorio`, `IColecaoRepositorio` e `IDeckRepositorio` recebidas por construtor. Não há Spring no domínio; a montagem do mapa fica na configuração de `ui-backend`.
- **Teste de conformidade GoF (Etapa 4):** `ProdutoServico` não pode conter `switch` nem `if` sobre `CategoriaProduto`. Adicionar uma categoria exige apenas uma nova estratégia.
- **Sem `Observer`:** os eventos `PrecoAlterado`, `ProdutoEsgotado` e `EstoqueReposto` são devolvidos pelo agregado (`List<EventoCatalogo>`) e entregues pelo serviço a uma única SPI, `IEventoCatalogoRegistro`, que grava em `EVC_EVENTO_CATALOGO`. É uma chamada direta, sem lista de assinantes.

## 3. Modelo de domínio (DDD tático)

| Agregado (raiz) | Identificador | Objetos de valor / entidades internas | Comportamentos (modelo rico) | RNs |
| :--- | :--- | :--- | :--- | :--- |
| `Colecao` | `ColecaoIdentificador` **(já existe, reaproveitado)** | `NomeColecao` | `renomear` | RN008 |
| `Carta` | `CodigoCarta` (regex `^[A-Z]{1,3}\d{0,2}-\d{3}$`, aceitando `OP01-001`, `ST01-001`, `EB01-001` e `P-001`) | `TipoCarta`, `RaridadeCarta`, `List<CorCarta>` | `ehLider` | RN001 |
| `Deck` | `DeckIdentificador` | `ItemComposicaoDeck(CodigoCarta, quantidade)` | construtor valida 1 líder, 50 cartas, ≤ 4 cópias e 10 DON!! | RN002 |
| `Produto` | `ProdutoIdentificador` + `Sku` (único) | `Preco`, `Visibilidade`, `HistoricoPreco`, `AjusteEstoque`, `MotivoEsgotamento`, `CodigoAuditoria`, `EventoCatalogo` | `alterarPreco`, `editarEstoque`, `esgotar`, `repor`, `baixarPorVenda`, `devolverPorPedido`, `ocultar`, `reexibir`, `normalizarVisibilidade` | RN003–RN007 |

**Serviços de domínio:** `ColecaoServico`, `CartaServico`, `DeckServico`, `ProdutoServico` (contexto Strategy) e `MovimentacaoEstoqueServico` (RN007, chamado pela ponte da §5; idempotente por pedido usando `AJE_PEDIDO_REFERENCIA`).

**SPIs em `dominio-adm`** (implementadas em `infraestrutura`): `IColecaoRepositorio`, `ICartaRepositorio`, `IDeckRepositorio`, `IProdutoRepositorio`, `IEventoCatalogoRegistro`, `IHistoricoVendaConsulta` (RN005: "o produto já consta em item de pedido?") e, se a decisão D1 = A, `IVitrineLojaSincronizacao`.

**Diferenças em relação ao `.cml` provisório** (aplicar quando chegar o `.cml` do integrante):
1. O agregado `Admin` sai. O administrador é o `UsuarioIdentificador` com a autorização `ADMINISTRADOR`, que já existem em `dominio-compartilhado` (decisão D2).
2. `estoqueReservado` e `reservaExpiraEm` saem do `Produto`. A reserva de 30 minutos é regra do Avise-me (T4), e a reserva de checkout já pertence à loja (Ricardo).
3. `TipoAjuste` ganha `EDICAO` (cenário novo de edição de estoque) e perde `AJUSTE_MANUAL`; `MotivoAjuste.OUTRO` sai (a RN006 lista só 3 motivos).
4. `Produto` ganha `aviseMeHabilitado` e `sku`. `Carta` passa a ter uma só coleção.

**Grafo acíclico:** todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`. O acesso a dados da loja (vendas e vitrine) ocorre apenas por SPI implementada em `infraestrutura`.

## 4. Contrato REST (BFF `ui-backend`, padrão D5 de `AberturaControlador`)

Prefixo `Backend.PREFIXO + "adm/…"`. Toda escrita exige `ADMINISTRADOR` (RN009) e responde 403 sem a autorização. Valores monetários são strings decimais (`"180.00"`).

| Método e rota | Uso (tela) | RN |
| :--- | :--- | :--- |
| `GET adm/colecao/pesquisa` · `POST adm/colecao/incluir` · `POST adm/colecao/{codigo}/alterar` · `POST adm/colecao/{codigo}/excluir` | Filtro "Coleção" e manutenção de coleções | RN008 |
| `GET adm/carta/pesquisa?termo=` · `GET adm/carta/{codigo}/visualizacao` · `POST adm/carta/incluir` | Busca do "Identificador Oficial" no cadastro | RN001 |
| `GET adm/deck/pesquisa` · `GET adm/deck/{id}/visualizacao` · `POST adm/deck/incluir` | Seleção de deck no cadastro | RN002 |
| `GET adm/produto/pesquisa?termo&colecao&categoria&visibilidade&pagina&tamanho` | Tabela, paginação e indicadores | — |
| `GET adm/produto/indicadores` | Cartões "Total cadastrado", "Valor em estoque" e "Alerta de estoque baixo" (estoque de 1 a 4) | — |
| `GET adm/produto/{id}/visualizacao` | Painel "Editar Produto & Quantidade" | — |
| `POST adm/produto/incluir` | "Cadastrar Novo Produto" → "Confirmar Cadastro" | RN004 + Strategy |
| `POST adm/produto/{id}/alterar` (nome, descrição) | Edição | — |
| `POST adm/produto/{id}/alterar-preco` | Campo "Preço de Venda Unitário" | RN003, RN004 |
| `POST adm/produto/{id}/alterar-estoque` | Campo "Quantidade em Estoque Físico" | RN004, RN007 |
| `POST adm/produto/{id}/esgotar` `{motivo, aviseMeHabilitado}` | Modal "Esgotar Estoque do Produto" → resposta com `codigoAuditoria` | RN006 |
| `POST adm/produto/{id}/repor` `{quantidade}` | Reposição | RN007 |
| `POST adm/produto/{id}/ocultar` · `POST adm/produto/{id}/reexibir` | Ações rápidas | RN005 |
| `POST adm/produto/{id}/excluir` → `{resultado: "EXCLUIDO" \| "OCULTADO"}` | Excluir | RN005 |
| `GET adm/produto/{id}/historico-precos` · `GET adm/produto/{id}/ajustes-estoque` | "N ajustes registrados" e "Auditar Log" | RN003, RN006 |

`GET /backend/autenticacao` ganha as flags `catalogoAdm.{incluir, alterar, excluir, esgotar, repor}`, no mesmo padrão das aberturas.

## 5. Integração com a loja (Ricardo) e movimentação automática (RN007)

Hoje a loja tem catálogo (`PRD_PRODUTO`) e estoque (`EST_DISPONIBILIDADE_PRODUTO`) próprios. O estoque da loja é baixado ao efetivar o pagamento e **não é devolvido no reembolso**. Proposta (decisão D1, opção A):

1. **O `adm` vira a fonte da verdade** de preço, estoque e visibilidade. O vínculo entre os dois catálogos é o SKU (`PCT_SKU` = `PRD_CODIGO`).
2. **Ponte RN7, pedido → catálogo:** classe `EstoqueCatalogoPedidoObserver` em `infraestrutura.loja`, registrada em `observadoresAdicionais` de `LojaInfraConfiguracao`. É o mesmo mecanismo e o mesmo local da ponte `CompraVerificadaPedidoObserver` usada pelo Lucas. O `Observer` continua sendo do Ricardo; o código do Thiago só expõe o serviço explícito `MovimentacaoEstoqueServico`.
   - `aoAprovarPagamento` → `baixarPorVenda(pedido, itens)`
   - `aoCancelarOuExpirarPedido` e `aoReembolsarPedido` → `devolverPorPedido(pedido)`, que só devolve se houve `VENDA` daquele pedido (idempotente)
3. **Vitrine, catálogo → loja:** SPI `IVitrineLojaSincronizacao` implementada em `infraestrutura.adm`, gravando `ProdutoLoja` e `DisponibilidadeProduto` pelos repositórios da loja após cada escrita no catálogo. `OCULTO` vira `ativo = false`; `ESGOTADO` fica visível com estoque 0. Com isso, o total da loja passa a refletir o estoque do `adm`, inclusive as devoluções.
4. **RN005:** `IHistoricoVendaConsulta` consulta os itens de pedido da loja (`IPE_ITEM_PEDIDO`) pelo SKU, dentro de `infraestrutura`.
5. **Sementes:** o catálogo do `adm` é semeado com os mesmos SKUs da semente atual da loja (`LojaConfiguracao`), para a vitrine continuar igual depois da sincronização.

**Impacto em outra equipe:** é preciso editar `LojaInfraConfiguracao` (Ricardo) para registrar a ponte. Os cenários do Ricardo (`comprar-produto.feature`, 21 cenários) entram na regressão obrigatória.

## 6. Frontend (`frontend/src/features/adm/catalog/`)

| Id | Tela do PDF | Rota / componente | Dados |
| :--- | :--- | :--- | :--- |
| **T-P01** | Gestão do Catálogo One Piece TCG (lista, filtros, paginação) | `/adm/catalogo` · `pages/AdminCatalogPage.tsx`, `components/CatalogProductTable.tsx`, `CatalogFilterBar.tsx` | `pesquisa` + `indicadores` |
| **T-P02** | Catálogo com faixa de sucesso ("atualizado com sucesso") | Mesmo, com `CatalogResultBanner.tsx` | Resposta da mutação |
| **T-P03** | Editar Produto & Quantidade (painel lateral) | `components/EditProductDrawer.tsx` (+1, +5, +10, Zerar) | `visualizacao`, `alterar-preco`, `alterar-estoque`, `ocultar`/`reexibir` |
| **T-P04** | Esgotar Estoque do Produto (modal crítico) | `components/SoldOutProductModal.tsx` (3 motivos, caixa Avise-me) | `esgotar` |
| **T-P05** | Carta esgotada com sucesso (faixa + "Auditar Log") | `CatalogResultBanner.tsx` + `components/StockAuditLogModal.tsx` | `ajustes-estoque` |
| **T-P06** | Cadastrar Novo Produto (etapa 1 de 2) | `components/NewProductDrawer.tsx` (busca da carta, categoria, estoque, preço, mínimo, visibilidade) | `carta/pesquisa`, `deck/pesquisa`, `colecao/pesquisa` |
| **T-P07** | Confirmar Cadastro no Catálogo (etapa 2 de 2) | `components/ConfirmNewProductModal.tsx` (valor total = estoque × preço) | `incluir` |
| **T-P08** | Produto adicionado (faixa de sucesso) | `CatalogResultBanner.tsx` | Resposta de `incluir` |

- Estado de UI em `stores/catalogUiStore.ts` (Zustand): filtros, painel aberto, etapa do cadastro e faixa de resultado. Dados do servidor via TanStack Query (`api/adminCatalogQueries.ts`); formulários com React Hook Form.
- **Layout (decisão D3 — respondida: "Alinhar com o de Lucas"):** o painel mantém a barra superior do `AdminShell`/`AdminNavbar` do Lucas, que ganha o link "Catálogo" ao lado de "Aberturas". Os itens de T2 a T4 entram na mesma barra quando forem implementados. O conteúdo das telas (cartões, filtros, tabela, painéis e modais) segue o PDF.
- Tokens exclusivamente de `tokens.css` (Stitch *Nautical Blue & White Marketplace*); sem Bootstrap.

## 7. Inventário da Etapa 3 por módulo

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacotes `colecao` (ampliado), `carta`, `deck` e `produto` (+ `spi`), `package-info.java` com `@NullMarked`; 3 estratégias; `GestaoDoCatalogoStepDefinitions` real (Mockito nas SPIs) |
| `aplicacao` | `ProdutoCatalogoProjecao`, `ProdutoCatalogoConsulta`, `IndicadoresCatalogoProjecao`, serviços de aplicação de pesquisa |
| `infraestrutura` | `*Jpa`, `I*RepositorioJpa` e `*Repositorio` para `CLC_`, `CRT_`, `CCR_`, `DCK_`, `DCP_`, `PCT_`, `HPR_`, `AJE_` e `EVC_`; `HistoricoVendaConsultaInfra`; `VitrineLojaSincronizacaoInfra`; `EstoqueCatalogoPedidoObserver` (ponte em `infraestrutura.loja`); `*RepositorioTest` com `@DataJpaTest` |
| `ui-backend` | `ColecaoControlador`, `CartaControlador`, `DeckControlador`, `ProdutoCatalogoControlador`, configuração das estratégias, sementes e flags em `AutenticacaoRecurso` |
| `frontend` | `features/adm/catalog/**`, `stores/catalogUiStore.ts`, rota `/adm/catalogo`, `AdminShell` com barra lateral, testes Vitest |

## 8. Testes e critérios de aceite (Etapa 4)

1. `gestao-do-catalogo.feature`: **36/36 execuções aprovadas** e tag `@esqueleto` removida.
2. Regressão: `abertura.feature` 19/19, `comunidade` 82/82 e `loja` 31/31 implementados (Wishlist segue pendente, do Ricardo).
3. `@DataJpaTest` dos novos repositórios e `@SpringBootTest` dos controladores.
4. `pnpm test` e `pnpm build` verdes; teste da página `/adm/catalogo`.
5. Teste de conformidade GoF (sem `switch` por categoria em `ProdutoServico`; zero `Observer` em `dominio-adm`).
6. Teste ponta a ponta no Docker: cadastrar produto → aparecer na loja → comprar → estoque baixar no `adm` → reembolsar → estoque voltar.

## 9. Decisões para o integrante (gate antes da Etapa 3) — **respondidas em 02/12/2026**

> Respostas do integrante: **D1 = A** (integrar com a loja), **D2 = sim** (conta existente), **D3 = alinhar com o painel do Lucas** (barra superior, sem barra lateral), **D4 = omitir ou adiar**.

| # | Decisão | Recomendação |
| :---: | :--- | :--- |
| **D1** | Integração com a loja: **(A)** o `adm` vira a fonte da verdade, com a ponte RN7 e a sincronização da vitrine (§5); **(B)** catálogo isolado na T1 e integração depois | **A**: sem ela, a RN007 não acontece de verdade e o MVP fica com dois catálogos divergentes. Exige avisar o Ricardo. |
| **D2** | Administrador como `UsuarioIdentificador` + `ADMINISTRADOR`, em vez do agregado `Admin` do `.cml` provisório | Sim: evita duplicar a conta que já existe em `USR_USUARIO_CONTA` |
| **D3** | `AdminShell` com barra lateral fiel ao PDF, incluindo "Aberturas" do Lucas | Sim, mostrando só itens já implementados |
| **D4** | Itens de tela fora das RNs (§1) omitidos ou adiados | Sim: nenhum dado inventado na tela |

## 10. Riscos

| Risco | Mitigação |
| :--- | :--- |
| O `.cml` definitivo do integrante divergir deste plano | A §3 lista as diferenças; reconciliar antes da Etapa 3 se o `.cml` chegar antes |
| Dupla baixa de estoque (loja + `adm`) | A sincronização sobrescreve o total da loja com o estoque do `adm`; o teste ponta a ponta da §8 cobre o caso |
| Mudança visual no `/adm/aberturas` (Lucas) | Só a moldura muda; regressão de `AdminOpeningsPage.test.tsx` obrigatória |

## 11. Commits previstos (Conventional Commits, em inglês)

1. `docs(plan): add T1 catalog management spec, DBML, prototypes, and technical plan`
2. `docs(reports): add T1 planning audit report and AI interaction log`
3. `feat(adm): implement catalog aggregates and category validation strategies`
4. `test(bdd): automate T1 catalog management Cucumber step definitions`
5. `feat(infraestrutura): add T1 JPA persistence, sales query, and store sync bridge`
6. `feat(aplicacao): add catalog projections and queries`
7. `feat(ui-backend): add catalog REST controllers, auth flags, and seeds`
8. `feat(frontend): implement admin catalog pages and sidebar shell`
9. `docs(reports): add T1 final audit report and AI interaction log`
