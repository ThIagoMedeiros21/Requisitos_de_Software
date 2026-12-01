# Relatório de Auditoria — Etapa 2: Planejamento de `R2 — Comprar produto` (`loja / F001`)

**Parecer Final:** **APROVADO**  
**Escopo Auditado:** `R2 — Comprar produto` (`loja / F001`, Etapas 1 e 2 de [docs/team-ricardo.md](../team-ricardo.md)) — especificação funcional (`F001.md`), modelagem CML/DBML (`loja/projeto.cml`, `loja/projeto.dbml`, `tcghub/docs/projeto.dbml`), Linguagem Onipresente, User Story Map, Context Mapper, Protótipos de Alta Fidelidade Stitch (`R-P01`–`R-P09`), matriz de rastreabilidade 100%, ponte `PedidoEventoObserver` → `CompraVerificada` (`F003`) e plano técnico de implementação (sem código Java, SQL, CSS ou React implementado).  
**Responsável pela Auditoria:** `Supervisor`  
**Data:** 2026-11-30

---

## 1. Resumo Executivo

O planejamento completo de **`R2 — Comprar produto`** (`loja / F001`) produzido na Etapa 1 (`Architect`, `Designer` e harmonização M1) foi auditado de forma independente pelo `Supervisor`, recebendo parecer **APROVADO**:

- **Trava Rígida de Padrões GoF 100% respeitada:** uso exclusivo de **`Observer`** no escopo de Ricardo Freitas por meio de `PedidoEventoObserver` (`notificarPedidoCriado`, `notificarPagamentoAprovado`, `notificarPedidoCanceladoOuExpirado`, `notificarPedidoReembolsado`) e `DisponibilidadeEstoqueObserver` (`aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`) em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), além da ponte `CompraVerificadaPedidoObserver` planejada exclusivamente em `infraestrutura.loja.compra`. Varredura independente confirmou **0 ocorrências de `Proxy`** em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), na seção de Ricardo em [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) e nos pacotes Java de Ricardo (`colecaopessoal`, `/loja/`), bem como **0 ocorrências de `Observer`** nos `282` arquivos Java escaneados pertencentes aos pacotes de Lucas Menezes (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm.abertura`) e na seção de Lucas em [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml). **`Template Method`** permanece restrito às superclasses transversais do framework **D5**.
- **Rastreabilidade 100% verificada (`5/5` RFs e `10/10` RNs ↔ `21/21` cenários BDD ↔ `97` métodos de passo):** todos os **5 Requisitos Funcionais (`RF001`–`RF005`)** e as **10 Regras de Negócio (`RN001`–`RN010`)** de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) e [F001.md](../../tcghub/docs/loja/funcionalidades/F001.md) estão mapeados 1:1 aos **21 cenários** (`124` linhas de passo Gherkin) de [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) e aos **97 métodos de passo** (`31` `@Dado`, `28` `@Quando`, `38` `@Entao`, todos com `PendingException` conforme previsto antes da Etapa 3) em [ComprarProdutoStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/compra/ComprarProdutoStepDefinitions.java), aos **6 agregados** de R2 (`ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `Pedido`, `DisponibilidadeProduto`) + `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver` em [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml), às **13 tabelas** em [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml), à [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seção 10`), ao [User Story Map](../user-story-map/README.md) (backbone `A8`, `Seção 3.6`, `US-44`–`US-58`), ao [Context Mapper](../context-mapper/README.md), aos **9 protótipos** `R-P01`–`R-P09` em [docs/prototipos/README.md](../prototipos/README.md) (`Seção 2` e `Seção 6.6`) e ao plano técnico [etapa-ricardo-2-comprar-produto.md](../plans/etapa-ricardo-2-comprar-produto.md).
- **Validação Context Mapper CLI (`6.12.0`) e Grafo Acíclico (`loja -> comunidade -> adm -> compartilhado`):** execução direta do Context Mapper CLI retornou `has been validated without errors.` com código de saída `0` para todos os **5 arquivos `.cml`** (`compartilhado/projeto.cml`, `adm/projeto.cml`, `comunidade/projeto.cml`, `loja/projeto.cml` e `tcghub/docs/projeto.cml`). Em `ContextMap`, `loja` declara `Downstream-Upstream` apenas para `compartilhado`, `adm` e `comunidade`; nenhum módulo upstream (`dominio-compartilhado`, `dominio-adm`, `dominio-comunidade`) depende de `tcghub-dominio-loja`, e todos os módulos `dominio-*` existentes contêm **0 imports de `org.springframework`**.
- **DBML `10.1.1` sem colisão de prefixos (`25/25` prefixos únicos de 3 letras):** validação programática em todos os arquivos `tcghub/docs/*/projeto.dbml` confirmou **25 tabelas** e **25 prefixos únicos de 3 letras** (`ABR`, `AMI`, `APR`, `AVA`, `CAR`, `COT`, `CPA`, `CPE`, `CVE`, `DFA`, `END`, `ENV`, `EST`, `EVP`, `ICA`, `ICP`, `IPE`, `PCF`, `PCM`, `PED`, `PRD`, `RES`, `TPA`, `TRF`, `USR`), zero colisões com os 12 prefixos anteriores (`ABR`, `AMI`, `APR`, `AVA`, `COT`, `CPE`, `CVE`, `DFA`, `ICP`, `PCF`, `PCM`, `USR`), nomes de tabelas e colunas 100% em maiúsculas, `decimal(12,2)` em todas as colunas monetárias e **9/9 FKs** com nomes idênticos entre origem e destino.
- **Consistência de Contratos BFF, `AutenticacaoRecurso`, `HeaderNavbar`, Tokens Stitch e Exclusões de Escopo:** zero termos obsoletos encontrados entre o plano técnico, `prototipos/README.md`, `linguagem-onipresente/README.md` e `F001.md`; `AutenticacaoRecurso` padronizado com campos planos no nível raiz (`produtoLoja`, `disponibilidadeProduto`, `carrinho`, `enderecoCliente`, `pedido`); **28/28** tokens Stitch citados na Seção `6.6` verificados em [tokens.css](../../frontend/src/styles/tokens.css); e **Boleto**, **Escrow**, **`R3`** e **`R4 Wishlist`** explicitamente excluídos de `R2`.
- **Ausência total de código prematuro:** `git status --short` e `git diff --stat` confirmam exclusivamente os **9 arquivos de documentação e modelagem** da Etapa 1 (`6` modificados e `3` novos `.md`/`.dbml`) antes da publicação dos 2 relatórios da Etapa 2, com **zero** arquivos `.java`, `.sql`, `.ts`, `.tsx`, `.css` ou `.xml` criados ou alterados.

---

## 2. Checklist de Auditoria (Etapa 2)

| Critério Auditado | Artefatos e Evidências Verificadas | Status |
| :--- | :--- | :---: |
| **Especificação `F001` e Contrato `optcgapi.com`** | [F001.md](../../tcghub/docs/loja/funcionalidades/F001.md) — `RF001`–`RF005`, `RN001`–`RN010` completas (estoque `>= 1` e `<= disponível`, reserva 30 min e preço congelado, frete `PAC`/`SEDEX`, desconto 5% `PIX` apenas no subtotal, snapshot `EnderecoEntrega`, pagamento idempotente + ponte `CompraVerificada`, retentativa sem reinício de `expira_em`, expiração liberando reserva, privacidade `RN009`, invalidação de tentativa e conciliação `RN010`) e contrato `https://optcgapi.com`. | Aprovado |
| **Plano Técnico de Implementação (`R2`)** | [etapa-ricardo-2-comprar-produto.md](../plans/etapa-ricardo-2-comprar-produto.md) — matriz de rastreabilidade 100%, trava GoF `Observer`, prova de grafo acíclico, campos planos em `AutenticacaoRecurso`, 22 rotas/endpoints BFF REST `/backend/loja/...`, arquitetura React Stitch em `frontend/src/features/store/checkout/`, ponte `PedidoEventoObserver` → `CompraVerificada`, inventário por módulo, plano de testes e commits Conventional Commits em inglês. | Aprovado |
| **Rastreabilidade BDD (`21/21` cenários, `97` steps)** | [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) (`21` cenários, `124` linhas de passo Gherkin) e [ComprarProdutoStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/compra/ComprarProdutoStepDefinitions.java) (`97` métodos: `31` `@Dado`, `28` `@Quando`, `38` `@Entao`, todos com `PendingException` até a Etapa 3) — alinhamento 1:1 verificado. | Aprovado |
| **Modelagem CML & CLI (`6.12.0`) + Grafo Acíclico** | [compartilhado/projeto.cml](../../tcghub/docs/compartilhado/projeto.cml), [adm/projeto.cml](../../tcghub/docs/adm/projeto.cml), [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml), [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) e [tcghub/docs/projeto.cml](../../tcghub/docs/projeto.cml) — `5/5` arquivos validados via Context Mapper CLI `v6.12.0` (`exit 0`); grafo acíclico `loja -> comunidade -> adm -> compartilhado`; `0` anotações/imports Spring nos `110` arquivos Java de `dominio-*`. | Aprovado |
| **Modelagem DBML (`10.1.1`) & Prefixos Únicos** | [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) (`13` tabelas: `PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_`) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) — `25` tabelas e `25` prefixos únicos de 3 letras no monorepo, maiúsculas, `decimal(12,2)` e `9/9` FKs íntegras. | Aprovado |
| **Trava Rígida GoF (`Observer` exclusivo)** | `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver` em `loja`; `0` ocorrências de `Proxy` em Ricardo (`loja` e `colecaopessoal`); `0` ocorrências de `Observer` nos arquivos Java e CML de Lucas Menezes; `Template Method` restrito ao D5. | Aprovado |
| **DDD Preliminar & Documentação Compartilhada** | [Linguagem Onipresente](../linguagem-onipresente/README.md) (`Seções 1–3, 10`), [User Story Map](../user-story-map/README.md) (`A8`, `Seção 3.6`, `US-44`–`US-58`, `Seção 4`) e [Context Mapper](../context-mapper/README.md) (`Seções 1–2, 3.2`) atualizados sem alterar entregas de Lucas, `R1`, `R3`–`R4` ou espaço de Thiago. | Aprovado |
| **Protótipos Stitch, Tokens & Exclusões (`R-P01`–`R-P09`)** | [docs/prototipos/README.md](../prototipos/README.md) (`Seção 2`, `Seção 6.6`, `Seção 7`) — fiéis a `image1.png`–`image9.png` de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx), **28/28** tokens Stitch verificados em [tokens.css](../../frontend/src/styles/tokens.css), `0` termos obsoletos e exclusão explícita de `Boleto`, `Escrow` e `R4 Wishlist`. | Aprovado |
| **Ausência de Código Prematuro** | `git status --short` e `git diff --stat` confirmam zero alterações em `.java`, `.sql`, `.ts`, `.tsx`, `.css` ou `.xml`. | Aprovado |

---

## 3. Evidências Objetivas Executadas pelo Supervisor

### 3.1 Context Mapper CLI (`validar-modelo`)
Comando executado em `/Users/aether/Development/cesar/req/Requisitos_de_Software/tcghub` com OpenJDK 21 (`/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home`) e Maven `3.9.11`:
```text
=== VALIDATING: docs/compartilhado/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/compartilhado/projeto.cml' has been validated without errors.
EXIT=0
=== VALIDATING: docs/adm/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/adm/projeto.cml' has been validated without errors.
EXIT=0
=== VALIDATING: docs/comunidade/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/comunidade/projeto.cml' has been validated without errors.
EXIT=0
=== VALIDATING: docs/loja/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/loja/projeto.cml' has been validated without errors.
EXIT=0
=== VALIDATING: docs/projeto.cml ===
Context Mapper CLI v6.12.0
The CML file 'docs/projeto.cml' has been validated without errors.
EXIT=0
```

### 3.2 Validação DBML (Prefixos Únicos, Maiúsculas, `decimal(12,2)` e FKs)
```text
Total tables: 25, Unique 3-letter prefixes: 25
Prefixes: ['ABR', 'AMI', 'APR', 'AVA', 'CAR', 'COT', 'CPA', 'CPE', 'CVE', 'DFA', 'END', 'ENV', 'EST', 'EVP', 'ICA', 'ICP', 'IPE', 'PCF', 'PCM', 'PED', 'PRD', 'RES', 'TPA', 'TRF', 'USR']
  FK PCF_PERFIL_CARTA_FAVORITA.PCM_ID -> PCM_PERFIL_COMUNITARIO.PCM_ID | same_name=True target_exists=True
  FK ICP_ITEM_COLECAO_PESSOAL.CPE_ID -> CPE_COLECAO_PESSOAL.CPE_ID | same_name=True target_exists=True
  FK RES_RESERVA_ESTOQUE.EST_ID -> EST_DISPONIBILIDADE_PRODUTO.EST_ID | same_name=True target_exists=True
  FK ICA_ITEM_CARRINHO.CAR_ID -> CAR_CARRINHO.CAR_ID | same_name=True target_exists=True
  FK IPE_ITEM_PEDIDO.PED_ID -> PED_PEDIDO.PED_ID | same_name=True target_exists=True
  FK TPA_TENTATIVA_PAGAMENTO.PED_ID -> PED_PEDIDO.PED_ID | same_name=True target_exists=True
  FK ENV_ENVIO.PED_ID -> PED_PEDIDO.PED_ID | same_name=True target_exists=True
  FK EVP_EVENTO_PEDIDO.PED_ID -> PED_PEDIDO.PED_ID | same_name=True target_exists=True
  FK CPA_CONCILIACAO_PAGAMENTO.PED_ID -> PED_PEDIDO.PED_ID | same_name=True target_exists=True
DBML errors: []
```

### 3.3 Trava GoF, Grafo Acíclico, Tokens Stitch e BDD
- **BDD:** `21` cenários e `124` linhas de passo Gherkin em `comprar-produto.feature`; `97` métodos (`@Dado=31`, `@Quando=28`, `@Entao=38`, `PendingException=97`) em `ComprarProdutoStepDefinitions.java`.
- **Trava GoF:** `Proxy` em `loja/projeto.cml` = `0`; `Observer` na seção de Lucas de `comunidade/projeto.cml` = `0`; `Proxy` na seção de Ricardo de `comunidade/projeto.cml` = `0`; varredura em `282` arquivos `.java` retornou `Observer in Lucas Java files: []` e `Proxy in Ricardo Java files: []`.
- **Grafo Acíclico & D5:** `POM deps`: `dominio-compartilhado` (`[]`), `dominio-adm` (`dominio-compartilhado`), `dominio-comunidade` (`dominio-compartilhado`, `dominio-adm`), `dominio-loja` (`dominio-compartilhado`, a receber `dominio-adm` e `dominio-comunidade` na Etapa 3); `Spring annotations/imports` nos `110` arquivos `.java` de `dominio-*`: `[]`.
- **Tokens Stitch (`Seção 6.6` vs. `frontend/src/styles/tokens.css`):** `28/28` tokens validados (`bg-deep-navy`, `bg-error-container`, `bg-ocean-blue`, `bg-pure-white`, `bg-sky-tint`, `bg-status-positive-bg`, `bg-surface-container`, `bg-surface-container-low`, `border-ice-border`, `border-ocean-blue`, `border-steel-border`, `font-display-lg`, `font-headline-sm`, `font-headline-xl`, `font-label-sm`, `font-tabular-price`, `font-tabular-stat`, `gap-space-lg`, `gap-space-md`, `p-space-md`, `p-space-sm`, `shadow-level-4`, `text-deep-navy`, `text-ocean-blue`, `text-on-error-container`, `text-outline`, `text-pure-white`, `text-status-positive-text`), com `Missing Stitch tokens in Sec 6.6: []` e `0` termos obsoletos.
- **Git status antes dos relatórios da Etapa 2:** apenas `6` modificados (`docs/context-mapper/README.md`, `docs/linguagem-onipresente/README.md`, `docs/prototipos/README.md`, `docs/user-story-map/README.md`, `tcghub/docs/loja/projeto.cml`, `tcghub/docs/projeto.dbml`) e `3` novos (`docs/plans/etapa-ricardo-2-comprar-produto.md`, `tcghub/docs/loja/funcionalidades/`, `tcghub/docs/loja/projeto.dbml`) — zero código.

---

## 4. Pontos de Atenção / Guardrails Não-Bloqueantes para a Etapa 3

Os 4 guardrails abaixo foram confirmados contra os arquivos reais do repositório e **não bloqueiam** a aprovação da Etapa 2, devendo ser observados na implementação da Etapa 3:

1. **Preservação de `CardReviewDetailPage.test.tsx` e `HeaderNavbar.tsx`:** no arquivo atual [HeaderNavbar.tsx](../../frontend/src/components/layout/HeaderNavbar.tsx) (linhas `16–19` e `166–176`), o ícone de carrinho exibe `3` hardcoded e `emComunidade` marca qualquer rota fora de `adm/aberturas`, `avaliacoes` e `decks-favoritos`. Ao conectar o contador real via TanStack Query na Etapa 3, a consulta `GET /backend/loja/carrinho` **deve** ser habilitada somente quando `autenticado && Boolean(autorizacoesDe('carrinho')?.buscar)`, preservando o stub parcial de `CardReviewDetailPage.test.tsx` e mantendo `Catálogo` apontando para `/comunidade/avaliacoes` (`F003`).
2. **Ponte `CompraVerificadaPedidoObserver` em `infraestrutura.loja.compra` (`F003`):** verificou-se diretamente em [CompraVerificadaServico.java](../../tcghub/dominio-comunidade/src/main/java/com/cesar/tgchub/tcghub/dominio/comunidade/compraverificada/CompraVerificadaServico.java) (`registrarCompraPaga`) e [AvaliacaoProdutoServico.java](../../tcghub/dominio-comunidade/src/main/java/com/cesar/tgchub/tcghub/dominio/comunidade/avaliacaoproduto/AvaliacaoProdutoServico.java) (`invalidarPorReembolso`, que chama `compraVerificadaServico.registrarReembolso`) que ambos aceitam `(UsuarioIdentificador, PedidoIdentificador, ProdutoIdentificador)` do pacote `compraverificada`. Na Etapa 3, `CompraVerificadaPedidoObserver` deve traduzir para `cartaId` (`card_set_id`) quando `produtoLoja.getCarta().isPresent()` e verificar `existePorUsuarioEPedidoEProduto` antes de chamar `invalidarPorReembolso`.
3. **Padrão JPA para listas `@OneToMany` com índice único (`RES_`, `ICA_`, `IPE_`, `TPA_`, `EVP_`, `CPA_`):** nos repositórios de `DisponibilidadeProduto`, `Carrinho` e `Pedido`, utilizar `TransactionTemplate` + `existente.get<Lista>().clear(); repositorioJpa.flush();` antes de repovoar os itens filhos ordenados por `*_INDICE`, evitando violações de índice único no Hibernate.
4. **Isolamento estrito de escopo (`R3` / `R4` / `Boleto` / `Escrow`):** `PreferenciasUsuario` e `Wishlist` permanecem apenas modelados no `.cml` para etapas futuras, e nenhum fluxo ou UI de `Boleto`, `Escrow` ou ação de `Wishlist` deve ser implementado em `R2`.

---

## 5. Próximo Passo

- Parecer oficial da **Etapa 2 (Validar planejamento)** de **`R2 — Comprar produto` (`loja / F001`)**: **APROVADO**, com registro complementar em [etapa-ricardo-2-planejamento-ia.md](../ai-interactions/etapa-ricardo-2-planejamento-ia.md).
- Em conformidade com o **Gate de Confirmação** de [docs/team-ricardo.md](../team-ricardo.md), aguardar confirmação/avaliação para iniciar a **Etapa 3 (Implementar)** (`dominio-loja`, `ComprarProdutoStepDefinitions`, `aplicacao`, `infraestrutura`, `ui-backend` e `frontend`).
