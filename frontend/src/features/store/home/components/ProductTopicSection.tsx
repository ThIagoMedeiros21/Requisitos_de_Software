import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { ProductCard } from '../../checkout/components/ProductCard';
import type { ProdutoLojaDto, SecaoTematicaVitrineDto } from '../../checkout/types/store.types';
import { SauloEasterEggCard } from './SauloEasterEggCard';

export function ProductTopicSection({
  secao,
  podeIncluirCarrinho,
  adicionandoProdutoId,
  aoAdicionar,
}: {
  secao: SecaoTematicaVitrineDto;
  podeIncluirCarrinho: boolean;
  adicionandoProdutoId: string | null;
  aoAdicionar: (produto: ProdutoLojaDto) => void;
}) {
  const exibirEasterEggSaulo = secao.id === 'mais-famosas';

  if (secao.produtos.length === 0 && !exibirEasterEggSaulo) {
    return null;
  }

  const antesDoEasterEgg = exibirEasterEggSaulo ? secao.produtos.slice(0, 3) : secao.produtos;
  const depoisDoEasterEgg = exibirEasterEggSaulo ? secao.produtos.slice(3) : [];

  return (
    <section aria-labelledby={`secao-${secao.id}`} className="space-y-space-md">
      <div className="flex flex-col justify-between gap-2 sm:flex-row sm:items-end">
        <div>
          <h2
            id={`secao-${secao.id}`}
            className="font-headline-lg text-headline-lg tracking-tight text-deep-navy"
          >
            {secao.titulo}
          </h2>
          <p className="font-body-sm text-body-sm text-text-muted">{secao.subtitulo}</p>
        </div>

        <Link
          to={secao.ctaLink || '/catalogo'}
          className="inline-flex items-center gap-1 font-label-sm text-sm font-semibold text-ocean-blue no-underline transition-colors hover:text-deep-navy"
        >
          <span>Ver todos</span>
          <Icon nome="arrow_forward" className="text-[16px]" />
        </Link>
      </div>

      <div className="grid grid-cols-1 gap-space-md sm:grid-cols-2 lg:grid-cols-4">
        {antesDoEasterEgg.map((produto) => (
          <ProductCard
            key={produto.produtoId}
            produto={produto}
            podeIncluirCarrinho={podeIncluirCarrinho}
            adicionando={adicionandoProdutoId === produto.produtoId}
            aoAdicionar={aoAdicionar}
          />
        ))}
        {exibirEasterEggSaulo && <SauloEasterEggCard />}
        {depoisDoEasterEgg.map((produto) => (
          <ProductCard
            key={produto.produtoId}
            produto={produto}
            podeIncluirCarrinho={podeIncluirCarrinho}
            adicionando={adicionandoProdutoId === produto.produtoId}
            aoAdicionar={aoAdicionar}
          />
        ))}
      </div>
    </section>
  );
}
