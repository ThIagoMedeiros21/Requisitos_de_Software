import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type {
  CarrinhoDto,
  EnderecoClienteDto,
  PedidoDetalheDto,
} from '../types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('CartPage e CheckoutPage (R-P03 a R-P07)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('executa fluxo de carrinho, endereço, criação do pedido, troca CARTAO->PIX, recusa, aprovação invalidando F003 e zero Boleto/Escrow', async () => {
    let carrinhoEstado: CarrinhoDto = {
      carrinhoId: 'CAR-1',
      usuario: 'ricardo',
      quantidadeTotalItens: 2,
      pesoTotalGramas: 400,
      subtotalProdutos: 200.0,
      itens: [
        {
          produtoId: 'PRD-OP01-003-NM',
          cartaId: 'OP01-003',
          nome: 'Monkey.D.Luffy (Near Mint)',
          tipoProduto: 'CARTA_AVULSA',
          condicao: 'Near Mint',
          precoUnitario: 100.0,
          quantidade: 2,
          subtotalItem: 200.0,
          pesoGramas: 200,
          quantidadeDisponivel: 3,
          card_image: null,
        },
      ],
    };

    let enderecosEstado: EnderecoClienteDto[] = [
      {
        enderecoId: 'END-1',
        destinatario: 'Ricardo Freitas',
        cep: '01310-100',
        logradouro: 'Av. Paulista',
        numero: '1000',
        complemento: null,
        bairro: 'Bela Vista',
        cidade: 'São Paulo',
        uf: 'SP',
        principal: true,
      },
    ];

    const expiraFuturo = new Date(Date.now() + 25 * 60 * 1000).toISOString();
    let pedidoEstado: PedidoDetalheDto | null = null;
    const invalidateSpy = vi.spyOn(clienteConsultas, 'invalidateQueries');

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            enderecoCliente: { incluir: true, buscar: true, alterar: true, excluir: true },
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json(carrinhoEstado);
        }
        if (url === '/backend/loja/carrinho/itens/alterar' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as { produtoId: string; quantidade: number };
          carrinhoEstado = {
            ...carrinhoEstado,
            quantidadeTotalItens: corpo.quantidade,
            pesoTotalGramas: 200 * corpo.quantidade,
            subtotalProdutos: 100 * corpo.quantidade,
            itens: [
              {
                ...carrinhoEstado.itens[0]!,
                quantidade: corpo.quantidade,
                subtotalItem: 100 * corpo.quantidade,
              },
            ],
          };
          return Response.json(carrinhoEstado);
        }
        if (url === '/backend/loja/enderecos') {
          return Response.json(enderecosEstado);
        }
        if (url === '/backend/loja/enderecos/incluir' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as Omit<EnderecoClienteDto, 'enderecoId'>;
          const novo: EnderecoClienteDto = { ...corpo, enderecoId: 'END-2' };
          enderecosEstado = [...enderecosEstado, novo];
          return Response.json(novo);
        }
        if (url.startsWith('/backend/loja/frete/simular')) {
          return Response.json({
            cep: '01310-100',
            pesoTotalGramas: carrinhoEstado.pesoTotalGramas,
            modalidade: 'PAC',
            valor: 20.0,
            prazoDias: 5,
            opcoes: [
              { modalidade: 'PAC', valor: 20.0, prazoDias: 5 },
              { modalidade: 'SEDEX', valor: 32.0, prazoDias: 2 },
            ],
          });
        }
        if (url === '/backend/loja/pedidos/resumo' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as {
            modalidadeFrete: string;
            metodoPagamento: string;
          };
          const frete = corpo.modalidadeFrete === 'SEDEX' ? 32.0 : 20.0;
          const desc =
            corpo.metodoPagamento === 'PIX'
              ? Number((carrinhoEstado.subtotalProdutos * 0.05).toFixed(2))
              : 0;
          return Response.json({
            subtotalProdutos: carrinhoEstado.subtotalProdutos,
            valorFrete: frete,
            valorDesconto: desc,
            valorTotal: carrinhoEstado.subtotalProdutos + frete - desc,
            prazoEntregaDias: corpo.modalidadeFrete === 'SEDEX' ? 2 : 5,
            metodoPagamento: corpo.metodoPagamento,
            modalidadeFrete: corpo.modalidadeFrete,
          });
        }
        if (url === '/backend/loja/pedidos/incluir' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as {
            enderecoId: string;
            modalidadeFrete: string;
            metodoPagamento: string;
          };
          const end = enderecosEstado.find((e) => e.enderecoId === corpo.enderecoId)!;
          const desc = corpo.metodoPagamento === 'PIX' ? 10.0 : 0.0;
          pedidoEstado = {
            pedidoId: 'PED-1001',
            comprador: 'ricardo',
            destinatario: end.destinatario,
            tipo: 'COMPRA_DIRETA',
            status: 'PENDENTE',
            metodoPagamentoAtual: corpo.metodoPagamento,
            tentativaVigenteId: 'TENT-1',
            subtotalProdutos: 200.0,
            valorFrete: 20.0,
            valorDesconto: desc,
            valorTotal: 220.0 - desc,
            criadoEm: new Date().toISOString(),
            expiraEm: expiraFuturo,
            pagoEm: null,
            enderecoEntrega: {
              cep: end.cep,
              logradouro: end.logradouro,
              numero: end.numero,
              complemento: end.complemento,
              bairro: end.bairro,
              cidade: end.cidade,
              uf: end.uf,
            },
            frete: { modalidade: corpo.modalidadeFrete, valor: 20.0, prazoDias: 5 },
            envio: {
              status: 'AGUARDANDO_PAGAMENTO',
              codigoRastreio: null,
              postadoEm: null,
              entregueEm: null,
            },
            itens: [
              {
                produtoId: 'PRD-OP01-003-NM',
                cartaId: 'OP01-003',
                nomeProduto: 'Monkey.D.Luffy (Near Mint)',
                quantidade: 2,
                precoUnitario: 100.0,
                subtotalItem: 200.0,
                card_image: null,
              },
            ],
            tentativas: [
              {
                tentativaId: 'TENT-1',
                metodo: corpo.metodoPagamento,
                valor: 220.0 - desc,
                status: 'PENDENTE',
                referenciaExterna: null,
                criadoEm: new Date().toISOString(),
                finalizadoEm: null,
              },
            ],
            eventos: [],
            conciliacoes: [],
          };
          return Response.json(pedidoEstado);
        }
        if (url === '/backend/loja/pedidos/PED-1001') {
          return Response.json(pedidoEstado);
        }
        if (url === '/backend/loja/pedidos/PED-1001/recusar-pagamento' && init?.method === 'POST') {
          pedidoEstado = {
            ...pedidoEstado!,
            tentativas: pedidoEstado!.tentativas.map((t) =>
              t.tentativaId === pedidoEstado!.tentativaVigenteId
                ? { ...t, status: 'RECUSADA', finalizadoEm: new Date().toISOString() }
                : t,
            ),
          };
          return Response.json(pedidoEstado);
        }
        if (url === '/backend/loja/pedidos/PED-1001/tentativas' && init?.method === 'POST') {
          const corpo = JSON.parse(String(init.body)) as { metodo: string };
          const desc = corpo.metodo === 'PIX' ? 10.0 : 0.0;
          const novoTotal = 220.0 - desc;
          const novaId = `TENT-${pedidoEstado!.tentativas.length + 1}`;
          pedidoEstado = {
            ...pedidoEstado!,
            metodoPagamentoAtual: corpo.metodo,
            tentativaVigenteId: novaId,
            valorDesconto: desc,
            valorTotal: novoTotal,
            tentativas: [
              ...pedidoEstado!.tentativas.map((t) =>
                t.status === 'PENDENTE' ? { ...t, status: 'INVALIDADA' } : t,
              ),
              {
                tentativaId: novaId,
                metodo: corpo.metodo,
                valor: novoTotal,
                status: 'PENDENTE',
                referenciaExterna: null,
                criadoEm: new Date().toISOString(),
                finalizadoEm: null,
              },
            ],
          };
          return Response.json(pedidoEstado);
        }
        if (
          url === '/backend/loja/pedidos/PED-1001/confirmar-pagamento' &&
          init?.method === 'POST'
        ) {
          pedidoEstado = {
            ...pedidoEstado!,
            status: 'PAGO',
            pagoEm: new Date().toISOString(),
            tentativas: pedidoEstado!.tentativas.map((t) =>
              t.tentativaId === pedidoEstado!.tentativaVigenteId
                ? { ...t, status: 'APROVADA', finalizadoEm: new Date().toISOString() }
                : t,
            ),
          };
          return Response.json(pedidoEstado);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/loja/carrinho');

    expect(await screen.findByRole('heading', { name: 'Meu Carrinho' })).toBeInTheDocument();
    expect(screen.queryByText(/Boleto|Escrow/i)).not.toBeInTheDocument();

    // Testa erro local quando excede estoque disponível (3 -> 4)
    await user.click(screen.getByLabelText(/Aumentar quantidade de Monkey\.D\.Luffy/i));
    expect(screen.getByLabelText(/^Quantidade de Monkey\.D\.Luffy/i)).toHaveTextContent('3');
    await user.click(screen.getByLabelText(/Aumentar quantidade de Monkey\.D\.Luffy/i));
    expect(await screen.findByRole('alert')).toHaveTextContent(/Estoque disponível: 3/i);

    // Volta para 2 e vai para checkout
    await user.click(screen.getByLabelText(/Diminuir quantidade de Monkey\.D\.Luffy/i));
    await user.click(screen.getByRole('button', { name: 'Ir para Checkout' }));

    expect(await screen.findByRole('heading', { name: 'Revisão e Entrega' })).toBeInTheDocument();
    expect(screen.queryByText(/Boleto|Escrow/i)).not.toBeInTheDocument();

    // Abre seletor e cadastra novo endereço (R-P04 / R-P05)
    await user.click(screen.getByRole('button', { name: 'Alterar' }));
    const modalSeletor = await screen.findByRole('dialog', { name: /Selecionar Endereço/i });
    await user.click(
      within(modalSeletor).getByRole('button', { name: /\+ Adicionar Novo Endereço/i }),
    );

    const modalForm = await screen.findByRole('dialog', { name: /Novo Endereço de Entrega/i });
    await user.type(within(modalForm).getByLabelText(/Nome do Destinatário/i), 'Ricardo Loja');
    await user.type(within(modalForm).getByLabelText(/CEP/i), '01305000');
    await user.type(within(modalForm).getByLabelText(/Logradouro/i), 'Rua Augusta');
    await user.type(within(modalForm).getByLabelText(/Número/i), '500');
    await user.type(within(modalForm).getByLabelText(/Bairro/i), 'Consolação');
    await user.type(within(modalForm).getByLabelText(/Cidade/i), 'São Paulo');
    await user.click(within(modalForm).getByRole('button', { name: 'Salvar Endereço' }));
    await user.click(within(modalSeletor).getByRole('button', { name: 'Confirmar Endereço' }));

    // Seleciona Cartão de Crédito para criar pedido e validar troca CARTAO -> PIX (RN004 / RN007 / RN010)
    await user.click(screen.getByRole('radio', { name: /Cartão de Crédito/i }));
    await user.click(screen.getByRole('button', { name: /Finalizar Pedido/i }));

    expect(await screen.findByRole('heading', { name: 'Forma de Pagamento' })).toBeInTheDocument();
    expect(screen.getByText(/Rua Augusta, 500/i)).toBeInTheDocument();

    // Simula recusa (R-P07 / RN007)
    await user.click(screen.getByRole('button', { name: 'Simular Recusa de Pagamento' }));
    expect(await screen.findByText('Falha na Tentativa de Pagamento')).toBeInTheDocument();
    expect(screen.getByText('RECUSADA')).toBeInTheDocument();

    // Troca para PIX após recusa (RN004 5% desconto no subtotal: 200 - 10 + 20 = 210)
    await user.click(screen.getByRole('button', { name: /Trocar para PIX/i }));
    expect(await screen.findByText(/TENT-2 • PIX/i)).toBeInTheDocument();
    expect(screen.getAllByText(/210,00/).length).toBeGreaterThanOrEqual(1);

    // Troca método com tentativa pendente vigente -> invalida TENT-2 (RN010) e retorna para PIX
    await user.click(screen.getByRole('radio', { name: /Cartão de Crédito/i }));
    expect(await screen.findByText('INVALIDADA')).toBeInTheDocument();
    expect(screen.getAllByText(/220,00/).length).toBeGreaterThanOrEqual(1);

    await user.click(screen.getByRole('radio', { name: /PIX Instantâneo/i }));
    expect(await screen.findByText(/TENT-4 • PIX/i)).toBeInTheDocument();
    expect(screen.getAllByText(/210,00/).length).toBeGreaterThanOrEqual(1);

    // Confirma pagamento e verifica invalidação de F003
    await user.click(screen.getByRole('button', { name: /Confirmar Pagamento & Concluir Pedido/i }));
    expect(await screen.findByRole('heading', { name: 'Pagamento Aprovado!' })).toBeInTheDocument();
    expect(invalidateSpy).toHaveBeenCalledWith({
      queryKey: ['comunidade', 'avaliacao-produto'],
    });
  });

  it('bloqueia nova tentativa quando pedido está expirado ou cancelado (RN008)', async () => {
    const pedidoExpirado: PedidoDetalheDto = {
      pedidoId: 'PED-EXP',
      comprador: 'ricardo',
      destinatario: 'Ricardo Freitas',
      tipo: 'COMPRA_DIRETA',
      status: 'CANCELADO',
      metodoPagamentoAtual: 'PIX',
      tentativaVigenteId: 'TENT-1',
      subtotalProdutos: 100,
      valorFrete: 20,
      valorDesconto: 5,
      valorTotal: 115,
      criadoEm: '2026-11-30T10:00:00Z',
      expiraEm: '2026-11-30T10:30:00Z',
      pagoEm: null,
      enderecoEntrega: {
        cep: '01310-100',
        logradouro: 'Av. Paulista',
        numero: '1000',
        complemento: null,
        bairro: 'Bela Vista',
        cidade: 'São Paulo',
        uf: 'SP',
      },
      frete: { modalidade: 'PAC', valor: 20, prazoDias: 5 },
      envio: {
        status: 'CANCELADO',
        codigoRastreio: null,
        postadoEm: null,
        entregueEm: null,
      },
      itens: [],
      tentativas: [],
      eventos: [],
      conciliacoes: [],
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'ricardo',
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            enderecoCliente: { incluir: true, buscar: true, alterar: true, excluir: true },
            pedido: { incluir: true, buscar: true, alterar: true, excluir: false, reembolsar: true },
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'ricardo',
            quantidadeTotalItens: 0,
            pesoTotalGramas: 0,
            subtotalProdutos: 0,
            itens: [],
          });
        }
        if (url === '/backend/loja/enderecos') {
          return Response.json([]);
        }
        if (url === '/backend/loja/pedidos/PED-EXP') {
          return Response.json(pedidoExpirado);
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/loja/checkout?pedidoId=PED-EXP');

    expect(await screen.findByText('Prazo de Reserva Encerrado')).toBeInTheDocument();
    expect(
      screen.queryByRole('button', { name: /Confirmar Pagamento/i }),
    ).not.toBeInTheDocument();
    expect(
      screen.queryByRole('button', { name: /Tentar Pagamento Novamente/i }),
    ).not.toBeInTheDocument();
  });
});
