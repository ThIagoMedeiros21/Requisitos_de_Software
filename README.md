# TCGHub — Plataforma de Comunidade, Catálogo e Comércio de One Piece TCG

O **TCGHub** é uma plataforma web completa voltada para colecionadores, jogadores e administração comercial de **One Piece TCG**, desenvolvida para a disciplina de **Requisitos de Software** seguindo **Clean Architecture**, **Domain-Driven Design (DDD)** nos 4 níveis (preliminar, estratégico, tático e operacional), **Behavior-Driven Development (BDD)** com Cucumber, **Model-Driven Engineering (MDE)** com Context Mapper e DBML e **Framework D5**.

> [!NOTE]
> **Composição da equipe:** o enunciado de referência ([Trabalho_em_grupo.pdf](docs/requisitos/Trabalho_em_grupo.pdf), slide 3) prevê grupos de 4 a 6 integrantes com cota individual de **4 funcionalidades de complexidade baixa** (completas, com escrita e leitura em banco relacional e interface web). De forma transparente, a equipe do **TCGHub** atuou com **3 integrantes**, mantendo integralmente a cota individual de **4 funcionalidades completas por integrante** — totalizando **12 funcionalidades completas** (`0` funcionalidades somente leitura).

## Integrantes e Padrões de Projeto GoF Exclusivos

| Integrante | Área de Atuação | Subdomínios | Funcionalidades | Cenários / Execuções BDD | Padrão GoF Exclusivo |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Lucas Menezes** | Comunidade e interação social | `comunidade` + `adm` | 4 completas | `92` cenários / `92` execuções | **Proxy** |
| **Ricardo Freitas** | Loja, checkout, descoberta e acervo | `comunidade` + `loja` | 4 completas | `51` cenários / `51` execuções | **Observer** |
| **Thiago Medeiros** | Operação comercial, análise e avisos | `adm` | 4 completas | `94` cenários / `111` execuções | **Strategy** |
| **Camada Transversal D5** | Superclasses de domínio, aplicação, infraestrutura e BFF | `dominio-compartilhado`, `aplicacao`, `infraestrutura`, `ui-backend` | — | — | **Template Method** |

## Panorama Consolidado das 12 Funcionalidades

Todas as funcionalidades implementam o ciclo completo (**escrita, validações de invariantes, regras de negócio, transições de estado, consulta, persistência relacional JPA e telas web React/Stitch**), sem nenhuma funcionalidade somente leitura.

| # | Integrante | Funcionalidade | Subdomínio / Spec | Arquivo `.feature` | Cenários / Execuções | Rotas Web Canônicas |
| :-: | :--- | :--- | :---: | :--- | :---: | :--- |
| 1 | Lucas Menezes | Perfil e amigos | [`comunidade/F001`](tcghub/docs/comunidade/funcionalidades/F001.md) | [`perfil-e-amigos.feature`](tcghub/dominio-comunidade/src/test/resources/features/perfil-e-amigos.feature) | `26` / `26` | `/comunidade/perfil`, `/comunidade/perfil/:id`, `/comunidade/amigos`, `/comunidade/colecionadores` |
| 2 | Lucas Menezes | Decks favoritos | [`comunidade/F002`](tcghub/docs/comunidade/funcionalidades/F002.md) | [`decks-favoritos.feature`](tcghub/dominio-comunidade/src/test/resources/features/decks-favoritos.feature) | `15` / `15` | `/comunidade/decks-favoritos` |
| 3 | Lucas Menezes | Avaliação de cartas | [`comunidade/F003`](tcghub/docs/comunidade/funcionalidades/F003.md) | [`avaliacao-de-cartas.feature`](tcghub/dominio-comunidade/src/test/resources/features/avaliacao-de-cartas.feature) | `16` / `16` | `/catalogo/:produtoId` *(aliases `/comunidade/avaliacoes`, `/comunidade/avaliacoes/:produtoId`)* |
| 4 | Lucas Menezes | Abertura preferida do anime One Piece | [`adm/F001`](tcghub/docs/adm/funcionalidades/F001.md) + [`comunidade/F004`](tcghub/docs/comunidade/funcionalidades/F004.md) | [`abertura.feature`](tcghub/dominio-adm/src/test/resources/features/abertura.feature) + [`abertura-preferida.feature`](tcghub/dominio-comunidade/src/test/resources/features/abertura-preferida.feature) | `35` / `35` (`19` + `16`) | `/comunidade/aberturas`, `/adm/aberturas` |
| 5 | Ricardo Freitas | Minha coleção | [`comunidade/F005`](tcghub/docs/comunidade/funcionalidades/F005.md) | [`minha-colecao.feature`](tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature) | `9` / `9` | `/comunidade/colecao` |
| 6 | Ricardo Freitas | Comprar produto | [`loja/F001`](tcghub/docs/loja/funcionalidades/F001.md) | [`comprar-produto.feature`](tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) | `21` / `21` | `/`, `/catalogo`, `/catalogo/:produtoId`, `/carrinho`, `/checkout`, `/pedidos`, `/pedidos/:pedidoId` |
| 7 | Ricardo Freitas | Recomendação de cartas | [`loja/F002`](tcghub/docs/loja/funcionalidades/F002.md) | [`recomendacao-de-cartas.feature`](tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) | `10` / `10` | `/loja/recomendacoes` |
| 8 | Ricardo Freitas | Wishlist | [`loja/F003`](tcghub/docs/loja/funcionalidades/F003.md) | [`wishlist.feature`](tcghub/dominio-loja/src/test/resources/features/wishlist.feature) | `11` / `11` | `/loja/wishlist`, `/loja/wishlist/publica/:token` |
| 9 | Thiago Medeiros | Gestão do catálogo | [`adm/F002`](tcghub/docs/adm/funcionalidades/F002.md) | [`gestao-do-catalogo.feature`](tcghub/dominio-adm/src/test/resources/features/gestao-do-catalogo.feature) | `33` / `37` | `/adm/catalogo` |
| 10 | Thiago Medeiros | Gestão de pedidos | [`adm/F003`](tcghub/docs/adm/funcionalidades/F003.md) | [`gestao-de-pedidos.feature`](tcghub/dominio-adm/src/test/resources/features/gestao-de-pedidos.feature) | `24` / `34` | `/adm/pedidos`, `/adm/pedidos/:numero` |
| 11 | Thiago Medeiros | Dashboard de vendas | [`adm/F004`](tcghub/docs/adm/funcionalidades/F004.md) | [`dashboard-de-vendas.feature`](tcghub/dominio-adm/src/test/resources/features/dashboard-de-vendas.feature) | `19` / `20` | `/adm/dashboard`, `/adm/dashboard/snapshots` |
| 12 | Thiago Medeiros | Avise-me | [`adm/F005`](tcghub/docs/adm/funcionalidades/F005.md) | [`avise-me.feature`](tcghub/dominio-adm/src/test/resources/features/avise-me.feature) | `18` / `20` | `/adm/avise-me`, `/notificacoes` *(e gatilho em `/catalogo/:produtoId`)* |

> Rotas transversais de autenticação real: `/login` e `/cadastro`.

### Métricas Verificadas do Repositório

- **12** funcionalidades completas implementadas de ponta a ponta (`0` somente leitura)
- **13** arquivos `.feature` em português (`# language: pt`) com **13** classes `*StepDefinitions.java` — **237 cenários BDD / 254 execuções Cucumber** (`0 @esqueleto`, `0 PendingException`)
- **449** testes automatizados Maven (`254` execuções BDD + `195` testes JUnit / `@DataJpaTest` / `@SpringBootTest`)
- **43** arquivos / **143** testes Vitest no frontend (`pnpm test && pnpm build`)
- **59** entidades JPA ↔ **59** tabelas DBML com 59 prefixos únicos de 3 letras (`23 adm` + `11 comunidade` + `25 loja`)
- **5/5** arquivos Context Mapper (`.cml`) validados com `0` erros no Context Mapper CLI `v6.12.0`

## Arquitetura, DDD nos 4 Níveis e Padrões de Projeto GoF

### Clean Architecture + 4 Níveis de DDD

1. **DDD Preliminar:** [Linguagem Onipresente](docs/linguagem-onipresente/README.md), [Mapa da História do Usuário](docs/user-story-map/README.md) (incluindo [board HTML interativo](docs/user-story-map/mapa-de-historias.html)) e [Protótipos de Alta Fidelidade](docs/prototipos/README.md) no Design System Stitch *Nautical Blue & White Marketplace*.
2. **DDD Estratégico:** 4 contextos delimitados em **grafo estritamente acíclico** `loja → comunidade → adm → compartilhado`. `dominio-adm` nunca depende de `dominio-comunidade` nem de `dominio-loja`; colaborações reversas acontecem por SPIs implementadas em `infraestrutura`.
3. **DDD Tático:** agregados ricos com exatamente 1 entidade raiz por agregado, objetos de valor imutáveis, serviços de domínio e SPIs de repositório em `dominio-*`, sem dependências de Spring, JPA ou HTTP.
4. **DDD Operacional:** persistência JPA/ORM (`PostgreSQL` em Docker e `H2` em `@DataJpaTest`) em `infraestrutura`, projeções CQRS em `aplicacao`, BFF REST em `ui-backend` e SPA standalone React 19 em [`frontend/`](frontend/README.md).

### Estrutura do Repositório

- `tcghub/` — Monorepo Maven (`Java 25`, `Spring Boot 4.1.1`, `D5 1.0.0-SNAPSHOT`):
  - `dominio-compartilhado`, `dominio-adm`, `dominio-comunidade`, `dominio-loja`
  - `aplicacao`, `infraestrutura`, `ui-backend`
  - `docs/` — Especificações funcionais (`F001.md`–`F005.md`), modelos `.cml` e `.dbml`
- `frontend/` — Aplicação web standalone (`React 19.3.0`, `Vite 8.3.0`, `Tailwind CSS v4`, `TanStack Query 5.104.0`, `React Router 8.5.0`, `Zustand 5.1.0`, `Vitest 5.0.0`). Veja [frontend/README.md](frontend/README.md).
- `docs/` — Artefatos de DDD preliminar, Context Mapper unificado, requisitos originais, planos, relatórios de auditoria e registros de interação com IA.

### Padrões de Projeto GoF Adotados (4 Padrões Distintos, 0 Repetições)

| Padrão GoF | Dono Exclusivo | Classes Reais no Código | Papel Arquitetural |
| :---: | :--- | :--- | :--- |
| **Proxy** | **Lucas Menezes** | `PerfilComunitarioVisibilidadeProxy`, `CatalogoDeckProxy`, `AvaliacaoElegibilidadeProxy`, `AberturaPreferidaPrivacidadeProxy`, `AnimeThemesCatalogoProxy` | Proteção de visibilidade/privacidade, verificação de elegibilidade de compra e ACL sobre SPIs externas/catálogo. |
| **Observer** | **Ricardo Freitas** | `ColecaoPessoalObserver`, `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver`, `RecomendacaoPerfilObserver`, `WishlistAlertaObserver` *(e pontes `CompraVerificadaPedidoObserver`, `EstoqueCatalogoPedidoObserver`, `PedidoAdmPedidoObserver` em `infraestrutura/loja/compra`)* | Reatividade desacoplada a cotações, ciclo de vida de pedidos, reservas de estoque, perfil de recomendação e alertas de wishlist. |
| **Strategy** | **Thiago Medeiros** | `IValidacaoCategoriaProdutoStrategy` (`CartaAvulsa`, `BoosterBox`, `Deck`), `IEncerramentoFinanceiroPedidoStrategy` (`Cancelamento`, `Reembolso`, `Estorno`), `IGranularidadeTemporalStrategy` (`PorDia`, `PorSemana`), `ICanalNotificacaoStrategy` (`Plataforma`, `Email`, `Push`) | Famílias de algoritmos intercambiáveis por categoria de produto, tipo de encerramento financeiro, granularidade analítica e canal de notificação. |
| **Template Method** | **Camada Transversal D5** | `AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`, `AgregadoAplicacaoServicoAbstrato`, `AgregadoAplicacaoRepositorioAbstrato`, `ObjetoValorStringAbstrato`, `AutenticacaoControladorAbstrato`, `AutenticacaoRecursoAbstrato` | Esqueleto estrutural invariante (autorização → existência → invariantes → persistência/exposição) com ganchos especializados nas subclasses. |

## Índice de Artefatos da Disciplina

| Requisito da Disciplina | Artefatos no Repositório |
| :--- | :--- |
| Enunciado e especificações originais (RNs e telas) | [docs/requisitos/README.md](docs/requisitos/README.md) · [Trabalho_em_grupo.pdf](docs/requisitos/Trabalho_em_grupo.pdf) · [Lucas (.docx)](docs/requisitos/TCGHub_Funcionalidades_Lucas.docx) · [Ricardo (.docx)](docs/requisitos/TCGHub_Funcionalidades_Ricardo.docx) · [Thiago (.pdf)](docs/requisitos/TCGHub_Funcionalidades_Thiago.pdf) |
| Descrição do domínio com Linguagem Onipresente | [docs/linguagem-onipresente/README.md](docs/linguagem-onipresente/README.md) |
| Mapa da História do Usuário (User Story Map) | [docs/user-story-map/README.md](docs/user-story-map/README.md) · [mapa-de-historias.html](docs/user-story-map/mapa-de-historias.html) |
| Protótipos de Alta Fidelidade e Design System | [docs/prototipos/README.md](docs/prototipos/README.md) |
| Visão Estratégica e Context Mapper | [docs/context-mapper/README.md](docs/context-mapper/README.md) |
| Modelos Context Mapper (`.cml` — 5/5 validados) | [projeto.cml](tcghub/docs/projeto.cml) · [compartilhado](tcghub/docs/compartilhado/projeto.cml) · [adm](tcghub/docs/adm/projeto.cml) · [comunidade](tcghub/docs/comunidade/projeto.cml) · [loja](tcghub/docs/loja/projeto.cml) |
| Modelos Relacionais DBML (`.dbml` — 59 tabelas) | [projeto.dbml](tcghub/docs/projeto.dbml) · [adm (23)](tcghub/docs/adm/projeto.dbml) · [comunidade (11)](tcghub/docs/comunidade/projeto.dbml) · [loja (25)](tcghub/docs/loja/projeto.dbml) |
| Especificações Funcionais (`F001.md`–`F005.md`) | [adm](tcghub/docs/adm/funcionalidades/) · [comunidade](tcghub/docs/comunidade/funcionalidades/) · [loja](tcghub/docs/loja/funcionalidades/) |
| Governança, Orquestração e Guias Técnicos | [AGENTS.md](AGENTS.md) · [tcghub/AGENTS.md](tcghub/AGENTS.md) · [frontend/README.md](frontend/README.md) · [team-lucas.md](docs/team-lucas.md) · [team-ricardo.md](docs/team-ricardo.md) · [team-thiago.md](docs/team-thiago.md) |
| Relatórios de Auditoria | [docs/reports/README.md](docs/reports/README.md) |
| Registros de Interação com IAs | [docs/ai-interactions/README.md](docs/ai-interactions/README.md) |

## Autenticação Real e Integrações Externas

- **Autenticação e Cadastro em PostgreSQL/JPA (`USR_USUARIO_CONTA`):**
  - `POST /backend/autenticacao/cadastro` (`/cadastro`): persiste conta com hash de senha e cria automaticamente o `PerfilComunitario` em `PCM_PERFIL_COMUNITARIO`.
  - `POST /backend/autenticacao` (`/login`): autentica contra `USR_USUARIO_CONTA` por nome de usuário ou e-mail.
- **One Piece TCG API (`https://optcgapi.com`):** metadados e imagens de cartas e decks oficiais.
- **AnimeThemes API (`https://api.animethemes.moe`):** catálogo de aberturas de One Piece via `AnimeThemesCatalogoProxy`.

## Pré-requisitos

- **Java 25** (JDK 25)
- **Apache Maven 3.9+**
- **Docker** e **Docker Compose** (para PostgreSQL 17 + backend containerizado)
- **Node.js 22+** e **pnpm** (para o frontend standalone em `frontend/`)

## Execução Local (Docker + Vite)

> [!IMPORTANT]
> **Alinhamento de portas entre Docker e Vite:**
> - [`tcghub/compose.yaml`](tcghub/compose.yaml) expõe `${BACKEND_PORT:-8080}:8080` e `${POSTGRES_PORT:-5432}:5432` (mesmos padrões de [`tcghub/.env.example`](tcghub/.env.example)).
> - [`frontend/vite.config.ts`](frontend/vite.config.ts) faz proxy de `/backend` para `process.env.VITE_BACKEND_URL ?? 'http://localhost:18080'`.
>
> Escolha **uma** das duas opções abaixo para que o proxy do Vite aponte para a porta ativa do backend:

### Opção A — Usando a porta padrão `8080` (sem criar `tcghub/.env`)

1. Subir PostgreSQL (`:5432`) e Backend (`:8080`) a partir da raiz do repositório:
   ```bash
   docker compose -f tcghub/compose.yaml up --build
   ```
2. Subir o frontend Vite (`http://localhost:5173`) apontando o proxy para `:8080`:
   ```bash
   cd frontend
   pnpm install
   VITE_BACKEND_URL=http://localhost:8080 pnpm dev
   ```

### Opção B — Usando `tcghub/.env` nas portas `18080` / `15432` (padrão do proxy Vite)

1. Copiar `tcghub/.env.example` para `tcghub/.env` e ajustar as portas:
   ```env
   POSTGRES_DB=tcghub
   POSTGRES_USER=tcghub
   POSTGRES_PASSWORD=tcghub
   POSTGRES_PORT=15432
   BACKEND_PORT=18080
   ```
2. Subir PostgreSQL (`:15432`) e Backend (`:18080`):
   ```bash
   docker compose -f tcghub/compose.yaml up --build
   ```
3. Subir o frontend Vite (`http://localhost:5173`, proxy padrão para `http://localhost:18080`):
   ```bash
   cd frontend
   pnpm install
   pnpm dev
   ```

### Alternativa sem Docker (Backend em memória H2 na porta `8080`)

```bash
cd tcghub && mvn spring-boot:test-run -pl ui-backend
# Em outro terminal:
cd frontend && VITE_BACKEND_URL=http://localhost:8080 pnpm dev
```

Documentação OpenAPI disponível em `http://localhost:<BACKEND_PORT>/v3/api-docs`.

## Build e Testes Automatizados

### Backend (dentro de `tcghub/`)

```bash
# Suíte completa (449 testes: 254 execuções BDD + 195 JUnit / @DataJpaTest / @SpringBootTest)
mvn test

# Apenas suítes BDD / Cucumber (13 .feature — 237 cenários / 254 execuções)
mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am

# Dry-run Cucumber (reconhecimento de steps sem execução)
mvn test -pl dominio-adm,dominio-comunidade,dominio-loja -am -Dcucumber.execution.dry-run=true

# Validação de modelo Context Mapper (.cml)
mvn -q exec:java -f .agents/skills/validar-modelo/scripts/pom.xml -Dexec.args="validate --input docs/projeto.cml"
```

### Frontend (dentro de `frontend/`)

```bash
pnpm install
pnpm test && pnpm build
```

## Credenciais Iniciais (Seed de Inicialização)

As contas abaixo são criadas automaticamente de forma idempotente no boot da aplicação ([ComunidadeConfiguracao.java](tcghub/ui-backend/src/main/java/com/cesar/tgchub/tcghub/ui/backend/comunidade/ComunidadeConfiguracao.java)):

| Usuário | E-mail | Senha | Papel (`Autorizacao`) | Apelido Inicial |
| :--- | :--- | :--- | :---: | :--- |
| `lucas` | `lucas@tcghub.com` | `lucas` | `USUARIO` | `LuffyBR` |
| `ricardo` | `ricardo@tcghub.com` | `ricardo` | `USUARIO` | `ZoroTC` |
| `thiago` | `thiago@tcghub.com` | `thiago` | `USUARIO` | `SanjiOP` |
| `u` | `u@tcghub.com` | `u` | `USUARIO` | `ColecionadorU` |
| `a` | `admin@tcghub.com` | `a` | `ADMINISTRADOR` | `AdminTCGHub` |

> Os atalhos demonstrativos de "Acesso Rápido" foram removidos de `LoginPage.tsx` (commit `aff4ea5`), preservando exclusivamente o login real por credenciais e o cadastro real de novas contas em `/cadastro`.
