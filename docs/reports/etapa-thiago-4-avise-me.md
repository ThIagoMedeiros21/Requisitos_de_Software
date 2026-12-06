# Relatório de Auditoria — Etapas 3 a 5: Implementação e Validação de `T4 — Avise-me` (`adm / F005`)

- **Data:** 06/12/2026
- **Auditor:** agente `supervisor` ([.agents/skills/supervisor/SKILL.md](../../.agents/skills/supervisor/SKILL.md))
- **Objeto:** implementação da T4 de Thiago Medeiros, conforme o [plano](../plans/etapa-thiago-4-avise-me.md) aprovado em [etapa-thiago-4-planejamento.md](etapa-thiago-4-planejamento.md)
- **Decisões do integrante (gate):**
  - D1: contrato explícito `IAvisoReposicaoGatilho`, chamado pelo catálogo ao repor, editar ou devolver estoque e ao ocultar.
  - D2: reserva no `adm`; a vitrine publica o estoque sem as unidades reservadas; "Usar minha reserva" põe o produto no carrinho pelo BFF.
  - D3: canais e-mail e push como caixa de saída (`ECN_`) mais o alerta do navegador (API `Notification`).
  - D4: botão inserido na `ProductDetailPage` de Ricardo e sino no `HeaderNavbar` compartilhado.
- **Parecer:** ✅ **APROVADO COM RESSALVAS.** Nenhuma ressalva bloqueia a T4:
  - algumas pedem ciência das equipes de Ricardo e Lucas: os pontos de contato em arquivos compartilhados (§5);
  - uma é uma lacuna de integração fora do escopo da T4: o alerta de reposição da Wishlist de Ricardo (§7);
  - as falhas restantes já existiam e são de outras equipes (§3.2).

Com a T4, **as quatro funcionalidades de Thiago estão implementadas** e nenhuma `.feature` do `adm` tem `@esqueleto`.

## 1. Resumo

O Avise-me funciona de ponta a ponta:

- **Inscrição (RN001, RN002):** o botão aparece só em produto esgotado com o aviso habilitado. O cliente entra na fila uma única vez por produto (regra no domínio e restrição única em `AVR_`), vê a posição e pode cancelar.
- **Reposição (RN003):** ao repor, editar ou devolver estoque, o catálogo chama o gatilho. Os primeiros da fila são atendidos, uma unidade cada, até a quantidade reposta. Cada atendido recebe uma notificação pelos três canais e uma reserva de 30 minutos. O disparo gera um lote imutável.
- **Reserva:** a vitrine da loja publica o estoque menos as reservas vigentes. A reserva expira (tarefa agendada a cada minuto e verificação em toda leitura), é usada (a unidade volta à loja e vai para o carrinho) ou é encerrada pela ocultação.
- **Notificações (RN004):** sino com selo ("9+" acima de 9), painel com as 5 mais recentes, página `/notificacoes` com contagem regressiva da reserva, marcar como lida e dispensar.
- **Ocultação (RN005):** apaga a fila e encerra as reservas sem acionar nenhum canal.
- **Conversão (RN006):** o pagamento aprovado de um pedido com o produto, em até 24 h (inclusive), marca a notificação como convertida. O painel do administrador mostra a taxa por período.
- **Administrador (RN007):** tela `/adm/avise-me` com indicadores, filas em ordem, lotes com os envios por canal e a prévia da reposição no painel de edição do catálogo.

## 2. Inventário

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacote `aviseme` (+ `spi`), `@NullMarked`: agregados `AvisoReposicao`, `LoteDisparo` e `Notificacao` (com `ReservaAviso` e `EnvioCanal`); `ICanalNotificacaoStrategy` com `Plataforma`, `Email` e `Push`; serviços `AviseMeServico`, `ReposicaoAvisoServico` (implementa o gatilho), `NotificacaoServico` e `ConversaoAvisoServico`; VOs de consulta (`SituacaoAviseMe`, `FilaProduto`, `PreviaReposicao`, `TaxaConversao`, `PainelAviseMe` etc.); 9 SPIs. No pacote `produto`: `OrigemReposicao` e `spi/IAvisoReposicaoGatilho` (com `NENHUM`), chamados por `ProdutoServico` e `MovimentacaoEstoqueServico` |
| `dominio-adm` (testes) | `AviseMeStepDefinitions` real (serviços reais, `ProdutoServico` ligado ao gatilho, vitrine em memória, relógio ajustável); `RepositoriosAviseMeEmMemoria`; `RelogioAjustavel`; `@esqueleto` removido; `ConformidadeStrategyAviseMeTest` (7); `NotificacaoTest` (6) |
| `infraestrutura` | `AvisoReposicaoJpa` (`AVR_`), `LoteDisparoJpa` (`LDS_`), `NotificacaoJpa` (`NTF_`), `EnvioCanalJpa` (`ECN_`) e repositórios; `ContatoClienteConsultaInfra` (e-mail da conta); `CaixaSaidaEmailInfra` e `CaixaSaidaPushInfra` (log); `AviseMeInfraConfiguracao`; vitrine descontando reservas em `VitrineLojaSincronizacaoInfra`; conversão na ponte da T2 (`PedidoAdmPedidoObserver`); `AviseMeRepositorioTest` (3) |
| `ui-backend` | `AviseMeControlador` (7 rotas em `/backend/aviseme`), `AviseMeAdmControlador` (6 rotas em `/backend/adm/aviseme`), `AviseMeConfiguracao` (estratégias, serviços, tarefa `@Scheduled` de expiração); flags `aviseMe` e `aviseMeAdm` em `AutenticacaoRecurso`; rota pública `GET aviseme/produto/*`; `AviseMeControladorTest` (5) |
| `frontend` | `features/aviseme/**` (tipos, API, consultas, `AviseMeButton`, `NotificationBell`, `ReservaStatus`, `useAlertaNavegador`, `NotificationsPage`); `features/adm/aviseme/**` (tipos, API, consultas, `AdminAviseMePage`); `adm/catalog/components/RestockAlertPreview.tsx`; `stores/aviseMeUiStore.ts`; rotas `/notificacoes` e `/adm/avise-me`; link no `AdminNavbar`; inserções de uma linha em `ProductDetailPage`, `HeaderNavbar` e `EditProductDrawer`; 4 arquivos de teste (18 testes) |
| Documentação | `projeto.dbml` (cópia do SKU e do nome em `LDS_`/`NTF_`, sem FK, e nomes dos índices), [AGENTS.md](../../AGENTS.md) §4 e [tcghub/AGENTS.md](../../tcghub/AGENTS.md) (status "Implementado") |

## 3. Testes verificados

### 3.1 Testes da T4

| Suíte | Resultado |
| :--- | :--- |
| Cucumber `avise-me.feature` | **20/20 execuções passando**, sem `PendingException` (dentro das 129 do `dominio-adm`) |
| `ConformidadeStrategyAviseMeTest` + `NotificacaoTest` | 13/13 |
| `AviseMeRepositorioTest` (`@DataJpaTest`, H2) | 3/3: fila em ordem com desempate, aviso único (violação no banco), exclusão por ID que devolve `false` na segunda vez, envio único por canal, reservas vigentes e vencidas no prazo exato, leitura, conversão e contagens por período |
| `AviseMeControladorTest` (`@SpringBootTest`) | 5/5: flags; 403 do administrador; 422 em produto com estoque; 409 na inscrição duplicada; reposição de 2 com 3 na fila (lote, 3 envios por cliente, vitrine 0, fila restante); 403 sobre notificação alheia; uso da reserva (vitrine 1, carrinho, 409 no reuso); conversão após compra paga real; cancelamento; ocultação sem envio |
| Vitest (botão, sino, notificações, administrador, prévia, store) | 18/18 |

### 3.2 Regressão completa

`mvn test` em todos os módulos, com `-Dmaven.test.failure.ignore=true`:

| Módulo | Testes | Falhas / erros | Situação |
| :--- | :---: | :---: | :--- |
| `dominio-adm` | 163 | 0 | ✅ (Cucumber 129/129, nenhum `@esqueleto`) |
| `dominio-comunidade` | 82 | 0 | ✅ |
| `dominio-loja` | 54 | 0 | ✅ |
| `aplicacao` | 11 | 0 | ✅ |
| `infraestrutura` | 79 | 1 | Já existia: `PedidoRepositorioTest.garanteRestricoesUnicasBuscaExpiradosEInexistente` (loja) |
| `ui-backend` | 59 | 1 | Já existia: `LojaControladoresTest.checkoutPix…F003` (precisão de `Instant`) |

Frontend: **43 arquivos, 143 testes passando** (eram 125); `npm run build` sem erros. Os testes existentes da `ProductDetailPage` e do `HeaderNavbar` continuam passando.

### 3.3 Ponta a ponta no Docker (PostgreSQL)

Ambiente: `docker compose build backend` e `up -d backend` (Hibernate criou `AVR_`, `LDS_`, `NTF_` e `ECN_`), roteiro pela API do BFF e telas conduzidas num Edge sem interface (Playwright) com o Vite em `127.0.0.1:5173`.

1. **Esgotar:** dois produtos novos esgotados com o Avise-me habilitado; o botão aparece.
2. **Inscrever:** `ricardo` na posição 1 e `lucas` na 2; a segunda inscrição de `ricardo` recebe 409; `ricardo` recebe 403 na gestão.
3. **Repor 1 unidade:** a prévia indica `ricardo` atendido e 1 restante. Depois da reposição:
   - `ricardo` tem 1 não lida e reserva ativa por 30 minutos;
   - a vitrine mostra 0 unidades;
   - `lucas` continua na fila;
   - o lote registra 1 atendido e 1 restante, com envios `PLATAFORMA`, `EMAIL` (`ricardo@tcghub.com`) e `PUSH`.
4. **Usar, comprar e pagar:** a reserva fica `USADA` e lida, a unidade vai ao carrinho, o pedido PED-1012 é pago no cartão, e o painel passa de 0 para 1 convertida; a notificação aparece como convertida.
5. **Ocultar o segundo produto:** a fila é cancelada, nenhum lote é criado e `ECN_` ganha só os 3 envios da reposição.
6. **Telas:** botão nos estados "na fila" e "Reservado para você até HH:MM"; sino com selo e painel; `/notificacoes` com contagem regressiva e "Usar minha reserva"; `/adm/avise-me` com indicadores (taxa 33,33%), filas e detalhe do lote com os três canais.

## 4. Conformidade

| Regra | Onde é garantida | Evidência |
| :--- | :--- | :--- |
| RN001 Só produto esgotado com aviso habilitado | `ProdutoAvisavel.aceitaAviso`, `AvisoReposicao.inscrever` (422) | Cucumber, teste do controlador, Vitest e E2E |
| RN002 Um aviso por produto | `AviseMeServico.inscrever` (409) e restrição única `(AVR_CLIENTE, PCT_ID)` | Cucumber, `@DataJpaTest`, teste do controlador e E2E |
| RN003 Atendimento em ordem, 1 unidade, 3 canais, reserva de 30 min, lote | `ReposicaoAvisoServico.atenderReposicao` (exclui o aviso por ID antes de notificar), `ReservaAviso`, vitrine com `max(0, estoque − reservas)` | Cucumber, `@DataJpaTest`, teste do controlador e E2E |
| RN004 Não lidas, lida, dispensada, só o dono | `NotificacaoServico` (403 para terceiros), `Notificacao.marcarComoLida`/`dispensar` | Cucumber, teste do controlador, Vitest e E2E |
| RN005 Ocultação sem canal | `cancelarAvisos` não chama estratégia; reservas encerradas; chamada antes da exclusão do produto | Cucumber, `ConformidadeStrategyAviseMeTest`, teste do controlador e E2E |
| RN006 Conversão em até 24 h, taxa com 2 casas | `Notificacao.registrarConversao` (idempotente), `TaxaConversao` | Cucumber, `NotificacaoTest`, teste do controlador e E2E |
| RN007 Papéis | `AcessoAviseMe` (cliente autenticado; `ADMINISTRADOR` na gestão) | Cucumber, teste do controlador e Vitest |
| Clean Architecture | `dominio-adm` sem Spring, JPA, loja ou comunidade; contato, caixas de saída e vitrine entram por SPI | Compilação do módulo isolado |

## 5. Trava GoF e os pontos de contato com outras equipes

- **Strategy (Thiago):** `ICanalNotificacaoStrategy` com `PlataformaCanalNotificacaoStrategy`, `EmailCanalNotificacaoStrategy` e `PushCanalNotificacaoStrategy`. O serviço guarda as estratégias num `EnumMap` e recusa canal duplicado ou ausente. `ConformidadeStrategyAviseMeTest` verifica, pela fonte, que o contexto não usa `switch`, não compara canal e não cita canal específico.
- **Sem Observer:** a reposição chega pelo contrato explícito `IAvisoReposicaoGatilho`; nenhuma lista de assinantes foi criada, e o teste de conformidade confirma que o pacote `aviseme` não tem classe `*Observer`. A conversão usa a ponte de pagamento que a T2 já tinha (`PedidoAdmPedidoObserver`, aprovada na T2), que passou a chamar `ConversaoAvisoServico` diretamente.
- ⚠️ **Pontos de contato em código compartilhado ou de outra equipe** (pedem ciência do `Supervisor` das equipes de Ricardo e Lucas):

| Arquivo | Mudança | Equipe afetada |
| :--- | :--- | :--- |
| `AutenticacaoRecurso` / `AutenticacaoControlador` | Campos opcionais `aviseMe` (`inscrever`) e `aviseMeAdm` (`buscar`) no JSON de `/backend/autenticacao` | Todas |
| `SegurancaConfiguracao` | `GET /backend/aviseme/produto/*` liberado ao visitante (só informa se o botão aparece) | Todas |
| `VitrineLojaSincronizacaoInfra` (T1) | A quantidade publicada em `DisponibilidadeProduto` da loja desconta as reservas vigentes | Ricardo |
| `AviseMeControlador` | "Usar minha reserva" chama o `CarrinhoServico` público da loja | Ricardo |
| `ProductDetailPage.tsx` | 1 linha: `{esgotado && <AviseMeButton … />}` | Ricardo |
| `HeaderNavbar.tsx` | 1 linha: `<NotificationBell />` (some para visitante) | Todas |
| `LojaInfraConfiguracao` | Passa `ConversaoAvisoServico` à ponte da T2 | Ricardo |

Nenhuma classe de domínio, tabela ou `.feature` de outra equipe foi alterada.

## 6. Desvios em relação ao plano

| Desvio | Motivo |
| :--- | :--- |
| `LDS_` e `NTF_` guardam cópia do SKU e do nome do produto, sem FK para `PCT_` | Excluir um produto sem vendas apagaria (ou bloquearia por FK) o histórico de lotes, notificações e conversão. `AVR_` mantém a FK, porque a fila é apagada antes da exclusão. DBML atualizado. |
| O gatilho é chamado antes da exclusão do produto, não depois | Com a ordem inversa, a fila ainda apontaria para o produto ao excluí-lo (violação de FK). |
| Expiração da reserva também verificada em cada leitura do Avise-me | Cobre o intervalo entre duas execuções da tarefa agendada (risco previsto no plano §10). |
| O botão só é montado quando a vitrine mostra o produto esgotado | O estado "reservado" acontece justamente quando a vitrine publica 0 unidades; em produto com estoque o botão não tem papel. |
| Envios listados no detalhe do lote na ordem do banco | Apenas apresentação; os três canais aparecem com ícone e rótulo. |

## 7. Pendências e recomendações

1. Dar ciência às equipes de Ricardo e Lucas dos pontos de contato do §5.
2. **Lacuna de integração (fora da T4):** a sincronização da vitrine grava `DisponibilidadeProduto` direto pelo repositório da loja. Por isso a reposição feita pelo administrador não passa por `DisponibilidadeProdutoServico.atualizarQuantidadeTotal`, que dispara o alerta de reposição da Wishlist de Ricardo. Recomenda-se combinar com Ricardo se a vitrine deve chamar esse serviço; a mudança toca a T1 e a Wishlist e precisa da validação dele.
3. Risco aceito na decisão D2: depois de usar a reserva, a unidade fica livre na loja até o cliente criar o pedido (o checkout de Ricardo só reserva ao criar o pedido).
4. Falhas que já existiam e não são da T4: `PedidoRepositorioTest` e `LojaControladoresTest` (§3.2).
5. O `.cml` de `adm` continua provisório; as diferenças estão listadas no plano §3 e devem ser revistas quando o integrante enviar o modelo definitivo (AGENTS.md §8).
6. A base local do Docker ficou com os produtos de teste do E2E (`PRD-OP09-373-NM`, `PRD-OP09-382-NM`, `PRD-OP09-473-NM`, `PRD-OP09-482-NM`, `PRD-OP09-519-NM`) e o pedido PED-1012.
