# Registro de Interação com IA — Integração da Wishlist com o Avise-me — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 08/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code
- **Funcionalidades afetadas:** Avise-me (T4, Thiago) e Wishlist (R4, Ricardo Freitas)

## 2. Pedido do integrante

1. "mas calma, quando adiciona na wishlist ele aparece pra notificar reposição mas n aparece no avise me"
2. Decisão do integrante, entre as opções apresentadas: **"Wishlist inscreve no Avise-me"**.
3. "massa, roda a aplicação"

## 3. Diagnóstico

A Wishlist tinha o próprio alerta de reposição, com um botão chamado "Avise-me quando chegar". Esse alerta só era guardado na loja e nunca chamava o Avise-me da T4. Eram dois sistemas com o mesmo nome e sem ligação entre eles.

## 4. O que a IA fez

1. **Domínio (`dominio-adm`):** criou `AviseMeServico.sincronizarInteresse(skus, interessado)`.
   - Ligar o interesse inscreve o cliente só nos produtos que aceitam aviso (RN001) e em que ele ainda não está na fila (RN002).
   - Desligar cancela as inscrições existentes.
   - É um contrato explícito, sem Observer: a trava GoF reserva o Observer ao Ricardo (AGENTS.md §5).
2. **BDD:** criou 3 cenários em `avise-me.feature` (inscrever só nos esgotados, não duplicar, cancelar) e os passos correspondentes.
3. **BFF:** criou `AviseMeWishlistIntegracao` (pacote `adm.aviseme`). A ponte acha os produtos da loja pela carta e pela condição do item e liga ou desliga o interesse. Uma falha na ponte é registrada em log e não desfaz a alteração da Wishlist.
4. **Arquivos de Ricardo (impacto registrado):**
   - `WishlistControlador` recebe a ponte e a chama ao incluir, alterar e excluir item.
   - `wishlistQueries.ts` passou a recarregar os dados do Avise-me depois dessas mutações.
   - Nenhuma regra do domínio da Wishlist foi alterada.
5. **Teste:** criou em `AviseMeControladorTest` um teste com Wishlist real: incluir com alerta inscreve, desligar cancela, religar inscreve e excluir cancela.

## 5. Validação

| Módulo | Resultado |
| :--- | :--- |
| `dominio-adm` | 167/167 (Cucumber 133, com os 3 cenários novos) |
| `dominio-comunidade` / `dominio-loja` / `aplicacao` | 82/82, 54/54, 11/11 |
| `infraestrutura` | 78/79. A falha em `PedidoRepositorioTest` já existia (relatório da T1, §3.2) |
| `ui-backend` | 60/60 |
| Frontend | `tsc` limpo, 143/143 testes passando. Um teste de pedidos falhou por tempo com o Maven rodando ao mesmo tempo e passou sozinho |
| Aplicação no Docker | Incluir a carta OP09-473 na Wishlist com alerta colocou o cliente na fila (posição 2). Desligar o alerta na tela da Wishlist cancelou a inscrição |

## 6. Observações

- Desligar o alerta ou excluir o item cancela a inscrição no Avise-me, mesmo que o cliente tenha entrado na fila pela página do produto.
- Continua em aberto o outro sentido da lacuna, que é do Ricardo: a reposição feita pelo administrador não dispara o alerta da própria Wishlist.
- Pela regra do AGENTS.md §4, a mudança nos arquivos do Ricardo precisa da validação dele.
- Nenhum commit nem `git push` foi feito pela IA.
- Correção feita na conversa: a IA tinha dito que o administrador não pode se inscrever no Avise-me. Pode, porque a regra aceita usuário ou administrador.

## 7. Segunda etapa: carta que esgota depois de entrar na Wishlist

**Pedido:** "cara as cartas ainda nao aparecem na parte de adm, eu preciso que quando ele coloque na wishlist mas a carta n ta disponivel apareça no avise me"

**Diagnóstico:**

- O produto da carta OP07-038 (`PRD-OP07-038-NM`) estava esgotado, mas com o Avise-me desligado. Ele foi cadastrado antes do padrão "habilitado", e por isso a ponte o ignorava.
- Também não era tratado o caso de uma carta que entra na Wishlist ainda com estoque e esgota depois.

**O que a IA fez:**

1. Criou no `IAvisoReposicaoGatilho` (contrato explícito do catálogo, sem Observer) o método `aoAtualizarProduto(antes, depois)`, com implementação padrão vazia.
   - O catálogo o chama no cadastro, no `aplicar`, no `aplicarSemEvento` e na movimentação de estoque por venda e devolução.
   - O `ReposicaoAvisoServico` age só na transição para "aceita aviso" (esgotado e com o Avise-me habilitado). Nesse momento, ele coloca na fila os interessados, na ordem do interesse e sem duplicar.
2. Criou a SPI `IInteresseReposicaoConsulta` no `dominio-adm`, implementada em `InteresseReposicaoWishlistInfra` (infraestrutura, pacote `adm.aviseme`). A implementação lê as Wishlists com alerta de reposição para a carta e a condição do produto na loja.
3. **BDD:** 2 cenários novos em `avise-me.feature` (esgotar com o Avise-me ligado põe os interessados na fila; com o Avise-me desligado, não).
4. **BFF:** criou um teste em que o item entra na Wishlist com estoque e o cliente entra na fila quando o administrador esgota o produto.
5. **Dados locais (Docker):**
   - ligou `PCT_AVISE_ME_HABILITADO` em `PRD-OP07-038-NM`;
   - regravou pela API os itens da Wishlist de `lucas` e `a`, o que os colocou na fila (posições 1 e 2);
   - o produto passou a aparecer em "Produtos com fila" na tela `/adm/avise-me`.

**Validação:**

| Módulo | Resultado |
| :--- | :--- |
| `dominio-adm` | 169/169 (Cucumber 135) |
| `ui-backend` | 60/61. `AviseMeControladorTest` passou 7/7. A falha em `LojaControladoresTest` é a intermitente já conhecida (`expiraEm`) |
| `infraestrutura` | 78/79, só a falha conhecida |

## 8. Terceira etapa (desfeita): cadastrar no catálogo as cartas pedidas na Wishlist

**Pedido:** "crie uma função no avise me pra adicionar automaticamente no catalogo". Entre as opções apresentadas, o integrante escolheu **"Botão no admin para cadastrar"**.

**O que a IA fez:**

1. Criou na tela `/adm/avise-me` a aba "Cartas pedidas". A aba listava as cartas das Wishlists sem produto no catálogo e as cadastrava com preço, preço mínimo e quantidade inicial. Os clientes com alerta entravam na fila.
2. A funcionalidade passou nos testes e foi validada na aplicação.

**Reversão:** depois de ver o resultado, o integrante pediu "volte atras, tire essa opção pfv". A IA removeu tudo o que essa etapa criou:

- serviço, SPI, rotas do BFF, aba e testes;
- os 2 cenários BDD.

As etapas 1 e 2 (Wishlist inscreve no Avise-me; produto que esgota coloca os interessados na fila) continuam valendo.

**Validação depois da reversão:**

| Módulo | Resultado |
| :--- | :--- |
| `dominio-adm` | 169/169 (Cucumber 135) |
| `infraestrutura` | 78/79, só a falha conhecida |
| `ui-backend` | 60/61, com `AviseMeControladorTest` 7/7 |
| Frontend | `tsc` limpo, 143/143 |

**Dados locais:** o produto `PRD-OP01-006-NM` (Otama, Near Mint) foi criado no Docker durante o teste da etapa desfeita e continua no catálogo local.
