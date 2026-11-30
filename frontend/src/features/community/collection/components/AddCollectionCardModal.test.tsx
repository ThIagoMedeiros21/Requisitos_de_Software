import { QueryClientProvider } from '@tanstack/react-query';
import { act, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ToastContainer } from '../../../../components/layout/ToastContainer';
import { clienteConsultas } from '../../../../lib/queryClient';
import { useCollectionUiStore } from '../../../../stores/collectionUiStore';
import { useToastStore } from '../../../../stores/useToastStore';
import type {
  CatalogoColecaoDto,
  ItemColecaoPessoalDto,
} from '../types/collection.types';
import { AddCollectionCardModal } from './AddCollectionCardModal';

function catalogoMock(): CatalogoColecaoDto {
  return {
    cartas: [
      {
        cartaId: 'OP01-003',
        card_set_id: 'OP01-003',
        card_name: 'Monkey D. Luffy',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'L',
        card_color: 'Vermelho',
        card_type: 'Leader',
        card_cost: null,
        card_power: '5000',
        sub_types: 'Straw Hat Crew',
        counter_amount: null,
        attribute: 'Strike',
        market_price: 480,
        inventory_price: 450,
        card_image_id: 'OP01-003',
        card_image: null,
      },
      {
        cartaId: 'OP01-015',
        card_set_id: 'OP01-015',
        card_name: 'Tony Tony.Chopper',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        rarity: 'UC',
        card_color: 'Vermelho',
        card_type: 'Character',
        card_cost: '1',
        card_power: '1000',
        sub_types: 'Straw Hat Crew',
        counter_amount: 1000,
        attribute: 'Strike',
        market_price: 12,
        inventory_price: 10,
        card_image_id: 'OP01-015',
        card_image: null,
      },
    ],
    colecoes: [{ colecao: 'OP-01', nomeColecao: 'Romance Dawn', totalCatalogado: 154 }],
    idiomas: [
      { codigo: 'PORTUGUES', rotulo: 'Português', sigla: 'PT-BR' },
      { codigo: 'INGLES', rotulo: 'Inglês', sigla: 'EN' },
      { codigo: 'JAPONES', rotulo: 'Japonês', sigla: 'JP' },
    ],
    condicoes: [
      { codigo: 'MINT', rotulo: 'Mint', sigla: 'MT' },
      { codigo: 'NEAR_MINT', rotulo: 'Near Mint', sigla: 'NM' },
      { codigo: 'SLIGHTLY_PLAYED', rotulo: 'Slightly Played', sigla: 'SP' },
    ],
    cotacoes: [
      {
        cartaId: 'OP01-003',
        idioma: 'Português',
        condicao: 'Near Mint',
        valorReferencia: 480,
        atualizadoEm: '2026-11-29T10:00:00Z',
      },
    ],
  };
}

function itemExistenteMock(): ItemColecaoPessoalDto {
  return {
    cartaId: 'OP01-003',
    idioma: 'Português',
    condicao: 'Near Mint',
    quantidade: 2,
    observacoes: 'Sleeve duplo',
    valorReferencia: 480,
    subtotal: 960,
    possuiCotacao: true,
    criadoEm: '2026-11-29T10:00:00Z',
    atualizadoEm: '2026-11-29T10:00:00Z',
    card_set_id: 'OP01-003',
    card_name: 'Monkey D. Luffy',
    set_id: 'OP-01',
    set_name: 'Romance Dawn',
    rarity: 'L',
    card_color: 'Vermelho',
    card_type: 'Leader',
    card_cost: null,
    card_power: '5000',
    sub_types: 'Straw Hat Crew',
    counter_amount: null,
    attribute: 'Strike',
    market_price: 480,
    inventory_price: 450,
    card_image_id: 'OP01-003',
    card_image: null,
  };
}

function renderModal(itensAtuais: ItemColecaoPessoalDto[] = []) {
  return render(
    <QueryClientProvider client={clienteConsultas}>
      <ToastContainer />
      <AddCollectionCardModal itensAtuais={itensAtuais} />
    </QueryClientProvider>,
  );
}

describe('AddCollectionCardModal (R-P15)', () => {
  beforeEach(() => {
    clienteConsultas.clear();
    useToastStore.getState().limpar();
    useCollectionUiStore.getState().resetarEstadoUi();
  });

  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('exibe pré-visualização ao vivo, cotação BRL, aviso RN003 de consolidação e badge Sem cotação para OP01-015', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoMock());
        }
        return new Response(null, { status: 404 });
      }),
    );

    useCollectionUiStore.getState().abrirModalAdicionar();
    const user = userEvent.setup();
    renderModal([itemExistenteMock()]);

    const dialogo = await screen.findByRole('dialog');
    expect(
      (await within(dialogo).findAllByText(/R\$\s*480,00/)).length,
    ).toBeGreaterThanOrEqual(1);
    expect(within(dialogo).getByText('PRÉ-VISUALIZAÇÃO')).toBeInTheDocument();
    expect(within(dialogo).getByText('NM • PT-BR')).toBeInTheDocument();
    expect(
      within(dialogo).getByText(/Esta combinação já existe no seu binder \(2 un\.\)/i),
    ).toBeInTheDocument();

    // Buscar e auto-completar carta sem cotação (OP01-015 — RN005)
    const campoBusca = within(dialogo).getByLabelText('Buscar carta');
    await user.type(campoBusca, 'OP01-015');
    await user.click(within(dialogo).getByRole('button', { name: 'Auto-completar' }));

    expect(within(dialogo).getAllByText('Sem cotação').length).toBeGreaterThanOrEqual(1);
    expect(within(dialogo).queryByText(/R\$\s*0,00/)).not.toBeInTheDocument();
  });

  it('bloqueia quantidade <= 0 na inclusão, quantidade < 0 na edição e permite quantidade 0 na edição (RN002)', async () => {
    let payloadAlteracao: Record<string, unknown> | null = null;
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoMock());
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/alterar' &&
          init?.method === 'POST'
        ) {
          payloadAlteracao = JSON.parse(String(init.body)) as Record<string, unknown>;
          return Response.json({
            usuario: 'ricardo',
            resumoPublico: false,
            totalCartasDistintas: 0,
            totalExemplares: 0,
            progressos: [],
            valuation: {
              valorEstimado: 0,
              parcial: false,
              quantidadeItensSemCotacao: 0,
              itensSemCotacao: [],
            },
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    useCollectionUiStore.getState().abrirModalAdicionar();
    const { rerender } = renderModal();

    const dialogo = await screen.findByRole('dialog');
    await within(dialogo).findAllByText(/R\$\s*480,00/);

    const campoQtd = within(dialogo).getByLabelText('Qtd');
    await user.clear(campoQtd);
    await user.type(campoQtd, '0');
    await user.click(within(dialogo).getByRole('button', { name: /\+ Adicionar à Coleção/i }));
    expect(
      await within(dialogo).findByText('A quantidade deve ser inteira e positiva.'),
    ).toBeInTheDocument();

    // Modo edição: < 0 bloqueado e 0 aceito com aviso de remoção automática
    act(() => {
      useCollectionUiStore.getState().abrirModalEdicao({
        cartaId: 'OP01-003',
        card_set_id: 'OP01-003',
        card_name: 'Monkey D. Luffy',
        set_id: 'OP-01',
        set_name: 'Romance Dawn',
        idioma: 'Português',
        condicao: 'Near Mint',
        quantidade: 2,
        observacoes: 'Sleeve duplo',
      });
    });

    rerender(
      <QueryClientProvider client={clienteConsultas}>
        <ToastContainer />
        <AddCollectionCardModal itensAtuais={[itemExistenteMock()]} />
      </QueryClientProvider>,
    );

    const dialogoEdicao = await screen.findByRole('dialog');
    await within(dialogoEdicao).findByDisplayValue('Monkey D. Luffy (OP01-003)');
    await within(dialogoEdicao).findAllByText(/R\$\s*480,00/);
    const campoQtdEdicao = within(dialogoEdicao).getByLabelText('Qtd');
    await user.clear(campoQtdEdicao);
    await user.type(campoQtdEdicao, '-1');
    await user.click(within(dialogoEdicao).getByRole('button', { name: 'Salvar Alterações' }));
    expect(
      await within(dialogoEdicao).findByText('A quantidade não pode ser negativa.'),
    ).toBeInTheDocument();

    await user.clear(campoQtdEdicao);
    await user.type(campoQtdEdicao, '0');
    expect(
      await within(dialogoEdicao).findByText(
        /Quantidade 0 removerá este item automaticamente da sua coleção/i,
      ),
    ).toBeInTheDocument();

    await user.click(within(dialogoEdicao).getByRole('button', { name: 'Salvar Alterações' }));
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(payloadAlteracao).toMatchObject({
      cartaId: 'OP01-003',
      idioma: 'Português',
      condicao: 'Near Mint',
      quantidade: 0,
    });
  });

  it('publica erro 422 no #tcg-toast quando o backend rejeita inclusão', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          return Response.json(catalogoMock());
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/incluir' &&
          init?.method === 'POST'
        ) {
          return Response.json(
            { mensagem: 'As observações devem ter no máximo 500 caracteres.' },
            { status: 422 },
          );
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    useCollectionUiStore.getState().abrirModalAdicionar();
    renderModal();

    const dialogo = await screen.findByRole('dialog');
    await within(dialogo).findAllByText(/R\$\s*480,00/);
    await user.click(within(dialogo).getByRole('button', { name: /\+ Adicionar à Coleção/i }));

    expect(
      await screen.findByText('As observações devem ter no máximo 500 caracteres.'),
    ).toBeInTheDocument();
  });

  it('exibe "Nenhuma carta encontrada" e desabilita envio quando busca não encontra cartas mesmo com catálogo em cache', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          if (url.includes('termo=ZZZ_INEXISTENTE')) {
            await new Promise((resolve) => setTimeout(resolve, 25));
            return Response.json({ ...catalogoMock(), cartas: [] });
          }
          return Response.json(catalogoMock());
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    useCollectionUiStore.getState().abrirModalAdicionar();
    renderModal([itemExistenteMock()]);

    const dialogo = await screen.findByRole('dialog');
    await within(dialogo).findAllByText(/R\$\s*480,00/);

    const campoBusca = within(dialogo).getByLabelText('Buscar carta');
    await user.type(campoBusca, 'ZZZ_INEXISTENTE');

    expect(
      await within(dialogo).findByRole('option', { name: 'Nenhuma carta encontrada' }),
    ).toBeInTheDocument();
    expect(
      within(dialogo).getByRole('button', { name: /\+ Adicionar à Coleção/i }),
    ).toBeDisabled();
    expect(
      within(dialogo).getByText('Selecione uma carta para visualizar a prévia.'),
    ).toBeInTheDocument();
    expect(
      within(dialogo).queryByText(/Esta combinação já existe no seu binder/i),
    ).not.toBeInTheDocument();
    expect(within(dialogo).queryByText(/R\$\s*480,00/)).not.toBeInTheDocument();
  });

  it('mantém select, pré-visualização e payload sincronizados em OP01-015 após filtro vazio (ZZZ_INEXISTENTE) ou estreito (Chopper) seguido de limpeza', async () => {
    const submissoes: Array<Record<string, unknown>> = [];
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          const parsed = new URL(url, 'http://localhost');
          const termo = (parsed.searchParams.get('termo') ?? '').trim().toLowerCase();
          const base = catalogoMock();
          const cartas = !termo
            ? base.cartas
            : base.cartas.filter(
                (carta) =>
                  carta.card_name.toLowerCase().includes(termo) ||
                  carta.card_set_id.toLowerCase().includes(termo) ||
                  carta.cartaId.toLowerCase().includes(termo) ||
                  carta.set_id.toLowerCase().includes(termo) ||
                  carta.set_name.toLowerCase().includes(termo) ||
                  carta.card_color.toLowerCase().includes(termo) ||
                  carta.rarity.toLowerCase().includes(termo) ||
                  carta.card_type.toLowerCase().includes(termo),
              );
          return Response.json({ ...base, cartas });
        }
        if (
          url === '/backend/comunidade/colecao-pessoal/itens/incluir' &&
          init?.method === 'POST'
        ) {
          submissoes.push(JSON.parse(String(init.body)) as Record<string, unknown>);
          return Response.json({
            usuario: 'ricardo',
            resumoPublico: false,
            totalCartasDistintas: 1,
            totalExemplares: 1,
            progressos: [],
            valuation: {
              valorEstimado: 0,
              parcial: true,
              quantidadeItensSemCotacao: 1,
              itensSemCotacao: [],
            },
            itens: [],
          });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();

    // Fluxo 1: Selecionar OP01-015 -> filtrar 'ZZZ_INEXISTENTE' -> limpar ''
    useCollectionUiStore.getState().abrirModalAdicionar();
    const { unmount } = renderModal();

    const dialogo1 = await screen.findByRole('dialog');
    await within(dialogo1).findAllByText(/R\$\s*480,00/);

    const selectCarta1 = within(dialogo1).getByLabelText('Carta') as HTMLSelectElement;
    await user.selectOptions(selectCarta1, 'OP01-015');
    expect(selectCarta1.value).toBe('OP01-015');

    const campoBusca1 = within(dialogo1).getByLabelText('Buscar carta');
    await user.type(campoBusca1, 'ZZZ_INEXISTENTE');
    expect(
      await within(dialogo1).findByRole('option', { name: 'Nenhuma carta encontrada' }),
    ).toBeInTheDocument();

    await user.clear(campoBusca1);
    await waitFor(() => {
      expect(selectCarta1.value).toBe('OP01-015');
    });
    expect(selectCarta1.selectedOptions[0]?.textContent).toContain('Tony Tony.Chopper (OP01-015)');
    expect(
      within(dialogo1).getByRole('heading', { name: 'Tony Tony.Chopper' }),
    ).toBeInTheDocument();

    await user.click(within(dialogo1).getByRole('button', { name: /\+ Adicionar à Coleção/i }));
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(submissoes[0]).toMatchObject({ cartaId: 'OP01-015' });
    unmount();

    // Fluxo 2: Filtrar 'Chopper' -> limpar ''
    act(() => {
      useCollectionUiStore.getState().resetarEstadoUi();
      useCollectionUiStore.getState().abrirModalAdicionar();
    });
    renderModal();

    const dialogo2 = await screen.findByRole('dialog');
    await within(dialogo2).findAllByText(/R\$\s*480,00/);

    const campoBusca2 = within(dialogo2).getByLabelText('Buscar carta');
    await user.type(campoBusca2, 'Chopper');
    const selectCarta2 = within(dialogo2).getByLabelText('Carta') as HTMLSelectElement;
    await waitFor(() => {
      expect(selectCarta2.value).toBe('OP01-015');
    });

    await user.clear(campoBusca2);
    await waitFor(() => {
      expect(
        within(dialogo2).getByRole('option', { name: 'Monkey D. Luffy (OP01-003)' }),
      ).toBeInTheDocument();
    });
    expect(selectCarta2.value).toBe('OP01-015');
    expect(selectCarta2.selectedOptions[0]?.textContent).toContain('Tony Tony.Chopper (OP01-015)');
    expect(
      within(dialogo2).getByRole('heading', { name: 'Tony Tony.Chopper' }),
    ).toBeInTheDocument();

    await user.click(within(dialogo2).getByRole('button', { name: /\+ Adicionar à Coleção/i }));
    await waitFor(() => {
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });
    expect(submissoes[1]).toMatchObject({ cartaId: 'OP01-015' });
  });

  it('filtra cartas no modal por set_id (OP-05) e card_color (Roxo) em paridade com ColecaoPessoalControlador', async () => {
    const base = catalogoMock();
    const catalogoExpandido: CatalogoColecaoDto = {
      ...base,
      cartas: [
        ...base.cartas,
        {
          cartaId: 'OP05-119',
          card_set_id: 'OP05-119',
          card_name: 'Monkey D. Luffy (Gear 5)',
          set_id: 'OP-05',
          set_name: 'Awakening of the New Era',
          rarity: 'SEC',
          card_color: 'Roxo',
          card_type: 'Character',
          card_cost: '10',
          card_power: '12000',
          sub_types: 'Straw Hat Crew',
          counter_amount: null,
          attribute: 'Strike',
          market_price: 210,
          inventory_price: 190,
          card_image_id: 'OP05-119',
          card_image: null,
        },
      ],
      colecoes: [
        ...base.colecoes,
        { colecao: 'OP-05', nomeColecao: 'Awakening of the New Era', totalCatalogado: 119 },
      ],
    };

    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = String(input);
        if (url.startsWith('/backend/comunidade/colecao-pessoal/catalogo')) {
          const parsed = new URL(url, 'http://localhost');
          const termo = (parsed.searchParams.get('termo') ?? '').trim().toLowerCase();
          const cartas = !termo
            ? catalogoExpandido.cartas
            : catalogoExpandido.cartas.filter(
                (carta) =>
                  carta.card_set_id.toLowerCase().includes(termo) ||
                  carta.card_name.toLowerCase().includes(termo) ||
                  carta.set_id.toLowerCase().includes(termo) ||
                  carta.set_name.toLowerCase().includes(termo) ||
                  carta.card_color.toLowerCase().includes(termo) ||
                  carta.rarity.toLowerCase().includes(termo) ||
                  carta.card_type.toLowerCase().includes(termo),
              );
          return Response.json({ ...catalogoExpandido, cartas });
        }
        return new Response(null, { status: 404 });
      }),
    );

    const user = userEvent.setup();
    useCollectionUiStore.getState().abrirModalAdicionar();
    renderModal();

    const dialogo = await screen.findByRole('dialog');
    await within(dialogo).findAllByText(/R\$\s*480,00/);

    const campoBusca = within(dialogo).getByLabelText('Buscar carta');
    const selectCarta = within(dialogo).getByLabelText('Carta') as HTMLSelectElement;
    const botaoAdicionar = within(dialogo).getByRole('button', {
      name: /\+ Adicionar à Coleção/i,
    });

    // Busca por set_id ('OP-05')
    await user.type(campoBusca, 'OP-05');
    await waitFor(() => {
      expect(selectCarta.value).toBe('OP05-119');
    });
    expect(
      within(dialogo).getByRole('option', { name: 'Monkey D. Luffy (Gear 5) (OP05-119)' }),
    ).toBeInTheDocument();
    expect(botaoAdicionar).toBeEnabled();

    // Busca por card_color ('Roxo')
    await user.clear(campoBusca);
    await user.type(campoBusca, 'Roxo');
    await waitFor(() => {
      expect(selectCarta.value).toBe('OP05-119');
    });
    expect(
      within(dialogo).getByRole('option', { name: 'Monkey D. Luffy (Gear 5) (OP05-119)' }),
    ).toBeInTheDocument();
    expect(botaoAdicionar).toBeEnabled();
  });
});
