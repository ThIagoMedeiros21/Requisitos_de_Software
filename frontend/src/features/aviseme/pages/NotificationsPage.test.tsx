import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../lib/queryClient';
import { rotas } from '../../../routes';
import { useAviseMeUiStore } from '../../../stores/aviseMeUiStore';
import { useToastStore } from '../../../stores/useToastStore';
import type { NotificacaoDto } from '../types/aviseMe.types';
import { rotuloContador } from '../types/aviseMe.types';

const CLIENTE = { usuario: 'ricardo', aviseMe: { inscrever: true } };

function notificacao(id: number, extra: Partial<NotificacaoDto> = {}): NotificacaoDto {
  return {
    id,
    produtoSku: `PRD-OP09-${id}-NM`,
    produtoNome: `Carta ${id}`,
    link: `/catalogo/PRD-OP09-${id}-NM`,
    criadaEm: '2026-11-20T13:00:00Z',
    leitura: 'NAO_LIDA',
    reservaStatus: 'ATIVA',
    reservaExpiraEm: '2999-11-20T13:30:00Z',
    convertida: false,
    ...extra,
  };
}

type Chamada = { url: string; metodo: string };

function simularBackend(naoLidas: number, lista: NotificacaoDto[]) {
  const chamadas: Chamada[] = [];
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      const metodo = init?.method ?? 'GET';
      chamadas.push({ url, metodo });
      if (url === '/backend/autenticacao') return Response.json(CLIENTE);
      if (url === '/backend/aviseme/notificacoes/resumo') {
        return Response.json({ naoLidas, recentes: lista.filter((n) => n.leitura === 'NAO_LIDA').slice(0, 5) });
      }
      if (url === '/backend/aviseme/notificacoes') return Response.json(lista);
      const acao = url.match(/\/backend\/aviseme\/notificacoes\/(\d+)\/([a-z-]+)$/);
      if (acao && metodo === 'POST') {
        return Response.json(notificacao(Number(acao[1]), { leitura: 'LIDA', reservaStatus: 'USADA' }));
      }
      return Response.json([]);
    }),
  );
  return chamadas;
}

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('Notificações do Avise-me (T-P22, T-P23 · RN003 e RN004)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useAviseMeUiStore.getState().resetarEstadoUi();
  });
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('formata o selo do sino', () => {
    expect(rotuloContador(0)).toBeNull();
    expect(rotuloContador(3)).toBe('3');
    expect(rotuloContador(12)).toBe('9+');
  });

  it('sino mostra as não lidas, o painel e o link para todas', async () => {
    simularBackend(12, [notificacao(1), notificacao(2)]);
    const usuario = userEvent.setup();
    const roteador = renderizar('/notificacoes');

    expect(await screen.findByTestId('badge-notificacoes')).toHaveTextContent('9+');
    await usuario.click(screen.getByRole('button', { name: /Notificações do Avise-me: 12 não lidas/ }));
    const painel = screen.getByRole('dialog', { name: 'Notificações recentes' });
    expect(within(painel).getByRole('link', { name: 'Carta 1 voltou ao estoque' })).toHaveAttribute(
      'href',
      '/catalogo/PRD-OP09-1-NM',
    );
    await usuario.click(within(painel).getByRole('link', { name: 'Ver todas' }));
    expect(roteador.state.location.pathname).toBe('/notificacoes');
  });

  it('sino some sem notificações não lidas no selo', async () => {
    simularBackend(0, []);
    renderizar('/notificacoes');
    expect(await screen.findByRole('button', { name: /0 não lidas/ })).toBeInTheDocument();
    expect(screen.queryByTestId('badge-notificacoes')).not.toBeInTheDocument();
  });

  it('lista as notificações com reserva e ações', async () => {
    const chamadas = simularBackend(1, [
      notificacao(1),
      notificacao(2, { leitura: 'LIDA', reservaStatus: 'EXPIRADA', convertida: true }),
    ]);
    const usuario = userEvent.setup();
    renderizar('/notificacoes');

    expect(await screen.findByRole('heading', { name: 'Minhas notificações' })).toBeInTheDocument();
    const primeira = (await screen.findByText('Carta 1')).closest('li')!;
    expect(within(primeira).getByText(/Reserva ativa até/)).toBeInTheDocument();
    const segunda = screen.getByText('Carta 2').closest('li')!;
    expect(within(segunda).getByText('Reserva expirada')).toBeInTheDocument();
    expect(within(segunda).getByText('Compra realizada')).toBeInTheDocument();
    expect(within(segunda).queryByRole('button', { name: 'Usar minha reserva' })).not.toBeInTheDocument();

    await usuario.click(within(primeira).getByRole('button', { name: 'Marcar como lida' }));
    await usuario.click(within(primeira).getByRole('button', { name: 'Usar minha reserva' }));
    expect(chamadas).toContainEqual({ url: '/backend/aviseme/notificacoes/1/lida', metodo: 'POST' });
    expect(chamadas).toContainEqual({ url: '/backend/aviseme/notificacoes/1/usar-reserva', metodo: 'POST' });
    expect(useToastStore.getState().toasts.map((t) => t.mensagem)).toContain(
      'Carta 1 foi adicionado ao seu carrinho.',
    );
  });

  it('mostra o estado vazio', async () => {
    simularBackend(0, []);
    renderizar('/notificacoes');
    expect(await screen.findByText('Nenhuma notificação por aqui.')).toBeInTheDocument();
  });
});
