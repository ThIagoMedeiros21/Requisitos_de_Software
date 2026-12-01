import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import type { BannerSlideVitrineDto } from '../../checkout/types/store.types';
import { formatarMoedaBrl } from '../../checkout/utils/storeFormatters';

const INTERVALO_CARROSSEL_MS = 8000;

export function HeroMediaBanner({ slides }: { slides: BannerSlideVitrineDto[] }) {
  const [indiceAtivo, definirIndiceAtivo] = useState(0);
  const [pausado, definirPausado] = useState(false);
  const [somAtivo, definirSomAtivo] = useState(false);
  const [videosComFalha, definirVideosComFalha] = useState<Record<string, boolean>>({});
  const [imagensComFalha, definirImagensComFalha] = useState<Record<string, boolean>>({});

  const total = slides.length;
  const indiceSeguro = total > 0 ? indiceAtivo % total : 0;
  const slideAtual = total > 0 ? slides[indiceSeguro] : null;

  useEffect(() => {
    if (total <= 1 || pausado) {
      return;
    }
    const temporizador = window.setInterval(() => {
      definirIndiceAtivo((atual) => (atual + 1) % total);
    }, INTERVALO_CARROSSEL_MS);
    return () => window.clearInterval(temporizador);
  }, [total, pausado]);

  if (!slideAtual) {
    return null;
  }

  function irParaSlide(indice: number) {
    definirPausado(true);
    definirIndiceAtivo((indice + total) % total);
  }

  const ehVideo = slideAtual.tipo === 'ABERTURA_VIDEO';
  const exibirVideo =
    ehVideo && Boolean(slideAtual.videoUrl) && !videosComFalha[slideAtual.id];
  const exibirFundo =
    Boolean(slideAtual.imagemFundo) && !imagensComFalha[`fundo-${slideAtual.id}`];
  const exibirCarta =
    Boolean(slideAtual.imagemCarta) && !imagensComFalha[`carta-${slideAtual.id}`];

  return (
    <section
      aria-label="Destaques da Grand Line"
      onMouseEnter={() => definirPausado(true)}
      onMouseLeave={() => definirPausado(false)}
      className="relative overflow-hidden rounded-3xl border border-ice-border bg-deep-navy text-pure-white shadow-level-2"
    >
      <div className="relative min-h-[340px] w-full sm:min-h-[390px] lg:min-h-[430px]">
        {exibirVideo ? (
          <video
            key={slideAtual.id}
            autoPlay
            loop
            playsInline
            muted={!somAtivo}
            poster={slideAtual.imagemFundo ?? undefined}
            src={slideAtual.videoUrl ?? undefined}
            onError={() =>
              definirVideosComFalha((atual) => ({ ...atual, [slideAtual.id]: true }))
            }
            aria-label={`Vídeo da abertura ${slideAtual.titulo}`}
            className="absolute inset-0 h-full w-full object-cover"
          />
        ) : exibirFundo ? (
          <img
            src={slideAtual.imagemFundo!}
            alt={slideAtual.titulo}
            onError={() =>
              definirImagensComFalha((atual) => ({
                ...atual,
                [`fundo-${slideAtual.id}`]: true,
              }))
            }
            className="absolute inset-0 h-full w-full object-cover"
          />
        ) : (
          <div className="absolute inset-0 bg-gradient-to-br from-deep-navy via-primary to-ocean-blue" />
        )}

        <div className="absolute inset-0 bg-gradient-to-r from-deep-navy/92 via-deep-navy/70 to-deep-navy/30" />

        <div className="relative z-10 flex min-h-[340px] flex-col justify-between gap-6 p-6 sm:min-h-[390px] sm:p-8 lg:min-h-[430px] lg:flex-row lg:items-center lg:p-10">
          <div className="max-w-2xl space-y-4">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-ocean-blue px-3 py-1 font-label-sm text-xs font-bold tracking-wider text-pure-white uppercase shadow-sm">
                <Icon nome={ehVideo ? 'music_video' : 'local_fire_department'} className="text-[15px]" />
                <span>{slideAtual.badge}</span>
              </span>
              {ehVideo && slideAtual.episodios && (
                <span className="rounded-full bg-pure-white/15 px-3 py-1 font-label-sm text-xs font-semibold text-sky-tint backdrop-blur-sm">
                  Episódios {slideAtual.episodios}
                </span>
              )}
            </div>

            <h1 className="font-headline-xl text-3xl leading-tight font-extrabold tracking-tight text-pure-white sm:text-4xl lg:text-5xl">
              {slideAtual.titulo}
            </h1>

            <p className="max-w-xl font-body-md text-sm text-sky-tint/95 sm:text-base">
              {slideAtual.subtitulo}
            </p>

            {slideAtual.precoPromocional !== null && (
              <div className="flex flex-wrap items-baseline gap-3 pt-1">
                {slideAtual.precoOriginal !== null &&
                  slideAtual.precoOriginal > slideAtual.precoPromocional && (
                    <span className="font-tabular-price text-base text-sky-tint/70 line-through">
                      {formatarMoedaBrl(slideAtual.precoOriginal)}
                    </span>
                  )}
                <span className="font-display-lg text-3xl font-extrabold text-pure-white tabular-nums">
                  {formatarMoedaBrl(slideAtual.precoPromocional)}
                </span>
                <span className="rounded-full bg-status-positive-bg px-2.5 py-0.5 font-label-sm text-xs font-bold text-status-positive-text">
                  5% OFF extra no PIX
                </span>
              </div>
            )}

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <Link
                to={slideAtual.ctaLink}
                className="inline-flex items-center gap-2 rounded-xl bg-pure-white px-5 py-3 font-label-md text-sm font-bold text-deep-navy no-underline shadow-level-2 transition-colors hover:bg-sky-tint"
              >
                <span>{slideAtual.ctaTexto}</span>
                <Icon nome="arrow_forward" className="text-[18px]" />
              </Link>
              <Link
                to="/catalogo"
                className="inline-flex items-center gap-1.5 rounded-xl border border-pure-white/30 bg-pure-white/10 px-4 py-3 font-label-md text-sm font-semibold text-pure-white no-underline backdrop-blur-sm transition-colors hover:bg-pure-white/20"
              >
                <Icon nome="storefront" className="text-[18px]" />
                <span>Explorar Catálogo</span>
              </Link>
            </div>
          </div>

          {!ehVideo && exibirCarta && (
            <div className="hidden flex-shrink-0 lg:block">
              <Link
                to={slideAtual.ctaLink}
                className="group block overflow-hidden rounded-2xl border-2 border-pure-white/35 bg-deep-navy shadow-level-4 transition-transform duration-300 hover:scale-[1.03]"
              >
                <img
                  src={slideAtual.imagemCarta!}
                  alt={slideAtual.titulo}
                  onError={() =>
                    definirImagensComFalha((atual) => ({
                      ...atual,
                      [`carta-${slideAtual.id}`]: true,
                    }))
                  }
                  className="aspect-[2.5/3.5] w-48 object-cover"
                />
              </Link>
            </div>
          )}
        </div>

        {/* Controles do carrossel + botão fixo de som no canto inferior direito */}
        <div className="pointer-events-none absolute inset-x-4 bottom-4 z-20 flex items-center justify-between gap-3">
          {total > 1 ? (
            <div className="pointer-events-auto flex items-center gap-2 rounded-full bg-deep-navy/70 px-2.5 py-1.5 backdrop-blur-md">
              <button
                type="button"
                aria-label="Slide anterior"
                onClick={() => irParaSlide(indiceSeguro - 1)}
                className="flex h-7 w-7 items-center justify-center rounded-full text-pure-white transition-colors hover:bg-pure-white/20"
              >
                <Icon nome="chevron_left" className="text-[20px]" />
              </button>

              <div className="flex items-center gap-1.5" role="tablist" aria-label="Selecionar destaque">
                {slides.map((slide, indice) => {
                  const ativo = indice === indiceSeguro;
                  return (
                    <button
                      key={slide.id}
                      type="button"
                      role="tab"
                      aria-selected={ativo}
                      aria-label={`Ir para slide ${indice + 1}: ${slide.titulo}`}
                      onClick={() => irParaSlide(indice)}
                      className={`h-2 rounded-full transition-all ${
                        ativo ? 'w-6 bg-pure-white' : 'w-2 bg-pure-white/45 hover:bg-pure-white/80'
                      }`}
                    />
                  );
                })}
              </div>

              <button
                type="button"
                aria-label="Próximo slide"
                onClick={() => irParaSlide(indiceSeguro + 1)}
                className="flex h-7 w-7 items-center justify-center rounded-full text-pure-white transition-colors hover:bg-pure-white/20"
              >
                <Icon nome="chevron_right" className="text-[20px]" />
              </button>
            </div>
          ) : (
            <div />
          )}

          {ehVideo && (
            <button
              type="button"
              aria-pressed={somAtivo}
              aria-label={somAtivo ? 'Desativar som do vídeo' : 'Ativar som do vídeo'}
              onClick={() => definirSomAtivo((atual) => !atual)}
              className="pointer-events-auto inline-flex items-center gap-1.5 rounded-full border border-pure-white/30 bg-deep-navy/80 px-3.5 py-2 font-label-sm text-xs font-semibold text-pure-white shadow-sm backdrop-blur-md transition-colors hover:bg-ocean-blue"
            >
              <Icon nome={somAtivo ? 'volume_up' : 'volume_off'} className="text-[18px]" />
              <span>{somAtivo ? 'Som ativado' : 'Ativar som'}</span>
            </button>
          )}
        </div>
      </div>
    </section>
  );
}
