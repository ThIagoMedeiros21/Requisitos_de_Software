import { queryOptions, useMutation } from '@tanstack/react-query';
import type { LoaderFunctionArgs } from 'react-router';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import { exigirAutenticacao } from '../../../auth/api/authApi';
import type {
  FiltrosRecomendacaoConsulta,
  PreferenciasUsuarioRequisicao,
} from '../types/recommendations.types';
import {
  consultarPreferenciasRecomendacao,
  consultarRecomendacoes,
  consultarRecomendacoesPopulares,
  removerPreferenciasRecomendacao,
  salvarPreferenciasRecomendacao,
} from './recommendationsApi';

export const chaveRecomendacoesLoja = ['loja', 'recomendacoes'] as const;
export const chavePopularesRecomendacoes = ['loja', 'recomendacoes', 'populares'] as const;
export const chavePreferenciasRecomendacao = ['loja', 'preferencias'] as const;

function normalizarPrecoConsulta(valor: string | number | undefined): string {
  if (valor === undefined) {
    return '';
  }
  return String(valor).trim().replace(',', '.');
}

export function consultaRecomendacoes(filtros: FiltrosRecomendacaoConsulta = {}) {
  const normalizados: FiltrosRecomendacaoConsulta = {
    colecao: filtros.colecao?.trim() ?? '',
    cor: filtros.cor?.trim() ?? '',
    raridade: filtros.raridade?.trim() ?? '',
    tipo: filtros.tipo?.trim() ?? '',
    precoMin: normalizarPrecoConsulta(filtros.precoMin),
    precoMax: normalizarPrecoConsulta(filtros.precoMax),
    ordenacao: filtros.ordenacao ?? 'RELEVANCIA',
  };

  return queryOptions({
    queryKey: [...chaveRecomendacoesLoja, 'para-voce', normalizados] as const,
    queryFn: () => consultarRecomendacoes(normalizados),
  });
}

export function consultaRecomendacoesPopulares() {
  return queryOptions({
    queryKey: chavePopularesRecomendacoes,
    queryFn: consultarRecomendacoesPopulares,
  });
}

export function consultaPreferenciasRecomendacao() {
  return queryOptions({
    queryKey: chavePreferenciasRecomendacao,
    queryFn: consultarPreferenciasRecomendacao,
  });
}

export async function carregarRecomendacoes(args: LoaderFunctionArgs) {
  await exigirAutenticacao(args);
  return clienteConsultas.ensureQueryData(consultaRecomendacoes());
}

export function useSalvarPreferenciasRecomendacao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: PreferenciasUsuarioRequisicao) => salvarPreferenciasRecomendacao(entrada),
    onSuccess: async (preferenciasSalvas) => {
      clienteConsultas.setQueryData(chavePreferenciasRecomendacao, preferenciasSalvas);
      await clienteConsultas.invalidateQueries({ queryKey: chaveRecomendacoesLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chavePopularesRecomendacoes });
      await clienteConsultas.invalidateQueries({ queryKey: chavePreferenciasRecomendacao });
      publicar('sucesso', 'Preferências de recomendação salvas!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useRemoverPreferenciasRecomendacao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: () => removerPreferenciasRecomendacao(),
    onSuccess: async (preferenciasVazias) => {
      clienteConsultas.setQueryData(chavePreferenciasRecomendacao, preferenciasVazias);
      await clienteConsultas.invalidateQueries({ queryKey: chaveRecomendacoesLoja });
      await clienteConsultas.invalidateQueries({ queryKey: chavePopularesRecomendacoes });
      await clienteConsultas.invalidateQueries({ queryKey: chavePreferenciasRecomendacao });
      publicar('sucesso', 'Preferências de recomendação removidas.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}
