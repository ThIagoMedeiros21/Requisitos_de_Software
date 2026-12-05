import { useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { calcularResumoCheckout } from '../api/storeApi';
import {
  consultaCarrinho,
  consultaDetalhePedido,
  consultaEnderecos,
  useAlterarItemCarrinho,
  useCancelarPedido,
  useCriarPedido,
  useExcluirItemCarrinho,
  useIniciarTentativaPagamento,
} from '../api/storeQueries';
import { AddressFormModal } from '../components/AddressFormModal';
import { AddressSelectorModal } from '../components/AddressSelectorModal';
import { CartItemsList } from '../components/CartItemsList';
import { OrderSummaryCard } from '../components/OrderSummaryCard';
import { PaymentFailureBanner } from '../components/PaymentFailureBanner';
import { PaymentMethodPanel } from '../components/PaymentMethodPanel';
import { ShippingSimulatorCard } from '../components/ShippingSimulatorCard';
import type { MetodoPagamento, ModalidadeFrete, ResumoCheckoutDto } from '../types/store.types';
import {
  ehEnderecoPresenteProtegido,
  formatarContagemRegressiva,
  formatarMoedaBrl,
  rotuloStatusPedido,
} from '../utils/storeFormatters';

export function CheckoutPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const pedidoIdUrl = searchParams.get('pedidoId');
  const { usuario, autorizacoesDe } = useAutenticacao();
  const ehAdmin = Boolean(autorizacoesDe('abertura')?.incluir);

  const { data: carrinho } = useSuspenseQuery(consultaCarrinho());
  const { data: enderecos } = useSuspenseQuery(consultaEnderecos());

  const enderecoSelecionadoId = useStoreUiStore((s) => s.enderecoSelecionadoId);
  const modalidadeFrete = useStoreUiStore((s) => s.modalidadeFrete);
  const metodoPagamento = useStoreUiStore((s) => s.metodoPagamento);

  const definirEnderecoSelecionadoId = useStoreUiStore((s) => s.definirEnderecoSelecionadoId);
  const definirModalidadeFrete = useStoreUiStore((s) => s.definirModalidadeFrete);
  const definirMetodoPagamento = useStoreUiStore((s) => s.definirMetodoPagamento);
  const abrirModalSelecionarEndereco = useStoreUiStore((s) => s.abrirModalSelecionarEndereco);
  const abrirModalNovoEndereco = useStoreUiStore((s) => s.abrirModalNovoEndereco);

  const alterarItem = useAlterarItemCarrinho();
  const excluirItem = useExcluirItemCarrinho();
  const criarPedido = useCriarPedido();

  const pedidoQuery = useQuery({
    ...consultaDetalhePedido(pedidoIdUrl ?? ''),
    enabled: Boolean(pedidoIdUrl),
  });

  const pedidoAtivo = pedidoIdUrl ? pedidoQuery.data : undefined;
  const iniciarTentativa = useIniciarTentativaPagamento(pedidoIdUrl ?? '');
  const cancelarPedido = useCancelarPedido(pedidoIdUrl ?? '');

  const [resumoServidor, definirResumoServidor] = useState<ResumoCheckoutDto | null>(null);
  const [erroResumo, definirErroResumo] = useState<string | null>(null);
  const [agoraMs, definirAgoraMs] = useState(() => Date.now());

  const enderecoAtivo =
    enderecos.find((e) => e.enderecoId === enderecoSelecionadoId) ??
    enderecos.find((e) => e.principal) ??
    enderecos[0] ??
    null;

  useEffect(() => {
    if (!enderecoSelecionadoId && enderecoAtivo) {
      definirEnderecoSelecionadoId(enderecoAtivo.enderecoId);
    }
  }, [enderecoSelecionadoId, enderecoAtivo, definirEnderecoSelecionadoId]);

  useEffect(() => {
    if (!pedidoAtivo || pedidoAtivo.status !== 'PENDENTE') {
      return;
    }
    const id = window.setInterval(() => definirAgoraMs(Date.now()), 1000);
    return () => window.clearInterval(id);
  }, [pedidoAtivo]);

  useEffect(() => {
    if (pedidoIdUrl || carrinho.itens.length === 0 || !enderecoAtivo) {
      definirResumoServidor(null);
      definirErroResumo(null);
      return;
    }

    let cancelado = false;
    async function atualizarResumo() {
      try {
        const resumo = await calcularResumoCheckout({
          enderecoId: enderecoAtivo!.enderecoId,
          modalidadeFrete,
          metodoPagamento,
        });
        if (!cancelado) {
          definirResumoServidor(resumo);
          definirErroResumo(null);
        }
      } catch (erro) {
        if (!cancelado) {
          definirResumoServidor(null);
          definirErroResumo(mensagemErro(erro));
        }
      }
    }
    void atualizarResumo();
    return () => {
      cancelado = true;
    };
  }, [
    pedidoIdUrl,
    carrinho.itens.length,
    carrinho.subtotalProdutos,
    carrinho.pesoTotalGramas,
    enderecoAtivo,
    modalidadeFrete,
    metodoPagamento,
  ]);

  if (pedidoIdUrl && pedidoQuery.isLoading) {
    return (
      <div className="mx-auto max-w-7xl px-margin py-space-xl md:px-margin-lg">
        <div className="h-64 animate-pulse rounded-2xl bg-surface-container-low" />
      </div>
    );
  }

  if (pedidoAtivo) {
    const contagem = formatarContagemRegressiva(pedidoAtivo.expiraEm, agoraMs);
    const metodoPedido = (
      pedidoAtivo.metodoPagamentoAtual.toUpperCase() === 'CARTAO' ? 'CARTAO' : 'PIX'
    ) as MetodoPagamento;
    const ehPresente = pedidoAtivo.tipo.toUpperCase() === 'PRESENTE';
    const enderecoProtegido = ehEnderecoPresenteProtegido(pedidoAtivo, usuario, ehAdmin);

    if (pedidoAtivo.status === 'PAGO') {
      return (
        <div className="mx-auto max-w-4xl space-y-space-lg px-margin py-space-xl md:px-margin-lg">
          <section className="space-y-4 rounded-2xl border border-ice-border bg-pure-white p-space-xl text-center shadow-level-1">
            <span className="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-status-positive-bg text-status-positive-text">
              <Icon nome="check_circle" preenchido className="text-[32px]" />
            </span>
            <h1 className="font-headline-xl text-headline-xl text-deep-navy">
              Pagamento Aprovado!
            </h1>
            <p className="font-body-md text-sm text-text-muted">
              Seu pedido <strong>#{pedidoAtivo.pedidoId}</strong> está{' '}
              <strong>{rotuloStatusPedido(pedidoAtivo.status)}</strong> no valor total de{' '}
              <strong className="font-tabular-price text-deep-navy">
                {formatarMoedaBrl(pedidoAtivo.valorTotal)}
              </strong>
              .
            </p>
            <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
              <Link
                to={`/loja/pedidos/${encodeURIComponent(pedidoAtivo.pedidoId)}`}
                className="rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline hover:bg-deep-navy"
              >
                Acompanhar Pedido
              </Link>
              <Link
                to="/loja/catalogo"
                className="rounded-xl bg-surface-container-low px-5 py-2.5 font-label-md text-sm font-semibold text-deep-navy no-underline hover:bg-sky-tint"
              >
                Voltar ao Catálogo
              </Link>
            </div>
          </section>
        </div>
      );
    }

    const falhaOuExpirado =
      pedidoAtivo.status === 'CANCELADO' ||
      contagem.expirado ||
      pedidoAtivo.tentativas[pedidoAtivo.tentativas.length - 1]?.status === 'RECUSADA';

    return (
      <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
            <Link to="/" className="text-ocean-blue no-underline hover:underline">
              Início
            </Link>{' '}
            / <span className="font-semibold text-deep-navy">Checkout • Pedido #{pedidoAtivo.pedidoId}</span>
          </nav>

          <ol className="flex items-center gap-2 font-label-sm text-xs font-semibold">
            <li className="rounded-full bg-status-positive-bg px-3 py-1 text-status-positive-text">
              1 Revisão ✓
            </li>
            <li className="rounded-full bg-status-positive-bg px-3 py-1 text-status-positive-text">
              2 Entrega ✓
            </li>
            <li
              className={`rounded-full px-3 py-1 ${
                falhaOuExpirado
                  ? 'bg-error-container text-on-error-container'
                  : 'bg-deep-navy text-pure-white'
              }`}
            >
              {falhaOuExpirado ? '3 Recusado / Expirado' : '3 Pagamento'}
            </li>
          </ol>
        </div>

        <div className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
          <div className="space-y-space-md lg:col-span-8">
            <PaymentFailureBanner
              pedido={pedidoAtivo}
              expirado={contagem.expirado}
              ocupado={iniciarTentativa.isPending || cancelarPedido.isPending}
              aoRepetirMesmoMetodo={() => iniciarTentativa.mutate({ metodo: metodoPedido })}
              aoTrocarMetodo={(novoMetodo) => iniciarTentativa.mutate({ metodo: novoMetodo })}
              aoCancelarPedido={
                pedidoAtivo.status === 'PENDENTE' && !contagem.expirado
                  ? () => cancelarPedido.mutate()
                  : undefined
              }
            />

            {pedidoAtivo.status === 'PENDENTE' && !contagem.expirado && (
              <PaymentMethodPanel pedido={pedidoAtivo} />
            )}
          </div>

          <aside className="space-y-4 lg:col-span-4">
            <div className="space-y-3 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
              <h2 className="border-b border-ice-border pb-2.5 font-headline-md text-headline-md text-deep-navy">
                Resumo Financeiro
              </h2>
              <dl className="space-y-2 font-body-sm text-sm">
                <div className="flex justify-between">
                  <dt className="text-text-muted">Subtotal ({pedidoAtivo.itens.length} itens)</dt>
                  <dd className="font-tabular-stat font-semibold text-deep-navy">
                    {formatarMoedaBrl(pedidoAtivo.subtotalProdutos)}
                  </dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-text-muted">Frete ({pedidoAtivo.frete.modalidade})</dt>
                  <dd className="font-tabular-stat font-semibold text-deep-navy">
                    {formatarMoedaBrl(pedidoAtivo.valorFrete)}
                  </dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-text-muted">Desconto PIX (5% sobre subtotal)</dt>
                  <dd className="font-tabular-stat font-semibold text-status-positive-text">
                    {pedidoAtivo.valorDesconto > 0
                      ? `- ${formatarMoedaBrl(pedidoAtivo.valorDesconto)}`
                      : formatarMoedaBrl(0)}
                  </dd>
                </div>
                <div className="flex justify-between border-t border-ice-border pt-2.5">
                  <dt className="font-headline-sm font-bold text-deep-navy">TOTAL A PAGAR</dt>
                  <dd className="font-tabular-price text-lg font-extrabold text-deep-navy">
                    {formatarMoedaBrl(pedidoAtivo.valorTotal)}
                  </dd>
                </div>
              </dl>
            </div>

            <div className="space-y-2 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                  Destinatário &amp; Entrega (Snapshot)
                </h3>
                {ehPresente && (
                  <span className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-2 py-0.5 font-label-sm text-[10px] font-bold text-ocean-blue">
                    <Icon nome="redeem" className="text-[13px]" />
                    <span>Presente</span>
                  </span>
                )}
              </div>
              <p className="font-headline-sm text-sm font-bold text-deep-navy">
                {ehPresente ? `@${pedidoAtivo.destinatario}` : pedidoAtivo.destinatario}
              </p>
              {enderecoProtegido ? (
                <div
                  data-testid="checkout-endereco-presente-protegido"
                  className="flex items-start gap-2 rounded-xl border border-ocean-blue/25 bg-sky-tint/50 p-3"
                >
                  <Icon nome="lock" className="mt-0.5 flex-shrink-0 text-[18px] text-ocean-blue" />
                  <div className="space-y-0.5">
                    <p className="font-headline-sm text-xs font-bold text-deep-navy">
                      Endereço protegido do destinatário
                    </p>
                    <p className="font-body-sm text-[11px] leading-relaxed text-text-muted">
                      Por privacidade (RN007), o endereço completo do proprietário da wishlist
                      permanece oculto para o comprador.
                    </p>
                  </div>
                </div>
              ) : (
                <>
                  <p className="font-body-sm text-xs text-on-surface">
                    {pedidoAtivo.enderecoEntrega.logradouro}, {pedidoAtivo.enderecoEntrega.numero}
                    {pedidoAtivo.enderecoEntrega.complemento
                      ? ` • ${pedidoAtivo.enderecoEntrega.complemento}`
                      : ''}
                  </p>
                  <p className="font-body-sm text-xs text-text-muted">
                    {pedidoAtivo.enderecoEntrega.bairro} • {pedidoAtivo.enderecoEntrega.cidade} -{' '}
                    {pedidoAtivo.enderecoEntrega.uf} • CEP {pedidoAtivo.enderecoEntrega.cep}
                  </p>
                </>
              )}
            </div>

            <div className="space-y-2 rounded-2xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
              <h3 className="font-label-sm text-xs font-bold tracking-wider text-secondary uppercase">
                Itens Reservados ({pedidoAtivo.itens.length})
              </h3>
              <ul className="m-0 list-none space-y-2 p-0">
                {pedidoAtivo.itens.map((item) => (
                  <li
                    key={item.produtoId}
                    className="flex items-center justify-between gap-2 text-xs"
                  >
                    <span className="truncate text-deep-navy">
                      {item.quantidade}× {item.nomeProduto}
                    </span>
                    <span className="font-tabular-stat font-semibold text-deep-navy">
                      {formatarMoedaBrl(item.subtotalItem)}
                    </span>
                  </li>
                ))}
              </ul>
            </div>
          </aside>
        </div>
      </div>
    );
  }

  async function aoFinalizarPedido() {
    if (!enderecoAtivo) {
      return;
    }
    const criado = await criarPedido.mutateAsync({
      enderecoId: enderecoAtivo.enderecoId,
      modalidadeFrete,
      metodoPagamento,
    });
    setSearchParams({ pedidoId: criado.pedidoId });
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
          <Link to="/" className="text-ocean-blue no-underline hover:underline">
            Início
          </Link>{' '}
          /{' '}
          <Link to="/loja/carrinho" className="text-ocean-blue no-underline hover:underline">
            Carrinho
          </Link>{' '}
          / <span className="font-semibold text-deep-navy">Fechamento de Pedido</span>
        </nav>

        <ol className="flex items-center gap-2 font-label-sm text-xs font-semibold">
          <li className="rounded-full bg-deep-navy px-3 py-1 text-pure-white">1 Revisão</li>
          <li className="rounded-full bg-sky-tint px-3 py-1 text-ocean-blue">2 Entrega</li>
          <li className="rounded-full bg-surface-container text-secondary px-3 py-1">
            3 Pagamento
          </li>
        </ol>
      </div>

      {carrinho.itens.length === 0 ? (
        <section className="flex flex-col items-center justify-center gap-4 rounded-2xl border-2 border-dashed border-steel-border bg-surface-container-low/60 p-space-xxl text-center">
          <Icon nome="shopping_bag" className="text-[44px] text-ocean-blue" />
          <h1 className="font-headline-md text-headline-md text-deep-navy">
            Seu carrinho está vazio.
          </h1>
          <Link
            to="/loja/catalogo"
            className="rounded-xl bg-ocean-blue px-5 py-2.5 font-label-md text-sm font-semibold text-pure-white no-underline hover:bg-deep-navy"
          >
            Explorar Catálogo
          </Link>
        </section>
      ) : (
        <div className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
          <div className="space-y-space-md lg:col-span-8">
            <section className="space-y-3">
              <h1 className="font-headline-lg text-headline-lg text-deep-navy">
                Revisão e Entrega
              </h1>
              <CartItemsList
                itens={carrinho.itens}
                mutacaoPendente={alterarItem.isPending || excluirItem.isPending}
                aoAlterarQuantidade={(produtoId, quantidade) =>
                  alterarItem.mutate({ produtoId, quantidade })
                }
                aoRemoverItem={(produtoId) => excluirItem.mutate({ produtoId })}
              />
            </section>

            <section className="space-y-3 rounded-xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Icon nome="location_on" className="text-[20px] text-ocean-blue" />
                  <h2 className="font-headline-sm text-headline-sm text-deep-navy">
                    Endereço de Entrega Cadastrado
                  </h2>
                </div>
                {enderecoAtivo ? (
                  <button
                    type="button"
                    onClick={abrirModalSelecionarEndereco}
                    className="rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue hover:bg-ocean-blue hover:text-pure-white"
                  >
                    Alterar
                  </button>
                ) : (
                  <button
                    type="button"
                    onClick={() => abrirModalNovoEndereco(null)}
                    className="rounded-lg bg-ocean-blue px-3 py-1.5 font-label-sm text-xs font-semibold text-pure-white hover:bg-deep-navy"
                  >
                    + Cadastrar Endereço
                  </button>
                )}
              </div>

              {enderecoAtivo ? (
                <div className="rounded-xl border border-ice-border bg-surface-container-low/50 p-3.5">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-headline-sm text-sm font-bold text-deep-navy">
                      {enderecoAtivo.destinatario}
                    </span>
                    {enderecoAtivo.principal && (
                      <span className="rounded-full bg-sky-tint px-2 py-0.5 font-label-sm text-[10px] font-bold text-ocean-blue">
                        PADRÃO
                      </span>
                    )}
                  </div>
                  <p className="mt-1 font-body-sm text-xs text-on-surface">
                    {enderecoAtivo.logradouro}, {enderecoAtivo.numero}
                    {enderecoAtivo.complemento ? ` • ${enderecoAtivo.complemento}` : ''}
                  </p>
                  <p className="font-body-sm text-xs text-text-muted">
                    {enderecoAtivo.bairro} • {enderecoAtivo.cidade} - {enderecoAtivo.uf} • CEP{' '}
                    {enderecoAtivo.cep}
                  </p>
                </div>
              ) : (
                <p className="font-body-sm text-sm text-text-muted">
                  Cadastre um endereço de entrega para liberar o fechamento do pedido.
                </p>
              )}
            </section>

            <ShippingSimulatorCard
              modo="selecao"
              cepInicial={enderecoAtivo?.cep ?? ''}
              pesoTotalGramas={carrinho.pesoTotalGramas}
              modalidadeSelecionada={modalidadeFrete}
              aoSelecionarModalidade={(mod: ModalidadeFrete) => definirModalidadeFrete(mod)}
            />

            {erroResumo && (
              <div
                role="alert"
                className="flex items-start gap-2 rounded-xl bg-error-container p-3 font-body-sm text-xs font-semibold text-on-error-container"
              >
                <Icon nome="error" className="mt-0.5 flex-shrink-0 text-[18px]" />
                <span>{erroResumo}</span>
              </div>
            )}
          </div>

          <div className="lg:col-span-4">
            <OrderSummaryCard
              quantidadeItens={carrinho.quantidadeTotalItens}
              subtotalProdutos={resumoServidor?.subtotalProdutos ?? carrinho.subtotalProdutos}
              valorFrete={resumoServidor?.valorFrete ?? null}
              modalidadeFrete={modalidadeFrete}
              metodoPagamento={metodoPagamento}
              aoSelecionarMetodoPagamento={definirMetodoPagamento}
              valorDescontoServidor={resumoServidor?.valorDesconto}
              valorTotalServidor={resumoServidor?.valorTotal}
              textoCta={`Finalizar Pedido • ${formatarMoedaBrl(
                resumoServidor?.valorTotal ?? carrinho.subtotalProdutos,
              )}`}
              ctaDesabilitado={!enderecoAtivo || Boolean(erroResumo)}
              ctaCarregando={criarPedido.isPending}
              aoClicarCta={aoFinalizarPedido}
            />
          </div>
        </div>
      )}

      <AddressSelectorModal enderecos={enderecos} />
      <AddressFormModal enderecos={enderecos} />
    </div>
  );
}
