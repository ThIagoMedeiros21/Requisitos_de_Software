# Linguagem Onipresente — TCGHub

> [!NOTE]
> Artefato de **DDD Preliminar (Etapa 1 — Planejar)** cobrindo as **4 funcionalidades de Lucas Menezes** (`Onda 2`: `adm/F001`, `comunidade/F001`–`F004`) e as **4 entregas de Ricardo Freitas** (`R1 — Minha coleção` em `comunidade/F005`, `R2 — Comprar produto` em `loja/F001`, `R3 — Recomendação de cartas` em `loja/F002` e **`R4 — Wishlist`** em `loja/F003`), em conformidade com [tcghub/AGENTS.md](../../tcghub/AGENTS.md), [docs/team-lucas.md](../team-lucas.md) e [docs/team-ricardo.md](../team-ricardo.md).

---

## 1. Propósito e Governança Terminológica

Este glossário estabelece a **Linguagem Onipresente** oficial (em **português do Brasil**) compartilhada entre negócio, protótipos de alta fidelidade, especificações de funcionalidade (`tcghub/docs/<subdominio>/funcionalidades/`), cenários BDD (`.feature`), modelos Context Mapper (`.cml`), modelo relacional (`.dbml`) e código Java/React D5.

- **Escopo Atual**:
  - **Lucas Menezes (Onda 2 — concluída)**: `Perfil e amigos` (`comunidade/F001`), `Decks favoritos` (`comunidade/F002`), `Avaliação de cartas` (`comunidade/F003`) e `Abertura preferida do anime One Piece` (`adm/F001` + `comunidade/F004`).
  - **Ricardo Freitas (Etapa R1)**: `Minha coleção` (`comunidade/F005`), com persistência relacional (`CPE_`, `ICP_`, `COT_`) e integração real de `IColecaoCartaConsulta`.
  - **Ricardo Freitas (Etapa R2)**: `Comprar produto` (`loja / F001`), cobrindo catálogo/variantes, carrinho, endereços de entrega, frete `PAC`/`SEDEX`, reserva atômica de 30 minutos, pagamento (`PIX`/`CARTAO`), retentativas, expiração, conciliação e rastreamento (`RN001`–`RN010`), além da ponte de `CompraVerificada` em `infraestrutura.loja`.
  - **Ricardo Freitas (Etapa R3)**: `Recomendação de cartas` (`loja / F002`), cobrindo CRUD de `PreferenciasUsuario` (`RF001`), perfil de consumo histórico e atualização reativa idempotente por pagamento aprovado e reembolso confirmado (`RecomendacaoPerfilObserver` — `RF002`), motor de compatibilidade `40% H / 60% P` com pesos `30/25/15/15/15` (`RF003`), penalização fixa `-0,10` para cartas já compradas (`RF004`), disponibilidade ativa em estoque com revalidação ao adicionar ao carrinho (`RF005`), fallback manual de `CartaPopular` (`RF006`) e interface BFF/React Stitch (`R-P10` — `RF007`, `RN001`–`RN007`).
  - **Ricardo Freitas (Etapa R4)**: `Wishlist` (`loja / F003`), cobrindo CRUD e unicidade `(carta, condicao)` de `ItemWishlist` (`RN001`–`RN002`), aviso informativo não bloqueante de posse na coleção (`R1 RN007`), compartilhamento opcional com token público imprevisível, rotação e revogação (`RN003`), exibição de itens indisponíveis bloqueados para presente (`RN004`), alertas de preço-alvo e reposição com histerese de transição `falso -> verdadeiro` via `WishlistAlertaObserver` (`RN005`, `RN006`, `RN011`), compra de presente (`TipoPedido.PRESENTE`) com validação de endereço do destinatário, privacidade de endereço completo, limite de presentes e ciclo de vida de `ReservaPresente` (`RN007`–`RN010`) nas telas Stitch **`R-P11`–`R-P14`**.
- **Trava Rígida de Padrão GoF**:
  - **Lucas Menezes (`Proxy`)**: Todo controle de acesso, visibilidade, privacidade, elegibilidade ou integração de consulta das funcionalidades de Lucas é mediado pelo padrão **Proxy** (exclusivo de Lucas; **zero `Observer`** nos pacotes de Lucas).
  - **Ricardo Freitas (`Observer`)**: A reatividade de domínio de Ricardo utiliza **exclusivamente** o padrão **Observer** via `ColecaoPessoalObserver` (em `comunidade.colecaopessoal`) e via `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver`, `RecomendacaoPerfilObserver` e `WishlistAlertaObserver` (em `dominio-loja` / `infraestrutura.loja`) (**proibido `Proxy`** nas classes de Ricardo).
  - **Camada Compartilhada (`Template Method`)**: Os fluxos estruturais base do framework D5 utilizam **Template Method** exclusivamente nas superclasses transversais.

---

## 2. Mapa de Subdomínios e Agregados

| Responsável | Funcionalidade (Negócio) | Subdomínio | ID na Especificação | Agregado(s) / Projeção | Padrão GoF Associado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Lucas Menezes | Gestão administrativa de aberturas de One Piece | `adm` | `F001` | `Abertura` (`AberturaIdentificador`) | *(autorização `ADMINISTRADOR` D5)* |
| Lucas Menezes | Perfil comunitário e rede de amigos | `comunidade` | `F001` | `PerfilComunitario` (`PerfilComunitarioIdentificador`), `Amizade` (`AmizadeIdentificador`) | `Proxy`: `PerfilComunitarioVisibilidadeProxy` |
| Lucas Menezes | Decks favoritos | `comunidade` | `F002` | `DeckFavorito` (`DeckFavoritoIdentificador`) | `Proxy`: `CatalogoDeckProxy` |
| Lucas Menezes | Avaliação de cartas | `comunidade` | `F003` | `AvaliacaoProduto` (`AvaliacaoProdutoIdentificador`) + projeção `CompraVerificada` | `Proxy`: `AvaliacaoElegibilidadeProxy` |
| Lucas Menezes | Abertura preferida do anime One Piece | `comunidade` | `F004` | `AberturaPreferida` (`AberturaPreferidaIdentificador`) | `Proxy`: `AberturaPreferidaPrivacidadeProxy` |
| Ricardo Freitas | Minha coleção (`R1`) | `comunidade` | `F005` | `ColecaoPessoal` (`ColecaoPessoalIdentificador`), `CotacaoReferencia` (`CotacaoReferenciaIdentificador`) | `Observer`: `ColecaoPessoalObserver` |
| Ricardo Freitas | Comprar produto (`R2`) | `loja` | `F001` *(loja)* | `ProdutoLoja` (`ProdutoIdentificador`), `EnderecoCliente` (`EnderecoClienteIdentificador`), `RegraTarifaFrete` (`RegraTarifaFreteIdentificador`), `Carrinho` (`CarrinhoIdentificador`), `Pedido` (`PedidoIdentificador`), `DisponibilidadeProduto` (`DisponibilidadeProdutoIdentificador`) | `Observer`: `PedidoEventoObserver`, `DisponibilidadeEstoqueObserver` |
| Ricardo Freitas | Recomendação de cartas (`R3`) | `loja` | `F002` *(loja)* | `PreferenciasUsuario` (`PreferenciasUsuarioIdentificador`), `PerfilConsumoCarta`, `EventoPerfilRecomendacao`, `CartaPopular`, `Recomendacao`, `ResultadoRecomendacao` | `Observer`: `RecomendacaoPerfilObserver` (conectado a `PedidoEventoObserver`) |
| Ricardo Freitas | Wishlist (`R4`) | `loja` | `F003` *(loja)* | `Wishlist` (`WishlistIdentificador`), `ItemWishlist` (`ItemWishlistIdentificador`), `ReservaPresente`, `NotificacaoWishlist` | `Observer`: `WishlistAlertaObserver` (conectado a `PedidoEventoObserver` e eventos de preço/estoque) |

---

## 3. Termos Compartilhados e Transversais (`compartilhado`, `loja`, D5)

| Termo | Categoria | Definição no Domínio TCGHub | Sinônimos Proibidos / Observações |
| :--- | :--- | :--- | :--- |
| **Usuário** | Papel (`Autorizacao.USUARIO`) | Pessoa autenticada na plataforma com permissão para manter perfil comunitário, rede de amigos, decks favoritos, avaliações de cartas compradas e abertura preferida. | Evitar *cliente* quando se referir à interação comunitária. |
| **Administrador** | Papel (`Autorizacao.ADMINISTRADOR`) | Operador autorizado do portal *TCGHub Admin* responsável pelo cadastro, edição, inativação, reativação e exclusão segura do catálogo oficial de aberturas do anime One Piece. | — |
| **Catálogo** | Contexto Delimitado (`loja`) / SPI | Contexto *upstream* que detém os produtos, cartas, preços de referência e composição oficial dos decks. O subdomínio `comunidade` consulta o Catálogo exclusivamente por interface/SPI (via `CatalogoDeckProxy`), nunca acessando seu banco diretamente. | Proibido acoplamento direto ao banco de `loja`. |
| **Carta** | Conceito de Referência (`loja`) | Item colecionável de One Piece TCG identificado por código oficial (ex.: `OP01-001`, `OP05-119`), nome, tipo (Líder, Personagem, Evento, Estágio), cor, raridade, condição e preço de mercado. | — |
| **Deck** | Conceito de Referência (`loja`) | Lista oficial de jogo no formato padrão Bandai (1 Líder + 50 Cartas = 51 cartas), com identificador único, nome, líder, status (`ATIVO`/`INATIVO`) e composição detalhada de cartas e preços no Catálogo. | — |
| **Produto** | Conceito de Referência (`loja`) | Item comercializável no Catálogo (como uma carta avulsa) vinculado a pedidos de compra e elegível a avaliações da comunidade. | — |
| **Pedido Pago** | Evento / Estado de Referência (`loja`) | Compra confirmada com pagamento aprovado e **não reembolsada**, contendo determinado produto para um usuário. É o pré-requisito para emissão do registro na projeção local `CompraVerificada`. | Pedido pendente ou cancelado não habilita avaliação. |
| **Reembolso** | Evento de Referência (`loja`) | Estorno de um pedido pago. Caso o usuário não possua outro pedido pago e não reembolsado para o mesmo produto, invalida sua avaliação na média da comunidade. | — |
| **Coleção Pessoal** | Agregado (`comunidade / F005`) | Acervo particular de cartas do usuário (*Binder*), inclusive adquiridas fora da plataforma, com controle de idioma, condição, quantidade, observações, progresso por coleção, valuation estimado e resumo público opcional. Também alimenta `IColecaoCartaConsulta` para os 4 destaques do perfil (`F001`) e fornece consulta de posse à Wishlist (`RN007`). | Sob responsabilidade de Ricardo Freitas (`R1 — Minha coleção`), integrado via `IColecaoCartaConsulta` real. |
| **Wishlist Pública** | Área Pública de Apoio (`loja`/`comunidade`) | Bloco no perfil comunitário (`ProfileWishlistPreview`) alinhado à `Wishlist` compartilhável (`loja / F003`, `RN003`): exibe status/link com token público apenas ao proprietário autenticado no próprio perfil, e orienta visitantes que a consulta somente leitura e a compra de presentes ocorrem estritamente pelo link `/loja/wishlist/publica/:token` compartilhado diretamente pelo colecionador, sem expor endereço completo do destinatário. | — |
| **Proxy** | Padrão GoF (Exclusivo Lucas) | Intermediário estrutural que controla acesso, visibilidade, privacidade, elegibilidade de compra e integração segura com SPIs externas sem alterar o contrato do objeto real. | Uso exclusivo de Lucas Menezes; `Observer` é bloqueado para Lucas. |
| **Observer** | Padrão GoF (Exclusivo Ricardo) | Mecanismo reativo de assinatura/notificação utilizado nas funcionalidades de Ricardo Freitas: em `R1`, `ColecaoPessoalObserver` reage a atualizações de `CotacaoReferencia` e alterações no acervo; em `R2`, `PedidoEventoObserver` publica eventos do ciclo de vida de `Pedido` para `DisponibilidadeEstoqueObserver` e para a ponte de `CompraVerificada` em `infraestrutura.loja`; em `R3`, `RecomendacaoPerfilObserver` escuta `notificarPagamentoAprovado` e `notificarPedidoReembolsado` de `PedidoEventoObserver` para atualizar e reverter o perfil de consumo sem duplicação; em `R4`, `WishlistAlertaObserver` reage a alterações de preço/disponibilidade de `ProdutoLoja`/`DisponibilidadeProduto` (disparando `NotificacaoWishlist` com histerese) e aos eventos de `PedidoEventoObserver` para efetivar (`ADQUIRIDA`) ou liberar (`LIBERADA`) `ReservaPresente`. | Uso exclusivo de Ricardo Freitas; proibido nos pacotes de Lucas e Thiago. |
| **Template Method** | Padrão GoF (Transversal D5) | Esqueleto invariante das operações de domínio, aplicação e infraestrutura no framework D5 (`AgregadoServicoAbstrato`, `AgregadoRepositorioAbstrato`), delegando variações a ganchos das subclasses. | Exclusivo da camada compartilhada/transversal. |

---

## 4. Subdomínio `adm` — `F001`: Gestão Administrativa de Aberturas de One Piece

### 4.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Abertura** | Entidade Raiz de Agregado (`Abertura`) | Tema musical oficial do anime *One Piece* mantido pelo Administrador na base canônica da plataforma para exibição e escolha pelos usuários da comunidade. |
| **Identificador da Abertura** | Objeto de Valor (`AberturaIdentificador`) | Chave identificadora única do agregado `Abertura` no subdomínio `adm`. |
| **Número da Abertura** | Objeto de Valor (`NumeroAbertura`) | Número inteiro positivo (> 0) e **único** na base administrativa (ex.: `1`, `2`, `20`). Dois registros nunca podem compartilhar o mesmo número, nem na criação nem na edição. |
| **Nome da Abertura** | Objeto de Valor (`NomeAbertura`) | Título oficial da música tema (ex.: `"We Are!"`, `"Believe"`, `"Hope"`). Campo obrigatório. |
| **Artista / Intérprete** | Objeto de Valor (`Artista`) | Cantor ou banda responsável pela abertura (ex.: `"Hiroshi Kitadani"`, `"Folder5"`). Campo obrigatório. |
| **Episódios de Exibição** | Objeto de Valor (`EpisodiosExibicao`) | Faixa de episódios em que a abertura foi exibida no anime (ex.: `"1 a 47"`, composta por episódio inicial e episódio final ou indicação de exibição atual). |
| **Imagem de Capa** | Objeto de Valor (`UrlImagemCapa`) | URL/referência visual da capa da abertura em aspecto 16:9, com suporte a teste de pré-visualização no cadastro administrativo. |
| **Vídeo Público** | Objeto de Valor (`UrlVideoPublico`) | Referência de vídeo público (ex.: YouTube / URL de mídia) utilizada para reprodução oficial no modo foco dos detalhes da abertura. |
| **Status da Abertura** | Enumeração (`StatusAbertura`) | Estado administrativo da abertura: `ATIVA` (disponível para novas escolhas na comunidade) ou `INATIVA` (oculta para novas escolhas, porém preservada para quem já a escolheu). |

### 4.2 Ações, Estados e Invariantes (`adm`)

- **Cadastrar Abertura**: Cria nova `Abertura` com status inicial `ATIVA` ou `INATIVA`, exigindo papel `ADMINISTRADOR`, campos obrigatórios válidos e unicidade do `Número da Abertura`.
- **Consultar / Pesquisar / Filtrar Aberturas**: Lista aberturas por número ou nome e filtra por status (`Todas`, `Ativas`, `Inativas`), exibindo contagem de preferências da comunidade.
- **Editar Abertura**: Atualiza dados da abertura (`nome`, `artista`, `episódios`, `imagem`, `vídeo`, `status` ou `número`), mantendo bloqueio de número duplicado e exigência de autorização `ADMINISTRADOR`.
- **Inativar Abertura**: Altera o status para `INATIVA`. Não remove escolhas já efetuadas por usuários, apenas impede novas escolhas.
- **Reativar Abertura**: Restaura uma abertura `INATIVA` para `ATIVA`, tornando-a novamente elegível para novas escolhas.
- **Excluir Abertura**: Exclusão física permitida **somente** se a abertura nunca tiver sido escolhida como preferida por nenhum usuário. Se já houver vínculo em `AberturaPreferida`, a exclusão é rejeitada e o administrador deve usar **Inativar Abertura**.

---

## 5. Subdomínio `comunidade` — `F001`: Perfil Comunitário e Rede de Amigos

### 5.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Perfil Comunitário** | Entidade Raiz de Agregado (`PerfilComunitario`) | Representação social pública e editável de um usuário autenticado no TCGHub, contendo identidade pública, preferências de exibição e até 4 destaques de cartas favoritas. |
| **Identificador do Perfil Comunitário** | Objeto de Valor (`PerfilComunitarioIdentificador`) | Identificador único do perfil vinculado ao usuário proprietário. |
| **Apelido Comunitário** | Objeto de Valor (`Apelido`) | Identificador público único do colecionador (ex.: `TrafalgarAce_99`, `LuffyBR`, `ZoroTC`). Obrigatório e **único sem distinção de maiúsculas/minúsculas** (*case-insensitive* — ex.: `"ZoroTC"` impede `"zorotc"`). |
| **Cidade / Localização** | Objeto de Valor (`Cidade`) | Cidade e/ou estado informados pelo usuário para identificação regional e trocas presenciais (ex.: `"São Paulo, SP"`, `"Recife"`). |
| **Bio / Descrição de Perfil** | Objeto de Valor (`DescricaoPerfil`) | Texto de apresentação do colecionador (limite visual de 200 caracteres nos protótipos). |
| **Foto de Perfil** | Objeto de Valor (`FotoPerfil`) | Imagem/avatar do usuário (PNG, JPG ou GIF recomendados até 5 MB nos protótipos), com opção de alteração ou remoção. |
| **Preferências Públicas** | Objeto de Valor (`PreferenciasPublicas`) | Conjunto de preferências de privacidade e interação social (ex.: exibição da wishlist pública com token seguro, exibição de decks favoritos no perfil, observações públicas como trocas presenciais). |
| **Cartas Favoritas / Destaques do Perfil** | Coleção Limitada (`DestaquesPerfil`) | Vitrine de **no máximo 4 slots** de cartas provenientes da `Coleção Pessoal` do usuário, sem repetição da mesma carta. Cada destaque exibe código, raridade, cor, condição, valor de mercado e atalho `Ver no Catálogo`. |
| **Slot Disponível** | Estado de Vitrine | Posição vazia dentre os 4 espaços de `Cartas Favoritas`, liberada ao remover um destaque e preenchível via seleção de carta da coleção. |
| **Proprietário do Perfil** | Papel Contextual | Usuário dono do `PerfilComunitario`; único autorizado a editar dados cadastrais, gerir destaques, alterar preferências de visibilidade e administrar suas amizades. |
| **Visitante** | Papel Contextual | Outro usuário autenticado que consulta o perfil público de um colecionador através do `PerfilComunitarioVisibilidadeProxy`. |
| **Amizade** | Entidade Raiz de Agregado (`Amizade`) | Relação social bilateral entre dois usuários distintos estabelecida após solicitação enviada por um solicitante e aceita pelo destinatário. |
| **Identificador da Amizade** | Objeto de Valor (`AmizadeIdentificador`) | Identificador único do registro de solicitação/vínculo de amizade entre o par de usuários. |
| **Solicitação de Amizade** | Estado Inicial de `Amizade` | Pedido direcionado de um usuário (`Solicitante`) para outro usuário (`Destinatario`) distinto, iniciando com status `PENDENTE`. Não permite autoamizade nem duplicidade entre o mesmo par. |
| **Status da Amizade** | Enumeração (`StatusAmizade`) | Ciclo de vida da relação: `PENDENTE` (aguardando resposta do destinatário), `ATIVA` (amizade bilateral consolidada), `RECUSADA` (encerrada pelo destinatário sem criar amizade), `CANCELADA` (retirada pelo solicitante enquanto pendente). |
| **Remoção Bilateral** | Regra / Ação de Domínio | Ao remover um amigo, o vínculo é apagado dos dois lados simultaneamente: ambos deixam de constar na lista de amigos um do outro. |
| **Proxy de Visibilidade do Perfil** | Proxy GoF (`PerfilComunitarioVisibilidadeProxy`) | Intercepta consultas e mutações no `PerfilComunitario`, restringindo alterações ao proprietário autenticado e filtrando seções ocultas (como decks favoritos e abertura preferida ocultos) para visitantes. |

---

## 6. Subdomínio `comunidade` — `F002`: Decks Favoritos

### 6.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Deck Favorito** | Entidade Raiz de Agregado (`DeckFavorito`) | Vínculo entre o perfil comunitário do usuário e um `Deck` oficial do Catálogo, permitindo exibição no perfil e inspeção interativa da composição (`DFA_DECK_FAVORITO`). |
| **Identificador do Deck Favorito** | Objeto de Valor (`DeckFavoritoIdentificador`) | Chave identificadora do registro de deck favorito no perfil do usuário. |
| **Identificador do Deck** | Objeto de Valor (`DeckIdentificador`) | Identificador canônico do deck no Catálogo / `optcgapi.com` (ex.: `ST-01`, `ST-10`, `D1`), usado como referência desacoplada sem foreign key para o banco de `loja`. |
| **Limite de 4 Decks Favoritos** | Invariante de Negócio (`RN001`) | Cada perfil pode ter **no máximo 4 decks favoritos**. A tentativa de incluir o 5º deck é rejeitada até que outro seja removido. |
| **Visibilidade dos Decks Favoritos** | Flag de Privacidade (`PCM_DECKS_FAVORITOS_VISIVEIS`) | Controle booleano no perfil (`PUBLICO` \| `OCULTO`) que permite ocultar a lista de decks favoritos para visitantes no perfil público sem apagar os decks salvos pelo proprietário (`RN004`). |
| **Composição do Deck** | Objeto de Valor / Projeção (`ComposicaoDeck`) | Estrutura expandida de um deck retornada sob demanda via SPI do Catálogo (`optcgapi.com` `/api/decks/{st_id}/`): líder (código, nome, cor, vida/poder), 50 cartas oficiais agrupáveis por tipo (`Personagens`, `Eventos`, `Estágios`) ou por custo, conformidade Bandai (máx. 4 cópias por carta) e custo estimado total no mercado. |
| **Item de Composição do Deck** | Objeto de Valor (`ItemComposicaoDeck`) | Entrada individual dentro de `ComposicaoDeck`: `card_set_id`, nome, tipo, cor, custo, poder, raridade, quantidade (`1` para líder, `1` a `4` para demais cartas), preço unitário (`market_price`), subtotal e URL da imagem oficial. |
| **Exportação / Cópia no Formato Bandai** | Ação de Interface (`Copiar Decklist`) | Exportação da lista estruturada de cartas do deck no formato oficial Bandai TCG (linhas `<quantidade>x<card_set_id>`, ex.: `1xOP01-001`, `4xOP01-016`) para a área de transferência do usuário. |
| **Deck Inativo / Descontinuado** | Estado de Referência (`RN002`) | Deck marcado como `INATIVO` no Catálogo. Não pode ser adicionado por novos usuários, mas permanece preservado com badge **Descontinuado / Inativo no Catálogo** para quem já o favoritou antes da inativação. |
| **Proxy de Integração com Catálogo** | Proxy GoF (`CatalogoDeckProxy`) | Proxy exclusivo de Lucas responsável por consultar a SPI do contexto de `Catálogo` (`optcgapi.com` `/api/allDecks/` e `/api/decks/{st_id}/`) para validar existência/status do deck na inclusão e obter a `ComposicaoDeck` atualizada na expansão, tratando falhas de indisponibilidade (`503`) sem acessar o banco de `loja`. |

---

## 7. Subdomínio `comunidade` — `F003`: Avaliação de Cartas

### 7.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Avaliação de Produto** | Entidade Raiz de Agregado (`AvaliacaoProduto`) | Opinião registrada por um comprador real sobre uma carta/produto (`AVA_AVALIACAO_PRODUTO`), composta por nota numérica (`AVA_NOTA`), comentário opcional (`AVA_COMENTARIO`), indicador de compra verificada (`AVA_COMPRA_VERIFICADA`), validade (`AVA_VALIDA`) e data (`AVA_AVALIADO_EM`). |
| **Identificador da Avaliação** | Objeto de Valor (`AvaliacaoProdutoIdentificador`) | Identificador único da avaliação. Unicidade lógica por par `(AVA_USR_ID, AVA_PRODUTO_ID)`: no máximo uma avaliação por usuário para o mesmo produto (`RN002`). |
| **Identificador do Produto** | Objeto de Valor (`ProdutoIdentificador`) | Código oficial da carta/produto no catálogo e `optcgapi.com` (ex.: `OP05-119`, `OP01-001`, `OP01-016`), mantido desacoplado do banco de `loja`. |
| **Identificador do Pedido** | Objeto de Valor (`PedidoIdentificador`) | Código identificador de um pedido na projeção local `CompraVerificada` (ex.: `PED-100`, `PED-103`), sem dependência do módulo `dominio-loja`. |
| **Nota da Avaliação** | Objeto de Valor (`NotaAvaliacao`) | Valor inteiro obrigatório na faixa fechada de **1 a 5** estrelas (`1 <= nota <= 5`). Valores `< 1` ou `> 5` são rejeitados (`RN003`). |
| **Comentário da Avaliação** | Atributo / Objeto de Valor (`ComentarioAvaliacao`) | Texto opcional (até 1000 caracteres em `AVA_COMENTARIO`) relatando experiência de jogo, estado de envio ou pontos fortes da carta (`RN003`). |
| **Compra Verificada** | Projeção Local / Agregado de Apoio (`CompraVerificada`) | Registro persistido localmente em `comunidade` (`CVE_COMPRA_VERIFICADA`, único por `(CVE_USR_ID, CVE_PEDIDO_ID, CVE_PRODUTO_ID)`) com flags `CVE_PAGA` e `CVE_REEMBOLSADA`. Um usuário é elegível se possuir ao menos um registro com `CVE_PAGA = true` e `CVE_REEMBOLSADA = false` (`RN001`). |
| **Selo "Compra Verificada"** | Indicador Visual / Estado (`AVA_COMPRA_VERIFICADA`) | Emblema obrigatório exibido publicamente junto a toda avaliação válida, atestando que partiu de um comprador real verificado pela projeção `CompraVerificada` (`RN006`). |
| **Reavaliação** | Ação de Domínio (`RN002`) | Atualização idempotente de nota e/ou comentário da avaliação já existente do mesmo usuário para o mesmo produto, sem duplicar a contagem na média. Cancelar a edição preserva o estado anterior; apenas o autor pode alterar sua avaliação. |
| **Invalidação por Reembolso** | Regra de Domínio (`AVA_VALIDA = false`, `RN005`) | Executada de forma síncrona/direta via serviço de domínio e **`AvaliacaoElegibilidadeProxy`** (**sem `Observer`**): quando um pedido é reembolsado e o usuário não possui outra compra paga e não reembolsada para o mesmo produto, a avaliação é marcada como inválida (`AVA_VALIDA = false`) e deixa de compor a média e a contagem exibidas no catálogo. Se houver outra compra elegível, permanece válida. |
| **Resumo de Avaliações do Produto** | Objeto de Valor / Projeção (`ResumoAvaliacoesProduto`) | Agregado de leitura exibido no catálogo e em `/comunidade/avaliacoes`: média aritmética com 1 casa decimal (ex.: `4.9`, ou `0.0` quando vazia), quantidade de avaliações válidas e distribuição por estrelas (`5★` a `1★`) (`RN004`). |
| **Proxy de Elegibilidade de Avaliação** | Proxy GoF (`IAvaliacaoElegibilidadeProxy` / `AvaliacaoElegibilidadeProxy`) | Proxy exclusivo de Lucas (**zero `Observer`**) que intercepta inclusão, atualização e revalidação pós-reembolso sobre `AvaliacaoProdutoServico`, validando elegibilidade via `CompraVerificada` (pedido pago e não reembolsado) e autoria exclusiva do usuário autenticado. |

---

## 8. Subdomínio `comunidade` — `F004`: Abertura Preferida do Anime One Piece

### 8.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Abertura Preferida** | Entidade Raiz de Agregado (`AberturaPreferida`) | Escolha única do usuário dentre as aberturas **ativas** cadastradas pelo Administrador no subdomínio `adm` (`APR_ABERTURA_PREFERIDA`). Escolher outra abertura substitui automaticamente a anterior (máximo 1 por usuário — `RN002`). |
| **Identificador da Abertura Preferida** | Objeto de Valor (`AberturaPreferidaIdentificador`) | Identificador único do vínculo de preferência musical do usuário. |
| **Visibilidade da Abertura Preferida** | Flag / Objeto de Valor (`VisibilidadeAberturaPreferida` / `APR_VISIVEL_NO_PERFIL`) | Controle booleano/enumerado (`PUBLICA` \| `OCULTA`) que define se a abertura escolhida aparece no perfil público do usuário e na indicação de correspondência para amigos (`RN003`). |
| **Ranking da Comunidade (Top 5)** | Projeção / Consulta Analítica (`RankingComunidade` / `ItemRankingAbertura`) | Lista ordenada das **5 aberturas mais escolhidas**, contendo posição (`#1` a `#5`), quantidade absoluta de votos/escolhas e percentual proporcional sobre o **Total de Votos Ativos** (`(qtd / total) * 100`). Sem escolhas cadastradas, retorna lista vazia e total `0` (`RN004`). |
| **Escolha Oculta Contabilizada** | Regra de Privacidade do Ranking (`RN004`) | Usuários que ocultaram a abertura do perfil público **continuam somando** na quantidade de votos e no percentual do ranking Top 5, porém sem exposição de sua identidade. |
| **Amigos com a Mesma Preferência** | Consulta Relacional (`AmigosMesmaPreferencia`) | Cruzamento entre `AberturaPreferida` e `Amizade` (`ACEITA`) indicando: (a) na listagem de escolha (`/comunidade/aberturas`) e nos detalhes da abertura, quantos amigos escolheram cada abertura; (b) no perfil público de um amigo (`/comunidade/perfil/:id`), selo de correspondência quando ambos compartilham a mesma abertura pública (`RN005`). |
| **Preservação por Inativação** | Invariante de Ciclo de Vida (`RN006`) | Caso a abertura preferida de um usuário seja inativada no `adm`, o usuário mantém sua escolha salva até decidir substituí-la por outra abertura `ATIVA`; novas escolhas para essa abertura inativa são rejeitadas. |
| **SPI de Verificação de Vínculo de Abertura** | Contrato SPI Acíclico (`adm` → `infraestrutura`) | Interface declarada em `dominio-adm` e implementada em `infraestrutura` consultando `APR_ABERTURA_PREFERIDA` para validar `adm/F001 RN006` (impedir exclusão física de abertura já escolhida) **sem** criar dependência cíclica de `dominio-adm` sobre `dominio-comunidade`. |
| **AnimeThemes API** | Contrato Externo Oficial (`https://api.animethemes.moe`) | Fonte oficial de metadados de aberturas de *One Piece* (`/anime/one_piece?include=animethemes.song.artists,animethemes.animethemeentries.videos,images`), mapeando `sequence`/`slug` → `número`, `song.title` → `nome`, `song.artists[].name` → `artista`, `animethemeentries[].episodes` → `episódios`, `images[].link` → `imagem` e `videos[].link` → `vídeo` (com seed inicial e fallback offline determinístico). |
| **Proxy de Privacidade da Abertura Preferida** | Proxy GoF (`AberturaPreferidaPrivacidadeProxy`) | Proxy exclusivo de Lucas (**zero `Observer`**) que protege consultas de perfil público e correspondência entre amigos quando `VisibilidadeAberturaPreferida == OCULTA`, garantindo sigilo nominal mesmo enquanto a escolha permanece contabilizada no ranking anônimo Top 5. |

---

## 9. Subdomínio `comunidade` — `F005`: Minha Coleção (`R1` — Ricardo Freitas)

> Especificação oficial: [F005.md](../../tcghub/docs/comunidade/funcionalidades/F005.md) (`RN001`–`RN007`) | Cenários BDD: [minha-colecao.feature](../../tcghub/dominio-comunidade/src/test/resources/features/minha-colecao.feature) (`9` cenários).

### 9.1 Conceitos, Entidades e Objetos de Valor

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Coleção Pessoal** | Entidade Raiz de Agregado (`ColecaoPessoal`) | Acervo particular (*Binder Digital*) de um usuário autenticado (`CPE_COLECAO_PESSOAL`), contendo suas cartas possuídas (inclusive adquiridas fora da plataforma), flag de visibilidade do resumo público (`resumoPublico`, padrão `false`), timestamps (`criadoEm`, `atualizadoEm`) e itens consolidados (`RN001`–`RN007`). Compras pagas na loja não alimentam automaticamente a coleção pessoal neste escopo. |
| **Identificador da Coleção Pessoal** | Objeto de Valor (`ColecaoPessoalIdentificador`) | Chave identificadora única do agregado `ColecaoPessoal` vinculada ao `UsuarioIdentificador` proprietário. |
| **Item da Coleção Pessoal** | Objeto de Valor / Registro (`ItemColecaoPessoal`) | Entrada individual do acervo (`ICP_ITEM_COLECAO_PESSOAL`) identificada de forma única pela combinação composta **`(colecaoPessoal, carta, idioma, condicao)`**, com quantidade inteira positiva (`> 0`), observações opcionais (`observacoes`) e datas (`criadoEm`, `atualizadoEm`). |
| **Idioma da Carta** | Enumeração (`IdiomaCarta`) | Idioma padronizado do exemplar possuído no acervo (`PORTUGUES` / `Português`, `INGLES` / `Inglês`, `JAPONES` / `Japonês`). Compõe a chave de consolidação do item (`RN001`, `RN003`, `RN005`). |
| **Condição da Carta** | Enumeração (`CondicaoCarta`) | Estado físico padronizado de conservação do exemplar (`MINT` / `Mint`, `NEAR_MINT` / `Near Mint`, `SLIGHTLY_PLAYED` / `Slightly Played`, `MODERATELY_PLAYED` / `Moderately Played`, `PLAYED` / `Played`). Compõe a chave de consolidação do item (`RN001`, `RN003`, `RN005`). |
| **Consolidação de Exemplares** | Regra / Ação de Domínio (`RN003`) | Ao cadastrar novamente uma carta com a **mesma combinação `(carta, idioma, condicao)`**, o sistema soma automaticamente a nova quantidade ao registro já existente em vez de duplicá-lo. Combinações com idioma ou condição diferentes permanecem em registros separados. |
| **Remoção por Quantidade Zero** | Invariante de Quantidade (`RN002`) | No cadastro inicial, a quantidade deve ser inteira e estritamente positiva (`>= 1`); valores `<= 0` são rejeitados. Na edição, quantidades negativas (`< 0`) são rejeitadas e reduzir a quantidade para **`0`** remove automaticamente o item da coleção ativa. |
| **Cotação de Referência** | Entidade Raiz de Agregado (`CotacaoReferencia` / `CotacaoReferenciaIdentificador`) | Referência monetária de mercado em `BigDecimal` (`COT_COTACAO_REFERENCIA`) associada à combinação `(carta, idioma, condicao)` e data `atualizadoEm`, sem duplicidade corrente por chave. É distinta de `Produto.preco_atual` e pode atender outros módulos. |
| **Valuation Estimado** | Objeto de Valor (`Valuation`) | Valor monetário total estimado do acervo em `BigDecimal`, calculado pela soma de **`quantidade × valorReferencia`** de cada item utilizando a cotação específica de `(carta, idioma, condicao)` (`RN005`). |
| **Valuation Parcial** | Estado / Sinalização de `Valuation` (`RN005`) | Indicador explícito (`parcial = true`, acompanhado de `itensSemCotacao`) exibido quando um ou mais itens da coleção não possuem `CotacaoReferencia` cadastrada para sua combinação `(carta, idioma, condicao)`. O sistema **informa a ausência de cotação** (rótulo `"Sem cotação"` na UI) **sem atribuir valor zero** como cotação válida. |
| **Progresso da Coleção** | Objeto de Valor (`ProgressoColecao`) | Métrica percentual por conjunto oficial (`ColecaoIdentificador` do subdomínio `adm`, ex.: `OP-01`), dada por **`(COUNT DISTINCT carta possuída / totalCatalogado) × 100`**, sem contar cópias extras, idiomas ou condições diferentes da mesma carta mais de uma vez (`RN004`). |
| **Resumo Público da Coleção** | Objeto de Valor (`ResumoPublicoColecao`) | Visão resumida exibida no perfil público (`ProfilePage.tsx`) somente quando `resumoPublico == true` (`RN006`). Expõe apenas o progresso por coleção e o valuation autorizado, garantindo privacidade absoluta da listagem detalhada de cartas e das observações pessoais. |
| **Aviso de Posse na Wishlist** | Objeto de Valor (`AvisoPosseColecao`) | Resposta informativa (`RN007`) retornada ao adicionar uma carta à Wishlist, informando a soma total de exemplares da mesma carta (`SUM(quantidade)` independentemente de idioma e condição) que o usuário já possui na `Coleção Pessoal`, **sem impedir ou bloquear** o cadastro na lista de desejos. |
| **Observador da Coleção Pessoal** | Observer GoF (`ColecaoPessoalObserver`) | Implementação exclusiva do padrão **`Observer`** em `comunidade.colecaopessoal` (proibido `Proxy` nas classes de Ricardo). Reage a atualizações de `CotacaoReferencia` (`aoAtualizarCotacao`) e alterações no acervo (`aoAlterarAcervo`), mantendo `Valuation` e notificações desacopladas. |

---

## 10. Subdomínio `loja` — `R2`: Comprar Produto (Ricardo Freitas)

> Especificação oficial: [TCGHub_Funcionalidades_Ricardo.docx](../requisitos/TCGHub_Funcionalidades_Ricardo.docx) (`RN 1`–`RN 10`) | Modelo CML: [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) | Cenários BDD: [comprar-produto.feature](../../tcghub/dominio-loja/src/test/resources/features/comprar-produto.feature) (`21` cenários).

### 10.1 Conceitos, Entidades, Agregados e Observers

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Produto na Loja** | Entidade Raiz de Agregado (`ProdutoLoja`) | Item ativo no catálogo da loja (`ProdutoIdentificador`, `CartaIdentificador` opcional para cartas avulsas vs. boxes/decks, `ColecaoIdentificador` opcional, `nome`, `tipoProduto`, `condicao`, `precoAtual` em `BigDecimal`, `pesoGramas`, `ativo`). Variantes da mesma `Carta` possuem preço e estoque próprios. |
| **Variante / Condição** | Classificação Comercial de `ProdutoLoja` | Oferta comercial específica de uma `Carta` diferenciada pela sua condição de conservação (ex.: `"Near Mint"`, `"Played"`, `"Mint"`) e preço/estoque independentes. Uma mesma `Carta` pode ter múltiplas variantes ativas no catálogo. |
| **Disponibilidade do Produto** | Entidade Raiz de Agregado (`DisponibilidadeProduto`) | Controle transacional de unidades em estoque de um `ProdutoLoja` (`quantidadeTotal`, `reservas`), garantindo que o **Estoque Disponível** obedeça à fórmula `quantidadeDisponivel = quantidadeTotal - quantidadeReservada` (`RN001`, `RN002`, `RN006`, `RN008`). |
| **Reserva de Estoque** | Objeto de Valor / Registro (`ReservaEstoque`) | Bloqueio temporário e atômico das unidades de um `ProdutoLoja` vinculadas a um `Pedido` `PENDENTE` pelo prazo exato de **30 minutos** (`expiraEm`), impedindo a venda dessas unidades para outros compradores (`RN002`). Evolui pelos estados: `ATIVA`, `EFETIVADA` (venda concluída no pagamento aprovado — `RN006`) ou `LIBERADA` (cancelamento ou expiração após 30 minutos — `RN008`). |
| **Carrinho** | Entidade Raiz de Agregado (`Carrinho`) | Cesta de compras ativa vinculada exclusivamente a um usuário autenticado (`UsuarioIdentificador`). A inclusão, alteração ou remoção de itens no `Carrinho` **não reserva estoque** e **não congela preço** (`RN001`). |
| **Item do Carrinho** | Objeto de Valor (`ItemCarrinho`) | Linha única por `(carrinho, produto)` contendo a quantidade inteira positiva (`> 0`) e limitada ao estoque disponível do produto (`RN001`). Adicionar novamente o mesmo `ProdutoLoja` **consolida** a quantidade em um único `ItemCarrinho`. |
| **Endereço de Entrega** | Objeto de Valor / Snapshot (`EnderecoEntrega`) & Agregado (`EnderecoCliente`) | O cliente mantém endereços cadastrados editáveis em `EnderecoCliente` (`EnderecoClienteIdentificador`, CEP, logradouro, número, complemento, bairro, cidade, UF, indicador `principal`). Ao criar o `Pedido`, os campos do endereço escolhido são **copiados/preservados em um snapshot imutável** (`EnderecoEntrega`), de modo que edições cadastrais posteriores não alteram pedidos já criados (`RN005`). |
| **Regra de Tarifa de Frete** | Entidade Raiz de Agregado (`RegraTarifaFrete`) & VO (`TarifaFrete`) | Regra de cálculo de envio parametrizada em `RegraTarifaFrete` por faixa de CEP (`cepInicio`–`cepFim`), peso máximo em gramas (`pesoMaximoGramas`) e modalidade (**`PAC`** ou **`SEDEX`**), retornando o objeto de valor `TarifaFrete` (`modalidade`, `valor` em `BigDecimal` e `prazoDias`) (`RN003`). |
| **Pedido** | Entidade Raiz de Agregado (`Pedido`) | Ordem de compra (`PedidoIdentificador`) criada a partir do checkout (`status` inicial **`PENDENTE`**), contendo `comprador`, `destinatario` opcional, `itens`, snapshot `EnderecoEntrega`, `TarifaFrete`, `TentativaPagamento` vigente, valores autorizados (`subtotal`, `frete`, `desconto`, `valorTotal`), `criadoEm`, **`expiraEm` (`criadoEm + 30 min`)** e `pagoEm` opcional. |
| **Item do Pedido** | Objeto de Valor (`ItemPedido`) | Registro imutável de cada produto adquirido no `Pedido`, com `quantidade` e **`precoUnitario` congelado** no momento da criação do pedido (`RN002`). |
| **Tentativa de Pagamento** | Objeto de Valor (`TentativaPagamento`) | Registro individual de cobrança vinculada ao `Pedido`, com `TentativaPagamentoIdentificador`, `metodo` (**`PIX`** ou **`CARTAO`**), `valor` autorizado em `BigDecimal`, `status` (**`PENDENTE`**, **`APROVADA`**, **`RECUSADA`**, **`INVALIDADA`**), `referenciaExterna`, `criadoEm` e `finalizadoEm`. Apenas **uma** tentativa pode permanecer vigente por pedido; iniciar nova tentativa marca a anterior como `INVALIDADA` (`RN007`, `RN010`). |
| **Conciliação de Pagamento** | Registro / Tratamento de Exceção (`ConciliacaoPagamento`) | Registro de recebimento anômalo destinado à análise/estorno manual quando o gateway confirma: (a) uma tentativa já **`INVALIDADA`**, (b) um valor divergente do autorizado na tentativa vigente, ou (c) um pagamento tardio referente a `Pedido` já **`CANCELADO`** por expiração. Nunca aprova nem reativa o pedido automaticamente (`RN010`). |
| **Envio** | Objeto de Valor (`Envio`) | Dados logísticos de despacho e entrega vinculados ao `Pedido` (`status`, `codigoRastreio` ex.: `BR123456789`, `postadoEm`, `entregueEm`), consultáveis exclusivamente pelo comprador autenticado (`RN009`). |
| **Evento do Pedido** | Registro / Linha do Tempo (`EventoPedido`) | Histórico cronológico de marcos relevantes do ciclo de vida do pedido (criação, pagamento aprovado, falha de tentativa, expiração/cancelamento, conciliação registrada, postagem e entrega) para rastreabilidade no acompanhamento (`R-P09`). |
| **Observador de Eventos do Pedido** | Observer GoF (`PedidoEventoObserver`) | Implementação exclusiva do padrão **`Observer`** em `loja` (proibido `Proxy` nas classes de Ricardo). Publica eventos do ciclo de vida do pedido (`notificarPedidoCriado`, `notificarPagamentoAprovado`, `notificarPedidoCanceladoOuExpirado`, `notificarPedidoReembolsado`) para `DisponibilidadeEstoqueObserver` e para o adaptador de `CompraVerificada` em `infraestrutura.loja`. |
| **Observador de Disponibilidade de Estoque** | Observer GoF (`DisponibilidadeEstoqueObserver`) | Implementação exclusiva do padrão **`Observer`** em `loja` que reage aos eventos de `PedidoEventoObserver` (`aoCriarPedido`, `aoAprovarPagamento`, `aoCancelarOuExpirarPedido`) para orquestrar reservas, efetivação idempotente e liberação atômica em `DisponibilidadeProduto`. |

### 10.2 Regras de Negócio (`RN001`–`RN010`), Cálculos e Exclusões de Escopo

- **Validação de Quantidade (`RN001`)**: Toda quantidade adicionada ou alterada no `Carrinho` e confirmada no `Pedido` deve ser um inteiro estritamente positivo (`> 0`) e menor ou igual ao estoque disponível (`total - reservado`).
- **Reserva de 30 Minutos e Preço Congelado (`RN002`)**: Criar o `Pedido` `PENDENTE` reserva o estoque atomicamente por `30` minutos (`expiraEm`) e congela `precoUnitario` em `ItemPedido`.
- **Cálculo de Frete (`RN003`)**: Calculado pela `TarifaFrete` usando faixa de CEP, peso total dos itens (`SUM(peso_gramas * quantidade)`) e modalidade `PAC` ou `SEDEX`. Ausência de tarifa aplicável rejeita o cálculo.
- **Cálculo do Valor e Desconto PIX (`RN004`)**: `valorTotal = subtotalProdutos + valorFrete - valorDesconto`. O método **`PIX`** concede **5% de desconto exclusivamente sobre `subtotalProdutos`** (nunca incidindo sobre o frete); **`CARTAO`** possui desconto `0.00`. Trocar o método recalcula o total autorizado.
- **Preservação do Endereço (`RN005`)**: Alterar ou excluir endereços salvos do usuário nunca modifica o snapshot `EnderecoEntrega` de pedidos já criados.
- **Pagamento Aprovado e Idempotência (`RN006`)**: Confirmação válida da tentativa vigente (dentro de `expiraEm`, no método e valor exatos) muda `Pedido` para `PAGO` (com `pagoEm`), `TentativaPagamento` para `APROVADA` e `ReservaEstoque` para `EFETIVADA`, baixando `quantidadeTotal` e `quantidadeReservada` de forma **idempotente** (reenvios do gateway não duplicam a baixa).
- **Falha, Nova Tentativa e Expiração (`RN007` & `RN008`)**: Falha em `TentativaPagamento` registra `RECUSADA` mantendo o `Pedido` como `PENDENTE` e suas reservas ativas até `expiraEm`. O cliente pode iniciar nova tentativa (inclusive trocando `CARTAO` ↔ `PIX` com recálculo do valor autorizado) **sem reiniciar `expiraEm`**. Ultrapassado `expiraEm`, o pedido passa a `CANCELADO`, a `ReservaEstoque` passa a `LIBERADA` e novas tentativas são rejeitadas.
- **Privacidade do Histórico (`RN009`)**: Cada usuário autenticado consulta apenas seus próprios pedidos, itens, valores e rastreamento (`Envio`), sendo rejeitada por falta de autorização qualquer tentativa de acessar pedido de terceiros.
- **Validação da Tentativa Vigente e Conciliação (`RN010`)**: Ao iniciar nova tentativa, a tentativa anterior ativa é marcada como `INVALIDADA`. Apenas a única tentativa vigente com valor e método corretos aprova o pedido; confirmações tardias ou com valor divergente são encaminhadas para `ConciliacaoPagamento` / estorno.
- **Exclusões Explícitas de Escopo (`TCGHub_Funcionalidades_Ricardo.docx`)**: **Boleto Bancário** e **Custódia Escrow** eventualmente ilustrados nas imagens conceituais de referência **não integram o escopo de `R2`**; da mesma forma, o botão **Wishlist** em `R-P02` pertence exclusivamente à entrega futura **`R4`**.

---

## 11. Subdomínio `loja` — `F002`: Recomendação de Cartas (`R3` — Ricardo Freitas)

> Especificação oficial: [F002.md](../../tcghub/docs/loja/funcionalidades/F002.md) (`RF001`–`RF007`, `RN001`–`RN007`) | Modelo CML: [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) | Cenários BDD: [recomendacao-de-cartas.feature](../../tcghub/dominio-loja/src/test/resources/features/recomendacao-de-cartas.feature) (`10` cenários).

### 11.1 Conceitos, Entidades, Objetos de Valor e Observers

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Preferências do Usuário** | Entidade Raiz de Agregado (`PreferenciasUsuario`) | Agregado por usuário autenticado (`UsuarioIdentificador`, tabela `PRE_PREFERENCIAS_USUARIO`) contendo seleções múltiplas de coleções (`ColecaoIdentificador` em `PCO_`), cores (`CorId` em `PCR_`), tipos de carta (`TipoCartaId` em `PTC_`), raridades (`RaridadeId` em `PRR_`) e faixa de preço opcional (`FaixaPreco`) (`RF001`, `RN002`). |
| **Identificador de Preferências do Usuário** | Objeto de Valor (`PreferenciasUsuarioIdentificador`) | Chave única do agregado `PreferenciasUsuario`. |
| **Faixa de Preço** | Objeto de Valor (`FaixaPreco`) | Limites monetários em `BigDecimal` (`minimo`, `maximo`) com invariante estrita `0 <= minimo <= maximo`. Valores negativos ou invertidos (`minimo > maximo`) são rejeitados (`RF001`, `RN002`). |
| **Identificador de Cor** | Objeto de Valor (`CorId`) | Valor canônico de cor da carta selecionável em múltiplos valores sem duplicidade em `PreferenciasUsuario` (ex.: `Vermelho`, `Verde`, `Azul`) (`RN002`, `RN003`). |
| **Identificador de Tipo de Carta** | Objeto de Valor (`TipoCartaId`) | Valor canônico de tipo de carta selecionável em múltiplos valores sem duplicidade (ex.: `Leader`, `Character`, `Event`, `Stage`) (`RN002`). |
| **Identificador de Raridade** | Objeto de Valor (`RaridadeId`) | Valor canônico de raridade selecionável em múltiplos valores sem duplicidade (ex.: `L`, `SEC`, `SR`, `R`, `UC`, `C`) (`RN002`). |
| **Perfil de Consumo de Cartas** | Registro / Projeção de Domínio (`PerfilConsumoCarta`) | Consolidação histórica por `(usuario, carta)` (`PCC_PERFIL_CONSUMO_CARTA`) com quantidade líquida adquirida, coleção, cor, tipo, raridade e preço médio/unitário derivada exclusivamente de pedidos **`PAGO`** (ponderada pelas quantidades compradas). Pedidos `PENDENTE` não compõem o perfil (`RF002`, `RN001`, `RN007`). |
| **Evento do Perfil de Recomendação** | Registro de Idempotência (`EventoPerfilRecomendacao`) | Registro de controle (`EPR_EVENTO_PERFIL_RECOMENDACAO`) que armazena o identificador de cada evento processado (`evt-pag-*` de pagamento aprovado ou `evt-reemb-*` de reembolso confirmado) garantindo que nenhum evento seja contabilizado ou revertido duas vezes (`RF002`, `RN007`). |
| **Recomendação** | Objeto de Valor (`Recomendacao`) | Item recomendado composto por `CartaIdentificador`, `ProdutoIdentificador` (variante comercial ativa e disponível com `disponivel > 0`, garantindo unicidade por `Carta`), `pontuacao` (`BigDecimal` em `[0,00; 1,00]`, ou nula no fallback popular), subescores `H`/`P`, sinalizador `jaComprada` e justificativa (`motivo`) (`RF003`, `RF004`, `RF005`). |
| **Resultado de Recomendação** | Objeto de Valor / Projeção (`ResultadoRecomendacao`) | Resposta consolidada para a vitrine de recomendações contendo a fonte efetiva aplicada (`COMBINADO`, `HISTORICO`, `PREFERENCIAS` ou `POPULARES`), métricas de resumo do perfil (`colecaoFavorita`, `categoriaMaisComprada`, `faixaPrecoPreferida`) e a lista ordenada de `Recomendacao` (`RF003`, `RF006`, `RF007`). |
| **Compatibilidade** | Métrica / Serviço de Domínio (`Compatibilidade` via `RecomendacaoServico`) | Pontuação bruta calculada por `S = 0,40 * H + 0,60 * P` (ou `100%` da fonte existente quando apenas histórico `H` ou apenas preferências `P` existirem), com pesos por atributo: **30% coleção, 25% cor, 15% tipo, 15% raridade e 15% preço** (`RF003`, `RN003`). |
| **Penalização por Compra Anterior** | Regra de Pontuação (`PenalizacaoCompraAnterior`) | Redução fixa de **`0,10`** (10 pontos percentuais) aplicada sobre `S` para cartas já adquiridas anteriormente pelo usuário (independentemente da quantidade comprada), mantendo elegibilidade com piso em **`0,00`**: `max(0,00, S - 0,10)` (`RF004`, `RN004`). |
| **Carta Popular** | Entidade / VO de Configuração (`CartaPopular`) | Entrada da lista manual curada de cartas populares (`CPO_CARTA_POPULAR`) composta por `CartaIdentificador`, `posicao` (ordem crescente) e `ativo`, exibida como fallback automático quando `H` e `P` estão simultaneamente ausentes e na aba dedicada `Populares`, sempre respeitando disponibilidade ativa (`RF006`, `RN005`, `RN006`). |
| **Observador do Perfil de Recomendação** | Observer GoF (`RecomendacaoPerfilObserver`) | Implementação exclusiva do padrão **`Observer`** em `loja` (integrada ao `PedidoEventoObserver` em `LojaInfraConfiguracao`), escutando confirmações de pagamento (`aoConfirmarCompra` / `notificarPagamentoAprovado`) e reembolsos confirmados (`aoConfirmarReembolso` / `notificarPedidoReembolsado`) com deduplicação estrita via `EventoPerfilRecomendacao` (`RF002`, `RN007`). |

### 11.2 Regras de Negócio (`RN001`–`RN007`), Requisitos (`RF001`–`RF007`) e Exclusões de Escopo

- **Perfil de Consumo Histórico (`RF002`, `RN001`)**: Analisa exclusivamente pedidos `PAGO` vinculados ao usuário (`Pedido → ItemPedido → Produto → Carta`), ponderando coleções, cores, tipos, raridades e faixas de preço pelas quantidades compradas. Pedidos `PENDENTE` ou `CANCELADO` não integram o cálculo.
- **CRUD de Preferências Personalizadas (`RF001`, `RN002`)**: Permite cadastrar, consultar, alterar e remover `PreferenciasUsuario` com múltiplos valores para coleção, cor, tipo e raridade, além de `FaixaPreco` opcional (`0 <= minimo <= maximo`).
- **Motor de Compatibilidade (`RF003`, `RN003`)**:
  - Combinação ponderada `S = 0,40 * H + 0,60 * P`; se apenas uma fonte estiver disponível, ela assume **`100%`** do peso.
  - Pesos internos em cada fonte: `Coleção (30%) + Cor (25%) + Tipo (15%) + Raridade (15%) + Preço (15%) = 100%`.
  - Atributos não informados nas preferências explícitas `P` são excluídos da normalização de `P` (evitando punir o usuário por critérios deixados em branco).
  - Múltiplas escolhas dentro de um mesmo atributo usam semântica **`OU`**.
  - Cartas multicoloridas são avaliadas sem inflar a contribuição do critério cor acima do teto de **`25%`**.
  - Cada `Carta` distinta aparece **no máximo uma vez** mesmo que existam múltiplas variantes comerciais (`ProdutoLoja`), ordenando o resultado em ordem decrescente pela pontuação final.
- **Penalização de Cartas Já Compradas (`RF004`, `RN004`)**: Cartas já adquiridas em pedidos pagos recebem redução fixa de `0,10` independente da quantidade comprada, com piso em `0,00` (`max(0,00, S - 0,10)`).
- **Disponibilidade Ativa e Revalidação ao Carrinho (`RF005`, `RN005`)**: Apenas cartas com pelo menos uma variante ativa e estoque disponível (`quantidadeTotal - quantidadeReservada > 0`) são elegíveis. Ao tentar adicionar uma carta recomendada ao carrinho (`POST /backend/loja/carrinho/itens/incluir`), a disponibilidade é revalidada ao vivo, rejeitando a operação caso a última unidade tenha sido adquirida por outro cliente.
- **Fallback Manual e Aba `Populares` (`RF006`, `RN006`)**: Na ausência simultânea de histórico pago e preferências cadastradas, `Para Você` exibe a lista manual `CartaPopular` ativa ordenada por `posicao` crescente (filtrada por `RN005`); a aba `Populares` também fica acessível mesmo quando há recomendações personalizadas.
- **Atualização e Reversão Idempotente por Eventos (`RF002`, `RN007`)**: `RecomendacaoPerfilObserver` processa eventos de pagamento aprovado e reembolso confirmado deduplicando por identificador de evento em `EventoPerfilRecomendacao`, evitando contagens ou estornos duplicados.
- **Interface BFF e React Stitch (`RF007`)**: Endpoints REST sob `/backend/loja/recomendacoes/**` e autorizações planas em `AutenticacaoRecurso` integrados à tela **`R-P10`** (`/loja/recomendacoes`).
- **Exclusões Explícitas de Escopo (`TCGHub_Funcionalidades_Ricardo.docx`)**:
  - A aba e o critério **`Compatíveis com seu Deck`** eventualmente ilustrados no mockup visual **não integram o escopo de `R3`**.
  - Sinais e controles de **`Wishlist` (`Tenho Interesse` / ícone de coração)** pertencem exclusivamente à entrega futura **`R4 — Wishlist`** e ficam **excluídos** de `R3`.
  - **Itens selados sem vínculo `Carta`** (como *Booster Boxes* e *Decks*) **não** entram nas recomendações de cartas de `R3`.

---

## 12. Subdomínio `loja` — `F003`: Wishlist (`R4` — Ricardo Freitas)

> Especificação oficial: [F003.md](../../tcghub/docs/loja/funcionalidades/F003.md) (`RN001`–`RN011` + `R1 RN007`) | Modelo CML: [loja/projeto.cml](../../tcghub/docs/loja/projeto.cml) | Cenários BDD: [wishlist.feature](../../tcghub/dominio-loja/src/test/resources/features/wishlist.feature) (`11` cenários).

### 12.1 Conceitos, Entidades, Objetos de Valor e Observers

| Termo | Tipo DDD | Definição e Regras |
| :--- | :--- | :--- |
| **Wishlist** | Entidade Raiz de Agregado (`Wishlist`) | Lista pessoal e compartilhável de cartas desejadas vinculada de forma única ao usuário proprietário (`UsuarioIdentificador`, relação `1:0..1`), contendo `publica` (booleano, **privada por padrão** `false`), `tokenPublico` (nulo quando privada; único e imprevisível quando compartilhada), timestamps (`criadoEm`, `atualizadoEm`) e a coleção de `ItemWishlist` (`RN001`–`RN003`). |
| **Identificador da Wishlist** | Objeto de Valor (`WishlistIdentificador`) | Chave identificadora única do agregado `Wishlist` no subdomínio `loja`. |
| **Item da Wishlist (`ItemWishlist`)** | Entidade Interna / VO de Agregado (`ItemWishlist` / `ItemWishlistIdentificador`) | Entrada individual da lista de desejos vinculada à combinação única **`(wishlist, carta, condicaoDesejada)`** (`RN002`), contendo `CartaIdentificador`, `Condição Desejada`, `Quantidade Desejada` (`> 0`), `Quantidade Restante`, `Preço Alvo` opcional em `BigDecimal`, flags de ativação (`alertaPrecoAtivo`, `alertaEstoqueAtivo`), flags de histerese (`precoCondicaoAtendida`, `estoqueCondicaoAtendida`), `ReservaPresente`s e `NotificacaoWishlist`s. É permitido cadastrar a mesma `Carta` em condições distintas (ex.: `Near Mint` e `Played`), vedando duplicidade na mesma condição (`RN002`). |
| **Condição Desejada** | Atributo / Classificação de `ItemWishlist` (`condicaoDesejada`) | Estado de conservação exigido pelo dono da wishlist (ex.: `"Near Mint"`, `"Mint"`, `"Played"`). Determina a unicidade por `(carta, condicao)` (`RN002`) e restringe quais variantes ativas de `ProdutoLoja` são compatíveis para compra de presente e cálculo de alertas (`RN004`, `RN005`, `RN006`). |
| **Quantidade Desejada** | Atributo Inteiro Positivo (`quantidadeDesejada`) | Total de exemplares desejados pelo proprietário para um `ItemWishlist`. Deve ser estritamente positivo (`>= 1`) tanto na inclusão quanto na edição; valores `<= 0` são rejeitados (`RN001`). |
| **Quantidade Restante** | Métrica Derivada de Domínio (`quantidadeRestante`) | Saldo ainda disponível para ser presenteado em um `ItemWishlist`, calculado por **`quantidadeDesejada - SUM(reservas com status RESERVADA) - SUM(reservas com status ADQUIRIDA)`** (`RN009`). Compras pessoais normais realizadas pelo próprio dono fora da wishlist (`TipoPedido.COMPRA_DIRETA`) **não alteram** a `Quantidade Restante`. |
| **Preço Alvo** | Atributo Monetário Opcional (`precoAlvo`) | Valor máximo desejado em `BigDecimal` (escala 2) para disparo de alerta de preço. Quando `alertaPrecoAtivo == true`, o alerta considera o **`MIN(precoAtual)`** entre as variantes ativas de `ProdutoLoja` compatíveis com `condicaoDesejada` e com `disponivel > 0` (`RN005`). |
| **Compartilhamento por Token Público** | Mecanismo de Privacidade (`publica` + `tokenPublico`) | Controle de exposição externa da `Wishlist` (`RN003`). A wishlist nasce **privada por padrão** (`publica = false`, `tokenPublico = null`), bloqueando terceiros sem token. Ao **habilitar compartilhamento**, gera-se um `tokenPublico` único e imprevisível para leitura pública (`/loja/wishlist/publica/:token`); **rotacionar token** substitui o token antigo invalidando acessos prévios; **desabilitar compartilhamento** revoga imediatamente o token anterior. Visitantes em posse do token têm acesso **somente leitura** e não podem adicionar, editar ou remover itens nem visualizar endereços. |
| **Reserva de Presente (`ReservaPresente`)** | Registro / VO de Ciclo de Vida (`ReservaPresente`) | Vínculo `1:1` entre um `ItemPedido` de presente e um `ItemWishlist`, registrando `quantidade` e `status` no ciclo de vida de `RN009`–`RN010`: **`RESERVADA`** (criada atomicamente com o pedido de presente `PENDENTE`; permanece `RESERVADA` mesmo em falha isolada de tentativa de pagamento dentro da janela de 30 min), **`ADQUIRIDA`** (efetivada exclusivamente após aprovação do pagamento, contabilizada em definitivo) ou **`LIBERADA`** (quando o pedido é cancelado ou expira após 30 min sem pagamento, devolvendo imediatamente as unidades à `Quantidade Restante`). |
| **Presente / Pedido de Presente (`TipoPedido.PRESENTE`)** | Modalidade de `Pedido` (`loja`) | `Pedido` criado por um visitante autenticado (`comprador`) em favor do proprietário da wishlist (`destinatario`, onde `comprador != destinatario`), utilizando o fluxo padrão de checkout do TCGHub (`PAC`/`SEDEX`, `PIX` com 5% no subtotal / `CARTAO`, reserva de estoque de 30 min). Exige que o destinatário possua ao menos um `EnderecoCliente` válido cadastrado (`RN008`) e respeita `SUM(RESERVADA) + SUM(ADQUIRIDA) <= quantidadeDesejada` na mesma transação da reserva de estoque (`RN009`). |
| **Privacidade de Endereço do Destinatário** | Invariante de Sigilo (`RN007`) | Regra obrigatória de proteção de dados pessoais: o endereço completo do proprietário/destinatário (logradouro, número, complemento e CEP) permanece **integralmente oculto** para o comprador durante a visualização da wishlist pública (`R-P14`), no checkout de presente, nos detalhes do pedido (`R-P09`) e no rastreamento (`Envio`). O destinatário nunca tem sua residência exposta a terceiros. |
| **Notificação de Wishlist (`NotificacaoWishlist`)** | Registro de Alerta (`NotificacaoWishlist`) | Alerta persistido por `ItemWishlist` com `tipo` (**`PRECO`** ou **`ESTOQUE`**), `mensagem`, `criadoEm` e `lidaEm` opcional. Gerado exclusivamente por **histerese de transição `falso -> verdadeiro`** (`RN011`): controla os estados `precoCondicaoAtendida` e `estoqueCondicaoAtendida` para **não disparar notificações repetidas** enquanto a condição permanecer verdadeira; caso a condição retorne a `falso` (ex.: preço sobe acima do `precoAlvo` ou estoque zera) e volte a `verdadeiro` posteriormente, uma nova notificação é emitida. |
| **Observador de Alertas da Wishlist (`WishlistAlertaObserver`)** | Observer GoF (`WishlistAlertaObserver`) | Implementação exclusiva do padrão **`Observer`** em `loja` (proibido `Proxy` nas classes de Ricardo). Escuta atualizações de preço em `ProdutoLoja`, alterações de disponibilidade/reposição em `DisponibilidadeProduto` (disparando `NotificacaoWishlist` de `PRECO` e `ESTOQUE` com histerese `RN005`/`RN006`/`RN011`) e os eventos do ciclo de vida do pedido publicados por `PedidoEventoObserver` (`aoConfirmarPagamentoPresente` -> `ADQUIRIDA`, `aoCancelarOuExpirarPresente` -> `LIBERADA`, mantendo `RESERVADA` em falha isolada dentro de 30 min — `RN010`). |
| **Aviso de Posse na Coleção (`R1 RN007`)** | Integração Informativa (`AvisoPosseColecao`) | Consulta desacoplada a `ColecaoPessoalServico` (`comunidade / F005`, endpoint `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`) executada ao adicionar ou inspecionar uma carta para a wishlist (`R-P12`), exibindo banner informativo **não bloqueante** com a soma total de exemplares já possuídos (`SUM(quantidade)` em todos os idiomas e condições) sem impedir o cadastro na wishlist. |

### 12.2 Regras de Negócio (`RN001`–`RN011`), Integração `R1` e Exclusões de Escopo

- **Gerenciamento e Validação de Itens (`RN001`)**: Adicionar, consultar, editar (`quantidadeDesejada`, `precoAlvo`, `alertaPrecoAtivo`, `alertaEstoqueAtivo`) e remover itens na wishlist, rejeitando `quantidadeDesejada <= 0`.
- **Unicidade por `(carta, condicao)` (`RN002`)**: Bloqueia cadastro duplicado da mesma `Carta` com a mesma `condicaoDesejada` na wishlist; permite condições distintas da mesma carta como itens independentes.
- **Privacidade Padrão e Token Público (`RN003`)**: Privada por padrão; habilitar cria token único imprevisível; rotacionar invalida token anterior; desabilitar revoga acesso imediatamente; visitante possui leitura apenas via token válido e não pode mutar itens.
- **Visibilidade e Bloqueio de Indisponíveis (`RN004`)**: Itens sem nenhuma variante ativa de `ProdutoLoja` compatível com `condicaoDesejada` e `disponivel > 0` permanecem visíveis na wishlist (com indicação visual de indisponibilidade), porém têm a compra como presente bloqueada.
- **Monitoramento de Preço, Reposição e Histerese (`RN005`, `RN006`, `RN011`)**: `PRECO` dispara somente na transição `false -> true` de `precoCondicaoAtendida` quando `alertaPrecoAtivo && precoAlvo >= MIN(precoAtual compatível em estoque)`; `ESTOQUE` dispara somente na transição `false -> true` de `estoqueCondicaoAtendida` quando `alertaEstoqueAtivo && existe variante compatível com disponivel > 0`. Enquanto o estado permanecer `true`, não há spam de alertas; retorno a `false` seguido de novo `true` gera nova notificação.
- **Compra de Presente, Endereço do Destinatário e Limite (`RN007`, `RN008`, `RN009`)**: Exige `EnderecoCliente` válido do dono (`RN008`), limita `SUM(RESERVADA) + SUM(ADQUIRIDA) <= quantidadeDesejada` ignorando compras pessoais do dono (`RN009`) e mantém o endereço completo do destinatário oculto para o comprador em todas as interfaces (`RN007`).
- **Efetivação e Liberação de Presentes (`RN010`)**: Falha isolada de pagamento dentro dos 30 minutos mantém `ReservaPresente = RESERVADA` e reserva de estoque intactas; cancelamento ou expiração após 30 minutos libera ambos (`LIBERADA`); aprovação de pagamento efetiva `ADQUIRIDA`.
- **Integração `R1 RN007`**: Banner informativo não bloqueante de posse na coleção pessoal ao selecionar carta para a wishlist (`R-P12`).
- **Exclusões Explícitas de Escopo (`TCGHub_Funcionalidades_Ricardo.docx`)**: Menções conceituais a **Custódia Escrow** ou **Boleto Bancário** presentes em mockups visuais de referência ficam **explicitamente excluídas** do escopo de `R4`; toda compra de presente utiliza o checkout nativo do TCGHub (`PIX`/`CARTAO` + roteamento seguro por token).

---

## 13. Termos de Integração e Eventos / SPIs

| Contrato / SPI / Evento | Origem → Destino | Descrição na Linguagem Onipresente |
| :--- | :--- | :--- |
| **SPI de Consulta ao Catálogo de Decks** | `comunidade` → `loja` (`CatalogoDeckProxy`) | Consulta leitura de existência/status de deck, listagem pesquisável de decks ativos e composição detalhada (líder, cartas, quantidades e preços unitários). |
| **Projeção `CompraVerificada` (Pedido Pago / Reembolso)** | `loja` (`PedidoEventoObserver`) → `comunidade` (`CompraVerificadaServico` / `AvaliacaoProdutoServico`) | Adaptador na camada `infraestrutura.loja` conectado ao `PedidoEventoObserver` (`notificarPagamentoAprovado` e `notificarPedidoReembolsado`) que registra compras elegíveis e invalida avaliações por reembolso na `F003` sem introduzir `Observer` nos pacotes de Lucas Menezes. |
| **Perfil de Consumo de Recomendações (`RecomendacaoPerfilObserver`)** | `loja` (`PedidoEventoObserver`) → `loja` (`RecomendacaoPerfilObserver`) | Listener registrado como `@Bean` em `LojaInfraConfiguracao` dentro de `observadoresAdicionais` do `PedidoEventoObserver`, reagindo a `notificarPagamentoAprovado` e `notificarPedidoReembolsado` para atualizar e reverter `PCC_PERFIL_CONSUMO_CARTA` com idempotência estrita em `EPR_EVENTO_PERFIL_RECOMENDACAO` (`R3`). |
| **Alertas e Ciclo de Presentes (`WishlistAlertaObserver`)** | `loja` (`ProdutoLoja` / `DisponibilidadeProduto` / `PedidoEventoObserver`) → `loja` (`WishlistAlertaObserver`) | Listener registrado como `@Bean` em `LojaInfraConfiguracao` (conectado ao `PedidoEventoObserver` e aos eventos de alteração de preço/disponibilidade de produto), responsável por emitir `NotificacaoWishlist` (`PRECO`/`ESTOQUE`) com histerese `false -> true` e atualizar `ReservaPresente` (`ADQUIRIDA` na aprovação, `LIBERADA` no cancelamento/expiração, preservando `RESERVADA` em falha dentro da janela de 30 min — `R4`). |
| **Checkout de Presente e Sigilo de Endereço (`PresenteServico` → `CompraServico`)** | `loja` (`PresenteServico`) → `loja` (`CompraServico` / `Pedido` / `PedidoCompraControlador`) | Orquestra a criação transacional de `Pedido` com `TipoPedido.PRESENTE` (`comprador != destinatario`), valida `EnderecoCliente` do destinatário (`RN008`), cria `ReservaPresente(RESERVADA)` e `ReservaEstoque` na mesma transação (`RN009`) e aplica mascaramento integral do endereço do destinatário nas projeções e respostas destinadas ao comprador (`RN007`). |
| **SPI de Aberturas Administrativas** | `comunidade` → `adm` | Leitura de aberturas `ATIVAS` para escolha comunitária, verificação de existência de escolhas em `AberturaPreferida` (para impedir exclusão física no `adm`) e preservação de dados de abertura inativada já escolhida. |
| **SPI de Catálogo Global de Cartas (`ICatalogoCartaConsulta`)** | `comunidade.perfil.spi` → `infraestrutura` (`CatalogoCartaInfra`) | Fornece metadados globais das cartas (`optcgapi.com`: código, nome, coleção/`set_id`, total catalogado por coleção, raridade, cor, tipo, preço de referência e imagem) para `AvaliacaoProdutoControlador` (`F003`), enriquecimento de destaques fixados (`F001`) e busca/auto-completar de `Minha coleção` (`F005`). |
| **SPI Real de Posse da Coleção Pessoal (`IColecaoCartaConsulta`)** | `comunidade` (`ColecaoPessoal`) → `PerfilComunitario` (`infraestrutura`: `ColecaoCartaConsultaInfra`) | Adapter real conectado ao repositório JPA de `ColecaoPessoal` (substituindo o stub estático anterior em `R1`, mantendo seeds compatíveis em `ComunidadeConfiguracao`). Responde `usuarioPossuiCarta` e `listarCartasDisponiveis` exclusivamente com as cartas efetivamente possuídas pelo usuário para fixação nos 4 destaques do perfil (`F001`). |
| **Consulta de Posse na Wishlist (`R1 RN007`)** | `loja` (`Wishlist` / `WishlistServico`) → `comunidade` (`ColecaoPessoalServico`) | Consulta informativa não bloqueante (`contarExemplaresUsuario` / `consultarAvisoPosseWishlist` e endpoint `GET /backend/comunidade/colecao-pessoal/posse/{cartaId}`) que retorna a soma de exemplares já possuídos da carta em todos os idiomas/condições, emitindo aviso informativo ao incluir item na Wishlist (`R-P12`). |

---

## 13. Subdomínio `adm` — Thiago Medeiros (Gestão do catálogo, Gestão de pedidos, Dashboard de vendas, Avise-me) — **ESPAÇO RESERVADO**

> [!IMPORTANT]
> Esta seção está **reservada** para a linguagem onipresente que será enviada por Thiago Medeiros. Ao receber o artefato, o `Designer` substitui esta seção pelo glossário definitivo, e o `Architect` confere a consistência dos termos com `tcghub/docs/adm/projeto.cml`, com os `.feature` de `tcghub/dominio-adm/src/test/resources/features/` e com [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf).

### 13.1 Termos já usados nos cenários BDD (provisórios, apenas para rastreabilidade)

| Termo | Funcionalidade | Uso atual nos `.feature` |
| :--- | :--- | :--- |
| **Produto** (`CARTA_AVULSA`, `BOOSTER_BOX`, `DECK`) | Gestão do catálogo | Item vendável com preço, preço mínimo de segurança, estoque e visibilidade. |
| **Visibilidade** (`ATIVO`, `ESGOTADO`, `OCULTO`) | Gestão do catálogo / Avise-me | Estado de exposição do produto na loja. |
| **AjusteEstoque** (`CADASTRO`, `EDICAO`, `VENDA`, `DEVOLUCAO`, `ESGOTAMENTO`, `REPOSICAO`) | Gestão do catálogo | Registro auditado de toda movimentação de estoque, com código de auditoria no esgotamento. |
| **Custódia** (`RETIDA`, `LIBERADA`, `DEVOLVIDA`) | Gestão de pedidos | Valor do pagamento retido até a entrega ou devolvido ao comprador. |
| **Comprovante de entrega** | Gestão de pedidos | Recebedor, data e hora e assinatura digital exigidos para marcar o pedido como `ENTREGUE`. |
| **Receita líquida** | Dashboard de vendas | Vendas menos reembolsos e estornos, por dia e por semana, comparada ao período anterior de mesma duração. |
| **SnapshotDashboard** | Dashboard de vendas | Exportação imutável com métricas, tabela de destino, total de registros, hash SHA-256 e versão do esquema. |
| **AvisoReposicao / LoteDisparo / Notificacao** | Avise-me | Inscrição na fila do produto esgotado, registro de cada reposição e aviso enviado por plataforma, e-mail e push com reserva de 30 minutos. |
