# Registro de Interação com IA — Etapas T3.1 e T3.2 — Planejamento do Dashboard de vendas — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 04/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. Os papéis `architect`, `designer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 1 (Planejar) e 2 (Validar planejamento) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-3-planejamento.md](../reports/etapa-thiago-3-planejamento.md)

## 2. Pedido do integrante

1. "Bora pra feature 3", depois da conclusão, dos commits e do push da T2 na branch `feat/thiago`.

## 3. O que a IA fez

1. **Leitura:**
   - o cenário `dashboard-de-vendas.feature` (19 cenários, 20 execuções);
   - as páginas 7 e 8 do PDF do integrante;
   - o agregado provisório `EventoNegocio` do `.cml`;
   - as fontes de dados possíveis: eventos administrativos da T2 (`EPA_`), histórico de preço da T1 (`HPR_`), itens e tentativas de pagamento da loja do Ricardo (`IPE_`, `TPA_`);
   - os prefixos de tabela em uso.
2. **Especificação** `F004.md`, com RN001 a RN009, a tabela de tipos de evento, a tabela do Strategy e os tipos de dashboard com suas métricas.
3. **DBML:** 4 tabelas novas (`EVN_`, `SAN_`, `SNP_`, `SNM_`), com índice único de idempotência por origem do evento e de integridade por hash do snapshot.
4. **Plano técnico**, com:
   - o Strategy de granularidade temporal (dia e semana);
   - o modelo tático, as SPIs e a projeção analítica puxada das fontes, sem `Observer`;
   - o contrato REST;
   - as telas com gráficos em SVG próprio;
   - o inventário, os testes, os riscos e as decisões D1 a D6.
5. **User Story Map** §3.10 (US-86 a US-94) e **protótipos** §6.10 (T-P16 a T-P20). As telas foram desenhadas porque o PDF não tem nenhuma tela do dashboard.
6. **Supervisor:**
   - validou a sintaxe do `.cml`;
   - verificou a colisão de prefixos e a convenção de FKs;
   - montou a rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas e conferiu a trava GoF.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| O PDF não traz protótipos do Dashboard de vendas | As telas foram desenhadas no padrão visual da T1 e da T2, e isso foi declarado nos protótipos e no relatório para o integrante validar |
| O `.cml` provisório faz a T1 e a T2 empurrarem eventos para a projeção, o que se parece com `Observer` e não capta as falhas de pagamento da loja | A projeção passa a ser puxada das fontes por uma SPI com marca d'água (D1), sem alterar a T1, a T2 nem o código do Ricardo |
| O `IPedidoEventoObserver` do Ricardo não tem gancho de falha de pagamento | As falhas são lidas das tentativas recusadas (`TPA_`) pela mesma SPI, só em leitura |
| A RN1 pede receita líquida, mas o pedido da loja mistura produtos, desconto e frete | A receita usa o subtotal dos itens com o desconto rateado e exclui o frete (D2), para que coleções e categorias somem a receita do período |
| O PDF fala em "banco analítico", que não existe no projeto | O snapshot é gravado em tabelas próprias no mesmo PostgreSQL, com a tabela de destino como metadado validado (D4) |

## 5. Observações

- Nenhum código foi escrito, nada foi commitado e nenhum `git push` foi executado.
- Os `README.md` do User Story Map e dos protótipos e o `projeto.dbml` mantiveram o fim de linha CRLF; o diff tem só as linhas novas.
- A implementação aguarda as respostas do integrante às decisões D1 a D6.

## 6. Gate

O integrante aceitou as recomendações das decisões D1 a D6 em 04/12/2026; o registro está na §9 do relatório.
