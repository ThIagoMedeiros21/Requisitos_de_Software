import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useAviseMeUiStore } from '../../../../stores/aviseMeUiStore';
import { RestockAlertPreview } from '../../catalog/components/RestockAlertPreview';
import type { LoteDetalheDto, LoteDisparoDto } from '../types/adminAviseMe.types';

const ADMIN = { usuario: 'a', aviseMeAdm: { buscar: true } };

const LOTE: LoteDisparoDto = {
  id: 5,
  sku: 'PRD-BB-OP01',
  produtoNome: 'Booster Box OP-01',
  origem: 'REPOSICAO',
  quantidadeReposta: 2,
  atendidos: 2,
  restantesNaFila: 1,
  unidadesLivres: 0,
  disparadoEm: '2026-11-20T13:00:00Z',
};

const DETALHE: LoteDetalheDto = {
  lote: LOTE,
  notificacoes: [
    {
      id: 1,
      cliente: 'lucas',
      criadaEm: '2026-11-20T13:00:00Z',
      leitura: 'LIDA',
      reservaStatus: 'USADA',
      reservaExpiraEm: '2026-11-20T13:30:00Z',
      convertidaEm: '2026-11-20T14:00:00Z',
      envios: [
        { canal: 'PLATAFORMA', destino: 'lucas', enviadoEm: '2026-11-20T13:00:00Z' },
        { canal: 'EMAIL', destino: 'lucas@tcghub.com', enviadoEm: '2026-11-20T13:00:00Z' },
        { canal: 'PUSH', destino: 'lucas', enviadoEm: '2026-11-20T13:00:00Z' },
      ],
    },
  ],
};

function simularBackend(usuario: object = ADMIN, urls: string[] = []) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      urls.push(url);
      if (url === '/backend/autenticacao') return Response.json(usuario);
      if (url.startsWith('/backend/adm/aviseme/painel')) {
        return Response.json({
          aguardando: 4,
          produtosComFila: 2,
          enviadas: 8,
          convertidas: 1,
          taxaConversao: '12.50',
        });
      }
      if (url === '/backend/adm/aviseme/filas') {
        return Response.json([
          {
            sku: 'PRD-BB-OP01',
            nome: 'Booster Box OP-01',
            estoque: 0,
            visibilidade: 'ESGOTADO',
            aviseMeHabilitado: true,
            inscritos: 3,
          },
        ]);
      }
      if (url === '/backend/adm/aviseme/filas/PRD-BB-OP01') {
        return Response.json([
          { posicao: 1, cliente: 'ricardo', inscritoEm: '2026-11-19T10:00:00Z' },
          { posicao: 2, cliente: 'thiago', inscritoEm: '2026-11-19T11:00:00Z' },
        ]);
      }
      if (url === '/backend/adm/aviseme/lotes') return Response.json([LOTE]);
      if (url === '/backend/adm/aviseme/lotes/5') return Response.json(DETALHE);
      if (url.startsWith('/backend/adm/aviseme/previa/')) {
        return Response.json({ quantidade: 2, atendidos: ['ricardo', 'thiago'], restantes: 1, livres: 0 });
      }
      return new Response(null, { status: 404 });
    }),
  );
  return urls;
}

function renderizar(elemento: React.ReactNode | null, caminho = '/adm/avise-me') {
  const roteador = elemento
    ? createMemoryRouter([{ path: '/', element: elemento }], { initialEntries: ['/'] })
    : createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
}

describe('Avise-me do administrador (T-P24, T-P25 · RN003, RN005 a RN007)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useAviseMeUiStore.getState().resetarEstadoUi();
  });
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('bloqueia quem não é ADMINISTRADOR (RN007)', async () => {
    simularBackend({ usuario: 'ricardo', aviseMeAdm: { buscar: false } });
    renderizar(null);
    expect(
      await screen.findByRole('heading', { name: 'Acesso restrito a administradores' }),
    ).toBeInTheDocument();
  });

  it('mostra indicadores, filas em ordem e lotes com envios por canal', async () => {
    const urls = simularBackend();
    const usuario = userEvent.setup();
    renderizar(null);

    expect(await screen.findByRole('heading', { name: 'Avise-me' })).toBeInTheDocument();
    expect(await screen.findByTestId('kpi-Aguardando na fila')).toHaveTextContent('4');
    expect(screen.getByTestId('kpi-Taxa de conversão')).toHaveTextContent('12,50%');
    expect(screen.getByRole('link', { name: 'Avise-me' })).toHaveAttribute('aria-current', 'page');

    await usuario.click(await screen.findByRole('button', { name: 'Ver fila' }));
    const fila = await screen.findByRole('list', { name: 'Fila de PRD-BB-OP01' });
    expect(within(fila).getAllByRole('listitem').map((item) => item.textContent)).toEqual([
      expect.stringContaining('ricardo'),
      expect.stringContaining('thiago'),
    ]);

    await usuario.click(screen.getByRole('tab', { name: 'Lotes de disparo' }));
    await usuario.click(await screen.findByRole('button', { name: 'Detalhes' }));
    const envios = await screen.findByRole('list', { name: 'Envios para lucas' });
    expect(within(envios).getAllByRole('listitem').map((item) => item.textContent)).toEqual([
      expect.stringContaining('Plataforma'),
      expect.stringContaining('E-mail'),
      expect.stringContaining('Push'),
    ]);
    expect(screen.getByText(/Convertida em/)).toBeInTheDocument();

    await usuario.type(screen.getByLabelText('Início do período'), '2026-11-01');
    expect(urls.some((url) => url.includes('/painel?inicio=2026-11-01'))).toBe(true);
  });

  it('prévia da reposição no catálogo lista quem será avisado (T-P25)', async () => {
    simularBackend();
    renderizar(<RestockAlertPreview sku="PRD-BB-OP01" acrescimo={2} />);
    expect(await screen.findByRole('status', { name: 'Prévia do Avise-me' })).toHaveTextContent(
      '3 clientes na fila; 2 serão avisados (ricardo, thiago), 1 continua na fila, 0 unidades ficam livres.',
    );
  });

  it('prévia some sem acréscimo de estoque', () => {
    const urls = simularBackend();
    renderizar(<RestockAlertPreview sku="PRD-BB-OP01" acrescimo={0} />);
    expect(screen.queryByRole('status')).not.toBeInTheDocument();
    expect(urls.some((url) => url.includes('/previa/'))).toBe(false);
  });
});
