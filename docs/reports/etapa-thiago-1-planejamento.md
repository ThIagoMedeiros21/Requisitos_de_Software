# Relatório de Auditoria — Etapa T1, Validação do Planejamento — `F002 — Gestão do catálogo` (`adm`)

- **Data:** 02/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** artefatos da Etapa 1 (`architect` + `designer`) da T1 de Thiago Medeiros
- **Parecer:** ✅ **APROVADO COM CONDIÇÕES**. A Etapa 3 só começa depois que o integrante responder às decisões D1 a D4 do [plano](../plans/etapa-thiago-1-gestao-do-catalogo.md#9-decisões-para-o-integrante-gate-antes-da-etapa-3) (gate obrigatório de [docs/team-thiago.md](../team-thiago.md)).

## 1. Gate de confirmação
✅ O integrante pediu explicitamente: "pode começar a gestão do catálogo". Nenhum código Java ou React foi produzido (0 arquivos alterados em `src/main`).

## 2. Artefatos auditados

| Artefato | Local | Resultado |
| :--- | :--- | :--- |
| Especificação funcional | [tcghub/docs/adm/funcionalidades/F002.md](../../tcghub/docs/adm/funcionalidades/F002.md) | ✅ RN001–RN009 numeradas, sem contradição entre si nem com `F001` (Aberturas), com tabela de correspondência com as RNs do PDF |
| Modelo relacional | [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) | ✅ 9 tabelas novas, nomes maiúsculos, prefixos de 3 letras, IDs autoincrementados, colunas de índice nas listas |
| Plano técnico | [docs/plans/etapa-thiago-1-gestao-do-catalogo.md](../plans/etapa-thiago-1-gestao-do-catalogo.md) | ✅ Escopo, Strategy, modelo tático, contrato REST, integração, frontend, inventário, testes, decisões, riscos e commits |
| User Story Map | [docs/user-story-map/README.md §3.8](../user-story-map/README.md) | ✅ US-66 a US-75, sem colidir com US-1 a US-65 já existentes |
| Protótipos | [docs/prototipos/README.md §6.9](../prototipos/README.md) | ✅ T-P01 a T-P08 mapeados às 8 telas das páginas 3 a 5 do PDF |
| Linguagem onipresente | [docs/linguagem-onipresente/README.md §13](../linguagem-onipresente/README.md) | ⏳ Reservada para o integrante (decisão da Onda 1); termos provisórios coerentes com `F002.md` |
| Modelo Context Mapper | [tcghub/docs/adm/projeto.cml](../../tcghub/docs/adm/projeto.cml) | ⏳ Provisório, aguardando o `.cml` do integrante; as diferenças estão listadas no plano, §3 |

## 3. Verificações objetivas

| Verificação | Comando / método | Resultado |
| :--- | :--- | :--- |
| Sintaxe do `.cml` do `adm` | `mvn exec:java -f .agents/skills/validar-modelo/scripts/pom.xml -Dexec.args="validate --input docs/adm/projeto.cml"` | ✅ "The CML file 'docs/adm/projeto.cml' has been validated without errors." (Context Mapper CLI 6.12.0) |
| Colisão de prefixos | Prefixos duplicados entre `docs/*/projeto.dbml` | ✅ 0 duplicados. Novos: `CLC_`, `CRT_`, `CCR_`, `DCK_`, `DCP_`, `PCT_`, `HPR_`, `AJE_`, `EVC_` |
| Convenção de chave estrangeira | Nome da FK = nome da PK referenciada | ✅ 8/8 FKs conformes |
| Código de negócio | `git status` em `src/main` | ✅ Nenhum arquivo alterado |
| Cenários rastreados | `gestao-do-catalogo.feature` contra o plano e o User Story Map | ✅ 32/32 cenários associados a uma história e a uma RN |

## 4. Rastreabilidade RN ↔ cenários ↔ histórias ↔ protótipos ↔ tabelas

| RN | Cenários | Histórias | Protótipos | Tabelas |
| :--- | :---: | :--- | :--- | :--- |
| RN001 Código de carta único | 3 | US-67 | T-P06 | `CRT_CARTA` (`CRT_CODIGO` único), `CCR_CARTA_COR` |
| RN002 Composição de deck | 5 | US-68 | T-P06 | `DCK_DECK`, `DCP_DECK_COMPOSICAO` |
| RN003 Histórico de preço | 2 | US-71 | T-P02, T-P03 | `HPR_HISTORICO_PRECO`, `EVC_EVENTO_CATALOGO` |
| RN004 Estoque e preço válidos | 6 | US-69, US-71, US-72 | T-P03, T-P06, T-P07 | `PCT_PRODUTO_CATALOGO`, `AJE_AJUSTE_ESTOQUE` |
| RN005 Produto vendido não é apagado | 3 | US-74 | T-P01, T-P03 | `PCT_VISIBILIDADE` + SPI `IHistoricoVendaConsulta` |
| RN006 Esgotar com auditoria | 2 (4 execuções) | US-73 | T-P04, T-P05 | `AJE_CODIGO_AUDITORIA` único, `PCT_AVISE_ME_HABILITADO`, `EVC_` |
| RN007 Movimentação automática | 4 (6 execuções) | US-72, US-74, US-75 | — | `AJE_PEDIDO_REFERENCIA` (idempotência), `EVC_` |
| RN008 Coleção sem vínculos | 3 | US-66 | T-P01 | `CLC_COLECAO` |
| RN009 Autorização de administrador | 1 + todos os cenários de escrita | US-66 a US-74 | Todas | Flags em `GET /backend/autenticacao` |
| Produtos (listagem e edição) | 3 | US-69, US-70 | T-P01, T-P08 | `PCT_PRODUTO_CATALOGO` |

**Total:** 32/32 cenários, 9/9 RNs, 10 histórias, 8 protótipos.

## 5. Trava GoF

| Item | Resultado |
| :--- | :--- |
| Padrão do integrante | ✅ `Strategy`: `IValidacaoCategoriaProdutoStrategy` com 3 estratégias concretas, escolhidas por mapa em `ProdutoServico` (sem `switch`) |
| `Observer` em código de Thiago | ✅ Nenhum. Os eventos vão para uma única SPI (`IEventoCatalogoRegistro`) por chamada direta |
| `Proxy` ou `Template Method` próprios | ✅ Nenhum previsto |
| **Ponte `EstoqueCatalogoPedidoObserver` (D1-A)** | ⚠️ **Aceita com condição.** A classe implementa a interface `IPedidoEventoObserver` do Ricardo e fica no pacote dele (`infraestrutura.loja`), registrada em `observadoresAdicionais`. É o mesmo arranjo da ponte `CompraVerificadaPedidoObserver` usada pelo Lucas, que já foi aprovada. O `Observer` continua sendo do Ricardo, e o código de Thiago só expõe o serviço explícito `MovimentacaoEstoqueServico`. **Condição:** avisar o Ricardo e registrar a ciência dele no relatório final da T1. |

## 6. Arquitetura e grafo acíclico
✅ Todas as classes novas ficam em `dominio-adm`, que continua dependendo só de `dominio-compartilhado`. O acesso a dados da loja ocorre apenas por SPIs (`IHistoricoVendaConsulta`, `IVitrineLojaSincronizacao`) implementadas em `infraestrutura`. O `ColecaoIdentificador` existente (usado por `comunidade` e `loja`) é reaproveitado sem mudança de contrato.

## 7. Apontamentos (não impeditivos)

1. **Referências lógicas no DBML:** `DCK_LIDER_CODIGO` e `DCP_DECK_COMPOSICAO.DCP_CARTA_CODIGO` guardam o código da carta, e não uma FK para `CRT_CARTA`. É aceitável porque a RN002 valida a composição pelo código. Se o integrante preferir integridade referencial, troque pela FK `CRT_ID` antes da Etapa 3.
2. **`.cml` provisório:** reconciliar com o `.cml` do integrante usando a lista do plano (§3) assim que ele chegar.
3. **Proxy do Vite:** o padrão `18080` em `frontend/vite.config.ts` diverge da porta `8080` do Docker e do README. Não é escopo da T1; recomenda-se combinar a correção com a equipe.
4. **Estoque da loja sem devolução no reembolso:** observado em `DisponibilidadeEstoqueObserver.aoReembolsarPedido`. A opção D1-A contorna isso, porque a sincronização sobrescreve o total da loja com o estoque do `adm`.

## 8. Próximo passo
O integrante responde às decisões **D1 a D4**. Com as respostas, a Etapa 3 (Implementar) segue o inventário da §7 do plano, e as Etapas 4 e 5 seguem os critérios da §8.

## 9. Gate do integrante — decisões registradas (02/12/2026)

| # | Resposta | Efeito |
| :---: | :--- | :--- |
| D1 | Integrar com a loja | Ponte RN7 em `infraestrutura.loja` + sincronização da vitrine. Condição da §5: registrar a ciência do Ricardo no relatório final |
| D2 | Usar a conta existente | Sem agregado `Admin`; administrador = `UsuarioIdentificador` com `ADMINISTRADOR` |
| D3 | Alinhar com o painel do Lucas | Mantém a barra superior (`AdminNavbar`) e acrescenta "Catálogo"; a barra lateral do PDF não é reproduzida |
| D4 | Omitir ou adiar | Margem, giro, cotação, exportar e relatórios fiscais ficam fora da T1 |

Gate liberado: a Etapa 3 (Implementar) pode começar.
