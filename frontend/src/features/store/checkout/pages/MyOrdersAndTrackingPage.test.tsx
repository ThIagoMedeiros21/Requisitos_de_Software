import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { PedidoDetalheDto, PedidoResumoDto } from '../types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const resumoBase: PedidoResumoDto = {
  pedidoId: 'PED-1001',
  comprador: 'ricardo',
  destinatario: 'Ricardo Freitas',
  tipo: 'COMPRA_DIRETA',
  status: 'PAGO',
  metodoPagamentoAtual: 'PIX',
  subtotalProdutos: 200,
  valorFrete: 20,
  valorDesconto: 10,
  valorTotal: 210,
  freteModalidade: 'PAC',
  fretePrazoDias: 5,
  statusEnvio: 'EM_TRANSITO',
  codigoRastreio: 'BR123456789',
  quantidadeItens: 2,
  criadoEm: '2026-11-30T17:00:00Z',
  expiraEm: '2026-11-30T17:30:00Z',
  pagoEm: '2026-11-30T17:05:00Z',
  itens: [
    {
      produtoId: 'PRD-OP01-003-NM',
      cartaId: 'OP01-003',
      nomeProduto: 'Monkey.D.Luffy (Near Mint)',
      quantidade: 2,
      precoUnitario: 100,
      subtotalItem: 200,
      card_image: null,
    },
  ],
};

const detalheBase: PedidoDetalheDto = {
  pedidoId: 'PED-1001',
  comprador: 'ricardo',
  destinatario: 'Ricardo Freitas',
  tipo: 'COMPRA_DIRETA',
  status: 'PAGO',
  metodoPagamentoAtual: 'PIX',
  tentativaVigenteId: 'TENT-1',
  subtotalProdutos: 200,
  valorFrete: 20,
  valorDesconto: 10,
  valorTotal: 210,
  criadoEm: '2026-11-30T17:00:00Z',
  expiraEm: '2026-11-30T17:30:00Z',
  pagoEm: '2026-11-30T17:05:00Z',
  enderecoEntrega: {
    cep: '01310-100',
    logradouro: 'Av. Paulista',
    numero: '1000',
    complemento: 'Apto 42',
    bairro: 'Bela Vista',
    cidade: 'São Paulo',
    uf: 'SP',
  },
  frete: { modalidade: 'PAC', valor: 20, prazoDias: 5 },
  envio: {
    status: 'EM_TRANSITO',
    codigoRastreio: 'BR123456789',
    postadoEm: '2026-11-30T18:00:00Z',
    entregueEm: null,
  },
  itens: resumoBase.itens,
  tentativas: [
    {
      tentativaId: 'TENT-1',
      metodo: 'PIX',
      valor: 210,
      status: 'APROVADA',
      referenciaExterna: 'GW-1',
      criadoEm: '2026-11-30T17:00:00Z',
      finalizadoEm: '2026-11-30T17:05:00Z',
    },
  ],
  eventos: [
    {
      tipoEvento: 'PEDIDO_CRIADO',
      descricao: 'Pedido criado com reserva de 30 minutos.',
      ocorridoEm: '2026-11-30T17:00:00Z',
    },
    {
      tipoEvento: 'PAGAMENTO_APROVADO',
      descricao: 'Pagamento aprovado via PIX.',
      ocorridoEm: '2026-11-30T17:05:00Z',
    },
  ],
  conciliacoes: [
    {
      conciliacaoId: 'CONC-1',
      tentativaId: 'TENT-ANTIGA',
      metodo: 'CARTAO',
      valorRecebido: 220,
      valorEsperado: 210,
      motivo: 'Confirmação tardia de tentativa invalidada encaminhada para estorno.',
      status: 'REGISTRADA',
      referenciaExterna: 'GW-OLD',
      registradoEm: '2026-11-30T17:06:00Z',
    },
  ],
};

describe('MyOrdersPage e OrderTrackingPage (R-P08 / R-P09)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('lista pedidos privados, exibe rastreamento BR123456789, conciliação e reembolsa invalidando F003 sem Escrow', async () => {
    let pedidoAtual = detalheBase;
    const invalidateSpy = vi.spyOn(clienteConsultas, 'invalidateQueries');

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
          });
        }
        if (url.startsWith('/backend/loja/pedidos') && !url.includes('PED-')) {
          return Response.json([resumoBase]);
        }
        if (url === '/backend/loja/pedidos/PED-1001') {
          return Response.json(pedidoAtual);
        }
        if (url === '/backend/loja/pedidos/PED-1001/reembolsar' && init?.method === 'POST') {
          pedidoAtual = { ...pedidoAtual, status: 'REEMBOLSADO' };
          return Response.json(pedidoAtual);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/pedidos');

    expect(await screen.findByRole('heading', { name: 'Meus Pedidos' })).toBeInTheDocument();
    expect(screen.getByText('Pedido #PED-1001')).toBeInTheDocument();
    expect(screen.getByText('BR123456789')).toBeInTheDocument();
    expect(screen.queryByText(/Escrow/i)).not.toBeInTheDocument();

    await user.click(screen.getByRole('link', { name: 'Acompanhar Pedido' }));

    expect(await screen.findByRole('heading', { name: 'Pedido #PED-1001' })).toBeInTheDocument();
    expect(screen.getAllByText('BR123456789').length).toBeGreaterThanOrEqual(1);
    expect(screen.getByText(/Av\. Paulista, 1000/)).toBeInTheDocument();
    expect(screen.getByText(/Confirmação tardia de tentativa invalidada/)).toBeInTheDocument();
    expect(screen.queryByText(/Escrow/i)).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Solicitar Reembolso' }));
    expect(await screen.findByText('Reembolsado')).toBeInTheDocument();
    expect(invalidateSpy).toHaveBeenCalledWith({
      queryKey: ['comunidade', 'avaliacao-produto'],
    });
  });

  it('trata 403 Forbidden ao consultar pedido de outro usuário (RN009)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
          });
        }
        if (url === '/backend/loja/pedidos/PED-99') {
          return Response.json(
            { mensagem: 'Você não possui autorização para consultar este pedido.' },
            { status: 403 },
          );
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/loja/pedidos/PED-99');

    expect(
      await screen.findByText('Você não possui autorização para consultar este pedido.'),
    ).toBeInTheDocument();
  });
});
