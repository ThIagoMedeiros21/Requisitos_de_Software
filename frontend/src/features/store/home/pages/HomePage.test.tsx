import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../../../../lib/queryClient';
import { rotas } from '../../../../routes';
import { useGuestCartStore } from '../../../../stores/guestCartStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type { VitrinePublicaDto } from '../../checkout/types/store.types';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

const VITRINE_MOCK: VitrinePublicaDto = {
  bannerSlides: [
    {
      id: 'promo-grand-line',
      tipo: 'PROMOCAO',
      badge: 'DESTAQUE GRAND LINE',
      titulo: 'Monkey.D.Luffy — Manga SEC',
      subtitulo: 'Awakening of the New Era • Oferta Especial',
      imagemFundo: '/banners/promo-grand-line.png',
      imagemCarta: 'https://optcgapi.com/media/static/Card_Images/OP05-119_p1.jpg',
      videoUrl: null,
      precoOriginal: 590.0,
      precoPromocional: 490.0,
      ctaTexto: 'Ver Promoção no Catálogo',
      ctaLink: '/catalogo/PRD-OP05-119-NM',
      aberturaNumero: null,
      artista: null,
      episodios: null,
    },
    {
      id: 'op-26',
      tipo: 'ABERTURA_VIDEO',
      badge: 'OP. 26 • ANIMETHEMES',
      titulo: 'UUUUUS!',
      subtitulo: 'Hiroshi Kitadani • Episódios 1089 a 1122',
      imagemFundo: 'https://s4.anilist.co/file/anilistcdn/media/anime/banner/21-wf37VakJmZqs.jpg',
      imagemCarta: null,
      videoUrl: 'https://v.animethemes.moe/OnePiece-OP26.webm',
      precoOriginal: null,
      precoPromocional: null,
      ctaTexto: 'Explorar Aberturas',
      ctaLink: '/comunidade/aberturas',
      aberturaNumero: 26,
      artista: 'Hiroshi Kitadani',
      episodios: '1089 a 1122',
    },
  ],
  secoesTematicas: [
    {
      id: 'waifus',
      titulo: 'Waifus',
      subtitulo: 'Destaques femininos colecionáveis de One Piece TCG',
      ctaLink: '/catalogo?termo=Yamato',
      produtos: [
        {
          produtoId: 'PRD-OP01-121-NM',
          cartaId: 'OP01-121',
          colecaoId: 'OP-01',
          nome: 'Yamato (Near Mint)',
          tipoProduto: 'CARTA_AVULSA',
          condicao: 'Near Mint',
          cor: 'Verde',
          raridade: 'SEC',
          tipoCarta: 'Character',
          precoAtual: 165.0,
          pesoGramas: 10,
          ativo: true,
          quantidadeTotal: 4,
          quantidadeReservada: 0,
          quantidadeDisponivel: 4,
          card_set_id: 'OP01-121',
          card_name: 'Yamato',
          set_id: 'OP-01',
          set_name: 'Romance Dawn',
          rarity: 'SEC',
          card_color: 'Green',
          card_type: 'Character',
          card_cost: '5',
          card_power: '5000',
          sub_types: 'Land of Wano',
          counter_amount: 1000,
          attribute: 'Strike',
          market_price: 165.0,
          inventory_price: 150.0,
          card_image_id: 'OP01-121',
          card_image: 'https://optcgapi.com/media/static/Card_Images/OP01-121.jpg',
          mediaAvaliacao: 4.8,
          quantidadeAvaliacoes: 5,
        },
      ],
    },
  ],
};

describe('HomePage Pública e HeroMediaBanner', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useGuestCartStore.getState().limpar();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('carrega vitrine pública sem exigir login, alterna slide de vídeo com controle de som e permite adicionar ao carrinho de visitante', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/vitrine') {
          return Response.json(VITRINE_MOCK);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/');

    // Slide promocional inicial
    expect(
      await screen.findByRole('heading', { name: 'Monkey.D.Luffy — Manga SEC' }),
    ).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Ver Promoção no Catálogo/i })).toHaveAttribute(
      'href',
      '/catalogo/PRD-OP05-119-NM',
    );
    // Navbar pública com Entrar / Criar Conta e Carrinho sempre visível
    expect(screen.getByRole('link', { name: 'Entrar' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Criar Conta' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Carrinho de Compras' })).toHaveAttribute(
      'href',
      '/carrinho',
    );

    // Avança para o slide de vídeo da abertura OP 26 e alterna som
    await user.click(screen.getByRole('button', { name: 'Próximo slide' }));
    expect(await screen.findByRole('heading', { name: 'UUUUUS!' })).toBeInTheDocument();

    const botaoSom = screen.getByRole('button', { name: 'Ativar som do vídeo' });
    expect(botaoSom).toHaveAttribute('aria-pressed', 'false');
    await user.click(botaoSom);
    expect(
      screen.getByRole('button', { name: 'Desativar som do vídeo' }),
    ).toHaveAttribute('aria-pressed', 'true');

    // Seção temática Waifus com estrela F003 e + Adicionar liberado para visitante
    expect(screen.getByRole('heading', { name: 'Waifus' })).toBeInTheDocument();
    expect(screen.getByText('4.8')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /\+ Adicionar/i }));

    expect(await screen.findByTestId('badge-carrinho-itens')).toHaveTextContent('1');
    expect(useGuestCartStore.getState().itens).toHaveLength(1);
  });
});
