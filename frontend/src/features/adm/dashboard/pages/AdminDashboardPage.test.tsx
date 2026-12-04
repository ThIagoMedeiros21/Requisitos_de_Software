import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useDashboardUiStore } from '../../../../stores/dashboardUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { PainelDto, SnapshotDto } from '../types/adminDashboard.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const ADMIN = { usuario: 'a', dashboardAdm: { buscar: true, exportar: true } };

const PAINEL: PainelDto = {
  inicio: '2026-11-16',
  fim: '2026-11-22',
  inicioAnterior: '2026-11-09',
  fimAnterior: '2026-11-15',
  granularidade: 'DIA',
  receitaLiquida: '1200.00',
  receitaLiquidaAnterior: '1000.00',
  variacaoReceitaLiquida: '20.00',
  ticketMedio: '150.00',
  taxaFalha: { ocorrencias: 1, total: 10, percentual: '10.00' },
  taxaReembolso: { ocorrencias: 1, total: 8, percentual: '12.50' },
  pedidos: 10,
  pedidosPagos: 8,
  unidadesVendidas: 14,
  totalEventos: 30,
  serie: [
    {
      grupo: '2026-11-16',
      receita: '400.00',
      grupoAnterior: '2026-11-09',
      receitaAnterior: '300.00',
    },
    {
      grupo: '2026-11-17',
      receita: '800.00',
      grupoAnterior: '2026-11-10',
      receitaAnterior: '700.00',
    },
  ],
  ranking: [
    {
      posicao: 1,
      produto: {
        sku: 'PRD-OP01-001',
        nome: 'Zoro Líder',
        colecao: 'OP-01',
        categoria: 'CARTA_AVULSA',
      },
      unidades: 6,
      unidadesAnteriores: 4,
      crescimento: '50.00',
      receita: '600.00',
      unidadesPorGrupo: [2, 4],
    },
    {
      posicao: 2,
      produto: {
        sku: 'PRD-OP02-BOX',
        nome: 'Booster OP-02',
        colecao: 'OP-02',
        categoria: 'BOOSTER_BOX',
      },
      unidades: 2,
      unidadesAnteriores: 0,
      crescimento: null,
      receita: '600.00',
      unidadesPorGrupo: [1, 1],
    },
  ],
  colecoes: [
    { colecao: 'OP-01', receita: '600.00' },
    { colecao: 'OP-02', receita: '600.00' },
  ],
  categorias: [
    { categoria: 'CARTA_AVULSA', receita: '600.00', percentual: '50.00' },
    { categoria: 'BOOSTER_BOX', receita: '600.00', percentual: '50.00' },
    { categoria: 'DECK', receita: '0.00', percentual: '0.00' },
  ],
};

const OPCOES = {
  colecoes: ['OP-01', 'OP-02'],
  categorias: ['CARTA_AVULSA', 'BOOSTER_BOX', 'DECK'],
  tiposEvento: ['VENDA', 'REEMBOLSO'],
  produtos: [
    { sku: 'PRD-OP01-001', nome: 'Zoro Líder', colecao: 'OP-01', categoria: 'CARTA_AVULSA' },
  ],
  tiposDashboard: ['VENDAS_RECEITA', 'CATALOGO_ESTOQUE'],
};

function snapshot(codigo: string, extra: Partial<SnapshotDto> = {}): SnapshotDto {
  return {
    codigo,
    tipo: 'VENDAS_RECEITA',
    inicio: '2026-11-16',
    fim: '2026-11-22',
    colecao: null,
    tipoEvento: null,
    categoria: null,
    granularidade: 'DIA',
    tabelaDestino: 'analitico.vendas_receita',
    totalRegistros: 30,
    hash: 'a'.repeat(64),
    versaoEsquema: '1.0',
    exportadoEm: '2026-11-22T12:00:00Z',
    exportadoPor: 'a',
    metricas: [{ nome: 'receitaLiquida', valor: '1200.00' }],
    ...extra,
  };
}

type Chamada = { url: string; corpo: unknown };

function simularBackend(chamadas: Chamada[], urls: string[] = [], exportarDuplicado = false) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      urls.push(url);
      if (init?.method === 'POST') {
        chamadas.push({ url, corpo: init.body ? JSON.parse(String(init.body)) : null });
      }
      if (url === '/backend/autenticacao') return Response.json(ADMIN);
      if (url.startsWith('/backend/adm/dashboard/painel')) return Response.json(PAINEL);
      if (url === '/backend/adm/dashboard/opcoes') return Response.json(OPCOES);
      if (url.startsWith('/backend/adm/dashboard/preco/')) {
        return Response.json({
          sku: 'PRD-OP01-001',
          pontos: [
            { data: '2026-11-16', preco: '90.00' },
            { data: '2026-11-20', preco: '100.00' },
          ],
          agrupados: [],
        });
      }
      if (url.startsWith('/backend/adm/dashboard/snapshot/previa')) {
        return Response.json({
          metricas: [{ nome: 'receitaLiquida', valor: '1200.00' }],
          totalRegistros: 30,
        });
      }
      if (url === '/backend/adm/dashboard/snapshot/exportar') {
        return exportarDuplicado
          ? Response.json(
              { mensagem: 'já existe um snapshot com o mesmo hash de integridade' },
              { status: 409 },
            )
          : Response.json(snapshot('SNAP-003'));
      }
      if (url.startsWith('/backend/adm/dashboard/snapshot/pesquisa')) {
        return Response.json([
          snapshot('SNAP-001'),
          snapshot('SNAP-002', { hash: 'b'.repeat(64) }),
          snapshot('SNAP-003', { tipo: 'CATALOGO_ESTOQUE', hash: 'c'.repeat(64) }),
        ]);
      }
      if (url.startsWith('/backend/adm/dashboard/snapshot/comparacao')) {
        return Response.json({
          primeiro: snapshot('SNAP-001'),
          segundo: snapshot('SNAP-002'),
          linhas: [
            {
              metrica: 'receitaLiquida',
              valorPrimeiro: '1000.00',
              valorSegundo: '1200.00',
              variacao: '20.00',
            },
            { metrica: 'pedidos', valorPrimeiro: '0.00', valorSegundo: '4.00', variacao: null },
          ],
        });
      }
      return new Response(null, { status: 404 });
    }),
  );
}

describe('Dashboard de vendas (T3 · adm/F004)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useDashboardUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('bloqueia quem não é ADMINISTRADOR (RN009)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) =>
        String(input) === '/backend/autenticacao'
          ? Response.json({ usuario: 'ricardo', dashboardAdm: { buscar: false, exportar: false } })
          : new Response(null, { status: 403 }),
      ),
    );
    renderizar('/adm/dashboard');
    expect(
      await screen.findByRole('heading', { name: 'Acesso restrito a administradores' }),
    ).toBeInTheDocument();
  });

  it('mostra indicadores, série, ranking, coleções e categorias do período (RN001–RN006)', async () => {
    const urls: string[] = [];
    simularBackend([], urls);
    const usuario = userEvent.setup();
    renderizar('/adm/dashboard');

    expect(await screen.findByRole('heading', { name: 'Dashboard de Vendas' })).toBeInTheDocument();
    expect(await screen.findByTestId('kpi-Receita líquida')).toHaveTextContent('1.200,00');
    expect(screen.getByRole('article', { name: 'Receita líquida' })).toHaveTextContent('+20,00%');
    expect(screen.getByTestId('kpi-Taxa de reembolso')).toHaveTextContent('12,50%');
    expect(
      screen.getByText('16/11/2026 a 22/11/2026 · comparado a 09/11/2026 a 15/11/2026'),
    ).toBeInTheDocument();

    const ranking = screen.getByRole('region', { name: 'Ranking de produtos' });
    expect(within(ranking).getByText('Zoro Líder')).toBeInTheDocument();
    expect(within(ranking).getByText('+50,00%')).toBeInTheDocument();
    expect(within(ranking).getByTitle('Sem vendas no período anterior')).toHaveTextContent('—');

    const categorias = screen.getByRole('region', { name: 'Distribuição por categoria' });
    expect(within(categorias).getByText('Total: 100,00%')).toBeInTheDocument();
    expect(within(categorias).queryByText('Deck')).not.toBeInTheDocument();
    expect(await screen.findByText(/Último preço:/)).toHaveTextContent('R$ 100,00');
    expect(screen.getByRole('link', { name: 'Dashboard' })).toHaveAttribute('aria-current', 'page');

    await usuario.click(screen.getByRole('radio', { name: 'Semana' }));
    await usuario.selectOptions(screen.getByLabelText('Coleção'), 'OP-01');
    expect(
      urls.some((u) => u.includes('granularidade=SEMANA') && u.includes('colecao=OP-01')),
    ).toBe(true);
  });

  it('não consulta o painel com período invalido e mostra a mensagem (RN001)', async () => {
    const urls: string[] = [];
    simularBackend([], urls);
    const usuario = userEvent.setup();
    renderizar('/adm/dashboard');
    await screen.findByTestId('kpi-Receita líquida');

    await usuario.type(screen.getByLabelText('Período de'), '2026-11-22');
    await usuario.type(screen.getByLabelText('Período até'), '2026-11-16');
    expect(
      await screen.findByText('A data inicial não pode ser posterior à data final.'),
    ).toBeInTheDocument();
    expect(
      urls.some(
        (u) =>
          u.includes('/painel') && u.includes('inicio=2026-11-22') && u.includes('fim=2026-11-16'),
      ),
    ).toBe(false);
    expect(screen.getByRole('button', { name: 'Exportar snapshot' })).toBeDisabled();
  });

  it('exporta o snapshot com prefixo analitico. e mostra a faixa de sucesso (RN007)', async () => {
    const chamadas: Chamada[] = [];
    simularBackend(chamadas);
    const usuario = userEvent.setup();
    renderizar('/adm/dashboard');
    await screen.findByTestId('kpi-Receita líquida');

    await usuario.click(screen.getByRole('button', { name: 'Exportar snapshot' }));
    const modal = await screen.findByRole('dialog', { name: 'Exportar snapshot' });
    expect(await within(modal).findByText('Receita líquida')).toBeInTheDocument();
    expect(
      within(modal).getByText('O snapshot não poderá ser alterado depois de exportado.'),
    ).toBeInTheDocument();
    await usuario.click(within(modal).getByRole('button', { name: 'Exportar' }));

    expect(
      await screen.findByText(
        'Snapshot SNAP-003 exportado para analitico.vendas_receita (1 métricas).',
      ),
    ).toBeInTheDocument();
    expect(chamadas).toContainEqual({
      url: '/backend/adm/dashboard/snapshot/exportar',
      corpo: expect.objectContaining({
        tipo: 'VENDAS_RECEITA',
        tabelaDestino: 'analitico.vendas_receita',
        granularidade: 'DIA',
      }),
    });
  });

  it('mantém o modal aberto com a faixa de hash duplicado (RN007)', async () => {
    simularBackend([], [], true);
    const usuario = userEvent.setup();
    renderizar('/adm/dashboard');
    await screen.findByTestId('kpi-Receita líquida');

    await usuario.click(screen.getByRole('button', { name: 'Exportar snapshot' }));
    const modal = await screen.findByRole('dialog', { name: 'Exportar snapshot' });
    await within(modal).findByText('Receita líquida');
    await usuario.click(within(modal).getByRole('button', { name: 'Exportar' }));
    expect(
      await within(modal).findByText('já existe um snapshot com o mesmo hash de integridade'),
    ).toBeInTheDocument();
  });

  it('compara só dois snapshots do mesmo tipo (RN008)', async () => {
    const urls: string[] = [];
    simularBackend([], urls);
    const usuario = userEvent.setup();
    renderizar('/adm/dashboard/snapshots');

    expect(
      await screen.findByRole('heading', { name: 'Snapshots Exportados' }),
    ).toBeInTheDocument();
    const comparar = await screen.findByRole('button', { name: /Comparar/ });
    await usuario.click(await screen.findByLabelText('Selecionar SNAP-001'));
    await usuario.click(screen.getByLabelText('Selecionar SNAP-003'));
    expect(
      screen.getByText('Os snapshots devem ser do mesmo tipo de dashboard.'),
    ).toBeInTheDocument();
    expect(comparar).toBeDisabled();
    expect(screen.getByLabelText('Selecionar SNAP-002')).toBeDisabled();

    await usuario.click(screen.getByLabelText('Selecionar SNAP-003'));
    await usuario.click(screen.getByLabelText('Selecionar SNAP-002'));
    expect(comparar).toBeEnabled();
    await usuario.click(comparar);

    const painel = await screen.findByRole('region', { name: 'Comparação de snapshots' });
    expect(await within(painel).findByText('SNAP-001 → SNAP-002')).toBeInTheDocument();
    expect(within(painel).getByText('+20,00%')).toBeInTheDocument();
    expect(within(painel).getByTitle('O primeiro valor é zero')).toHaveTextContent('—');
    expect(urls).toContain(
      '/backend/adm/dashboard/snapshot/comparacao?codigos=SNAP-001&codigos=SNAP-002',
    );

    await usuario.click(screen.getByRole('button', { name: 'SNAP-001' }));
    const detalhe = screen.getByRole('region', { name: 'Detalhe do snapshot SNAP-001' });
    expect(within(detalhe).getByText('a'.repeat(64))).toBeInTheDocument();
    expect(within(detalhe).queryByRole('textbox')).not.toBeInTheDocument();
  });
});
