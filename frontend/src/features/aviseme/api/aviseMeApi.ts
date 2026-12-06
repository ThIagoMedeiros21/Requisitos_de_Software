import { chamarApi } from '../../../lib/api';
import type {
  InscricaoDto,
  NotificacaoDto,
  ResumoNotificacoesDto,
  SituacaoAviseMeDto,
} from '../types/aviseMe.types';

const BASE = '/backend/aviseme';
const produto = (sku: string) => `${BASE}/produto/${encodeURIComponent(sku)}`;

export const consultarSituacao = (sku: string) => chamarApi<SituacaoAviseMeDto>(produto(sku));

export const inscrever = (sku: string) =>
  chamarApi<InscricaoDto>(`${produto(sku)}/inscricao`, { method: 'POST' });

export const cancelarInscricao = (sku: string) =>
  chamarApi<void>(`${produto(sku)}/inscricao`, { method: 'DELETE' });

export const consultarResumo = () => chamarApi<ResumoNotificacoesDto>(`${BASE}/notificacoes/resumo`);

export const listarNotificacoes = () => chamarApi<NotificacaoDto[]>(`${BASE}/notificacoes`);

export const marcarComoLida = (id: number) =>
  chamarApi<NotificacaoDto>(`${BASE}/notificacoes/${id}/lida`, { method: 'POST' });

export const dispensar = (id: number) =>
  chamarApi<NotificacaoDto>(`${BASE}/notificacoes/${id}/dispensar`, { method: 'POST' });

export const usarReserva = (id: number) =>
  chamarApi<NotificacaoDto>(`${BASE}/notificacoes/${id}/usar-reserva`, { method: 'POST' });
