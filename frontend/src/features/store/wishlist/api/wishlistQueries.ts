import { queryOptions, useMutation, useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { chaveAviseMe } from '../../../aviseme/api/aviseMeQueries';
import type { LoaderFunctionArgs } from 'react-router';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import { exigirAutenticacao } from '../../../auth/api/authApi';
import type { IncluirItemCarrinhoEntrada } from '../../checkout/types/store.types';
import type {
  AlterarItemWishlistEntrada,
  CheckoutPresenteEntrada,
  IncluirItemWishlistEntrada,
} from '../types/wishlist.types';
import {
  alterarItemWishlist,
  calcularResumoPresente,
  consultarCatalogoCartasWishlist,
  consultarMinhaWishlist,
  consultarPosseWishlist,
  consultarWishlistPublica,
  criarPedidoPresente,
  desabilitarCompartilhamentoWishlist,
  excluirItemWishlist,
  habilitarCompartilhamentoWishlist,
  incluirItemCarrinhoWishlist,
  incluirItemWishlist,
  listarAlertasWishlist,
  marcarAlertaWishlistLido,
  rotacionarTokenWishlist,
  verificarAlertasWishlist,
} from './wishlistApi';

export const chaveWishlist = ['loja', 'wishlist'] as const;
export const chaveWishlistAlertas = ['loja', 'wishlist', 'alertas'] as const;
export const chaveWishlistPublica = ['loja', 'wishlist', 'publica'] as const;
export const chaveWishlistPosse = ['loja', 'wishlist', 'posse'] as const;
export const chaveWishlistCatalogoCartas = ['loja', 'wishlist', 'catalogo-cartas'] as const;

const chavePedidosLoja = ['loja', 'pedidos'] as const;
const chaveCatalogoLoja = ['loja', 'catalogo'] as const;
const chaveCarrinhoLoja = ['loja', 'carrinho'] as const;

export function consultaMinhaWishlist() {
  return queryOptions({
    queryKey: chaveWishlist,
    queryFn: consultarMinhaWishlist,
  });
}

export function consultaAlertasWishlist() {
  return queryOptions({
    queryKey: chaveWishlistAlertas,
    queryFn: listarAlertasWishlist,
  });
}

export function consultaWishlistPublica(token: string) {
  return queryOptions({
    queryKey: [...chaveWishlistPublica, token.trim()] as const,
    queryFn: () => consultarWishlistPublica(token),
  });
}

export function consultaPosseWishlist(cartaId: string) {
  return queryOptions({
    queryKey: [...chaveWishlistPosse, cartaId.trim()] as const,
    queryFn: () => consultarPosseWishlist(cartaId),
  });
}

export function consultaCatalogoCartasWishlist(termo = '', colecao = '') {
  return queryOptions({
    queryKey: [...chaveWishlistCatalogoCartas, termo.trim(), colecao.trim()] as const,
    queryFn: () => consultarCatalogoCartasWishlist(termo, colecao),
  });
}

export async function carregarMinhaWishlist(args: LoaderFunctionArgs) {
  await exigirAutenticacao(args);
  return clienteConsultas.ensureQueryData(consultaMinhaWishlist());
}

export async function carregarWishlistPublica({ params }: LoaderFunctionArgs) {
  const token = params['token'] ?? '';
  if (!token.trim()) {
    return null;
  }
  try {
    return await clienteConsultas.ensureQueryData(consultaWishlistPublica(token));
  } catch {
    return null;
  }
}

export function useMinhaWishlist() {
  return useSuspenseQuery(consultaMinhaWishlist());
}

export function useMinhaWishlistOpcional(habilitado = true) {
  return useQuery({
    ...consultaMinhaWishlist(),
    enabled: habilitado,
    retry: false,
  });
}

export function useAlertasWishlist(habilitado = true) {
  return useQuery({
    ...consultaAlertasWishlist(),
    enabled: habilitado,
  });
}

export function useWishlistPublica(token: string) {
  return useQuery({
    ...consultaWishlistPublica(token),
    enabled: Boolean(token.trim()),
  });
}

export function useIncluirItemWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: IncluirItemWishlistEntrada) => incluirItemWishlist(entrada),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistAlertas });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      // Ponte da T4: o alerta de reposição do item também inscreve ou cancela no Avise-me.
      await clienteConsultas.invalidateQueries({ queryKey: chaveAviseMe });
      publicar('sucesso', 'Carta adicionada à wishlist!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAlterarItemWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: ({ itemId, entrada }: { itemId: string; entrada: AlterarItemWishlistEntrada }) =>
      alterarItemWishlist(itemId, entrada),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistAlertas });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      // Ponte da T4: o alerta de reposição do item também inscreve ou cancela no Avise-me.
      await clienteConsultas.invalidateQueries({ queryKey: chaveAviseMe });
      publicar('sucesso', 'Item da wishlist atualizado!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useExcluirItemWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (itemId: string) => excluirItemWishlist(itemId),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistAlertas });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      // Ponte da T4: o alerta de reposição do item também inscreve ou cancela no Avise-me.
      await clienteConsultas.invalidateQueries({ queryKey: chaveAviseMe });
      publicar('sucesso', 'Item removido da wishlist.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useHabilitarCompartilhamentoWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => habilitarCompartilhamentoWishlist(),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      publicar('sucesso', 'Link público da wishlist ativado!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useRotacionarTokenWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => rotacionarTokenWishlist(),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      publicar('sucesso', 'Novo token gerado! O link anterior foi revogado.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useDesabilitarCompartilhamentoWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => desabilitarCompartilhamentoWishlist(),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      publicar('sucesso', 'Compartilhamento desativado. Sua wishlist agora é privada.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useVerificarAlertasWishlist() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => verificarAlertasWishlist(),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistAlertas });
      publicar('info', 'Verificação de alertas de preço e estoque concluída.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useMarcarAlertaWishlistLido() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (notificacaoId: string) => marcarAlertaWishlistLido(notificacaoId),
    onSuccess: async (visao) => {
      clienteConsultas.setQueryData(chaveWishlist, visao);
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistAlertas });
      publicar('sucesso', 'Notificação marcada como lida.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useCalcularResumoPresente(token: string) {
  return useMutation({
    mutationFn: (entrada: CheckoutPresenteEntrada) => calcularResumoPresente(token, entrada),
  });
}

export function useCriarPedidoPresente(token: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: CheckoutPresenteEntrada) => criarPedidoPresente(token, entrada),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlistPublica });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      await clienteConsultas.invalidateQueries({ queryKey: chavePedidosLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      publicar('sucesso', 'Presente reservado! Prossiga para o pagamento.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAdicionarWishlistAoCarrinho() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: IncluirItemCarrinhoEntrada) => incluirItemCarrinhoWishlist(entrada),
    onSuccess: async (carrinho) => {
      clienteConsultas.setQueryData(chaveCarrinhoLoja, carrinho);
      await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chaveWishlist });
      publicar('sucesso', 'Carta adicionada ao carrinho!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}
