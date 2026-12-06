import { keepPreviousData, queryOptions, useMutation } from '@tanstack/react-query';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { type ResultadoPedido, useOrdersUiStore } from '../../../../stores/ordersUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import {
  type DespachoEntrada,
  type EntregaEntrada,
  type FiltrosPedidos,
  formatarReal,
  type PedidoDto,
  type RastreioEntrada,
} from '../types/adminOrders.types';
import {
  cancelarPedido,
  confirmarEntrega,
  consultarCarteira,
  despacharPedido,
  pesquisarPedidos,
  reembolsarPedido,
  registrarRastreio,
  revogarTransacao,
  visualizarPedido,
} from './adminOrdersApi';

export const chavePedidosAdmin = ['adm', 'pedidos'] as const;

export const consultaPedidos = (filtros: FiltrosPedidos) =>
  queryOptions({
    queryKey: [...chavePedidosAdmin, 'pesquisa', filtros] as const,
    queryFn: () => pesquisarPedidos(filtros),
    placeholderData: keepPreviousData,
  });

export const consultaCarteira = () =>
  queryOptions({
    queryKey: [...chavePedidosAdmin, 'carteira'] as const,
    queryFn: consultarCarteira,
  });

export const consultaPedido = (numero: string) =>
  queryOptions({
    queryKey: [...chavePedidosAdmin, 'pedido', numero] as const,
    queryFn: () => visualizarPedido(numero),
  });

function unidades(pedido: PedidoDto) {
  return pedido.itens.reduce((soma, item) => soma + item.quantidade, 0);
}

/**
 * Mutação sobre um pedido: invalida listagem, carteira e detalhe, fecha o modal,
 * mostra a faixa de resultado e publica num toast o erro de regra do backend.
 */
function useMutacaoPedido<E>(
  executar: (numero: string, entrada: E) => Promise<PedidoDto>,
  resultado: (pedido: PedidoDto) => ResultadoPedido,
) {
  const publicar = useToastStore((estado) => estado.publicar);
  const mostrarResultado = useOrdersUiStore((estado) => estado.mostrarResultado);
  const fecharModal = useOrdersUiStore((estado) => estado.fecharModal);
  return useMutation({
    mutationFn: ({ numero, entrada }: { numero: string; entrada: E }) => executar(numero, entrada),
    onSuccess: async (pedido) => {
      clienteConsultas.setQueryData(consultaPedido(pedido.numero).queryKey, pedido);
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosAdmin });
      fecharModal();
      mostrarResultado(resultado(pedido));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

export const useDespacharPedido = () =>
  useMutacaoPedido(
    (numero, entrada: DespachoEntrada) => despacharPedido(numero, entrada),
    (pedido) => ({
      tipo: 'sucesso',
      mensagem: `Pedido ${pedido.numero} despachado pela ${pedido.despacho?.transportadora} (${pedido.despacho?.codigoRastreio}).`,
    }),
  );

export const useRegistrarRastreio = () =>
  useMutacaoPedido(
    (numero, entrada: RastreioEntrada) => registrarRastreio(numero, entrada),
    (pedido) => ({
      tipo: 'sucesso',
      mensagem: `Evento de rastreio registrado no pedido ${pedido.numero}: "${pedido.rastreio.at(-1)?.descricao ?? ''}".`,
    }),
  );

export const useConfirmarEntrega = () =>
  useMutacaoPedido(
    (numero, entrada: EntregaEntrada) => confirmarEntrega(numero, entrada),
    (pedido) => ({
      tipo: 'sucesso',
      mensagem: `Entrega confirmada: ${formatarReal(pedido.valorCustodia ?? pedido.total)} liberados para a carteira.`,
    }),
  );

export const useCancelarPedido = () =>
  useMutacaoPedido(
    (numero, motivo: string) => cancelarPedido(numero, motivo),
    (pedido) => ({
      tipo: 'aviso',
      mensagem:
        pedido.statusPagamento === 'REEMBOLSADO'
          ? `Pedido ${pedido.numero} cancelado: ${formatarReal(pedido.total)} devolvidos ao comprador e ${unidades(pedido)} unidade(s) ao estoque.`
          : `Pedido ${pedido.numero} cancelado antes do pagamento.`,
    }),
  );

export const useReembolsarPedido = () =>
  useMutacaoPedido(
    (numero, motivo: string) => reembolsarPedido(numero, motivo),
    (pedido) => ({
      tipo: 'critico',
      mensagem: `Pedido reembolsado: ${formatarReal(pedido.total)} devolvidos ao comprador e ${unidades(pedido)} unidade(s) ao estoque.`,
    }),
  );

export const useRevogarTransacao = () =>
  useMutacaoPedido(
    (numero, _entrada: null) => revogarTransacao(numero),
    (pedido) => ({
      tipo: 'critico',
      mensagem: `Transação revogada: pedido ${pedido.numero} estornado, ${unidades(pedido)} unidade(s) de volta ao estoque.`,
    }),
  );
