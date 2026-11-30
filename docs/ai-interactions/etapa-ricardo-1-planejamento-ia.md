# Registro de Interação com IAs — Planejamento `R1 — Minha coleção` (`comunidade / F005`)

Este documento registra as interações com Inteligência Artificial realizadas durante a **Etapa 1 (Planejar)** e **Etapa 2 (Validar Planejamento)** da funcionalidade **`R1 — Minha coleção`** (`comunidade / F005` — equipe Ricardo Freitas), em conformidade com [docs/team-ricardo.md](../team-ricardo.md), [tcghub/AGENTS.md](../../tcghub/AGENTS.md) e o requisito da disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf)).

---

## 1. Identificação da Sessão

- **Fase / Etapa:** Etapas 1 e 2 — Planejamento e Validação (`R1 — Minha coleção` / `comunidade / F005`)
- **Data:** 2026-11-28
- **Gate de Planejamento:** Execução ponta a ponta autorizada para `R1 — Minha coleção` (Etapas 1 e 2 sem código Java/SQL/React antes do Gate de Etapa 2)
- **Orquestração:** Antigravity / Teamwork multiagente (`Architect`, `Designer`, `Supervisor` e onda independente de verificação/auditoria)

---

## 2. Decisões Arquiteturais e de Design Consolidadas

1. **Trava Rígida GoF Exclusiva — `Observer` via `ColecaoPessoalObserver` (`Architect`):**
   - Definição do contrato `IColecaoPessoalObserver` e implementação `ColecaoPessoalObserver` em Java puro no pacote `com.cesar.tgchub.tcghub.dominio.comunidade.colecaopessoal` (zero anotações Spring em `dominio-*`).
   - Reação a dois eventos de domínio: `aoAtualizarCotacao(CotacaoReferencia)` (disparado por `CotacaoReferenciaServico`) e `aoAlterarAcervo(UsuarioIdentificador, CartaIdentificador)` (disparado por `ColecaoPessoalServico`), garantindo **zero `Proxy`** nas classes de Ricardo e **zero `Observer`** nos pacotes e agregados CML de Lucas Menezes (`linhas 1–307`).
2. **Promoção de `CotacaoReferencia` a Agregado Independente D5 (`Architect`):**
   - Modelagem de `CotacaoReferencia` como `Aggregate` próprio em [comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) (`CotacaoReferenciaIdentificador`, `CotacaoReferenciaRepository`, `CotacaoReferenciaServico`) para calcular o `Valuation` por chave `(carta, idioma, condicao)` sem atribuir `0` quando ausente (`parcial = true` + `itensSemCotacao`, `RN005`).
3. **Propriedade de `ColecaoIdentificador` em `adm` e Grafo Acíclico (`Architect`):**
   - Manutenção de `ColecaoIdentificador` no subdomínio `adm` ([adm/projeto.cml](../../tcghub/docs/adm/projeto.cml), linhas `97–99`), respeitando `comunidade Downstream-Upstream adm -> compartilhado` e prevendo apenas o Value Object mínimo em `tcghub/dominio-adm` na Etapa 3A (`M2`), sem implementar funcionalidades pendentes de Thiago Medeiros.
4. **Desacoplamento `ICatalogoCartaConsulta` vs. `IColecaoCartaConsulta` e Teste da Conta `"nami"` (`Architect`):**
   - Separação do catálogo global de cartas (`ICatalogoCartaConsulta` / `CatalogoCartaInfra`, preservando as 9 cartas de `ACERVO_PADRAO` para `AvaliacaoProdutoControlador` `F003`, enriquecimento de destaques em `PerfilComunitarioControlador` `F001` e busca em `Minha coleção`) da consulta real de posse (`IColecaoCartaConsulta` / `ColecaoCartaConsultaInfra` conectado ao repositório JPA de `ColecaoPessoal`).
   - Preservação de seeds em `ComunidadeConfiguracao` (`lucas`, `ricardo`, `u`) e planejamento explícito da adaptação de `ComunidadeControladoresTest.java:90-94` na Etapa 3A (`M2`) para validar coleção inicial vazia no cadastro real de `"nami"` e aparição de `OP01-001` após inclusão via `/backend/comunidade/colecao-pessoal/itens/incluir`.
5. **Modelo Relacional DBML `10.1.1` sem Colisão de Prefixos (`Architect`):**
   - Criação das tabelas `CPE_COLECAO_PESSOAL`, `ICP_ITEM_COLECAO_PESSOAL` e `COT_COTACAO_REFERENCIA` em [comunidade/projeto.dbml](../../tcghub/docs/comunidade/projeto.dbml) (e registro em [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml)), com prefixos únicos (`CPE_`, `ICP_`, `COT_`) dentre as 12 tabelas do monorepo, FK `CPE_ID`, índices únicos compostos e `decimal(12,2)`.
6. **Protótipos `R-P15` / `R-P16`, Tokens Stitch e Fidelidade a `TCGHub_Funcionalidades_Ricardo.docx` (`Designer`):**
   - Adição da Seção `6.5` em [docs/prototipos/README.md](../prototipos/README.md) usando os IDs **`R-P15`** (`Adicionar Carta à Coleção`) e **`R-P16`** (`Minha Coleção`), preservando intactos os IDs `P01`–`P20` de Lucas Menezes.
   - Alinhamento estrito às telas oficiais (`image15.png` e `image16.png` de [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx)) e aos tokens verificados em [tokens.css](../../frontend/src/styles/tokens.css) (Design System Stitch `18247718655827442438`, Tailwind CSS v4, zero Bootstrap/Angular), integrando `/comunidade/colecao`, `CommunitySubNav.tsx`, `HeaderNavbar.tsx`, `useProfileUiStore.ts` e `CollectionSummaryProfileCard` em `ProfilePage.tsx`.
7. **Contratos BFF REST, Autorizações e `optcgapi.com` + Guardrails M2/M3 (`Architect` + `Supervisor`):**
   - Exposição de `colecaoPessoal` em `AutenticacaoRecurso`, endpoints `/backend/comunidade/colecao-pessoal/{pesquisa,catalogo,perfil/{usuarioId}/resumo,posse/{cartaId},itens/incluir,itens/alterar,itens/excluir,visibilidade}` e preservação integral do contrato `https://optcgapi.com`.
   - Registro de 4 guardrails não-bloqueantes para as Etapas 3A/3B: projeção pública segura em `ResumoPublicoColecaoRecurso` (sem `itensSemCotacao` detalhados na `RN006`), padronização em `AvisoPosseColecaoRecurso`, unificação de nomes em `useCollectionUiStore` e passagem de `perfil.usuario` + `listarProgressos` / `valorEstimado` por coleção em `ProfilePage.tsx` e `ProgressoColecaoRecurso`.

---

## 3. Artefatos Produzidos e Validação (`Supervisor`)

- [tcghub/docs/comunidade/funcionalidades/F005.md](../../tcghub/docs/comunidade/funcionalidades/F005.md) (`RN001`–`RN007` + contrato `optcgapi.com`)
- [tcghub/docs/comunidade/projeto.cml](../../tcghub/docs/comunidade/projeto.cml) (`ColecaoPessoal`, `CotacaoReferencia`, `ColecaoPessoalObserver`)
- [tcghub/docs/comunidade/projeto.dbml](../../tcghub/docs/comunidade/projeto.dbml) e [tcghub/docs/projeto.dbml](../../tcghub/docs/projeto.dbml) (`CPE_`, `ICP_`, `COT_`)
- [docs/plans/etapa-ricardo-1-minha-colecao.md](../plans/etapa-ricardo-1-minha-colecao.md)
- [docs/linguagem-onipresente/README.md](../linguagem-onipresente/README.md) (`Seções 1–3, 9–10`)
- [docs/user-story-map/README.md](../user-story-map/README.md) (`Backbone A7`, `Seção 3.5`, `Seção 4`)
- [docs/context-mapper/README.md](../context-mapper/README.md) (`Seções 1–2, 3.2`)
- [docs/prototipos/README.md](../prototipos/README.md) (`Seção 2`, `Seção 6.5` `R-P15`/`R-P16`, `Seção 7`)
- [docs/reports/etapa-ricardo-1-planejamento.md](../reports/etapa-ricardo-1-planejamento.md) (Parecer oficial Etapa 2: **APROVADO**)
- **Validação:** `100%` de rastreabilidade (`7/7` RNs ↔ `9/9` cenários de [minha-colecao.feature](../../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature) ↔ `50` steps em `MinhaColecaoStepDefinitions.java` — `11` `@Dado`, `19` `@Quando`, `20` `@Entao`, cobrindo `61` linhas Gherkin), `4/4` arquivos `.cml` validados sem erros via Context Mapper CLI `6.12.0`, `12` tabelas DBML sem colisão de prefixos (`CPE_`, `ICP_`, `COT_`), trava GoF `Observer` exclusiva com zero `Proxy` em Ricardo e zero `Observer` em Lucas, e `0` arquivos de código (`.java`, `.sql`, `.ts`, `.tsx`, `.css`) modificados.
