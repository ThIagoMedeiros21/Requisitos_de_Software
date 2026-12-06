import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useToastStore } from '../../../../stores/useToastStore';
import { useWishlistUiStore } from '../../../../stores/wishlistUiStore';
import { carregarWishlistPublica } from '../api/wishlistQueries';
import type { WishlistPublicaDto } from '../types/wishlist.types';
import { SharedWishlistPage } from './SharedWishlistPage';

const wishlistPublicaMock: WishlistPublicaDto = {
  proprietarioUsuario: 'ricardo',
  proprietarioApelido: 'ZoroTC',
  tokenPublico: 'tok-ricardo-wishlist',
  destinatarioPossuiEnderecoValido: true,
  totalDesejos: 2,
  prontosParaPresente: 1,
  aguardandoReposicao: 1,
  itens: [
    {
      itemWishlistId: 'IWL-1',
      cartaId: 'OP01-016',
      condicaoDesejada: 'Near Mint',
      quantidadeDesejada: 2,
      quantidadeReservada: 0,
      quantidadeAdquirida: 0,
      quantidadeRestante: 2,
      disponivel: true,
      podePresentear: true,
      menorPrecoCompativel: 18.5,
      variantesCompativeis: [
        {
          produtoId: 'PRD-OP01-016-NM',
          nome: 'Nami (Near Mint)',
          condicao: 'Near Mint',
          precoAtual: 18.5,
          quantidadeDisponivel: 8,
        },
      ],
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
    },
    {
      itemWishlistId: 'IWL-3',
      cartaId: 'OP01-047',
      condicaoDesejada: 'Played',
      quantidadeDesejada: 1,
      quantidadeReservada: 0,
      quantidadeAdquirida: 0,
      quantidadeRestante: 1,
      disponivel: false,
      podePresentear: false,
      menorPrecoCompativel: null,
      variantesCompativeis: [],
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
    },
  ],
};

function renderizarPublica(token = 'tok-ricardo-wishlist') {
  const roteador = createMemoryRouter(
    [
      {
        path: '/loja/wishlist/publica/:token',
        loader: carregarWishlistPublica,
        element: <SharedWishlistPage />,
      },
      { path: '/login', element: <div>Tela de Login</div> },
      { path: '/loja/checkout', element: <div>Checkout do Pedido</div> },
      { path: '/catalogo', element: <div>Catálogo da Loja</div> },
    ],
    { initialEntries: [`/loja/wishlist/publica/${token}`] },
  );
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('SharedWishlistPage & GiftCheckoutModal (R-P14)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useWishlistUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('renderiza leitura pública com sigilo de endereço e redireciona anônimo para /login ao presentear', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/wishlist/publica/tok-ricardo-wishlist') {
          return Response.json(wishlistPublicaMock);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    const roteador = renderizarPublica();

    expect(await screen.findByRole('heading', { name: '@ZoroTC' })).toBeInTheDocument();
    expect(screen.getByText('Colecionador Verificado')).toBeInTheDocument();
    expect(screen.getByText('Token: tok-ricardo-wishlist')).toBeInTheDocument();
    expect(screen.getByText('Total de Desejos: 2')).toBeInTheDocument();
    expect(screen.getByText('Restante para presentear: 2 de 2')).toBeInTheDocument();

    // Sigilo absoluto & zero termos proibidos
    expect(screen.queryByText(/Av\. Paulista|01310-100/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/Escrow|Boleto|Painel do Administrador/i)).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /Comprar para @ZoroTC/i }));
    await waitFor(() => {
      expect(roteador.state.location.pathname).toBe('/login');
    });
    expect(roteador.state.location.search).toContain(
      'retorno=%2Floja%2Fwishlist%2Fpublica%2Ftok-ricardo-wishlist',
    );
  });

  it('exibe tela privada/revogada em token 404 (RN003)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/wishlist/publica/token-invalido') {
          return Response.json(
            { mensagem: 'Wishlist pública não encontrada ou compartilhamento revogado' },
            { status: 404 },
          );
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizarPublica('token-invalido');
    expect(
      await screen.findByText(
        'Esta wishlist é privada ou teve o link de compartilhamento revogado pelo proprietário.',
      ),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Explorar Catálogo/i })).toHaveAttribute(
      'href',
      '/catalogo',
    );
  });

  it('permite visitante autenticado simular resumo e criar pedido de presente sem Boleto/Escrow (RN007/RN009)', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url === '/backend/autenticacao') {
        return Response.json({
          usuario: 'lucas',
          wishlist: { incluir: true, buscar: true, alterar: true, excluir: true },
        });
      }
      if (url === '/backend/loja/wishlist/publica/tok-ricardo-wishlist') {
        return Response.json(wishlistPublicaMock);
      }
      if (url === '/backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes/resumo') {
        return Response.json({
          subtotalProdutos: 18.5,
          valorFrete: 15.0,
          valorDesconto: 0.93,
          valorTotal: 32.57,
          prazoEntregaDias: 7,
          metodoPagamento: 'PIX',
          modalidadeFrete: 'PAC',
          destinoMascarado: 'Endereço protegido do destinatário',
        });
      }
      if (url === '/backend/loja/wishlist/publica/tok-ricardo-wishlist/presentes') {
        return Response.json({
          pedidoId: 'PED-PRES-1',
          comprador: 'lucas',
          destinatario: 'ricardo',
          tipo: 'PRESENTE',
          status: 'PENDENTE',
        });
      }
      return new Response(null, { status: 404 });
    });

    vi.stubGlobal('fetch', fetchMock);

    const user = userEvent.setup();
    const roteador = renderizarPublica();

    await user.click(await screen.findByRole('button', { name: /Comprar para @ZoroTC/i }));
    const dialog = await screen.findByRole('dialog');

    expect(
      await within(dialog).findByText('Endereço protegido do destinatário'),
    ).toBeInTheDocument();
    expect(within(dialog).queryByText(/Escrow|Boleto/i)).not.toBeInTheDocument();
    expect(fetchMock).not.toHaveBeenCalledWith(
      expect.stringContaining('/backend/loja/frete/simular'),
      expect.anything(),
    );

    await user.click(
      within(dialog).getByRole('button', { name: /Confirmar e Ir para Pagamento/i }),
    );
    await waitFor(() => {
      expect(roteador.state.location.pathname).toBe('/loja/checkout');
    });
    expect(roteador.state.location.search).toBe('?pedidoId=PED-PRES-1');
  });

  it('bloqueia compra de presente quando destinatário não possui endereço válido (RN008)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return Response.json({ usuario: 'lucas' });
        }
        if (url === '/backend/loja/wishlist/publica/tok-sem-end') {
          return Response.json({
            ...wishlistPublicaMock,
            tokenPublico: 'tok-sem-end',
            destinatarioPossuiEnderecoValido: false,
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizarPublica('tok-sem-end');

    await user.click(await screen.findByRole('button', { name: /Comprar para @ZoroTC/i }));
    const dialog = await screen.findByRole('dialog');

    expect(
      within(dialog).getByText(
        'Não é possível iniciar compra de presente porque o destinatário ainda não possui endereço de entrega válido cadastrado.',
      ),
    ).toBeInTheDocument();
    expect(
      within(dialog).getByRole('button', { name: /Confirmar e Ir para Pagamento/i }),
    ).toBeDisabled();
  });
});
