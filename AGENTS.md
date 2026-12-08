# AGENTS.md — TCGHub (ponto de entrada para agentes de todas as equipes)

> [!IMPORTANT]
> Este é o **primeiro arquivo que qualquer agente deve ler** neste repositório, de qualquer equipe (Lucas Menezes, Ricardo Freitas ou Thiago Medeiros).
> Ele define as regras **comuns e inegociáveis** do projeto. Os detalhes técnicos do monorepo Java estão em [tcghub/AGENTS.md](tcghub/AGENTS.md), e a orquestração de cada integrante está em `docs/team-<integrante>.md`.
> Em caso de conflito, vale a ordem: **este arquivo → [tcghub/AGENTS.md](tcghub/AGENTS.md) → `docs/team-<integrante>.md` → skills**.

## 1. Mapa de navegação

| Preciso de… | Onde está |
| :--- | :--- |
| Convenções técnicas do backend (pacotes, módulos Maven, D5, comandos) | [tcghub/AGENTS.md](tcghub/AGENTS.md) |
| Orquestração e escopo de uma equipe | [docs/team-lucas.md](docs/team-lucas.md), [docs/team-ricardo.md](docs/team-ricardo.md), [docs/team-thiago.md](docs/team-thiago.md) |
| Papéis dos agentes (6 papéis + `repo-guardian`) | [.agents/skills/](.agents/skills/) |
| Skills técnicas D5 (especificar, projetar, desenvolver) | [tcghub/.agents/skills/](tcghub/.agents/skills/) |
| Documento oficial da disciplina | [docs/requisitos/Trabalho_em_grupo.pdf](docs/requisitos/Trabalho_em_grupo.pdf) |
| RNs, cenários e telas de cada integrante | [docs/requisitos/](docs/requisitos/) (`TCGHub_Funcionalidades_<Integrante>.*`) |
| Cenários BDD (Gherkin) | `tcghub/dominio-<S>/src/test/resources/features/*.feature` |
| Modelos Context Mapper e DBML | `tcghub/docs/<S>/projeto.cml` e `tcghub/docs/<S>/projeto.dbml` |
| DDD preliminar (linguagem onipresente, User Story Map, protótipos) | [docs/linguagem-onipresente/](docs/linguagem-onipresente/README.md), [docs/user-story-map/](docs/user-story-map/README.md), [docs/prototipos/](docs/prototipos/README.md) |
| Visão estratégica unificada | [docs/context-mapper/README.md](docs/context-mapper/README.md) |
| Relatórios de auditoria e registros de IA | [docs/reports/README.md](docs/reports/README.md) e [docs/ai-interactions/README.md](docs/ai-interactions/README.md) |

## 2. Stack obrigatória

| Camada | Tecnologia obrigatória |
| :--- | :--- |
| Linguagem / backend | **Java 25** + **Spring Boot 4.1.1** + Framework D5 `1.0.0-SNAPSHOT` (monorepo Maven em `tcghub/`) |
| Persistência | **JPA / ORM** sobre banco **relacional**: PostgreSQL (Docker, `tcghub/compose.yaml`) e H2 (`@DataJpaTest`) |
| Apresentação web | Frontend standalone em `frontend/`: React 19 + Vite + Tailwind CSS v4 (Design System Stitch *Nautical Blue & White Marketplace*), TanStack Query, React Router e Zustand, consumindo o BFF REST de `tcghub/ui-backend` |
| BDD | **Cucumber 7.34.8** (Gherkin `# language: pt`) + JUnit Platform Suite + Mockito 5.23.0 |
| Modelagem | Context Mapper `.cml` + DBML `.dbml` |

Não é permitido trocar nenhum item dessa tabela sem aprovação do `Supervisor` e registro neste arquivo.

## 3. Arquitetura: Clean Architecture + DDD nos 4 níveis

1. **DDD preliminar**: linguagem onipresente, Mapa da História do Usuário e protótipos de alta fidelidade.
2. **DDD estratégico**: subdomínios `adm`, `comunidade`, `loja` e `compartilhado`, em grafo **estritamente acíclico** `loja → comunidade → adm → compartilhado`. `dominio-adm` **nunca** depende de `dominio-comunidade` nem de `dominio-loja`; quando precisar de dados deles, define uma **SPI** em `dominio-adm` implementada em `infraestrutura`.
3. **DDD tático**: agregados com exatamente 1 entidade raiz, objetos de valor, serviços de domínio e SPIs de repositório. Modelo anêmico é proibido.
4. **DDD operacional**: JPA em `infraestrutura`, projeções CQRS em `aplicacao`, BFF REST em `ui-backend` e telas em `frontend/`.

Regra de dependência da Clean Architecture: `dominio-*` não conhece Spring, JPA nem HTTP. As camadas externas dependem das internas, nunca o contrário.

## 4. Escopo: funcionalidades completas

Cada integrante entrega **4 funcionalidades de complexidade baixa**, conforme o enunciado da disciplina. Toda funcionalidade é **completa**: escrita, validações, regras de negócio, transições de estado e consulta, persistidas em banco relacional e expostas na web. **Funcionalidade apenas de leitura é proibida.**

| Integrante | Funcionalidade | Subdomínio | `.feature` | Cenários / Execuções | Status BDD |
| :--- | :--- | :---: | :--- | :---: | :--- |
| Lucas Menezes | Perfil e amigos | `comunidade` | `perfil-e-amigos.feature` | `26` / `26` | Implementado |
| Lucas Menezes | Decks favoritos | `comunidade` | `decks-favoritos.feature` | `15` / `15` | Implementado |
| Lucas Menezes | Avaliação de cartas | `comunidade` | `avaliacao-de-cartas.feature` | `16` / `16` | Implementado |
| Lucas Menezes | Abertura preferida do anime One Piece | `comunidade` + `adm` | `abertura-preferida.feature`, `abertura.feature` | `35` / `35` (`16` + `19`) | Implementado |
| Ricardo Freitas | Minha coleção | `comunidade` | `minha-colecao.feature` | `9` / `9` | Implementado |
| Ricardo Freitas | Comprar produto | `loja` | `comprar-produto.feature` | `21` / `21` | Implementado |
| Ricardo Freitas | Recomendação de cartas | `loja` | `recomendacao-de-cartas.feature` | `10` / `10` | Implementado |
| Ricardo Freitas | Wishlist | `loja` | `wishlist.feature` | `11` / `11` | Implementado |
| Thiago Medeiros | Gestão do catálogo | `adm` | `gestao-do-catalogo.feature` | `33` / `37` | Implementado |
| Thiago Medeiros | Gestão de pedidos | `adm` | `gestao-de-pedidos.feature` | `24` / `34` | Implementado |
| Thiago Medeiros | Dashboard de vendas | `adm` | `dashboard-de-vendas.feature` | `19` / `20` | Implementado |
| Thiago Medeiros | Avise-me | `adm` | `avise-me.feature` | `18` / `20` | Implementado |

**Totais reais consolidados:** **12 funcionalidades completas** (`0` somente leitura), **13 arquivos `.feature`** (`# language: pt`), **237 cenários BDD / 254 execuções Cucumber** (`92/92` Lucas + `51/51` Ricardo + `94/111` Thiago), **`0 @esqueleto`** e **`0 PendingException`**.

Um agente só altera as funcionalidades da **sua** equipe. Para mudar um contrato compartilhado (SPI, autorização, tabela, `.feature` de outra equipe), registre o impacto e peça validação ao `Supervisor` da equipe dona.

## 5. Trava rígida de padrões de projeto GoF

**Regras:**
1. O projeto adota **no mínimo 4 padrões distintos** da lista permitida: `Iterator`, `Decorator`, `Observer`, `Proxy`, `Strategy` e `Template Method`.
2. **Sem repetição**: cada padrão pertence a **um único dono** (integrante ou camada transversal). Nenhum outro dono pode usá-lo.
3. **`Observer` é exclusivo das funcionalidades de Ricardo Freitas** e está bloqueado para qualquer outro integrante, inclusive quando a RN fala em "evento" (por exemplo, `PrecoAlterado`, `ProdutoEsgotado`, `EstoqueReposto` e `PedidoReembolsado` nas funcionalidades de Thiago). Fora do escopo de Ricardo, eventos são propagados por **contratos explícitos** (serviços de domínio/aplicação chamados diretamente), nunca por listas de assinantes.
4. Cada integrante usa **um único padrão** em todas as suas funcionalidades.
5. `Iterator` e `Decorator` estão **livres e não alocados**. Usá-los exige atualizar primeiro esta tabela, com aprovação do `Supervisor`.

**Tabela de trava (Integrante / Funcionalidade → Padrão GoF exclusivo → Justificativa arquitetural):**

| Integrante / Camada | Funcionalidade | Padrão GoF exclusivo | Justificativa arquitetural |
| :--- | :--- | :---: | :--- |
| **Ricardo Freitas** | Comprar produto | **Observer** | `PedidoEventoObserver` e `DisponibilidadeEstoqueObserver` (com pontes `CompraVerificadaPedidoObserver`, `EstoqueCatalogoPedidoObserver` e `PedidoAdmPedidoObserver` em `infraestrutura/loja/compra`) publicam o ciclo de vida do pedido e reservas de 30 min sem acoplar o checkout. |
| **Ricardo Freitas** | Recomendação de cartas | **Observer** | `RecomendacaoPerfilObserver` atualiza e reverte o perfil de consumo ao reagir a pagamento aprovado e reembolso, com idempotência por evento. |
| **Ricardo Freitas** | Wishlist | **Observer** | `WishlistAlertaObserver` dispara alertas na transição falso → verdadeiro de preço-alvo e de reposição compatível e sincroniza reservas de presente. |
| **Ricardo Freitas** | Minha coleção | **Observer** | `ColecaoPessoalObserver` reage a novas cotações de referência e a alterações do acervo. |
| **Lucas Menezes** | Perfil e amigos | **Proxy** | `PerfilComunitarioVisibilidadeProxy`: proteção da leitura pública e bloqueio de mutação por terceiros. |
| **Lucas Menezes** | Decks favoritos | **Proxy** | `CatalogoDeckProxy`: ACL sobre a SPI do catálogo, sem acesso ao banco externo. |
| **Lucas Menezes** | Avaliação de cartas | **Proxy** | `AvaliacaoElegibilidadeProxy`: só avalia quem tem compra paga e não reembolsada. |
| **Lucas Menezes** | Abertura preferida | **Proxy** | `AberturaPreferidaPrivacidadeProxy` (oculta a escolha no perfil sem tirá-la do Top 5) e `AnimeThemesCatalogoProxy` (proteção administrativa e ACL da API AnimeThemes em `dominio-adm`). |
| **Thiago Medeiros** | Gestão do catálogo | **Strategy** | `IValidacaoCategoriaProdutoStrategy` (`CartaAvulsaValidacaoStrategy`, `BoosterBoxValidacaoStrategy`, `DeckValidacaoStrategy`): cada categoria tem regra própria de vínculo e validação (carta com código único RN1; coleção; deck com composição válida RN2). O `ProdutoServico` escolhe a estratégia pela categoria, sem `switch`, e uma nova categoria não altera o serviço. |
| **Thiago Medeiros** | Gestão de pedidos | **Strategy** | `IEncerramentoFinanceiroPedidoStrategy` (`CancelamentoPedidoStrategy`, `ReembolsoPedidoStrategy`, `EstornoPedidoStrategy`): todas devolvem custódia e estoque (RN5/RN7), mas diferem em pré-condição (RN6: pedido entregue só é reembolsado), status final do pedido e do pagamento e evento disparado (`PedidoReembolsado` ou `TransacaoRevogada`). |
| **Thiago Medeiros** | Dashboard de vendas | **Strategy** | `IGranularidadeTemporalStrategy` (`PorDiaGranularidadeStrategy`, `PorSemanaGranularidadeStrategy`): RN1 (alterada) exige a receita líquida por dia e por semana, comparada ao período anterior de mesma duração. Cada granularidade define o agrupamento e o cálculo do período anterior, reaproveitados por RN3 (crescimento) e RN4 (oscilação de preço). |
| **Thiago Medeiros** | Avise-me | **Strategy** | `ICanalNotificacaoStrategy` (`PlataformaCanalNotificacaoStrategy`, `EmailCanalNotificacaoStrategy`, `PushCanalNotificacaoStrategy`): RN3 envia a mesma notificação de reposição por três canais com um contrato único, e RN5 permite cancelar avisos sem acionar o canal de e-mail. |
| **Camada transversal** | Fluxos base D5 (`dominio-compartilhado`, `aplicacao`, `infraestrutura`, `ui-backend`) | **Template Method** | `AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoServicoAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`, `ObjetoValorStringAbstrato`, `AutenticacaoControladorAbstrato` e `AutenticacaoRecursoAbstrato` fixam o esqueleto autorização → existência → invariantes → persistência/exposição e delegam as variações aos ganchos das subclasses. Nenhum integrante cria um *Template Method* próprio. |

**Conferência de não repetição:** Observer → Ricardo; Proxy → Lucas; Strategy → Thiago; Template Method → camada transversal. São **4 padrões distintos e 0 repetições**, o que atende ao mínimo de 4 do enunciado.

> Por que **Strategy** para Thiago, e não `Iterator` ou `Decorator`: as quatro funcionalidades administrativas têm, cada uma, uma **família de algoritmos intercambiáveis escolhida em tempo de execução** (categoria de produto, tipo de encerramento financeiro, granularidade temporal, canal de notificação). `Iterator` seria artificial sobre as coleções Java, que já são iteráveis. `Decorator` só caberia nos canais do Avise-me e deixaria as outras três funcionalidades sem padrão.

## 6. Workflow obrigatório para toda funcionalidade

| Etapa | Fase | Papéis (`.agents/skills/`) | Saída obrigatória |
| :---: | :--- | :--- | :--- |
| 1 | **Planejar** | `architect` + `designer` | `tcghub/docs/<S>/funcionalidades/FXXX.md`, `.cml`, `.dbml`, linguagem onipresente, User Story Map, protótipos, plano em `docs/plans/`. **Sem código.** |
| 2 | **Validar planejamento** | `supervisor` | Relatório em `docs/reports/` + registro em `docs/ai-interactions/`. Parecer `APROVADO` ou `REPROVADO`. |
| — | **Gate do usuário** | — | O integrante dono confirma explicitamente antes da implementação. |
| 3 | **Implementar** | `backend-developer` + `frontend-developer` | Domínio, Step Definitions reais, aplicação, infraestrutura JPA, BFF REST e telas fiéis aos protótipos. |
| 4 | **Validar cenários BDD no Cucumber** | `qa-engineer` | 100% dos cenários da funcionalidade passando, sem `PendingException`, e regressão das demais equipes. |
| 5 | **Auditar conformidade e relatar** | `supervisor` (+ `repo-guardian` para commits) | Auditoria contra BDD, RNs, trava GoF e requisitos do professor, mais o registro da interação com IA. |

Uma funcionalidade por vez. Nenhuma etapa pode ser pulada.

## 7. BDD e Cucumber

- Runner por módulo: `tcghub/dominio-<S>/src/test/java/com/cesar/tgchub/tcghub/dominio/<S>/CucumberTests.java` (JUnit Platform `@Suite` + engine `cucumber`, glue no pacote do módulo).
- Uma classe `<Funcionalidade>StepDefinitions` por `.feature`, no pacote do agregado (`13` classes para `13` arquivos `.feature`).
- **Tag `@esqueleto` (referência histórica):** marcava `.feature` cujas Step Definitions ainda lançavam `PendingException` antes da Etapa 3. Atualmente o monorepo possui **`0 @esqueleto`** e **`0 PendingException`** (**237 cenários BDD / 254 execuções Cucumber** 100% implementados).
- Comandos (em `tcghub/`):
  - Suíte completa BDD: `mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am -fae`
  - Reconhecimento de steps, sem executar: `mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am -Dcucumber.execution.dry-run=true`
  - Filtro por tag (quando aplicável): `mvn test -pl dominio-adm -am "-Dcucumber.filter.tags=not @esqueleto"`

## 8. Artefatos consolidados

| Artefato | Local definitivo | Situação |
| :--- | :--- | :--- |
| Linguagem onipresente (todos os subdomínios) | [docs/linguagem-onipresente/README.md](docs/linguagem-onipresente/README.md) | Consolidado (`adm`, `comunidade`, `loja` e `compartilhado`) |
| Mapa da História do Usuário e protótipos Stitch | [docs/user-story-map/README.md](docs/user-story-map/README.md) e [docs/prototipos/README.md](docs/prototipos/README.md) | Consolidados (incluindo `mapa-de-historias.html`) |
| Modelo Context Mapper (`adm` e visão estratégica unificada) | [tcghub/docs/adm/projeto.cml](tcghub/docs/adm/projeto.cml) e [docs/context-mapper/README.md](docs/context-mapper/README.md) | 5/5 arquivos `.cml` validados com 0 erros no Context Mapper CLI `v6.12.0` |
| Modelo relacional DBML (`59` tabelas ↔ `59` entidades JPA) | [tcghub/docs/projeto.dbml](tcghub/docs/projeto.dbml) (`adm`: 23, `comunidade`: 11, `loja`: 25) | Consolidado com 59 prefixos únicos de 3 letras |
| Relatórios de auditoria | [docs/reports/README.md](docs/reports/README.md) | Índice consolidado de auditorias e pareceres |
| Registros de interação com IA | [docs/ai-interactions/README.md](docs/ai-interactions/README.md) | Índice consolidado das sessões com IAs |

## 9. Idioma, Git e governança de IA

- Artefatos, código, testes e comentários em **português do Brasil**. Commits em **inglês**, no padrão Conventional Commits.
- Nunca commitar `target/`, `node_modules/` ou `.env`. Nunca executar `git push` sem pedido explícito.
- Toda sessão com IA gera um registro em `docs/ai-interactions/`, exigência da disciplina.
