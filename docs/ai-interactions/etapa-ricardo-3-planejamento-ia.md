# Registro de Interação com IAs — Planejamento `R3 — Recomendação de cartas` (`loja / F002`)

Este documento registra as interações com Inteligência Artificial realizadas durante a **Etapa 1 (Planejar)** e **Etapa 2 (Validar Planejamento)** da funcionalidade **`R3 — Recomendação de cartas`** (`loja / F002` — equipe Ricardo Freitas), em conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md) e o requisito da disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf)).

---

## 1. Identificação da Sessão

- **Fase / Etapa:** Etapas 1 e 2 — Planejamento e Validação (`R3 — Recomendação de cartas` / `loja / F002`)
- **Data:** 2026-12-01
- **Gate de Planejamento:** Execução das Etapas 1 e 2 sem criação ou alteração de código-fonte (`.java`, `.sql`, `.ts`, `.tsx`, `.css`, `.xml`) antes da auditoria do `Supervisor` e da aprovação de Gate.
- **Orquestração:** Antigravity / Teamwork multiagente (`Architect`, `Designer` e `Supervisor`).

---

## 2. Decisões Arquiteturais e de Design Consolidadas

1. **Trava Rígida GoF Exclusiva — `Observer` via `PedidoEventoObserver` → `RecomendacaoPerfilObserver` (`Architect`):**
   - Modelagem de `RecomendacaoPerfilObserver` (`com.cesar.tgchub.tcghub.dominio.loja.recomendacao`) conectado ao sujeito `PedidoEventoObserver` (`com.cesar.tgchub.tcghub.dominio.loja.compra`) em Java puro, sem anotações Spring em `dominio-loja` e com registro via `@Bean` em `LojaInfraConfiguracao`.
   - Eventos suportados com deduplicação persistente (`EPR_EVENTO_PERFIL_RECOMENDACAO`): `aoAprovarPagamento`, `aoReembolsarPedido`, `aoConfirmarPagamentoEvento` e `aoConfirmarReembolsoEvento`, garantindo **`0` ocorrências de `Proxy`** nas classes de Ricardo e **`0` ocorrências de `Observer`** nos pacotes e agregados CML de Lucas Menezes.
2. **Modelagem D5 de `loja` e Especificação Matemática do Motor de Compatibilidade (`Architect`):**
   - Refinamento de [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) com os agregados/entidades raiz `PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta` e `EventoPerfilRecomendacao`, além dos `ValueObject`s `FaixaPreco`, `CorId`, `TipoCartaId`, `RaridadeId`, `Recomendacao`, `ResultadoRecomendacao` e dos serviços `PreferenciasUsuarioServico`, `RecomendacaoServico` e `RecomendacaoPerfilObserver`, mantendo o grafo acíclico `loja -> comunidade -> adm -> compartilhado` e preservando `Wishlist` (`R4`) intacto.
   - Especificação exata em [etapa-ricardo-3-recomendacao-de-cartas.md](../plans/etapa-ricardo-3-recomendacao-de-cartas.md) da fórmula `S = 0,40 * H + 0,60 * P`, pesos `30/25/15/15/15`, peso `100%` para fonte única, exclusão de atributos não informados da normalização de `P`, semântica `OU`, teto de `25%` para multicoloridas, unicidade por `Carta` entre variantes comerciais, penalização fixa `-0,10` com piso `0,00` (`RN004`), disponibilidade `disponivel > 0` com revalidação ao adicionar ao carrinho (`RN005`) e fallback manual de `CartaPopular` (`RN006`).
3. **Modelo Relacional DBML `10.1.1` com 33 Prefixos Únicos (`Architect`):**
   - Adição das **8 tabelas de `R3`** em [loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) (`PRE_`, `PCO_`, `PCR_`, `PTC_`, `PRR_`, `CPO_`, `PCC_`, `EPR_`) e consolidação em [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml), sem colisão com os 25 prefixos já existentes, com identificadores 100% em maiúsculas, `*_INDICE` único nas 4 tabelas filhas, FKs idênticas às PKs de origem e `decimal(12,2)` em todos os campos monetários.
4. **Protótipo `R-P10`, Tokens Stitch, Harmonização BFF e Exclusões Explícitas (`Designer` + `Supervisor`):**
   - Inclusão da Seção `6.7` e atualização das Seções `1.1`, `2` e `7` em [docs/prototipos/README.md](../prototipos/README.md) mapeando **`R-P10`** (*Protótipo 10 — Aba de recomendações* / `image10.png` de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx)) para `/loja/recomendacoes`, modal `Personalizar Recomendações`, painel `Por quê?`, cards de insight e aba `Populares`, com todos os tokens verificados em [tokens.css](../../frontend/src/styles/tokens.css) e contrato `https://optcgapi.com`.
   - Harmonização de contratos JSON entre `docs/plans/etapa-ricardo-3-recomendacao-de-cartas.md` e `docs/prototipos/README.md` (`pontuacaoHistorico`, `pontuacaoPreferencias`, `criteriosAtendidos`, `ordenacao`, `insights`, `preferencias`, `recomendacoes`, `opcoesFiltro`), campos planos em `AutenticacaoRecurso` (`preferenciasUsuario`, `recomendacao`) e preservação do link placeholder `Wishlist` (`R4`) e da guarda `consultaCarrinho()` em `HeaderNavbar.tsx`.
   - Exclusão explícita de **`Compatíveis com seu Deck`**, **`Wishlist` / `"Tenho Interesse"` (`R4`)** e **produtos selados não-carta** (`BOOSTER_BOX` e `DECK`) em toda a documentação de planejamento.

---

## 3. Artefatos Produzidos e Validação (`Supervisor`)

- [tcghub/docs/loja/funcionalidades/F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) (`RF001`–`RF007`, `RN001`–`RN007` + contrato `optcgapi.com` + exclusões explícitas)
- [tcghub/docs/loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) (`PreferenciasUsuario`, `CartaPopular`, `PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `RecomendacaoServico`, `RecomendacaoPerfilObserver`)
- [tcghub/docs/loja/projeto.dbml](../../tcghub/docs/loja/projeto.dbml) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) (`PRE_`–`EPR_`, `33` tabelas e `33` prefixos únicos no monorepo)
- [docs/plans/etapa-ricardo-3-recomendacao-de-cartas.md](../plans/etapa-ricardo-3-recomendacao-de-cartas.md)
- [docs/linguagem-onipresente/README.md](../linguagem-onipresente/README.md) (`Seções 1–3, 11–12`)
- [docs/user-story-map/README.md](../user-story-map/README.md) (`Backbone A9`, `Seção 3.7`, `Seções 4–5`)
- [docs/context-mapper/README.md](../context-mapper/README.md) (`Seções 1, 3.2`)
- [docs/prototipos/README.md](../prototipos/README.md) (`Seção 1.1`, `Seção 2`, `Seção 6.7` `R-P10`, `Seção 7`)
- [docs/reports/etapa-ricardo-3-planejamento.md](../reports/etapa-ricardo-3-planejamento.md) (Parecer oficial Etapa 2: **APROVADO**)
- **Validação independente:** `100%` de rastreabilidade (`7/7` RFs e `7/7` RNs ↔ `10/10` cenários e `69` linhas de passo Gherkin em [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) ↔ `56` métodos em `RecomendacaoDeCartasStepDefinitions.java` — `25` `@Dado`, `10` `@Quando`, `21` `@Entao`), `5/5` arquivos `.cml` validados sem erros via Context Mapper CLI `v6.12.0` (`exit 0`), `33/33` prefixos DBML únicos sem colisões, `25/25` tokens Stitch presentes em `tokens.css`, trava GoF `Observer` exclusiva com `0` `Proxy` em Ricardo e `0` `Observer` nos pacotes Java/CML de Lucas (`412` arquivos `.java` escaneados), `0` imports Spring nos `196` `.java` de `dominio-*`, e `0` arquivos de código-fonte (`.java`, `.ts`, `.tsx`, `.css`, `.sql`, `.xml`) modificados.
