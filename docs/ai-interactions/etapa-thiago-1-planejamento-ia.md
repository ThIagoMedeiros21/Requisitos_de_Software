# Registro de Interação com IA — Etapa T1 (Planejamento) — Gestão do catálogo — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 02/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code, na mesma sessão da Onda 1. Os papéis `architect`, `designer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 1 (Planejar) e 2 (Validar planejamento) do workflow do [AGENTS.md](../../AGENTS.md). **Nenhum código Java ou React foi escrito.**
- **Relatório:** [etapa-thiago-1-planejamento.md](../reports/etapa-thiago-1-planejamento.md)

## 2. Pedidos do integrante nesta sessão

1. "Como eu rodo o projeto?" e, em seguida, "Eu quero rodar a aplicação toda": a IA iniciou o Docker Desktop, subiu o backend e o PostgreSQL com `docker compose`, instalou o `pnpm` e as dependências e subiu o frontend. Corrigiu um erro 502 causado pelo proxy do Vite, que aponta para a porta `18080`, passando `VITE_BACKEND_URL=http://localhost:8080` sem alterar arquivos.
2. "Onde eu acesso o que é meu?": a IA explicou que as telas do integrante ainda não existiam (a Onda 1 era só BDD) e listou os arquivos dele.
3. "Eu pedi pra você fazer a primeira funcionalidade": a IA mostrou que o pedido original dizia para **não** implementar ainda e propôs começar a T1 pelo fluxo de 5 etapas.
4. "Pode começar a gestão do catálogo": início das Etapas 1 e 2.

## 3. O que a IA fez

- Leu as convenções D5 (`especificar-funcionalidade`, `projetar-banco`), o `.cml` provisório, o DBML existente, o padrão de rotas de `AberturaControlador`, a navegação do `AdminShell` e o catálogo e estoque da loja (Ricardo).
- Extraiu as imagens do PDF do integrante com PyMuPDF (em uma pasta temporária) e ampliou as 8 telas do catálogo para mapear os protótipos com fidelidade.
- Produziu: `F002.md`, o bloco de tabelas no `projeto.dbml`, o plano técnico, a seção 3.8 do User Story Map (US-66 a US-75) e a seção 6.8 dos protótipos (T-P01 a T-P08).
- Executou a auditoria do Supervisor: validação do `.cml`, colisão de prefixos, convenção de chaves estrangeiras, rastreabilidade e trava GoF.

## 4. Decisões propostas pela IA e pendentes de aprovação do integrante

| # | Proposta | Motivo |
| :---: | :--- | :--- |
| D1 | O `adm` vira a fonte da verdade do catálogo, com a ponte RN7 em `infraestrutura.loja` e a sincronização da vitrine da loja | A loja tem estoque próprio que não devolve unidades no reembolso; sem a integração, a RN7 não ocorre de verdade |
| D2 | Usar `UsuarioIdentificador` + `ADMINISTRADOR` no lugar do agregado `Admin` | A conta de administrador já existe em `USR_USUARIO_CONTA` |
| D3 | `AdminShell` com barra lateral fiel ao PDF | As telas do PDF usam barra lateral; a atual só tem barra superior |
| D4 | Omitir itens de tela sem RN (margem, giro, cotação, exportar, relatórios fiscais) | Evita exibir dados inventados |

## 5. Observações

- A IA encontrou duas divergências de ambiente que não eram do escopo: o padrão `18080` do proxy do Vite e a falta de devolução de estoque no reembolso da loja. Ambas foram registradas, sem alteração de código.
- Nada foi commitado.
