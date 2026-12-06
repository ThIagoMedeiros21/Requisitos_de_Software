import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../lib/queryClient';
import type { SituacaoAviseMeDto } from '../types/aviseMe.types';
import { AviseMeButton } from './AviseMeButton';

const SKU = 'PRD-OP09-201-NM';
const CLIENTE = { usuario: 'ricardo', aviseMe: { inscrever: true } };

type Chamada = { url: string; metodo: string };

function simularBackend(
  situacao: SituacaoAviseMeDto,
  opcoes: { usuario?: object | null; respostaInscricao?: Response } = {},
) {
  const chamadas: Chamada[] = [];
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      const metodo = init?.method ?? 'GET';
      chamadas.push({ url, metodo });
      if (url === '/backend/autenticacao') {
        return opcoes.usuario === null
          ? new Response(null, { status: 401 })
          : Response.json(opcoes.usuario ?? CLIENTE);
      }
      if (url === `/backend/aviseme/produto/${SKU}` && metodo === 'GET') return Response.json(situacao);
      if (url.endsWith('/inscricao') && metodo === 'POST') {
        return opcoes.respostaInscricao ?? Response.json({ inscritoEm: '2026-11-20T10:00:00Z', posicao: 3 });
      }
      if (url.endsWith('/usar-reserva')) {
        return Response.json({ id: 7, produtoNome: 'Nico Robin', reservaStatus: 'USADA' });
      }
      return new Response(null, { status: 404 });
    }),
  );
  return chamadas;
}

function renderizar() {
  const roteador = createMemoryRouter(
    [{ path: '/catalogo/:id', element: <AviseMeButton sku={SKU} nome="Nico Robin" /> }],
    { initialEntries: [`/catalogo/${SKU}`] },
  );
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
}

const ELEGIVEL: SituacaoAviseMeDto = { exibirBotao: true, inscrito: false, posicao: null, reserva: null };

describe('Botão Avise-me (T-P21 · RN001 a RN003)', () => {
  beforeEach(() => clienteConsultas.clear());
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('convida o visitante a entrar', async () => {
    simularBackend(ELEGIVEL, { usuario: null });
    renderizar();
    expect(await screen.findByRole('link', { name: 'Entre para ser avisado' })).toHaveAttribute(
      'href',
      `/login?retorno=${encodeURIComponent(`/catalogo/${SKU}`)}`,
    );
  });

  it('inscreve o cliente e mostra a posição na fila', async () => {
    const chamadas = simularBackend(ELEGIVEL);
    const usuario = userEvent.setup();
    renderizar();
    await usuario.click(await screen.findByRole('button', { name: 'Avise-me quando chegar' }));
    expect(
      await screen.findByText('Você entrou na fila do Avise-me de Nico Robin (posição 3).'),
    ).toBeInTheDocument();
    expect(chamadas).toContainEqual({ url: `/backend/aviseme/produto/${SKU}/inscricao`, metodo: 'POST' });
  });

  it('mostra em faixa a recusa de inscrição duplicada (RN002)', async () => {
    simularBackend(ELEGIVEL, {
      respostaInscricao: Response.json(
        { mensagem: 'o cliente já possui aviso para este produto' },
        { status: 409 },
      ),
    });
    const usuario = userEvent.setup();
    renderizar();
    await usuario.click(await screen.findByRole('button', { name: 'Avise-me quando chegar' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('o cliente já possui aviso para este produto');
  });

  it('mostra a posição e permite cancelar quando já está na fila', async () => {
    simularBackend({ exibirBotao: true, inscrito: true, posicao: 2, reserva: null });
    renderizar();
    expect(await screen.findByText('Você está na fila · posição 2')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Cancelar aviso' })).toBeInTheDocument();
  });

  it('oferece usar a reserva de 30 minutos (RN003)', async () => {
    const chamadas = simularBackend({
      exibirBotao: false,
      inscrito: false,
      posicao: null,
      reserva: { notificacao: 7, expiraEm: '2026-11-20T13:30:00Z' },
    });
    const usuario = userEvent.setup();
    renderizar();
    expect(await screen.findByText(/Reservado para você até/)).toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Usar minha reserva' }));
    expect(chamadas).toContainEqual({ url: '/backend/aviseme/notificacoes/7/usar-reserva', metodo: 'POST' });
  });

  it('some quando o produto não é elegível', async () => {
    simularBackend({ exibirBotao: false, inscrito: false, posicao: null, reserva: null });
    renderizar();
    await waitFor(() =>
      expect(clienteConsultas.getQueryData(['aviseme', 'produto', SKU])).toBeDefined(),
    );
    expect(screen.queryByRole('region', { name: 'Avise-me' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button')).not.toBeInTheDocument();
  });
});
