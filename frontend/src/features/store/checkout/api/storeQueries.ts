import { queryOptions, useMutation } from '@tanstack/react-query';
import type { LoaderFunctionArgs } from 'react-router';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { consultaAutenticacao } from '../../../auth/api/authApi';
import { chaveAvaliacaoProduto } from '../../../community/reviews/api/reviewsQueries';
import { chaveRecomendacoesLoja } from '../../recommendations/api/recommendationsQueries';
import type {
  AlterarItemCarrinhoEntrada,
  ConfirmarPagamentoEntrada,
  CriarPedidoEntrada,
  ExcluirItemCarrinhoEntrada,
  IncluirItemCarrinhoEntrada,
  IniciarTentativaEntrada,
  RecusarPagamentoEntrada,
  ResumoCheckoutEntrada,
  SalvarEnderecoEntrada,
  SimularFreteConsulta,
} from '../types/store.types';
import {
  alterarEndereco,
  alterarItemCarrinho,
  calcularResumoCheckout,
  cancelarPedido,
  confirmarPagamento,
  consultarCatalogoLoja,
  consultarPedido,
  consultarProdutoLoja,
  consultarVitrinePublica,
  criarPedido,
  definirEnderecoPrincipal,
  excluirEndereco,
  excluirItemCarrinho,
  type FiltrosCatalogoLoja,
  type FiltrosPedidosLoja,
  incluirEndereco,
  incluirItemCarrinho,
  iniciarTentativaPagamento,
  listarEnderecos,
  listarPedidos,
  obterCarrinho,
  recusarPagamento,
  reembolsarPedido,
  simularFrete,
} from './storeApi';

export const chaveLoja = ['loja'] as const;
export const chaveVitrinePublica = ['loja', 'vitrine'] as const;
export const chaveCatalogoLoja = ['loja', 'catalogo'] as const;
export const chaveCarrinhoLoja = ['loja', 'carrinho'] as const;
export const chaveEnderecosLoja = ['loja', 'enderecos'] as const;
export const chavePedidosLoja = ['loja', 'pedidos'] as const;

export type { FiltrosCatalogoLoja, FiltrosPedidosLoja };

export function consultaVitrinePublica() {
  return queryOptions({
    queryKey: chaveVitrinePublica,
    queryFn: consultarVitrinePublica,
  });
}

export async function carregarVitrinePublica() {
  return clienteConsultas.ensureQueryData(consultaVitrinePublica());
}

export function consultaCatalogoLoja(filtros: FiltrosCatalogoLoja = {}) {
  const normalizados: FiltrosCatalogoLoja = {
    termo: filtros.termo?.trim() ?? '',
    colecao: filtros.colecao?.trim() ?? '',
    cor: filtros.cor?.trim() ?? '',
    raridade: filtros.raridade?.trim() ?? '',
    tipo: filtros.tipo?.trim() ?? 'TODOS',
    precoMin: filtros.precoMin?.trim() ?? '',
    precoMax: filtros.precoMax?.trim() ?? '',
    ordenacao: filtros.ordenacao?.trim() ?? 'RECENTES',
  };

  return queryOptions({
    queryKey: [...chaveCatalogoLoja, 'lista', normalizados] as const,
    queryFn: () => consultarCatalogoLoja(normalizados),
  });
}

export function consultaProdutoLoja(produtoId: string) {
  return queryOptions({
    queryKey: [...chaveCatalogoLoja, 'detalhe', produtoId.trim()] as const,
    queryFn: () => consultarProdutoLoja(produtoId),
  });
}

export function consultaCarrinho() {
  return queryOptions({
    queryKey: chaveCarrinhoLoja,
    queryFn: obterCarrinho,
  });
}

export function consultaEnderecos() {
  return queryOptions({
    queryKey: chaveEnderecosLoja,
    queryFn: listarEnderecos,
  });
}

export function consultaSimulacaoFrete(consulta: SimularFreteConsulta) {
  return queryOptions({
    queryKey: [
      ...chaveLoja,
      'frete',
      {
        cep: consulta.cep.trim(),
        modalidade: consulta.modalidade ?? '',
        produtoId: consulta.produtoId?.trim() ?? '',
        quantidade: consulta.quantidade ?? null,
        pesoGramas: consulta.pesoGramas ?? null,
      },
    ] as const,
    queryFn: () => simularFrete(consulta),
  });
}

export function consultaPedidos(filtros: FiltrosPedidosLoja = {}) {
  const normalizados: FiltrosPedidosLoja = {
    status: filtros.status?.trim() ?? 'TODOS',
    termo: filtros.termo?.trim() ?? '',
    ordenacao: filtros.ordenacao?.trim() ?? 'RECENTES',
  };

  return queryOptions({
    queryKey: [...chavePedidosLoja, 'lista', normalizados] as const,
    queryFn: () => listarPedidos(normalizados),
  });
}

export function consultaDetalhePedido(pedidoId: string) {
  return queryOptions({
    queryKey: [...chavePedidosLoja, 'detalhe', pedidoId.trim()] as const,
    queryFn: () => consultarPedido(pedidoId),
  });
}

export async function carregarCatalogoLoja({ request }: LoaderFunctionArgs) {
  const url = new URL(request.url);
  const termo = url.searchParams.get('termo') ?? '';
  return clienteConsultas.ensureQueryData(consultaCatalogoLoja({ termo }));
}

export async function carregarProdutoLoja({ params }: LoaderFunctionArgs) {
  const produtoId = params['produtoId'];
  if (!produtoId) {
    throw new Response('Produto não informado.', { status: 400 });
  }
  return clienteConsultas.ensureQueryData(consultaProdutoLoja(produtoId));
}

export async function carregarCarrinho() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario) {
    return useGuestCartStore.getState().paraCarrinhoDto();
  }
  return clienteConsultas.ensureQueryData(consultaCarrinho());
}

export async function carregarCheckout({ request }: LoaderFunctionArgs) {
  const url = new URL(request.url);
  const pedidoId = url.searchParams.get('pedidoId');
  const promessas: Promise<unknown>[] = [
    clienteConsultas.ensureQueryData(consultaCarrinho()),
    clienteConsultas.ensureQueryData(consultaEnderecos()),
  ];
  if (pedidoId) {
    promessas.push(clienteConsultas.ensureQueryData(consultaDetalhePedido(pedidoId)));
  }
  await Promise.all(promessas);
  return null;
}

export async function carregarMeusPedidos() {
  return clienteConsultas.ensureQueryData(consultaPedidos());
}

export async function carregarDetalhePedido({ params }: LoaderFunctionArgs) {
  const pedidoId = params['pedidoId'];
  if (!pedidoId) {
    throw new Response('Pedido não informado.', { status: 400 });
  }
  return clienteConsultas.ensureQueryData(consultaDetalhePedido(pedidoId));
}

export function useIncluirItemCarrinho() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: IncluirItemCarrinhoEntrada) => incluirItemCarrinho(entrada),
    onSuccess: async (carrinhoAtualizado) => {
      clienteConsultas.setQueryData(chaveCarrinhoLoja, carrinhoAtualizado);
      await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar('sucesso', 'Produto adicionado ao carrinho!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAlterarItemCarrinho() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: AlterarItemCarrinhoEntrada) => alterarItemCarrinho(entrada),
    onSuccess: async (carrinhoAtualizado) => {
      clienteConsultas.setQueryData(chaveCarrinhoLoja, carrinhoAtualizado);
      await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar('sucesso', 'Quantidade no carrinho atualizada.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useExcluirItemCarrinho() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: ExcluirItemCarrinhoEntrada) => excluirItemCarrinho(entrada),
    onSuccess: async (carrinhoAtualizado) => {
      clienteConsultas.setQueryData(chaveCarrinhoLoja, carrinhoAtualizado);
      await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar('sucesso', 'Item removido do carrinho.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useIncluirEndereco() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: SalvarEnderecoEntrada) => incluirEndereco(entrada),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveEnderecosLoja });
      publicar('sucesso', 'Endereço cadastrado com sucesso.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAlterarEndereco() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: ({ enderecoId, entrada }: { enderecoId: string; entrada: SalvarEnderecoEntrada }) =>
      alterarEndereco(enderecoId, entrada),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveEnderecosLoja });
      publicar('sucesso', 'Endereço atualizado. Pedidos anteriores preservam o endereço original.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useExcluirEndereco() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (enderecoId: string) => excluirEndereco(enderecoId),
    onSuccess: async (listaAtualizada) => {
      clienteConsultas.setQueryData(chaveEnderecosLoja, listaAtualizada);
      await clienteConsultas.invalidateQueries({ queryKey: chaveEnderecosLoja });
      publicar('sucesso', 'Endereço excluído.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useDefinirEnderecoPrincipal() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (enderecoId: string) => definirEnderecoPrincipal(enderecoId),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveEnderecosLoja });
      publicar('sucesso', 'Endereço padrão atualizado.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useCalcularResumoCheckout() {
  return useMutation({
    mutationFn: (entrada: ResumoCheckoutEntrada) => calcularResumoCheckout(entrada),
  });
}

export function useCriarPedido() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: CriarPedidoEntrada) => criarPedido(entrada),
    onSuccess: async (pedido) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedido.pedidoId] as const,
        pedido,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar(
        'sucesso',
        `Pedido ${pedido.pedidoId} criado! Estoque reservado por 30 minutos para pagamento.`,
      );
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useIniciarTentativaPagamento(pedidoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: IniciarTentativaEntrada) => iniciarTentativaPagamento(pedidoId, entrada),
    onSuccess: async (pedidoAtualizado) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedidoId] as const,
        pedidoAtualizado,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      publicar('info', 'Nova tentativa de pagamento iniciada com o prazo original mantido.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useConfirmarPagamento(pedidoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: ConfirmarPagamentoEntrada) => confirmarPagamento(pedidoId, entrada),
    onSuccess: async (pedidoAtualizado) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedidoId] as const,
        pedidoAtualizado,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveAvaliacaoProduto });
      await clienteConsultas.invalidateQueries({ queryKey: chaveRecomendacoesLoja });
      if (pedidoAtualizado.status === 'PAGO') {
        publicar('sucesso', `Pagamento confirmado! Pedido ${pedidoAtualizado.pedidoId} aprovado.`);
      } else {
        publicar(
          'info',
          'Pagamento recebido fora da tentativa vigente ou com divergência e encaminhado para conciliação.',
        );
      }
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useRecusarPagamento(pedidoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: RecusarPagamentoEntrada) => recusarPagamento(pedidoId, entrada),
    onSuccess: async (pedidoAtualizado) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedidoId] as const,
        pedidoAtualizado,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      publicar(
        'erro',
        'Tentativa de pagamento recusada. Seu pedido segue PENDENTE dentro do prazo da reserva.',
      );
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useCancelarPedido(pedidoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => cancelarPedido(pedidoId),
    onSuccess: async (pedidoAtualizado) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedidoId] as const,
        pedidoAtualizado,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar('info', `Pedido ${pedidoAtualizado.pedidoId} cancelado e reservas liberadas.`);
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useReembolsarPedido(pedidoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => reembolsarPedido(pedidoId),
    onSuccess: async (pedidoAtualizado) => {
      clienteConsultas.setQueryData(
        [...chavePedidosLoja, 'detalhe', pedidoId] as const,
        pedidoAtualizado,
      );
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveAvaliacaoProduto });
      await clienteConsultas.invalidateQueries({ queryKey: chaveRecomendacoesLoja });
      publicar('info', `Pedido ${pedidoAtualizado.pedidoId} reembolsado.`);
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}
