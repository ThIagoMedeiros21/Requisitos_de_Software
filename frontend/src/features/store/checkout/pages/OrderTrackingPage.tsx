import { useSuspenseQuery } from '@tanstack/react-query';
import { Link, useParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { type PedidoAutorizacoes, useAutenticacao } from '../../../auth/api/authApi';
import { CardFallbackIllustration } from '../../../community/collection/components/CardFallbackIllustration';
import { consultaDetalhePedido, useReembolsarPedido } from '../api/storeQueries';
import { OrderTimelineCard } from '../components/OrderTimelineCard';
import {
  classeBadgeStatusPedido,
  ehEnderecoPresenteProtegido,
  formatarDataHoraPtBr,
  formatarMoedaBrl,
  rotuloMetodoPagamento,
  rotuloStatusPedido,
} from '../utils/storeFormatters';

export function OrderTrackingPage() {
  const { pedidoId } = useParams();
  const { usuario, autorizacoesDe } = useAutenticacao();
  const podeReembolsar = Boolean(autorizacoesDe<PedidoAutorizacoes>('pedido')?.reembolsar);
  const ehAdmin = Boolean(autorizacoesDe('abertura')?.incluir);

  const { data: pedido } = useSuspenseQuery(consultaDetalhePedido(pedidoId!));
  const reembolsarPedido = useReembolsarPedido(pedido.pedidoId);

  const totalUnidades = pedido.itens.reduce((acc, item) => acc + item.quantidade, 0);
  const ehPresente = pedido.tipo.toUpperCase() === 'PRESENTE';
  const enderecoProtegido = ehEnderecoPresenteProtegido(pedido, usuario, ehAdmin);

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
          <Link to="/" className="text-ocean-blue no-underline hover:underline">
            Início
          </Link>{' '}
          /{' '}
          <Link to="/loja/pedidos" className="text-ocean-blue no-underline hover:underline">
            Meus Pedidos
          </Link>{' '}
          / <span className="font-semibold text-deep-navy">Pedido #{pedido.pedidoId}</span>
        </nav>

        <Link
          to="/loja/pedidos"
          className="inline-flex items-center gap-1 font-label-sm text-xs font-semibold text-ocean-blue no-underline hover:text-deep-navy"
        >
          <Icon nome="arrow_back" className="text-[16px]" />
          <span>Voltar para Meus Pedidos</span>
        </Link>
      </div>

      <header className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2.5">
            <h1 className="font-headline-xl text-headline-xl text-deep-navy">
              Pedido #{pedido.pedidoId}
            </h1>
            <span
              className={`rounded-full px-3 py-1 font-label-sm text-xs font-bold ${classeBadgeStatusPedido(
                pedido.status,
              )}`}
            >
              {rotuloStatusPedido(pedido.status)}
            </span>
            {ehPresente && (
              <span className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-3 py-1 font-label-sm text-xs font-bold text-ocean-blue">
                <Icon nome="redeem" className="text-[15px]" />
                <span>Presente para @{pedido.destinatario}</span>
              </span>
            )}
          </div>
          <p className="font-body-sm text-xs text-text-muted">
            Realizado em {formatarDataHoraPtBr(pedido.criadoEm)} • {totalUnidades}{' '}
            {totalUnidades === 1 ? 'unidade' : 'unidades'}
            {pedido.pagoEm ? ` • Pago em ${formatarDataHoraPtBr(pedido.pagoEm)}` : ''}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {pedido.status === 'PENDENTE' && (
            <Link
              to={`/loja/checkout?pedidoId=${encodeURIComponent(pedido.pedidoId)}`}
              className="rounded-xl bg-ocean-blue px-4 py-2 font-label-sm text-xs font-bold text-pure-white no-underline hover:bg-deep-navy"
            >
              Concluir Pagamento
            </Link>
          )}
          {pedido.status === 'PAGO' && podeReembolsar && (
            <button
              type="button"
              disabled={reembolsarPedido.isPending}
              onClick={() => reembolsarPedido.mutate()}
              className="rounded-xl border border-error/40 bg-pure-white px-4 py-2 font-label-sm text-xs font-bold text-error hover:bg-error-container/30 disabled:opacity-50"
            >
              {reembolsarPedido.isPending ? 'Processando...' : 'Solicitar Reembolso'}
            </button>
          )}
        </div>
      </header>

      <div className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
        <div className="space-y-space-lg lg:col-span-8">
          <OrderTimelineCard pedido={pedido} />

          <section className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1">
            <div className="flex items-center justify-between border-b border-ice-border pb-3">
              <h2 className="font-headline-md text-headline-md text-deep-navy">
                Itens do Pedido ({pedido.itens.length})
              </h2>
              <span className="font-label-sm text-xs text-text-muted">
                Total de produtos: {totalUnidades} {totalUnidades === 1 ? 'unidade' : 'unidades'}
              </span>
            </div>

            <ul className="m-0 list-none space-y-3 p-0">
              {pedido.itens.map((item) => (
                <li
                  key={item.produtoId}
                  className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-ice-border bg-surface-container-low/40 p-3"
                >
                  <div className="flex items-center gap-3">
                    <div className="h-20 w-14 flex-shrink-0 overflow-hidden rounded-lg bg-deep-navy">
                      {item.card_image ? (
                        <img
                          src={item.card_image}
                          alt={item.nomeProduto}
                          className="h-full w-full object-cover"
                        />
                      ) : (
                        <CardFallbackIllustration
                          codigo={item.cartaId ?? item.produtoId}
                          nome={item.nomeProduto}
                        />
                      )}
                    </div>
                    <div>
                      <p className="font-headline-sm text-sm font-bold text-deep-navy">
                        {item.nomeProduto}
                      </p>
                      <p className="font-body-sm text-xs text-text-muted">
                        Qtd: <strong className="text-deep-navy">{item.quantidade}</strong> • Preço
                        unitário congelado:{' '}
                        <strong className="font-tabular-stat">
                          {formatarMoedaBrl(item.precoUnitario)}
                        </strong>
                      </p>
                      {item.cartaId && (
                        <Link
                          to={`/comunidade/avaliacoes/${encodeURIComponent(item.cartaId)}`}
                          className="mt-1 inline-block font-label-sm text-[11px] font-semibold text-ocean-blue no-underline hover:underline"
                        >
                          Avaliar carta na comunidade →
                        </Link>
                      )}
                    </div>
                  </div>
                  <span className="font-tabular-price text-base font-bold text-deep-navy">
                    {formatarMoedaBrl(item.subtotalItem)}
                  </span>
                </li>
              ))}
            </ul>
          </section>
        </div>

        <aside className="space-y-4 lg:col-span-4">
          <section className="space-y-2.5 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
            <h2 className="border-b border-ice-border pb-2 font-headline-sm text-sm font-bold text-deep-navy">
              Informações de Entrega
            </h2>
            <p className="font-headline-sm text-sm font-bold text-deep-navy">
              {ehPresente ? `Destinatário: @${pedido.destinatario}` : pedido.destinatario}
            </p>
            {enderecoProtegido ? (
              <div
                data-testid="endereco-presente-protegido"
                className="flex items-start gap-2 rounded-xl border border-ocean-blue/25 bg-sky-tint/50 p-3"
              >
                <Icon nome="lock" className="mt-0.5 flex-shrink-0 text-[18px] text-ocean-blue" />
                <div className="space-y-0.5">
                  <p className="font-headline-sm text-xs font-bold text-deep-navy">
                    Endereço protegido do destinatário
                  </p>
                  <p className="font-body-sm text-[11px] leading-relaxed text-text-muted">
                    Por privacidade (RN007), o endereço completo do proprietário da wishlist
                    permanece oculto para o comprador durante toda a entrega.
                  </p>
                </div>
              </div>
            ) : (
              <>
                <p className="font-body-sm text-xs text-on-surface">
                  {pedido.enderecoEntrega.logradouro}, {pedido.enderecoEntrega.numero}
                  {pedido.enderecoEntrega.complemento
                    ? ` • ${pedido.enderecoEntrega.complemento}`
                    : ''}
                </p>
                <p className="font-body-sm text-xs text-text-muted">
                  {pedido.enderecoEntrega.bairro} • {pedido.enderecoEntrega.cidade} -{' '}
                  {pedido.enderecoEntrega.uf} • CEP {pedido.enderecoEntrega.cep}
                </p>
              </>
            )}
            <div className="border-t border-ice-border pt-2 font-body-sm text-xs text-text-muted">
              <p>
                Modalidade: <strong className="text-deep-navy">{pedido.frete.modalidade}</strong> (
                {pedido.frete.prazoDias} dias úteis)
              </p>
              <p>
                Código de Rastreamento:{' '}
                <strong className="font-mono text-deep-navy">
                  {pedido.envio.codigoRastreio ?? 'Aguardando postagem'}
                </strong>
              </p>
            </div>
          </section>

          <section className="space-y-2.5 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
            <h2 className="border-b border-ice-border pb-2 font-headline-sm text-sm font-bold text-deep-navy">
              Resumo do Pagamento
            </h2>
            <dl className="space-y-2 font-body-sm text-xs">
              <div className="flex justify-between">
                <dt className="text-text-muted">Subtotal dos Produtos</dt>
                <dd className="font-tabular-stat font-semibold text-deep-navy">
                  {formatarMoedaBrl(pedido.subtotalProdutos)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-text-muted">Frete ({pedido.frete.modalidade})</dt>
                <dd className="font-tabular-stat font-semibold text-deep-navy">
                  {formatarMoedaBrl(pedido.valorFrete)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-text-muted">Desconto PIX (5%)</dt>
                <dd className="font-tabular-stat font-semibold text-status-positive-text">
                  {pedido.valorDesconto > 0
                    ? `- ${formatarMoedaBrl(pedido.valorDesconto)}`
                    : formatarMoedaBrl(0)}
                </dd>
              </div>
              <div className="flex justify-between border-t border-ice-border pt-2">
                <dt className="font-headline-sm text-sm font-bold text-deep-navy">
                  Total Pago / Autorizado
                </dt>
                <dd className="font-display-lg text-xl font-extrabold text-deep-navy tabular-nums">
                  {formatarMoedaBrl(pedido.valorTotal)}
                </dd>
              </div>
              <div className="flex justify-between pt-1 text-text-muted">
                <dt>Método</dt>
                <dd className="font-semibold text-deep-navy">
                  {rotuloMetodoPagamento(pedido.metodoPagamentoAtual)}
                </dd>
              </div>
            </dl>
          </section>
        </aside>
      </div>
    </div>
  );
}
