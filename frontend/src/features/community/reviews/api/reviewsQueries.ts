import { queryOptions, useMutation } from '@tanstack/react-query';
import type { LoaderFunctionArgs } from 'react-router';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import type { RegistrarAvaliacaoEntrada } from '../types/reviews.types';
import {
  listarCatalogoAvaliacoes,
  obterDetalhesAvaliacoesCarta,
  registrarOuAtualizarAvaliacao,
} from './reviewsApi';

export const chaveAvaliacaoProduto = ['comunidade', 'avaliacao-produto'] as const;

export function consultaCatalogoAvaliacoes(termo = '') {
  return queryOptions({
    queryKey: [...chaveAvaliacaoProduto, 'catalogo', termo.trim()] as const,
    queryFn: () => listarCatalogoAvaliacoes(termo),
  });
}

export function consultaDetalhesAvaliacoesCarta(produtoId: string) {
  return queryOptions({
    queryKey: [...chaveAvaliacaoProduto, 'pesquisa', produtoId] as const,
    queryFn: () => obterDetalhesAvaliacoesCarta(produtoId),
  });
}

export async function carregarCatalogoAvaliacoes() {
  return clienteConsultas.ensureQueryData(consultaCatalogoAvaliacoes());
}

export async function carregarDetalhesAvaliacoesCarta({ params }: LoaderFunctionArgs) {
  const produtoId = params['produtoId'];
  if (!produtoId) {
    throw new Response('Identificador da carta não informado.', { status: 400 });
  }
  return clienteConsultas.ensureQueryData(consultaDetalhesAvaliacoesCarta(produtoId));
}

export function useSalvarAvaliacao(produtoId: string) {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: RegistrarAvaliacaoEntrada) =>
      registrarOuAtualizarAvaliacao(produtoId, entrada),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveAvaliacaoProduto });
      publicar('sucesso', 'Avaliação salva com selo Compra Verificada!');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}
