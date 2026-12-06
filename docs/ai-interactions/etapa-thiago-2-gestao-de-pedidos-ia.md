# Registro de Interação com IA — Etapas T2.3 a T2.5 — Gestão de pedidos — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 02/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. É a mesma sessão do planejamento da T2. Os papéis `backend-developer`, `frontend-developer`, `qa-engineer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 3 (Implementar), 4 (Validar cenários BDD) e 5 (Auditar e relatar) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-2-gestao-de-pedidos.md](../reports/etapa-thiago-2-gestao-de-pedidos.md)

## 2. Pedidos do integrante

1. Respostas ao gate:
   - D1: espelhar a loja.
   - D3: botão de simulação para a transação revogada.
   - D4: assinatura desenhada num quadro.
   - D2, D5 e D6: aceitas as recomendações.
2. "ta quero testar", interpretado como confirmação para implementar e deixar a funcionalidade pronta para teste.

## 3. O que a IA fez

1. **Domínio (`dominio-adm`):**
   - Criou o agregado `PedidoAdm`, imutável, com o ciclo `CRIADO → PAGO → ENVIADO → ENTREGUE`, custódia, despacho, rastreio, comprovante e encerramento.
   - Criou a `CarteiraVendedor`, com lançamentos idempotentes.
   - Criou o Strategy de encerramento financeiro (cancelamento, reembolso e estorno) e as 4 SPIs.
   - Reescreveu `GestaoDePedidosStepDefinitions` com serviços reais e removeu o `@esqueleto`.
   - Escreveu um teste de conformidade GoF.
2. **Infraestrutura:**
   - Criou 5 tabelas JPA.
   - Implementou os adaptadores que leem a loja e a comunidade e que levam as decisões do administrador à loja.
   - Criou a ponte do ciclo de vida do pedido da loja para o `adm`.
   - Escreveu testes `@DataJpaTest`.
3. **BFF:**
   - Criou o controlador REST com 9 rotas e as flags `pedidoAdm` na autenticação.
   - Criou a carga retroativa dos pedidos existentes.
   - Escreveu testes `@SpringBootTest`.
4. **Frontend:**
   - Criou as telas `/adm/pedidos` (abas com contadores, período, busca, carteira e selo de prioridade) e `/adm/pedidos/:numero` (detalhe com cartões e linha do tempo).
   - Criou os 5 modais, incluindo o quadro de assinatura em `canvas`, e o link "Pedidos" na barra do administrador.
   - Criou o store Zustand e os testes Vitest.
5. **Validação:**
   - Rodou a regressão de backend e frontend e o build.
   - Reconstruiu o contêiner do backend e executou ponta a ponta, contra o PostgreSQL, a compra na loja, o despacho, a entrega, o reembolso, o estorno e os cancelamentos.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| Ciclo de beans entre o assunto do Observer da loja e a sincronização adm → loja | O assunto passou a ser obtido de forma tardia (`ObjectProvider`) |
| Risco de ciclo de pacotes entre `carteira` e `pedido` | A carteira passou a referenciar o pedido pelo número em texto |
| Uma comparação com o tipo de encerramento violaria a regra do Strategy | O motivo do encerramento vindo da loja passou a ser informado por quem chama |
| NullAway recusou valores possivelmente nulos nas fábricas `Despacho.informar` e `ComprovanteEntrega.informar` | Os valores são validados e depois passados com `Objects.requireNonNull` |
| O teste do BFF esperava 422 para transições proibidas e o D5 respondeu 409 | O teste passou a seguir o mapeamento do D5, e a diferença foi registrada no relatório |
| A primeira reconstrução da imagem Docker falhou ao resolver a imagem base (erro transitório do BuildKit) | A IA repetiu o build, que concluiu normalmente |
| Testes de checkout e de avaliações do frontend falharam na suíte completa | A IA comprovou que falham também sem os testes da T2 e passam isolados. É intermitência já existente, registrada sem alterar código de outras equipes |

## 5. Decisões tomadas pela IA dentro do escopo aprovado

- **Atomicidade (RN007):** feita com a transação do D5 por `POST`, sem criar a SPI `IExecutorTransacional`.
- **Carga retroativa:** pedidos já reembolsados na loja ficam de fora, para não devolver o estoque duas vezes.
- **Aba "Outros":** traz um seletor de status (criado, cancelado ou estornado), porque o filtro do backend recebe um status por vez.
- **Ações:** os botões do detalhe vêm do backend já filtrados por autorização e status.

## 6. Observações

- Nada foi commitado e nenhum `git push` foi executado.
- Fica pendente a ciência do Ricardo sobre a ponte e a sincronização com a loja, e a do Lucas sobre o link na barra e a leitura do apelido (relatório, §7).
