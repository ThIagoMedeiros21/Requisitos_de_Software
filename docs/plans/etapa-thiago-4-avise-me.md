# Plano Técnico — Etapa T4: `F005 — Avise-me` (`adm`) — Thiago Medeiros

- **Etapa:** 1 (Planejar) — `architect` + `designer`
- **Data:** 04/12/2026
- **Especificação:** [tcghub/docs/adm/funcionalidades/F005.md](../../tcghub/docs/adm/funcionalidades/F005.md) (RN001–RN007)
- **Cenários:** [avise-me.feature](../../tcghub/dominio-adm/src/test/resources/features/avise-me.feature) (18 cenários, 20 execuções)
- **Banco:** [tcghub/docs/adm/projeto.dbml](../../tcghub/docs/adm/projeto.dbml) (bloco "THIAGO MEDEIROS — F005")
- **Telas de referência:** o PDF ([TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf), páginas 9 e 10) traz só a tabela de RNs, **sem protótipos**. As telas T-P21 a T-P25 são desenhadas neste plano no estilo Stitch das etapas anteriores.
- **Padrão GoF:** `Strategy` (travado no [AGENTS.md](../../AGENTS.md))

> Nenhum código Java ou React é escrito nesta etapa. A §9 lista as **decisões que dependem do integrante** antes da Etapa 3.

---

## 1. Escopo

**Dentro da T4:**
- Botão "Avise-me" só para produto Esgotado com o Avise-me habilitado; inscrição na fila e cancelamento da própria inscrição (RN001, RN002).
- Atendimento da fila na reposição, por ordem de inscrição e até a quantidade reposta, com notificação em três canais, reserva de 30 minutos, lote de disparo e remoção dos avisos atendidos (RN003).
- Expiração e uso da reserva (RN003).
- Contador de não lidas no menu, marcar como lida e dispensar (RN004).
- Ocultar o produto apaga os avisos sem acionar canal nenhum (RN005).
- Conversão em até 24 horas depois da notificação e taxa de conversão para o administrador (RN006).
- Telas do administrador: filas, lotes de disparo, conversão e prévia do atendimento ao repor (RN003, RN006, RN007).

**Fora da T4 (com justificativa):**

| Elemento | Motivo | Onde entra |
| :--- | :--- | :--- |
| Preferências de canal por cliente (desligar o e-mail, por exemplo) | A RN003 manda enviar pelos três canais | Evolução futura (o Strategy já permite) |
| Avise-me para cliente sem conta | Os cenários exigem o cliente autenticado, e os canais precisam do e-mail e do usuário | Não entra |
| Alertas de preço-alvo e de reposição da Wishlist | São de Ricardo (R4, Observer) | Wishlist de Ricardo |

## 2. Padrão Strategy na T4

```
dominio-adm / com.cesar.tgchub.tcghub.dominio.adm.aviseme
├── ICanalNotificacaoStrategy                    (interface da estratégia)
│     CanalNotificacao canal()                       ← PLATAFORMA, EMAIL ou PUSH
│     EnvioCanal enviar(Notificacao, ContatoCliente, Instant agora)
├── PlataformaCanalNotificacaoStrategy           (destino = usuário; a própria notificação é a entrega)
├── EmailCanalNotificacaoStrategy                (SPI ICaixaSaidaEmail: assunto, corpo com link e prazo da reserva)
├── PushCanalNotificacaoStrategy                 (SPI ICaixaSaidaPush: título e link para o navegador)
└── ReposicaoAvisoServico                        (contexto: Map<CanalNotificacao, estratégia>)
      atenderReposicao(produto, quantidade, origem)   ← RN003
        1. lê a fila ordenada com limite = quantidade
        2. para cada aviso: cria a Notificacao com reserva de 30 min
        3. para cada estratégia do mapa: estrategia.enviar(...) → EnvioCanal   (sem switch)
        4. grava o LoteDisparo e remove os avisos atendidos
      cancelarAvisos(produto)                         ← RN005: apaga a fila e encerra reservas;
                                                         NÃO chama nenhuma estratégia
```

- A estratégia decide **só a entrega**: destino, conteúdo do canal e registro do envio. A seleção da fila, a reserva e o lote não dependem do canal. Isso segue a justificativa do [AGENTS.md §5](../../AGENTS.md): "a mesma notificação por três canais com um contrato único, e a RN5 cancela avisos sem acionar o canal de e-mail".
- **Teste de conformidade GoF (Etapa 4):** uma estratégia por canal, duplicata e ausência recusadas, `ReposicaoAvisoServico` sem `switch` nem comparação com `CanalNotificacao`, `cancelarAvisos` sem nenhuma chamada às estratégias (verificado com dublês) e zero classes `*Observer` em `dominio-adm`.
- **Sem `Observer`:** o catálogo chama o Avise-me por **contrato explícito**, uma única dependência injetada (§5.1). Não há lista de assinantes nem registro dinâmico.

## 3. Modelo de domínio (DDD tático)

| Agregado (raiz) | Identificador | Objetos de valor | Comportamentos (modelo rico) | RNs |
| :--- | :--- | :--- | :--- | :--- |
| `AvisoReposicao` | `AvisoId` | `ProdutoAvisavel` (SKU, nome, estoque, visibilidade, Avise-me habilitado) | `inscrever(cliente, produto, agora)` rejeita produto não esgotado; `pertenceA(cliente)` | RN001, RN002, RN005 |
| `LoteDisparo` | `LoteDisparoId` | `OrigemReposicao` (`REPOSICAO`, `EDICAO_ESTOQUE`, `DEVOLUCAO`) | `registrar(produto, quantidade, atendidos, restantes, agora)`; sem alteração depois de gravado | RN003 |
| `Notificacao` | `NotificacaoId` | `ReservaAviso` (status, expira em), `SituacaoLeitura` (`NAO_LIDA`, `LIDA`, `DISPENSADA`), `EnvioCanal` (canal, destino, enviado em), `CanalNotificacao` | `marcarComoLida()`, `dispensar()`, `usarReserva(agora)` (só ativa e no prazo), `expirarReserva(agora)`, `encerrarReserva()`, `registrarConversao(pagoEm)` (só dentro de 24 h, uma vez), `pertenceA(cliente)` | RN003, RN004, RN006 |

**Objetos de valor de consulta:** `SituacaoAviseMe` (exibir botão, inscrito, posição na fila, reserva ativa), `PreviaReposicao` (atendidos, restantes, livres), `TaxaConversao` (enviadas, convertidas, percentual), `FilaProduto` (produto e inscritos em ordem).

**Serviços de domínio:**

| Serviço | Responsabilidade | Autorização |
| :--- | :--- | :--- |
| `AviseMeServico` | Situação do botão (RN001), inscrever (RN001, RN002) e cancelar a própria inscrição | Cliente autenticado |
| `ReposicaoAvisoServico` | Atender a fila (RN003), cancelar avisos do produto oculto (RN005), expirar reservas, prévia da reposição; contexto do Strategy; implementa o gatilho do catálogo (§5.1) | Sistema (chamado pelo catálogo) e `ADMINISTRADOR` na prévia |
| `NotificacaoServico` | Contador, lista, marcar como lida, dispensar (RN004), usar a reserva (RN003) | Dono da notificação |
| `ConversaoAvisoServico` | Marcar a conversão no pagamento (RN006) e calcular a taxa | Sistema; `ADMINISTRADOR` na taxa |

**SPIs em `dominio-adm`** (implementadas em `infraestrutura`):
- `IAvisoReposicaoRepositorio`: incluir, existe por cliente e produto, fila ordenada com limite, contar por produto, excluir por IDs, por produto e por cliente e produto.
- `ILoteDisparoRepositorio`: incluir, buscar, listar recentes. **Sem `alterar` nem `excluir`.**
- `INotificacaoRepositorio`: incluir em lote, alterar, contar não lidas, listar do cliente (sem dispensadas), reservas ativas por produto, reservas vencidas, conversíveis do cliente e produto, contagens por período.
- `IContatoClienteConsulta`: e-mail da conta do cliente (leitura de `UsuarioConta`).
- `ICaixaSaidaEmail` e `ICaixaSaidaPush`: entrega de cada canal (§5.4, decisão D3).
- **No pacote `produto` (T1):** `IAvisoReposicaoGatilho` com `aoReporEstoque(produto, quantidade, origem)` e `aoOcultarProduto(produto)`, implementada por `ReposicaoAvisoServico` (§5.1).

**Diferenças em relação ao `.cml` provisório** (aplicar quando chegar o `.cml` do integrante):
1. `ProdutoDisponibilidade` deixa de existir: o `Produto` do catálogo (T1) já está no `adm` e é lido por `IProdutoRepositorio`.
2. `AvisoReposicao` não guarda `enderecoEmail`: o e-mail é lido da conta no envio (`IContatoClienteConsulta`), para não ficar desatualizado.
3. `SincronizacaoServico` (empurrado por catálogo e pedidos) vira o gatilho `IAvisoReposicaoGatilho` no catálogo e uma chamada explícita da ponte de pagamento da T2 a `ConversaoAvisoServico`.
4. `Notificacao.emailEnviado` e `pushEnviado` viram a lista de `EnvioCanal`, um registro por canal (Strategy).
5. `LoteDisparo` ganha a quantidade reposta, os restantes na fila e a origem, que o cenário de RN003 pede; os contadores por canal saem dos envios.
6. `Notificacao` ganha a situação de leitura com `DISPENSADA` (RN004) e o status da reserva.

**Grafo acíclico:** todas as classes novas ficam em `dominio-adm`. O pacote `aviseme` depende de `produto`; `produto` só conhece a própria interface `IAvisoReposicaoGatilho`, então não há ciclo entre os pacotes.

## 4. Contrato REST (BFF `ui-backend`)

Valores percentuais são strings decimais (`"25.00"`). Regras violadas respondem 422 (`IllegalArgumentException`) ou 409 (`IllegalStateException`), e falta de autorização responde 403.

**Cliente autenticado** (`Backend.PREFIXO + "aviseme/…"`):

| Método e rota | Uso (tela) | RN |
| :--- | :--- | :--- |
| `GET aviseme/produto/{sku}` → `{exibirBotao, inscrito, posicao, reserva: {notificacao, expiraEm} \| null}` | Botão na página do produto (T-P21) | RN001–RN003 |
| `POST aviseme/produto/{sku}/inscricao` → `{inscritoEm, posicao}` | Inscrever (T-P21); 422 "o produto não está esgotado"; 409 "o cliente já possui aviso para este produto" | RN001, RN002 |
| `DELETE aviseme/produto/{sku}/inscricao` | Cancelar a própria inscrição (T-P21) | RN002 |
| `GET aviseme/notificacoes/resumo` → `{naoLidas, novasParaPush[]}` | Contador do menu, consultado periodicamente (T-P22) | RN004 |
| `GET aviseme/notificacoes` | Lista (T-P22, T-P23) | RN004 |
| `POST aviseme/notificacoes/{id}/lida` · `POST aviseme/notificacoes/{id}/dispensar` | Marcar como lida, dispensar | RN004 |
| `POST aviseme/notificacoes/{id}/usar-reserva` → `{sku}` | Usar a reserva: devolve a unidade à loja e põe o produto no carrinho (decisão D2) | RN003 |

**Administrador** (`Backend.PREFIXO + "adm/aviseme/…"`):

| Método e rota | Uso (tela) | RN |
| :--- | :--- | :--- |
| `GET adm/aviseme/painel?inicio&fim` → `{aguardando, produtosComFila, enviadas, convertidas, taxaConversao}` | Indicadores (T-P24) | RN006 |
| `GET adm/aviseme/filas` · `GET adm/aviseme/filas/{sku}` | Produtos com fila e a fila em ordem (T-P24) | RN003 |
| `GET adm/aviseme/lotes?sku` · `GET adm/aviseme/lotes/{id}` | Lotes de disparo e as notificações com os envios por canal (T-P24) | RN003, RN005 |
| `GET adm/aviseme/previa/{sku}?quantidade` → `{atendidos[], restantes, livres}` | Prévia no drawer de estoque do catálogo (T-P25) | RN003 |

`GET /backend/autenticacao` ganha as flags `aviseMe.{inscrever}` (cliente) e `aviseMeAdm.{buscar}` (administrador), como a T3 fez com `dashboardAdm`.

## 5. Integração

### 5.1 Catálogo → Avise-me (contrato explícito)

```
ProdutoServico.repor / editarEstoque ─┐   alteração traz EstoqueReposto
MovimentacaoEstoqueServico.devolver ──┼─▶ IAvisoReposicaoGatilho.aoReporEstoque(produto, quantidade, origem)
                                      │        └─▶ ReposicaoAvisoServico.atenderReposicao (RN003)
ProdutoServico.ocultar / excluirOuOcultar ─▶ IAvisoReposicaoGatilho.aoOcultarProduto(produto)
                                               └─▶ ReposicaoAvisoServico.cancelarAvisos (RN005)
```

- **Quantidade reposta:** em `repor`, a quantidade adicionada; em `editarEstoque` e na devolução, o estoque que tirou o produto de Esgotado, que é o valor que o evento `EstoqueReposto` já carrega.
- A chamada acontece depois de gravar o produto e registrar o evento do catálogo. A vitrine é sincronizada depois do atendimento, já descontando as reservas novas.
- Os serviços da T1 ganham essa dependência no construtor; os testes da T1 recebem um gatilho vazio.

### 5.2 Reserva e vitrine da loja

- A vitrine (T1, `VitrineLojaSincronizacaoInfra`) passa a publicar `estoque do catálogo − reservas ativas do Avise-me`. As reservas de checkout de Ricardo continuam sendo respeitadas como hoje.
- **Expiração:** uma tarefa agendada a cada minuto expira as reservas vencidas e sincroniza a vitrine dos produtos afetados. Toda leitura do Avise-me também expira as vencidas antes de responder.
- **Uso da reserva (decisão D2):** encerra a reserva como `USADA`, sincroniza a vitrine e chama `CarrinhoServico.adicionarProduto` (Ricardo) pelo BFF, sem alterar o código dele.

### 5.3 Pagamento → conversão (RN006)

A ponte da T2 (`PedidoAdmPedidoObserver.aoAprovarPagamento`, arquivo de Thiago) passa a chamar `ConversaoAvisoServico.registrarPagamento(comprador, SKUs, pagoEm)` logo depois de `PedidoAdmServico.aprovarPagamento`. O serviço marca as notificações do cliente para aqueles produtos criadas entre `pagoEm − 24 h` e `pagoEm`. A operação é idempotente: uma notificação convertida não muda de novo.

### 5.4 Canais (decisão D3)

- **Plataforma:** a própria notificação em `NTF_`, mostrada no menu e na lista.
- **E-mail:** `ICaixaSaidaEmail` grava o envio em `ECN_` com o e-mail da conta e registra a mensagem no log da aplicação. O administrador vê os envios no detalhe do lote.
- **Push:** `ICaixaSaidaPush` grava o envio em `ECN_`. O frontend, ao consultar o resumo, mostra um alerta do navegador (API `Notification`) para as notificações novas, se o cliente permitiu.

## 6. Frontend

| Id | Tela | Rota / componente | Dados |
| :--- | :--- | :--- | :--- |
| **T-P21** | Botão Avise-me | `features/aviseme/components/AviseMeButton.tsx`, inserido na área "Esgotado" da `ProductDetailPage` de Ricardo (decisão D4) | `aviseme/produto/{sku}` |
| **T-P22** | Sino de notificações | `features/aviseme/components/NotificationBell.tsx`, inserido no `HeaderNavbar` compartilhado (decisão D4) | `aviseme/notificacoes/resumo`, `aviseme/notificacoes` |
| **T-P23** | Minhas notificações | `/notificacoes` · `features/aviseme/pages/NotificationsPage.tsx` | `aviseme/notificacoes` |
| **T-P24** | Avise-me (administrador) | `/adm/avise-me` · `features/adm/aviseme/pages/AdminAviseMePage.tsx` | `adm/aviseme/*` |
| **T-P25** | Prévia da reposição | Bloco no `EditProductDrawer` do catálogo (T1) | `adm/aviseme/previa/{sku}` |

- Estado de UI em `stores/aviseMeUiStore.ts` (Zustand): aba e filtros da tela do administrador, lote aberto e IDs já alertados por push. Dados via TanStack Query; o resumo é consultado a cada 30 segundos com a aba visível.
- **Layout:** o `AdminNavbar` ganha o link "Avise-me".

## 7. Inventário da Etapa 3 por módulo

| Módulo | Artefatos |
| :--- | :--- |
| `dominio-adm` | Pacote `aviseme` (+ `spi`) com `@NullMarked`: 3 agregados, 3 estratégias, 4 serviços; `IAvisoReposicaoGatilho` em `produto.spi`, chamado por `ProdutoServico` e `MovimentacaoEstoqueServico`; `AviseMeStepDefinitions` real, com SPIs em memória; `ConformidadeStrategyAviseMeTest`; tag `@esqueleto` removida |
| `infraestrutura` | `AvisoReposicaoJpa`, `LoteDisparoJpa`, `NotificacaoJpa`, `EnvioCanalJpa` e repositórios; `ContatoClienteConsultaInfra`; caixas de saída de e-mail e push; vitrine descontando as reservas; chamada de conversão na ponte da T2; `@DataJpaTest` |
| `ui-backend` | `AviseMeControlador` (cliente), `AviseMeAdmControlador`, `AviseMeConfiguracao` (estratégias, serviços, gatilho, tarefa de expiração), flags em `AutenticacaoRecurso`, `@SpringBootTest` |
| `frontend` | `features/aviseme/**`, `features/adm/aviseme/**`, `stores/aviseMeUiStore.ts`, rotas `/notificacoes` e `/adm/avise-me`, link no `AdminNavbar`, inserções em `ProductDetailPage`, `HeaderNavbar` e `EditProductDrawer`, testes Vitest |

## 8. Testes e critérios de aceite (Etapa 4)

1. `avise-me.feature`: **20/20 execuções aprovadas** e tag `@esqueleto` removida. Com isso, nenhuma funcionalidade de Thiago fica com `@esqueleto`.
2. Regressão: catálogo (T1, agora com o gatilho), pedidos (T2), dashboard (T3), aberturas, `comunidade` e `loja` sem falhas novas; as falhas já conhecidas são documentadas, não corrigidas.
3. `@DataJpaTest`: aviso único por cliente e produto, fila em ordem, reservas ativas por produto, envio único por canal.
4. `@SpringBootTest`: 403 e 422/409 nas regras; repor um produto esgotado com fila e conferir notificações, envios, lote, reserva e vitrine; ocultar sem envio; conversão depois de uma compra paga real.
5. `pnpm test` e `pnpm build` verdes; testes do botão, do sino, da lista de notificações e da tela do administrador; os testes existentes da `ProductDetailPage` e do `HeaderNavbar` continuam passando.
6. Teste de conformidade GoF (§2).
7. Ponta a ponta no Docker:
   1. Esgotar um produto com o Avise-me habilitado (T1).
   2. Inscrever `ricardo` e um segundo cliente.
   3. Repor 1 unidade e conferir: só o primeiro é atendido, sino com 1 não lida, reserva com prazo, vitrine sem a unidade, segundo cliente ainda na fila.
   4. Usar a reserva, comprar e pagar; conferir a conversão no painel do administrador.
   5. Ocultar outro produto com fila e conferir que nenhum envio foi gravado.

## 9. Decisões para o integrante (gate antes da Etapa 3)

| # | Decisão | Recomendação |
| :---: | :--- | :--- |
| **D1** | Como a reposição chega ao Avise-me: **(A)** contrato explícito: o catálogo chama `IAvisoReposicaoGatilho` ao repor, editar ou devolver estoque e ao ocultar; **(B)** puxado: ler os eventos `EstoqueReposto` de `EVC_EVENTO_CATALOGO` por marca d'água, como na T3 | **A**: o cliente é avisado na hora da reposição, a ocultação (que não gera evento) também é coberta, e é o "contrato explícito" que o AGENTS.md pede fora do Observer. Com B, o aviso só sai na próxima leitura e a RN005 precisaria de um evento novo. |
| **D2** | Como o cliente usa a reserva de 30 minutos: **(A)** a reserva fica no `adm` e a vitrine publica o estoque sem as unidades reservadas; "Usar reserva" devolve a unidade à loja e põe o produto no carrinho do cliente, sem mexer no código de Ricardo; **(B)** alterar o checkout de Ricardo para consumir a reserva do aviso ao criar o pedido; **(C)** reserva só informativa, sem segurar a unidade | **A**: cumpre "unidade reservada" e "3 unidades livres" sem alterar a `loja`. Risco: depois de usar a reserva, a unidade fica livre até o cliente fechar o pedido (o checkout de Ricardo reserva por 30 minutos só ao criar o pedido). B elimina esse intervalo, mas exige validação do Ricardo; C não cumpre a RN003. |
| **D3** | Canais e-mail e push: **(A)** envio registrado em `ECN_` como caixa de saída (e-mail no log e no detalhe do lote; push como alerta do navegador quando o site está aberto); **(B)** e-mail real por SMTP (contêiner Mailpit no `compose.yaml` e `spring-boot-starter-mail`) e push real com service worker e chaves VAPID | **A**: dá para demonstrar e testar os três canais sem servidor de e-mail nem infraestrutura de push. B muda a stack e o `compose.yaml` compartilhado, o que exige aprovação do `Supervisor`. O Strategy deixa trocar o canal depois sem mexer no serviço. |
| **D4** | Telas de outras equipes: **(A)** inserir componentes autocontidos do Avise-me na `ProductDetailPage` de Ricardo (botão) e no `HeaderNavbar` compartilhado (sino), registrando o impacto; **(B)** só telas próprias (`/notificacoes` e `/adm/avise-me`) | **A**: a RN001 pede o botão no produto e a RN004 pede o contador no menu. Cada inserção é uma linha que renderiza um componente da T4; a lógica fica toda em `features/aviseme`. Com B, as duas RNs não são atendidas como escritas. |

## 10. Riscos

| Risco | Mitigação |
| :--- | :--- |
| Dois administradores repõem o mesmo produto ao mesmo tempo e atendem o mesmo aviso duas vezes | Atendimento em uma transação; os avisos são excluídos por ID e a notificação só é criada se a exclusão do aviso afetou a linha |
| Reserva vencida segurando estoque se a tarefa agendada parar | Toda leitura do Avise-me e toda sincronização da vitrine ignoram reservas com prazo vencido |
| Mudança nos construtores de `ProdutoServico` e `MovimentacaoEstoqueServico` (T1) | São classes de Thiago; os testes da T1 recebem um gatilho vazio, e a regressão da T1 entra no critério de aceite |
| Inserções nas telas de Ricardo e no menu compartilhado | Componentes autocontidos que somem quando o usuário não está autenticado ou o produto não é elegível; testes de Ricardo e do menu na regressão; impacto registrado no relatório |
| Flags novas em `AutenticacaoRecurso` (arquivo comum) | Campos opcionais, sem mudar os existentes, como na T3; impacto registrado |
| Conversão perdida se a ponte de pagamento falhar | A ponte da T2 já é idempotente; a conversão também é idempotente e pode ser repetida |
| `.cml` definitivo do integrante divergir | A §3 lista as 6 diferenças |

## 11. Commits previstos (Conventional Commits, em inglês)

1. `docs: add T4 back-in-stock alert planning artifacts`
2. `feat(dominio-adm): add back-in-stock alert, dispatch batch and notification aggregates with notification channel strategy`
3. `feat(infraestrutura): add back-in-stock alert JPA persistence, channel outboxes and storefront reservation sync`
4. `feat(ui-backend): add back-in-stock alert REST controllers, reservation expiry job and auth flags`
5. `feat(frontend): add back-in-stock alert button, notification bell and admin page`
6. `docs(reports): add T4 final audit report and AI interaction log`
