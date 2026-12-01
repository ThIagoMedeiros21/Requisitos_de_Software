import { useQuery } from '@tanstack/react-query';
import { useEffect } from 'react';
import { montarCarrinhoConvidadoDto, useGuestCartStore } from '../../../../stores/guestCartStore';
import { useToastStore } from '../../../../stores/useToastStore';
import { sincronizarCarrinhoConvidado, useAutenticacao } from '../../../auth/api/authApi';
import {
  consultaCarrinho,
  useAlterarItemCarrinho,
  useExcluirItemCarrinho,
  useIncluirItemCarrinho,
} from '../api/storeQueries';
import type { CarrinhoDto, ProdutoLojaDto } from '../types/store.types';

const CARRINHO_VAZIO: CarrinhoDto = {
  carrinhoId: 'CAR-VAZIO',
  usuario: '',
  quantidadeTotalItens: 0,
  pesoTotalGramas: 0,
  subtotalProdutos: 0,
  itens: [],
};

export function useUnifiedCart() {
  const { autenticado, autorizacoesDe } = useAutenticacao();
  const publicar = useToastStore((s) => s.publicar);

  const podeConsultarCarrinho = autenticado && Boolean(autorizacoesDe('carrinho')?.buscar);
  const podeIncluirCarrinho = !autenticado || Boolean(autorizacoesDe('carrinho')?.incluir);

  const carrinhoRemotoQuery = useQuery({
    ...consultaCarrinho(),
    enabled: podeConsultarCarrinho,
    retry: false,
    throwOnError: false,
  });

  const incluirRemoto = useIncluirItemCarrinho();
  const alterarRemoto = useAlterarItemCarrinho();
  const excluirRemoto = useExcluirItemCarrinho();

  const itensConvidado = useGuestCartStore((s) => s.itens);
  const adicionarConvidado = useGuestCartStore((s) => s.adicionarItem);
  const alterarConvidado = useGuestCartStore((s) => s.alterarQuantidade);
  const removerConvidado = useGuestCartStore((s) => s.removerItem);

  useEffect(() => {
    if (autenticado && podeConsultarCarrinho && itensConvidado.length > 0) {
      void sincronizarCarrinhoConvidado();
    }
  }, [autenticado, podeConsultarCarrinho, itensConvidado.length]);

  const carrinho: CarrinhoDto = autenticado
    ? (carrinhoRemotoQuery.data ??
        (itensConvidado.length > 0 ? montarCarrinhoConvidadoDto(itensConvidado) : CARRINHO_VAZIO))
    : montarCarrinhoConvidadoDto(itensConvidado);

  async function adicionarProduto(produto: ProdutoLojaDto, quantidade = 1): Promise<boolean> {
    if (!autenticado) {
      const resultado = adicionarConvidado(produto, quantidade);
      if (!resultado.ok) {
        publicar('erro', resultado.erro ?? 'Não foi possível adicionar ao carrinho.');
        return false;
      }
      publicar('sucesso', 'Produto adicionado ao carrinho!');
      return true;
    }

    try {
      await incluirRemoto.mutateAsync({ produtoId: produto.produtoId, quantidade });
      return true;
    } catch {
      return false;
    }
  }

  async function alterarQuantidade(produtoId: string, quantidade: number): Promise<boolean> {
    if (!autenticado) {
      const resultado = alterarConvidado(produtoId, quantidade);
      if (!resultado.ok) {
        publicar('erro', resultado.erro ?? 'Não foi possível atualizar a quantidade.');
        return false;
      }
      publicar('sucesso', 'Quantidade no carrinho atualizada.');
      return true;
    }

    try {
      await alterarRemoto.mutateAsync({ produtoId, quantidade });
      return true;
    } catch {
      return false;
    }
  }

  async function removerItem(produtoId: string): Promise<boolean> {
    if (!autenticado) {
      removerConvidado(produtoId);
      publicar('sucesso', 'Item removido do carrinho.');
      return true;
    }

    try {
      await excluirRemoto.mutateAsync({ produtoId });
      return true;
    } catch {
      return false;
    }
  }

  return {
    autenticado,
    carrinho,
    carregando: podeConsultarCarrinho && carrinhoRemotoQuery.isLoading,
    quantidadeTotalItens: carrinho.quantidadeTotalItens,
    podeIncluirCarrinho,
    adicionandoProdutoId: incluirRemoto.isPending ? (incluirRemoto.variables?.produtoId ?? null) : null,
    adicionando: incluirRemoto.isPending,
    mutacaoPendente:
      incluirRemoto.isPending || alterarRemoto.isPending || excluirRemoto.isPending,
    adicionarProduto,
    alterarQuantidade,
    removerItem,
  };
}
