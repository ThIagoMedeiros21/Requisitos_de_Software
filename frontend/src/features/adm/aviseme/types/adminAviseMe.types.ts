import type { SituacaoLeitura, StatusReserva } from '../../../aviseme/types/aviseMe.types';
import type { Visibilidade } from '../../catalog/types/adminCatalog.types';

/** Tipos da gestão do Avise-me (T4 · adm/F005), espelhando `AviseMeAdmControlador`. */

export type OrigemReposicao = 'REPOSICAO' | 'EDICAO_ESTOQUE' | 'DEVOLUCAO';
export type CanalNotificacao = 'PLATAFORMA' | 'EMAIL' | 'PUSH';

/** Flags `aviseMeAdm` de `/backend/autenticacao`. */
export interface AviseMeAdmAutorizacoes {
  buscar: boolean;
}

export interface PainelAviseMeDto {
  aguardando: number;
  produtosComFila: number;
  enviadas: number;
  convertidas: number;
  taxaConversao: string;
}

export interface FilaProdutoDto {
  sku: string;
  nome: string;
  estoque: number;
  visibilidade: Visibilidade;
  aviseMeHabilitado: boolean;
  inscritos: number;
}

export interface AvisoFilaDto {
  posicao: number;
  cliente: string;
  inscritoEm: string;
}

export interface LoteDisparoDto {
  id: number;
  sku: string;
  produtoNome: string;
  origem: OrigemReposicao;
  quantidadeReposta: number;
  atendidos: number;
  restantesNaFila: number;
  unidadesLivres: number;
  disparadoEm: string;
}

export interface EnvioCanalDto {
  canal: CanalNotificacao;
  destino: string;
  enviadoEm: string;
}

export interface NotificacaoAdmDto {
  id: number;
  cliente: string;
  criadaEm: string;
  leitura: SituacaoLeitura;
  reservaStatus: StatusReserva;
  reservaExpiraEm: string;
  convertidaEm: string | null;
  envios: EnvioCanalDto[];
}

export interface LoteDetalheDto {
  lote: LoteDisparoDto;
  notificacoes: NotificacaoAdmDto[];
}

export interface PreviaReposicaoDto {
  quantidade: number;
  atendidos: string[];
  restantes: number;
  livres: number;
}

export const ROTULO_ORIGEM: Record<OrigemReposicao, string> = {
  REPOSICAO: 'Reposição',
  EDICAO_ESTOQUE: 'Edição de estoque',
  DEVOLUCAO: 'Devolução',
};

export const ROTULO_CANAL: Record<CanalNotificacao, string> = {
  PLATAFORMA: 'Plataforma',
  EMAIL: 'E-mail',
  PUSH: 'Push',
};

export const ICONE_CANAL: Record<CanalNotificacao, string> = {
  PLATAFORMA: 'notifications',
  EMAIL: 'mail',
  PUSH: 'campaign',
};

export const ROTULO_LEITURA: Record<SituacaoLeitura, string> = {
  NAO_LIDA: 'Não lida',
  LIDA: 'Lida',
  DISPENSADA: 'Dispensada',
};
