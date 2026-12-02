# Plano Técnico de Implementação — Etapa R3: `F002 — Recomendação de cartas` (`loja`)

> [!IMPORTANT]
> Este plano consolida a arquitetura, a matriz de rastreabilidade 100%, a especificação matemática do motor de compatibilidade, a trava rígida GoF (`Observer` exclusivo), a prova de grafo acíclico, o contrato `https://optcgapi.com`, os contratos BFF REST/JSON, a arquitetura React Stitch (`R-P10`), a ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` em `LojaInfraConfiguracao` e a estratégia de testes e commits da funcionalidade **`R3 — Recomendação de cartas`** (`loja / F002`), em estrita conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md), [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) e [docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx).
> **Restrição das Etapas 1 e 2:** Nenhuma linha de código Java, migração SQL ou React/TypeScript deve ser criada ou alterada antes da validação do `Supervisor` (Etapa 2) e da aprovação de prosseguimento.

---

## 1. Escopo, Trava GoF, Grafo Acíclico e Padrões D5

### 1.1 Escopo Estrito de `R3 — Recomendação de cartas`
- **Incluído em `R3` (`loja / F002`):**
  - **7 Requisitos Funcionais (`RF001`–`RF007`):**
    - `RF001` — CRUD de Preferências Personalizadas (`PreferenciasUsuario` — `RN002`);
    - `RF002` — Perfil de Consumo Histórico e Atualização Reativa Idempotente (`PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `RecomendacaoPerfilObserver` — `RN001`, `RN007`);
    - `RF003` — Motor de Pontuação de Compatibilidade (`RecomendacaoServico` — `RN003`);
    - `RF004` — Penalização Fixa de Cartas Já Compradas (`-0,10` com piso `0,00` — `RN004`);
    - `RF005` — Filtro de Disponibilidade Ativa (`disponivel > 0`) e Revalidação ao Adicionar ao Carrinho (`RN005`);
    - `RF006` — Fallback Manual e Aba `Populares` (`CartaPopular` ordenada por `posicao` ascendente — `RN006`);
    - `RF007` — BFF REST (`/backend/loja/recomendacoes/**` + `AutenticacaoRecurso`) e Interface React Stitch (`R-P10` em `/loja/recomendacoes`).
  - **7 Regras de Negócio (`RN001`–`RN007`)**, **10 cenários BDD** (`56` métodos de passo — `25` `@Dado`, `10` `@Quando`, `21` `@Entao` — em [RecomendacaoDeCartasStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/recomendacao/RecomendacaoDeCartasStepDefinitions.java)), **8 novas tabelas DBML (`PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`)** totalizando **33 prefixos únicos no monorepo** e **1 protótipo oficial (`R-P10` — Aba de recomendações)**.
- **Explicitamente fora de escopo:**
  - Sinais de **`Compatíveis com seu Deck`** e sinais de **`Wishlist` / `"Tenho Interesse"`** (proibidos nesta versão conforme `TCGHub_Funcionalidades_Ricardo.docx`);
  - **`R4 — Wishlist`** (`wishlist.feature`, `WishlistStepDefinitions.java`, botão stub `Wishlist` no header);
  - **Produtos selados não-carta** (`TipoProdutoLoja.BOOSTER_BOX` e `TipoProdutoLoja.DECK` sem `cartaId`, filtrados via `ProdutoLoja.pertenceCarta()`);
  - **Entregas preservadas:** `92/92` cenários BDD de Lucas Menezes, `9/9` de `R1 — Minha coleção`, `21/21` de `R2 — Comprar produto` e o espaço reservado de Thiago Medeiros (`adm`).

### 1.2 Trava Rígida de Padrões GoF (`Observer` Exclusivo)
- **Padrão GoF exclusivo de Ricardo Freitas (`Observer`):**
  1. **`IPedidoEventoObserver` / `PedidoEventoObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.compra`): sujeito publicador de eventos de pedido (`aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`, `aoReembolsarPedido`).
  2. **`RecomendacaoPerfilObserver`** (`com.cesar.tgchub.tcghub.dominio.loja.recomendacao`): implementa `IPedidoEventoObserver` e é injetado no `PedidoEventoObserver` por meio de `@Bean` em `LojaInfraConfiguracao` (`infraestrutura.loja`), reagindo a pagamentos aprovados (`PAGO`) e reembolsos confirmados com idempotência estrita (`EPR_EVENTO_PERFIL_RECOMENDACAO`), sem alterar `CompraServico`, `Pedido` ou qualquer pacote de Lucas Menezes.
- **Proibições absolutas da Trava GoF:**
  - **ZERO `Proxy`** em qualquer classe criada ou alterada por Ricardo Freitas (`dominio-loja`, `aplicacao.loja`, `infraestrutura.loja`, `ui.backend.loja`).
  - **ZERO `Observer`** nos pacotes de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`).
  - **`Template Method`** permanece restrito às superclasses transversais do framework **D5** (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`).

### 1.3 Prova de Grafo Acíclico e Regras D5 / `@NullMarked`
- **Grafo acíclico oficial:** `loja → comunidade → adm → compartilhado`.
  - Em `ContextMap` (`tcghub/docs/loja/projeto.cml`): `loja Downstream-Upstream {compartilhado, adm, comunidade}`.
  - Em Maven (`tcghub/dominio-loja/pom.xml`): `tcghub-dominio-loja` já depende unidirecionalmente de `tcghub-dominio-compartilhado`, `tcghub-dominio-adm` (`ColecaoIdentificador`) e `tcghub-dominio-comunidade` (`CartaIdentificador`). Nenhum módulo upstream (`dominio-comunidade`, `dominio-adm`, `dominio-compartilhado`) depende de `tcghub-dominio-loja`.
- **Qualidade D5 obrigatória:**
  - `@NullMarked` em `package-info.java` de todos os novos pacotes Java (`dominio.loja.recomendacao`, `dominio.loja.recomendacao.spi`, `aplicacao.loja.recomendacao`, `aplicacao.loja.recomendacao.spi`, `infraestrutura.loja.recomendacao`, `ui.backend.loja.recomendacao`).
  - **ZERO anotações Spring** nos módulos `dominio-*`.
  - **ZERO `@Transactional` manual** em controladores `ui-backend` (`PostMappingTransactionAttributeSource` gerencia transações em `@PostMapping`; para exclusão via `DELETE` ou atualização via `PUT` em REST, encaminhar via serviço com `TransactionTemplate` ou expor também `POST .../preferencias` e `POST .../preferencias/excluir`).
  - **ZERO modelo anêmico:** invariantes de `FaixaPreco` (`0 <= minimo <= maximo`), mutações de coleções/cores/tipos/raridades em `PreferenciasUsuario`, controle líquido de quantidade em `PerfilConsumoCarta`, cálculo de compatibilidade em `RecomendacaoServico` e idempotência em `RecomendacaoPerfilObserver`.
  - **Precisão decimal (`BigDecimal`):** escala `4` (`RoundingMode.HALF_UP`) nos cálculos intermediários de `H`, `P` e `S_bruto`; escala `2` (`RoundingMode.HALF_UP`) nos valores monetários (`precoMinimo`, `precoMaximo`, `precoUnitario`, `precoAtual`) e nas pontuações finais (`pontuacao`, `pontuacaoHistorico`, `pontuacaoPreferencias`).
  - **Persistência JPA com listas `@OneToMany`:** `PreferenciasUsuarioRepositorio` (com 4 coleções filhas ordenadas: `PCO_`, `PCR_`, `PTC_`, `PRR_`) deve seguir o padrão validado de `R1`/`R2` injetando `PlatformTransactionManager` (`TransactionTemplate`) e executando `existente.getColecoes().clear(); ...; repositorioJpa.flush();` antes de repovoar os filhos com `*_INDICE` único, evitando violações de índice único durante o flush do Hibernate.
  - **Consultas de agregado único:** `buscarPor*` nos repositórios nunca retorna `Optional`; lança `AgregadoInexistenteExcecao` (precedida por `existePor*` quando a existência for opcional).

---

## 2. Matriz de Rastreabilidade Rigorosa (100%)

Todas as **7 Regras de Negócio (`RN001`–`RN007`)**, os **7 Requisitos Funcionais (`RF001`–`RF007`)**, os **10 Cenários BDD** de [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) (`56` métodos de passo em [RecomendacaoDeCartasStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/recomendacao/RecomendacaoDeCartasStepDefinitions.java), linhas `10–288`), todos os agregados/serviços/observer de [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), todas as **8 novas tabelas** de [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) e o protótipo **`R-P10`** estão rastreados 1:1 abaixo:

| Regra / RF (`F002.md`) | Cenários BDD (`recomendacao-de-cartas.feature` — 10 cenários, linhas exatas) e `RecomendacaoDeCartasStepDefinitions.java` | Modelo CML (`tcghub/docs/loja/projeto.cml`) | Modelo DBML (`tcghub/docs/loja/projeto.dbml`) | Protótipo (`R-P10`) & Frontend (`/loja/recomendacoes`) |
| :--- | :--- | :--- | :--- | :--- |
| **`RN001` / `RF002` — Construção do perfil de consumo** | **Cenário 4** (`42–51`): Histórico pago com coleção `OP-01`, cor `Vermelho`, tipo `Character`, raridade `SR`, faixa `20.00–60.00` (step `95–98`)<br>**Cenário 10** (`95–107`): Pedido `PENDENTE` ignorado vs. `PAGO` contabilizado com quantidade (steps `235–263`) | `PerfilConsumoCarta`, `PerfilConsumoCartaRepository`, `RecomendacaoPerfilObserver` | `PCC_PERFIL_CONSUMO_CARTA` (`PCC_COLECAO_ID`, `PCC_COR`, `PCC_TIPO_CARTA`, `PCC_RARIDADE`, `PCC_PRECO_UNITARIO`, `PCC_QUANTIDADE_LIQUIDA`) | Cards de Insights no topo de `R-P10` (`Coleção Favorita`, `Categoria Mais Comprada`, `Faixa de Preço Preferida`) |
| **`RN002` / `RF001` — CRUD de preferências personalizadas e validação de faixa de preço** | **Cenário 1** (`13–20`): Cadastrar, consultar, alterar e remover preferências (`OP-01`/`OP-02`, `Vermelho`/`Verde`, `Leader`/`Character`, `SR`/`SEC`, `10.00–80.00` → `20.00–100.00` → remoção; steps `15–48`)<br>**Cenário 2** (`22–27`): Rejeitar faixa `-5.00–50.00` e `100.00–50.00` (steps `50–58`) | `PreferenciasUsuario`, `FaixaPreco`, `CorId`, `TipoCartaId`, `RaridadeId`, `PreferenciasUsuarioRepository` (`existePorUsuario`, `buscarPorUsuario`), `PreferenciasUsuarioServico` (`consultarOuInstanciar`, `salvar`, `remover`) | `PRE_PREFERENCIAS_USUARIO`, `PCO_PREFERENCIA_COLECAO`, `PCR_PREFERENCIA_COR`, `PTC_PREFERENCIA_TIPO`, `PRR_PREFERENCIA_RARIDADE` | Modal `Personalizar Recomendações` (`PreferencesModal.tsx`) com multi-seleção e validação `422` (`0 <= min <= max`) + limpeza completa |
| **`RN003` / `RF003` — Pontuação combinada `0.40*H + 0.60*P`, pesos `30/25/15/15/15`, 100% fonte única, sem penalizar omissões, teto `25%` multicoloridas, unicidade por `Carta`** | **Cenário 4** (`42–51`): `40%` `H` + `60%` `P`, pesos `30/25/15/15/15`, omissões não reduzem `P`, `Carta A > Carta B` (steps `95–123`)<br>**Cenário 5** (`53–58`): Fonte única (`P` = `100%`) → pontuação máxima `1.00` para `Carta Ideal` (steps `125–143`)<br>**Cenário 6** (`60–67`): `Carta Multi` (`Near Mint` `50.00` + `Played` `35.00`) exibida 1 única vez (steps `145–168`)<br>**Cenário 8** (`76–80`): `Luffy Multicolor` (`Vermelho` + `Verde`) com contribuição de cor limitada a `25%` (`0.25`) (steps `195–208`) | `RecomendacaoServico.{calcularCompatibilidade, recomendar}`, `Recomendacao`, `ResultadoRecomendacao`, `ProdutoLoja.pertenceCarta()` | `PCC_`, `PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `PRD_PRODUTO` (`PRD_CARTA_ID`, `PRD_TIPO_PRODUTO = CARTA_AVULSA`) | Aba `Para Você`, ordenação por compatibilidade (`RELEVANCIA`), selo `% Match`, popover/detalhe `Por quê?` (`ScoreBreakdownPopover.tsx`) e variante eleita única por carta |
| **`RN004` / `RF004` — Penalização fixa de cartas já compradas (`-0.10`, piso `0.00`)** | **Cenário 9** (`84–91`): `Carta Comprada Fraca` (`3` unid., bruto `0.05` → final `0.00`), `Carta Comprada Forte` (`0.80` → `0.70` abaixo de `Carta Nova` `0.80`) (steps `210–233`) | `RecomendacaoServico.recomendar`, `Recomendacao.jaComprada`, `PerfilConsumoCarta` | `PCC_PERFIL_CONSUMO_CARTA` (`PCC_QUANTIDADE_LIQUIDA > 0`) | Badge informativo `Já adquirida (-10% no score)` e explicação transparente no detalhamento `Por quê?` |
| **`RN005` / `RF005` — Disponibilidade ativa `disponivel > 0` e revalidação ao adicionar ao carrinho** | **Cenário 3** (`31–38`): `Carta Pop 2` sem estoque omitida (steps `70–74, 90–93`)<br>**Cenário 6** (`60–67`): `Carta Esgotada` (`total=2, reservado=2`) e `Carta Inativa` (`ativo=false, disponivel=10`) omitidas (steps `155–163, 170–173`)<br>**Cenário 7** (`69–74`): Rejeição ao adicionar `Carta Disputada` cuja última unidade foi comprada por terceiro (steps `175–193`) | `DisponibilidadeProduto.quantidadeDisponivel()`, `ProdutoLoja` (`ativo && pertenceCarta()`), `CarrinhoServico.adicionarProduto` | `PRD_PRODUTO`, `EST_DISPONIBILIDADE_PRODUTO`, `RES_RESERVA_ESTOQUE`, `CAR_CARRINHO`, `ICA_ITEM_CARRINHO` | Exibição exclusiva de cartas com estoque disponível e botão `Adicionar` (`POST /backend/loja/carrinho/itens/incluir`) tratando `422` quando esgotar |
| **`RN006` / `RF006` — Fallback manual (`CartaPopular`) e 100% fonte única** | **Cenário 3** (`31–38`): Sem histórico e sem preferências → lista manual ordenada (`pos 1`: `Carta Pop 1`, `pos 2`: omitida, `pos 3`: `Carta Pop 3`) (steps `60–93`)<br>**Cenário 5** (`53–58`): Fonte única (`P` = `100%`) sem acionar fallback (steps `125–143`) | `CartaPopular`, `CartaPopularRepository.listarAtivasOrdenadas()`, `RecomendacaoServico.{recomendarPopulares, listarPopulares}` | `CPO_CARTA_POPULAR` (`CPO_CARTA_ID`, `CPO_POSICAO`, `CPO_ATIVO`) | Modo fallback automático em `Para Você` (com banner explicativo) + aba independente `Populares` |
| **`RN007` / `RF002` — Atualização e reversão idempotente via `Observer`** | **Cenário 10** (`95–107`): `ped-1` `PENDENTE` (`0`), `evt-pag-1` (`2`), reenvio `evt-pag-1` (`2`), `evt-reemb-1` de `1` unid. (`1`), reenvio `evt-reemb-1` (`1`) (steps `235–288`) | `RecomendacaoPerfilObserver` (`IPedidoEventoObserver`), `PedidoEventoObserver`, `EventoPerfilRecomendacao`, `EventoPerfilRecomendacaoRepository` | `EPR_EVENTO_PERFIL_RECOMENDACAO` (`EPR_EVENTO_ID` unique), `PCC_PERFIL_CONSUMO_CARTA` | Atualização automática pós-pagamento/reembolso e invalidação das queries `['loja', 'recomendacoes']` no frontend |
| **`RF007` — BFF REST + `AutenticacaoRecurso` + Interface Stitch `R-P10`** | Integração ponta a ponta dos cenários `1–10` via BFF `/backend/loja/recomendacoes/**` e rota `/loja/recomendacoes` | `PreferenciasUsuarioServico`, `RecomendacaoServico`, `RecomendacaoPerfilObserver` | Todas as `8` tabelas R3 + tabelas R2 de catálogo/estoque/carrinho/pedido | `R-P10` (`RecommendationsPage.tsx`, `HeaderNavbar.tsx`, `StoreCatalogPage.tsx`, `authApi.ts`) |

---

## 3. Especificação Matemática Exata do Motor de Compatibilidade (`RecomendacaoServico`)

### 3.1 Seleção de Fontes e Fórmula Principal (`RN003`, `RN006`)
Sejam para um usuário autenticado `u`:
- `hasH = true` se existe ao menos um registro em `PCC_PERFIL_CONSUMO_CARTA` para `u` com `quantidadeLiquida > 0`.
- `hasP = true` se existe `PreferenciasUsuario` para `u` com pelo menos um critério informado (`!colecoes.isEmpty() || !cores.isEmpty() || !tipos.isEmpty() || !raridades.isEmpty() || faixaPreco.isPresent()`).

1. **Sem histórico e sem preferências (`!hasH && !hasP`):**
   - `fonte = "POPULARES"`; não calcula `H`/`P` e retorna as cartas de `CartaPopularRepository.listarAtivasOrdenadas()` (`ativo == true`, `posicao` crescente) que possuam variante ativa elegível (`RN005`).
2. **Com histórico e preferências (`hasH && hasP`):**
   - `fonte = "COMBINADO"` e `S_bruto = 0,40 * H + 0,60 * P`.
3. **Apenas histórico (`hasH && !hasP`):**
   - `fonte = "HISTORICO"` e `S_bruto = H` (`100%` do peso para histórico).
4. **Apenas preferências (`!hasH && hasP`):**
   - `fonte = "PREFERENCIAS"` e `S_bruto = P` (`100%` do peso para preferências).

### 3.2 Pesos por Atributo e Cálculo de `P` e `H` (`30 / 25 / 15 / 15 / 15`)
Pesos oficiais dos 5 critérios:
- `w_colecao = 0,30`
- `w_cor = 0,25`
- `w_tipo = 0,15`
- `w_raridade = 0,15`
- `w_preco = 0,15`

#### Cálculo de `P` (Preferências Explícitas — Normalização sem Penalizar Omissões)
- Considera apenas o subconjunto `A_P` de atributos efetivamente informados pelo usuário em `PreferenciasUsuario`.
- `denominadorP = SUM(w_a para a em A_P)`.
- Para cada atributo `a` em `A_P` e variante candidata `v`:
  - **`colecao`, `tipo`, `raridade` (semântica `OU`):** `match_P(a) = 1,00` se o atributo de `v` pertence ao conjunto selecionado (comparação normalizada case-insensitive / trim), caso contrário `0,00`.
  - **`cor` (semântica `OU` + teto `25%` para multicoloridas):** dividir `v.cor` pelos separadores `[/,;]+` e normalizar cada token com `FiltroCatalogoLoja.normalizarCor(token)` (ex.: `"Vermelho/Verde"` ou `"Red/Green"` → `{"vermelho", "verde"}`). Se a interseção entre as cores normalizadas de `v` e as cores preferidas normalizadas for não-vazia, `match_P(cor) = 1,00` (uma única vez, **nunca** multiplicando pelo número de cores coincidentes); caso contrário `0,00`. Logo `w_cor * match_P(cor) <= 0,25` sempre.
  - **`preco`:** `match_P(preco) = 1,00` se `faixa.minimo <= v.precoAtual <= faixa.maximo`, caso contrário `0,00`.
- `P = SUM(w_a * match_P(a)) / denominadorP` (escala `4`, `RoundingMode.HALF_UP`).

#### Cálculo de `H` (Perfil de Consumo Histórico Ponderado por Quantidade)
- Considerar apenas linhas `PCC_PERFIL_CONSUMO_CARTA` do usuário com `quantidadeLiquida > 0`. Seja `Q_total = SUM(quantidadeLiquida)`.
- Para cada atributo categórico `a` presente no histórico (ao menos uma linha com valor não nulo/não vazio):
  - Para `colecao`, `tipo`, `raridade`: `freq(a, val) = SUM(quantidadeLiquida onde PCC.a == val) / Q_total`, e `match_H(a) = freq(a, v.a)` (limitado a `1,00`).
  - Para `cor` (multicoloridas sem inflação): extrair tokens distintos normalizados por registro `PCC`; para cada token `t`, `freq(cor, t) = MIN(1,00, SUM(quantidadeLiquida dos itens que contêm t) / Q_total)`. Para a candidata `v`, `match_H(cor) = MAX(freq(cor, t) para t em tokens(v.cor))` em `[0,00, 1,00]`, garantindo que `w_cor * match_H(cor) <= 0,25`.
- Para `preco`: sejam `minHist = MIN(PCC.precoUnitario)` e `maxHist = MAX(PCC.precoUnitario)`:
  - Se `minHist < maxHist`: faixa implícita é `[minHist, maxHist]`.
  - Se `minHist == maxHist == p`: faixa implícita com tolerância de `±20%` é `[0,80 * p, 1,20 * p]`.
  - `match_H(preco) = 1,00` se `v.precoAtual` pertence à faixa implícita, caso contrário `0,00`.
- `H = SUM(w_a * match_H(a)) / SUM(w_a para atributos presentes no histórico)` (escala `4`, `RoundingMode.HALF_UP`).

### 3.3 Penalização de Cartas Já Compradas (`RN004`), Unicidade por `Carta` e Ordenação (`RN003`, `RN005`)
1. **Filtro de elegibilidade (`RN005`):** considerar exclusivamente `ProdutoLoja` com `ativo == true`, `pertenceCarta() == true` (`tipoProduto == CARTA_AVULSA && carta.isPresent()`) e `DisponibilidadeProduto.quantidadeDisponivel() > 0`.
2. **Eleição de variante única por `Carta` (`RN003`):** agrupar variantes elegíveis por `CartaIdentificador`. Quando houver múltiplas variantes (ex.: `Near Mint` e `Played`), eleger uma única variante representativa priorizando:
   1. Variante dentro de `faixaPreco` do usuário (quando informada);
   2. Menor `precoAtual`;
   3. Condição `"Near Mint"` antes das demais;
   4. `produtoId` em ordem lexicográfica crescente.
3. **Penalização (`RN004`):** se `cartaId` possui `SUM(PCC.quantidadeLiquida) > 0` para o usuário, `jaComprada = true` e `S_final = max(0,00, S_bruto - 0,10)`; caso contrário `jaComprada = false` e `S_final = S_bruto`. Arredondar `S_final`, `H` e `P` para escala `2` (`RoundingMode.HALF_UP`) na exposição final.
4. **Ordenação padrão (`RELEVANCIA`):** `S_final` decrescente → `S_bruto` decrescente → `jaComprada` ascendente → `precoAtual` ascendente → `cartaId` ascendente.

---

## 4. Contratos BFF REST / JSON (`ui-backend` ↔ `frontend`)

Todos os controladores residem em `com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao` sob `/backend/loja/recomendacoes/**`, sem `@Transactional` manual (observando a convenção D5 em `PostMappingTransactionAttributeSource`), com erros de domínio mapeados pelo D5 (`422 Unprocessable Content` para faixa de preço inválida ou estoque esgotado, `401/403` para não autenticado).

### 4.1 Autorizações Planas em `AutenticacaoRecurso` (`GET /backend/autenticacao`)
Estender `AutenticacaoRecurso` e `AutenticacaoControlador.recurso()` expondo os dois campos planos no nível raiz do JSON (compatível com `autorizacoesDe(...)` em `frontend/src/features/auth/api/authApi.ts`):
```json
"preferenciasUsuario": { "incluir": true, "buscar": true, "alterar": true, "excluir": true },
"recomendacao": { "incluir": false, "buscar": true, "alterar": false, "excluir": false }
```
*(Populados para `Autorizacao.USUARIO` e `Autorizacao.ADMINISTRADOR` por `PreferenciasUsuarioAutorizacoes` e `RecomendacaoAutorizacoes`.)*

### 4.2 Endpoints REST de Recomendações e Preferências

1. **`GET /backend/loja/recomendacoes`**
   - **Query params opcionais:** `colecao`, `cor`, `raridade`, `tipo`, `precoMin`, `precoMax`, `ordenacao` (`RELEVANCIA`, `MENOR_PRECO`, `MAIOR_PRECO`, `NOME_AZ`).
   - **Response `200 OK` (`RecomendacoesPaginaRecurso`):**
     ```json
     {
       "fonte": "COMBINADO",
       "pesoHistorico": 0.40,
       "pesoPreferencias": 0.60,
       "insights": {
         "colecaoFavorita": "OP-01",
         "categoriaMaisComprada": "Character",
         "faixaPrecoPreferida": "R$ 20,00 – R$ 60,00"
       },
       "preferencias": {
         "cadastradas": true,
         "colecoes": ["OP-01", "OP-02"],
         "cores": ["Vermelho", "Azul"],
         "tipos": ["Character"],
         "raridades": ["SR"],
         "precoMinimo": 10.00,
         "precoMaximo": 80.00
       },
       "recomendacoes": [
         {
           "produtoId": "PRD-OP01-025-NM",
           "cartaId": "OP01-025",
           "colecaoId": "OP-01",
           "nome": "Roronoa Zoro (Rush) (Near Mint)",
           "condicao": "Near Mint",
           "cor": "Vermelho",
           "raridade": "SR",
           "tipoCarta": "Character",
           "precoAtual": 54.00,
           "quantidadeDisponivel": 6,
           "pontuacao": 0.88,
           "pontuacaoHistorico": 0.90,
           "pontuacaoPreferencias": 0.87,
           "jaComprada": false,
           "fonte": "COMBINADO",
           "motivo": "Compatível com sua coleção OP-01, cor Vermelho e faixa de preço.",
           "criteriosAtendidos": ["Coleção OP-01", "Cor Vermelho", "Tipo Character", "Raridade SR", "Faixa de preço"],
           "card_set_id": "OP01-025",
           "card_name": "Roronoa Zoro (Rush)",
           "set_id": "OP-01",
           "set_name": "Romance Dawn",
           "rarity": "SR",
           "card_color": "Red",
           "card_type": "Character",
           "card_cost": "3",
           "card_power": "5000",
           "sub_types": "Straw Hat Crew Supernovas",
           "counter_amount": 0,
           "attribute": "Slash",
           "market_price": 54.00,
           "inventory_price": 48.50,
           "card_image_id": "OP01-025",
           "card_image": "https://optcgapi.com/media/static/Card_Images/OP01-025.jpg"
         }
       ],
       "opcoesFiltro": {
         "colecoes": ["OP-01", "OP-02", "OP-03", "OP-05", "OP-07"],
         "cores": ["Vermelho", "Verde", "Azul", "Roxo", "Amarelo"],
         "raridades": ["UC", "R", "SR", "SEC", "L"],
         "tipos": ["Leader", "Character", "Event", "Stage"]
       }
     }
     ```
2. **`GET /backend/loja/recomendacoes/populares`**
   - Retorna `List<RecomendacaoItemRecurso>` com `fonte: "POPULARES"` e campo `posicaoPopular` ordenado por `CPO_POSICAO` crescente, contendo apenas cartas com variante ativa `disponivel > 0` (`RN005`, `RN006`).
3. **`GET /backend/loja/recomendacoes/preferencias`**
   - Retorna `PreferenciasUsuarioRecurso` (`cadastradas`, `colecoes`, `cores`, `tipos`, `raridades`, `precoMinimo`, `precoMaximo`).
4. **`POST /backend/loja/recomendacoes/preferencias` e `PUT /backend/loja/recomendacoes/preferencias`**
   - **Request:** `{ "colecoes": ["OP-01"], "cores": ["Vermelho"], "tipos": ["Character"], "raridades": ["SR"], "precoMinimo": 10.00, "precoMaximo": 80.00 }` (`precoMinimo` e `precoMaximo` opcionais/anuláveis).
   - **Response `200 OK`:** `PreferenciasUsuarioRecurso` (`cadastradas: true`). Retorna **`422 Unprocessable Content`** se `precoMinimo < 0`, `precoMaximo < 0` ou `precoMinimo > precoMaximo` (`RN002`).
5. **`POST /backend/loja/recomendacoes/preferencias/excluir` e `DELETE /backend/loja/recomendacoes/preferencias`**
   - Remove as preferências personalizadas do usuário autenticado (se existirem) e retorna **`200 OK`** com `PreferenciasUsuarioRecurso` vazio (`cadastradas: false`).
   - *(Nota D5: a exposição de `POST .../preferencias` e `POST .../preferencias/excluir` em conjunto com `PUT`/`DELETE` garante cobertura automática por `PostMappingTransactionAttributeSource`, além de `TransactionTemplate` no repositório JPA.)*
6. **`POST /backend/loja/carrinho/itens/incluir`** *(endpoint existente de `R2`)*
   - Acionado pelo botão `Adicionar` em `/loja/recomendacoes`; executa `CarrinhoServico.adicionarProduto(usuario, produtoId, 1)` com revalidação em tempo real de `DisponibilidadeProduto.quantidadeDisponivel() > 0` (`RN005`), retornando **`422`** se a última unidade tiver sido comprada/reservada por outro usuário.

---

## 5. Ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` em `LojaInfraConfiguracao`

```text
CompraServico.confirmarPagamento / reembolsarPedido (dominio-loja.compra)
  └─▶ PedidoEventoObserver (dominio-loja.compra — Observer exclusivo de Ricardo)
        ├─▶ DisponibilidadeEstoqueObserver (dominio-loja.estoque)
        ├─▶ CompraVerificadaPedidoObserver (infraestrutura.loja.compra -> F003)
        └─▶ RecomendacaoPerfilObserver (dominio-loja.recomendacao — Bean em LojaInfraConfiguracao)
              ├─ aoAprovarPagamento(pedidoId):
              │    eventoId = "evt-pag-" + pedidoId
              │    se !eventoRepo.existePorEventoId(eventoId):
              │      registra EPR(PAGAMENTO_APROVADO) e soma item.quantidade em PCC (comprador, pedido, carta)
              ├─ aoReembolsarPedido(pedidoId):
              │    eventoId = "evt-reemb-" + pedidoId
              │    se !eventoRepo.existePorEventoId(eventoId):
              │      registra EPR(REEMBOLSO_CONFIRMADO) e zera/reverte PCC de (comprador, pedido, carta)
              └─ aoConfirmarPagamentoEvento / aoConfirmarReembolsoEvento (suporte direto ao Cenário 10):
                   deduplica por eventoId explícito ("evt-pag-1", "evt-reemb-1") e suporta reembolso parcial por item
```

- **Por que esta arquitetura preserva 100% de conformidade:**
  1. **Zero alteração em `CompraServico`, `PedidoEventoObserver` ou nos pacotes de Lucas Menezes:** `LojaInfraConfiguracao` apenas declara o `@Bean RecomendacaoPerfilObserver` e o adiciona à lista passada ao `PedidoEventoObserver`: `List.of(disponibilidadeEstoqueObserver, compraVerificadaPedidoObserver, recomendacaoPerfilObserver)`.
  2. **Zero Spring em `dominio-loja`:** `RecomendacaoPerfilObserver` é uma classe de domínio Java pura (`@NullMarked`), usando apenas SPIs (`IPedidoRepositorio`, `IProdutoLojaRepositorio`, `IPerfilConsumoCartaRepositorio`, `IEventoPerfilRecomendacaoRepositorio`).
  3. **Idempotência persistente (`RN007`):** `EPR_EVENTO_PERFIL_RECOMENDACAO.EPR_EVENTO_ID` possui restrição `unique`, impedindo dupla contabilização ou dupla reversão mesmo em reentrega de eventos.

---

## 6. Arquitetura Frontend (`/frontend/`) & Design System Stitch (`R-P10`)

- **Rota e Navegação:**
  - Nova rota protegida **`/loja/recomendacoes`** em `frontend/src/routes/index.tsx` (carregamento lazy via `RecommendationsPage.tsx`).
  - **`HeaderNavbar.tsx`**: incluir `/loja/recomendacoes` em `emLoja`, adicionar link/pílula `Recomendações` na barra principal ou subnavegação da loja (e drawer mobile), mantendo `Wishlist` (stub `R4`) e `Catálogo` (`F003`) intactos.
  - **`StoreCatalogPage.tsx`**: adicionar atalho contextual `"Ver recomendações para você"` → `/loja/recomendacoes`.
  - **`authApi.ts`**: estender `Usuario` com `preferenciasUsuario?: IAgregadoAutorizacoes` e `recomendacao?: IAgregadoAutorizacoes`.
- **Estrutura de Arquivos (`frontend/src/features/store/recommendations/` e `stores/`):**
  - `frontend/src/stores/recommendationsUiStore.ts` (`abaAtiva: 'PARA_VOCE' | 'POPULARES'`, `modalPreferenciasAberto`, `cartaExplicacaoAbertaId`, filtros locais `colecao`, `cor`, `raridade`, `tipo`, `ordenacao`, `resetarEstadoUi()`).
  - `types/recommendations.types.ts`, `api/recommendationsApi.ts`, `api/recommendationsQueries.ts` (`useSuspenseQuery` / `useQuery` + `useMutation` invalidando `['loja', 'recomendacoes']`, `['loja', 'preferencias']` e `['loja', 'carrinho']`).
  - `components/`: `RecommendationInsightsBar.tsx` (3 cards de perfil), `RecommendationCard.tsx` (imagem `aspect-[2.5/3.5]` `optcgapi.com`, badge `% Match`, indicador `Já adquirida`, botão `Por quê?`, CTA `Adicionar`), `ScoreBreakdownPopover.tsx`, `PreferencesModal.tsx` (CRUD completo + limpar preferências + validação inline `0 <= min <= max`).
  - `pages/RecommendationsPage.tsx` (**`R-P10`**).
- **Fidelidade Stitch e Exclusões:**
  - 100% Tailwind CSS v4 + `frontend/src/styles/tokens.css` (*Nautical Blue & White Marketplace*, `Montserrat` + `Inter`, `.tabular-price`), zero Bootstrap e zero Angular.
  - **Exclusões obrigatórias na UI:** NÃO renderizar seção/badge `Compatíveis com seu Deck`, NÃO renderizar botão `"Tenho Interesse"` (`R4 Wishlist`) e NÃO exibir produtos selados (`BOOSTER_BOX`, `DECK`).

---

## 7. Inventário por Módulo (Etapa 3) e Plano de Testes / Aceite (Etapa 4)

### 7.1 Inventário por Módulo (`Etapa 3`)
1. **`tcghub/dominio-loja` (`@NullMarked`, 0 Spring):**
   - `com.cesar.tgchub.tcghub.dominio.loja.recomendacao` (+ `.spi`):
     - `PreferenciasUsuarioIdentificador`, `FaixaPreco`, `CorId`, `TipoCartaId`, `RaridadeId`, `PreferenciasUsuario`, `PreferenciasUsuarioAutorizacoes`, `PreferenciasUsuarioServico`, `IPreferenciasUsuarioRepositorio`;
     - `CartaPopularIdentificador`, `CartaPopular`, `ICartaPopularRepositorio`;
     - `PerfilConsumoCartaIdentificador`, `PerfilConsumoCarta`, `IPerfilConsumoCartaRepositorio`;
     - `EventoPerfilRecomendacaoIdentificador`, `TipoEventoPerfilRecomendacao`, `EventoPerfilRecomendacao`, `IEventoPerfilRecomendacaoRepositorio`;
     - `Recomendacao`, `ResultadoRecomendacao`, `RecomendacaoAutorizacoes`, `RecomendacaoServico`, `RecomendacaoPerfilObserver`.
   - `src/test/java/com/cesar/tgchub/tcghub/dominio/loja/recomendacao/RecomendacaoDeCartasStepDefinitions.java`: implementação integral dos **56 métodos de passo** (`25` `@Dado`, `10` `@Quando`, `21` `@Entao`, **0 `PendingException`**).
2. **`tcghub/aplicacao` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.aplicacao.loja.recomendacao` (+ `.spi`): `PreferenciasUsuarioProjecao`, `RecomendacaoResumoProjecao`, `RecomendacaoAplicacaoServico`, `IRecomendacaoAplicacaoRepositorio`.
3. **`tcghub/infraestrutura` (`@NullMarked`):**
   - `com.cesar.tgchub.tcghub.infraestrutura.loja.recomendacao`: entidades JPA (`PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`), repositórios Spring Data JPA e adaptadores (`TransactionTemplate` + `clear(); flush();` em `PreferenciasUsuarioRepositorioJpaImpl`), além de `@DataJpaTest`.
   - `LojaInfraConfiguracao.java`: registrar `@Bean RecomendacaoPerfilObserver` e incluí-lo no `@Bean PedidoEventoObserver`.
4. **`tcghub/ui-backend` (`@NullMarked`, 0 `@Transactional` manual):**
   - `com.cesar.tgchub.tcghub.ui.backend.loja.recomendacao`: `RecomendacaoControlador` + DTOs (`RecomendacoesPaginaRecurso`, `RecomendacaoItemRecurso`, `PreferenciasUsuarioRecurso`, `PreferenciasUsuarioRequisicao`).
   - `AutenticacaoRecurso` + `AutenticacaoControlador`: expor `preferenciasUsuario` e `recomendacao`.
   - `LojaConfiguracao.java`: registrar beans de domínio/aplicação R3, seed idempotente de `CartaPopular` (posições `1..8` com cartas ativas do catálogo como `OP01-003`, `OP01-025`, `OP05-119`, `OP01-047`, `OP02-013`, `OP01-001`, `OP03-123`, `OP07-038`) e sincronização idempotente inicial de `PCC` para o pedido pago seed `PED-1001` de `ricardo`.
   - `@SpringBootTest`: testes de integração dos endpoints REST, `422` em faixa de preço inválida e revalidação de estoque, idempotência via eventos reais de pagamento/reembolso e autorizações em `/backend/autenticacao`.
5. **`frontend/`:** `features/store/recommendations/`, `stores/recommendationsUiStore.ts`, `routes/index.tsx`, `HeaderNavbar.tsx`, `StoreCatalogPage.tsx`, `authApi.ts` e testes Vitest (`*.test.ts(x)`).

### 7.2 Plano de Testes e Critérios de Aceite (`Etapa 4`)
1. **Modelagem (`validar-modelo`):** `5/5` arquivos `.cml` validados com `has been validated without errors.` e `33/33` prefixos DBML únicos.
2. **Suíte BDD (`recomendacao-de-cartas.feature`):** **`10/10` cenários verdes** com **0 `PendingException`**.
3. **Regressão Completa e Dry-Run:**
   - `92/92` cenários Lucas + `9/9` R1 + `21/21` R2 + `10/10` R3 = **`132/132` cenários reais verdes**.
   - Dry-run global Cucumber (`dominio-adm,dominio-comunidade,dominio-loja`): **`250/250` verde**.
4. **JPA, Spring Boot e Frontend:**
   - `@DataJpaTest` em `infraestrutura` e `@SpringBootTest` em `ui-backend` 100% verdes.
   - `pnpm --dir frontend test && pnpm --dir frontend build` com código de saída `0`.
5. **Smoke Test Live (Docker + Vite):**
   - `tcghub/compose.yaml` (`POSTGRES_PORT=15432 BACKEND_PORT=18080`, **sem `docker compose down`**) + Vite (`:5173`), validando CRUD de preferências, cálculo de compatibilidade, aba `Populares`, adição ao carrinho com revalidação e atualização reativa após pagamento/reembolso em PostgreSQL real.

---

## 8. Estratégia de Commits Incrementais (Conventional Commits em Inglês)

Sem `git push` e sem incluir `.env`, `target/` ou `node_modules/`:
1. *(Etapa 1 — Planejamento)* `docs(plan): add R3 Recomendacao de cartas spec, CML/DBML models, prototypes, and technical plan`
2. *(Etapa 2 — Auditoria Planejamento)* `docs(reports): add R3 planning audit report and AI interaction log`
3. *(Etapa 3 — Implementação)*:
   - `feat(loja): implement R3 preferences, scoring engine, and Observer consumption profile`
   - `test(bdd): automate R3 Recomendacao de cartas Cucumber StepDefinitions`
   - `feat(aplicacao): add R3 recommendation projections and application service`
   - `feat(infraestrutura): add R3 JPA persistence and PedidoEventoObserver wiring`
   - `feat(ui-backend): add R3 recommendation REST endpoints, auth flags, and popular seeds`
   - `feat(frontend): implement R3 Stitch recommendations page and preferences modal`
4. *(Etapas 4/5 — QA e Auditoria Final)* `docs(reports): add R3 final audit report and AI interaction log`
