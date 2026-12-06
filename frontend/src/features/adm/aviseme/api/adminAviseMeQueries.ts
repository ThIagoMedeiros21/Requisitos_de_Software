import { keepPreviousData, queryOptions, useQuery } from '@tanstack/react-query';
import type { PeriodoAviseMe } from '../../../../stores/aviseMeUiStore';
import { consultaAutenticacao } from '../../../auth/api/authApi';
import type { AviseMeAdmAutorizacoes } from '../types/adminAviseMe.types';
import {
  consultarFila,
  consultarLote,
  consultarPainel,
  consultarPrevia,
  listarFilas,
  listarLotes,
} from './adminAviseMeApi';

export const chaveAviseMeAdmin = ['adm', 'aviseme'] as const;

/** Flags `aviseMeAdm` de `/backend/autenticacao` (RN007). */
export function useAutorizacoesAviseMeAdm(): AviseMeAdmAutorizacoes | undefined {
  const { data } = useQuery(consultaAutenticacao);
  return data?.['aviseMeAdm'] as AviseMeAdmAutorizacoes | undefined;
}

export const consultaPainelAviseMe = (periodo: PeriodoAviseMe) =>
  queryOptions({
    queryKey: [...chaveAviseMeAdmin, 'painel', periodo] as const,
    queryFn: () => consultarPainel(periodo),
    placeholderData: keepPreviousData,
  });

export const consultaFilas = () =>
  queryOptions({ queryKey: [...chaveAviseMeAdmin, 'filas'] as const, queryFn: listarFilas });

export const consultaFila = (sku: string) =>
  queryOptions({
    queryKey: [...chaveAviseMeAdmin, 'filas', sku] as const,
    queryFn: () => consultarFila(sku),
  });

export const consultaLotes = () =>
  queryOptions({ queryKey: [...chaveAviseMeAdmin, 'lotes'] as const, queryFn: listarLotes });

export const consultaLote = (id: number) =>
  queryOptions({
    queryKey: [...chaveAviseMeAdmin, 'lotes', id] as const,
    queryFn: () => consultarLote(id),
  });

/** Prévia da reposição no painel de edição do catálogo (T-P25, RN003). */
export const consultaPrevia = (sku: string, quantidade: number) =>
  queryOptions({
    queryKey: [...chaveAviseMeAdmin, 'previa', sku, quantidade] as const,
    queryFn: () => consultarPrevia(sku, quantidade),
    placeholderData: keepPreviousData,
  });
