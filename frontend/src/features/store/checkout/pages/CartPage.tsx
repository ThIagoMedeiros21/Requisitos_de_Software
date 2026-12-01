import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { CartItemsList } from '../components/CartItemsList';
import { OrderSummaryCard } from '../components/OrderSummaryCard';
import { ShippingSimulatorCard } from '../components/ShippingSimulatorCard';
import { useUnifiedCart } from '../hooks/useUnifiedCart';
import type { ModalidadeFrete } from '../types/store.types';

export function CartPage() {
  const navegar = useNavigate();
  const { autenticado, carrinho, mutacaoPendente, alterarQuantidade, removerItem } =
    useUnifiedCart();

  const modalidadeFrete = useStoreUiStore((s) => s.modalidadeFrete);
  const metodoPagamento = useStoreUiStore((s) => s.metodoPagamento);
  const definirModalidadeFrete = useStoreUiStore((s) => s.definirModalidadeFrete);
  const definirMetodoPagamento = useStoreUiStore((s) => s.definirMetodoPagamento);

  const [valoresFretePorModalidade, definirValoresFretePorModalidade] = useState<
    Record<string, number>
  >({});

  const valorFreteAtual = valoresFretePorModalidade[modalidadeFrete] ?? null;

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
        / <span className="font-semibold text-deep-navy">Carrinho de Compras</span>
      </nav>

      <header className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-headline-xl text-headline-xl text-deep-navy">Meu Carrinho</h1>
          <p className="font-body-md text-sm text-text-muted">
            {carrinho.quantidadeTotalItens}{' '}
            {carrinho.quantidadeTotalItens === 1 ? 'item selecionado' : 'itens selecionados'} • Peso
            total: <strong className="font-tabular-stat">{carrinho.pesoTotalGramas}g</strong>
          </p>
        </div>

        <Link
          to="/catalogo"
          className="inline-flex items-center gap-1.5 font-label-sm text-xs font-semibold text-ocean-blue no-underline hover:text-deep-navy"
        >
          <Icon nome="arrow_back" className="text-[16px]" />
          <span>Continuar Comprando no Catálogo</span>
        </Link>
      </header>

      {!autenticado && carrinho.itens.length > 0 && (
        <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-sky-tint bg-status-positive-bg px-4 py-3 font-body-sm text-sm text-deep-navy">
          <div className="flex items-center gap-2">
            <Icon nome="info" className="text-[18px] text-ocean-blue" />
            <span>
              Você está montando seu carrinho como visitante. Ao entrar na sua conta, os itens serão
              sincronizados automaticamente para o checkout.
            </span>
          </div>
        </div>
      )}

      {carrinho.itens.length === 0 ? (
        <section className="flex flex-col items-center justify-center gap-4 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/60 p-space-xxl text-center">
          <Icon nome="shopping_bag" className="text-[44px] text-ocean-blue" />
          <div className="space-y-1">
            <h2 className="font-headline-md text-headline-md text-deep-navy">
              Seu carrinho está vazio.
            </h2>
            <p className="font-body-md text-sm text-text-muted">
              Explore o catálogo da loja para adicionar cartas avulsas, boosters e starter decks.
            </p>
          </div>
          <Link
            to="/catalogo"
            className="rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline shadow-sm hover:bg-deep-navy"
          >
            Explorar Catálogo
          </Link>
        </section>
      ) : (
        <div className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
          <div className="space-y-space-md lg:col-span-8">
            <CartItemsList
              itens={carrinho.itens}
              mutacaoPendente={mutacaoPendente}
              aoAlterarQuantidade={(produtoId, quantidade) => {
                void alterarQuantidade(produtoId, quantidade);
              }}
              aoRemoverItem={(produtoId) => {
                void removerItem(produtoId);
              }}
            />

            <ShippingSimulatorCard
              modo="selecao"
              pesoTotalGramas={carrinho.pesoTotalGramas}
              modalidadeSelecionada={modalidadeFrete}
              aoSimularComSucesso={(sim) => {
                const mapa: Record<string, number> = {};
                for (const op of sim.opcoes) {
                  mapa[op.modalidade.toUpperCase()] = op.valor;
                }
                definirValoresFretePorModalidade(mapa);
              }}
              aoSelecionarModalidade={(mod: ModalidadeFrete, opcao) => {
                definirModalidadeFrete(mod);
                definirValoresFretePorModalidade((prev) => ({ ...prev, [mod]: opcao.valor }));
              }}
            />
          </div>

          <div className="lg:col-span-4">
            <OrderSummaryCard
              quantidadeItens={carrinho.quantidadeTotalItens}
              subtotalProdutos={carrinho.subtotalProdutos}
              valorFrete={valorFreteAtual}
              modalidadeFrete={modalidadeFrete}
              metodoPagamento={metodoPagamento}
              aoSelecionarMetodoPagamento={definirMetodoPagamento}
              textoCta={autenticado ? 'Ir para Checkout' : 'Entrar para Finalizar Compra'}
              aoClicarCta={() =>
                autenticado ? navegar('/checkout') : navegar('/login?retorno=%2Fcheckout')
              }
            />
          </div>
        </div>
      )}
    </div>
  );
}
