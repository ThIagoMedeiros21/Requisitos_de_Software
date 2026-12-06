# Relatório de Auditoria — Etapa 2: Planejamento de `R4 — Wishlist` (`loja / F003`)

**Parecer Final:** **APROVADO**  
**Escopo Auditado:** `R4 — Wishlist` (`loja / F003`, Etapas 1 e 2 de [docs/team-ricardo.md](../team-ricardo.md), consolidado após reconciliação da Iteração 2) — especificação funcional ([F003.md](../../tcghub/docs/loja/funcionalidades/F003.md)), modelagem CML/DBML ([loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml)), Linguagem Onipresente, User Story Map, Context Mapper, Protótipos de Alta Fidelidade Stitch (`R-P11`–`R-P14`), matriz de rastreabilidade 100%, ponte `PedidoEventoObserver` / catálogo / estoque → `WishlistAlertaObserver` em `LojaInfraConfiguracao`, fluxo de presente (`TipoPedido.PRESENTE`, `ReservaPresente`, mascaramento de endereço `RN007`) e plano técnico de implementação ([etapa-ricardo-4-wishlist.md](../plans/etapa-ricardo-4-wishlist.md)), sem alteração prematura de código Java, SQL, CSS ou React/TypeScript.  
**Responsável pela Auditoria:** `Supervisor`  
**Data:** 2026-12-02 *(revisão Iteração 2)*  
**Gate / Modo de Execução (`[skip-interview]`):** Auditoria da Etapa 2 concluída e revalidada após reconciliação dos apontamentos de revisão e desafio da Iteração 1 sob o parâmetro `[skip-interview]`, sem alteração de código-fonte antes da Etapa 3.

---

## 1. Resumo Executivo

O planejamento completo de **`R4 — Wishlist`** (`loja / F003`) produzido na Etapa 1 (`Architect` e `Designer`) e reconciliado na **Iteração 2** foi reauditado de forma independente pelo `Supervisor`, recebendo parecer **APROVADO**:

- **Trava Rígida de Padrões GoF 100% respeitada:** uso exclusivo de **`Observer`** no escopo de Ricardo Freitas por meio de `WishlistAlertaObserver` (`dominio-loja.wishlist`) alinhado 1:1 a `IPedidoEventoObserver` (`aoCriarPedido` como *no-op* para `ReservaPresente`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`, `aoReembolsarPedido`) e `IWishlistAlertaObserver` (`aoAlterarPrecoProduto`, `aoAlterarDisponibilidadeProduto`) em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) (`linhas 668–676`) e [etapa-ricardo-4-wishlist.md](../plans/etapa-ricardo-4-wishlist.md) (`linhas 30–34, 317–326`), sem os métodos legados `aoConfirmarPagamentoPresente` / `aoCancelarOuExpirarPresente`, planejado para registro via `@Bean` em `LojaInfraConfiguracao` (`infraestrutura.loja`). Varredura independente em **`489` arquivos `.java`** confirmou **`0` ocorrências de `Proxy`** nos pacotes de Ricardo (`colecaopessoal`, `loja`), em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) e em [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md), bem como **`0` ocorrências de `Observer`** nos pacotes Java de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`). **`Template Method`** permanece restrito às superclasses transversais do framework **D5**, e o espaço de Thiago Medeiros em `adm` permanece intacto.
- **Rastreabilidade 100% verificada (`7/7` RFs e `11/11` RNs + `R1 RN007` ↔ `11/11` cenários BDD ↔ `79` métodos de passo):** todos os **7 Requisitos Funcionais (`RF001`–`RF007`)**, as **11 Regras de Negócio (`RN001`–`RN011`)** e a integração **`R1 RN007`** de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) e [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md) estão mapeados 1:1 aos **11 cenários** (`127` linhas) de [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) e aos **79 métodos de passo** (`21` `@Dado`, `27` `@Quando`, `31` `@Entao`, `79` `PendingException` conforme previsto antes da Etapa 3) em [WishlistStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/wishlist/WishlistStepDefinitions.java), ao agregado `Wishlist` (`ItemWishlist`, `ReservaPresente`, `NotificacaoWishlist`) e serviços `WishlistServico`, `PresenteServico` e `WishlistAlertaObserver` em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), às **4 novas tabelas** (`WIS_`, `IWL_`, `RPR_`, `NWL_`) em [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), à [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seções 1–3, 12–13`), ao [User Story Map](../user-story-map/README.md) (`A10`, `Seção 3.8`, `US-66`–`US-72`, `Seções 4–5`), ao [Context Mapper](../context-mapper/README.md) (`Seções 1, 3.2`), aos protótipos **`R-P11`–`R-P14`** em [docs/prototipos/README.md](../prototipos/README.md) (`Seção 1.1`, `Seção 2`, `Seção 6.8`, `Seção 7`) e ao plano técnico [etapa-ricardo-4-wishlist.md](../plans/etapa-ricardo-4-wishlist.md).
- **Validação Context Mapper CLI (`v6.12.0`), Dry-Run Cucumber e Grafo Acíclico (`loja -> comunidade -> adm -> compartilhado`):** execução direta do Context Mapper CLI retornou `has been validated without errors.` com código de saída `0` para todos os **5 arquivos `.cml`** (`tcghub/docs/projeto.cml`, `compartilhado/projeto.cml`, `adm/projeto.cml`, `comunidade/projeto.cml` e `loja/projeto.cml`). O dry-run Maven Cucumber (`-pl dominio-loja -am -Dtest="CucumberTests"`) executou com sucesso total (`126` `dominio-adm` + `82` `dominio-comunidade` + `42` `dominio-loja` = **`250/250`**, `0` falhas/erros). No `ContextMap` e nos `pom.xml`, `dominio-loja` depende apenas de `dominio-compartilhado`, `dominio-adm` e `dominio-comunidade` (suportando `R1 RN007` sem ciclos); nenhum módulo upstream depende de `dominio-loja`; e os **`229` arquivos `.java`** de `dominio-*` (`209` em `src/main` e `20` em `src/test`) possuem **`0` imports de `org.springframework`**.
- **DBML `10.1.1` sem colisão de prefixos (`37/37` tabelas e `37/37` prefixos únicos de 3 letras):** validação programática nos arquivos `projeto.dbml` dos subdomínios (`adm`, `comunidade`, `loja`) e na consolidação raiz ([tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml)) confirmou **37 tabelas** e **37 prefixos únicos de 3 letras**, incorporando os **4 novos prefixos de `R4`** (`WIS`, `IWL`, `RPR`, `NWL`) sem colisão com os 33 preexistentes (`ABR`, `AMI`, `APR`, `AVA`, `CAR`, `COT`, `CPA`, `CPE`, `CPO`, `CVE`, `DFA`, `END`, `ENV`, `EPR`, `EST`, `EVP`, `ICA`, `ICP`, `IPE`, `PCC`, `PCF`, `PCM`, `PCO`, `PCR`, `PED`, `PRD`, `PRE`, `PRR`, `PTC`, `RES`, `TPA`, `TRF`, `USR`), PKs `*_ID`, FKs exatas (`WIS_ID -> WIS_WISHLIST.WIS_ID`, `IWL_ID -> IWL_ITEM_WISHLIST.IWL_ID`), colunas `*_INDICE` e índices únicos nas **3 tabelas filhas ordenadas** (`IWL_`, `RPR_`, `NWL_`) e `decimal(12,2)` em todas as colunas monetárias.
- **Reconciliação Completa da Iteração 2 (Contratos BFF, `RN003`, `RN007`, Stitch e Auto-Presente):** todos os 4 apontamentos do `Challenger` e os guardrails do `Reviewer` foram resolvidos nos artefatos canônicos: `WishlistAlertaObserver` alinhado a `IPedidoEventoObserver` + `IWishlistAlertaObserver`; `R-P14` usando exclusivamente `POST /backend/loja/wishlist/publica/{token}/presentes/resumo` (zero `frete/simular` em `R-P14`); `ProfileWishlistPreview.tsx` aderente a `RN003` sem expor `tokenPublico` por `usuario` nem alterar `PerfilVisualizacaoRecurso`; `CheckoutPage.tsx` (`linhas 266–283`) incluído no escopo de mascaramento `RN007` junto a `OrderTrackingPage.tsx` (`Cenário 11`); `FavoriteCardsSection.tsx` (`linhas 244–252`) e `HeaderNavbar.tsx` desktop (`linhas 141–147`) + drawer mobile `lg:hidden` (`linhas 268–373`) harmonizados entre plano e protótipos; rejeição explícita de auto-presente (`!comprador.equals(destinatario)`) e propagação de identidade em `PedidoCompraControlador.paraDetalheRecurso(pedido, solicitante, ehAdmin)`.
- **Ausência total de código prematuro:** `git diff --name-only` e `git ls-files --others --exclude-standard` confirmam exclusivamente documentação e modelagem (`7` modificados e `4` novos contando os 2 relatórios desta Etapa 2, além dos 29 arquivos Eclipse IDE pré-staged intocados no índice), com **zero** arquivos `.java`, `.sql`, `.ts`, `.tsx`, `.css`, `.xml`, `.yml` ou `.yaml` criados ou alterados antes da Etapa 3.

---

## 2. Checklist de Auditoria (Etapa 2)

| Critério Auditado | Artefatos e Evidências Verificadas | Status |
| :--- | :--- | :---: |
| **Especificação `F003` e Contrato `optcgapi.com`** | [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md) — `RF001`–`RF007`, `RN001`–`RN011` + `R1 RN007` completas, `16/16` campos `optcgapi.com` e exclusões explícitas de **Escrow**, **Boleto** e `R3`. | Aprovado |
| **Plano Técnico de Implementação (`R4`)** | [etapa-ricardo-4-wishlist.md](../plans/etapa-ricardo-4-wishlist.md) — matriz de rastreabilidade 100%, trava GoF `Observer`, prova de grafo acíclico, histerese `RN011`, ciclo `ReservaPresente`, `TipoPedido.PRESENTE` sem auto-presente (`!comprador.equals(destinatario)`), `paraDetalheRecurso(pedido, solicitante, ehAdmin)`, BFF `/backend/loja/wishlist/**`, `AutenticacaoRecurso`, `SegurancaConfiguracao`, ponte `LojaInfraConfiguracao`, `ProfileWishlistPreview` (`RN003`), `CheckoutPage.tsx` + `OrderTrackingPage.tsx` (`RN007`), `HeaderNavbar.tsx` desktop + `lg:hidden` e `FavoriteCardsSection.tsx`. | Aprovado |
| **Rastreabilidade BDD (`11/11` cenários, `79` steps)** | [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) (`11` cenários, `127` linhas) e [WishlistStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/wishlist/WishlistStepDefinitions.java) (`79` métodos: `21` `@Dado`, `27` `@Quando`, `31` `@Entao`, `79` `PendingException`); dry-run Maven `CucumberTests` verde (`42` `loja`, `82` `comunidade`, `126` `adm` = `250/250`). | Aprovado |
| **Modelagem CML & CLI (`v6.12.0`) + Grafo Acíclico** | `5/5` `.cml` validados via Context Mapper CLI `v6.12.0` (`exit 0`); `WishlistAlertaObserver` em `loja/projeto.cml:668–676` alinhado a `IPedidoEventoObserver` + `IWishlistAlertaObserver`; grafo acíclico `loja -> comunidade -> adm -> compartilhado`; `0` imports `org.springframework` nos `229` `.java` de `dominio-*`. | Aprovado |
| **Modelagem DBML (`10.1.1`) & 37 Prefixos Únicos** | [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) (`4` novas tabelas `R4`: `WIS_`, `IWL_`, `RPR_`, `NWL_`) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) — `37` tabelas e `37` prefixos únicos de 3 letras (`0` colisões), PKs `*_ID`, FKs `WIS_ID`/`IWL_ID` exatas, `*_INDICE` nas 3 filhas ordenadas e `decimal(12,2)` em colunas monetárias. | Aprovado |
| **Trava Rígida GoF (`Observer` exclusivo)** | `WishlistAlertaObserver` conectado a `PedidoEventoObserver` e a preço/estoque em `loja`; `0` ocorrências de `Proxy` em Ricardo (`489` `.java` escaneados + `loja/projeto.cml` + `F003.md`); `0` ocorrências de `Observer` em Lucas Menezes; `Template Method` restrito ao D5; espaço `adm` de Thiago intacto. | Aprovado |
| **DDD Preliminar & Documentação Compartilhada** | [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seções 1–3, 12–13`), [User Story Map](../user-story-map/README.md) (`A10`, `Seção 3.8`, `US-66`–`US-72`, `Seções 4–5`) e [Context Mapper](../context-mapper/README.md) (`Seções 1, 3.2`) atualizados de forma consistente (com ressalva menor não bloqueante na linha `304` da Linguagem Onipresente — ver Seção `3.4`). | Aprovado |
| **Protótipos Stitch (`R-P11`–`R-P14`), Tokens & Exclusões** | [docs/prototipos/README.md](../prototipos/README.md) (`Seção 1.1`, `Seção 2`, `Seção 6.8`, `Seção 7`) — fiéis aos `Protótipos 11 a 14`, `R-P14` usando exclusivamente `POST .../presentes/resumo` (zero `frete/simular`), `ProfileWishlistPreview` alinhado a `RN003`, `CheckoutPage.tsx` (`266–283`), `FavoriteCardsSection.tsx` (`244–252`), `HeaderNavbar.tsx` (`141–147` e `268–373`), **24/24** tokens Stitch verificados em [tokens.css](../../frontend/src/styles/tokens.css) e exclusões de **Escrow**, **Boleto** e `"Painel do Administrador"`. | Aprovado |
| **Ausência de Código Prematuro** | `git diff --name-only` e `git ls-files --others --exclude-standard` confirmam `0` alterações em `.java`, `.sql`, `.ts`, `.tsx`, `.css`, `.xml`, `.yml` ou `.yaml`. | Aprovado |

---

## 3. Evidências Objetivas Executadas pelo Supervisor (Revalidação Iteração 2)

### 3.1 Context Mapper CLI (`validar-modelo`, `v6.12.0`)
Comando executado na raiz `/Users/aether/Development/cesar/req/Requisitos_de_Software` com `JAVA_HOME="/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"` e Maven offline (`-o -q`):
```text
=== tcghub/docs/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'tcghub/docs/projeto.cml' has been validated without errors.
EXIT=0
=== tcghub/docs/compartilhado/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'tcghub/docs/compartilhado/projeto.cml' has been validated without errors.
EXIT=0
=== tcghub/docs/adm/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'tcghub/docs/adm/projeto.cml' has been validated without errors.
EXIT=0
=== tcghub/docs/comunidade/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'tcghub/docs/comunidade/projeto.cml' has been validated without errors.
EXIT=0
=== tcghub/docs/loja/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'tcghub/docs/loja/projeto.cml' has been validated without errors.
EXIT=0
```

### 3.2 Dry-Run Global Cucumber (`mvn -o -f tcghub/pom.xml test -pl dominio-loja -am -Dcucumber.execution.dry-run=true`)
```text
Running com.cesar.tgchub.tcghub.dominio.adm.CucumberTests
Tests run: 126, Failures: 0, Errors: 0, Skipped: 0 -- in com.cesar.tgchub.tcghub.dominio.adm.CucumberTests
Running com.cesar.tgchub.tcghub.dominio.comunidade.CucumberTests
Tests run: 82, Failures: 0, Errors: 0, Skipped: 0 -- in com.cesar.tgchub.tcghub.dominio.comunidade.CucumberTests
Running com.cesar.tgchub.tcghub.dominio.loja.CucumberTests
Tests run: 42, Failures: 0, Errors: 0, Skipped: 0 -- in com.cesar.tgchub.tcghub.dominio.loja.CucumberTests
BUILD SUCCESS (Total time: 2.225 s)
```

### 3.3 Validação DBML, Trava GoF, Grafo Acíclico, Tokens Stitch, `optcgapi.com` e `git status`
```text
DBML_FILES=4 SUBDOMAIN_TABLES=37 UNIQUE_PREFIXES=37 DUPS=[]
PREFIXES=['ABR', 'AMI', 'APR', 'AVA', 'CAR', 'COT', 'CPA', 'CPE', 'CPO', 'CVE', 'DFA', 'END', 'ENV', 'EPR', 'EST', 'EVP', 'ICA', 'ICP', 'IPE', 'IWL', 'NWL', 'PCC', 'PCF', 'PCM', 'PCO', 'PCR', 'PED', 'PRD', 'PRE', 'PRR', 'PTC', 'RES', 'RPR', 'TPA', 'TRF', 'USR', 'WIS']
R4_IN_ROOT=['WIS_WISHLIST', 'IWL_ITEM_WISHLIST', 'RPR_RESERVA_PRESENTE', 'NWL_NOTIFICACAO_WISHLIST']
LOJA_NON_12_2=[]
JAVA_SCANNED=489 DOMINIO_ALL=229 DOMINIO_MAIN=209
SPRING_IN_DOMINIO_ALL=[] PROXY_IN_RICARDO=[] OBS_IN_LUCAS=[]
PROXY_IN_LOJA_CML=0
POM_GRAPH={'dominio-compartilhado': [], 'dominio-adm': ['tcghub-dominio-compartilhado'], 'dominio-comunidade': ['tcghub-dominio-compartilhado', 'tcghub-dominio-adm'], 'dominio-loja': ['tcghub-dominio-compartilhado', 'tcghub-dominio-adm', 'tcghub-dominio-comunidade']}
BDD_SCENARIOS=11 STEPDEFS_TOTAL=79 (Dado=21,Quando=27,Entao=31) PENDING=80 (1 import + 79 throw new PendingException())
EXPECTED_TOKENS=24 MISSING_TOKENS=[]
MISSING_OPTCG_F003=[] MISSING_OPTCG_PLAN=[]
```
- **`git diff --name-only` e `git ls-files --others --exclude-standard` (`0` arquivos de código):**
  - Modificados (`7`): `docs/context-mapper/README.md`, `docs/linguagem-onipresente/README.md`, `docs/prototipos/README.md`, `docs/user-story-map/README.md`, `tcghub/docs/loja/projeto.cml`, `tcghub/docs/loja/projeto.dbml`, `tcghub/docs/projeto.dbml`.
  - Novos / untracked (`4`): `tcghub/docs/loja/funcionalidades/F003.md`, `docs/plans/etapa-ricardo-4-wishlist.md`, `docs/reports/etapa-ricardo-4-planejamento.md`, `docs/ai-interactions/etapa-ricardo-4-planejamento-ia.md`.
  - Filtro `*.java *.sql *.ts *.tsx *.css *.xml *.yml *.yaml`: saída vazia (zero alterações).
  - Pré-existentes staged no índice (`29`): arquivos `.project`, `.classpath` e `.settings/*.prefs` do Eclipse IDE (intocados).

### 3.4 Verificação da Reconciliação da Iteração 2 (`Challenger` & `Reviewer`)
| Apontamento da Iteração 1 | Evidência Revalidada na Iteração 2 | Resultado |
| :--- | :--- | :---: |
| **`WishlistAlertaObserver` em `loja/projeto.cml` vs. `IPedidoEventoObserver`** | `tcghub/docs/loja/projeto.cml` (`linhas 668–676`) declara exatamente `aoAlterarPrecoProduto`, `aoAlterarDisponibilidadeProduto`, `aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`, `aoReembolsarPedido`; `aoConfirmarPagamentoPresente` e `aoCancelarOuExpirarPresente` removidos do `.cml` e do plano (`etapa-ricardo-4-wishlist.md:30–34, 317–326`). *(Nota menor não bloqueante: `docs/linguagem-onipresente/README.md` na linha `304` ainda cita os dois nomes legados entre parênteses, embora a linha `328` do mesmo arquivo, o `.cml` e o plano técnico já estejam alinhados a `IPedidoEventoObserver`.)* | Resolvido |
| **Contradição BFF `R-P14` (`frete/simular` vs. `RN007`)** | `docs/prototipos/README.md` (`linhas 109, 887, 907`) usa `POST /backend/loja/wishlist/publica/{token}/presentes/resumo` (retornando `ResumoCheckoutPresenteRecurso` com `destinoMascarado` sem `cep`); `rg "frete/simular"` retorna zero ocorrências em `R-P14` / Seção `6.8` (permanecendo apenas em `R-P02` e `R-P03`). | Resolvido |
| **`ProfileWishlistPreview.tsx` vs. `RN003`** | `etapa-ricardo-4-wishlist.md` (`linhas 352–354`), `docs/prototipos/README.md` (`linhas 109, 800–802, 886, 961`) e `docs/linguagem-onipresente/README.md` (`linha 54`): no próprio perfil consulta `GET /backend/loja/wishlist`; na visão de visitante (`/comunidade/perfil/:id`) exibe apenas aviso informativo de acesso exclusivo via `/loja/wishlist/publica/:token`, sem expor `tokenPublico` por `usuario` e sem alterar `PerfilVisualizacaoRecurso` de Lucas. | Resolvido |
| **`CheckoutPage.tsx` (`266–283`) na retentativa `PRESENTE` (`RN007`)** | Incluído em `etapa-ricardo-4-wishlist.md` (`linhas 68, 356, 397`) e `docs/prototipos/README.md` (`linhas 109, 804, 886, 909, 961`) ao lado de `OrderTrackingPage.tsx` (`linhas 160–174`) para exibir card mascarado quando `pedidoAtivo.tipo === 'PRESENTE'` (Cenário 11 / `Concluir Pagamento`). | Resolvido |
| **`FavoriteCardsSection.tsx` (`244–252`) e `HeaderNavbar.tsx` mobile (`268–373`)** | Documentados em conjunto em `etapa-ricardo-4-wishlist.md` (`linhas 71, 351, 355, 397`) e `docs/prototipos/README.md` (`linhas 799, 803, 845, 959`), cobrindo substituição do botão stub desktop (`141–147`), adição na gaveta `lg:hidden` (`268–373`) e substituição do toast stub em `FavoriteCardsSection.tsx` (`244–252`). | Resolvido |
| **Auto-presente (`PresenteServico` / `Pedido.criarPresente`) e `PedidoCompraControlador.paraDetalheRecurso`** | `etapa-ricardo-4-wishlist.md` (`linhas 103–105, 116`) rejeita explicitamente `!comprador.equals(destinatario)` / `!comprador.equals(wishlist.getUsuario())`; linhas `132, 392` especificam `paraDetalheRecurso(Pedido pedido, UsuarioIdentificador solicitante, boolean ehAdmin)` aplicando mascaramento `RN007` em todos os endpoints que retornam `PedidoDetalheRecurso` (`incluir`, `detalhar`, `iniciarTentativa`, `confirmarPagamento`, `recusarPagamento`, `cancelar`, `reembolsar`, `expirar` e `POST /presentes`). | Resolvido |

---

## 4. Pontos de Atenção / Guardrails para a Etapa 3

Os pontos abaixo foram confirmados diretamente no código atual do repositório e devem ser seguidos rigorosamente na **Etapa 3 (Implementar)**:

1. **Testes Vitest Pré-R4 e Substituição de Placeholders (`HeaderNavbar.tsx`, `ProductDetailPage.tsx`, `FavoriteCardsSection.tsx`, `ProfileWishlistPreview.tsx`):**
   - Em [RecommendationsPage.test.tsx](../../frontend/src/features/store/recommendations/pages/RecommendationsPage.test.tsx) (`linhas 238–239`), o teste verifica `getByRole('button', { name: 'Wishlist' })` sobre o botão stub de [HeaderNavbar.tsx](../../frontend/src/components/layout/HeaderNavbar.tsx) (`linhas 141–147`). Ao substituir o botão desktop pelo `<Link to="/loja/wishlist">` **e** adicionar `<Link to="/loja/wishlist">` na gaveta mobile `lg:hidden` (`linhas 268–373`, atualmente sem o item `Wishlist`), atualizar esse teste para asserir o link real para `/loja/wishlist`.
   - Em [ProductDetailPage.test.tsx](../../frontend/src/features/store/checkout/pages/ProductDetailPage.test.tsx) (`linhas 85 e 158`), há asserção explícita `"sem Wishlist R4"` (`queryByText(/Wishlist/i)).not.toBeInTheDocument()`). Ao integrar o atalho `"Adicionar à Wishlist"` (`R-P12`), atualizar essas asserções no teste correspondente.
   - Em [FavoriteCardsSection.tsx](../../frontend/src/features/community/profile/components/FavoriteCardsSection.tsx) (`linhas 244–252`), substituir o botão stub de bookmark (`toast "Carta salva na sua Wishlist!"`) pela abertura real do fluxo `R-P12` sem regredir testes comunitários existentes.
   - Em [ProfileWishlistPreview.tsx](../../frontend/src/features/community/profile/components/ProfileWishlistPreview.tsx) (`linha 7`), substituir o placeholder `tcghub.com/w/${perfil.usuario}` seguindo estritamente `RN003`: consultar `GET /backend/loja/wishlist` somente no próprio perfil (`perfil.ehProprietario || usuarioAutenticado?.usuario === perfil.usuario`) e exibir apenas aviso informativo para visitantes em `/comunidade/perfil/:id`, sem expor `tokenPublico` por `usuario` e sem alterar `PerfilVisualizacaoRecurso`.
2. **Mascaramento Integral `RN007` no Backend e Frontend (`PedidoCompraControlador.java`, `CheckoutPage.tsx`, `OrderTrackingPage.tsx`):**
   - Em [PedidoCompraControlador.java](../../tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/loja/compra/PedidoCompraControlador.java) (`linha 207`), incluir `destinatario` em `PedidoProjecao` e corrigir `paraResumoRecurso` (hoje passa `p.getComprador().toString()`). Refatorar `paraDetalheRecurso(Pedido pedido, UsuarioIdentificador solicitante, boolean ehAdmin)` (`linhas 214–217`) e reutilizar o mesmo mascaramento em `POST /backend/loja/wishlist/publica/{token}/presentes` para que **todos** os endpoints que devolvem `PedidoDetalheRecurso` mascarem `EnderecoEntregaRecurso` quando `pedido.getTipo() == TipoPedido.PRESENTE && !ehAdmin && !solicitante.equals(pedido.getDestinatario().orElse(null))`.
   - No frontend, aplicar renderização do card de endereço protegido (`RN007`) tanto em [OrderTrackingPage.tsx](../../frontend/src/features/store/checkout/pages/OrderTrackingPage.tsx) (`linhas 160–174`) quanto em [CheckoutPage.tsx](../../frontend/src/features/store/checkout/pages/CheckoutPage.tsx) (`linhas 266–283`) durante retentativas de pagamento de pedidos `PRESENTE` (`PENDENTE` em `/loja/checkout?pedidoId=...`, Cenário 11).
   - Em `GiftCheckoutModal.tsx` (`R-P14`), utilizar **exclusivamente** `POST /backend/loja/wishlist/publica/{token}/presentes/resumo` (nunca `GET /backend/loja/frete/simular`).
   - Em `PresenteServico.comprarPresente` e `Pedido.criarPresente`, rejeitar explicitamente auto-presente (`!comprador.equals(destinatario)`).
3. **Política de Segurança (`SegurancaConfiguracao.java`) e `AutenticacaoRecurso.java`:**
   - Em [SegurancaConfiguracao.java](../../tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/seguranca/SegurancaConfiguracao.java) (`linhas 74–81`), adicionar `HttpMethod.GET` para `"/backend/loja/wishlist/publica/*"` em `.permitAll()`, mantendo `/backend/loja/wishlist/**` e `POST /backend/loja/wishlist/publica/*/presentes/**` autenticados.
   - Em [AutenticacaoRecurso.java](../../tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/seguranca/AutenticacaoRecurso.java) e [AutenticacaoControlador.java](../../tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/seguranca/AutenticacaoControlador.java), adicionar o objeto plano `wishlist` (`WishlistAutorizacoes`) no nível raiz, mantendo compatibilidade com os testes existentes.
4. **Wiring de `WishlistAlertaObserver` em `LojaInfraConfiguracao.java` e Padrão JPA D5:**
   - Em [LojaInfraConfiguracao.java](../../tcghub/infraestrutura/src/main/java/com/cesar/tgchub/tcghub/infraestrutura/loja/LojaInfraConfiguracao.java) (`linhas 63–69`), declarar `@Bean WishlistAlertaObserver` (implementando os métodos exatos de `IPedidoEventoObserver` — com `aoCriarPedido` como *no-op* — e `IWishlistAlertaObserver`, ignorando a menção legada na linha `304` de `docs/linguagem-onipresente/README.md`) e adicioná-lo à lista injetada em `pedidoEventoObserver(...)`, além de conectar `IWishlistAlertaObserver` a `CatalogoLojaServico`, `DisponibilidadeProdutoServico` e `DisponibilidadeEstoqueObserver` sem alterar pacotes de Lucas.
   - Em `WishlistRepositorioJpaImpl`, utilizar `PlatformTransactionManager` (`TransactionTemplate`) e executar `clear(); flush();` antes de repovoar coleções `@OneToMany` ordenadas (`IWL_`, `RPR_`, `NWL_`) com índices únicos `*_INDICE`; manter **zero `@Transactional` manual** nos controladores `ui-backend`, **zero `Optional`** em retornos `buscarPor*` e **zero anotações Spring** em `dominio-*`.
5. **Rotas Canônicas vs. Aliases e Higiene Git (`repo-guardian`):**
   - Em [frontend/src/routes/index.tsx](../../frontend/src/routes/index.tsx) (`linhas 86, 121, 157, 168`), as rotas canônicas do catálogo e pedidos são `/catalogo/:produtoId` e `/pedidos/:pedidoId` (com redirects de `/loja/produtos/:produtoId` e `/loja/pedidos/:pedidoId`). Assegurar consistência entre os links novos da wishlist e os redirects existentes.
   - Manter os **29 arquivos Eclipse IDE** pré-staged fora de todos os commits de `R4`, e nunca executar `git push` nem `docker compose down`.

---

## 5. Próximo Passo

- Parecer oficial da **Etapa 2 (Validar planejamento — Revalidação Iteração 2)** de **`R4 — Wishlist` (`loja / F003`)**: **APROVADO**, com registro complementar em [etapa-ricardo-4-planejamento-ia.md](../ai-interactions/etapa-ricardo-4-planejamento-ia.md).
- Em conformidade com [docs/team-ricardo.md](../team-ricardo.md) e o parâmetro `[skip-interview]`, prosseguir para a **Etapa 3 (Implementar)** (`dominio-loja`, `WishlistStepDefinitions`, `aplicacao`, `infraestrutura`, `ui-backend` e `frontend`).
