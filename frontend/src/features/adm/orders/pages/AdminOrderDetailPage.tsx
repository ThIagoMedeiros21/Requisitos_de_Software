import { useQuery } from '@tanstack/react-query';
import { type ReactNode, useEffect } from 'react';
import { Link, useParams } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useOrdersUiStore } from '../../../../stores/ordersUiStore';
import { useAutenticacao } from '../../../auth/api/authApi';
import { consultaPedido } from '../api/adminOrdersQueries';
import {
  CloseOrderModal,
  ConfirmDeliveryModal,
  DispatchOrderModal,
  RevokeTransactionModal,
  TrackingEventModal,
} from '../components/OrderModals';
import { OrdersResultBanner, PrioridadeBadge, StatusBadge } from '../components/OrderUi';
import {
  formatarData,
  formatarDataHora,
  formatarReal,
  type PedidoAdmAutorizacoes,
  type PedidoDto,
  ROTULO_CUSTODIA,
  ROTULO_ENCERRAMENTO,
  ROTULO_PAGAMENTO,
} from '../types/adminOrders.types';
import { AcessoRestritoPedidos } from './AdminOrdersPage';

function Cartao({ titulo, icone, children }: { titulo: string; icone: string; children: ReactNode }) {
  return (
    <section className="rounded-2xl border border-ice-border/60 bg-pure-white p-4 shadow-sm">
      <h2 className="mb-2 flex items-center gap-2 font-label-md text-label-md font-bold text-deep-navy">
        <Icon nome={icone} className="text-[18px] text-ocean-blue" />
        {titulo}
      </h2>
      <div className="space-y-1 font-body-sm text-body-sm text-deep-navy">{children}</div>
    </section>
  );
}

function Linha({ rotulo, valor }: { rotulo: string; valor: ReactNode }) {
  return (
    <p className="flex justify-between gap-3">
      <span className="text-text-muted">{rotulo}</span>
      <span className="text-right font-semibold">{valor}</span>
    </p>
  );
}

function BotoesAcao({ pedido }: { pedido: PedidoDto }) {
  const abrirModal = useOrdersUiStore((estado) => estado.abrirModal);
  const { acoes } = pedido;
  const botoes = [
    { mostrar: acoes.despachar, modal: 'despachar', rotulo: 'Despachar', icone: 'local_shipping', critico: false },
    { mostrar: acoes.registrarRastreio, modal: 'rastreio', rotulo: 'Registrar rastreio', icone: 'share_location', critico: false },
    { mostrar: acoes.confirmarEntrega, modal: 'entregar', rotulo: 'Confirmar entrega', icone: 'inventory', critico: false },
    { mostrar: acoes.cancelar, modal: 'cancelar', rotulo: 'Cancelar pedido', icone: 'block', critico: true },
    { mostrar: acoes.reembolsar, modal: 'reembolsar', rotulo: 'Reembolsar', icone: 'currency_exchange', critico: true },
    { mostrar: acoes.revogarTransacao, modal: 'revogar', rotulo: 'Simular transação revogada', icone: 'credit_card_off', critico: true },
  ] as const;
  const visiveis = botoes.filter((botao) => botao.mostrar);
  if (visiveis.length === 0) {
    return null;
  }
  return (
    <div className="flex flex-wrap gap-2">
      {visiveis.map((botao) => (
        <button
          key={botao.modal}
          type="button"
          onClick={() => abrirModal(botao.modal)}
          className={`inline-flex items-center gap-1.5 rounded-xl px-4 py-2 font-label-md text-label-md font-semibold shadow-sm transition-colors ${
            botao.critico
              ? 'bg-pure-white text-error ring-1 ring-error/40 hover:bg-error-container'
              : 'bg-ocean-blue text-pure-white hover:bg-deep-navy'
          }`}
        >
          <Icon nome={botao.icone} className="text-[18px]" />
          {botao.rotulo}
        </button>
      ))}
    </div>
  );
}

function ModalAtivo({ pedido }: { pedido: PedidoDto }) {
  const modal = useOrdersUiStore((estado) => estado.modal);
  switch (modal) {
    case 'despachar':
      return <DispatchOrderModal pedido={pedido} />;
    case 'rastreio':
      return <TrackingEventModal pedido={pedido} />;
    case 'entregar':
      return <ConfirmDeliveryModal pedido={pedido} />;
    case 'cancelar':
    case 'reembolsar':
      return <CloseOrderModal pedido={pedido} acao={modal} />;
    case 'revogar':
      return <RevokeTransactionModal pedido={pedido} />;
    default:
      return null;
  }
}

/** Tela T-P10: "Detalhes do Pedido" (RN001, RN003, RN004, RN007 e RN008). */
export function AdminOrderDetailPage() {
  const { numero = '' } = useParams();
  const { autorizacoesDe } = useAutenticacao();
  const ehAdmin = Boolean(autorizacoesDe<PedidoAdmAutorizacoes>('pedidoAdm')?.buscar);
  const fecharModal = useOrdersUiStore((estado) => estado.fecharModal);
  const pedido = useQuery({ ...consultaPedido(numero), enabled: ehAdmin && Boolean(numero) });

  useEffect(() => fecharModal, [fecharModal]);

  if (!ehAdmin) {
    return <AcessoRestritoPedidos />;
  }

  const voltar = (
    <Link
      to="/adm/pedidos"
      className="inline-flex items-center gap-1 font-label-md text-label-md font-semibold text-ocean-blue no-underline hover:text-deep-navy"
    >
      <Icon nome="arrow_back" className="text-[18px]" />
      Voltar aos pedidos
    </Link>
  );

  if (pedido.isLoading) {
    return (
      <div className="mx-auto max-w-7xl space-y-3 px-margin py-space-lg" role="status" aria-label="Carregando pedido">
        <div className="h-10 w-64 animate-pulse rounded-lg bg-surface-container-low" />
        <div className="h-48 animate-pulse rounded-2xl bg-surface-container-low" />
      </div>
    );
  }

  if (pedido.isError || !pedido.data) {
    return (
      <div className="mx-auto max-w-3xl space-y-3 px-margin py-space-xxl">
        {voltar}
        <p role="alert" className="rounded-2xl border border-ice-border bg-pure-white p-space-lg font-body-md text-deep-navy">
          {mensagemErro(pedido.error)}
        </p>
      </div>
    );
  }

  const p = pedido.data;
  return (
    <div className="mx-auto max-w-7xl space-y-space-lg px-margin py-space-lg md:px-margin-lg">
      {voltar}
      <div className="flex flex-col justify-between gap-space-md md:flex-row md:items-end">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="font-headline-xl text-headline-xl text-deep-navy">Pedido {p.numero}</h1>
            <StatusBadge status={p.status} />
            {p.prioridade === 'ALTA' && <PrioridadeBadge prioridade={p.prioridade} />}
          </div>
          <p className="font-body-sm text-body-sm text-text-muted">Criado em {formatarDataHora(p.criadoEm)}</p>
        </div>
        <BotoesAcao pedido={p} />
      </div>

      <OrdersResultBanner />

      <div className="grid gap-space-md lg:grid-cols-[1fr_360px]">
        <div className="space-y-space-md">
          <section className="overflow-hidden rounded-2xl border border-ice-border/60 bg-pure-white shadow-sm">
            <table className="w-full text-left">
              <thead className="bg-surface-container-low font-label-sm text-label-sm text-secondary">
                <tr>
                  <th className="px-4 py-3">Produto</th>
                  <th className="px-4 py-3 text-center">Qtd.</th>
                  <th className="px-4 py-3 text-right">Preço unitário</th>
                  <th className="px-4 py-3 text-right">Subtotal</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-ice-border font-body-sm text-body-sm text-deep-navy">
                {p.itens.map((item) => (
                  <tr key={item.produto}>
                    <td className="px-4 py-3">
                      <p className="font-semibold">{item.nome}</p>
                      <p className="text-[12px] text-text-muted">{item.produto}</p>
                    </td>
                    <td className="px-4 py-3 text-center">{item.quantidade}</td>
                    <td className="px-4 py-3 text-right">{formatarReal(item.precoUnitario)}</td>
                    <td className="px-4 py-3 text-right font-semibold">{formatarReal(item.subtotal)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="space-y-1 border-t border-ice-border px-4 py-3 font-body-sm text-body-sm">
              {p.subtotal && <Linha rotulo="Subtotal" valor={formatarReal(p.subtotal)} />}
              {p.frete && <Linha rotulo="Frete" valor={formatarReal(p.frete)} />}
              {p.desconto && Number(p.desconto) > 0 && <Linha rotulo="Desconto" valor={`− ${formatarReal(p.desconto)}`} />}
              <Linha rotulo="Total" valor={<span className="text-headline-sm">{formatarReal(p.total)}</span>} />
            </div>
          </section>

          <Cartao titulo="Linha do tempo de rastreio" icone="timeline">
            {p.rastreio.length === 0 ? (
              <p className="text-text-muted">Nenhum evento de rastreio registrado.</p>
            ) : (
              <ol className="space-y-2 border-l-2 border-sky-tint pl-4">
                {p.rastreio.map((evento) => (
                  <li key={`${evento.ocorridoEm}-${evento.descricao}`}>
                    <p className="font-semibold">{evento.descricao}</p>
                    <p className="text-[12px] text-text-muted">
                      {evento.local} · {formatarDataHora(evento.ocorridoEm)}
                    </p>
                  </li>
                ))}
              </ol>
            )}
          </Cartao>

          {p.comprovante && (
            <Cartao titulo="Comprovante de entrega" icone="task_alt">
              <Linha rotulo="Recebedor" valor={p.comprovante.recebedor} />
              <Linha rotulo="Entregue em" valor={formatarDataHora(p.comprovante.entregueEm)} />
              <img
                src={p.comprovante.assinatura}
                alt={`Assinatura de ${p.comprovante.recebedor}`}
                className="mt-2 h-24 rounded-xl border border-ice-border bg-surface-container-low object-contain"
              />
            </Cartao>
          )}

          {p.encerramento && (
            <Cartao titulo="Encerramento financeiro" icone="gavel">
              <Linha rotulo="Tipo" valor={ROTULO_ENCERRAMENTO[p.encerramento.tipo]} />
              {p.encerramento.motivo && <Linha rotulo="Motivo" valor={p.encerramento.motivo} />}
              <Linha rotulo="Responsável" valor={p.encerramento.responsavel ?? 'Sistema'} />
              <Linha rotulo="Quando" valor={formatarDataHora(p.encerramento.ocorridoEm)} />
            </Cartao>
          )}
        </div>

        <div className="space-y-space-md">
          <Cartao titulo="Cliente" icone="person">
            <p className="font-semibold">{p.cliente ?? p.comprador}</p>
            <p className="text-text-muted">{p.email ?? '—'}</p>
          </Cartao>
          <Cartao titulo="Pagamento" icone="payments">
            <Linha rotulo="Método" valor={p.metodoPagamento} />
            <Linha rotulo="Status" valor={ROTULO_PAGAMENTO[p.statusPagamento]} />
            {p.pagoEm && <Linha rotulo="Pago em" valor={formatarDataHora(p.pagoEm)} />}
          </Cartao>
          <Cartao titulo="Custódia" icone="lock_clock">
            {p.custodia ? (
              <>
                <Linha rotulo="Status" valor={ROTULO_CUSTODIA[p.custodia]} />
                <Linha rotulo="Valor" valor={formatarReal(p.valorCustodia ?? p.total)} />
                <p className="pt-1 text-[12px] text-text-muted">
                  O valor fica retido até a entrega; então é liberado para a carteira do vendedor.
                </p>
              </>
            ) : (
              <p className="text-text-muted">Sem custódia: o pagamento ainda não foi aprovado.</p>
            )}
          </Cartao>
          <Cartao titulo="Envio" icone="local_shipping">
            {p.despacho ? (
              <>
                <Linha rotulo="Transportadora" valor={p.despacho.transportadora} />
                <Linha rotulo="Rastreio" valor={p.despacho.codigoRastreio} />
                <Linha rotulo="Envio" valor={formatarData(p.despacho.dataEnvio)} />
                <Linha rotulo="Previsão" valor={formatarData(p.despacho.previsaoEntrega)} />
              </>
            ) : (
              <p className="text-text-muted">Ainda não despachado.</p>
            )}
          </Cartao>
          {p.endereco && (
            <Cartao titulo="Endereço de entrega" icone="home_pin">
              <p>
                {p.endereco.logradouro}, {p.endereco.numero}
                {p.endereco.complemento ? ` · ${p.endereco.complemento}` : ''}
              </p>
              <p>
                {p.endereco.bairro} · {p.endereco.cidade} - {p.endereco.uf}
              </p>
              <p className="text-text-muted">CEP {p.endereco.cep}</p>
            </Cartao>
          )}
        </div>
      </div>

      <ModalAtivo pedido={p} />
    </div>
  );
}
