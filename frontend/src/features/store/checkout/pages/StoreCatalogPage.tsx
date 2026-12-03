import { useQuery } from '@tanstack/react-query';
import { useEffect } from 'react';
import { Link, useSearchParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { type TipoFiltroCatalogo, useStoreUiStore } from '../../../../stores/storeUiStore';
import { consultaCatalogoLoja } from '../api/storeQueries';
import { ProductCard } from '../components/ProductCard';
import { StoreFilterSidebar } from '../components/StoreFilterSidebar';
import { useUnifiedCart } from '../hooks/useUnifiedCart';
import type { OrdenacaoCatalogo, ProdutoLojaDto } from '../types/store.types';

const ITENS_POR_PAGINA = 12;

export function StoreCatalogPage() {
  const [searchParams] = useSearchParams();
  const termoUrl = searchParams.get('termo') ?? '';
  const tipoUrl = searchParams.get('tipo') ?? '';

  const { quantidadeTotalItens, podeIncluirCarrinho, adicionandoProdutoId, adicionarProduto } =
    useUnifiedCart();

  const termoBuscaCatalogo = useStoreUiStore((s) => s.termoBuscaCatalogo);
  const tipoFiltro = useStoreUiStore((s) => s.tipoFiltro);
  const colecaoFiltro = useStoreUiStore((s) => s.colecaoFiltro);
  const corFiltro = useStoreUiStore((s) => s.corFiltro);
  const raridadeFiltro = useStoreUiStore((s) => s.raridadeFiltro);
  const precoMin = useStoreUiStore((s) => s.precoMin);
  const precoMax = useStoreUiStore((s) => s.precoMax);
  const ordenacaoCatalogo = useStoreUiStore((s) => s.ordenacaoCatalogo);
  const paginaCatalogo = useStoreUiStore((s) => s.paginaCatalogo);

  const definirTermoBuscaCatalogo = useStoreUiStore((s) => s.definirTermoBuscaCatalogo);
  const definirTipoFiltro = useStoreUiStore((s) => s.definirTipoFiltro);
  const definirOrdenacaoCatalogo = useStoreUiStore((s) => s.definirOrdenacaoCatalogo);
  const definirPaginaCatalogo = useStoreUiStore((s) => s.definirPaginaCatalogo);
  const limparFiltrosCatalogo = useStoreUiStore((s) => s.limparFiltrosCatalogo);

  useEffect(() => {
    if (termoUrl) {
      definirTermoBuscaCatalogo(termoUrl);
    }
  }, [termoUrl, definirTermoBuscaCatalogo]);

  useEffect(() => {
    if (
      tipoUrl === 'TODOS' ||
      tipoUrl === 'CARTA_AVULSA' ||
      tipoUrl === 'BOOSTER_BOX' ||
      tipoUrl === 'DECK'
    ) {
      definirTipoFiltro(tipoUrl as TipoFiltroCatalogo);
    }
  }, [tipoUrl, definirTipoFiltro]);

  const catalogoQuery = useQuery({
    ...consultaCatalogoLoja({
      termo: termoBuscaCatalogo,
      tipo: tipoFiltro,
      colecao: colecaoFiltro,
      cor: corFiltro,
      raridade: raridadeFiltro,
      precoMin,
      precoMax,
      ordenacao: ordenacaoCatalogo,
    }),
    placeholderData: (anterior) => anterior,
  });

  const produtos = catalogoQuery.data?.produtos ?? [];
  const filtrosDisponiveis = catalogoQuery.data?.filtrosDisponiveis ?? {
    colecoes: [],
    cores: [],
    raridades: [],
    tipos: [],
  };

  const totalPaginas = Math.max(1, Math.ceil(produtos.length / ITENS_POR_PAGINA));
  const paginaSegura = Math.min(paginaCatalogo, totalPaginas);
  const inicio = (paginaSegura - 1) * ITENS_POR_PAGINA;
  const produtosPaginados = produtos.slice(inicio, inicio + ITENS_POR_PAGINA);

  function aoAdicionar(produto: ProdutoLojaDto) {
    void adicionarProduto(produto, 1);
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
        <Link to="/" className="text-ocean-blue no-underline hover:underline">
          Início
        </Link>{' '}
        / <span className="font-semibold text-deep-navy">Catálogo</span>
      </nav>

      <header className="flex flex-col justify-between gap-space-md rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 sm:flex-row sm:items-center">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2.5">
            <h1 className="font-headline-xl text-headline-xl text-deep-navy">Catálogo de Cartas</h1>
            <span className="rounded-full bg-sky-tint px-3 py-1 font-label-sm text-xs font-bold text-ocean-blue">
              {produtos.length}{' '}
              {produtos.length === 1 ? 'produto encontrado' : 'produtos encontrados'}
            </span>
          </div>
          <p className="font-body-md text-sm text-text-muted">
            Cartas avulsas, Booster Boxes e Starter Decks oficiais de One Piece Card Game com
            avaliações verificadas da comunidade.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Link
            to="/loja/recomendacoes"
            className="inline-flex items-center gap-1.5 rounded-xl bg-surface-container-low px-3.5 py-2 font-label-sm text-xs font-bold text-deep-navy no-underline ring-1 ring-ice-border transition-colors hover:bg-sky-tint hover:text-ocean-blue"
          >
            <Icon nome="auto_awesome" className="text-[16px] text-ocean-blue" />
            <span>Ver Minhas Recomendações</span>
          </Link>

          {quantidadeTotalItens > 0 && (
            <Link
              to="/carrinho"
              className="inline-flex items-center gap-1.5 rounded-xl bg-sky-tint px-3.5 py-2 font-label-sm text-xs font-bold text-ocean-blue no-underline hover:bg-ocean-blue hover:text-pure-white"
            >
              <Icon nome="shopping_bag" className="text-[16px]" />
              <span>Ver Carrinho ({quantidadeTotalItens})</span>
            </Link>
          )}

          <div className="flex items-center gap-2">
            <label
              htmlFor="ordenacao-catalogo-loja"
              className="font-label-sm text-xs font-semibold text-secondary"
            >
              Ordenar por:
            </label>
            <select
              id="ordenacao-catalogo-loja"
              value={ordenacaoCatalogo}
              onChange={(e) => definirOrdenacaoCatalogo(e.target.value as OrdenacaoCatalogo)}
              className="rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-xs font-semibold text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
            >
              <option value="RECENTES">Mais Recentes</option>
              <option value="MENOR_PRECO">Menor Preço</option>
              <option value="MAIOR_PRECO">Maior Preço</option>
              <option value="NOME_AZ">Nome A-Z</option>
            </select>
          </div>
        </div>
      </header>

      <div className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
        <div className="lg:col-span-3">
          <StoreFilterSidebar
            filtrosDisponiveis={filtrosDisponiveis}
            contagemTotal={produtos.length}
          />
        </div>

        <div className="space-y-space-md lg:col-span-9">
          {catalogoQuery.isLoading ? (
            <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 xl:grid-cols-4">
              {Array.from({ length: 4 }).map((_, idx) => (
                <div key={idx} className="h-80 animate-pulse rounded-xl bg-surface-container-low" />
              ))}
            </div>
          ) : produtosPaginados.length === 0 ? (
            <div className="flex flex-col items-center justify-center gap-3 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/60 p-space-xxl text-center">
              <Icon nome="search_off" className="text-[40px] text-secondary" />
              <p className="font-headline-sm text-base text-deep-navy">
                Nenhum produto encontrado para os filtros aplicados.
              </p>
              <button
                type="button"
                onClick={limparFiltrosCatalogo}
                className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-sm font-semibold text-pure-white hover:bg-deep-navy"
              >
                Limpar Filtros
              </button>
            </div>
          ) : (
            <>
              <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 xl:grid-cols-4">
                {produtosPaginados.map((produto) => (
                  <ProductCard
                    key={produto.produtoId}
                    produto={produto}
                    podeIncluirCarrinho={podeIncluirCarrinho}
                    adicionando={adicionandoProdutoId === produto.produtoId}
                    aoAdicionar={aoAdicionar}
                  />
                ))}
              </div>

              {totalPaginas > 1 && (
                <nav
                  aria-label="Paginação do catálogo"
                  className="flex items-center justify-center gap-2 pt-2"
                >
                  <button
                    type="button"
                    disabled={paginaSegura <= 1}
                    onClick={() => definirPaginaCatalogo(paginaSegura - 1)}
                    className="rounded-lg border border-ice-border bg-pure-white px-3 py-1.5 font-label-sm text-xs font-semibold text-deep-navy hover:bg-sky-tint disabled:opacity-40"
                  >
                    Anterior
                  </button>
                  <span className="font-tabular-stat text-xs text-secondary">
                    Página {paginaSegura} de {totalPaginas}
                  </span>
                  <button
                    type="button"
                    disabled={paginaSegura >= totalPaginas}
                    onClick={() => definirPaginaCatalogo(paginaSegura + 1)}
                    className="rounded-lg border border-ice-border bg-pure-white px-3 py-1.5 font-label-sm text-xs font-semibold text-deep-navy hover:bg-sky-tint disabled:opacity-40"
                  >
                    Próxima
                  </button>
                </nav>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
