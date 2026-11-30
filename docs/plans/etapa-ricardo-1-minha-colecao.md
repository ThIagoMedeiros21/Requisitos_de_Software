# Plano Técnico de Implementação — Etapa R1: `F005 — Minha Coleção` (`comunidade`)

> [!IMPORTANT]
> Este plano consolida a arquitetura, a matriz de rastreabilidade 100%, a trava rígida GoF (`Observer` exclusivo), os contratos `https://optcgapi.com` e BFF REST, o desacoplamento `ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta` e a estratégia de testes e entregas da funcionalidade **`R1 — Minha coleção`** (`comunidade / F005`), em estrita conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [F005.md](../../tcghub/docs/comunidade/funcionalidades/F005.md), [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml), [comunidade/projeto.dbml](../../tcghub/docs/comunidade/projeto.dbml), [minha-colecao.feature](../../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature), [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) e [docs/prototipos/README.md](../prototipos/README.md).
> **Restrição desta etapa (Etapa 1/2):** Nenhuma linha de código Java, migração SQL ou React/TypeScript deve ser criada ou alterada antes da validação do `Supervisor` (Etapa 2) e da confirmação explícita do usuário no Gate.

---

## 1. Escopo e Matriz de Rastreabilidade Rigorosa (100%)

A funcionalidade **`F005 — Minha coleção`** (`R1`) entrega operações completas de escrita, consolidação, edição, remoção, cálculo de progresso por coleção, valuation estimado com sinalização de parcialidade, controle de visibilidade do resumo público e aviso informativo não bloqueante para wishlist sobre os agregados **`ColecaoPessoal`** e **`CotacaoReferencia`** no subdomínio `comunidade`, utilizando exclusivamente o padrão GoF **`Observer`** (`ColecaoPessoalObserver`).

Cobertura total: **7 Regras de Negócio (`RN001`–`RN007`)**, **9 cenários BDD** (50 métodos de passo em [MinhaColecaoStepDefinitions.java](../../tcghub/dominio-comunidade/src/test/java/com/cesar/tgchub/tcghub/dominio/comunidade/colecaopessoal/MinhaColecaoStepDefinitions.java), cobrindo 61 linhas de passo Gherkin), **3 tabelas (`CPE_COLECAO_PESSOAL`, `ICP_ITEM_COLECAO_PESSOAL`, `COT_COTACAO_REFERENCIA`)** e **2 protótipos oficiais** (`R-P15` e `R-P16`, correspondentes aos Protótipos 15 e 16 de `TCGHub_Funcionalidades_Ricardo.docx`). Compras pagas na loja **não** alimentam automaticamente a coleção pessoal neste escopo.

| Regra de Negócio (`F005.md`) | Cenários BDD (`minha-colecao.feature` — 9 cenários) e Steps (`MinhaColecaoStepDefinitions.java`) | Modelo CML (`comunidade/projeto.cml`) | Modelo DBML (`comunidade/projeto.dbml`) | Protótipos / UI (`docs/prototipos/README.md`) |
| :--- | :--- | :--- | :--- | :--- |
| **RN001 — Cadastro, edição e remoção de cartas na coleção pessoal** | **Cenário 1**: Cadastrar, consultar, editar e remover carta na coleção pessoal (linhas `13–21`; steps linhas `10–53`)<br>**Cenário 2**: Não é possível cadastrar carta na coleção com quantidade zero ou negativa (linhas `23–26`; steps linhas `55–63`) | `ColecaoPessoal.{adicionarCarta,alterarItem,removerCarta}`, `ItemColecaoPessoal`, `IdiomaCarta`, `CondicaoCarta`, `ColecaoPessoalServico.{cadastrarOuConsolidarItem,alterarItem,removerItem,consultarColecao}`, `ColecaoPessoalObserver.aoAlterarAcervo` | `CPE_COLECAO_PESSOAL`, `ICP_ITEM_COLECAO_PESSOAL` (`CPE_ID`, `ICP_INDICE`, `ICP_CARTA_ID`, `ICP_IDIOMA`, `ICP_CONDICAO`, `ICP_QUANTIDADE`, `ICP_OBSERVACOES`, `ICP_CRIADO_EM`, `ICP_ATUALIZADO_EM`) | `R-P15` (Modal `Adicionar Carta à Coleção`) e `R-P16` (Página `Minha Coleção` — grid `Cards Recentes no Binder`, ações Editar/Remover) |
| **RN002 — Quantidade inteira positiva e remoção automática ao zerar** | **Cenário 1**: Cadastro `2`, edição `4`<br>**Cenário 2**: Rejeitar cadastro com `0` (linhas `23–26`; steps linhas `55–63`)<br>**Cenário 3**: Remover automaticamente ao reduzir quantidade para `0` (linhas `28–32`; steps linhas `65–78`)<br>**Cenário 4**: Rejeitar alteração para `-1` (linhas `34–38`; steps linhas `80–93`) | Validações em `ItemColecaoPessoal` e `ColecaoPessoal.{adicionarCarta,alterarItem}`; remoção automática em `alterarItem` quando `quantidade == 0`; rejeição de `<= 0` no cadastro e `< 0` na alteração | `ICP_QUANTIDADE int [not null]` (remoção da linha de `ICP_ITEM_COLECAO_PESSOAL` quando zerada) | `R-P15` (stepper `- 1 +` mínimo `1` no cadastro) e `R-P16` (stepper inline `- Qtd +` permitindo reduzir `1 → 0` para remover da coleção ativa) |
| **RN003 — Consolidação de exemplares por `(carta, idioma, condicao)`** | **Cenário 5**: Consolidar quantidade (`2 + 3 = 5` para `Nami`/`Português`/`Near Mint`) e manter registro separado para `Nami`/`Inglês`/`Near Mint` com `1` (linhas `42–48`; steps linhas `15–18`, `65–68`, `95–113`) | `ColecaoPessoal.adicionarCarta`, chave composta lógica `(carta, idioma, condicao)` em `ItemColecaoPessoal`, `ColecaoPessoalServico.cadastrarOuConsolidarItem` | Índice único `(CPE_ID, ICP_CARTA_ID, ICP_IDIOMA, ICP_CONDICAO)` e índice de ordenação único `(CPE_ID, ICP_INDICE)` em `ICP_ITEM_COLECAO_PESSOAL` | `R-P15` (nota contextual quando a combinação já existe no binder) e `R-P16` (banner de confirmação após soma/consolidação) |
| **RN004 — Cálculo de progresso por coleção sobre cartas distintas** | **Cenário 6**: `3× Carta 1 PT/NM` + `2× Carta 1 JP/Played` + `1× Carta 2 PT/NM` em `OP-01` (`4` catalogadas) = `2` distintas (`50.0%`); remover `Carta 1 JP/Played` mantém `50.0%` (linhas `52–60`; steps linhas `115–148`) | `ProgressoColecao` (`colecao`, `nomeColecao`, `cartasDistintasPossuidas`, `totalCatalogado`, `percentual`), `ColecaoPessoal.contarCartasDistintas`, `ColecaoPessoalServico.calcularProgresso`, `ColecaoIdentificador` (`adm`) | `COUNT(DISTINCT ICP_CARTA_ID)` filtrado pelas cartas pertencentes à coleção alvo | `R-P16` (Faixa `Progresso da Coleção` com `01 Romance Dawn`, `87 / 154`, percentual `56.5%` e barra de progresso) |
| **RN005 — Valuation estimado, cotação de referência e parcialidade** | **Cenário 7**: `2×50.00 + 1×80.00 = 180.00` completo; incluir carta sem cotação torna valuation `parcial = true` no valor `180.00` e sinaliza ausência sem atribuir zero (linhas `64–74`; steps linhas `150–178`) | `Aggregate CotacaoReferencia` (`CotacaoReferencia`, `CotacaoReferenciaIdentificador`, `CotacaoReferenciaRepository`, `CotacaoReferenciaServico`), `Valuation` (`valorEstimado`, `parcial`, `itensSemCotacao`), `ColecaoPessoalServico.calcularValuation`, `ColecaoPessoalObserver.aoAtualizarCotacao` | `COT_COTACAO_REFERENCIA` (`COT_CARTA_ID`, `COT_IDIOMA`, `COT_CONDICAO`, `COT_VALOR_REFERENCIA decimal(12,2)`, unique `(COT_CARTA_ID, COT_IDIOMA, COT_CONDICAO)`) | `R-P15` (`Cotação Média` readonly ou `"Sem cotação"`) e `R-P16` (`Valuation estimado` nos cards de coleção, banner de valuation total e badge `Parcial (N sem cotação)` / `Sem cotação`) |
| **RN006 — Visibilidade do resumo público sem expor listagem detalhada** | **Cenário 8**: Oculto por padrão para `visitante-1`; ativar exibe apenas progresso e valuation autorizado (sem listagem nem observações); desativar volta a ocultar (linhas `78–88`; steps linhas `180–228`) | `ColecaoPessoal.resumoPublico` (padrão `false`), `alterarVisibilidade`, `ResumoPublicoColecao` (`visivel`, `resumoPublico`, `progressos`, `valuation`), `ColecaoPessoalServico.{alterarVisibilidadeResumo,consultarResumoPublico}` | `CPE_RESUMO_PUBLICO boolean [not null]` em `CPE_COLECAO_PESSOAL` | `R-P16` (Toggle `Resumo no Perfil Público`) e `ProfilePage.tsx` (`CollectionSummaryProfileCard` exibindo apenas progresso + valuation para visitantes quando ativo) |
| **RN007 — Aviso informativo de posse na wishlist sem bloqueio** | **Cenário 9**: `2× Sanji PT/NM` + `1× Sanji JP/Played` → wishlist exibe aviso de `3` exemplares sem bloquear; `Chopper` (`0`) conclui sem aviso (linhas `92–99`; steps linhas `230–258`) | `ColecaoPessoal.contarExemplares`, `AvisoPosseColecao` (`carta`, `quantidadePossuida`, `possuiExemplares`, `mensagem`), `ColecaoPessoalServico.{contarExemplaresUsuario,consultarAvisoPosseWishlist}`, `ColecaoPessoalObserver.aoAlterarAcervo` | Soma de `ICP_QUANTIDADE` por `(CPE_ID, ICP_CARTA_ID)` independentemente de idioma e condição | Endpoint `GET /posse/{cartaId}` + integração não bloqueante para Wishlist (`R4`) e uso real em `IColecaoCartaConsulta` (`F001`) |

---

## 2. Trava Rígida de Padrões GoF, Isolamento e Clean Architecture D5

### 2.1 Padrão GoF Exclusivo de Ricardo Freitas: **`Observer`**
- **`IColecaoPessoalObserver` / `ColecaoPessoalObserver`** (pacote `com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal`):
  - **Eventos observados**:
    1. `aoAtualizarCotacao(CotacaoReferencia cotacao)`: invocado quando `CotacaoReferenciaServico.registrarOuAtualizarCotacao(...)` inclui ou atualiza uma cotação de referência, permitindo que observadores registrados reajam à atualização de mercado/valuation sem acoplar o agregado `CotacaoReferencia` ao ciclo de vida interno de `ColecaoPessoal`.
    2. `aoAlterarAcervo(UsuarioIdentificador usuario, CartaIdentificador carta)`: invocado quando `ColecaoPessoalServico` inclui, consolida, altera ou remove itens do acervo pessoal, mantendo consistência de projeções e consultas dependentes (posse para wishlist/perfil).
  - **Implementação Java pura**: `IColecaoPessoalObserver` e `ColecaoPessoalObserver` permanecem em `dominio-comunidade` sem qualquer anotação Spring (`@Service`, `@Component`, `@EventListener`, `@Autowired`, etc.) e são conectados na configuração Spring (`ComunidadeConfiguracao`).
- **Proibições absolutas da Trava GoF**:
  - **ZERO `Proxy`** em qualquer classe criada ou mantida por Ricardo Freitas (`comunidade.colecaopessoal` e futuramente `loja`).
  - **ZERO `Observer`** nos pacotes de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`).
  - **`Template Method`** permanece restrito às superclasses transversais do framework D5 (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`).

### 2.2 Grafo Acíclico, `ColecaoIdentificador` e Regras D5
- **Grafo acíclico oficial**: `loja -> comunidade -> adm -> compartilhado`.
  - `dominio-comunidade` depende apenas de `dominio-adm` e `dominio-compartilhado`, **nunca** de `dominio-loja`.
- **Resolução de `ColecaoIdentificador`**:
  - `ColecaoIdentificador` já está declarado no subdomínio proprietário em [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) (linhas `97–99`, `Aggregate Colecao`) e [tcghub/docs/comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) já possui `comunidade Downstream-Upstream adm` (e `dominio-comunidade/pom.xml` já depende de `tcghub-dominio-adm`).
  - Conforme a regra de `tcghub/AGENTS.md` (*"Um conceito que pertence a um subdomínio fica no módulo dele, mesmo que outros subdomínios o usem"*), `ColecaoIdentificador` **não** é duplicado em `comunidade`. Na Etapa 3 (`M2`), será criado **somente** o Value Object mínimo `com.cesar.tgchub.tcghub.dominio.adm.colecao.ColecaoIdentificador` (`extends ObjetoValorStringAbstrato implements IIdentificador`, `@NullMarked`, espelhando `AberturaIdentificador.java`) em `tcghub/dominio-adm`, sem implementar nenhuma funcionalidade pendente de Thiago Medeiros.
- **Qualidade D5 obrigatória**:
  - `@NullMarked` em `package-info.java` de todos os pacotes Java (validado via ErrorProne + NullAway `0.14.1`).
  - Zero modelo anêmico (invariantes e regras encapsuladas em `ColecaoPessoal`, `ItemColecaoPessoal`, `CotacaoReferencia`, `ProgressoColecao`, `Valuation`, `ResumoPublicoColecao`, `AvisoPosseColecao`).
  - Valores monetários e percentuais exclusivamente em `BigDecimal` (escala `2` para moeda e escala `1` com `RoundingMode.HALF_UP` para percentual de progresso, ex.: `50.0`).
  - Zero `@Transactional` manual em controladores `ui-backend` (`PostMappingTransactionAttributeSource` aplica transação automaticamente aos `@PostMapping`).

---

## 3. Contrato Oficial `https://optcgapi.com`, BFF REST & Desacoplamento `ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta`

### 3.1 Contrato Oficial `https://optcgapi.com`
As cartas pesquisadas no catálogo (`GET /catalogo`), armazenadas na coleção pessoal (`GET /pesquisa`) e usadas para resolução de coleção (`set_id` / `set_name`) espelham os endpoints `/api/sets/card/{card_set_id}/` e `/api/allSetCards/` da **One Piece TCG API (`https://optcgapi.com`)**:
- Campos canônicos preservados nos payloads JSON:
  - `card_set_id` (ex.: `"OP01-003"`, `"OP07-038"`, `"OP01-001"`)
  - `card_name` (ex.: `"Monkey.D.Luffy"`, `"Boa Hancock"`, `"Roronoa Zoro"`)
  - `set_id` (ex.: `"OP-01"`, `"OP-07"`)
  - `set_name` (ex.: `"Romance Dawn"`, `"500 Years in the Future"`)
  - `rarity` (ex.: `"L"`, `"SR"`, `"SEC"`, `"R"`, `"UC"`)
  - `card_color` (ex.: `"Red"`, `"Purple"`, `"Green"`, `"Blue"`, `"Yellow"`)
  - `card_type` (ex.: `"Leader"`, `"Character"`, `"Event"`, `"Stage"`)
  - `card_cost`, `card_power`, `sub_types`, `counter_amount`, `attribute`
  - `market_price`, `inventory_price` (`BigDecimal`)
  - `card_image_id`, `card_image` (com fallback SVG náutico offline no frontend quando indisponível)
- Padronização de idioma e condição (`IdiomaCarta` e `CondicaoCarta`):
  - `IdiomaCarta`: `PORTUGUES` (`"Português"`, aliases aceitos `"PT-BR"`, `"PT"`), `INGLES` (`"Inglês"`, `"EN"`), `JAPONES` (`"Japonês"`, `"JP"`).
  - `CondicaoCarta`: `MINT` (`"Mint"`, `"MT"`), `NEAR_MINT` (`"Near Mint"`, `"NM"`), `SLIGHTLY_PLAYED` (`"Slightly Played"`, `"SP"`), `MODERATELY_PLAYED` (`"Moderately Played"`, `"MP"`), `PLAYED` (`"Played"`, `"PL"`).

### 3.2 Desacoplamento Crítico: `ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta`
Atualmente, `ColecaoCartaConsultaInfra` (em `tcghub/infraestrutura/.../perfil/ColecaoCartaConsultaInfra.java`) retorna um `ACERVO_PADRAO` estático de 9 cartas para qualquer usuário e possui 4 consumidores:
1. `PerfilComunitarioServico` (`F001`): valida `usuarioPossuiCarta(usuario, carta)` ao fixar carta favorita.
2. `PerfilComunitarioVisibilidadeProxy` (`F001`): chama `listarCartasDisponiveis(usuario)` para compor `cartasColecaoDisponiveis` do proprietário.
3. `PerfilComunitarioControlador` (`F001`): chama `listarCartasDisponiveis` em `paraVisualizacaoRecurso` apenas para montar um mapa de metadados de `cartasFavoritas` já fixadas.
4. `AvaliacaoProdutoControlador` (`F003`): chama `listarCartasDisponiveis` em `listarCatalogo` e `resolverCartaRecurso` como catálogo global de cartas avaliáveis.

Na implementação de `R1` (`M2`), aplica-se a separação definitiva recomendada na Seção 5 de `docs/team-ricardo.md`:
- **Novo SPI `ICatalogoCartaConsulta`** (`com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal.spi.ICatalogoCartaConsulta`) + **`CatalogoCartaInfra`** (`infraestrutura`):
  - Métodos: `List<CartaColecaoResumo> listarCatalogoCartas()`, `Optional<CartaColecaoResumo> buscarCartaPorIdentificador(CartaIdentificador carta)`, `int contarCartasCatalogadasPorColecao(ColecaoIdentificador colecao)`, `List<ColecaoCatalogoResumo> listarColecoesCatalogadas()`.
  - Mantém integralmente as 9 cartas atuais do `ACERVO_PADRAO` na mesma ordem inicial (`OP01-001`, `OP01-016`, `OP01-006`, `OP01-025`, `OP01-047`, `OP01-120`, `OP05-119`, `OP02-013`, `OP03-123`) e acrescenta cartas necessárias para `R1` (como `OP01-003` Monkey.D.Luffy Líder, `OP07-038` Boa Hancock, `OP01-013` Sanji, `OP01-015` Tony Tony.Chopper).
  - Passa a atender `AvaliacaoProdutoControlador` (`F003`), o enriquecimento de `cartasFavoritas` em `PerfilComunitarioControlador` (`F001`) e a busca/auto-completar de cartas em `ColecaoPessoalControlador` (`R-P15`).
- **`IColecaoCartaConsulta` real (`ColecaoCartaConsultaInfra` refatorado em `infraestrutura`)**:
  - Recebe `IColecaoPessoalRepositorio` e `ICatalogoCartaConsulta`.
  - `usuarioPossuiCarta(usuario, carta)` verifica se `ColecaoPessoal` do `usuario` possui ao menos um item com `carta` e `quantidade > 0`.
  - `listarCartasDisponiveis(usuario)` consulta os itens reais da `ColecaoPessoal` do `usuario` (distintos por `CartaIdentificador`) e os enriquece com metadados de `ICatalogoCartaConsulta`, retornando `List.of()` caso a coleção esteja vazia.
  - Continua atendendo `PerfilComunitarioServico` e `PerfilComunitarioVisibilidadeProxy`, tornando os destaques do perfil 100% integrados à `Minha coleção` real.
- **Seeds idempotentes em `ComunidadeConfiguracao` e plano de adaptação de `ComunidadeControladoresTest`**:
  - `ComunidadeConfiguracao` passa a semear `CPE_COLECAO_PESSOAL` / `ICP_ITEM_COLECAO_PESSOAL` para `lucas` (`OP01-001`, `OP01-016`, `OP05-119`, `OP02-013`, `OP03-123`), `ricardo` (`OP01-025`, `OP01-001`, `OP07-038`), `u` (`OP01-001`) e cotações iniciais em `COT_COTACAO_REFERENCIA` alinhadas aos preços `optcgapi.com`, garantindo que os testes de `lucas` em `ComunidadeControladoresTest.java:126-175` e `AvaliacaoProdutoControladorTest` permaneçam 100% intactos e verdes.
  - **Adaptação explícita prevista para `M2` em `ComunidadeControladoresTest.java:90-94`**: como contas recém-cadastradas (caso de `"nami"` em `POST /backend/autenticacao/cadastro`) iniciam com `ColecaoPessoal` vazia (sem falsear inventário automático no cadastro), o teste `cadastroCriaContaRealEPerfilComunitarioAutomaticamenteERejeitaDuplicidades` deve ser atualizado na M2 para validar que `$.cartasColecaoDisponiveis` inicia vazio para `"nami"` e, após cadastrar `OP01-001` via `POST /backend/comunidade/colecao-pessoal/itens/incluir`, passa a exibir `OP01-001` em `$.cartasColecaoDisponiveis[0]`.

### 3.3 Contratos BFF REST (`ui-backend` ↔ `frontend`)

#### Autorizações em `AutenticacaoRecurso` (`GET /backend/autenticacao`)
Adicionar o campo `colecaoPessoal` (`ColecaoPessoalAutorizacoes`) ao `AutenticacaoRecurso` e populá-lo em `AutenticacaoControlador.recurso()`:
```json
"colecaoPessoal": {
  "incluir": true,
  "buscar": true,
  "alterar": true,
  "excluir": true,
  "alterarVisibilidade": true
}
```

#### Endpoints de `ColecaoPessoalControlador` (`/backend/comunidade/colecao-pessoal`)
| Método & Rota | Finalidade | Request / Query | Response JSON |
| :--- | :--- | :--- | :--- |
| `GET /pesquisa` | Visão completa do binder do usuário autenticado (`R-P16`) | Query opcional: `colecao`, `termo`, `idioma`, `condicao` | `ColecaoPessoalVisaoRecurso` (`usuario`, `resumoPublico`, `totalCartasDistintas`, `totalExemplares`, `progressos[]`, `valuation`, `itens[]`) |
| `GET /catalogo` | Catálogo pesquisável + cotações para modal `Adicionar Carta` (`R-P15`) | Query opcional: `termo`, `colecao` | `CatalogoColecaoRecurso` (`cartas[]` com campos `optcgapi.com`, `colecoes[]`, `idiomas[]`, `condicoes[]`, `cotacoes[]`) |
| `GET /perfil/{usuarioId}/resumo` | Resumo público autorizado de colecionador (`RN006`) | Path `usuarioId` | `ResumoPublicoColecaoRecurso` (`usuario`, `visivel`, `resumoPublico`, `progressos[]`, `valuation` — **zero** `itens` ou `observacoes`) |
| `GET /posse/{cartaId}` | Consulta de exemplares possuídos para aviso na Wishlist (`RN007`) | Path `cartaId` | `AvisoPosseColecaoRecurso` (`cartaId`, `totalExemplares`, `possuiExemplares`, `mensagem`) |
| `POST /itens/incluir` | Cadastrar ou consolidar carta na coleção (`RN001`, `RN002`, `RN003`) | `{ "cartaId": "OP07-038", "idioma": "Português", "condicao": "Near Mint", "quantidade": 1, "observacoes": "..." }` | `200 OK` com `ColecaoPessoalVisaoRecurso` atualizado (ou `422` se `quantidade <= 0`) |
| `POST /itens/alterar` | Alterar quantidade/observações (`quantidade == 0` remove) (`RN001`, `RN002`) | `{ "cartaId": "OP07-038", "idioma": "Português", "condicao": "Near Mint", "quantidade": 0, "observacoes": "..." }` | `200 OK` com `ColecaoPessoalVisaoRecurso` atualizado (ou `422` se `quantidade < 0`) |
| `POST /itens/excluir` | Remover item específico da coleção (`RN001`) | `{ "cartaId": "OP07-038", "idioma": "Português", "condicao": "Near Mint" }` | `200 OK` com `ColecaoPessoalVisaoRecurso` atualizado |
| `POST /visibilidade` | Alternar `resumoPublico` (`RN006`) | `{ "resumoPublico": true }` | `200 OK` com `ColecaoPessoalVisaoRecurso` atualizado |

- Estrutura de `valuation` no JSON:
  ```json
  "valuation": {
    "valorEstimado": 180.00,
    "parcial": true,
    "itensSemCotacao": [
      { "cartaId": "OP01-015", "card_name": "Tony Tony.Chopper", "idioma": "Inglês", "condicao": "Mint", "quantidade": 1 }
    ]
  }
  ```
- Estrutura de cada item em `itens[]`:
  Inclui `cartaId`, `idioma`, `condicao`, `quantidade`, `observacoes`, `valorReferencia` (`BigDecimal` nullable), `subtotal` (`BigDecimal` nullable), `possuiCotacao` (`boolean`), `criadoEm`, `atualizadoEm` e todos os campos canônicos `optcgapi.com` (`card_set_id`, `card_name`, `set_id`, `set_name`, `rarity`, `card_color`, `card_type`, `card_cost`, `card_power`, `sub_types`, `counter_amount`, `attribute`, `market_price`, `inventory_price`, `card_image_id`, `card_image`).

---

## 4. Inventário Completo por Módulo

> Todos os pacotes Java novos deverão declarar `package-info.java` com `@NullMarked`, programação defensiva estrita (`Objects.requireNonNull`, `Validate.*`, `Optional` no domínio, `@Nullable` somente em JPA/JPQL/DTOs REST), zero Spring em `dominio-*` e zero `@Transactional` manual em `ui-backend`.

### 4.1 `tcghub/dominio-adm`
- **`com.cesar.tgchub.tcghub.dominio.adm.colecao`** (`@NullMarked`):
  - `ColecaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador` (VO mínimo correspondente à declaração em `tcghub/docs/adm/projeto.cml:97-99`, sem implementar funcionalidades administrativas de Thiago).

### 4.2 `tcghub/dominio-comunidade`
- **`com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal`** (+ `.spi`, `@NullMarked`):
  - **Enums / VOs**: `ColecaoPessoalIdentificador`, `CotacaoReferenciaIdentificador`, `IdiomaCarta`, `CondicaoCarta`, `ItemColecaoPessoal`, `Valuation`, `ProgressoColecao`, `ResumoPublicoColecao`, `AvisoPosseColecao`, `ColecaoCatalogoResumo`.
  - **Entidades raiz**:
    - `ColecaoPessoal implements IAgregado<ColecaoPessoalIdentificador>` (`usuario`, `resumoPublico` default `false`, `itens`, `criadoEm`, `atualizadoEm`; métodos `adicionarCarta`, `alterarItem`, `removerCarta`, `alterarVisibilidade`, `contarExemplares`, `contarCartasDistintas`).
    - `CotacaoReferencia implements IAgregado<CotacaoReferenciaIdentificador>` (`carta`, `idioma`, `condicao`, `valorReferencia` em `BigDecimal`, `atualizadoEm`; método `atualizarValor`).
  - **Autorizações**: `ColecaoPessoalAutorizacoes`, `CotacaoReferenciaAutorizacoes`.
  - **SPIs (`.spi`)**:
    - `IColecaoPessoalRepositorio extends IAgregadoRepositorio<ColecaoPessoalIdentificador, ColecaoPessoal>` (`existePorUsuario`, `buscarPorUsuario`)
    - `ICotacaoReferenciaRepositorio extends IAgregadoRepositorio<CotacaoReferenciaIdentificador, CotacaoReferencia>` (`existePorChave`, `buscarPorChave`, `listarTodas`)
    - `ICatalogoCartaConsulta` (`listarCatalogoCartas`, `buscarCartaPorIdentificador`, `contarCartasCatalogadasPorColecao`, `listarColecoesCatalogadas`)
    - `IColecaoPessoalObserver` (`aoAtualizarCotacao`, `aoAlterarAcervo`)
  - **Serviços e Observer**:
    - `ColecaoPessoalObserver implements IColecaoPessoalObserver` (padrão GoF **`Observer`** exclusivo de Ricardo; sem Spring).
    - `CotacaoReferenciaServico extends AgregadoServicoAbstrato<...>` (dispara `observer.aoAtualizarCotacao(...)`).
    - `ColecaoPessoalServico extends AgregadoServicoAbstrato<...>` (todas as operações de escrita, progresso, valuation, resumo público e aviso de posse, notificando `observer.aoAlterarAcervo(...)`).
- **BDD (`src/test/java/.../colecaopessoal/MinhaColecaoStepDefinitions.java`)**:
  - Implementação dos **50 steps** (`11` `@Dado`, `19` `@Quando`, `20` `@Entao`, cobrindo `61` linhas Gherkin) conectando aos serviços reais de domínio com repositórios/catálogo em memória ou Mockito, eliminando 100% dos `PendingException`.

### 4.3 `tcghub/aplicacao`
- **`com.cesar.tgchub.tcghub.aplicacao.comunidade.colecaopessoal`** (+ `.spi`, `@NullMarked`):
  - `ColecaoPessoalProjecao`, `ItemColecaoPessoalProjecao`, `CotacaoReferenciaProjecao`, `ColecaoPessoalOrdenacao`, `ColecaoPessoalConsulta`, `IColecaoPessoalAplicacaoRepositorio`, `ColecaoPessoalAplicacaoServico`.

### 4.4 `tcghub/infraestrutura`
- **`com.cesar.tgchub.tcghub.infraestrutura.comunidade.colecaopessoal`** (`@NullMarked`):
  - `ColecaoPessoalJpa` (`CPE_COLECAO_PESSOAL`), `ItemColecaoPessoalJpa` (`ICP_ITEM_COLECAO_PESSOAL`, FK `CPE_ID` e índice `ICP_INDICE`, unique `(CPE_ID, ICP_INDICE)` e `(CPE_ID, ICP_CARTA_ID, ICP_IDIOMA, ICP_CONDICAO)`), `CotacaoReferenciaJpa` (`COT_COTACAO_REFERENCIA`, unique `(COT_CARTA_ID, COT_IDIOMA, COT_CONDICAO)`).
  - `IColecaoPessoalRepositorioJpa`, `ICotacaoReferenciaRepositorioJpa`, `ColecaoPessoalRepositorio`, `CotacaoReferenciaRepositorio`, `ColecaoPessoalAplicacaoRepositorio`.
  - `CatalogoCartaInfra implements ICatalogoCartaConsulta`.
- **`com.cesar.tgchub.tcghub.infraestrutura.comunidade.perfil`**:
  - Refatoração de `ColecaoCartaConsultaInfra implements IColecaoCartaConsulta` para consultar `IColecaoPessoalRepositorio` + `ICatalogoCartaConsulta` (em vez de devolver `ACERVO_PADRAO` estático).
- **`ComunidadeInfraConfiguracao`**: registra `@Bean ICatalogoCartaConsulta` e `@Bean IColecaoCartaConsulta` real.

### 4.5 `tcghub/ui-backend`
- `ColecaoPessoalControlador` (`@RestController @RequestMapping(Backend.PREFIXO + "comunidade/colecao-pessoal")`).
- `AutenticacaoRecurso` + `AutenticacaoControlador`: expor `colecaoPessoal`.
- `AvaliacaoProdutoControlador` e `PerfilComunitarioControlador`: migrar consulta de metadados globais de catálogo para `ICatalogoCartaConsulta`.
- `ComunidadeConfiguracao`: beans de `ColecaoPessoalObserver`, `ColecaoPessoalServico`, `CotacaoReferenciaServico` + seeds idempotentes de `ColecaoPessoal` (`lucas`, `ricardo`, `u`) e `CotacaoReferencia`.

### 4.6 `/frontend/` (Standalone — React 19 + Vite + Tailwind CSS v4 Stitch + TanStack Query + Zustand)
- **Store Zustand (`frontend/src/stores/collectionUiStore.ts`)** — estado efêmero de UI apenas:
  - `modalAdicionarAberto`, `itemEmEdicao`, `termoBuscaBinder`, `colecaoFiltro`, `idiomaFiltro`, `condicaoFiltro`, `termoBuscaModal`, `feedbackRecente` e ações + `resetarEstadoUi()`.
- **Feature `frontend/src/features/community/collection/`**:
  - `types/collection.types.ts`
  - `api/collectionApi.ts` e `api/collectionQueries.ts` (`queryOptions`, loader `carregarMinhaColecao`, `useMutation` invalidando `['comunidade', 'colecao-pessoal']` e `['comunidade', 'perfil-comunitario']` para refletir mudanças do binder nos destaques de `F001`).
  - `components/AddCollectionCardModal.tsx` (**`R-P15`** — modal 2 colunas com busca + `Auto-completar`, select `Coleção`, `Carta`, faixa readonly `Código/Raridade/Cor/Tipo`, `Idioma`, `Condição`, stepper `Qtd`, pílula `Cotação Média` ou `"Sem cotação"`, `Observações`, painel `PRÉ-VISUALIZAÇÃO • Ao Vivo`, aviso de consolidação `RN003`, botões `Cancelar` e `+ Adicionar à Coleção` / `Salvar Alterações`).
  - `components/CollectionProgressCards.tsx` (grid 3 colunas de progresso por coleção `RN004` + valuation por coleção e alerta explícito de valuation parcial `RN005`).
  - `components/CollectionBinderGrid.tsx` (grid 4 colunas `Cards Recentes no Binder` com badges de raridade, condição/idioma, `RECÉM-ADICIONADO`, stepper inline `- Qtd +` removendo ao chegar em `0` `RN002`, botões Editar/Remover e badge `Sem cotação` `RN005`).
  - `components/CollectionSummaryProfileCard.tsx` (card de resumo público para `ProfilePage.tsx`, exibindo apenas progresso + valuation quando `resumoPublico === true`, respeitando `RN006`).
  - `pages/MyCollectionPage.tsx` (**`R-P16`** — rota `/comunidade/colecao`, banner de feedback dispensável, header com toggle `Resumo no Perfil Público` `RN006` e CTA `+ Adicionar Carta`, estados de vazio, carregamento e erro via `#tcg-toast`).
- **Rotas, Navegação e Perfil**:
  - `frontend/src/features/community/profile/stores/useProfileUiStore.ts`: adicionar `'minha-colecao'` em `AbaComunidade`.
  - `frontend/src/components/layout/CommunitySubNav.tsx`: apontar a pílula `Minha Coleção` (linhas `61–68`) para `/comunidade/colecao` com `abaAtiva === 'minha-colecao'`.
  - `frontend/src/components/layout/HeaderNavbar.tsx`: adicionar link `Minha Coleção` no drawer mobile (`lg:hidden`).
  - `frontend/src/routes/index.tsx`: registrar rota lazy `/comunidade/colecao` e redirect legado `/comunidade/colecao-pessoal/pesquisa` → `/comunidade/colecao`.
  - `frontend/src/features/community/profile/pages/ProfilePage.tsx`: renderizar `CollectionSummaryProfileCard`.

---

## 5. Plano de Testes e Critérios de Aceite

1. **Testes BDD (`dominio-comunidade`)**:
   - `minha-colecao.feature`: **`9/9` cenários passando** (`0` falhas/erros/skipped, `0` `PendingException` em `MinhaColecaoStepDefinitions.java`).
   - Regressão completa de Lucas: **`92/92` cenários reais verdes** (`perfil-e-amigos.feature` `26/26`, `decks-favoritos.feature` `15/15`, `abertura.feature` `19/19`, `abertura-preferida.feature` `16/16`, `avaliacao-de-cartas.feature` `16/16`).
   - Dry-run global Cucumber (`dominio-adm,dominio-comunidade,dominio-loja`): 100% verde (`BUILD SUCCESS`).
2. **Testes JPA (`infraestrutura`)**:
   - `@DataJpaTest` em `ColecaoPessoalRepositorioTest`, `CotacaoReferenciaRepositorioTest` e `ColecaoPessoalAplicacaoRepositorioTest`: unicidade `(CPE_ID, ICP_INDICE)`, `(CPE_ID, ICP_CARTA_ID, ICP_IDIOMA, ICP_CONDICAO)`, `(COT_CARTA_ID, COT_IDIOMA, COT_CONDICAO)`, `ColecaoCartaConsultaInfra` real.
3. **Testes REST BFF (`ui-backend`)**:
   - `ColecaoPessoalControladorTest` cobrindo cadastro, consolidação, alteração, remoção automática ao zerar, rejeição de `<= 0` / `< 0`, progresso distinto, valuation completo vs. parcial, visibilidade pública sem vazar itens/observações, consulta de posse para wishlist e `AutenticacaoRecurso.colecaoPessoal`.
   - `AvaliacaoProdutoControladorTest` e `ComunidadeControladoresTest` 100% verdes (com a adaptação planejada da conta `"nami"` em `ComunidadeControladoresTest.java:90-94`).
4. **Testes e Build Frontend (`/frontend/`)**:
   - `collectionUiStore.test.ts`, `MyCollectionPage.test.tsx`, `AddCollectionCardModal.test.tsx`; `pnpm test` e `pnpm build` finalizando com código `0`.
5. **Smoke Test Docker Compose + Vite**:
   - Subir backend + PostgreSQL em `tcghub/compose.yaml` e Vite (`:5173`), validar persistência real em PostgreSQL e fluxo ponta a ponta de `/comunidade/colecao` sem executar `docker compose down`.

---

## 6. Estratégia de Commits Incrementais (Conventional Commits em Inglês)

Sem `git push` e sem incluir `.env`, `target/` ou `node_modules/`:
1. *(Etapa 1 — Planejamento)* `docs(plan): add R1 Minha Colecao spec, CML/DBML models, prototypes, and technical plan`
2. *(Etapa 2 — Auditoria Planejamento)* `docs(reports): add R1 planning audit report and AI interaction log`
3. *(Etapa 3 — Implementação)*:
   - `feat(adm): add minimal ColecaoIdentificador value object for R1`
   - `feat(comunidade): implement R1 ColecaoPessoal, CotacaoReferencia, and ColecaoPessoalObserver`
   - `test(bdd): automate R1 Minha Colecao Cucumber StepDefinitions`
   - `feat(aplicacao): add CQRS projections and queries for R1 Minha Colecao`
   - `feat(infraestrutura): add JPA persistence and real IColecaoCartaConsulta adapter for R1`
   - `feat(ui-backend): add ColecaoPessoalControlador REST endpoints, auth flags, and seed data`
   - `feat(frontend): implement R1 Minha Colecao Stitch page, add card modal, and profile summary`
4. *(Etapas 4/5 — QA e Auditoria Final)* `docs(reports): add R1 final audit report and AI interaction log`
