import { useMemo, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import type { ProdutoLojaDto } from '../../checkout/types/store.types';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';
import { useAdicionarWishlistAoCarrinho, useWishlistPublica } from '../api/wishlistQueries';
import { GiftCheckoutModal } from '../components/GiftCheckoutModal';
import type { FiltroPublicaWishlist, ItemWishlistPublicaDto } from '../types/wishlist.types';

function SharedWishlistSkeleton() {
  return (
    <div className="space-y-space-lg" aria-busy="true" aria-label="Carregando wishlist pública">
      <div className="h-32 animate-pulse rounded-2xl bg-surface-container-low" />
      <div className="grid grid-cols-1 gap-space-lg md:grid-cols-2 lg:grid-cols-3">
        {Array.from({ length: 3 }).map((_, idx) => (
          <div key={idx} className="h-96 animate-pulse rounded-2xl bg-surface-container-low" />
        ))}
      </div>
    </div>
  );
}

function paraProdutoLojaConvidado(item: ItemWishlistPublicaDto): ProdutoLojaDto | null {
  const variante = item.variantesCompativeis.find((v) => v.quantidadeDisponivel > 0);
  if (!variante) {
    return null;
  }
  return {
    produtoId: variante.produtoId,
    cartaId: item.cartaId,
    colecaoId: item.set_id,
    nome: variante.nome,
    tipoProduto: 'CARTA_AVULSA',
    condicao: variante.condicao,
    cor: item.card_color,
    raridade: item.rarity,
    tipoCarta: item.card_type,
    precoAtual: variante.precoAtual,
    pesoGramas: 5,
    ativo: true,
    quantidadeTotal: variante.quantidadeDisponivel,
    quantidadeReservada: 0,
    quantidadeDisponivel: variante.quantidadeDisponivel,
    card_set_id: item.card_set_id,
    card_name: item.card_name,
    set_id: item.set_id,
    set_name: item.set_name,
    rarity: item.rarity,
    card_color: item.card_color,
    card_type: item.card_type,
    card_cost: item.card_cost,
    card_power: item.card_power,
    sub_types: item.sub_types,
    counter_amount: item.counter_amount,
    attribute: item.attribute,
    market_price: item.market_price,
    inventory_price: item.inventory_price,
    card_image_id: item.card_image_id,
    card_image: item.card_image,
  };
}

export function SharedWishlistPage() {
  const { token = '' } = useParams();
  const location = useLocation();
  const navegar = useNavigate();

  const { autenticado, usuario } = useAutenticacao();
  const publicar = useToastStore((s) => s.publicar);

  const filtroPublica = useWishlistUiStore((s) => s.filtroPublica);
  const modalPresenteItemId = useWishlistUiStore((s) => s.modalPresenteItemId);
  const definirFiltroPublica = useWishlistUiStore((s) => s.definirFiltroPublica);
  const abrirModalPresente = useWishlistUiStore((s) => s.abrirModalPresente);
  const fecharModalPresente = useWishlistUiStore((s) => s.fecharModalPresente);

  const [imagensFalhas, definirImagensFalhas] = useState<Record<string, boolean>>({});

  const wishlistQuery = useWishlistPublica(token);
  const adicionarAoCarrinho = useAdicionarWishlistAoCarrinho();

  const wishlist = wishlistQuery.data ?? null;

  const itensFiltrados = useMemo(() => {
    const lista = wishlist?.itens ?? [];
    if (filtroPublica === 'DISPONIVEIS') {
      return lista.filter((item) => item.disponivel);
    }
    if (filtroPublica === 'ESGOTADOS') {
      return lista.filter((item) => !item.disponivel);
    }
    return lista;
  }, [wishlist?.itens, filtroPublica]);

  const itemSelecionadoPresente = useMemo(() => {
    if (!wishlist || !modalPresenteItemId) {
      return null;
    }
    return wishlist.itens.find((i) => i.itemWishlistId === modalPresenteItemId) ?? null;
  }, [wishlist, modalPresenteItemId]);

  async function copiarLinkCompartilhado() {
    if (!wishlist) {
      return;
    }
    const caminho = `/loja/wishlist/publica/${wishlist.tokenPublico}`;
    const url = typeof window !== 'undefined' ? `${window.location.origin}${caminho}` : caminho;
    try {
      if (typeof navigator !== 'undefined' && navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(url);
      }
      publicar('sucesso', 'Link da wishlist compartilhada copiado!');
    } catch {
      publicar('info', `Link público: ${url}`);
    }
  }

  function aoClicarPresentear(item: ItemWishlistPublicaDto) {
    if (!autenticado) {
      const retorno = encodeURIComponent(location.pathname + location.search);
      void navegar(`/login?retorno=${retorno}`);
      return;
    }
    if (wishlist && usuario === wishlist.proprietarioUsuario) {
      publicar(
        'info',
        'Você está visualizando sua própria wishlist pública. Use "Adicionar ao Meu Carrinho" para compra pessoal.',
      );
      return;
    }
    abrirModalPresente(item.itemWishlistId);
  }

  async function aoAdicionarAoMeuCarrinho(item: ItemWishlistPublicaDto) {
    const variante = item.variantesCompativeis.find((v) => v.quantidadeDisponivel > 0);
    if (!variante) {
      return;
    }
    if (!autenticado) {
      const produtoConvidado = paraProdutoLojaConvidado(item);
      if (!produtoConvidado) {
        return;
      }
      const res = useGuestCartStore.getState().adicionarItem(produtoConvidado, 1);
      if (res.ok) {
        publicar('sucesso', 'Carta adicionada ao carrinho!');
      } else {
        publicar('erro', res.erro ?? 'Não foi possível adicionar ao carrinho.');
      }
      return;
    }

    try {
      await adicionarAoCarrinho.mutateAsync({
        produtoId: variante.produtoId,
        quantidade: 1,
      });
    } catch {
      // Erro publicado pelo hook via #tcg-toast.
    }
  }

  if (wishlistQuery.isLoading) {
    return (
      <div className="mx-auto max-w-7xl px-margin py-space-lg md:px-margin-lg">
        <SharedWishlistSkeleton />
      </div>
    );
  }

  if (wishlistQuery.isError || !wishlist) {
    return (
      <div className="mx-auto max-w-3xl px-margin py-space-xxl md:px-margin-lg">
        <section className="flex flex-col items-center rounded-2xl border border-ice-border bg-pure-white p-space-xl text-center shadow-level-1">
          <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-surface-container-low text-ocean-blue">
            <Icon nome="lock" className="text-[30px]" />
          </div>
          <h1 className="font-headline-lg text-xl font-bold text-deep-navy">
            Wishlist Indisponível
          </h1>
          <p className="mt-2 max-w-md font-body-md text-sm text-text-muted">
            Esta wishlist é privada ou teve o link de compartilhamento revogado pelo proprietário.
          </p>
          <Link
            to="/catalogo"
            className="mt-6 inline-flex items-center gap-2 rounded-xl bg-deep-navy px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline transition-colors hover:bg-ocean-blue"
          >
            <Icon nome="storefront" className="text-[18px]" />
            <span>Explorar Catálogo</span>
          </Link>
        </section>
      </div>
    );
  }

  const iniciais = wishlist.proprietarioApelido.slice(0, 2).toUpperCase();
  const disponiveisCount = wishlist.itens.filter((i) => i.disponivel).length;
  const esgotadosCount = wishlist.itens.filter((i) => !i.disponivel).length;

  const filtros: { id: FiltroPublicaWishlist; rotulo: string }[] = [
    { id: 'TODOS', rotulo: `Todos (${wishlist.itens.length})` },
    { id: 'DISPONIVEIS', rotulo: `Disponíveis (${disponiveisCount})` },
    { id: 'ESGOTADOS', rotulo: `Esgotados (${esgotadosCount})` },
  ];

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <header className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 md:flex-row md:items-center">
        <div className="flex items-center gap-4">
          <div className="relative flex h-14 w-14 flex-shrink-0 items-center justify-center rounded-full bg-deep-navy font-headline-md text-lg font-bold text-pure-white">
            <span>{iniciais}</span>
            <span
              className="absolute -right-0.5 -bottom-0.5 flex h-5 w-5 items-center justify-center rounded-full bg-cobalt-accent text-pure-white ring-2 ring-pure-white"
              aria-hidden="true"
            >
              <Icon nome="verified" className="text-[12px]" />
            </span>
          </div>

          <div className="space-y-1">
            <div className="flex flex-wrap items-center gap-2">
              <h1 className="font-headline-lg text-2xl font-bold text-deep-navy">
                @{wishlist.proprietarioApelido}
              </h1>
              <span className="rounded-full bg-sky-tint px-2.5 py-0.5 font-label-sm text-xs font-semibold text-ocean-blue">
                Colecionador Verificado
              </span>
              <span className="rounded-lg bg-surface-container-low px-2.5 py-0.5 font-mono text-xs text-deep-navy">
                Token: {wishlist.tokenPublico}
              </span>
            </div>
            <p className="flex items-center gap-1.5 font-body-sm text-xs text-text-muted">
              <Icon nome="verified_user" className="text-[15px] text-ocean-blue" />
              <span>Wishlist Pública Autenticada • Acesso Somente Leitura</span>
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            void copiarLinkCompartilhado();
          }}
          className="inline-flex flex-shrink-0 items-center justify-center gap-2 rounded-xl bg-deep-navy px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-ocean-blue"
        >
          <Icon nome="share" className="text-[18px]" />
          <span>Compartilhar</span>
        </button>
      </header>

      <div className="flex flex-col justify-between gap-3 rounded-2xl border border-ice-border bg-pure-white px-space-lg py-3.5 shadow-level-1 sm:flex-row sm:items-center">
        <div className="flex flex-wrap items-center gap-3 font-tabular-stat text-xs text-deep-navy">
          <span>Total de Desejos: {wishlist.totalDesejos}</span>
          <span aria-hidden="true">•</span>
          <span className="text-status-positive-text">
            Prontos para Envio: {wishlist.prontosParaPresente}
          </span>
          <span aria-hidden="true">•</span>
          <span className="text-text-muted">
            Aguardando Reposição: {wishlist.aguardandoReposicao}
          </span>
        </div>

        <div className="flex flex-wrap gap-2" role="group" aria-label="Filtrar desejos públicos">
          {filtros.map((f) => {
            const ativo = filtroPublica === f.id;
            return (
              <button
                key={f.id}
                type="button"
                aria-pressed={ativo}
                onClick={() => definirFiltroPublica(f.id)}
                className={`rounded-xl px-3 py-1.5 font-label-sm text-xs font-semibold transition-colors ${
                  ativo
                    ? 'bg-deep-navy text-pure-white'
                    : 'border border-ice-border bg-pure-white text-text-muted hover:bg-surface-container-low'
                }`}
              >
                {f.rotulo}
              </button>
            );
          })}
        </div>
      </div>

      {wishlist.itens.length === 0 ? (
        <section className="rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low p-10 text-center">
          <p className="font-body-md text-sm text-text-muted">
            Esta wishlist pública ainda não possui cartas cadastradas.
          </p>
        </section>
      ) : (
        <section
          aria-label="Itens disponíveis para presente"
          className="grid grid-cols-1 gap-space-lg md:grid-cols-2 lg:grid-cols-3"
        >
          {itensFiltrados.map((item) => {
            const imgFalhou = Boolean(imagensFalhas[item.itemWishlistId]);
            const variantePrincipal = item.variantesCompativeis.find(
              (v) => v.quantidadeDisponivel > 0,
            );
            const atenuado = !item.podePresentear;

            return (
              <article
                key={item.itemWishlistId}
                className="flex flex-col justify-between overflow-hidden rounded-2xl border border-ice-border bg-pure-white shadow-level-1 transition-shadow hover:shadow-level-2"
              >
                <div>
                  <div className="relative aspect-[2.5/3.5] w-full overflow-hidden bg-deep-navy">
                    {item.card_image && !imgFalhou ? (
                      <img
                        src={item.card_image}
                        alt={item.card_name}
                        onError={() =>
                          definirImagensFalhas((prev) => ({
                            ...prev,
                            [item.itemWishlistId]: true,
                          }))
                        }
                        className={`h-full w-full object-cover ${
                          atenuado ? 'opacity-60 grayscale-[35%]' : ''
                        }`}
                      />
                    ) : (
                      <CardFallbackIllustration codigo={item.card_set_id} nome={item.card_name} />
                    )}

                    <span className="absolute top-3 left-3 rounded bg-deep-navy/95 px-2 py-0.5 font-label-sm text-xs font-bold text-pure-white uppercase">
                      {item.rarity}
                    </span>

                    <span
                      className={`absolute top-3 right-3 rounded-full px-2.5 py-0.5 font-label-sm text-xs font-semibold ${
                        item.disponivel
                          ? 'bg-sky-tint text-ocean-blue'
                          : 'bg-surface-container text-text-muted'
                      }`}
                    >
                      {item.disponivel ? item.condicaoDesejada : 'Esgotado no Catálogo'}
                    </span>

                    <span className="absolute bottom-3 left-3 rounded-lg bg-deep-navy/85 px-2.5 py-1 font-label-sm text-[11px] font-medium text-pure-white">
                      {item.card_color} • {item.set_name}
                    </span>
                  </div>

                  <div className="space-y-2 p-space-md">
                    <div className="flex items-start justify-between gap-2">
                      <h2 className="font-headline-sm text-base font-semibold text-deep-navy">
                        {item.card_name}
                      </h2>
                      <span className="flex-shrink-0 font-tabular-stat text-xs text-text-muted">
                        {item.card_set_id}
                      </span>
                    </div>

                    <p className="font-body-sm text-xs text-text-muted">
                      Custo {item.card_cost} • Poder {item.card_power} • {item.sub_types}
                    </p>

                    <p className="rounded-lg bg-surface-container-low px-2.5 py-1.5 font-tabular-stat text-xs text-deep-navy">
                      Restante para presentear: {item.quantidadeRestante} de{' '}
                      {item.quantidadeDesejada}
                    </p>

                    <div className="flex items-baseline justify-between pt-1">
                      <span className="font-body-sm text-xs text-text-muted">
                        {item.disponivel ? 'Menor Cotação TCGHub' : 'Preço Médio Registrado'}
                      </span>
                      <span className="font-tabular-price text-lg font-bold text-deep-navy">
                        {formatarMoedaBrl(
                          item.disponivel && item.menorPrecoCompativel !== null
                            ? item.menorPrecoCompativel
                            : item.market_price,
                        )}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="space-y-2 border-t border-ice-border p-space-md">
                  {item.podePresentear ? (
                    <button
                      type="button"
                      onClick={() => aoClicarPresentear(item)}
                      className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-ocean-blue px-4 py-2.5 font-label-md text-sm font-semibold text-pure-white transition-colors hover:bg-deep-navy"
                    >
                      <Icon nome="redeem" className="text-[18px]" />
                      <span>Comprar para @{wishlist.proprietarioApelido}</span>
                    </button>
                  ) : (
                    <button
                      type="button"
                      disabled
                      className="inline-flex w-full cursor-not-allowed items-center justify-center gap-2 rounded-xl bg-surface-container px-4 py-2.5 font-label-md text-sm font-semibold text-outline"
                    >
                      <Icon nome="block" className="text-[17px]" />
                      <span>
                        {item.disponivel && item.quantidadeRestante === 0
                          ? 'Meta já atendida'
                          : 'Indisponível no Momento'}
                      </span>
                    </button>
                  )}

                  {item.disponivel && variantePrincipal && (
                    <button
                      type="button"
                      disabled={
                        adicionarAoCarrinho.isPending &&
                        adicionarAoCarrinho.variables?.produtoId === variantePrincipal.produtoId
                      }
                      onClick={() => {
                        void aoAdicionarAoMeuCarrinho(item);
                      }}
                      className="inline-flex w-full items-center justify-center rounded-xl border border-ice-border bg-pure-white px-4 py-2 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-surface-container-low disabled:opacity-50"
                    >
                      Adicionar ao Meu Carrinho
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </section>
      )}

      <section className="flex flex-col justify-between gap-3 rounded-xl border border-ice-border bg-surface-container-low p-space-md sm:flex-row sm:items-center">
        <div className="flex items-start gap-3">
          <Icon nome="verified_user" className="mt-0.5 flex-shrink-0 text-[22px] text-ocean-blue" />
          <div className="space-y-1">
            <h2 className="font-headline-sm text-sm font-semibold text-deep-navy">
              Compra Protegida por Token Seguro
            </h2>
            <p className="font-body-sm text-xs leading-relaxed text-text-muted">
              Ao comprar um presente nesta wishlist, a entrega é roteada diretamente pela etiqueta
              autenticada do token <code className="font-mono">{wishlist.tokenPublico}</code>,
              mantendo logradouro, número, complemento e CEP do destinatário 100% ocultos em todas
              as etapas.
            </p>
          </div>
        </div>
        <span className="inline-flex flex-shrink-0 items-center gap-1.5 rounded-full bg-pure-white px-3 py-1.5 font-label-sm text-xs font-semibold text-deep-navy shadow-xs">
          <Icon nome="lock" className="text-[15px] text-ocean-blue" />
          <span>Privacidade 100% Preservada</span>
        </span>
      </section>

      <GiftCheckoutModal
        aberto={itemSelecionadoPresente !== null}
        token={wishlist.tokenPublico}
        proprietarioApelido={wishlist.proprietarioApelido}
        destinatarioPossuiEnderecoValido={wishlist.destinatarioPossuiEnderecoValido}
        item={itemSelecionadoPresente}
        onFechar={fecharModalPresente}
      />
    </div>
  );
}
