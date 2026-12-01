import { useSuspenseQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { consultaVitrinePublica } from '../../checkout/api/storeQueries';
import { useUnifiedCart } from '../../checkout/hooks/useUnifiedCart';
import type { ProdutoLojaDto } from '../../checkout/types/store.types';
import { HeroMediaBanner } from '../components/HeroMediaBanner';
import { ProductTopicSection } from '../components/ProductTopicSection';

export function HomePage() {
  const { data: vitrine } = useSuspenseQuery(consultaVitrinePublica());
  const { podeIncluirCarrinho, adicionandoProdutoId, adicionarProduto } = useUnifiedCart();

  function aoAdicionar(produto: ProdutoLojaDto) {
    void adicionarProduto(produto, 1);
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <HeroMediaBanner slides={vitrine.bannerSlides} />

      <section
        aria-label="Atalhos do TCGHub"
        className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4"
      >
        <Link
          to="/catalogo"
          className="flex items-center gap-3 rounded-2xl border border-ice-border bg-pure-white p-4 text-deep-navy no-underline shadow-level-1 transition-all hover:border-ocean-blue hover:shadow-level-2"
        >
          <span className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
            <Icon nome="storefront" className="text-[22px]" />
          </span>
          <div>
            <span className="block font-headline-sm text-sm font-bold">Catálogo Oficial</span>
            <span className="block font-body-sm text-xs text-text-muted">
              Singles, Boosters e Decks
            </span>
          </div>
        </Link>

        <Link
          to="/catalogo?tipo=BOOSTER_BOX"
          className="flex items-center gap-3 rounded-2xl border border-ice-border bg-pure-white p-4 text-deep-navy no-underline shadow-level-1 transition-all hover:border-ocean-blue hover:shadow-level-2"
        >
          <span className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
            <Icon nome="inventory_2" className="text-[22px]" />
          </span>
          <div>
            <span className="block font-headline-sm text-sm font-bold">Selados &amp; Decks</span>
            <span className="block font-body-sm text-xs text-text-muted">
              5% OFF à vista no PIX
            </span>
          </div>
        </Link>

        <Link
          to="/comunidade/perfil"
          className="flex items-center gap-3 rounded-2xl border border-ice-border bg-pure-white p-4 text-deep-navy no-underline shadow-level-1 transition-all hover:border-ocean-blue hover:shadow-level-2"
        >
          <span className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
            <Icon nome="groups" className="text-[22px]" />
          </span>
          <div>
            <span className="block font-headline-sm text-sm font-bold">Comunidade Nakama</span>
            <span className="block font-body-sm text-xs text-text-muted">
              Perfis, Coleção, Decks e Amigos
            </span>
          </div>
        </Link>

        <Link
          to="/comunidade/aberturas"
          className="flex items-center gap-3 rounded-2xl border border-ice-border bg-pure-white p-4 text-deep-navy no-underline shadow-level-1 transition-all hover:border-ocean-blue hover:shadow-level-2"
        >
          <span className="flex h-11 w-11 flex-shrink-0 items-center justify-center rounded-xl bg-sky-tint text-ocean-blue">
            <Icon nome="library_music" className="text-[22px]" />
          </span>
          <div>
            <span className="block font-headline-sm text-sm font-bold">Aberturas One Piece</span>
            <span className="block font-body-sm text-xs text-text-muted">
              Ranking Top 5 e AnimeThemes
            </span>
          </div>
        </Link>
      </section>

      <div className="space-y-space-xxl">
        {vitrine.secoesTematicas.map((secao) => (
          <ProductTopicSection
            key={secao.id}
            secao={secao}
            podeIncluirCarrinho={podeIncluirCarrinho}
            adicionandoProdutoId={adicionandoProdutoId}
            aoAdicionar={aoAdicionar}
          />
        ))}
      </div>
    </div>
  );
}
