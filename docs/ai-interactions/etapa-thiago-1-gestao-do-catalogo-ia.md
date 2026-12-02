# Registro de Interação com IA — Etapas T1.3 a T1.5 — Gestão do catálogo — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 02/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. É a mesma sessão da Onda 1 e do planejamento da T1. Os papéis `backend-developer`, `frontend-developer`, `qa-engineer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 3 (Implementar), 4 (Validar cenários BDD) e 5 (Auditar e relatar) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-1-gestao-do-catalogo.md](../reports/etapa-thiago-1-gestao-do-catalogo.md)

## 2. Pedidos do integrante

1. "Pode começar a gestão do catálogo", com as respostas ao gate: D1 integrar com a loja, D2 usar a conta de administrador existente, D3 "Alinhar com o de Lucas" e D4 omitir itens sem RN.

## 3. O que a IA fez

1. **Domínio (`dominio-adm`):**
   - Criou os agregados `Colecao`, `Carta`, `Deck` e `Produto`, imutáveis e com invariantes das RN001 a RN009.
   - Criou o Strategy de validação por categoria e o serviço `MovimentacaoEstoqueServico`.
   - Reescreveu `GestaoDoCatalogoStepDefinitions` com serviços reais e SPIs simuladas com Mockito, e removeu o `@esqueleto`.
   - Escreveu um teste de conformidade GoF.
2. **Aplicação e infraestrutura:**
   - Criou a projeção e os indicadores CQRS e as 9 tabelas JPA.
   - Implementou os adaptadores da loja (vitrine e histórico de vendas) e a ponte do pedido para o estoque do catálogo.
   - Escreveu testes `@DataJpaTest`.
3. **BFF:** criou 4 controladores REST, as flags `catalogoAdm` na autenticação, a semente que espelha a vitrine da loja e o deck ST-01, e testes `@SpringBootTest`.
4. **Frontend:** criou a página `/adm/catalogo` com indicadores, filtros, tabela paginada, painel de edição, modal de esgotamento, log de auditoria e cadastro em 2 etapas. Também criou o link "Catálogo" na barra do administrador, o store Zustand e os testes Vitest.
5. **Validação:**
   - Rodou a regressão completa de backend e frontend e o build.
   - Reconstruiu o contêiner do backend e executou o ciclo do produto ponta a ponta contra o PostgreSQL.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| NullAway recusou o construtor da entidade de produto | O construtor passou a receber o agregado inteiro e a preencher todos os campos obrigatórios |
| `observadoresAdicionais`, previsto no plano, não existe na configuração da loja | A ponte foi adicionada ao fim da lista do `PedidoEventoObserver` e o desvio foi registrado no relatório |
| O teste da T1 deixou um produto oculto no contexto Spring compartilhado e quebrou `VitrinePublicaControladorTest` | O teste passou a reexibir o produto ao final |
| Três falhas de outras equipes apareceram na regressão | A IA confirmou que já existiam: `wishlist.feature` sem `@esqueleto`, id de pedido dependente da ordem dos testes, precisão de `Instant` no Windows. As falhas foram registradas, sem alterar código de outras equipes |
| Uma verificação de segurança do Claude Code bloqueou um `rm` de arquivo de cookies com caminho em variável | A IA usou outro arquivo e depois um script Python no diretório temporário, sem apagar nada |

## 5. Decisões tomadas pela IA dentro do escopo aprovado

- **Formato do SKU:** igual ao código do produto da loja (`PRD-…`), para que a sincronização (D1) não mude a vitrine semeada.
- **Botão "Zerar":** abre o modal de esgotamento, porque a RN006 exige motivo.
- **Semente:** preço mínimo semeado = 60% do preço.
- **Exclusão:** um produto excluído do catálogo só é desativado na loja.

## 6. Observações

- Nada foi commitado e nenhum `git push` foi executado.
- Ficam pendentes a ciência do Ricardo sobre a ponte e a do Lucas sobre o link na barra e o `ContextoUsuarioAdm` (relatório, §7).
