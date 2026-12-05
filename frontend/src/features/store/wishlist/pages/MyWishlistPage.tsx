import { useMemo } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import {
  useAdicionarWishlistAoCarrinho,
  useAlterarItemWishlist,
  useDesabilitarCompartilhamentoWishlist,
  useExcluirItemWishlist,
  useHabilitarCompartilhamentoWishlist,
  useMinhaWishlist,
  useRotacionarTokenWishlist,
} from '../api/wishlistQueries';
import { AddWishlistCardModal } from '../components/AddWishlistCardModal';
import { WishlistAlertsDrawer } from '../components/WishlistAlertsDrawer';
import { WishlistCardItem } from '../components/WishlistCardItem';
import { WishlistSharingBar } from '../components/WishlistSharingBar';
import type {
  FiltroDisponibilidadeWishlist,
  ItemWishlistDto,
  OrdenacaoWishlist,
} from '../types/wishlist.types';

function precoParaOrdenacao(item: ItemWishlistDto): number {
  return item.menorPrecoCompativel ?? item.market_price;
}

export function MyWishlistPage() {
  const { data: wishlist } = useMinhaWishlist();
  const { autorizacoesDe } = useAutenticacao();

  const filtroDisponibilidade = useWishlistUiStore((s) => s.filtroDisponibilidade);
  const ordenacao = useWishlistUiStore((s) => s.ordenacao);
  const gavetaAlertasAberta = useWishlistUiStore((s) => s.gavetaAlertasAberta);
  const bannerFeedback = useWishlistUiStore((s) => s.bannerFeedback);
  const itemRecemAdicionadoId = useWishlistUiStore((s) => s.itemRecemAdicionadoId);

  const definirFiltroDisponibilidade = useWishlistUiStore((s) => s.definirFiltroDisponibilidade);
  const definirOrdenacao = useWishlistUiStore((s) => s.definirOrdenacao);
  const abrirModalAdicionar = useWishlistUiStore((s) => s.abrirModalAdicionar);
  const abrirModalEdicao = useWishlistUiStore((s) => s.abrirModalEdicao);
  const abrirGavetaAlertas = useWishlistUiStore((s) => s.abrirGavetaAlertas);
  const fecharGavetaAlertas = useWishlistUiStore((s) => s.fecharGavetaAlertas);
  const limparBannerFeedback = useWishlistUiStore((s) => s.limparBannerFeedback);

  const permWishlist = autorizacoesDe('wishlist');
  const podeIncluir = permWishlist?.incluir !== false;
  const podeAlterar = permWishlist?.alterar !== false;
  const podeExcluir = permWishlist?.excluir !== false;
  const podeIncluirCarrinho = autorizacoesDe('carrinho')?.incluir !== false;

  const excluirItem = useExcluirItemWishlist();
  const alterarItem = useAlterarItemWishlist();
  const habilitarCompartilhamento = useHabilitarCompartilhamentoWishlist();
  const desabilitarCompartilhamento = useDesabilitarCompartilhamentoWishlist();
  const rotacionarToken = useRotacionarTokenWishlist();
  const adicionarAoCarrinho = useAdicionarWishlistAoCarrinho();

  const carregandoCompartilhamento =
    habilitarCompartilhamento.isPending ||
    desabilitarCompartilhamento.isPending ||
    rotacionarToken.isPending;

  const contadores = useMemo(() => {
    const todos = wishlist.itens.length;
    const emEstoque = wishlist.itens.filter((item) => item.disponivel).length;
    const esgotados = wishlist.itens.filter((item) => !item.disponivel).length;
    const comAlerta = wishlist.itens.filter(
      (item) => item.alertaPrecoAtivo || item.alertaEstoqueAtivo,
    ).length;
    return { todos, emEstoque, esgotados, comAlerta };
  }, [wishlist.itens]);

  const itensFiltradosEOrdenados = useMemo(() => {
    const filtrados = wishlist.itens.filter((item) => {
      switch (filtroDisponibilidade) {
        case 'EM_ESTOQUE':
          return item.disponivel;
        case 'ESGOTADOS':
          return !item.disponivel;
        case 'COM_ALERTA':
          return item.alertaPrecoAtivo || item.alertaEstoqueAtivo;
        default:
          return true;
      }
    });

    return [...filtrados].sort((a, b) => {
      if (ordenacao === 'RECENTES') {
        if (itemRecemAdicionadoId) {
          if (a.itemWishlistId === itemRecemAdicionadoId) {
            return -1;
          }
          if (b.itemWishlistId === itemRecemAdicionadoId) {
            return 1;
          }
        }
        return new Date(b.criadoEm).getTime() - new Date(a.criadoEm).getTime();
      }
      if (ordenacao === 'MENOR_PRECO') {
        return precoParaOrdenacao(a) - precoParaOrdenacao(b);
      }
      if (ordenacao === 'MAIOR_PRECO') {
        return precoParaOrdenacao(b) - precoParaOrdenacao(a);
      }
      return a.card_name.localeCompare(b.card_name, 'pt-BR');
    });
  }, [wishlist.itens, filtroDisponibilidade, ordenacao, itemRecemAdicionadoId]);

  const filtros: { id: FiltroDisponibilidadeWishlist; rotulo: string }[] = [
    { id: 'TODOS', rotulo: `Todos (${contadores.todos})` },
    { id: 'EM_ESTOQUE', rotulo: `Em Estoque (${contadores.emEstoque})` },
    { id: 'ESGOTADOS', rotulo: `Esgotados (${contadores.esgotados})` },
    { id: 'COM_ALERTA', rotulo: `Com Alerta Ativo (${contadores.comAlerta})` },
  ];

  async function aoAlternarAlertaEstoque(item: ItemWishlistDto) {
    try {
      await alterarItem.mutateAsync({
        itemId: item.itemWishlistId,
        entrada: {
          quantidadeDesejada: item.quantidadeDesejada,
          precoAlvo: item.precoAlvo,
          alertaPrecoAtivo: item.alertaPrecoAtivo,
          alertaEstoqueAtivo: !item.alertaEstoqueAtivo,
        },
      });
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  async function aoAdicionarAoCarrinho(item: ItemWishlistDto) {
    if (!item.produtoSugeridoId) {
      return;
    }
    try {
      await adicionarAoCarrinho.mutateAsync({
        produtoId: item.produtoSugeridoId,
        quantidade: 1,
      });
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  async function aoExcluirItem(item: ItemWishlistDto) {
    try {
      await excluirItem.mutateAsync(item.itemWishlistId);
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
        <Link to="/" className="text-ocean-blue no-underline hover:underline">
          Início
        </Link>{' '}
        /{' '}
        <Link to="/catalogo" className="text-ocean-blue no-underline hover:underline">
          Catálogo
        </Link>{' '}
        / <span className="font-semibold text-deep-navy">Minha Wishlist</span>
      </nav>

      {bannerFeedback && (
        <div
          role="status"
          className="flex items-center justify-between gap-3 rounded-xl border border-sky-tint bg-status-positive-bg p-space-md text-status-positive-text"
        >
          <div className="flex items-center gap-2.5">
            <Icon nome="check_circle" className="flex-shrink-0 text-[20px]" />
            <span className="font-body-md text-sm font-medium">{bannerFeedback}</span>
          </div>
          <button
            type="button"
            aria-label="Fechar aviso"
            onClick={limparBannerFeedback}
            className="rounded-lg p-1 transition-colors hover:bg-sky-tint"
          >
            <Icon nome="close" className="text-[18px]" />
          </button>
        </div>
      )}

      <header className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 xl:flex-row xl:items-center">
        <div className="space-y-1">
          <div className="flex items-center gap-2.5">
            <Icon nome="bookmark" className="text-[28px] text-ocean-blue" preenchido />
            <h1 className="font-headline-xl text-headline-xl text-deep-navy">Minha Wishlist</h1>
          </div>
          <p className="font-tabular-stat text-sm text-text-muted">
            {wishlist.totalItens}{' '}
            {wishlist.totalItens === 1
              ? 'item monitorado em tempo real'
              : 'itens monitorados em tempo real'}{' '}
            • {wishlist.totalAlertasAtivos}{' '}
            {wishlist.totalAlertasAtivos === 1
              ? 'alerta de preço configurado'
              : 'alertas configurados'}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <WishlistSharingBar
            publica={wishlist.publica}
            tokenPublico={wishlist.tokenPublico}
            totalNotificacoesNaoLidas={wishlist.totalNotificacoesNaoLidas}
            podeAlterar={podeAlterar}
            carregandoAcao={carregandoCompartilhamento}
            onHabilitar={() => {
              void habilitarCompartilhamento.mutateAsync();
            }}
            onDesabilitar={() => {
              void desabilitarCompartilhamento.mutateAsync();
            }}
            onRotacionar={() => {
              void rotacionarToken.mutateAsync();
            }}
            onAbrirAlertas={abrirGavetaAlertas}
          />

          {podeIncluir && (
            <button
              type="button"
              onClick={() => abrirModalAdicionar()}
              className="inline-flex items-center justify-center gap-2 rounded-xl bg-deep-navy px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white shadow-sm transition-colors hover:bg-ocean-blue"
            >
              <Icon nome="add_circle" className="text-[18px]" />
              <span>+ Adicionar Carta à Wishlist</span>
            </button>
          )}
        </div>
      </header>

      {!wishlist.possuiEnderecoEntrega && wishlist.totalItens > 0 && (
        <div
          role="note"
          className="flex flex-col justify-between gap-2 rounded-xl border border-steel-border bg-status-warning-bg px-4 py-3 text-xs text-status-warning-text sm:flex-row sm:items-center"
        >
          <div className="flex items-start gap-2">
            <Icon nome="location_off" className="mt-0.5 flex-shrink-0 text-[18px]" />
            <span>
              Você ainda não possui endereço de entrega cadastrado. Para que amigos possam enviar
              presentes pela sua wishlist pública, cadastre um endereço no checkout.
            </span>
          </div>
          <Link
            to="/loja/checkout"
            className="flex-shrink-0 font-label-sm font-semibold text-ocean-blue underline"
          >
            Cadastrar Endereço
          </Link>
        </div>
      )}

      {wishlist.itens.length > 0 && (
        <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
          <div className="flex flex-wrap gap-2" role="group" aria-label="Filtrar itens da wishlist">
            {filtros.map((filtro) => {
              const ativo = filtroDisponibilidade === filtro.id;
              return (
                <button
                  key={filtro.id}
                  type="button"
                  aria-pressed={ativo}
                  onClick={() => definirFiltroDisponibilidade(filtro.id)}
                  className={`rounded-xl px-3.5 py-2 font-label-sm text-xs font-semibold transition-colors ${
                    ativo
                      ? 'bg-deep-navy text-pure-white shadow-sm'
                      : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low hover:text-deep-navy'
                  }`}
                >
                  {filtro.rotulo}
                </button>
              );
            })}
          </div>

          <div className="flex items-center gap-2">
            <label
              htmlFor="wishlist-ordenacao"
              className="font-label-sm text-xs font-semibold text-text-muted"
            >
              Ordenar:
            </label>
            <select
              id="wishlist-ordenacao"
              value={ordenacao}
              onChange={(evento) => definirOrdenacao(evento.target.value as OrdenacaoWishlist)}
              className="rounded-xl border border-ice-border bg-pure-white px-3 py-2 font-label-sm text-xs font-semibold text-deep-navy focus:border-ocean-blue focus:outline-none"
            >
              <option value="RECENTES">Recentes</option>
              <option value="MENOR_PRECO">Menor Preço</option>
              <option value="MAIOR_PRECO">Maior Preço</option>
              <option value="NOME_AZ">Nome A-Z</option>
            </select>
          </div>
        </div>
      )}

      {wishlist.itens.length === 0 ? (
        <section className="flex flex-col items-center justify-center rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/60 px-6 py-14 text-center">
          <div className="mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-sky-tint text-ocean-blue">
            <Icon nome="bookmark_add" className="text-[30px]" />
          </div>
          <h2 className="font-headline-md text-lg font-semibold text-deep-navy">
            Sua wishlist ainda está vazia
          </h2>
          <p className="mt-1 max-w-md font-body-md text-sm text-text-muted">
            Adicione cartas para acompanhar cotações, receber alertas de preço/reposição e
            compartilhar com amigos.
          </p>
          {podeIncluir && (
            <button
              type="button"
              onClick={() => abrirModalAdicionar()}
              className="mt-5 inline-flex items-center gap-2 rounded-xl bg-deep-navy px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-ocean-blue"
            >
              <Icon nome="add_circle" className="text-[18px]" />
              <span>+ Adicionar Carta à Wishlist</span>
            </button>
          )}
        </section>
      ) : itensFiltradosEOrdenados.length === 0 ? (
        <section className="rounded-2xl border border-dashed border-steel-border bg-surface-container-low p-8 text-center">
          <p className="font-body-md text-sm text-text-muted">
            Nenhum item da wishlist corresponde ao filtro selecionado.
          </p>
          <button
            type="button"
            onClick={() => definirFiltroDisponibilidade('TODOS')}
            className="mt-3 rounded-lg bg-ocean-blue px-4 py-2 font-label-sm text-xs font-semibold text-pure-white hover:bg-deep-navy"
          >
            Mostrar Todos
          </button>
        </section>
      ) : (
        <section
          aria-label="Cartas da wishlist"
          className="grid grid-cols-1 gap-space-md md:grid-cols-2 lg:grid-cols-3"
        >
          {itensFiltradosEOrdenados.map((item) => (
            <WishlistCardItem
              key={item.itemWishlistId}
              item={item}
              recemAdicionado={itemRecemAdicionadoId === item.itemWishlistId}
              podeAlterar={podeAlterar}
              podeExcluir={podeExcluir}
              podeIncluirCarrinho={podeIncluirCarrinho}
              removendo={excluirItem.isPending && excluirItem.variables === item.itemWishlistId}
              atualizandoAlerta={
                alterarItem.isPending && alterarItem.variables?.itemId === item.itemWishlistId
              }
              adicionandoCarrinho={
                adicionarAoCarrinho.isPending &&
                adicionarAoCarrinho.variables?.produtoId === item.produtoSugeridoId
              }
              onEditar={(alvo) => abrirModalEdicao(alvo.itemWishlistId)}
              onExcluir={(alvo) => {
                void aoExcluirItem(alvo);
              }}
              onAlternarAlertaEstoque={(alvo) => {
                void aoAlternarAlertaEstoque(alvo);
              }}
              onAdicionarAoCarrinho={(alvo) => {
                void aoAdicionarAoCarrinho(alvo);
              }}
            />
          ))}
        </section>
      )}

      <section className="flex items-start gap-3 rounded-xl border border-ice-border bg-surface-container-low p-space-md">
        <Icon nome="verified_user" className="mt-0.5 flex-shrink-0 text-[22px] text-ocean-blue" />
        <div className="space-y-1">
          <h2 className="font-headline-sm text-sm font-semibold text-deep-navy">
            Diretriz Operacional da Wishlist
          </h2>
          <p className="font-body-sm text-xs leading-relaxed text-text-muted">
            Sua wishlist é privada por padrão. Ao ativar o link público, amigos podem comprar
            presentes pelo checkout seguro do TCGHub sem jamais visualizar seu endereço completo.
            Alertas de preço e reposição disparam automaticamente nas transições de mercado.
          </p>
        </div>
      </section>

      <AddWishlistCardModal itensAtuais={wishlist.itens} />

      <WishlistAlertsDrawer
        aberto={gavetaAlertasAberta}
        itens={wishlist.itens}
        onFechar={fecharGavetaAlertas}
      />
    </div>
  );
}
