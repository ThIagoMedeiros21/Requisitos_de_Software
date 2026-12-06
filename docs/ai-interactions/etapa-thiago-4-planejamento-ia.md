# Registro de Interação com IA — Etapas T4.1 e T4.2 — Planejamento do Avise-me — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 04/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. É a mesma sessão da T3, continuada depois de compactações de contexto. Os papéis `architect`, `designer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 1 (Planejar) e 2 (Validar planejamento) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-4-planejamento.md](../reports/etapa-thiago-4-planejamento.md)

## 2. Pedidos do integrante

1. "bora pra feature 4": início da T4 (Avise-me).
2. Respostas ao gate: D1 gatilho explícito; D2 reserva no `adm` + carrinho; D3 caixa de saída + navegador; D4 página do produto e menu (as quatro recomendações).

## 3. O que a IA fez

1. Leu o PDF de Thiago (Funcionalidade 10), o `avise-me.feature` (18 cenários, 20 execuções), o agregado `Produto`, os serviços do catálogo, a sincronização da vitrine, a reserva de estoque e o carrinho da loja.
2. Escreveu a especificação `F005.md` (RN001 a RN007 e a tabela dos canais).
3. Acrescentou ao `projeto.dbml` as tabelas `AVR_`, `LDS_`, `NTF_` e `ECN_`.
4. Escreveu o plano técnico com o Strategy de canais, o modelo tático, as rotas REST, a integração com catálogo, vitrine, carrinho e pagamento, as telas, os testes, as decisões D1 a D4 e os commits.
5. Acrescentou as histórias US-95 a US-102 ao User Story Map e os protótipos T-P21 a T-P25.
6. Como `supervisor`, conferiu prefixos, rastreabilidade e trava GoF, e escreveu o relatório.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| O PDF fala em "eventos" (`EstoqueReposto`), mas `Observer` é exclusivo de Ricardo | Gatilho explícito `IAvisoReposicaoGatilho` chamado pelo catálogo |
| O pacote `produto` chamaria `aviseme`, que já lê `produto` (ciclo) | A interface do gatilho fica em `produto` e é implementada em `aviseme` |
| A reserva de 30 minutos precisa tirar a unidade da loja, cujo estoque é de Ricardo | A reserva fica no `adm`, e a vitrine publica estoque menos reservas ativas (D2) |
| A conversão depende do pagamento, que é da loja | Chamada explícita a partir da ponte de pagamento já existente da T2 |
| `ocultar()` não emite evento | O serviço do catálogo chama `aoOcultarProduto` diretamente |

## 5. Observações

- Nenhum código e nenhum commit. Nenhum `git push`.
- O `.cml` provisório não foi alterado; as diferenças estão no plano, §3.
