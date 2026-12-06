# Registro de Interação com IA — Etapas T2.1 e T2.2 — Planejamento da Gestão de pedidos — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 02/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. Os papéis `architect`, `designer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 1 (Planejar) e 2 (Validar planejamento) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-2-planejamento.md](../reports/etapa-thiago-2-planejamento.md)

## 2. Pedido do integrante

1. "Massa, vamos pra feature 2", depois da conclusão e dos commits da T1 na branch `feat/thiago`.

## 3. O que a IA fez

1. **Leitura:**
   - o cenário `gestao-de-pedidos.feature` (24 cenários, 34 execuções);
   - as páginas 5 e 6 do PDF do integrante;
   - o agregado provisório `PedidoAdm` do `.cml`;
   - o pedido da loja do Ricardo (status, envio, `CompraServico` e pontes existentes);
   - os prefixos de tabela em uso.
2. **Especificação** `F003.md`, com RN001 a RN009, o ciclo de vida do pedido, do pagamento e da custódia, e a tabela do Strategy.
3. **DBML:** 5 tabelas novas (`PAD_`, `RAS_`, `CVD_`, `LCV_`, `EPA_`), com índices únicos de idempotência.
4. **Plano técnico**, com:
   - o Strategy de encerramento financeiro;
   - o modelo tático e as SPIs;
   - o contrato REST;
   - a integração com a loja nos dois sentidos, sem alterar o domínio do Ricardo;
   - o inventário, os testes, os riscos e as decisões D1 a D6.
5. **User Story Map** §3.9 (US-76 a US-85) e **protótipos** §6.10 (T-P09 a T-P15). As telas foram desenhadas porque o PDF não tem nenhuma tela de pedidos.
6. **Supervisor:**
   - validou a sintaxe do `.cml`;
   - verificou a colisão de prefixos e a convenção de FKs;
   - montou a rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas e conferiu a trava GoF.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| O PDF não traz protótipos da Gestão de pedidos | As telas foram desenhadas no padrão visual da T1, e isso foi declarado nos protótipos e no relatório para o integrante validar |
| A loja não tem cancelamento de pedido pago nem transação revogada | Os dois viram reembolso na loja, e o status preciso fica no `adm`, sem mexer no domínio do Ricardo (D1) |
| Os repositórios usam `@Transactional` por método, o que não garante a "mesma transação" da RN007 | Nova SPI `IExecutorTransacional`, implementada com Spring em `infraestrutura` |
| O prefixo `EVP_` já é usado pelos eventos do pedido da loja | Os eventos administrativos usam `EPA_` |
| Um script de inserção converteu dois `README.md` de CRLF para LF | A IA restaurou o CRLF antes de concluir; o diff ficou só com as linhas novas |

## 5. Observações

- Nenhum código foi escrito, nada foi commitado e nenhum `git push` foi executado.
- A implementação aguarda as respostas do integrante às decisões D1 a D6.
