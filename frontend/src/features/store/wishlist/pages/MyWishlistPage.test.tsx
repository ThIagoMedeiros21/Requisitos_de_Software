import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import { carregarMinhaWishlist } from '../api/wishlistQueries';
import type { AlertaWishlistDto, ItemWishlistDto, WishlistVisaoDto } from '../types/wishlist.types';
import { MyWishlistPage } from './MyWishlistPage';

function autenticadoRicardo() {
  return {
    usuario: 'ricardo',
    wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
    carrinho: { incluir: true, buscar: true, alterar: true, excluir: true },
  };
}

const itemNami: ItemWishlistDto = {
  itemWishlistId: 'IWL-1',
  cartaId: 'OP01-016',
  condicaoDesejada: 'Near Mint',
  quantidadeDesejada: 2,
  quantidadeReservada: 0,
  quantidadeAdquirida: 0,
  quantidadeRestante: 2,
  precoAlvo: 20.0,
  alertaPrecoAtivo: true,
  alertaEstoqueAtivo: true,
  precoCondicaoAtendida: true,
  estoqueCondicaoAtendida: true,
  disponivel: true,
  menorPrecoCompativel: 18.5,
  quantidadeLojasDisponiveis: 2,
  produtoSugeridoId: 'PRD-OP01-016-NM',
  quantidadePossuidaColecao: 0,
  avisoPosseColecao: null,
  criadoEm: '2026-12-01T10:00:00Z',
  atualizadoEm: '2026-12-01T10:00:00Z',
  variantesCompativeis: [
    {
      produtoId: 'PRD-OP01-016-NM',
      nome: 'Nami (Near Mint)',
      condicao: 'Near Mint',
      precoAtual: 18.5,
      quantidadeDisponivel: 8,
    },
  ],
  notificacoes: [],
  card_set_id: 'OP01-016',
  card_name: 'Nami',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'R',
  card_color: 'Red',
  card_type: 'Character',
  card_cost: '1',
  card_power: '2000',
  sub_types: 'Straw Hat Crew',
  counter_amount: 1000,
  attribute: 'Special',
  market_price: 19.0,
  inventory_price: 18.5,
  card_image_id: 'OP01-016',
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-016.jpg',
};

const itemZoro: ItemWishlistDto = {
  itemWishlistId: 'IWL-2',
  cartaId: 'OP01-001',
  condicaoDesejada: 'Near Mint',
  quantidadeDesejada: 1,
  quantidadeReservada: 0,
  quantidadeAdquirida: 0,
  quantidadeRestante: 1,
  precoAlvo: 60.0,
  alertaPrecoAtivo: true,
  alertaEstoqueAtivo: true,
  precoCondicaoAtendida: false,
  estoqueCondicaoAtendida: true,
  disponivel: true,
  menorPrecoCompativel: 68.9,
  quantidadeLojasDisponiveis: 1,
  produtoSugeridoId: 'PRD-OP01-001-NM',
  quantidadePossuidaColecao: 1,
  avisoPosseColecao: 'Você já possui 1 exemplar desta carta na sua coleção pessoal',
  criadoEm: '2026-12-01T11:00:00Z',
  atualizadoEm: '2026-12-01T11:00:00Z',
  variantesCompativeis: [
    {
      produtoId: 'PRD-OP01-001-NM',
      nome: 'Roronoa Zoro (Near Mint)',
      condicao: 'Near Mint',
      precoAtual: 68.9,
      quantidadeDisponivel: 4,
    },
  ],
  notificacoes: [],
  card_set_id: 'OP01-001',
  card_name: 'Roronoa Zoro',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'L',
  card_color: 'Red',
  card_type: 'Leader',
  card_cost: '0',
  card_power: '5000',
  sub_types: 'Supernovas/Straw Hat Crew',
  counter_amount: 0,
  attribute: 'Slash',
  market_price: 65.0,
  inventory_price: 68.9,
  card_image_id: 'OP01-001',
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-001.jpg',
};

const itemLawIndisponivel: ItemWishlistDto = {
  itemWishlistId: 'IWL-3',
  cartaId: 'OP01-047',
  condicaoDesejada: 'Played',
  quantidadeDesejada: 1,
  quantidadeReservada: 0,
  quantidadeAdquirida: 0,
  quantidadeRestante: 1,
  precoAlvo: null,
  alertaPrecoAtivo: false,
  alertaEstoqueAtivo: true,
  precoCondicaoAtendida: false,
  estoqueCondicaoAtendida: false,
  disponivel: false,
  menorPrecoCompativel: null,
  quantidadeLojasDisponiveis: 0,
  produtoSugeridoId: null,
  quantidadePossuidaColecao: 0,
  avisoPosseColecao: null,
  criadoEm: '2026-12-01T09:00:00Z',
  atualizadoEm: '2026-12-01T09:00:00Z',
  variantesCompativeis: [],
  notificacoes: [],
  card_set_id: 'OP01-047',
  card_name: 'Trafalgar Law',
  set_id: 'OP-01',
  set_name: 'Romance Dawn',
  rarity: 'SR',
  card_color: 'Green',
  card_type: 'Character',
  card_cost: '5',
  card_power: '6000',
  sub_types: 'Heart Pirates',
  counter_amount: 1000,
  attribute: 'Slash',
  market_price: 42.0,
  inventory_price: 40.0,
  card_image_id: 'OP01-047',
  card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-047.jpg',
};

const visaoInicial: WishlistVisaoDto = {
  wishlistId: 'WIS-1',
  usuario: 'ricardo',
  publica: false,
  tokenPublico: null,
  possuiEnderecoEntrega: true,
  totalItens: 3,
  totalAlertasAtivos: 3,
  totalNotificacoesNaoLidas: 1,
  itens: [itemNami, itemZoro, itemLawIndisponivel],
};

const catalogoColecaoMock = {
  cartas: [
    {
      cartaId: 'OP01-003',
      card_set_id: 'OP01-003',
      card_name: 'Monkey.D.Luffy',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      rarity: 'L',
      card_color: 'Red',
      card_type: 'Leader',
      card_cost: '0',
      card_power: '5000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 0,
      attribute: 'Strike',
      market_price: 45.0,
      inventory_price: 40.0,
      card_image_id: 'OP01-003',
      card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-003.jpg',
    },
    {
      cartaId: 'OP01-001',
      card_set_id: 'OP01-001',
      card_name: 'Roronoa Zoro',
      set_id: 'OP-01',
      set_name: 'Romance Dawn',
      rarity: 'L',
      card_color: 'Red',
      card_type: 'Leader',
      card_cost: '0',
      card_power: '5000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 0,
      attribute: 'Slash',
      market_price: 65.0,
      inventory_price: 68.9,
      card_image_id: 'OP01-001',
      card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-001.jpg',
    },
  ],
  colecoes: [{ colecao: 'OP-01', nomeColecao: 'Romance Dawn', totalCatalogado: 2 }],
  idiomas: [{ codigo: 'PORTUGUES', rotulo: 'Português', sigla: 'PT' }],
  condicoes: [
    { codigo: 'NEAR_MINT', rotulo: 'Near Mint', sigla: 'NM' },
    { codigo: 'MINT', rotulo: 'Mint', sigla: 'MT' },
    { codigo: 'PLAYED', rotulo: 'Played', sigla: 'PL' },
  ],
  cotacoes: [],
};

function renderizarPagina() {
  const roteador = createMemoryRouter(
    [
      {
        path: '/loja/wishlist',
        loader: carregarMinhaWishlist,
        element: <MyWishlistPage />,
      },
      { path: '/login', element: <div>Página de Login</div> },
      { path: '/catalogo', element: <div>Catálogo</div> },
    ],
    { initialEntries: ['/loja/wishlist'] },
  );
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('MyWishlistPage (R-P11 / R-P12 / R-P13)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useWishlistUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('renderiza R-P11 com aviso R1 RN007, bloqueio RN004, filtros e exclusões estritas', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(visaoInicial);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizarPagina();

    expect(await screen.findByRole('heading', { name: 'Minha Wishlist' })).toBeInTheDocument();
    expect(screen.getByText(/3 itens monitorados em tempo real/i)).toBeInTheDocument();
    expect(
      screen.getByText('Você já possui 1 exemplar desta carta na sua coleção pessoal'),
    ).toBeInTheDocument();

    expect(screen.getByText('Nami')).toBeInTheDocument();
    expect(screen.getByText('Roronoa Zoro')).toBeInTheDocument();
    expect(screen.getByText('Trafalgar Law')).toBeInTheDocument();

    const botoesIndisponiveis = screen.getAllByRole('button', {
      name: /Indisponível para Compra/i,
    });
    expect(botoesIndisponiveis).toHaveLength(1);
    expect(botoesIndisponiveis[0]).toBeDisabled();

    // Zero termos proibidos
    expect(screen.queryByText(/Escrow|Boleto|Painel do Administrador/i)).not.toBeInTheDocument();

    // Filtrar por Esgotados
    await user.click(screen.getByRole('button', { name: 'Esgotados (1)' }));
    expect(screen.getByText('Trafalgar Law')).toBeInTheDocument();
    expect(screen.queryByText('Nami')).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Todos (3)' }));
    expect(screen.getByText('Nami')).toBeInTheDocument();
  });

  it('alterna compartilhamento privado/público e rotaciona token (RN003)', async () => {
    let estadoAtual: WishlistVisaoDto = { ...visaoInicial };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(estadoAtual);
        }
        if (url === '/backend/loja/wishlist/compartilhamento/habilitar') {
          estadoAtual = { ...estadoAtual, publica: true, tokenPublico: 'tok-abc-1' };
          return Response.json(estadoAtual);
        }
        if (url === '/backend/loja/wishlist/compartilhamento/rotacionar') {
          estadoAtual = { ...estadoAtual, publica: true, tokenPublico: 'tok-abc-2' };
          return Response.json(estadoAtual);
        }
        if (url === '/backend/loja/wishlist/compartilhamento/desabilitar') {
          estadoAtual = { ...estadoAtual, publica: false, tokenPublico: null };
          return Response.json(estadoAtual);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizarPagina();

    const switchCompartilhamento = await screen.findByRole('switch', {
      name: 'Compartilhamento público da wishlist',
    });
    expect(switchCompartilhamento).toHaveAttribute('aria-checked', 'false');

    await user.click(switchCompartilhamento);
    expect(await screen.findByText('/loja/wishlist/publica/tok-abc-1')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /Rotacionar Token/i }));
    expect(await screen.findByText('/loja/wishlist/publica/tok-abc-2')).toBeInTheDocument();

    await user.click(screen.getByRole('switch', { name: 'Compartilhamento público da wishlist' }));
    expect(await screen.findByText('Privada (somente você)')).toBeInTheDocument();
  });

  it('adiciona carta no modal R-P12 com aviso R1 RN007, trata duplicidade 422 e destaca RECÉM-ADICIONADO', async () => {
    let estadoAtual: WishlistVisaoDto = { ...visaoInicial };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(estadoAtual);
        }
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoColecaoMock);
        }
        if (url === '/backend/loja/wishlist/posse/OP01-003') {
          return Response.json({
            cartaId: 'OP01-003',
            totalExemplares: 2,
            possuiExemplares: true,
            mensagem: 'Você já possui 2 exemplares desta carta na sua coleção pessoal.',
          });
        }
        if (url === '/backend/loja/wishlist/posse/OP01-001') {
          return Response.json({
            cartaId: 'OP01-001',
            totalExemplares: 1,
            possuiExemplares: true,
            mensagem: 'Você já possui 1 exemplar desta carta na sua coleção pessoal.',
          });
        }
        if (url === '/backend/loja/wishlist/itens/incluir') {
          const corpo = JSON.parse(String(init?.body ?? '{}')) as {
            cartaId: string;
            condicaoDesejada: string;
            quantidadeDesejada: number;
            precoAlvo: number | null;
          };
          if (corpo.cartaId === 'OP01-001' && corpo.condicaoDesejada === 'Near Mint') {
            return Response.json(
              {
                mensagem: 'A carta OP01-001 na condição Near Mint já existe na wishlist.',
              },
              { status: 422 },
            );
          }
          const novoItem: ItemWishlistDto = {
            ...itemNami,
            itemWishlistId: 'IWL-NEW',
            cartaId: corpo.cartaId,
            card_set_id: corpo.cartaId,
            card_name: 'Monkey.D.Luffy',
            condicaoDesejada: corpo.condicaoDesejada,
            quantidadeDesejada: corpo.quantidadeDesejada,
            quantidadeRestante: corpo.quantidadeDesejada,
            precoAlvo: corpo.precoAlvo,
          };
          estadoAtual = {
            ...estadoAtual,
            totalItens: 4,
            itens: [...estadoAtual.itens, novoItem],
          };
          return Response.json(estadoAtual);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizarPagina();

    await user.click(await screen.findByRole('button', { name: /\+ Adicionar Carta à Wishlist/i }));
    const dialog = await screen.findByRole('dialog');

    expect(
      await within(dialog).findByText(
        'Você já possui 2 exemplares desta carta na sua coleção pessoal.',
      ),
    ).toBeInTheDocument();

    // Testa erro 422 por duplicidade (OP01-001 Near Mint)
    await user.click(within(dialog).getByRole('button', { name: /Roronoa Zoro/i }));
    await user.click(within(dialog).getByRole('button', { name: 'Adicionar à Wishlist' }));
    expect(
      await within(dialog).findByText(
        'A carta OP01-001 na condição Near Mint já existe na wishlist.',
      ),
    ).toBeInTheDocument();

    // Seleciona OP01-003 e envia com sucesso
    await user.click(within(dialog).getByRole('button', { name: /Monkey\.D\.Luffy/i }));
    await user.type(within(dialog).getByLabelText(/Preço Alvo/i), '40.00');
    await user.click(within(dialog).getByRole('button', { name: 'Adicionar à Wishlist' }));

    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(screen.getByText('RECÉM-ADICIONADO')).toBeInTheDocument();
    expect(
      screen.getByText(/Monkey\.D\.Luffy \(OP01-003\) adicionado com sucesso!/i),
    ).toBeInTheDocument();
  });

  it('abre central de alertas R-P13, verifica e marca notificação como lida', async () => {
    let alertasMock: AlertaWishlistDto[] = [
      {
        notificacaoId: 'NWL-1',
        itemWishlistId: 'IWL-1',
        cartaId: 'OP01-016',
        card_name: 'Nami',
        condicaoDesejada: 'Near Mint',
        tipo: 'PRECO',
        mensagem: 'Menor preço de Nami caiu para R$ 18,50 (abaixo de R$ 20,00).',
        criadoEm: '2026-12-03T10:00:00Z',
        lidaEm: null,
      },
    ];
    let estadoAtual: WishlistVisaoDto = { ...visaoInicial };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json(estadoAtual);
        }
        if (url === '/backend/loja/wishlist/alertas') {
          return Response.json(alertasMock);
        }
        if (url === '/backend/loja/wishlist/alertas/verificar') {
          return Response.json(estadoAtual);
        }
        if (url === '/backend/loja/wishlist/alertas/NWL-1/ler') {
          alertasMock = alertasMock.map((a) =>
            a.notificacaoId === 'NWL-1' ? { ...a, lidaEm: '2026-12-03T12:00:00Z' } : a,
          );
          estadoAtual = { ...estadoAtual, totalNotificacoesNaoLidas: 0 };
          return Response.json(estadoAtual);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizarPagina();

    await user.click(await screen.findByRole('button', { name: /Alertas/i }));
    const drawer = await screen.findByRole('dialog');

    expect(
      await within(drawer).findByText(
        'Menor preço de Nami caiu para R$ 18,50 (abaixo de R$ 20,00).',
      ),
    ).toBeInTheDocument();
    expect(within(drawer).getByText(/Histerese \(RN011\)/i)).toBeInTheDocument();

    await user.click(within(drawer).getByRole('button', { name: 'Marcar como lida' }));
    await waitFor(() => {
      expect(
        within(drawer).queryByRole('button', { name: 'Marcar como lida' }),
      ).not.toBeInTheDocument();
    });
    expect(within(drawer).getByText('Lida')).toBeInTheDocument();
  });

  it('exibe estado vazio quando wishlist não tem itens', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json(autenticadoRicardo());
        }
        if (url === '/backend/loja/wishlist') {
          return Response.json({
            ...visaoInicial,
            totalItens: 0,
            totalAlertasAtivos: 0,
            totalNotificacoesNaoLidas: 0,
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizarPagina();
    expect(await screen.findByText('Sua wishlist ainda está vazia')).toBeInTheDocument();
  });
});
