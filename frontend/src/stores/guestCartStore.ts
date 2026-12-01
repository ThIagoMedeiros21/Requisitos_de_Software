import { create } from 'zustand';
import type {
  CarrinhoDto,
  ItemCarrinhoDto,
  ProdutoLojaDto,
} from '../features/store/checkout/types/store.types';

const CHAVE_STORAGE = 'tcghub_guest_cart_v1';

function lerItensSalvos(): ItemCarrinhoDto[] {
  if (typeof window === 'undefined' || !window.sessionStorage) {
    return [];
  }
  try {
    const bruto = window.sessionStorage.getItem(CHAVE_STORAGE);
    if (!bruto) {
      return [];
    }
    const convertido: unknown = JSON.parse(bruto);
    return Array.isArray(convertido) ? (convertido as ItemCarrinhoDto[]) : [];
  } catch {
    return [];
  }
}

function persistirItens(itens: ItemCarrinhoDto[]): void {
  if (typeof window === 'undefined' || !window.sessionStorage) {
    return;
  }
  try {
    if (itens.length === 0) {
      window.sessionStorage.removeItem(CHAVE_STORAGE);
    } else {
      window.sessionStorage.setItem(CHAVE_STORAGE, JSON.stringify(itens));
    }
  } catch {
    // Ignora quota/storage indisponível.
  }
}

export function montarCarrinhoConvidadoDto(itens: ItemCarrinhoDto[]): CarrinhoDto {
  const quantidadeTotalItens = itens.reduce((soma, item) => soma + item.quantidade, 0);
  const pesoTotalGramas = itens.reduce((soma, item) => soma + item.pesoGramas * item.quantidade, 0);
  const subtotalProdutos = Number(
    itens.reduce((soma, item) => soma + item.subtotalItem, 0).toFixed(2),
  );
  return {
    carrinhoId: 'CAR-VISITANTE',
    usuario: 'visitante',
    quantidadeTotalItens,
    pesoTotalGramas,
    subtotalProdutos,
    itens,
  };
}

interface GuestCartState {
  itens: ItemCarrinhoDto[];
  adicionarItem: (produto: ProdutoLojaDto, quantidade: number) => { ok: boolean; erro?: string };
  alterarQuantidade: (produtoId: string, quantidade: number) => { ok: boolean; erro?: string };
  removerItem: (produtoId: string) => void;
  limpar: () => void;
  paraCarrinhoDto: () => CarrinhoDto;
}

export const useGuestCartStore = create<GuestCartState>((set, get) => ({
  itens: lerItensSalvos(),

  adicionarItem: (produto, quantidade) => {
    if (!Number.isInteger(quantidade) || quantidade <= 0) {
      return { ok: false, erro: 'A quantidade deve ser um número inteiro positivo.' };
    }
    if (produto.quantidadeDisponivel <= 0) {
      return { ok: false, erro: 'Produto esgotado no momento.' };
    }

    const atuais = get().itens;
    const existente = atuais.find((item) => item.produtoId === produto.produtoId);
    const novaQuantidade = (existente?.quantidade ?? 0) + quantidade;

    if (novaQuantidade > produto.quantidadeDisponivel) {
      return {
        ok: false,
        erro: `Quantidade solicitada (${novaQuantidade}) excede o estoque disponível (${produto.quantidadeDisponivel}).`,
      };
    }

    const proximoItem: ItemCarrinhoDto = {
      produtoId: produto.produtoId,
      cartaId: produto.cartaId ?? produto.card_set_id ?? null,
      nome: produto.nome,
      tipoProduto: produto.tipoProduto,
      condicao: produto.condicao,
      precoUnitario: produto.precoAtual,
      quantidade: novaQuantidade,
      subtotalItem: Number((produto.precoAtual * novaQuantidade).toFixed(2)),
      pesoGramas: produto.pesoGramas,
      quantidadeDisponivel: produto.quantidadeDisponivel,
      card_image: produto.card_image,
    };

    const proximos = existente
      ? atuais.map((item) => (item.produtoId === produto.produtoId ? proximoItem : item))
      : [...atuais, proximoItem];

    persistirItens(proximos);
    set({ itens: proximos });
    return { ok: true };
  },

  alterarQuantidade: (produtoId, quantidade) => {
    if (!Number.isInteger(quantidade) || quantidade <= 0) {
      return { ok: false, erro: 'A quantidade do item deve ser positiva.' };
    }
    const atuais = get().itens;
    const existente = atuais.find((item) => item.produtoId === produtoId);
    if (!existente) {
      return { ok: false, erro: 'Item não encontrado no carrinho.' };
    }
    if (quantidade > existente.quantidadeDisponivel) {
      return {
        ok: false,
        erro: `Quantidade indisponível. Estoque disponível: ${existente.quantidadeDisponivel}.`,
      };
    }

    const proximos = atuais.map((item) =>
      item.produtoId === produtoId
        ? {
            ...item,
            quantidade,
            subtotalItem: Number((item.precoUnitario * quantidade).toFixed(2)),
          }
        : item,
    );
    persistirItens(proximos);
    set({ itens: proximos });
    return { ok: true };
  },

  removerItem: (produtoId) => {
    const proximos = get().itens.filter((item) => item.produtoId !== produtoId);
    persistirItens(proximos);
    set({ itens: proximos });
  },

  limpar: () => {
    persistirItens([]);
    set({ itens: [] });
  },

  paraCarrinhoDto: () => montarCarrinhoConvidadoDto(get().itens),
}));
