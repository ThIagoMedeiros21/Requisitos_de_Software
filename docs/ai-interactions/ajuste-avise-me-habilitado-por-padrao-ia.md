# Registro de Interação com IA — Ajuste: Avise-me habilitado por padrão — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 08/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code
- **Funcionalidades afetadas:** Gestão do catálogo (T1) e Avise-me (T4)

## 2. Pedido do integrante

1. "claude, pq eu n consigo adicionar nada no avise me?"
2. Depois do diagnóstico: "pode fazer".

## 3. Diagnóstico

O botão Avise-me só aparece quando o produto atende às três condições:

- estoque 0;
- visibilidade `ESGOTADO`;
- Avise-me habilitado.

Todo produto nascia com o Avise-me desligado. A única forma de ligá-lo era a ação "Marcar como esgotado" do catálogo. Um produto que esgotava por venda, ou por edição do estoque para 0, aparecia como esgotado na loja, mas sem o botão. Além disso, só cliente pode se inscrever: logado como administrador, o botão nunca aparece.

## 4. O que a IA fez

1. **Domínio:** em `Produto.cadastrar`, o Avise-me passou a nascer habilitado (`AVISE_ME_PADRAO = true`). O administrador continua podendo desligá-lo ao marcar o produto como esgotado (RN006).
2. **BDD:** em `gestao-do-catalogo.feature`:
   - o cenário de cadastro com estoque 0 passou a verificar o Avise-me habilitado;
   - foi criado o cenário "Produto que esgota pela edição do estoque já aceita o Avise-me".
3. **Frontend:** o selo "Avise-me ativo" da tabela do catálogo passou a aparecer só em produto esgotado.

## 5. Validação

| Módulo | Resultado |
| :--- | :--- |
| `dominio-adm` (unitários + Cucumber) | Tudo passando |
| `infraestrutura` | 78/79. A falha em `PedidoRepositorioTest` já existia (dependência da ordem dos IDs no H2; relatório da T1, §3.2). O teste passa sozinho, também sem a mudança |
| `ui-backend` | 58/59, com `AviseMeControladorTest` 5/5 e `CatalogoAdmControladoresTest` 5/5. A falha em `LojaControladoresTest` já existia (`expiraEm` em nanossegundos contra microssegundos do banco; relatório da T1, §3.2) |
| Frontend (Vitest + `tsc`) | 143/143, checagem de tipos limpa |

## 6. Observações

- Produtos já gravados no banco mantêm o valor antigo. Para habilitar os esgotados existentes, é preciso uma atualização no banco (comando entregue ao integrante).
- Nenhum commit nem `git push` foi feito pela IA.
