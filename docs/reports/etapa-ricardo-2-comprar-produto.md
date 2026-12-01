# Relatório de Auditoria — Etapas 4 e 5: Implementação e Validação de `R2 — Comprar produto` (`loja / F001`)

**Parecer Final:** **APROVADO**  
**Escopo Auditado:** Entrega completa ponta a ponta (Etapas 1 a 5 de [docs/team-ricardo.md](../team-ricardo.md)) da funcionalidade **`R2 — Comprar produto`** (`loja / F001`, `RF001`–`RF005`, `RN001`–`RN010`, `21` cenários BDD, `13` tabelas DBML, protótipos `R-P01`–`R-P09`), ponte real `PedidoEventoObserver` → `CompraVerificada` (`F003`), regressão integral de **Lucas Menezes (`92/92` cenários BDD)** e **`R1 — Minha coleção` (`9/9` cenários BDD)**, e preservação de **`R3`–`R4`** e do espaço de **Thiago Medeiros**.  
**Responsável pela Auditoria:** `Supervisor`  
**Data:** `2026-12-01`

---

## 1. Resumo Executivo

A implementação completa de **`R2 — Comprar produto`** (`loja / F001`), abrangendo planejamento validado (Etapas 1–2), backend D5 e step definitions (Etapa 3A), frontend standalone Stitch (Etapa 3B), suítes automatizadas e smoke test ao vivo em Docker/Vite (Etapa 4) e auditoria final (Etapa 5), recebeu parecer **`APROVADO`**:

- **BDD / Cucumber (`R2` — [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature)):** **`21/21` cenários passando** (`0` falhas, `0` erros, `0` ignorados, `0` `PendingException` em [ComprarProdutoStepDefinitions.java](../../tcghub/dominio-loja/src/test/java/com/cesar/tgchub/tcghub/dominio/loja/compra/ComprarProdutoStepDefinitions.java), cobrindo os **`97` métodos `@Dado`/`@Quando`/`@Entao`** sobre `CatalogoLojaServico`, `CarrinhoServico`, `EnderecoClienteServico`, `FreteServico`, `CompraServico`, `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver`).
- **Regressão Completa de Lucas Menezes (`92/92`) + `R1 — Minha coleção` (`9/9`) + `R2` (`21/21`) = `122/122` cenários reais 100% verdes:**
  - `dominio-loja`: `comprar-produto.feature` (**`21/21`**).
  - `dominio-comunidade` (`82/82` no total): `minha-colecao.feature` (**`9/9`**) + `perfil-e-amigos.feature` (**`26/26`**) + `decks-favoritos.feature` (**`15/15`**) + `abertura-preferida.feature` (**`16/16`**) + `avaliacao-de-cartas.feature` (**`16/16`**).
  - `dominio-adm`: `abertura.feature` (**`19/19`**).
- **Dry-Run Global (`dominio-adm,dominio-comunidade,dominio-loja`):** **`250/250`** (`126` `dominio-adm` + `82` `dominio-comunidade` + `42` `dominio-loja`, `0` falhas/erros/ignorados).
- **Backend Java 25 / Spring Boot `4.1.1` / D5 (`8/8` módulos):** compilação limpa com ErrorProne `2.50.0` + NullAway `0.14.1` (`BUILD SUCCESS` em `9.597 s`) e **`80/80` testes não-Cucumber** aprovados (`tcghub-dominio-loja` **`1/1`**, `tcghub-aplicacao` **`9/9`**, `tcghub-infraestrutura` **`46/46` `@DataJpaTest`**, `tcghub-ui-backend` **`24/24` `@SpringBootTest`**).
- **Frontend Standalone (`/frontend/` — React `19.3.0` + Vite `8.3.8` + Tailwind CSS v4):** `pnpm --dir frontend test` (`vitest run`) com **`24/24` arquivos / `63/63` testes passando** e `pnpm --dir frontend build` (`tsc -b && vite build`) com **`240` módulos transformados** e código de saída `0`.
- **Verificação ao Vivo Docker Compose + Vite (`:5173`) + PostgreSQL (`:15432`):** containers `tcghub-backend-1` (`:18080->8080`) e `tcghub-db-1` (`postgres:17-alpine`, `:15432->5432`) **`Up (healthy)`** sem execução de `docker compose down`; **`9/9` verificações E2E ao vivo** via proxy Vite `/backend` confirmaram rotas SPA (`HTTP 200`), autenticação `401`, CSRF `X-XSRF-TOKEN` (`403`), filtros/variantes (`RN001`), frete `PAC`/`SEDEX` e `422` (`RN003`), carrinho sem reserva de estoque (`RN002`), resumo `CARTAO` vs. `PIX` 5% no subtotal (`RN004`), privacidade `403` (`RN009`), recusa/retentativa sem reiniciar `expiraEm` (`RN007`), invalidação de tentativa pendente (`RN010`), pagamento aprovado (`RN006`) + ponte real **`CompraVerificada` (`F003`)** (habilitação `podeAvaliar: true` no pagamento e revogação/estorno no reembolso), e preservação de `PED-1001` e `R1 — Minha coleção`, com restauração limpa do PostgreSQL (`17` produtos, `17` estoques, `16` tarifas, `3` endereços, `1` pedido seed).
- **Conformidade Arquitetural, Trava GoF e Escopo:** uso exclusivo de **`Observer`** (`PedidoEventoObserver`, `DisponibilidadeEstoqueObserver` e ponte `CompraVerificadaPedidoObserver` em `infraestrutura.loja.compra`), **zero `Proxy`** em Ricardo, **zero `Observer`** em Lucas, **`Template Method`** restrito ao D5, grafo acíclico (`loja -> comunidade -> adm -> compartilhado`), zero Spring em `dominio-*`, zero `@Transactional` manual em `ui-backend`, `@NullMarked` em todos os pacotes novos, `BigDecimal` monetário, **`R3`–`R4`** e espaço de **Thiago Medeiros** intactos, totalizando **`180` arquivos** (`9` M1 + `2` M2 + `134` M3 + `33` M4 + `2` M6).

---

## 2. Auditoria de Arquitetura, D5, Trava GoF e Frontend Stitch

| Critério Auditado | Evidências Verificadas | Status |
| :--- | :--- | :---: |
| **Trava Rígida GoF (`Observer` exclusivo em Ricardo)** | `IPedidoEventoObserver` / `PedidoEventoObserver` (`dominio-loja.compra`), `IDisponibilidadeEstoqueObserver` / `DisponibilidadeEstoqueObserver` (`dominio-loja.estoque`) e ponte `CompraVerificadaPedidoObserver` (`infraestrutura.loja.compra`) implementam `Observer`. Varredura estática confirmou **`0` ocorrências de `Proxy`/`CGLIB`** em `dominio-loja/src/main` (`PROXY_IN_RICARDO_LOJA: []`) e **`0` ocorrências de `Observer`** nos pacotes de Lucas Menezes (`OBSERVER_IN_LUCAS_COMUNIDADE: []`, `OBSERVER_IN_LUCAS_ADM: []`). | Aprovado |
| **Grafo Acíclico & Isolamento (`R3`–`R4` / Thiago)** | [dominio-loja/pom.xml](../../tcghub/dominio-loja/pom.xml) depende unidirecionalmente de `dominio-compartilhado`, `dominio-adm` e `dominio-comunidade`; nenhum módulo upstream depende de `dominio-loja`. Varredura Git confirmou **`0` arquivos alterados de `R3`/`R4`** (`R3_R4_IN_GIT_STATUS: []`) e espaço de Thiago Medeiros intacto. | Aprovado |
| **Clean Architecture, D5, `@NullMarked` e `BigDecimal`** | Varredura estática confirmou **`0` imports `org.springframework`** em `dominio-loja/src/main` (`SPRING_IN_DOMINIO: []`), **`0` `@Transactional` manual** em `ui-backend/src/main` (`TX_IN_UI_BACKEND: []`) e **`0` pacotes sem `@NullMarked`** (`MISSING_NULLMARKED: []`) em todos os módulos (`dominio-loja`, `aplicacao`, `infraestrutura`, `ui-backend`). Modelo de domínio rico em `ProdutoLoja`, `EnderecoCliente`, `RegraTarifaFrete`, `Carrinho`, `DisponibilidadeProduto` e `Pedido`, com valores monetários em `BigDecimal` escala `2` (`HALF_UP`). | Aprovado |
| **Ponte `PedidoEventoObserver` → `CompraVerificada` (`F003`)** | `CompraVerificadaPedidoObserver` em `infraestrutura.loja.compra` observa `notificarPagamentoAprovado` (acionando `CompraVerificadaServico.registrarCompraPaga` com `card_set_id`) e `notificarPedidoReembolsado` (acionando `AvaliacaoProdutoServico.invalidarPorReembolso`), mantendo zero `Observer` nos pacotes de Lucas e validado tanto em `LojaControladoresTest` (`@SpringBootTest`) quanto no smoke test ao vivo (`F003` `podeAvaliar` `true` → reembolso marcado em `comprasDoUsuario`). | Aprovado |
| **Modelagem DBML (`13` novas tabelas, `25` no total) & JPA** | [tcghub/docs/loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) modelam as `13` tabelas de `R2` (`PRD_`, `EST_`, `RES_`, `CAR_`, `ICA_`, `END_`, `TRF_`, `PED_`, `IPE_`, `TPA_`, `ENV_`, `EVP_`, `CPA_`), totalizando `25` prefixos únicos de 3 letras sem colisão no monorepo. Persistência validada por `11` novos `@DataJpaTest` em `infraestrutura.loja.*` (`46/46` no módulo). | Aprovado |
| **Frontend Standalone Stitch (`/frontend/`)** | Implementado em [frontend/src/features/store/checkout/](../../frontend/src/features/store/checkout/pages/StoreCatalogPage.tsx) (`R-P01` `StoreCatalogPage`, `R-P02` `ProductDetailPage`, `R-P03` `CartPage` & `CheckoutPage`, `R-P04`/`R-P05` `AddressSelectorModal`/`AddressFormModal`, `R-P06`/`R-P07` `PaymentMethodPanel`/`PaymentFailureBanner`, `R-P08` `MyOrdersPage`, `R-P09` `OrderTrackingPage`), store [storeUiStore.ts](../../frontend/src/stores/storeUiStore.ts), rotas `/loja/*` em [routes/index.tsx](../../frontend/src/routes/index.tsx), [HeaderNavbar.tsx](../../frontend/src/components/layout/HeaderNavbar.tsx), [authApi.ts](../../frontend/src/features/auth/api/authApi.ts) e atalho `Comprar na Loja` em [CardReviewDetailPage.tsx](../../frontend/src/features/community/reviews/pages/CardReviewDetailPage.tsx), com **`0` Bootstrap e `0` Angular** (`BOOTSTRAP_ANGULAR_FRONTEND: []`), sem Boleto, Escrow ou Wishlist R4. | Aprovado |
| **Governança Git, Higiene e Segurança** | `180` arquivos estritamente pertencentes a `R2` (`178` de M1–M4 + `2` relatórios finais da Etapa 5). Zero arquivos `.env`, `target/`, `node_modules/`, `dist/`, `.DS_Store` ou temporários. Zero `git push` e zero `docker compose down`. | Aprovado |

---

## 3. Resultados Reais dos Testes Executados (Etapa 4)

### 3.1 BDD / Cucumber (`JAVA_HOME="/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"`)

1. **`R2 — Comprar produto` (`comprar-produto.feature`)**:
   - Resultado: **`Tests run: 21, Failures: 0, Errors: 0, Skipped: 0`** — **`BUILD SUCCESS`** (`1.504 s`, `0` `PendingException` em `ComprarProdutoStepDefinitions.java`).
2. **Regressão `dominio-comunidade` (`R1` + Lucas em `comunidade`)**:
   - Resultado: **`Tests run: 82, Failures: 0, Errors: 0, Skipped: 0`** — **`BUILD SUCCESS`** (`1.616 s`; `9/9` `minha-colecao` + `73/73` Lucas).
3. **Regressão Lucas em `dominio-adm` (`abertura.feature`)**:
   - Resultado: **`Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`** — **`BUILD SUCCESS`** (`1.190 s`; total Lucas = **`92/92`**, total real acumulado = **`122/122`**).
4. **Dry-Run Global Cucumber (`dominio-adm,dominio-comunidade,dominio-loja`)**:
   - Resultado: **`250/250`** (`tcghub-dominio-adm`: `126`, `tcghub-dominio-comunidade`: `82`, `tcghub-dominio-loja`: `42`, `0` falhas/erros/ignorados, **`BUILD SUCCESS`** em `1.965 s`).

### 3.2 Persistência JPA, Aplicação e BFF REST

1. **Compilação com ErrorProne `2.50.0` + NullAway `0.14.1`**:
   - Comando: `mvn -o -f tcghub/pom.xml clean test-compile -pl ui-backend -am`
   - Resultado: **`8/8` módulos** com **`0` erros — `BUILD SUCCESS`** (`9.597 s`).
2. **Suítes Unitárias, `@DataJpaTest` e `@SpringBootTest` (`80/80`)**:
   - Comando: `mvn -o -f tcghub/pom.xml test -pl ui-backend -am -Dtest='!CucumberTests' -Dsurefire.failIfNoSpecifiedTests=false`
   - Resultado: **`80/80` testes aprovados** (`0` falhas, `0` erros, `0` ignorados, **`BUILD SUCCESS`** em `21.926 s`):
     - **`tcghub-dominio-loja` (`1/1`)**: `CarrinhoServicoTest` (`1`).
     - **`tcghub-aplicacao` (`9/9`)**: `ColecaoPessoalAplicacaoServicoTest` (`4`), `PedidoAplicacaoServicoTest` (`5`).
     - **`tcghub-infraestrutura` (`46/46` `@DataJpaTest`)**: `35` existentes (Lucas + `R1`) + `11` novos de `R2` (`EnderecoClienteRepositorioTest` `1`, `ProdutoLojaRepositorioTest` `2`, `CarrinhoRepositorioTest` `2`, `RegraTarifaFreteRepositorioTest` `1`, `PedidoRepositorioTest` `2`, `PedidoAplicacaoRepositorioTest` `1`, `DisponibilidadeProdutoRepositorioTest` `2`).
     - **`tcghub-ui-backend` (`24/24` `@SpringBootTest`)**: `17` existentes (Lucas + `R1`) + `7` novos em [LojaControladoresTest.java](../../tcghub/ui-backend/src/test/java/com/cesar/tgchub/tcghub/ui/backend/loja/compra/LojaControladoresTest.java) (`7`).

### 3.3 Frontend Standalone (`/frontend/`)

- **`pnpm --dir frontend test` (`vitest run`)**: **`Test Files 24 passed (24)`**, **`Tests 63 passed (63)`**, código de saída `0` (`3.45 s`), incluindo as `6` novas suítes de `R2` (`storeUiStore.test.ts`, `HeaderNavbarStoreCompat.test.tsx`, `StoreCatalogPage.test.tsx`, `ProductDetailPage.test.tsx`, `CartAndCheckoutPage.test.tsx`, `MyOrdersAndTrackingPage.test.tsx`) e preservação integral de `CardReviewDetailPage.test.tsx` e `R1`.
- **`pnpm --dir frontend build` (`tsc -b && vite build`)**: **`✓ 240 modules transformed.`**, código de saída `0` (`117 ms`).

### 3.4 Verificação ao Vivo nos Containers Docker e Vite (Sem `docker compose down`)

- **Containers Docker ativos ([tcghub/compose.yaml](../../tcghub/compose.yaml))**: reconstruídos e iniciados via `POSTGRES_PORT=15432 BACKEND_PORT=18080 docker compose -f tcghub/compose.yaml up -d --build --wait` (**sem executar `docker compose down`**):
  - `tcghub-backend-1`: `Up (healthy)` em `0.0.0.0:18080->8080/tcp`
  - `tcghub-db-1` (`postgres:17-alpine`): `Up (healthy)` em `0.0.0.0:15432->5432/tcp`
- **Smoke Test E2E ao vivo (`9/9` checks passando via `http://localhost:5173` + proxy `/backend` + PostgreSQL `:15432`)**:
  1. Rotas SPA (`/loja/catalogo`, `/loja/carrinho`, `/loja/checkout`, `/loja/pedidos`, `/comunidade/colecao`, `/comunidade/avaliacoes`): `HTTP 200` com `<div id="raiz">`.
  2. Acesso não autenticado a `/backend/loja/catalogo/produtos`: `401`.
  3. `GET /backend/autenticacao`: autorizações planas `produtoLoja`, `carrinho`, `enderecoCliente`, `pedido` (`reembolsar: true`) e `colecaoPessoal` + cookie `XSRF-TOKEN`.
  4. Catálogo com filtros (`OP-01`, `Vermelho`) e detalhe de produto com variantes `Near Mint` e `Played` (`RN001`).
  5. Simulação de frete `PAC`/`SEDEX` para `01310-100` (`400g`) e `422` para `99999-999` (`50000g`) (`RN003`).
  6. Carrinho com bloqueio CSRF (`403`), rejeição de quantidade `0` (`422`), consolidação de itens e preservação do estoque disponível sem reserva antecipada (`RN001`/`RN002`).
  7. Resumo de checkout comparando `CARTAO` (`desconto = 0`) e `PIX` (`5%` apenas no subtotal) (`RN004`).
  8. Ciclo completo do pedido: criação `PENDENTE` com reserva de estoque, bloqueio `403` para outro usuário (`lucas`, `RN009`), recusa preservando `expiraEm` (`RN007`), retentativa `PIX` preservando `expiraEm`, troca `PIX` → `CARTAO` invalidando tentativa pendente (`INVALIDADA`, `RN010`), confirmação de pagamento `PAGO` (`RN006`) habilitando `podeAvaliar: true` em `F003` (`CompraVerificada`), e reembolso `REEMBOLSADO` propagando reembolso em `comprasDoUsuario` de `F003`.
  9. Preservação de `PED-1001` (`ricardo`, `PAGO`, `BR123456789`) e da coleção pessoal de `R1`.
- **Restauração Limpa Verificada via `psql`:** `prd_produto = 17`, `est_disponibilidade_produto = 17`, `trf_tarifa_frete = 16`, `end_endereco_entrega = 3`, `ped_pedido = 1`, `cpe_colecao_pessoal = 4`, `icp_item_colecao_pessoal = 12`, `cot_cotacao_referencia = 12`.

---

## 4. Matriz Consolidada — Cobertura `R2` (`RN001`–`RN010`) e Inventário de Entregas

### 4.1 Cobertura `RN001`–`RN010` (`comprar-produto.feature` ↔ Backend ↔ Frontend)

| Regra (`F001.md`) | Cenários BDD (`21/21`) | Backend D5 / JPA / BFF | Frontend Stitch (`/frontend/`) | Status |
| :--- | :--- | :--- | :--- | :---: |
| **RN001** (Catálogo, variantes e quantidade positiva ≤ disponível) | Cenários `1`, `2`, `5`, `6`, `7` | `ProdutoLoja`, `CatalogoLojaServico`, `DisponibilidadeProduto`, `Carrinho`, `CatalogoLojaControlador`, `CarrinhoControlador` | `R-P01` `StoreCatalogPage`, `R-P02` `ProductDetailPage`, `CartPage` | Coberta (`100%`) |
| **RN002** (Carrinho sem reserva; pedido `PENDENTE` 30 min e preço congelado) | Cenários `3`, `4`, `8`, `9` | `Carrinho` sem reserva, `Pedido.criar`, `DisponibilidadeEstoqueObserver`, `PedidoEventoObserver` | `CartPage`, `CheckoutPage`, `OrderSummaryCard` | Coberta (`100%`) |
| **RN003** (Frete `PAC`/`SEDEX` por CEP e peso) | Cenários `10`, `11` | `RegraTarifaFrete`, `FreteServico`, `FreteControlador` (`422` sem tarifa) | `ShippingSimulatorCard` (`R-P02`/`R-P03`) | Coberta (`100%`) |
| **RN004** (Desconto 5% `PIX` apenas no subtotal) | Cenário `12` | `Pedido.{calcularSubtotal,calcularDesconto,calcularTotal}`, `/pedidos/resumo` | `OrderSummaryCard`, `PaymentMethodPanel` (`R-P06`) | Coberta (`100%`) |
| **RN005** (Snapshot de `EnderecoEntrega` no pedido) | Cenário `13` | `EnderecoCliente.paraSnapshotEntrega`, `EnderecoClienteControlador`, snapshot em `PED_PEDIDO` | `AddressSelectorModal` (`R-P04`), `AddressFormModal` (`R-P05`) | Coberta (`100%`) |
| **RN006** (Pagamento aprovado idempotente + ponte `CompraVerificada`) | Cenário `14` | `CompraServico.confirmarPagamento`, `DisponibilidadeEstoqueObserver.aoAprovarPagamento`, `CompraVerificadaPedidoObserver` | `PaymentMethodPanel` + invalidação `['comunidade', 'avaliacao-produto']` | Coberta (`100%`) |
| **RN007** (Falha de pagamento e retentativa sem reiniciar prazo) | Cenário `15` | `Pedido.{recusarTentativa,iniciarTentativa}`, `/recusar-pagamento`, `/tentativas` | `PaymentFailureBanner` (`R-P07`) com cronômetro regressivo | Coberta (`100%`) |
| **RN008** (Expiração após 30 min e liberação de reservas) | Cenários `16`, `17` | `CompraServico.expirarPedidosPendentes`, `DisponibilidadeEstoqueObserver.aoCancelarOuExpirarPedido`, `/pedidos/expirar` | Bloqueio de pagamento/retentativa quando expirado/cancelado (`R-P07`/`R-P08`) | Coberta (`100%`) |
| **RN009** (Privacidade do histórico e rastreamento) | Cenário `21` | `PedidoAplicacaoServico`, validação proprietário (`403`), `Envio`, `EventoPedido` | `MyOrdersPage` (`R-P08`), `OrderTrackingPage` (`R-P09`), `OrderTimelineCard` | Coberta (`100%`) |
| **RN010** (Invalidação de tentativa e conciliação tardia/divergente) | Cenários `18`, `19`, `20` | `TentativaPagamento` (`INVALIDADA`), `ConciliacaoPagamento` (`CPA_CONCILIACAO_PAGAMENTO`) | Histórico de tentativas (`INVALIDADA`/`RECUSADA`) e conciliações em `R-P06`/`R-P09` | Coberta (`100%`) |

### 4.2 Inventário Consolidado das Entregas (`180` Arquivos)

| Marco / Escopo | Arquivos | Detalhamento Verificado |
| :--- | :---: | :--- |
| **M1 — Planejamento (`Architect` + `Designer`)** | **`9`** | `F001.md`, `loja/projeto.cml`, `loja/projeto.dbml`, `tcghub/docs/projeto.dbml`, `etapa-ricardo-2-comprar-produto.md`, `linguagem-onipresente`, `user-story-map`, `context-mapper`, `prototipos` |
| **M2 — Auditoria de Planejamento (`Supervisor`)** | **`2`** | `docs/reports/etapa-ricardo-2-planejamento.md`, `docs/ai-interactions/etapa-ricardo-2-planejamento-ia.md` |
| **M3 — Backend D5, BDD e Ponte `CompraVerificada`** | **`134`** | `dominio-loja` (`71`), `ComprarProdutoStepDefinitions.java` (`1`), `aplicacao` (`9`), `infraestrutura` (`42`), `ui-backend` (`11`) |
| **M4 — Frontend Standalone Stitch (`/frontend/`)** | **`33`** | `storeUiStore{.ts,.test.ts}`, `features/store/checkout/*` (`25`), integrações `HeaderNavbar`, `ErrorFallback`, `authApi`, `routes/index.tsx`, `CardReviewDetailPage.tsx` e `HeaderNavbarStoreCompat.test.tsx` (`6`) |
| **M6 — Auditoria Final Etapa 5 (`Supervisor`)** | **`2`** | `docs/reports/etapa-ricardo-2-comprar-produto.md`, `docs/ai-interactions/etapa-ricardo-2-comprar-produto-ia.md` |
| **Total `R2 — Comprar produto`** | **`180`** | **100% contabilizados; `0` alterações em `R3`–`R4`, `0` regressões em Lucas (`92/92`) e `R1` (`9/9`), espaço de Thiago intacto** |

---

## 5. Veredito e Consolidação Git

- **Veredito Final (`Etapa 5`):** **`APROVADO`**.
- **Consolidação (`repo-guardian`):** commits incrementais locais em inglês no padrão Conventional Commits (plano de `9` commits por camada/etapa definido na Seção 8 de [etapa-ricardo-2-comprar-produto.md](../plans/etapa-ricardo-2-comprar-produto.md)), sem `.env`/`target/`/`node_modules/`, sem `git push` e sem `docker compose down`.
