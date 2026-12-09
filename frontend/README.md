# TCGHub — Frontend Standalone (`/frontend`)

Aplicação web standalone do **TCGHub**, desacoplada do reator Maven [`tcghub/`](../tcghub/AGENTS.md), consumindo o BFF REST (`/backend/...`) exposto por `tcghub/ui-backend`.

## Stack Tecnológica

- **React `19.3.0`** + **TypeScript `~6.0`** + **Vite `8.3.0`**
- **Tailwind CSS v4 (`@tailwindcss/vite`)** — Design System Stitch *Nautical Blue & White Marketplace* (tokens semânticos em `src/styles/tokens.css`, sem Bootstrap e sem Angular)
- **TanStack Query `5.104.0`** — cache, pré-carregamento em loaders e mutações
- **React Router `8.5.0`** — roteamento lazy com `ErrorBoundary` e guarda `ProtectedRoute` (`src/routes/index.tsx`)
- **Zustand `5.1.0`** — estado efêmero de UI (modais, filtros locais e abas)
- **React Hook Form `7.90.0`** — formulários e validações
- **Vitest `5.0.0`** + **Testing Library** — **43** arquivos / **143** testes automatizados

## Scripts (`pnpm`)

Execute dentro de `frontend/`:

| Comando | Descrição |
| :--- | :--- |
| `pnpm install` | Instala as dependências do projeto |
| `pnpm dev` | Sobe o servidor de desenvolvimento Vite em `http://localhost:5173` |
| `pnpm test` | Executa toda a suíte Vitest em modo CI (`vitest run`) |
| `pnpm test:watch` | Executa Vitest em modo observação |
| `pnpm build` | Verifica tipos (`tsc -b`) e gera o bundle de produção (`vite build`) |
| `pnpm preview` | Serve localmente o bundle gerado em `dist/` |

## Proxy do Backend (`VITE_BACKEND_URL`)

O arquivo [`vite.config.ts`](vite.config.ts) encaminha todas as chamadas `/backend` para:

```ts
target: process.env.VITE_BACKEND_URL ?? 'http://localhost:18080'
```

- **Backend na porta padrão `8080`** (`docker compose -f tcghub/compose.yaml up --build` sem `.env`, ou `mvn spring-boot:test-run -pl ui-backend`):
  ```bash
  VITE_BACKEND_URL=http://localhost:8080 pnpm dev
  ```
- **Backend na porta `18080`** (`tcghub/.env` configurado com `BACKEND_PORT=18080` e `POSTGRES_PORT=15432`):
  ```bash
  pnpm dev
  ```

## Estrutura de `src/` e Mapa de `src/features/`

```text
src/
├── components/         # Layout (AppShell, AdminShell, HeaderNavbar, ErrorFallback) e UI base
├── hooks/              # Hooks utilitários compartilhados
├── lib/                # Cliente HTTP (/backend), CSRF/sessão e QueryClient
├── routes/index.tsx    # Mapa canônico de rotas públicas, autenticadas e /adm
├── stores/             # Stores Zustand para estado local de UI
├── styles/             # tokens.css (Design System Stitch) e globals.css
└── features/
    ├── auth/           # Login (/login), Cadastro (/cadastro) e ProtectedRoute
    ├── community/
    │   ├── profile/    # Perfil comunitário (/comunidade/perfil, /comunidade/perfil/:id)
    │   ├── friends/    # Amigos e colecionadores (/comunidade/amigos, /comunidade/colecionadores)
    │   ├── decks/      # Decks favoritos (/comunidade/decks-favoritos)
    │   ├── reviews/    # Avaliação de cartas (integrada em /catalogo/:produtoId)
    │   ├── openings/   # Abertura preferida e ranking Top 5 (/comunidade/aberturas)
    │   └── collection/ # Minha coleção pessoal (/comunidade/colecao)
    ├── store/
    │   ├── home/       # Vitrine pública (/)
    │   ├── checkout/   # Catálogo, produto, carrinho, checkout e pedidos (/catalogo, /carrinho, /checkout, /pedidos)
    │   ├── recommendations/ # Recomendações personalizadas (/loja/recomendacoes)
    │   └── wishlist/   # Wishlist pessoal e compartilhada (/loja/wishlist, /loja/wishlist/publica/:token)
    ├── aviseme/        # Inscrição no Avise-me e central de notificações do cliente (/notificacoes)
    └── adm/
        ├── openings/   # Gestão de aberturas (/adm/aberturas)
        ├── catalog/    # Gestão do catálogo (/adm/catalogo)
        ├── orders/     # Gestão de pedidos (/adm/pedidos, /adm/pedidos/:numero)
        ├── dashboard/  # Dashboard de vendas e snapshots (/adm/dashboard, /adm/dashboard/snapshots)
        └── aviseme/    # Filas, disparos e conversão do Avise-me (/adm/avise-me)
```

## Referências

- [README principal do TCGHub](../README.md)
- [Protótipos de Alta Fidelidade e Tokens Stitch](../docs/prototipos/README.md)
- [Governança Geral (`AGENTS.md`)](../AGENTS.md)
