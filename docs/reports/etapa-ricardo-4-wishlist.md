# Relatório de Auditoria — Etapas 4 e 5: Implementação e Validação de `R4 — Wishlist` (`loja / F003`)

- **Data:** 2026-12-05
- **Equipe / Responsável:** Ricardo Freitas (finalização de integrações, QA e auditoria na `main` sincronizada)
- **Funcionalidade:** `R4 — Wishlist compartilhável com presentes e alertas` (`loja / F003`)
- **Artefatos de Referência:** [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md), [etapa-ricardo-4-wishlist.md](../plans/etapa-ricardo-4-wishlist.md), [etapa-ricardo-4-planejamento.md](etapa-ricardo-4-planejamento.md), [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature), [team-ricardo.md](../team-ricardo.md)

---

## 1. Resumo Executivo

A implementação completa de **`R4 — Wishlist`** (`loja / F003`) foi consolidada e validada ponta a ponta, encerrando as **4 funcionalidades previstas para Ricardo Freitas (`R1`–`R4`)** sem qualquer regressão nas entregas de Lucas Menezes (`92/92` cenários BDD + carta easter egg Saulo na vitrine) e preservando o espaço de Thiago Medeiros (`adm`).

- **Sincronização Git:** Merge limpo de `origin/main` (`86763d4..4145886`) sobre a `main` local (`302c62a`) com **0 conflitos**.
- **Integração Frontend Concluída:** rotas `/loja/wishlist` (protegida) e `/loja/wishlist/publica/:token` (pública anônima) + aliases `/wishlist*`; `HeaderNavbar` desktop e gaveta mobile para autenticados; `ProfileWishlistPreview` aderente à `RN003` sem alterar o backend de perfil comunitário de Lucas; atalhos `"Adicionar à Wishlist"` em `ProductDetailPage` e `FavoriteCardsSection`; mascaramento integral de endereço (`RN007`) em `OrderTrackingPage` e na retomada de pagamento de `CheckoutPage` + selo de presente em `MyOrdersPage`.
- **Veredito Final:** **APROVADO** em todas as dimensões de conformidade arquitetural, BDD, testes de integração, frontend e ambiente live Docker/PostgreSQL.

---

## 2. Auditoria Independente de Arquitetura, D5, Trava GoF, Modelagem e Escopo

| Critério Auditado | Resultado | Evidência Verificada |
| :--- | :---: | :--- |
| **Trava GoF — `Observer` exclusivo em Ricardo (0 `Proxy`)** | **CONFORME** | `grep -rn "Proxy"` em `dominio-loja`, `colecaopessoal` e `ui-backend/loja`: **0 ocorrências** (`ZERO_PROXY_IN_RICARDO`). `WishlistAlertaObserver` implementa `IPedidoEventoObserver` e `IWishlistAlertaObserver`. |
| **Isolamento GoF — 0 `Observer` nos pacotes de Lucas** | **CONFORME** | `grep -rn "Observer"` nos pacotes de Lucas (`perfil`, `amizade`, `deckfavorito`, `avaliacaoproduto`, `compraverificada`, `aberturapreferida`, `adm/abertura`): **0 ocorrências** (`ZERO_OBSERVER_IN_LUCAS`). |
| **Grafo Acíclico (`loja -> comunidade -> adm -> compartilhado`)** | **CONFORME** | `dominio-loja` consome `IColecaoPessoalRepositorio` / `ColecaoPessoalServico` para `R1 RN007` sem introduzir dependência reversa em `dominio-comunidade`. |
| **Domínio Puro (0 Spring em `dominio-*`)** | **CONFORME** | `grep -rn "org\.springframework" dominio-*/src/main/java`: **0 ocorrências** (`ZERO_SPRING_IN_DOMINIO`). |
| **Zero `@Transactional` manual em `ui-backend`** | **CONFORME** | `grep -rn "@Transactional" ui-backend/src/main/java`: **0 ocorrências** (`ZERO_TRANSACTIONAL_IN_UIBACKEND`). |
| **Nulabilidade (`@NullMarked` / ErrorProne `2.50.0` / NullAway `0.14.1`)** | **CONFORME** | `mvn test-compile -pl ui-backend -am` concluído com **0 erros**. |
| **Modelagem Context Mapper (`.cml`)** | **CONFORME** | `5/5` arquivos (`projeto.cml`, `compartilhado`, `adm`, `comunidade`, `loja`) validados com Context Mapper CLI `v6.12.0` (`validated without errors`). |
| **Modelagem DBML (`37` prefixos únicos)** | **CONFORME** | `37/37` prefixos de 3 letras sem colisões (`WIS_`, `IWL_`, `RPR_`, `NWL_` adicionados). |
| **Exclusões Obrigatórias (`Escrow` / `Boleto` na UI de Wishlist)** | **CONFORME** | `grep -rniE "escrow\|boleto"` em `frontend/src/features/store/wishlist/{components,pages}` (excluindo `.test.`): **0 ocorrências**. |
| **Privacidade `RN003` no Perfil Comunitário** | **CONFORME** | `ProfileWishlistPreview` não expõe `tokenPublico` para visitantes nem altera `PerfilComunitarioControlador`; consulta `GET /backend/loja/wishlist` somente para o próprio usuário autenticado com permissão `wishlist.buscar`. |
| **Mascaramento Integral `RN007`** | **CONFORME** | Backend (`PedidoCompraControlador.paraDetalheRecurso`) mascara `enderecoEntrega` em todos os retornos de `PedidoDetalheRecurso`; frontend (`OrderTrackingPage` e `CheckoutPage`) exibe card dedicado `"Endereço protegido do destinatário"` sem expor campos crus. |

---

## 3. Resultados Verificados de Testes e Ambiente

### 3.1 Modelagem (`.cml` e DBML)
- `Context Mapper CLI v6.12.0`:
  - `docs/projeto.cml` — `validated without errors`
  - `docs/compartilhado/projeto.cml` — `validated without errors`
  - `docs/adm/projeto.cml` — `validated without errors`
  - `docs/comunidade/projeto.cml` — `validated without errors`
  - `docs/loja/projeto.cml` — `validated without errors`
- Verificação de prefixos DBML: **`37` prefixos únicos**, **0 colisões**.

### 3.2 BDD / Cucumber (`JAVA_HOME="/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"`)
| Escopo | Suíte / Feature | Cenários | Falhas / Erros | Status |
| :--- | :--- | :---: | :---: | :---: |
| **`R4` Isolado** | `dominio-loja` (`wishlist.feature`) | **11 / 11** | `0 / 0` (`0 PendingException`) | **PASSOU** |
| **Loja Completa (`R2`+`R3`+`R4`)** | `dominio-loja` (`CucumberTests`) | **42 / 42** | `0 / 0` | **PASSOU** |
| **Comunidade (`Lucas`+`R1`)** | `dominio-comunidade` (`CucumberTests`) | **82 / 82** | `0 / 0` | **PASSOU** |
| **ADM (`Lucas` — `abertura.feature`)** | `dominio-adm` (`abertura.feature`) | **19 / 19** | `0 / 0` | **PASSOU** |
| **Total Real Consolidado** | `92` Lucas + `51` Ricardo (`R1`–`R4`) | **143 / 143** | `0 / 0` | **PASSOU** |
| **Dry-Run Global Cucumber** | `dominio-adm` (`107`) + `dominio-comunidade` (`82`) + `dominio-loja` (`42`) | **231 / 231** | `0 / 0` | **PASSOU** |

### 3.3 Compilação ErrorProne/NullAway, Domínio, Aplicação, `@DataJpaTest` e `@SpringBootTest`
- **`dominio-adm`:** `AnimeThemesCatalogoProxyTest` (`3/3`).
- **`dominio-loja`:** `CarrinhoServicoTest` (`1/1`), `RecomendacaoDominioTest` (`4/4`), `WishlistDominioTest` (`7/7`).
- **`aplicacao`:** `11/11` testes (`ColecaoPessoalAplicacaoServicoTest` `4`, `PedidoAplicacaoServicoTest` `6`, `WishlistAplicacaoServicoTest` `1`).
- **`infraestrutura` (`@DataJpaTest`):** `62/62` testes em 26 classes (incluindo `WishlistRepositorioTest` `3/3`).
- **`ui-backend` (`@SpringBootTest`):** `38/38` testes em 10 classes (incluindo `WishlistControladorTest` `6/6`, `RecomendacaoControladorTest` `5/5`, `LojaControladoresTest` `7/7`, `VitrinePublicaControladorTest` `2/2`, `RecuperacaoSessaoTest` `1/1` e todos os controladores de comunidade/aberturas).

### 3.4 Frontend Standalone (`/frontend/`)
- **`pnpm test` (Vitest `5.1.1`):** **`33/33` arquivos de teste**, **`103/103` testes passando** (incluindo `MyWishlistPage.test.tsx` `5`, `SharedWishlistPage.test.tsx` `4`, `WishlistIntegrations.test.tsx` `5`, `wishlistUiStore.test.ts` `2`, `RecommendationsPage.test.tsx` `12`, `ProductDetailPage.test.tsx` `1`, `ProfilePage.test.tsx` `3`, `HeaderNavbarStoreCompat.test.tsx` `2`, `SauloEasterEgg.test.tsx` `2`).
- **`pnpm build` (`tsc -b && vite build`):** concluído com código de saída `0` (`dist/` gerado em `156ms`).

### 3.5 Ambiente Live Docker Compose, PostgreSQL (`:15432`) e Evidência E2E (Etapa 4)
- Reconstrução preservando volumes via `docker compose -f compose.yaml up -d --build --wait` (sem `docker compose down`): `tcghub-db-1` e `tcghub-backend-1` em estado **Healthy**.
- Validações executadas ao vivo contra `http://localhost:18080` e PostgreSQL `:15432`:
  1. Tabelas relacionais `R4` confirmadas no schema `public`: `iwl_item_wishlist`, `nwl_notificacao_wishlist`, `rpr_reserva_presente`, `wis_wishlist`.
  2. `GET /backend/autenticacao` (`ricardo`): expôs `wishlist: { incluir: true, buscar: true, alterar: true, excluir: true }`.
  3. `GET /backend/loja/wishlist` (`ricardo`): retornou seed idempotente (`publica: true`, `tokenPublico: "tok-ricardo-wishlist"`, `totalItens: 3`).
  4. `GET /backend/loja/wishlist/publica/tok-ricardo-wishlist` **sem login**: `HTTP 200`, `totalDesejos: 3`, `prontosParaPresente: 2`, **0** campos de endereço expostos (`RN003`/`RN007`).
  5. `GET /backend/loja/wishlist/publica/token-invalido-xyz`: `HTTP 404` (`RN003`).
  6. `GET /backend/loja/wishlist/posse/OP01-016` (`ricardo`): `HTTP 200` (`R1 RN007`).
  7. Ciclo CRUD (`incluir` -> `alterar` -> `excluir`): `HTTP 200` em todas as mutações com retorno a `totalItens: 3`.
  8. `POST /backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes/resumo` (`lucas`): `HTTP 200`, `valorTotal: 35.57`, `destinoMascarado: "Endereço protegido do destinatário"`.
  9. `POST /backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes` (`lucas`): criou `PED-1002` (`tipo: PRESENTE`, `destinatario: ricardo`, `enderecoEntrega.cep: "*****-***"`, `logradouro: "Endereço protegido do destinatário"`) e incrementou `quantidadeReservada`.
  10. `POST /backend/loja/pedidos/PED-1002/cancelar` (`lucas`): `HTTP 200`, status `CANCELADO`, endereço mantido mascarado e `WishlistAlertaObserver` liberou `ReservaPresente` (`quantidadeReservada` voltou a `0`, `RN010`).
  11. `GET /backend/loja/vitrine`: `HTTP 200` (4 seções intactas).
  12. Registro sintético `PED-1002` limpo do PostgreSQL, mantendo o banco no estado base (`PED-1001`, `3` itens de wishlist seeded, `0` reservas residuais).

---

## 4. Matriz Consolidada — Cobertura `R4` (`RN001`–`RN011` + `R1 RN007`)

| Regra | Descrição Sintética | BDD (`wishlist.feature`) | Backend (`dominio-loja` / `infra` / `ui-backend`) | Frontend (`/frontend/`) |
| :---: | :--- | :--- | :--- | :--- |
| **`RN001`** | Quantidade desejada positiva (`>= 1`) | Cenários 1 e 2 | `ItemWishlist`, `WishlistServico` (`422`) | `AddWishlistCardModal` + `MyWishlistPage` |
| **`RN002`** | Unicidade `(wishlist, carta, condicao)` | Cenário 3 | `Wishlist.adicionarItem`, `IWL_` unique | `AddWishlistCardModal` (detecção e `422`) |
| **`RN003`** | Privacidade padrão, token único, rotação e revogação | Cenário 4 | `Wishlist`, `WishlistPublicaControlador` (`permitAll` GET) | `WishlistSharingBar`, `SharedWishlistPage`, `ProfileWishlistPreview` |
| **`RN004`** | Item indisponível visível, compra bloqueada | Cenário 5 | `WishlistAplicacaoServico`, `PresenteServico` (`422`) | `WishlistCardItem`, `SharedWishlistPage` |
| **`RN005`** | Alerta de menor preço compatível | Cenário 6 | `WishlistAlertaObserver`, `CatalogoLojaServico` | `WishlistAlertsDrawer`, `MyWishlistPage` |
| **`RN006`** | Alerta de reposição de estoque | Cenário 7 | `WishlistAlertaObserver`, `DisponibilidadeEstoqueObserver` | `WishlistAlertsDrawer`, `MyWishlistPage` |
| **`RN007`** | Ocultação integral de endereço do destinatário | Cenário 8 | `WishlistPublicaControlador`, `PedidoCompraControlador` | `GiftCheckoutModal`, `OrderTrackingPage`, `CheckoutPage` |
| **`RN008`** | Validação de endereço válido do proprietário | Cenário 9 | `PresenteServico.comprarPresente` (`422`) | `SharedWishlistPage`, `GiftCheckoutModal` |
| **`RN009`** | Limite de presentes independente de compras pessoais | Cenário 10 | `ItemWishlist.quantidadeRestante`, `PresenteServico` | `SharedWishlistPage`, `GiftCheckoutModal` |
| **`RN010`** | Ciclo de reserva (`RESERVADA -> ADQUIRIDA / LIBERADA`) | Cenário 11 | `ReservaPresente`, `WishlistAlertaObserver` | `GiftCheckoutModal`, `CheckoutPage`, `OrderTrackingPage` |
| **`RN011`** | Histerese sem spam na transição `falso -> verdadeiro` | Cenários 6 e 7 | `ItemWishlist` flags + `NotificacaoWishlist` (`NWL_`) | `WishlistAlertsDrawer` |
| **`R1 RN007`** | Aviso não bloqueante de posse na coleção pessoal | Cenário 1 | `WishlistServico` + `GET /backend/loja/wishlist/posse/{cartaId}` | `AddWishlistCardModal`, `WishlistCardItem` |

---

## 5. Veredito e Consolidação Git

- **Veredito Final (Etapas 4 e 5):** **APROVADO**.
- **Higiene Git:** zero arquivos Eclipse IDE (`.project`, `.classpath`, `.settings/`), zero `.env`, zero `target/`/`node_modules/`. Commits consolidados localmente em inglês (Conventional Commits), sem `git push` automático.
