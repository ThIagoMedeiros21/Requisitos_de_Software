import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useReviewsUiStore } from '../../../../stores/reviewsUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { DetalheProdutoLojaDto } from '../../../store/checkout/types/store.types';
import type { DetalheAvaliacoesCartaDto } from '../types/reviews.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const PRODUTO_ZORO: DetalheProdutoLojaDto = {
  produtoId: 'PRD-OP01-001-NM',
  cartaId: 'OP01-001',
  colecaoId: 'OP-01',
  nome: 'Roronoa Zoro (Near Mint)',
  tipoProduto: 'CARTA_AVULSA',
  condicao: 'Near Mint',
  cor: 'Vermelho',
  raridade: 'L',
  tipoCarta: 'Leader',
  precoAtual: 25.5,
  pesoGramas: 10,
  ativo: true,
  quantidadeTotal: 5,
  quantidadeReservada: 0,
  quantidadeDisponivel: 5,
  card_set_id: 'OP01-001',
  card_name: 'Roronoa Zoro',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'L',
  card_color: 'Red',
  card_type: 'Leader',
  card_cost: '0',
  card_power: '5000',
  sub_types: 'Supernovas',
  counter_amount: 0,
  attribute: 'Slash',
  market_price: 25.5,
  inventory_price: 20.0,
  card_image_id: 'OP01-001',
  card_image: null,
  mediaAvaliacao: 0.0,
  quantidadeAvaliacoes: 0,
  variantes: [
    {
      produtoId: 'PRD-OP01-001-NM',
      condicao: 'Near Mint',
      precoAtual: 25.5,
      quantidadeDisponivel: 5,
    },
  ],
};

function detalheBase(
  parcial: Partial<DetalheAvaliacoesCartaDto> = {},
): DetalheAvaliacoesCartaDto {
  return {
    carta: {
      produtoId: 'OP01-001',
      card_set_id: 'OP01-001',
      card_name: 'Roronoa Zoro',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      rarity: 'L',
      card_color: 'Red',
      card_type: 'Leader',
      card_cost: null,
      card_power: '5000',
      market_price: 25.5,
      inventory_price: 20.0,
      card_image_id: 'OP01-001',
      card_image: null,
    },
    resumo: {
      produtoId: 'OP01-001',
      media: 0.0,
      quantidadeValida: 0,
      distribuicao: { '5': 0, '4': 0, '3': 0, '2': 0, '1': 0 },
    },
    podeAvaliar: true,
    motivoInelegibilidade: null,
    minhaAvaliacao: null,
    comprasDoUsuario: [
      {
        id: '1',
        pedidoId: 'PED-1001',
        produtoId: 'OP01-001',
        paga: true,
        reembolsada: false,
        elegivel: true,
        atualizadoEm: '2026-11-23T10:00:00Z',
      },
    ],
    avaliacoes: [],
    ...parcial,
  };
}

describe('Avaliações Embutidas em /catalogo/:produtoId e ReviewFormModal (F003)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useReviewsUiStore.getState().resetarEstadoUi();
    useGuestCartStore.getState().limpar();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('redireciona /comunidade/avaliacoes/:id para /catalogo/:id, valida nota 1..5, preserva estado ao cancelar, salva Compra Verificada e exibe pedidos reais', async () => {
    let estado = detalheBase();
    let chamadasAvaliar = 0;

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({
            usuario: 'lucas',
            carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
            avaliacaoProduto: {
              incluir: true,
              buscar: true,
              alterar: true,
              excluir: false,
              avaliar: true,
            },
          });
        }
        if (url === '/backend/loja/carrinho') {
          return Response.json({
            carrinhoId: 'CAR-1',
            usuario: 'lucas',
            quantidadeTotalItens: 0,
            pesoTotalGramas: 0,
            subtotalProdutos: 0,
            itens: [],
          });
        }
        if (url === '/backend/loja/catalogo/produtos/OP01-001') {
          return Response.json(PRODUTO_ZORO);
        }
        if (url === '/backend/comunidade/avaliacao-produto/OP01-001/pesquisa') {
          return Response.json(estado);
        }
        if (
          url === '/backend/comunidade/avaliacao-produto/OP01-001/avaliar' &&
          init?.method === 'POST'
        ) {
          chamadasAvaliar += 1;
          const corpo = JSON.parse(String(init.body)) as { nota: number; comentario: string | null };
          const novaAvaliacao = {
            id: '55',
            usuario: 'lucas',
            apelido: 'LucasTC',
            produtoId: 'OP01-001',
            nota: corpo.nota,
            comentario: corpo.comentario,
            compraVerificada: true,
            selo: 'compra verificada',
            valida: true,
            avaliadoEm: '2026-11-23T15:00:00Z',
          };
          estado = {
            ...estado,
            minhaAvaliacao: novaAvaliacao,
            avaliacoes: [novaAvaliacao],
            resumo: {
              produtoId: 'OP01-001',
              media: corpo.nota,
              quantidadeValida: 1,
              distribuicao: {
                '5': corpo.nota === 5 ? 1 : 0,
                '4': corpo.nota === 4 ? 1 : 0,
                '3': corpo.nota === 3 ? 1 : 0,
                '2': corpo.nota === 2 ? 1 : 0,
                '1': corpo.nota === 1 ? 1 : 0,
              },
            },
          };
          return Response.json(novaAvaliacao);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    const roteador = renderizar('/comunidade/avaliacoes/OP01-001');

    expect(
      await screen.findByRole('heading', { name: 'Roronoa Zoro (Near Mint)' }),
    ).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/catalogo/OP01-001');
    // Sem CommunitySubNav na página unificada do produto
    expect(screen.queryByRole('navigation', { name: 'Navegação da Comunidade' })).not.toBeInTheDocument();

    expect(
      await screen.findByText('Esta carta ainda não possui avaliações da comunidade.'),
    ).toBeInTheDocument();
    expect(screen.getAllByText('0.0').length).toBeGreaterThanOrEqual(2);

    // Abre modal e tenta salvar sem selecionar nota (RN003: 1..5)
    await user.click(screen.getByRole('button', { name: /Avaliar Carta/i }));
    const dialogo = await screen.findByRole('dialog');
    await user.click(within(dialogo).getByRole('button', { name: 'Salvar Avaliação' }));
    expect(
      within(dialogo).getByText('Selecione uma nota entre 1 e 5 estrelas.'),
    ).toBeInTheDocument();
    expect(chamadasAvaliar).toBe(0);

    // Seleciona 4 estrelas, digita rascunho e clica em Cancelar (RN002: descarta sem salvar)
    await user.click(within(dialogo).getByRole('button', { name: '4 estrelas' }));
    await user.type(within(dialogo).getByLabelText(/Seu Comentário/i), 'Rascunho descartado');
    await user.click(within(dialogo).getByRole('button', { name: 'Cancelar' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(chamadasAvaliar).toBe(0);

    // Reabre modal, seleciona 5 estrelas e salva com sucesso (RN006: Compra Verificada)
    await user.click(screen.getByRole('button', { name: /Avaliar Carta/i }));
    const dialogo2 = await screen.findByRole('dialog');
    await user.click(within(dialogo2).getByRole('button', { name: '5 estrelas' }));
    await user.type(within(dialogo2).getByLabelText(/Seu Comentário/i), 'Excelente para torneio!');
    await user.click(within(dialogo2).getByRole('button', { name: 'Salvar Avaliação' }));

    expect(await screen.findByText('Excelente para torneio!')).toBeInTheDocument();
    expect(screen.getByText('✓ Compra Verificada')).toBeInTheDocument();
    expect(chamadasAvaliar).toBe(1);

    // Expande seção real de pedidos verificados (links reais para /pedidos)
    await user.click(screen.getByRole('button', { name: /Meus Pedidos Verificados desta Carta/i }));
    const principal = screen.getByRole('main');
    expect(within(principal).getByText('PED-1001')).toBeInTheDocument();
    expect(within(principal).getByText('Pago • Elegível')).toBeInTheDocument();
    expect(within(principal).getByRole('link', { name: /Ver pedido/i })).toHaveAttribute(
      'href',
      '/pedidos/PED-1001',
    );
    expect(within(principal).getByRole('link', { name: 'Meus Pedidos' })).toHaveAttribute(
      'href',
      '/pedidos',
    );
  });

  it('exibe avaliações públicas para visitante anônimo sem Meus Pedidos e direciona Avaliar para /login', async () => {
    const estadoVisitante = detalheBase({
      podeAvaliar: false,
      motivoInelegibilidade: 'Faça login para avaliar cartas compradas na loja',
      comprasDoUsuario: [],
      avaliacoes: [
        {
          id: '9',
          usuario: 'ricardo',
          apelido: 'ZoroTC',
          produtoId: 'OP01-001',
          nota: 5,
          comentario: 'Arte incrível!',
          compraVerificada: true,
          selo: 'compra verificada',
          valida: true,
          avaliadoEm: '2026-11-23T12:00:00Z',
        },
      ],
      resumo: {
        produtoId: 'OP01-001',
        media: 5.0,
        quantidadeValida: 1,
        distribuicao: { '5': 1, '4': 0, '3': 0, '2': 0, '1': 0 },
      },
    });

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/catalogo/produtos/OP01-001') {
          return Response.json({ ...PRODUTO_ZORO, mediaAvaliacao: 5.0, quantidadeAvaliacoes: 1 });
        }
        if (url === '/backend/comunidade/avaliacao-produto/OP01-001/pesquisa') {
          return Response.json(estadoVisitante);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    const roteador = renderizar('/catalogo/OP01-001');

    expect(await screen.findByText('Arte incrível!')).toBeInTheDocument();
    expect(screen.getByText('✓ Compra Verificada')).toBeInTheDocument();
    expect(
      screen.queryByRole('button', { name: /Meus Pedidos Verificados desta Carta/i }),
    ).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /Entrar para Avaliar/i }));
    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('?retorno=%2Fcatalogo%2FOP01-001');
  });
});
