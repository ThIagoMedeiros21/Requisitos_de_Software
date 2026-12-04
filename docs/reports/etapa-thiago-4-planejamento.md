# Relatório de Auditoria — Etapa T4, Validação do Planejamento — `F005 — Avise-me` (`adm`)

- **Data:** 04/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** artefatos da Etapa 1 (`architect` + `designer`) da T4 de Thiago Medeiros
- **Parecer:** ✅ **APROVADO COM CONDIÇÕES**. A Etapa 3 só começa depois que o integrante responder às decisões D1 a D4 do [plano](../plans/etapa-thiago-4-avise-me.md) (gate obrigatório de [docs/team-thiago.md](../team-thiago.md)).

## 1. Gate de confirmação
✅ O integrante pediu explicitamente: "bora pra feature 4". Nenhum código Java ou React foi produzido (0 arquivos alterados em `src/main` e em `frontend/src`).

## 2. Artefatos auditados

| Artefato | Local | Resultado |
| :--- | :--- | :--- |
| Especificação funcional | [tcghub/docs/adm/funcionalidades/F005.md](../../tcghub/docs/adm/funcionalidades/F005.md) | ✅ RN001–RN007 ligadas às RNs do PDF (páginas 9 e 10); conceitos; tabela do Strategy de canais. Coerente com `F002` (Avise-me habilitado ao esgotar, RN006 do catálogo; evento `EstoqueReposto`) e com `F003` (devolução repõe estoque) |
| Modelo relacional | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) | ✅ 4 tabelas novas (`AVR_`, `LDS_`, `NTF_`, `ECN_`), índice único de RN002 (`AVR_CLIENTE, PCT_ID`), índice de ordem da fila, índice único por canal em `ECN_` e lote imutável |
| Plano técnico | [docs/plans/etapa-thiago-4-avise-me.md](../plans/etapa-thiago-4-avise-me.md) | ✅ Escopo, Strategy, modelo tático, contrato REST, integração com catálogo, vitrine, carrinho e pagamento, frontend, inventário, testes, decisões, riscos e commits |
| User Story Map | [docs/user-story-map/README.md §3.11](../user-story-map/README.md) | ✅ US-95 a US-102, sem colidir com US-1 a US-94 |
| Protótipos | [docs/prototipos/README.md §6.11](../prototipos/README.md) | ✅ T-P21 a T-P25. O PDF não tem telas desta funcionalidade, e isso está declarado na seção |
| Linguagem onipresente | [docs/linguagem-onipresente/README.md](../linguagem-onipresente/README.md) | ⏳ Reservada para o integrante ([AGENTS.md §8](../../AGENTS.md)) |
| Modelo Context Mapper | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | ⏳ Provisório e inalterado; as diferenças estão listadas no plano, §3 |

## 3. Verificações objetivas

| Verificação | Comando / método | Resultado |
| :--- | :--- | :--- |
| Colisão de prefixos | `grep` dos prefixos novos nas entidades Java do `tcghub` | ✅ 0 ocorrências de `AVR_`, `LDS_`, `NTF_` e `ECN_` |
| Convenção de chave estrangeira | Nome da FK = nome da PK referenciada | ✅ `PCT_ID` (produto), `LDS_ID` e `NTF_ID` |
| Código de negócio | `git status` | ✅ Só documentação alterada (`F005.md`, `projeto.dbml`, plano, User Story Map e protótipos) |
| Cenários rastreados | `avise-me.feature` contra o plano e o User Story Map | ✅ 18/18 cenários (20 execuções) associados a uma história e a uma RN |
| `.cml` | Não alterado nesta etapa | ⏳ Sem validação necessária |

## 4. Rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas

| RN | Histórias | Protótipos | Tabelas / contratos |
| :--- | :--- | :--- | :--- |
| RN001 Só produto esgotado | US-95, US-96 | T-P21 | `PCT_` (visibilidade e `aviseMeHabilitado` do T1) |
| RN002 Um aviso por produto | US-96 | T-P21 | `AVR_` (índice único) |
| RN003 Notificação na reposição | US-97, US-99, US-101 | T-P21, T-P23, T-P25 | `AVR_`, `LDS_`, `NTF_`, `ECN_` + gatilho `IAvisoReposicaoGatilho` |
| RN004 Notificações no menu | US-98 | T-P22, T-P23 | `NTF_LEITURA` |
| RN005 Produto oculto cancela avisos | US-100 | — | `AVR_` apagado, `NTF_RESERVA_STATUS = ENCERRADA`, nenhum `ECN_` |
| RN006 Conversão pós-aviso | US-102 | T-P24 | `NTF_CONVERTIDA_EM` + chamada da ponte de pagamento da T2 |
| RN007 Papéis | US-95 a US-102 | Todas | Flags `aviseMe` e `aviseMeAdm` em `GET /backend/autenticacao` |

**Total:** 18/18 cenários, 7/7 RNs, 8 histórias, 5 protótipos.

## 5. Trava GoF

| Item | Resultado |
| :--- | :--- |
| Padrão do integrante | ✅ `Strategy`: `ICanalNotificacaoStrategy` com `Plataforma`, `Email` e `Push`, escolhidas por mapa em `ReposicaoAvisoServico` (sem `switch`). O cancelamento por ocultação (RN005) não chama estratégia, como pede a justificativa do [AGENTS.md §5](../../AGENTS.md) |
| `Observer` em código de Thiago | ✅ Nenhum. `EstoqueReposto` chega por chamada explícita do catálogo ao gatilho; a conversão chega por chamada explícita da ponte de pagamento já existente da T2. Nenhuma lista de assinantes nova |
| `Proxy` ou `Template Method` próprios | ✅ Nenhum previsto |

## 6. Arquitetura e grafo acíclico
✅ As classes novas ficam em `dominio-adm`. O gatilho é declarado no pacote `produto` e implementado em `aviseme`, sem ciclo entre pacotes. O contato do cliente, o e-mail e o push são SPIs implementadas em `infraestrutura`. A vitrine e o carrinho da loja são acessados pela `infraestrutura` e pelo BFF, nunca pelo domínio do `adm`.

## 7. Apontamentos e impacto em outras equipes

1. **Impacto em Ricardo Freitas (registrar e pedir ciência):** a página de produto (`ProductDetailPage`) recebe o componente `AviseMeButton`; a sincronização da vitrine passa a descontar as reservas ativas do Avise-me; "usar reserva" chama `CarrinhoServico.adicionarProduto`. Depende de D2 e D4.
2. **Impacto compartilhado:** `HeaderNavbar` recebe o sino (D4) e `AutenticacaoRecurso` ganha dois campos opcionais.
3. **Janela da reserva usada:** entre usar a reserva e criar o pedido, a unidade fica livre. O risco está documentado no plano, §10.
4. **Canais simulados:** com D3 = A, e-mail e push são gravados em caixas de saída, e o push usa a API de notificação do navegador.
5. **Sem protótipo oficial:** T-P21 a T-P25 são proposta do `designer`.

## 8. Próximo passo
O integrante responde às decisões **D1 a D4**. Com as respostas, a Etapa 3 segue o inventário da §7 do plano, e as Etapas 4 e 5 seguem os critérios da §8.

## 9. Gate do integrante — decisões registradas (04/12/2026)

| # | Resposta | Efeito |
| :---: | :--- | :--- |
| D1 | Gatilho explícito | O catálogo chama `IAvisoReposicaoGatilho.aoReporEstoque` e `aoOcultarProduto`, implementados por `ReposicaoAvisoServico` |
| D2 | Reserva no `adm` + carrinho | A vitrine publica estoque menos reservas ativas; "Usar minha reserva" libera a unidade e chama `CarrinhoServico.adicionarProduto`; o checkout de Ricardo não muda |
| D3 | Caixa de saída + navegador | E-mail e push gravados em caixas de saída; o push aparece pela API de notificação do navegador |
| D4 | Página do produto e menu | `AviseMeButton` na `ProductDetailPage` e `NotificationBell` no `HeaderNavbar`, com impacto registrado no §7 |
