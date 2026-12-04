# Registro de Interação com IA — Etapas T3.3 a T3.5 — Dashboard de vendas — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 04/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. É a mesma sessão do planejamento da T3, continuada depois de uma compactação de contexto. Os papéis `backend-developer`, `frontend-developer`, `qa-engineer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 3 (Implementar), 4 (Validar cenários BDD) e 5 (Auditar e relatar) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-3-dashboard-de-vendas.md](../reports/etapa-thiago-3-dashboard-de-vendas.md)

## 2. Pedidos do integrante

1. Respostas ao gate:
   - D1: projeção puxada.
   - D5: Vendas + Catálogo.
   - D6: semente só analítica.
   - D2 a D4: "Aceito as três".
2. "pode commitar e começar": commit dos artefatos de planejamento e início da implementação.

## 3. O que a IA fez

1. **Domínio (`dominio-adm`):**
   - Criou a projeção de eventos de negócio e o serviço do painel, com o Strategy de granularidade (dia/semana).
   - Criou o serviço de sincronização por marca d'água e o agregado imutável `SnapshotDashboard`, com hash SHA-256.
   - Reescreveu `DashboardDeVendasStepDefinitions` com serviços reais e removeu o `@esqueleto`.
   - Escreveu testes de conformidade GoF e de sincronização.
2. **Infraestrutura:**
   - Criou 4 tabelas JPA (`EVN_`, `SAN_`, `SNP_`, `SNM_`) com colunas não atualizáveis.
   - Criou o adaptador que lê pedidos, eventos de pedido, tentativas recusadas e histórico de preço.
   - Escreveu testes `@DataJpaTest`.
3. **BFF:**
   - Criou o controlador REST com 9 rotas e a flag `dashboardAdm` na autenticação.
   - Ligou a sincronização na partida e a semente de demonstração (D6).
   - Escreveu testes `@SpringBootTest`, inclusive uma compra paga e reembolsada de verdade.
4. **Frontend:**
   - Seguiu a skill `dataviz` e criou as telas `/adm/dashboard` (filtros, indicadores, gráfico de receita com período anterior e cruz de leitura, ranking com tendência, barras por coleção, barra segmentada por categoria, histórico de preço em degrau, modal de exportação) e `/adm/dashboard/snapshots` (lista, detalhe somente leitura, comparação).
   - Usou a paleta validada pelo script da skill e escreveu 6 testes Vitest.
5. **Validação:**
   - Rodou a regressão completa do backend e do frontend e o build.
   - Reconstruiu o backend no Docker e conduziu as telas num Edge sem interface (Playwright), conferindo as capturas.
6. **Documentação:** atualizou F004, DBML, CML e a tabela de status do AGENTS.md; escreveu o relatório final e este registro.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| RN002 divide pelo total de pedidos criados, mas nenhum evento planejado contava pedidos não pagos | Novo tipo `PEDIDO_CRIADO` (fonte `PAD`), documentado como desvio |
| NullAway acusou leituras de mapa possivelmente nulas | `Objects.requireNonNull` e `getOrDefault` |
| Repositórios Spring Data aninhados não eram detectados | Separados em interfaces de topo |
| A marca d'água das tentativas recusadas podia pular tentativas ainda pendentes | Teto abaixo da tentativa pendente mais antiga |
| Comentário com acento no `.properties` (lido como ISO-8859-1) | Comentário reescrito em ASCII |
| `autorizacoesDe` do frontend exige incluir/alterar/excluir | Hook próprio `useAutorizacoesDashboard()`, sem mexer no tipo compartilhado |
| Na captura de tela, o crescimento negativo sumia: o token `status-critical-text` é branco, feito para fundo azul-marinho | Trocado por `text-error` nos textos sobre fundo branco |
| Os gráficos em `viewBox` fixo aumentavam o texto em telas largas | Largura medida com `ResizeObserver`, desenho em escala 1:1 |
| A comparação seguia a ordem da lista (mais novo primeiro) | Códigos ordenados antes de comparar (SNAP-001 → SNAP-002) |

## 5. Decisões tomadas pela IA dentro do escopo aprovado

- A sincronização puxada é chamada pelo BFF antes de cada leitura, depois de validar o administrador.
- Rota `snapshot/previa` para a prévia do modal T-P18.
- Cor por categoria fixa (a cor segue a entidade, não a posição) e rótulos internos em tinta escura, por contraste.
- Cores de variação na comparação de snapshots neutras quanto a "bom/ruim", porque subir pode ser ruim (taxa de falha).

## 6. Observações

- Nenhum commit foi feito na implementação sem pedido. Os commits previstos estão no §11 do plano. Nenhum `git push`.
- O arquivo compartilhado `AutenticacaoRecurso` ganhou um campo opcional. As outras equipes devem tomar ciência (relatório §5).
