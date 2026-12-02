import { useState } from 'react';
import { useOrdersUiStore } from '../../../../stores/ordersUiStore';
import {
  useCancelarPedido,
  useConfirmarEntrega,
  useDespacharPedido,
  useReembolsarPedido,
  useRegistrarRastreio,
  useRevogarTransacao,
} from '../api/adminOrdersQueries';
import {
  agoraLocal,
  formatarReal,
  hojeLocal,
  type PedidoDto,
  paraInstante,
  SUGESTOES_RASTREIO,
  TRANSPORTADORAS,
} from '../types/adminOrders.types';
import { BotaoPrimario, BotaoSecundario, Campo, CLASSE_ENTRADA, ModalPedido } from './OrderUi';
import { SignaturePad } from './SignaturePad';

/** T-P11: "Despachar Pedido" (RN003: os quatro dados são obrigatórios). */
export function DispatchOrderModal({ pedido }: { pedido: PedidoDto }) {
  const fechar = useOrdersUiStore((estado) => estado.fecharModal);
  const despachar = useDespacharPedido();
  const [transportadora, definirTransportadora] = useState('');
  const [codigoRastreio, definirCodigo] = useState('');
  const [dataEnvio, definirDataEnvio] = useState(hojeLocal());
  const [previsaoEntrega, definirPrevisao] = useState('');
  const previsaoAnterior = Boolean(previsaoEntrega && dataEnvio && previsaoEntrega < dataEnvio);
  const completo = Boolean(transportadora && codigoRastreio.trim() && dataEnvio && previsaoEntrega) && !previsaoAnterior;

  return (
    <ModalPedido
      id="titulo-despachar"
      titulo="Despachar Pedido"
      subtitulo={`${pedido.numero} · ${pedido.cliente ?? pedido.comprador}`}
      icone="local_shipping"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Cancelar</BotaoSecundario>
          <BotaoPrimario
            desabilitado={!completo || despachar.isPending}
            onClick={() =>
              despachar.mutate({
                numero: pedido.numero,
                entrada: { transportadora, codigoRastreio: codigoRastreio.trim(), dataEnvio, previsaoEntrega },
              })
            }
          >
            {despachar.isPending ? 'Despachando...' : 'Confirmar despacho'}
          </BotaoPrimario>
        </>
      }
    >
      <Campo rotulo="Transportadora" obrigatorio>
        <select className={CLASSE_ENTRADA} value={transportadora} onChange={(e) => definirTransportadora(e.target.value)}>
          <option value="">Selecione</option>
          {TRANSPORTADORAS.map((nome) => (
            <option key={nome} value={nome}>
              {nome}
            </option>
          ))}
        </select>
      </Campo>
      <Campo rotulo="Código de rastreio" obrigatorio>
        <input
          className={CLASSE_ENTRADA}
          value={codigoRastreio}
          maxLength={100}
          placeholder="BR123456789BR"
          onChange={(e) => definirCodigo(e.target.value)}
        />
      </Campo>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo rotulo="Data de envio" obrigatorio>
          <input type="date" className={CLASSE_ENTRADA} value={dataEnvio} onChange={(e) => definirDataEnvio(e.target.value)} />
        </Campo>
        <Campo rotulo="Previsão de entrega" obrigatorio>
          <input
            type="date"
            className={CLASSE_ENTRADA}
            value={previsaoEntrega}
            min={dataEnvio || undefined}
            onChange={(e) => definirPrevisao(e.target.value)}
          />
        </Campo>
      </div>
      {previsaoAnterior && (
        <p role="alert" className="font-body-sm text-[12px] text-error">
          A previsão de entrega não pode ser anterior à data de envio.
        </p>
      )}
    </ModalPedido>
  );
}

/** T-P12: "Registrar Evento de Rastreio". */
export function TrackingEventModal({ pedido }: { pedido: PedidoDto }) {
  const fechar = useOrdersUiStore((estado) => estado.fecharModal);
  const registrar = useRegistrarRastreio();
  const [descricao, definirDescricao] = useState('');
  const [local, definirLocal] = useState('');
  const [ocorridoEm, definirOcorridoEm] = useState(agoraLocal());
  const completo = Boolean(descricao.trim() && local.trim() && ocorridoEm);

  return (
    <ModalPedido
      id="titulo-rastreio"
      titulo="Registrar Evento de Rastreio"
      subtitulo={`${pedido.numero} · ${pedido.despacho?.transportadora ?? ''} ${pedido.despacho?.codigoRastreio ?? ''}`}
      icone="share_location"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Cancelar</BotaoSecundario>
          <BotaoPrimario
            desabilitado={!completo || registrar.isPending}
            onClick={() =>
              registrar.mutate({
                numero: pedido.numero,
                entrada: { descricao: descricao.trim(), local: local.trim(), ocorridoEm: paraInstante(ocorridoEm) },
              })
            }
          >
            {registrar.isPending ? 'Registrando...' : 'Registrar evento'}
          </BotaoPrimario>
        </>
      }
    >
      <Campo rotulo="Descrição" obrigatorio>
        <input
          className={CLASSE_ENTRADA}
          value={descricao}
          maxLength={200}
          onChange={(e) => definirDescricao(e.target.value)}
        />
      </Campo>
      <div className="flex flex-wrap gap-2">
        {SUGESTOES_RASTREIO.map((sugestao) => (
          <button
            key={sugestao}
            type="button"
            onClick={() => definirDescricao(sugestao)}
            className="rounded-full border border-ice-border px-3 py-1 font-label-sm text-[12px] text-ocean-blue hover:bg-sky-tint/40"
          >
            {sugestao}
          </button>
        ))}
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo rotulo="Data e hora" obrigatorio>
          <input
            type="datetime-local"
            className={CLASSE_ENTRADA}
            value={ocorridoEm}
            onChange={(e) => definirOcorridoEm(e.target.value)}
          />
        </Campo>
        <Campo rotulo="Cidade e UF" obrigatorio>
          <input
            className={CLASSE_ENTRADA}
            value={local}
            maxLength={120}
            placeholder="Recife - PE"
            onChange={(e) => definirLocal(e.target.value)}
          />
        </Campo>
      </div>
    </ModalPedido>
  );
}

/** T-P13: "Confirmar Entrega" (RN004: recebedor, data e hora e assinatura digital). */
export function ConfirmDeliveryModal({ pedido }: { pedido: PedidoDto }) {
  const fechar = useOrdersUiStore((estado) => estado.fecharModal);
  const entregar = useConfirmarEntrega();
  const [recebedor, definirRecebedor] = useState('');
  const [entregueEm, definirEntregueEm] = useState(agoraLocal());
  const [assinatura, definirAssinatura] = useState('');
  const completo = Boolean(recebedor.trim() && entregueEm && assinatura);

  return (
    <ModalPedido
      id="titulo-entregar"
      titulo="Confirmar Entrega"
      subtitulo={pedido.numero}
      icone="inventory"
      critico
      rotuloCritico="Ação crítica"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Cancelar</BotaoSecundario>
          <BotaoPrimario
            critico
            desabilitado={!completo || entregar.isPending}
            onClick={() =>
              entregar.mutate({
                numero: pedido.numero,
                entrada: { recebedor: recebedor.trim(), entregueEm: paraInstante(entregueEm), assinatura },
              })
            }
          >
            {entregar.isPending ? 'Confirmando...' : 'Confirmar entrega'}
          </BotaoPrimario>
        </>
      }
    >
      <p className="rounded-xl bg-status-warning-bg px-3 py-2 font-body-sm text-body-sm text-status-warning-text">
        A custódia de <strong>{formatarReal(pedido.valorCustodia ?? pedido.total)}</strong> será liberada para a
        carteira do vendedor.
      </p>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo rotulo="Nome do recebedor" obrigatorio>
          <input
            className={CLASSE_ENTRADA}
            value={recebedor}
            maxLength={120}
            onChange={(e) => definirRecebedor(e.target.value)}
          />
        </Campo>
        <Campo rotulo="Data e hora da entrega" obrigatorio>
          <input
            type="datetime-local"
            className={CLASSE_ENTRADA}
            value={entregueEm}
            onChange={(e) => definirEntregueEm(e.target.value)}
          />
        </Campo>
      </div>
      <div className="space-y-1">
        <span className="font-label-md text-label-md font-semibold text-deep-navy">
          Assinatura digital <span className="text-error">*</span>
        </span>
        <SignaturePad aoAlterar={definirAssinatura} />
      </div>
    </ModalPedido>
  );
}

/** T-P14: "Cancelar Pedido" ou "Reembolsar Pedido" (RN005, RN006 e RN007). */
export function CloseOrderModal({ pedido, acao }: { pedido: PedidoDto; acao: 'cancelar' | 'reembolsar' }) {
  const fechar = useOrdersUiStore((estado) => estado.fecharModal);
  const cancelar = useCancelarPedido();
  const reembolsar = useReembolsarPedido();
  const mutacao = acao === 'cancelar' ? cancelar : reembolsar;
  const [motivo, definirMotivo] = useState('');
  const pago = pedido.statusPagamento === 'APROVADO';
  const unidades = pedido.itens.reduce((soma, item) => soma + item.quantidade, 0);
  const completo = acao === 'cancelar' || Boolean(motivo.trim());

  return (
    <ModalPedido
      id="titulo-encerrar"
      titulo={acao === 'cancelar' ? 'Cancelar Pedido' : 'Reembolsar Pedido'}
      subtitulo={`${pedido.numero} · ${formatarReal(pedido.total)}`}
      icone={acao === 'cancelar' ? 'block' : 'currency_exchange'}
      critico
      rotuloCritico="Ação crítica"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Voltar</BotaoSecundario>
          <BotaoPrimario
            critico
            desabilitado={!completo || mutacao.isPending}
            onClick={() => mutacao.mutate({ numero: pedido.numero, entrada: motivo.trim() })}
          >
            {mutacao.isPending ? 'Processando...' : 'Confirmar'}
          </BotaoPrimario>
        </>
      }
    >
      {pedido.status === 'ENTREGUE' && (
        <p className="rounded-xl bg-status-warning-bg px-3 py-2 font-body-sm text-body-sm text-status-warning-text">
          Pedido entregue só pode ser reembolsado (RN006).
        </p>
      )}
      <ul className="space-y-1.5 rounded-xl border border-ice-border px-4 py-3 font-body-sm text-body-sm text-deep-navy">
        {pago ? (
          <>
            <li>
              • Custódia de <strong>{formatarReal(pedido.valorCustodia ?? pedido.total)}</strong> devolvida ao
              comprador.
            </li>
            <li>
              • <strong>{unidades}</strong> unidade(s) voltam ao estoque do catálogo.
            </li>
            {pedido.custodia === 'LIBERADA' && (
              <li>
                • Débito de <strong>{formatarReal(pedido.valorCustodia ?? pedido.total)}</strong> na carteira do
                vendedor.
              </li>
            )}
          </>
        ) : (
          <li>• O pedido ainda não foi pago: nada a devolver ao comprador nem ao estoque.</li>
        )}
      </ul>
      <Campo rotulo={acao === 'reembolsar' ? 'Motivo' : 'Motivo (opcional)'} obrigatorio={acao === 'reembolsar'}>
        <textarea
          className={CLASSE_ENTRADA}
          rows={3}
          maxLength={300}
          value={motivo}
          onChange={(e) => definirMotivo(e.target.value)}
        />
      </Campo>
    </ModalPedido>
  );
}

/** T-P15: "Aviso do Meio de Pagamento" (decisão D3: simulação do gateway). */
export function RevokeTransactionModal({ pedido }: { pedido: PedidoDto }) {
  const fechar = useOrdersUiStore((estado) => estado.fecharModal);
  const revogar = useRevogarTransacao();

  return (
    <ModalPedido
      id="titulo-revogar"
      titulo="Aviso do Meio de Pagamento"
      subtitulo={`${pedido.numero} · ${pedido.metodoPagamento} · ${formatarReal(pedido.total)}`}
      icone="credit_card_off"
      critico
      rotuloCritico="Simulação do gateway: transação revogada"
      rodape={
        <>
          <BotaoSecundario onClick={fechar}>Voltar</BotaoSecundario>
          <BotaoPrimario
            critico
            desabilitado={revogar.isPending}
            onClick={() => revogar.mutate({ numero: pedido.numero, entrada: null })}
          >
            {revogar.isPending ? 'Registrando...' : 'Registrar estorno'}
          </BotaoPrimario>
        </>
      }
    >
      <p className="font-body-sm text-body-sm text-text-muted">
        Referência da transação: <strong className="text-deep-navy">{pedido.numero}</strong>
      </p>
      <p className="font-body-sm text-body-sm text-deep-navy">
        O meio de pagamento informou que a transação foi revogada. O pedido passa a <strong>ESTORNADO</strong>, o
        pagamento a <strong>REVOGADO</strong>, a custódia é devolvida ao comprador e as unidades voltam ao estoque.
      </p>
    </ModalPedido>
  );
}
