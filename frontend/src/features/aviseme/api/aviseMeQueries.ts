import { queryOptions, useMutation, useQuery } from '@tanstack/react-query';
import { mensagemErro } from '../../../lib/api';
import { clienteConsultas } from '../../../lib/queryClient';
import { useToastStore } from '../../../stores/useToastStore';
import { consultaAutenticacao } from '../../auth/api/authApi';
import { chaveCarrinhoLoja, chaveCatalogoLoja } from '../../store/checkout/api/storeQueries';
import type { AviseMeAutorizacoes, NotificacaoDto } from '../types/aviseMe.types';
import {
  cancelarInscricao,
  consultarResumo,
  consultarSituacao,
  dispensar,
  inscrever,
  listarNotificacoes,
  marcarComoLida,
  usarReserva,
} from './aviseMeApi';

export const chaveAviseMe = ['aviseme'] as const;
const chaveNotificacoes = [...chaveAviseMe, 'notificacoes'] as const;

/** Intervalo de consulta do resumo do sino, só com a aba visível (plano §6). */
export const INTERVALO_RESUMO_MS = 30_000;

/** Flags `aviseMe` de `/backend/autenticacao` (ausentes para o visitante). */
export function useAutorizacoesAviseMe(): AviseMeAutorizacoes | undefined {
  const { data } = useQuery(consultaAutenticacao);
  return data?.['aviseMe'] as AviseMeAutorizacoes | undefined;
}

export const consultaSituacao = (sku: string) =>
  queryOptions({
    queryKey: [...chaveAviseMe, 'produto', sku] as const,
    queryFn: () => consultarSituacao(sku),
  });

export const consultaResumo = () =>
  queryOptions({
    queryKey: [...chaveNotificacoes, 'resumo'] as const,
    queryFn: consultarResumo,
    refetchInterval: INTERVALO_RESUMO_MS,
    refetchIntervalInBackground: false,
  });

export const consultaNotificacoes = () =>
  queryOptions({
    queryKey: [...chaveNotificacoes, 'lista'] as const,
    queryFn: listarNotificacoes,
  });

async function atualizarAviseMe() {
  await clienteConsultas.invalidateQueries({ queryKey: chaveAviseMe });
}

/** Inscrição e cancelamento do botão (RN001, RN002 e RN005); erros viram faixa no próprio botão. */
export function useInscrever(sku: string) {
  return useMutation({
    mutationFn: () => inscrever(sku),
    onSuccess: atualizarAviseMe,
  });
}

export function useCancelarInscricao(sku: string) {
  return useMutation({
    mutationFn: () => cancelarInscricao(sku),
    onSuccess: atualizarAviseMe,
  });
}

function useMutacaoNotificacao(
  executar: (id: number) => Promise<NotificacaoDto>,
  sucesso?: (notificacao: NotificacaoDto) => string,
  invalidarLoja = false,
) {
  const publicar = useToastStore((estado) => estado.publicar);
  return useMutation({
    mutationFn: executar,
    onSuccess: async (notificacao) => {
      await atualizarAviseMe();
      if (invalidarLoja) {
        await clienteConsultas.invalidateQueries({ queryKey: chaveCarrinhoLoja });
        await clienteConsultas.invalidateQueries({ queryKey: chaveCatalogoLoja });
      }
      if (sucesso) publicar('sucesso', sucesso(notificacao));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

export const useMarcarComoLida = () => useMutacaoNotificacao(marcarComoLida);

export const useDispensar = () => useMutacaoNotificacao(dispensar);

/** RN003 (decisão D2): a unidade reservada vai para o carrinho do cliente. */
export const useUsarReserva = () =>
  useMutacaoNotificacao(
    usarReserva,
    (n) => `${n.produtoNome} foi adicionado ao seu carrinho.`,
    true,
  );
