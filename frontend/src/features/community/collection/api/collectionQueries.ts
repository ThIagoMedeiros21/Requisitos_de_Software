import { queryOptions, useMutation } from '@tanstack/react-query';
import { mensagemErro } from '../../../../lib/api';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import { chavePerfilComunitario } from '../../profile/api/profileQueries';
import {
  alterarItemColecao,
  alterarVisibilidadeColecao,
  consultarCatalogoColecao,
  consultarPosseCarta,
  consultarResumoPublicoColecao,
  excluirItemColecao,
  type FiltrosPesquisaColecao,
  incluirItemColecao,
  pesquisarColecaoPessoal,
} from './collectionApi';
import type {
  AlterarItemColecaoEntrada,
  ExcluirItemColecaoEntrada,
  IncluirItemColecaoEntrada,
} from '../types/collection.types';

export const chaveColecaoPessoal = ['comunidade', 'colecao-pessoal'] as const;

export type { FiltrosPesquisaColecao };

export function consultaMinhaColecao(filtros: FiltrosPesquisaColecao = {}) {
  const colecao = filtros.colecao?.trim() ?? '';
  const termo = filtros.termo?.trim() ?? '';
  const idioma = filtros.idioma?.trim() ?? '';
  const condicao = filtros.condicao?.trim() ?? '';

  return queryOptions({
    queryKey: [
      ...chaveColecaoPessoal,
      'pesquisa',
      { colecao, termo, idioma, condicao },
    ] as const,
    queryFn: () => pesquisarColecaoPessoal({ colecao, termo, idioma, condicao }),
  });
}

export function consultaCatalogoColecao(termo = '', colecao = '') {
  return queryOptions({
    queryKey: [...chaveColecaoPessoal, 'catalogo', termo.trim(), colecao.trim()] as const,
    queryFn: () => consultarCatalogoColecao(termo, colecao),
  });
}

export function consultaResumoPublicoColecao(usuarioId: string) {
  return queryOptions({
    queryKey: [...chaveColecaoPessoal, 'resumo', usuarioId.trim()] as const,
    queryFn: () => consultarResumoPublicoColecao(usuarioId),
  });
}

export function consultaPosseCarta(cartaId: string) {
  return queryOptions({
    queryKey: [...chaveColecaoPessoal, 'posse', cartaId.trim()] as const,
    queryFn: () => consultarPosseCarta(cartaId),
  });
}

export async function carregarMinhaColecao() {
  return clienteConsultas.ensureQueryData(consultaMinhaColecao());
}

async function invalidarColecaoEPerfil() {
  await clienteConsultas.invalidateQueries({ queryKey: chaveColecaoPessoal });
  await clienteConsultas.invalidateQueries({ queryKey: chavePerfilComunitario });
}

export function useIncluirItemColecao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: IncluirItemColecaoEntrada) => incluirItemColecao(entrada),
    onSuccess: async () => {
      await invalidarColecaoEPerfil();
      publicar('sucesso', 'Carta adicionada à sua coleção.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAlterarItemColecao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: AlterarItemColecaoEntrada) => alterarItemColecao(entrada),
    onSuccess: async (_, entrada) => {
      await invalidarColecaoEPerfil();
      publicar(
        'sucesso',
        entrada.quantidade === 0
          ? 'Item removido automaticamente da coleção (quantidade 0).'
          : 'Item da coleção atualizado com sucesso.',
      );
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useExcluirItemColecao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (entrada: ExcluirItemColecaoEntrada) => excluirItemColecao(entrada),
    onSuccess: async () => {
      await invalidarColecaoEPerfil();
      publicar('sucesso', 'Carta removida da sua coleção.');
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}

export function useAlterarVisibilidadeColecao() {
  const publicar = useToastStore((estado) => estado.publicar);

  return useMutation({
    mutationFn: (resumoPublico: boolean) => alterarVisibilidadeColecao(resumoPublico),
    onSuccess: async (_, resumoPublico) => {
      await invalidarColecaoEPerfil();
      publicar(
        'sucesso',
        resumoPublico
          ? 'Resumo da coleção agora está visível no perfil público.'
          : 'Resumo da coleção ocultado no perfil público.',
      );
    },
    onError: (erro) => {
      publicar('erro', mensagemErro(erro));
    },
  });
}
