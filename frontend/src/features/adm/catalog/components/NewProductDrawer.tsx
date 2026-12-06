import { useQuery } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Icon } from '../../../../components/ui/Icon';
import { useCatalogUiStore } from '../../../../stores/catalogUiStore';
import { consultaCartas, consultaColecoes, consultaDecks } from '../api/adminCatalogQueries';
import {
  type CategoriaProduto,
  type NovoProdutoEntrada,
  ROTULO_CATEGORIA,
  type Visibilidade,
} from '../types/adminCatalog.types';

interface FormularioProduto {
  categoria: CategoriaProduto;
  carta: string;
  colecao: string;
  deck: string;
  nome: string;
  acabamento: string;
  estoque: string;
  preco: string;
  precoMinimo: string;
  visibilidade: Visibilidade;
}

const VALORES_INICIAIS: FormularioProduto = {
  categoria: 'CARTA_AVULSA',
  carta: '',
  colecao: '',
  deck: '',
  nome: '',
  acabamento: 'Near Mint',
  estoque: '1',
  preco: '',
  precoMinimo: '',
  visibilidade: 'ATIVO',
};

const CLASSE_CAMPO =
  'w-full rounded-lg bg-surface-container-low px-3 py-2 font-body-sm text-body-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue';

const numero = (valor: string) => Number(valor.replace(',', '.'));

function paraEntrada(dados: FormularioProduto): NovoProdutoEntrada {
  return {
    nome: dados.nome.trim(),
    categoria: dados.categoria,
    carta: dados.categoria === 'CARTA_AVULSA' ? dados.carta : undefined,
    acabamento: dados.categoria === 'CARTA_AVULSA' ? dados.acabamento : undefined,
    colecao: dados.categoria === 'BOOSTER_BOX' ? dados.colecao : undefined,
    deck: dados.categoria === 'DECK' ? dados.deck : undefined,
    estoque: Number(dados.estoque),
    preco: dados.preco.replace(',', '.'),
    precoMinimo: dados.precoMinimo.replace(',', '.'),
    visibilidade: dados.visibilidade,
  };
}

/** Tela T-P06: "Cadastrar Novo Produto" (etapa 1 de 2). A validação por categoria é a Strategy do backend. */
export function NewProductDrawer() {
  const etapa = useCatalogUiStore((estado) => estado.etapaCadastro);
  const fechar = useCatalogUiStore((estado) => estado.fecharCadastro);
  const avancar = useCatalogUiStore((estado) => estado.avancarParaConfirmacao);
  const aberto = etapa === 'formulario';

  const { register, handleSubmit, watch, setValue, reset, formState } = useForm<FormularioProduto>({
    defaultValues: VALORES_INICIAIS,
  });
  const categoria = watch('categoria');
  const cartaSelecionada = watch('carta');
  const [termoCarta, definirTermoCarta] = useState('');

  useEffect(() => {
    if (etapa === 'fechado') {
      reset(VALORES_INICIAIS);
      definirTermoCarta('');
    }
  }, [etapa, reset]);

  const colecoes = useQuery({ ...consultaColecoes(), enabled: aberto });
  const decks = useQuery({ ...consultaDecks(), enabled: aberto && categoria === 'DECK' });
  const cartas = useQuery({
    ...consultaCartas(termoCarta),
    enabled: aberto && categoria === 'CARTA_AVULSA' && termoCarta.trim().length >= 2,
  });

  if (!aberto) {
    return null;
  }

  const erros = formState.errors;

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-deep-navy/40" role="presentation">
      <aside
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-novo-produto"
        className="flex h-full w-full max-w-lg flex-col overflow-y-auto border-l border-ice-border bg-pure-white shadow-level-4"
      >
        <div className="flex items-start justify-between gap-2 border-b border-ice-border px-space-lg py-space-md">
          <div>
            <p className="font-label-sm text-[11px] font-semibold text-ocean-blue uppercase">Etapa 1 de 2</p>
            <h2 id="titulo-novo-produto" className="font-headline-md text-headline-sm text-deep-navy">
              Cadastrar Novo Produto
            </h2>
          </div>
          <button
            type="button"
            onClick={fechar}
            aria-label="Fechar cadastro"
            className="rounded-lg p-1.5 text-secondary hover:bg-surface-container"
          >
            <Icon nome="close" className="text-[20px]" />
          </button>
        </div>

        <form
          noValidate
          onSubmit={handleSubmit((dados) => avancar(paraEntrada(dados)))}
          className="flex-1 space-y-space-md px-space-lg py-space-md"
        >
          <fieldset>
            <legend className="mb-2 font-label-md text-label-md font-semibold text-deep-navy">Categoria</legend>
            <div className="grid grid-cols-3 gap-2">
              {(Object.keys(ROTULO_CATEGORIA) as CategoriaProduto[]).map((chave) => (
                <label
                  key={chave}
                  className={`cursor-pointer rounded-xl border px-3 py-2 text-center font-label-sm text-label-sm font-semibold ${
                    categoria === chave ? 'border-ocean-blue bg-sky-tint/50 text-ocean-blue' : 'border-ice-border text-secondary'
                  }`}
                >
                  <input type="radio" value={chave} className="sr-only" {...register('categoria')} />
                  {ROTULO_CATEGORIA[chave]}
                </label>
              ))}
            </div>
          </fieldset>

          {categoria === 'CARTA_AVULSA' && (
            <div className="space-y-2">
              <label htmlFor="busca-carta" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Identificador Oficial da carta
              </label>
              <input
                id="busca-carta"
                value={termoCarta}
                onChange={(evento) => definirTermoCarta(evento.target.value)}
                placeholder="Digite o código ou nome (ex: OP01-001)"
                className={CLASSE_CAMPO}
              />
              <input type="hidden" {...register('carta', { validate: (v, f) => f.categoria !== 'CARTA_AVULSA' || v !== '' || 'Selecione a carta' })} />
              <ul className="max-h-40 divide-y divide-ice-border overflow-y-auto rounded-lg border border-ice-border empty:hidden">
                {(cartas.data ?? []).map((carta) => (
                  <li key={carta.codigo}>
                    <button
                      type="button"
                      onClick={() => {
                        setValue('carta', carta.codigo, { shouldValidate: true });
                        setValue('nome', `${carta.nome} (${watch('acabamento') || 'Near Mint'})`);
                        definirTermoCarta(`${carta.codigo} · ${carta.nome}`);
                      }}
                      className={`flex w-full justify-between px-3 py-2 text-left font-body-sm text-body-sm hover:bg-sky-tint/40 ${
                        cartaSelecionada === carta.codigo ? 'bg-sky-tint/60' : ''
                      }`}
                    >
                      <span className="text-deep-navy">
                        <strong>{carta.codigo}</strong> · {carta.nome}
                      </span>
                      <span className="text-[11px] text-secondary">
                        {carta.raridade} · {carta.colecao}
                      </span>
                    </button>
                  </li>
                ))}
              </ul>
              {erros.carta && <p role="alert" className="font-body-sm text-[12px] text-error">{erros.carta.message}</p>}
              <label htmlFor="acabamento" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Acabamento / condição
              </label>
              <select id="acabamento" className={CLASSE_CAMPO} {...register('acabamento')}>
                <option value="Near Mint">Near Mint</option>
                <option value="Played">Played</option>
              </select>
            </div>
          )}

          {categoria === 'BOOSTER_BOX' && (
            <div className="space-y-2">
              <label htmlFor="colecao-produto" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Coleção
              </label>
              <select
                id="colecao-produto"
                className={CLASSE_CAMPO}
                {...register('colecao', { validate: (v, f) => f.categoria !== 'BOOSTER_BOX' || v !== '' || 'Selecione a coleção' })}
              >
                <option value="">Selecione...</option>
                {(colecoes.data ?? []).map((colecao) => (
                  <option key={colecao.codigo} value={colecao.codigo}>
                    {colecao.codigo} · {colecao.nome}
                  </option>
                ))}
              </select>
              {erros.colecao && <p role="alert" className="font-body-sm text-[12px] text-error">{erros.colecao.message}</p>}
            </div>
          )}

          {categoria === 'DECK' && (
            <div className="space-y-2">
              <label htmlFor="deck-produto" className="block font-label-md text-label-md font-semibold text-deep-navy">
                Deck (composição validada pela RN002)
              </label>
              <select
                id="deck-produto"
                className={CLASSE_CAMPO}
                {...register('deck', { validate: (v, f) => f.categoria !== 'DECK' || v !== '' || 'Selecione o deck' })}
              >
                <option value="">Selecione...</option>
                {(decks.data ?? []).map((deck) => (
                  <option key={deck.id} value={deck.id}>
                    {deck.nome} · líder {deck.lider} · {deck.totalCartas} cartas
                  </option>
                ))}
              </select>
              {erros.deck && <p role="alert" className="font-body-sm text-[12px] text-error">{erros.deck.message}</p>}
            </div>
          )}

          <div className="space-y-2">
            <label htmlFor="nome-produto" className="block font-label-md text-label-md font-semibold text-deep-navy">
              Nome do produto
            </label>
            <input
              id="nome-produto"
              className={CLASSE_CAMPO}
              {...register('nome', { validate: (v) => v.trim() !== '' || 'Informe o nome do produto' })}
            />
            {erros.nome && <p role="alert" className="font-body-sm text-[12px] text-error">{erros.nome.message}</p>}
          </div>

          <div className="grid grid-cols-3 gap-3">
            <div className="space-y-1">
              <label htmlFor="estoque-inicial" className="block font-label-sm text-label-sm font-semibold text-deep-navy">
                Estoque inicial
              </label>
              <input
                id="estoque-inicial"
                type="number"
                min={0}
                className={CLASSE_CAMPO}
                {...register('estoque', {
                  validate: (v) => (Number.isInteger(Number(v)) && Number(v) >= 0) || 'O estoque não pode ser negativo',
                })}
              />
            </div>
            <div className="space-y-1">
              <label htmlFor="preco-produto" className="block font-label-sm text-label-sm font-semibold text-deep-navy">
                Preço (R$)
              </label>
              <input
                id="preco-produto"
                inputMode="decimal"
                className={CLASSE_CAMPO}
                {...register('preco', { validate: (v) => numero(v) > 0 || 'O preço deve ser maior que zero' })}
              />
            </div>
            <div className="space-y-1">
              <label htmlFor="preco-minimo" className="block font-label-sm text-label-sm font-semibold text-deep-navy">
                Preço mínimo (R$)
              </label>
              <input
                id="preco-minimo"
                inputMode="decimal"
                className={CLASSE_CAMPO}
                {...register('precoMinimo', {
                  validate: (v, f) =>
                    (v.trim() !== '' && numero(v) >= 0 && numero(v) <= numero(f.preco)) ||
                    'O preço mínimo deve estar entre 0 e o preço de venda',
                })}
              />
            </div>
          </div>
          {(erros.estoque || erros.preco || erros.precoMinimo) && (
            <p role="alert" className="font-body-sm text-[12px] text-error">
              {erros.estoque?.message ?? erros.preco?.message ?? erros.precoMinimo?.message}
            </p>
          )}

          <fieldset>
            <legend className="mb-2 font-label-md text-label-md font-semibold text-deep-navy">Visibilidade inicial</legend>
            <div className="flex gap-4 font-body-sm text-body-sm text-deep-navy">
              <label className="flex items-center gap-2">
                <input type="radio" value="ATIVO" {...register('visibilidade')} /> Ativo na vitrine
              </label>
              <label className="flex items-center gap-2">
                <input type="radio" value="OCULTO" {...register('visibilidade')} /> Oculto
              </label>
            </div>
          </fieldset>

          <div className="flex justify-end gap-2 border-t border-ice-border pt-space-md">
            <button
              type="button"
              onClick={fechar}
              className="rounded-xl px-4 py-2 font-label-md text-label-md font-semibold text-secondary hover:bg-surface-container"
            >
              Cancelar
            </button>
            <button
              type="submit"
              className="rounded-xl bg-ocean-blue px-4 py-2 font-label-md text-label-md font-semibold text-pure-white hover:bg-deep-navy"
            >
              Revisar cadastro
            </button>
          </div>
        </form>
      </aside>
    </div>
  );
}
