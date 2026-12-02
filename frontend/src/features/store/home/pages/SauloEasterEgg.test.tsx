import { QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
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

const VITRINE_COM_MAIS_FAMOSAS: VitrinePublicaDto = {
  bannerSlides: [],
  secoesTematicas: [
    {
      id: 'mais-famosas',
      titulo: 'Mais Famosas',
      subtitulo: 'Ícones de One Piece TCG mais procurados por colecionadores',
      ctaLink: '/catalogo?ordenacao=MAIOR_PRECO',
      produtos: [
        {
          produtoId: 'PRD-OP05-119-NM',
          cartaId: 'OP05-119',
          colecaoId: 'OP-05',
          nome: 'Monkey.D.Luffy Manga (Near Mint)',
          tipoProduto: 'CARTA_AVULSA',
          condicao: 'Near Mint',
          cor: 'Roxo',
          raridade: 'SEC',
          tipoCarta: 'Character',
          precoAtual: 490.0,
          pesoGramas: 10,
          ativo: true,
          quantidadeTotal: 2,
          quantidadeReservada: 0,
          quantidadeDisponivel: 2,
          card_set_id: 'OP05-119',
          card_name: 'Monkey.D.Luffy Manga',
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
          market_price: 490.0,
          inventory_price: 450.0,
          card_image_id: 'OP05-119',
          card_image: 'https://optcgapi.com/media/static/Card_Images/OP05-119_p1.jpg',
          mediaAvaliacao: 5.0,
          quantidadeAvaliacoes: 3,
        },
      ],
    },
  ],
};

describe('Carta Easter Egg Saulo em Mais Famosas', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useGuestCartStore.getState().limpar();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('exibe a carta Saulo na seção Mais Famosas sem compra/carrinho, toca Overtaken no hover e abre página de detalhes', async () => {
    const playMock = vi.fn().mockResolvedValue(undefined);
    const pauseMock = vi.fn();
    const instanciasAudio: AudioMock[] = [];

    class AudioMock {
      src: string;
      loop = false;
      preload = '';
      volume = 1;
      currentTime = 12;
      play = playMock;
      pause = pauseMock;

      constructor(src: string) {
        this.src = src;
        instanciasAudio.push(this);
      }
    }

    vi.stubGlobal('Audio', AudioMock);
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/vitrine') {
          return Response.json(VITRINE_COM_MAIS_FAMOSAS);
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    renderizar('/');

    const cardSaulo = await screen.findByTestId('card-easter-egg-saulo');
    expect(within(cardSaulo).getByText('Saulo')).toBeInTheDocument();
    expect(within(cardSaulo).getByText(/OP01-121 • Java • SEC/)).toBeInTheDocument();
    // Sem botão de compra/carrinho, sem preço e sem selo "Exibição"
    expect(within(cardSaulo).queryByRole('button', { name: /Adicionar/i })).not.toBeInTheDocument();
    expect(within(cardSaulo).queryByText(/R\$/)).not.toBeInTheDocument();
    expect(within(cardSaulo).queryByText('Exibição')).not.toBeInTheDocument();

    // Hover inicia Overtaken sem exibir rótulos extras sobre a carta
    fireEvent.mouseEnter(cardSaulo);
    await waitFor(() => {
      expect(playMock).toHaveBeenCalledTimes(1);
    });
    expect(instanciasAudio[0]?.src).toBe('/audio/overtaken.mp3');
    expect(instanciasAudio[0]?.loop).toBe(true);
    expect(within(cardSaulo).queryByText(/Tocando: Overtaken/i)).not.toBeInTheDocument();
    expect(within(cardSaulo).queryByText(/Passe o mouse/i)).not.toBeInTheDocument();

    // Sair do hover pausa e reinicia a música
    fireEvent.mouseLeave(cardSaulo);
    expect(pauseMock).toHaveBeenCalledTimes(1);
    expect(instanciasAudio[0]?.currentTime).toBe(0);

    // Clicar abre a página de detalhes e visualização sem opção de compra/carrinho
    await user.click(within(cardSaulo).getByRole('link', { name: 'Ver detalhes' }));

    expect(await screen.findByRole('heading', { name: 'Saulo' })).toBeInTheDocument();
    expect(screen.getByText('Java')).toBeInTheDocument();
    expect(screen.getByText('10000')).toBeInTheDocument();
    expect(screen.getByText('Context Mapper')).toBeInTheDocument();
    expect(screen.getByText('DDD • Linguagem Onipresente')).toBeInTheDocument();
    expect(screen.queryByText(/Trilha Sonora/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/Item Colecionável Especial/i)).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Adicionar ao Carrinho/i })).not.toBeInTheDocument();
    expect(screen.queryByText(/R\$/)).not.toBeInTheDocument();

    // Ampliação da carta abre e fecha modal de visualização
    await user.click(screen.getByRole('button', { name: /Ampliar visualização da carta Saulo/i }));
    expect(
      screen.getByRole('dialog', { name: /Visualização ampliada da carta Saulo/i }),
    ).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /Fechar visualização ampliada/i }));
    expect(
      screen.queryByRole('dialog', { name: /Visualização ampliada da carta Saulo/i }),
    ).not.toBeInTheDocument();
  });

  it('trata bloqueio de autoplay no hover silenciosamente sem exibir aviso no card', async () => {
    const playMock = vi.fn().mockRejectedValueOnce(new DOMException('Autoplay blocked', 'NotAllowedError'));

    class AudioBloqueadoMock {
      src: string;
      loop = false;
      preload = '';
      volume = 1;
      currentTime = 0;
      play = playMock;
      pause = vi.fn();

      constructor(src: string) {
        this.src = src;
      }
    }

    vi.stubGlobal('Audio', AudioBloqueadoMock);
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url === '/backend/autenticacao') {
          return new Response(null, { status: 401 });
        }
        if (url === '/backend/loja/vitrine') {
          return Response.json(VITRINE_COM_MAIS_FAMOSAS);
        }
        return new Response(null, { status: 404 });
      }),
    );

    renderizar('/');

    const cardSaulo = await screen.findByTestId('card-easter-egg-saulo');
    fireEvent.mouseEnter(cardSaulo);

    await waitFor(() => {
      expect(playMock).toHaveBeenCalledTimes(1);
    });
    expect(within(cardSaulo).queryByText(/Overtaken/i)).not.toBeInTheDocument();
  });
});
