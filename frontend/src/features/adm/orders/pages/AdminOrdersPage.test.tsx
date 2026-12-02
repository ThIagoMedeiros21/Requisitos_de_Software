import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useOrdersUiStore } from '../../../../stores/ordersUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { PedidoDto, PedidoItemDto } from '../types/adminOrders.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const ADMIN = {
  usuario: 'a',
  pedidoAdm: { incluir: false, buscar: true, alterar: true, excluir: false, despachar: true, entregar: true, encerrar: true },
};

const ATRASADO: PedidoItemDto = {
  numero: 'PED-1003',
  cliente: 'Nami',
  email: 'nami@tcghub.com',
  criadoEm: '2026-11-19T10:00:00Z',
  total: '68.00',
  status: 'PAGO',
  statusPagamento: 'APROVADO',
  prioridade: 'ALTA',
};

const CONTAGEM = { CRIADO: 1, PAGO: 2, ENVIADO: 1, ENTREGUE: 3, CANCELADO: 0, REEMBOLSADO: 1, ESTORNADO: 1 };

function pedido(extra: Partial<PedidoDto> = {}): PedidoDto {
  return {
    numero: 'PED-1003',
    cliente: 'Nami',
    email: 'nami@tcghub.com',
    comprador: 'nami',
    metodoPagamento: 'PIX',
    criadoEm: '2026-11-19T10:00:00Z',
    pagoEm: '2026-11-19T10:05:00Z',
    status: 'PAGO',
    statusPagamento: 'APROVADO',
    prioridade: 'ALTA',
    custodia: 'RETIDA',
    valorCustodia: '68.00',
    subtotal: '50.00',
    frete: '18.00',
    desconto: '0.00',
    total: '68.00',
    itens: [{ produto: 'PRD-OP01-003-NM', nome: 'Monkey.D.Luffy (Near Mint)', quantidade: 2, precoUnitario: '25.00', subtotal: '50.00' }],
    endereco: {
      logradouro: 'Av. Paulista',
      numero: '1000',
      complemento: null,
      bairro: 'Bela Vista',
      cidade: 'São Paulo',
      uf: 'SP',
      cep: '01310-100',
    },
    despacho: null,
    rastreio: [],
    comprovante: null,
    encerramento: null,
    acoes: {
      despachar: true,
      registrarRastreio: false,
      confirmarEntrega: false,
      cancelar: true,
      reembolsar: true,
      revogarTransacao: true,
    },
    ...extra,
  };
}

type Chamada = { url: string; corpo: unknown };

function simularBackend(chamadas: Chamada[], urls: string[] = []) {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
      const url = String(input);
      urls.push(url);
      if (init?.method === 'POST') {
        chamadas.push({ url, corpo: init.body ? JSON.parse(String(init.body)) : null });
      }
      if (url === '/backend/autenticacao') return Response.json(ADMIN);
      if (url.startsWith('/backend/adm/pedido/pesquisa')) {
        return Response.json({ total: 1, pagina: 0, tamanho: 10, contagemPorStatus: CONTAGEM, itens: [ATRASADO] });
      }
      if (url === '/backend/adm/pedido/carteira') {
        return Response.json({
          codigo: 'TCGHUB',
          saldo: '204.00',
          lancamentos: [{ tipo: 'CREDITO_ENTREGA', valor: '68.00', pedido: 'PED-1001', ocorridoEm: '2026-11-20T10:00:00Z' }],
        });
      }
      if (url === '/backend/adm/pedido/PED-1003/visualizacao') return Response.json(pedido());
      if (url === '/backend/adm/pedido/PED-1003/despachar') {
        return Response.json(
          pedido({
            status: 'ENVIADO',
            prioridade: 'NORMAL',
            despacho: { transportadora: 'Correios', codigoRastreio: 'BR123456789BR', dataEnvio: '2026-11-21', previsaoEntrega: '2026-11-28' },
          }),
        );
      }
      if (url === '/backend/adm/pedido/PED-1003/reembolsar') {
        return Response.json(
          pedido({
            status: 'REEMBOLSADO',
            statusPagamento: 'REEMBOLSADO',
            custodia: 'DEVOLVIDA',
            encerramento: { tipo: 'REEMBOLSO', motivo: 'Produto com defeito', responsavel: 'a', ocorridoEm: '2026-11-22T10:00:00Z' },
          }),
        );
      }
      return new Response(null, { status: 404 });
    }),
  );
}

describe('Gestão de pedidos (T2 · adm/F003)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useOrdersUiStore.getState().resetarEstadoUi();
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
          ? Response.json({ usuario: 'ricardo', pedidoAdm: { buscar: false, alterar: false, despachar: false, entregar: false, encerrar: false } })
          : new Response(null, { status: 403 }),
      ),
    );
    renderizar('/adm/pedidos');
    expect(await screen.findByRole('heading', { name: 'Acesso restrito a administradores' })).toBeInTheDocument();
  });

  it('lista os pedidos com abas contadas, carteira e selo de prioridade ALTA (RN002, RN007, RN008)', async () => {
    const urls: string[] = [];
    simularBackend([], urls);
    const usuario = userEvent.setup();
    renderizar('/adm/pedidos');

    expect(await screen.findByRole('heading', { name: 'Gestão de Pedidos' })).toBeInTheDocument();
    expect(await screen.findByText('PED-1003')).toBeInTheDocument();
    expect(screen.getByText('ALTA · despacho vencido')).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Pagos/ })).toHaveTextContent('2');
    expect(screen.getByRole('tab', { name: /Outros/ })).toHaveTextContent('2');
    expect(await screen.findByTestId('saldo-carteira')).toHaveTextContent('204,00');
    expect(screen.getByRole('link', { name: 'Pedidos' })).toHaveAttribute('aria-current', 'page');

    await usuario.click(screen.getByRole('tab', { name: /Outros/ }));
    await usuario.click(await screen.findByRole('button', { name: /Estornado/ }));
    await usuario.type(screen.getByPlaceholderText(/Número do pedido/), 'nami');
    await usuario.click(screen.getByRole('button', { name: 'Buscar' }));
    expect(urls.some((u) => u.includes('status=ESTORNADO') && u.includes('termo=nami'))).toBe(true);
  });

  it('despacha o pedido só com os quatro dados obrigatórios (RN003)', async () => {
    const chamadas: Chamada[] = [];
    simularBackend(chamadas);
    const usuario = userEvent.setup();
    renderizar('/adm/pedidos/PED-1003');

    expect(await screen.findByRole('heading', { name: 'Pedido PED-1003' })).toBeInTheDocument();
    expect(screen.getByText('Monkey.D.Luffy (Near Mint)')).toBeInTheDocument();
    await usuario.click(screen.getByRole('button', { name: 'Despachar' }));
    const modal = await screen.findByRole('dialog', { name: 'Despachar Pedido' });
    const confirmar = within(modal).getByRole('button', { name: 'Confirmar despacho' });
    expect(confirmar).toBeDisabled();

    await usuario.selectOptions(within(modal).getByLabelText(/Transportadora/), 'Correios');
    await usuario.type(within(modal).getByLabelText(/Código de rastreio/), 'BR123456789BR');
    const envio = within(modal).getByLabelText(/Data de envio/);
    await usuario.clear(envio);
    await usuario.type(envio, '2026-11-21');
    await usuario.type(within(modal).getByLabelText(/Previsão de entrega/), '2026-11-28');
    expect(confirmar).toBeEnabled();
    await usuario.click(confirmar);

    expect(await screen.findByText(/despachado pela Correios \(BR123456789BR\)/)).toBeInTheDocument();
    expect(chamadas).toContainEqual({
      url: '/backend/adm/pedido/PED-1003/despachar',
      corpo: { transportadora: 'Correios', codigoRastreio: 'BR123456789BR', dataEnvio: '2026-11-21', previsaoEntrega: '2026-11-28' },
    });
  });

  it('reembolsa com motivo obrigatório e mostra o impacto na custódia e no estoque (RN005, RN007)', async () => {
    const chamadas: Chamada[] = [];
    simularBackend(chamadas);
    const usuario = userEvent.setup();
    renderizar('/adm/pedidos/PED-1003');

    await usuario.click(await screen.findByRole('button', { name: 'Reembolsar' }));
    const modal = await screen.findByRole('dialog', { name: 'Reembolsar Pedido' });
    expect(within(modal).getByText(/unidade\(s\) voltam ao estoque/)).toHaveTextContent('2');
    const confirmar = within(modal).getByRole('button', { name: 'Confirmar' });
    expect(confirmar).toBeDisabled();

    await usuario.type(within(modal).getByLabelText(/Motivo/), 'Produto com defeito');
    await usuario.click(confirmar);

    expect(await screen.findByText(/Pedido reembolsado: R\$\s?68,00 devolvidos ao comprador e 2 unidade/)).toBeInTheDocument();
    expect(chamadas).toContainEqual({ url: '/backend/adm/pedido/PED-1003/reembolsar', corpo: { motivo: 'Produto com defeito' } });
  });

  it('exige a assinatura digital para confirmar a entrega (RN004)', async () => {
    simularBackend([]);
    vi.stubGlobal('fetch', vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url === '/backend/autenticacao') return Response.json(ADMIN);
      return Response.json(
        pedido({
          status: 'ENVIADO',
          acoes: { despachar: false, registrarRastreio: true, confirmarEntrega: true, cancelar: false, reembolsar: true, revogarTransacao: true },
        }),
      );
    }));
    const usuario = userEvent.setup();
    renderizar('/adm/pedidos/PED-1003');

    await usuario.click(await screen.findByRole('button', { name: 'Confirmar entrega' }));
    const modal = await screen.findByRole('dialog', { name: 'Confirmar Entrega' });
    expect(within(modal).getByText('Ação crítica')).toBeInTheDocument();
    await usuario.type(within(modal).getByLabelText(/Nome do recebedor/), 'Nami');
    expect(within(modal).getByLabelText('Quadro de assinatura do recebedor')).toBeInTheDocument();
    expect(within(modal).getByRole('button', { name: 'Confirmar entrega' })).toBeDisabled();
    expect(screen.queryByRole('button', { name: 'Cancelar pedido' })).not.toBeInTheDocument();
  });
});
