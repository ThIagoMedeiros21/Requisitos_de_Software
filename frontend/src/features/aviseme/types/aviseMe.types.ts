/** Tipos do Avise-me (T4 · adm/F005), espelhando os recursos de `AviseMeControlador`. */

export type SituacaoLeitura = 'NAO_LIDA' | 'LIDA' | 'DISPENSADA';
export type StatusReserva = 'ATIVA' | 'USADA' | 'EXPIRADA' | 'ENCERRADA';

/** Flags `aviseMe` de `/backend/autenticacao`. */
export interface AviseMeAutorizacoes {
  inscrever: boolean;
}

export interface ReservaDto {
  notificacao: number;
  expiraEm: string;
}

/** Estado do botão na página do produto (RN001 a RN003). */
export interface SituacaoAviseMeDto {
  exibirBotao: boolean;
  inscrito: boolean;
  posicao: number | null;
  reserva: ReservaDto | null;
}

export interface InscricaoDto {
  inscritoEm: string;
  posicao: number;
}

export interface NotificacaoDto {
  id: number;
  produtoSku: string;
  produtoNome: string;
  link: string;
  criadaEm: string;
  leitura: SituacaoLeitura;
  reservaStatus: StatusReserva;
  reservaExpiraEm: string;
  convertida: boolean;
}

export interface ResumoNotificacoesDto {
  naoLidas: number;
  recentes: NotificacaoDto[];
}

export const ROTULO_RESERVA: Record<StatusReserva, string> = {
  ATIVA: 'Reserva ativa',
  USADA: 'Reserva usada',
  EXPIRADA: 'Reserva expirada',
  ENCERRADA: 'Reserva encerrada',
};

export const ICONE_RESERVA: Record<StatusReserva, string> = {
  ATIVA: 'timer',
  USADA: 'shopping_cart_checkout',
  EXPIRADA: 'timer_off',
  ENCERRADA: 'block',
};

/** "HH:MM" no fuso do navegador. */
export function formatarHora(instante: string): string {
  return new Date(instante).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
}

export function formatarDataHora(instante: string): string {
  return new Date(instante).toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

/** Selo do sino: oculto em zero e "9+" acima de 9 (T-P22). */
export function rotuloContador(naoLidas: number): string | null {
  if (naoLidas <= 0) return null;
  return naoLidas > 9 ? '9+' : String(naoLidas);
}
