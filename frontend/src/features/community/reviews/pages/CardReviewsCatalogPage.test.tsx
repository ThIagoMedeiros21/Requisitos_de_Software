import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { CatalogoLojaDto } from '../../../store/checkout/types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const CATALOGO_UNIFICADO: CatalogoLojaDto = {
  produtos: [
    {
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
      mediaAvaliacao: 4.5,
      quantidadeAvaliacoes: 2,
    },
    {
      produtoId: 'PRD-OP05-119-NM',
      cartaId: 'OP05-119',
      colecaoId: 'OP-05',
      nome: 'Monkey.D.Luffy (Near Mint)',
      tipoProduto: 'CARTA_AVULSA',
      condicao: 'Near Mint',
      cor: 'Roxo',
      raridade: 'SEC',
      tipoCarta: 'Character',
      precoAtual: 180.0,
      pesoGramas: 10,
      ativo: true,
      quantidadeTotal: 3,
      quantidadeReservada: 0,
      quantidadeDisponivel: 3,
      card_set_id: 'OP05-119',
      card_name: 'Monkey.D.Luffy',
      set_id: 'OP-05',
      set_name: 'Awakening of the New Era',
      rarity: 'SEC',
      card_color: 'Purple',
      card_type: 'Character',
      card_cost: '10',
      card_power: '12000',
      sub_types: 'Straw Hat Crew',
      counter_amount: 0,
      attribute: 'Strike',
      market_price: 180.0,
      inventory_price: 165.0,
      card_image_id: 'OP05-119',
      card_image: null,
      mediaAvaliacao: 0.0,
      quantidadeAvaliacoes: 0,
    },
  ],
  filtrosDisponiveis: {
    colecoes: ['OP-01', 'OP-05'],
    cores: ['Vermelho', 'Roxo'],
    raridades: ['L', 'SEC'],
    tipos: ['Leader', 'Character'],
  },
};

describe('Catálogo Unificado com Estrelas F003 e Alias /comunidade/avaliacoes', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useStoreUiStore.getState().resetarEstadoUi();
    useGuestCartStore.getState().limpar();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('redireciona alias /comunidade/avaliacoes para /catalogo e exibe médias 4.5 (2) e 0.0 (Sem avaliações)', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url.startsWith('/backend/loja/catalogo/produtos')) {
          return Response.json(CATALOGO_UNIFICADO);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const roteador = renderizar('/comunidade/avaliacoes');

    expect(await screen.findByRole('heading', { name: 'Catálogo de Cartas' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/catalogo');
    expect(screen.getByRole('link', { name: 'Roronoa Zoro (Near Mint)' })).toHaveAttribute(
      'href',
      '/catalogo/PRD-OP01-001-NM',
    );
    expect(screen.getByText('4.5')).toBeInTheDocument();
    expect(screen.getByText('(2)')).toBeInTheDocument();
    expect(screen.getByText('0.0')).toBeInTheDocument();
    expect(screen.getByText('(Sem avaliações)')).toBeInTheDocument();
  });
});
