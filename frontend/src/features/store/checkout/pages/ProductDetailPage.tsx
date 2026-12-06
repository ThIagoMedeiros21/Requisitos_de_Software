import { useSuspenseQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useAutenticacao } from '../../../auth/api/authApi';
import { AviseMeButton } from '../../../aviseme/components/AviseMeButton';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import { CardReviewsSection } from '../../../community/reviews/components/CardReviewsSection';
import { useMinhaWishlistOpcional } from '../../wishlist/api/wishlistQueries';
import { AddWishlistCardModal } from '../../wishlist/components/AddWishlistCardModal';
import { consultaProdutoLoja } from '../api/storeQueries';
import { ProductVariantsSelector } from '../components/ProductVariantsSelector';
import { ShippingSimulatorCard } from '../components/ShippingSimulatorCard';
import { useUnifiedCart } from '../hooks/useUnifiedCart';
import { formatarMoedaBrl } from '../utils/storeFormatters';

export function ProductDetailPage() {
  const { produtoId } = useParams();
  const navegar = useNavigate();
  const { pathname } = useLocation();
  const { autenticado, autorizacoesDe } = useAutenticacao();
  const { podeIncluirCarrinho, adicionando, adicionarProduto } = useUnifiedCart();

  const { data: produto } = useSuspenseQuery(consultaProdutoLoja(produtoId!));

  const [quantidadeTexto, definirQuantidadeTexto] = useState('1');
  const [erroQuantidade, definirErroQuantidade] = useState<string | null>(null);
  const [imagemFalhou, definirImagemFalhou] = useState(false);
  const [modalWishlistAberto, definirModalWishlistAberto] = useState(false);

  const podeIncluirWishlist = !autenticado || autorizacoesDe('wishlist')?.incluir !== false;
  const podeConsultarWishlist = Boolean(autorizacoesDe('wishlist')?.buscar);
  const { data: minhaWishlist } = useMinhaWishlistOpcional(
    modalWishlistAberto && autenticado && podeConsultarWishlist,
  );

  useEffect(() => {
    definirImagemFalhou(false);
    definirQuantidadeTexto('1');
    definirErroQuantidade(null);
    definirModalWishlistAberto(false);
  }, [produto.produtoId]);

  const esgotado = produto.quantidadeDisponivel <= 0;
  const quantidadeNumerica = Number(quantidadeTexto);
  const quantidadeSimulacao =
    Number.isInteger(quantidadeNumerica) && quantidadeNumerica > 0 ? quantidadeNumerica : 1;
  const media = produto.mediaAvaliacao ?? 0;
  const quantidadeAvaliacoes = produto.quantidadeAvaliacoes ?? 0;

  function ajustarQuantidade(delta: number) {
    const atual = Number.isInteger(quantidadeNumerica) ? quantidadeNumerica : 1;
    const proximo = Math.max(1, atual + delta);
    definirQuantidadeTexto(String(proximo));
    definirErroQuantidade(null);
  }

  async function aoAdicionarAoCarrinho() {
    const qtd = Number(quantidadeTexto.trim());
    if (!quantidadeTexto.trim() || !Number.isInteger(qtd) || qtd <= 0) {
      definirErroQuantidade('A quantidade deve ser um número inteiro positivo.');
      return;
    }
    if (qtd > produto.quantidadeDisponivel) {
      definirErroQuantidade(
        `Quantidade solicitada (${qtd}) excede o estoque disponível (${produto.quantidadeDisponivel}).`,
      );
      return;
    }
    definirErroQuantidade(null);
    await adicionarProduto(produto, qtd);
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
          <Link to="/" className="text-ocean-blue no-underline hover:underline">
            Início
          </Link>{' '}
          /{' '}
          <Link to="/catalogo" className="text-ocean-blue no-underline hover:underline">
            Catálogo
          </Link>{' '}
          /{' '}
          <span className="font-semibold text-deep-navy">
            {produto.card_set_id} — {produto.card_name}
          </span>
        </nav>

        <Link
          to="/catalogo"
          className="inline-flex items-center gap-1 font-label-sm text-xs font-semibold text-ocean-blue no-underline hover:text-deep-navy"
        >
          <Icon nome="arrow_back" className="text-[16px]" />
          <span>Voltar para o Catálogo</span>
        </Link>
      </div>

      <section className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
        <div className="flex flex-col items-center justify-center gap-4 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 lg:col-span-5">
          <div className="relative aspect-[2.5/3.5] w-full max-w-xs overflow-hidden rounded-xl bg-deep-navy shadow-md">
            {produto.card_image && !imagemFalhou ? (
              <img
                src={produto.card_image}
                alt={produto.nome}
                onError={() => definirImagemFalhou(true)}
                className="h-full w-full object-cover"
              />
            ) : (
              <CardFallbackIllustration codigo={produto.card_set_id} nome={produto.nome} />
            )}

            <span className="absolute top-3 left-3 rounded bg-deep-navy/95 px-2.5 py-0.5 font-label-sm text-xs font-bold text-pure-white uppercase shadow-sm">
              {produto.rarity}
            </span>
            {produto.condicao && (
              <span className="absolute top-3 right-3 rounded bg-pure-white/95 px-2.5 py-0.5 font-label-sm text-xs font-semibold text-ocean-blue shadow-sm">
                {produto.condicao}
              </span>
            )}
          </div>

          <div className="flex w-full max-w-xs items-center justify-between text-xs text-text-muted">
            <span>
              {produto.set_id} • {produto.set_name}
            </span>
            <span className="font-mono font-semibold text-deep-navy">{produto.produtoId}</span>
          </div>
        </div>

        <div className="space-y-5 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 lg:col-span-7">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="rounded bg-sky-tint px-2.5 py-0.5 font-mono text-xs font-bold text-ocean-blue">
                {produto.card_set_id} • One Piece Card Game
              </span>
              <a
                href="#avaliacoes-comunidade"
                className="inline-flex items-center gap-1 rounded-full bg-surface-container-low px-3 py-1 font-tabular-stat text-xs font-bold text-deep-navy no-underline transition-colors hover:bg-sky-tint"
              >
                <Icon nome="star" preenchido className="text-[15px] text-ocean-blue" />
                <span>{media.toFixed(1)}</span>
                <span className="font-body-sm font-normal text-text-muted">
                  ({quantidadeAvaliacoes})
                </span>
              </a>
            </div>

            <h1 className="font-headline-xl text-headline-xl text-deep-navy">{produto.nome}</h1>
          </div>

          <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                TIPO
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {produto.card_type || '—'}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                COR
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {produto.cor ?? produto.card_color}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                PODER
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {produto.card_power || '—'}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                CUSTO
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {produto.card_cost || '—'}
              </span>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-4 font-body-sm text-xs text-text-muted">
            <span>
              Atributo: <strong className="text-deep-navy">{produto.attribute || '—'}</strong>
            </span>
            <span>
              Subtipo: <strong className="text-deep-navy">{produto.sub_types || '—'}</strong>
            </span>
            <span>
              Peso unitário:{' '}
              <strong className="font-tabular-stat text-deep-navy">{produto.pesoGramas}g</strong>
            </span>
          </div>

          <ProductVariantsSelector
            variantes={produto.variantes}
            produtoAtualId={produto.produtoId}
            aoSelecionarVariante={(varianteId) =>
              navegar(`/catalogo/${encodeURIComponent(varianteId)}`)
            }
          />

          <div className="space-y-4 rounded-xl border border-ice-border bg-surface-container-low/60 p-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <span className="block font-label-sm text-xs font-semibold tracking-wider text-secondary uppercase">
                  Valor Unitário
                </span>
                <p className="font-display-lg text-3xl font-extrabold text-deep-navy tabular-nums">
                  {formatarMoedaBrl(produto.precoAtual)}
                </p>
                <p className="font-body-sm text-xs font-semibold text-status-positive-text">
                  5% de desconto à vista no PIX
                </p>
              </div>

              <div className="text-right">
                {esgotado ? (
                  <span className="inline-flex items-center gap-1 rounded-full bg-error-container px-3 py-1 font-label-sm text-xs font-bold text-on-error-container">
                    Esgotado
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-status-positive-bg px-3 py-1 font-label-sm text-xs font-bold text-status-positive-text">
                    <span className="h-2 w-2 rounded-full bg-cobalt-accent" />
                    <span>{produto.quantidadeDisponivel} unidades em estoque</span>
                  </span>
                )}
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              <div className="flex items-center rounded-xl bg-pure-white ring-1 ring-steel-border">
                <button
                  type="button"
                  disabled={esgotado}
                  aria-label="Diminuir quantidade"
                  onClick={() => ajustarQuantidade(-1)}
                  className="flex h-10 w-9 items-center justify-center text-secondary hover:text-deep-navy disabled:opacity-40"
                >
                  <Icon nome="remove" className="text-[18px]" />
                </button>
                <input
                  type="number"
                  aria-label="Quantidade para compra"
                  value={quantidadeTexto}
                  onChange={(e) => {
                    definirQuantidadeTexto(e.target.value);
                    definirErroQuantidade(null);
                  }}
                  className="w-14 bg-transparent text-center font-tabular-stat text-sm font-bold text-deep-navy outline-none"
                />
                <button
                  type="button"
                  disabled={esgotado}
                  aria-label="Aumentar quantidade"
                  onClick={() => ajustarQuantidade(1)}
                  className="flex h-10 w-9 items-center justify-center text-secondary hover:text-deep-navy disabled:opacity-40"
                >
                  <Icon nome="add" className="text-[18px]" />
                </button>
              </div>

              <button
                type="button"
                disabled={esgotado || !podeIncluirCarrinho || adicionando}
                onClick={aoAdicionarAoCarrinho}
                className="inline-flex flex-1 items-center justify-center gap-2 rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-bold text-pure-white shadow-sm transition-colors hover:bg-deep-navy disabled:cursor-not-allowed disabled:opacity-50"
              >
                <Icon nome="add_shopping_cart" className="text-[18px]" />
                <span>
                  {esgotado
                    ? 'Produto Esgotado'
                    : adicionando
                      ? 'Adicionando...'
                      : 'Adicionar ao Carrinho'}
                </span>
              </button>

              {produto.cartaId && podeIncluirWishlist && (
                <button
                  type="button"
                  onClick={() => {
                    if (!autenticado) {
                      void navegar(`/login?retorno=${encodeURIComponent(pathname)}`);
                      return;
                    }
                    definirModalWishlistAberto(true);
                  }}
                  className="inline-flex items-center justify-center gap-1.5 rounded-xl border border-ocean-blue/30 bg-sky-tint px-4 py-2.5 font-label-md text-sm font-semibold text-ocean-blue transition-colors hover:bg-ocean-blue hover:text-pure-white"
                >
                  <Icon nome="bookmark_add" className="text-[18px]" />
                  <span>Adicionar à Wishlist</span>
                </button>
              )}
            </div>

            {esgotado && <AviseMeButton sku={produto.produtoId} nome={produto.nome} />}

            {erroQuantidade && (
              <p
                role="alert"
                className="rounded-lg bg-error-container px-3 py-2 font-body-sm text-xs font-semibold text-on-error-container"
              >
                {erroQuantidade}
              </p>
            )}
          </div>

          <ShippingSimulatorCard
            modo="simulacao"
            produtoId={produto.produtoId}
            quantidade={quantidadeSimulacao}
            pesoTotalGramas={produto.pesoGramas * quantidadeSimulacao}
          />
        </div>
      </section>

      {(produto.cartaId || produto.card_set_id) && (
        <CardReviewsSection produtoCodigo={produto.cartaId ?? produto.card_set_id} />
      )}

      {produto.cartaId && (
        <AddWishlistCardModal
          aberto={modalWishlistAberto}
          cartaInicial={produto.cartaId}
          condicaoInicial={produto.condicao ?? 'Near Mint'}
          itensAtuais={minhaWishlist?.itens ?? []}
          onFechar={() => definirModalWishlistAberto(false)}
        />
      )}
    </div>
  );
}
