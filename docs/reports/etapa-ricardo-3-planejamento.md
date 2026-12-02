# Relatório de Auditoria — Etapa 2: Planejamento de `R3 — Recomendação de cartas` (`loja / F002`)

**Parecer Final:** **APROVADO**  
**Escopo Auditado:** `R3 — Recomendação de cartas` (`loja / F002`, Etapas 1 e 2 de [docs/team-ricardo.md](../team-ricardo.md)) — especificação funcional ([F002.md](../../tcghub/docs/loja/funcionalidades/F002.md)), modelagem CML/DBML ([loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml)), Linguagem Onipresente, User Story Map, Context Mapper, Protótipo de Alta Fidelidade Stitch (`R-P10`), matriz de rastreabilidade 100%, ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` em `LojaInfraConfiguracao` e plano técnico de implementação ([etapa-ricardo-3-recomendacao-de-cartas.md](../plans/etapa-ricardo-3-recomendacao-de-cartas.md)), sem alteração prematura de código Java, SQL, CSS ou React/TypeScript.  
**Responsável pela Auditoria:** `Supervisor`  
**Data:** 2026-12-01

---

## 1. Resumo Executivo

O planejamento completo de **`R3 — Recomendação de cartas`** (`loja / F002`) produzido na Etapa 1 (`Architect` e `Designer`) foi auditado de forma independente pelo `Supervisor`, recebendo parecer **APROVADO**:

- **Trava Rígida de Padrões GoF 100% respeitada:** uso exclusivo de **`Observer`** no escopo de Ricardo Freitas por meio de `RecomendacaoPerfilObserver` conectado ao `PedidoEventoObserver` (`aoAprovarPagamento`, `aoReembolsarPedido`, `aoConfirmarPagamentoEvento`, `aoConfirmarReembolsoEvento`) em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) e planejado para registro via `@Bean` em `LojaInfraConfiguracao` (`infraestrutura.loja`). Varredura independente em **`412` arquivos `.java`** confirmou **`0` ocorrências de `Proxy`** nos pacotes de Ricardo (`colecaopessoal`, `loja`) e em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) / seção de Ricardo em [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml), bem como **`0` ocorrências de `Observer`** nos pacotes Java de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`) e na seção de Lucas em [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml). **`Template Method`** permanece restrito às superclasses transversais do framework **D5**.
- **Rastreabilidade 100% verificada (`7/7` RFs e `7/7` RNs ↔ `10/10` cenários BDD ↔ `56` métodos de passo):** todos os **7 Requisitos Funcionais (`RF001`–`RF007`)** e as **7 Regras de Negócio (`RN001`–`RN007`)** de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) e [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) estão mapeados 1:1 aos **10 cenários** (`107` linhas, `69` linhas de passo Gherkin) de [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) e aos **56 métodos de passo** (`25` `@Dado`, `10` `@Quando`, `21` `@Entao`, todos com `PendingException` conforme previsto antes da Etapa 3) em [RecomendacaoDeCartasStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/recomendacao/RecomendacaoDeCartasStepDefinitions.java), aos agregados `PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta` e `EventoPerfilRecomendacao` + `RecomendacaoServico` e `RecomendacaoPerfilObserver` em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), às **8 novas tabelas** (`PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`) em [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), à [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seção 11` e `Seção 12`), ao [User Story Map](../user-story-map/README.md) (backbone `A9`, `Seção 3.7`, `US-59`–`US-65`), ao [Context Mapper](../context-mapper/README.md), ao protótipo **`R-P10`** em [docs/prototipos/README.md](../prototipos/README.md) (`Seção 2`, `Seção 6.7`, `Seção 7`) e ao plano técnico [etapa-ricardo-3-recomendacao-de-cartas.md](../plans/etapa-ricardo-3-recomendacao-de-cartas.md).
- **Validação Context Mapper CLI (`v6.12.0`) e Grafo Acíclico (`loja -> comunidade -> adm -> compartilhado`):** execução direta do Context Mapper CLI retornou `has been validated without errors.` com código de saída `0` para todos os **5 arquivos `.cml`** (`compartilhado/projeto.cml`, `adm/projeto.cml`, `comunidade/projeto.cml`, `loja/projeto.cml` e `tcghub/docs/projeto.cml`). No `ContextMap` e nos `pom.xml`, `dominio-loja` depende apenas de `dominio-compartilhado`, `dominio-adm` e `dominio-comunidade`; nenhum módulo upstream depende de `dominio-loja`; e os **`196` arquivos `.java`** de `dominio-*` possuem **`0` imports de `org.springframework`**.
- **DBML `10.1.1` sem colisão de prefixos (`33/33` tabelas e `33/33` prefixos únicos de 3 letras):** validação programática em todos os arquivos `tcghub/docs/*/projeto.dbml` e em [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) confirmou **33 tabelas** e **33 prefixos únicos de 3 letras**, incorporando os **8 novos prefixos de `R3`** (`CPO`, `EPR`, `PCC`, `PCO`, `PCR`, `PRE`, `PRR`, `PTC`) sem colisão com os 25 anteriores (`ABR`, `AMI`, `APR`, `AVA`, `CAR`, `COT`, `CPA`, `CPE`, `CVE`, `DFA`, `END`, `ENV`, `EST`, `EVP`, `ICA`, `ICP`, `IPE`, `PCF`, `PCM`, `PED`, `PRD`, `RES`, `TPA`, `TRF`, `USR`), nomes 100% em maiúsculas, colunas `*_INDICE` presentes nas 4 tabelas filhas (`PCO_`, `PCR_`, `PTC_`, `PRR_`), FKs `PRE_ID` idênticas à PK `PRE_PREFERENCIAS_USUARIO.PRE_ID` e `decimal(12,2)` em todas as colunas monetárias.
- **Consistência de Contratos BFF, `AutenticacaoRecurso`, Tokens Stitch e Exclusões de Escopo:** `AutenticacaoRecurso` planejado com campos planos no nível raiz (`preferenciasUsuario` e `recomendacao`); contratos `/backend/loja/recomendacoes/**` e `optcgapi.com` harmonizados entre plano técnico e `prototipos/README.md` (`Seção 6.7`); **25/25** tokens Stitch citados na Seção `6.7` verificados em [tokens.css](../../frontend/src/styles/tokens.css); e exclusão explícita de **`Compatíveis com seu Deck`**, **`Wishlist` / `"Tenho Interesse"` (`R4`)** e **produtos selados não-carta** (`BOOSTER_BOX` / `DECK`) documentada consistentemente em `F002.md`, no plano técnico, na Linguagem Onipresente, no User Story Map e em `R-P10`.
- **Ausência total de código prematuro:** `git status --short` confirma exclusivamente os **9 arquivos de documentação e modelagem** da Etapa 1 (`7` modificados e `2` novos `.md`/`.cml`/`.dbml`) antes da publicação dos 2 relatórios da Etapa 2, com **zero** arquivos `.java`, `.ts`, `.tsx`, `.css`, `.sql` ou `.xml` criados ou alterados.

---

## 2. Checklist de Auditoria (Etapa 2)

| Critério Auditado | Artefatos e Evidências Verificadas | Status |
| :--- | :--- | :---: |
| **Especificação `F002` e Contrato `optcgapi.com`** | [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) — `RF001`–`RF007`, `RN001`–`RN007` completas (perfil pago `PAGO`, CRUD preferências `0 <= min <= max`, `0.40*H + 0.60*P`, pesos `30/25/15/15/15`, 100% fonte única, sem penalizar omissões em `P`, `OU`, teto 25% multicoloridas, unicidade por `Carta`, penalização `-0,10` piso `0,00`, `disponivel > 0` + revalidação ao carrinho, `CartaPopular` por `posicao`, idempotência via `Observer`), contrato `https://optcgapi.com` e exclusões explícitas. | Aprovado |
| **Plano Técnico de Implementação (`R3`)** | [etapa-ricardo-3-recomendacao-de-cartas.md](../plans/etapa-ricardo-3-recomendacao-de-cartas.md) — especificação matemática completa, matriz de rastreabilidade 100%, trava GoF `Observer`, prova de grafo acíclico, campos planos em `AutenticacaoRecurso`, contratos BFF REST `/backend/loja/recomendacoes/**`, ponte `PedidoEventoObserver` → `RecomendacaoPerfilObserver` em `LojaInfraConfiguracao`, arquitetura React Stitch em `frontend/src/features/store/recommendations/`, inventário por módulo e commits Conventional Commits em inglês. | Aprovado |
| **Rastreabilidade BDD (`10/10` cenários, `56` steps)** | [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) (`10` cenários, `107` linhas, `69` linhas de passo) e [RecomendacaoDeCartasStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/recomendacao/RecomendacaoDeCartasStepDefinitions.java) (`56` métodos: `25` `@Dado`, `10` `@Quando`, `21` `@Entao`, todos com `PendingException` até a Etapa 3) — alinhamento 1:1 verificado. | Aprovado |
| **Modelagem CML & CLI (`v6.12.0`) + Grafo Acíclico** | [compartilhado/projeto.cml](../../tcghub/docs/compartilhado/projeto.cml), [adm/projeto.cml](../../tcghub/docs/adm/projeto.cml), [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml), [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) e [tcghub/docs/projeto.cml](../../tcghub/docs/projeto.cml) — `5/5` arquivos validados via Context Mapper CLI `v6.12.0` (`exit 0`); grafo acíclico `loja -> comunidade -> adm -> compartilhado`; `0` imports `org.springframework` nos `196` arquivos `.java` de `dominio-*`. | Aprovado |
| **Modelagem DBML (`10.1.1`) & 33 Prefixos Únicos** | [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) (`8` novas tabelas `R3`: `PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) — `33` tabelas e `33` prefixos únicos de 3 letras no monorepo, maiúsculas, `*_INDICE` nas 4 tabelas filhas, `PRE_ID` FK compatível, `decimal(12,2)` em preços e `0` erros. | Aprovado |
| **Trava Rígida GoF (`Observer` exclusivo)** | `RecomendacaoPerfilObserver` conectado ao `PedidoEventoObserver` em `loja`; `0` ocorrências de `Proxy` em Ricardo (`412` `.java` escaneados + `loja/projeto.cml` + seção Ricardo de `comunidade/projeto.cml`); `0` ocorrências de `Observer` em Lucas Menezes; `Template Method` restrito ao D5. | Aprovado |
| **DDD Preliminar & Documentação Compartilhada** | [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seções 1–3, 11–12`), [User Story Map](../user-story-map/README.md) (`A9`, `Seção 3.7`, `US-59`–`US-65`, `Seções 4–5`) e [Context Mapper](../context-mapper/README.md) (`Seções 1, 3.2`) atualizados sem alterar entregas de Lucas, `R1`, `R2`, `R4` ou espaço de Thiago. | Aprovado |
| **Protótipo Stitch (`R-P10`), Tokens & Exclusões** | [docs/prototipos/README.md](../prototipos/README.md) (`Seção 1.1`, `Seção 2`, `Seção 6.7`, `Seção 7`) — fiel a `Protótipo 10` (`image10.png`) de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx), **25/25** tokens Stitch verificados em [tokens.css](../../frontend/src/styles/tokens.css), exclusão explícita de `Compatíveis com seu Deck`, `Wishlist` / `Tenho Interesse` (`R4`) e produtos selados (`BOOSTER_BOX`/`DECK`). | Aprovado |
| **Ausência de Código Prematuro** | `git status --short` confirma apenas `9` arquivos `.md`/`.cml`/`.dbml`, com zero alterações em `.java`, `.ts`, `.tsx`, `.css`, `.sql` ou `.xml`. | Aprovado |

---

## 3. Evidências Objetivas Executadas pelo Supervisor

### 3.1 Context Mapper CLI (`validar-modelo`, `v6.12.0`)
Comando executado em `/Users/aether/Development/cesar/req/Requisitos_de_Software/tcghub` com Java (`JAVA_HOME="/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"`) e Maven offline (`-o -q`):
```text
=== docs/compartilhado/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/compartilhado/projeto.cml' has been validated without errors.
EXIT=0
=== docs/adm/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/adm/projeto.cml' has been validated without errors.
EXIT=0
=== docs/comunidade/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/comunidade/projeto.cml' has been validated without errors.
EXIT=0
=== docs/loja/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/loja/projeto.cml' has been validated without errors.
EXIT=0
=== docs/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/projeto.cml' has been validated without errors.
EXIT=0
```

### 3.2 Validação DBML (`33` Tabelas, `33` Prefixos Únicos, `*_INDICE`, FKs e `decimal(12,2)`)
```text
DBML_TABLES=33 UNIQUE_PREFIXES=33
DBML_PREFIXES=['ABR', 'AMI', 'APR', 'AVA', 'CAR', 'COT', 'CPA', 'CPE', 'CPO', 'CVE', 'DFA', 'END', 'ENV', 'EPR', 'EST', 'EVP', 'ICA', 'ICP', 'IPE', 'PCC', 'PCF', 'PCM', 'PCO', 'PCR', 'PED', 'PRD', 'PRE', 'PRR', 'PTC', 'RES', 'TPA', 'TRF', 'USR']
DBML_R3_FKS=[('PCO_PREFERENCIA_COLECAO', [('PRE_ID', 'PRE_PREFERENCIAS_USUARIO', 'PRE_ID')]), ('PCR_PREFERENCIA_COR', [('PRE_ID', 'PRE_PREFERENCIAS_USUARIO', 'PRE_ID')]), ('PRR_PREFERENCIA_RARIDADE', [('PRE_ID', 'PRE_PREFERENCIAS_USUARIO', 'PRE_ID')]), ('PTC_PREFERENCIA_TIPO', [('PRE_ID', 'PRE_PREFERENCIAS_USUARIO', 'PRE_ID')])]
DBML_ERRORS=[]
```

### 3.3 Trava GoF, Grafo Acíclico, BDD, Tokens Stitch, Exclusões e `git status`
```text
JAVA_SCANNED=412 OBSERVER_IN_LUCAS=[] PROXY_IN_RICARDO=[] SPRING_IN_DOMINIO=[]
CML_PROXY_IN_LOJA=0 CML_OBSERVER_IN_LUCAS_COM=0 CML_PROXY_IN_RICARDO_COM=0
POM_GRAPH={'dominio-compartilhado': [], 'dominio-adm': ['tcghub-dominio-compartilhado'], 'dominio-comunidade': ['tcghub-dominio-compartilhado', 'tcghub-dominio-adm'], 'dominio-loja': ['tcghub-dominio-compartilhado', 'tcghub-dominio-adm', 'tcghub-dominio-comunidade']}
BDD_SCENARIOS=10 STEPDEFS_TOTAL=56 (Dado=25,Quando=10,Entao=21) PENDING_STUBS=56
MISSING_SCENARIOS_USM=[] MISSING_SCENARIOS_PROTO=[]
VERIFIED_STITCH_TOKENS (25): ['deep-navy', 'error', 'error-container', 'headline-sm', 'headline-xl', 'ice-border', 'label-sm', 'level-1', 'level-2', 'level-4', 'ocean-blue', 'on-error-container', 'pure-white', 'secondary', 'sky-tint', 'space-md', 'status-positive-bg', 'status-positive-text', 'status-warning-bg', 'status-warning-text', 'steel-border', 'surface-container-low', 'tabular-price', 'tabular-stat', 'text-muted']
MISSING_TOKENS: []
EXCLUSIONS_CHECK={'F002.md': {'compativeis_deck': True, 'wishlist_tenho_interesse': True, 'sealed_non_card': True}, 'plan': {'compativeis_deck': True, 'wishlist_tenho_interesse': True, 'sealed_non_card': True}, 'linguagem_sec11': {'compativeis_deck': True, 'wishlist_tenho_interesse': True, 'sealed_non_card': True}, 'usm_sec37': {'compativeis_deck': True, 'wishlist_tenho_interesse': True, 'sealed_non_card': True}, 'prototipos_sec67': {'compativeis_deck': True, 'wishlist_tenho_interesse': True, 'sealed_non_card': True}}
GIT_STATUS_COUNT=9 NON_DOC_MODEL_FILES=[]
```
- **Rastreabilidade de `RF001`–`RF007` e `RN001`–`RN007`:** `missing_RF=[]` e `missing_RN=[]` em `F002.md`, `etapa-ricardo-3-recomendacao-de-cartas.md`, `linguagem-onipresente/README.md`, `user-story-map/README.md` e `prototipos/README.md`.
- **Módulos `dominio-*`:** `196` arquivos `.java` escaneados com `0` imports `org.springframework`; `107` linhas (`69` linhas de passo Gherkin) em `recomendacao-de-cartas.feature`.
- **`git status --short` antes dos relatórios da Etapa 2 (`9` itens, `0` arquivos de código):**
  - Modificados (`7`): `docs/context-mapper/README.md`, `docs/linguagem-onipresente/README.md`, `docs/prototipos/README.md`, `docs/user-story-map/README.md`, `tcghub/docs/loja/projeto.cml`, `tcghub/docs/loja/projeto.dbml`, `tcghub/docs/projeto.dbml`.
  - Novos (`2`): `docs/plans/etapa-ricardo-3-recomendacao-de-cartas.md`, `tcghub/docs/loja/funcionalidades/F002.md`.

---

## 4. Pontos de Atenção / Guardrails Não-Bloqueantes para a Etapa 3

Os 4 guardrails abaixo foram confirmados contra os arquivos reais do repositório e **não bloqueiam** a aprovação da Etapa 2, devendo ser observados na implementação da Etapa 3:

1. **Preservação de `HeaderNavbar.tsx` e `CardReviewDetailPage.test.tsx`:** no arquivo atual [HeaderNavbar.tsx](../../frontend/src/components/layout/HeaderNavbar.tsx) (linhas `17–33` e `135–141`), `podeConsultarCarrinho` já usa `autenticado && Boolean(autorizacoesDe('carrinho')?.buscar)` e `emLojaCatalogo` usa `pathname.startsWith('/loja') && !emLojaPedidos`. Ao incluir o link `Recomendações` (`/loja/recomendacoes`), ajustar `emLojaRecomendacoes = pathname.startsWith('/loja/recomendacoes')` e `emLojaCatalogo = pathname.startsWith('/loja') && !emLojaPedidos && !emLojaRecomendacoes`, mantendo o botão placeholder `Wishlist` (`R4`) e a guarda de `consultaCarrinho()` intactos.
2. **Registro do `RecomendacaoPerfilObserver` em `LojaInfraConfiguracao.java`:** em [LojaInfraConfiguracao.java](../../tcghub/infraestrutura/src/main/java/com/cesar/tgchub/tcghub/infraestrutura/loja/LojaInfraConfiguracao.java) (linhas `35–39`), `pedidoEventoObserver(...)` hoje injeta `List.of(disponibilidadeEstoqueObserver, compraVerificadaPedidoObserver)`. Na Etapa 3, registrar `@Bean RecomendacaoPerfilObserver` e incluí-lo na mesma lista, sem alterar `CompraServico` nem introduzir `Observer` nos pacotes de Lucas.
3. **Seeds idempotentes e filtragem de itens selados em `LojaConfiguracao.java`:** em [LojaConfiguracao.java](../../tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/loja/LojaConfiguracao.java) (linhas `68–122` e `195–224`), o catálogo já conta com `12` variantes de cartas (`OP01-003`, `OP05-119`, `OP01-001`, `OP01-016`, `OP01-025`, `OP01-047`, `OP01-120`, `OP02-013`, `OP03-123`, `OP07-038`, `OP01-013`, `OP01-015`), `2` itens selados (`PRD-BOX-OP01` e `PRD-DECK-ST01`) e o pedido pago seed `PED-1001` de `ricardo` (`OP01-003`). Na Etapa 3, manter os selados no catálogo R2 (filtrados de `R3` via `ProdutoLoja.pertenceCarta()`), semear `CartaPopular` de forma idempotente e sincronizar `PCC` para `PED-1001`.
4. **Padrão JPA para listas `@OneToMany` (`PCO_`, `PCR_`, `PTC_`, `PRR_`) e transações `PUT`/`DELETE`:** em `PreferenciasUsuarioRepositorioJpaImpl`, utilizar `TransactionTemplate` + `clear(); flush();` antes de repovoar coleções filhas com `*_INDICE` único, e evitar `@Transactional` manual em `RecomendacaoControlador` (observando `PostMappingTransactionAttributeSource` do framework D5).

---

## 5. Próximo Passo

- Parecer oficial da **Etapa 2 (Validar planejamento)** de **`R3 — Recomendação de cartas` (`loja / F002`)**: **APROVADO**, com registro complementar em [etapa-ricardo-3-planejamento-ia.md](../ai-interactions/etapa-ricardo-3-planejamento-ia.md).
- Em conformidade com [docs/team-ricardo.md](../team-ricardo.md), prosseguir para a **Etapa 3 (Implementar)** (`dominio-loja`, `RecomendacaoDeCartasStepDefinitions`, `aplicacao`, `infraestrutura`, `ui-backend` e `frontend`).
