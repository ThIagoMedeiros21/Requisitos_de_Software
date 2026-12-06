# Registro de Interação com IA — Etapas T4.3 a T4.5 — Avise-me — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 06/12/2026
- **Integrante:** Thiago Medeiros (`adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code. É a mesma sessão do planejamento da T4, continuada depois de compactações de contexto. Os papéis `backend-developer`, `frontend-developer`, `qa-engineer` e `supervisor` foram executados em sequência pelo mesmo agente.
- **Etapas cobertas:** 3 (Implementar), 4 (Validar cenários BDD) e 5 (Auditar e relatar) do workflow do [AGENTS.md](../../AGENTS.md)
- **Relatório:** [etapa-thiago-4-avise-me.md](../reports/etapa-thiago-4-avise-me.md)

## 2. Pedidos do integrante

1. Respostas ao gate, todas com a recomendação:
   - D1: contrato explícito.
   - D2: reserva no `adm` + carrinho.
   - D3: caixa de saída + navegador.
   - D4: página do produto + menu.
2. "vamos começar a implementação ta ultima funcionalidade. Só pra avisar que a main foi atualizada novamente": integrar a `main` nova e implementar a T4.

## 3. O que a IA fez

1. **Integração da `main`:** resolveu os conflitos com a Wishlist de Ricardo:
   - na autenticação, manteve os campos das duas equipes;
   - na configuração da loja, a lista da ponte de pedidos ficou com os observadores de Ricardo e as pontes da T1/T2;
   - renumerou os protótipos de Thiago para §6.9 a §6.12 e atualizou as referências.

   Regressão depois da integração: limpa, salvo as falhas já conhecidas.
2. **Domínio (`dominio-adm`):**
   - Criou o pacote `aviseme`: 3 agregados, Strategy de canais, 4 serviços e 9 SPIs.
   - Criou o gatilho `IAvisoReposicaoGatilho`, chamado pelo catálogo.
   - Reescreveu `AviseMeStepDefinitions` com serviços reais e removeu o `@esqueleto`.
   - Escreveu os testes de conformidade GoF e de notificação.
3. **Infraestrutura:**
   - Criou 4 tabelas JPA (`AVR_`, `LDS_`, `NTF_`, `ECN_`), o contato por e-mail da conta e as caixas de saída.
   - Fez a vitrine descontar as reservas e ligou a conversão na ponte de pagamento da T2.
   - Escreveu os testes `@DataJpaTest`.
4. **BFF:**
   - Criou os controladores do cliente e do administrador, a tarefa agendada de expiração, as flags na autenticação e a rota pública da situação do produto.
   - Escreveu testes `@SpringBootTest` com reposição, reserva, carrinho e compra paga reais.
5. **Frontend:**
   - Criou o botão Avise-me, o sino com painel e alerta do navegador, a página `/notificacoes`, a tela `/adm/avise-me` e a prévia no painel de edição do catálogo.
   - Inseriu cada componente com uma linha nas telas compartilhadas e escreveu 18 testes Vitest.
6. **Validação:**
   - Rodou a regressão completa do backend e do frontend e o build.
   - Iniciou o Docker Desktop, reconstruiu o backend e rodou um roteiro ponta a ponta pela API sobre PostgreSQL.
   - Conduziu as telas num Edge sem interface (Playwright), conferindo as capturas.
7. **Documentação:** atualizou o DBML e as tabelas de status dos dois `AGENTS.md`; escreveu o relatório final e este registro.

## 4. Problemas encontrados e como a IA resolveu

| Problema | Solução |
| :--- | :--- |
| Excluir um produto com fila violaria a FK de `AVR_`, e o histórico de lotes e notificações seria perdido | Gatilho chamado antes da exclusão; `LDS_`/`NTF_` guardam cópia do SKU e do nome, sem FK |
| Parâmetros `Instant` opcionais em JPQL falham no PostgreSQL | Consultas derivadas com limites fixos quando o período não é informado |
| Dois administradores repondo ao mesmo tempo poderiam atender o mesmo aviso | O aviso é excluído por ID e só é notificado se a exclusão afetou a linha |
| No `@DataJpaTest`, a violação da restrição única invalidava a sessão do teste | O caso da duplicidade virou um teste próprio, com a violação como última instrução |
| O resolvedor de conflitos encontrou um trecho a mais na autenticação | Tratamento do quarto trecho (getters) |
| Comandos longos falham no Bash do Windows; arquivos CRLF | Scripts no diretório temporário; edição que preserva CRLF |
| `previa` sem `quantidade` respondia 400 no teste de 403 | Parâmetro incluído na rota do teste |
| O texto dos ícones (ligaduras) entrava no `textContent` nos testes | Comparação por `stringContaining` |

## 5. Decisões tomadas pela IA dentro do escopo aprovado

- A expiração da reserva também é verificada em cada leitura, além da tarefa a cada minuto.
- O botão só é montado quando a vitrine mostra o produto esgotado.
- O e-mail sem endereço na conta não gera registro de envio (a estratégia devolve vazio).
- O alerta do navegador só aparece se o cliente der permissão pelo painel do sino; cada notificação alerta uma vez por sessão.

## 6. Observações

- Nenhum commit foi feito sem pedido e nenhum `git push`. Os comandos de commit foram entregues ao integrante, sem coautoria da IA.
- Pontos de contato em arquivos compartilhados e uma lacuna com a Wishlist de Ricardo estão registrados no relatório (§5 e §7).
