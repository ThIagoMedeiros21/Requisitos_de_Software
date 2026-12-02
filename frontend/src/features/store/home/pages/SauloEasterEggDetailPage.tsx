import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { CARTA_SAULO_EASTER_EGG } from '../data/sauloEasterEgg';
import { useHoverAudio } from '../hooks/useHoverAudio';

export function SauloEasterEggDetailPage() {
  const carta = CARTA_SAULO_EASTER_EGG;
  const [ampliada, definirAmpliada] = useState(false);
  const [fixadoManual, definirFixadoManual] = useState(false);
  const { tocando, bloqueadoAutoplay, aoEntrarHover, aoSairHover, alternarManual, parar } =
    useHoverAudio({
      src: carta.audioUrl,
      volume: 0.7,
      loop: true,
      reiniciarAoPausar: false,
    });

  useEffect(() => {
    if (!ampliada) {
      return;
    }
    function aoTeclar(evento: KeyboardEvent) {
      if (evento.key === 'Escape') {
        definirAmpliada(false);
      }
    }
    window.addEventListener('keydown', aoTeclar);
    return () => window.removeEventListener('keydown', aoTeclar);
  }, [ampliada]);

  function aoAlternarBotaoAudio() {
    if (tocando) {
      definirFixadoManual(false);
      parar();
    } else {
      definirFixadoManual(true);
      alternarManual();
    }
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <nav aria-label="Breadcrumb" className="font-body-sm text-xs text-text-muted">
          <Link to="/" className="text-ocean-blue no-underline hover:underline">
            Início
          </Link>{' '}
          / <span className="text-text-muted">Mais Famosas</span> /{' '}
          <span className="font-semibold text-deep-navy">
            {carta.codigo} — {carta.nome}
          </span>
        </nav>

        <Link
          to="/"
          className="inline-flex items-center gap-1 font-label-sm text-xs font-semibold text-ocean-blue no-underline hover:text-deep-navy"
        >
          <Icon nome="arrow_back" className="text-[16px]" />
          <span>Voltar para a Página Inicial</span>
        </Link>
      </div>

      <section className="grid grid-cols-1 gap-space-lg lg:grid-cols-12">
        <div className="flex flex-col items-center justify-center gap-4 rounded-2xl border border-amber-300/80 bg-pure-white p-space-lg shadow-level-1 lg:col-span-5">
          <button
            type="button"
            onClick={() => definirAmpliada(true)}
            onMouseEnter={() => {
              if (!fixadoManual) {
                aoEntrarHover();
              }
            }}
            onMouseLeave={() => {
              if (!fixadoManual) {
                aoSairHover();
              }
            }}
            aria-label={`Ampliar visualização da carta ${carta.nome}`}
            className={`group relative aspect-[2.5/3.5] w-full max-w-xs cursor-zoom-in overflow-hidden rounded-xl bg-deep-navy shadow-lg transition-all duration-300 ${
              tocando
                ? 'ring-2 ring-amber-400 hover:scale-[1.02]'
                : 'hover:scale-[1.02] hover:ring-2 hover:ring-amber-300'
            }`}
          >
            <img
              src={carta.imagem}
              alt={`${carta.nome} — ${carta.subtitulo}`}
              className="h-full w-full object-cover"
            />

            <span className="absolute right-3 bottom-3 inline-flex items-center gap-1 rounded-full bg-deep-navy/85 px-2.5 py-1 font-label-sm text-[11px] font-semibold text-pure-white opacity-90 shadow-sm backdrop-blur-sm transition-opacity group-hover:opacity-100">
              <Icon nome="zoom_in" className="text-[15px]" />
              <span>Ampliar</span>
            </span>
          </button>

          <div className="flex w-full max-w-xs items-center justify-between text-xs text-text-muted">
            <span>{carta.colecao}</span>
            <span className="font-mono font-semibold text-deep-navy">{carta.codigo}</span>
          </div>

          <div className="flex w-full max-w-xs flex-wrap items-center justify-between gap-2 rounded-xl border border-ice-border bg-surface-container-low p-3">
            <div className="min-w-0">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                Trilha Sonora
              </span>
              <span className="block truncate font-body-sm text-xs font-semibold text-deep-navy">
                {carta.audioTitulo}
              </span>
            </div>

            <button
              type="button"
              onClick={aoAlternarBotaoAudio}
              aria-pressed={tocando}
              className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 font-label-sm text-xs font-bold transition-colors ${
                tocando
                  ? 'bg-amber-500 text-deep-navy hover:bg-amber-400'
                  : 'bg-ocean-blue text-pure-white hover:bg-deep-navy'
              }`}
            >
              <Icon nome={tocando ? 'pause' : 'play_arrow'} className="text-[16px]" />
              <span>{tocando ? 'Pausar' : 'Tocar Overtaken'}</span>
            </button>

            {bloqueadoAutoplay && !tocando && (
              <p className="w-full font-body-sm text-[11px] text-text-muted">
                Clique em <strong>Tocar Overtaken</strong> para iniciar o áudio no navegador.
              </p>
            )}
          </div>
        </div>

        <div className="space-y-5 rounded-2xl border border-ice-border bg-pure-white p-space-lg shadow-level-1 lg:col-span-7">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 rounded bg-amber-50 px-2.5 py-0.5 font-mono text-xs font-bold text-amber-900 ring-1 ring-amber-200">
                <Icon nome="auto_awesome" className="text-[14px] text-amber-600" />
                <span>
                  {carta.codigo} • {carta.raridade} • Easter Egg
                </span>
              </span>

              <span className="inline-flex items-center gap-1 rounded-full bg-sky-tint px-3 py-1 font-label-sm text-xs font-semibold text-ocean-blue">
                <Icon nome="visibility" className="text-[15px]" />
                <span>Somente Visualização</span>
              </span>
            </div>

            <h1 className="font-headline-xl text-headline-xl text-deep-navy">{carta.nome}</h1>
            <p className="font-body-md text-sm font-medium text-text-muted">{carta.subtitulo}</p>
          </div>

          <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                TIPO
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {carta.tipo}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                COR
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {carta.cor}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                PODER
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {carta.poder}
              </span>
            </div>
            <div className="rounded-lg bg-surface-container-low p-3">
              <span className="block font-label-sm text-[10px] font-bold tracking-wider text-secondary uppercase">
                CUSTO
              </span>
              <span className="mt-0.5 block font-headline-sm text-sm text-deep-navy">
                {carta.custo}
              </span>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-4 font-body-sm text-xs text-text-muted">
            <span>
              Raridade: <strong className="text-deep-navy">{carta.raridade} (Secret Rare)</strong>
            </span>
            <span>
              Condição: <strong className="text-deep-navy">{carta.condicao}</strong>
            </span>
            <span>
              Afiliação: <strong className="text-deep-navy">{carta.afiliacao}</strong>
            </span>
          </div>

          <div className="space-y-3 rounded-xl border border-ice-border bg-surface-container-low/70 p-4">
            <h2 className="font-headline-sm text-sm font-bold text-deep-navy">Efeitos da Carta</h2>
            <ul className="space-y-2.5">
              {carta.efeitos.map((efeito) => (
                <li key={efeito.tag} className="font-body-sm text-sm leading-relaxed text-deep-navy">
                  <span
                    className={`mr-2 inline-block rounded px-2 py-0.5 font-label-sm text-xs font-bold text-pure-white ${
                      efeito.estiloTag === 'rush' ? 'bg-amber-600' : 'bg-ocean-blue'
                    }`}
                  >
                    {efeito.tag}
                  </span>
                  <span>{efeito.texto}</span>
                </li>
              ))}
            </ul>
          </div>

          <div className="space-y-2 rounded-xl border border-amber-200 bg-amber-50/70 p-4">
            <div className="flex items-center gap-2 font-headline-sm text-sm font-bold text-amber-950">
              <Icon nome="workspace_premium" className="text-[20px] text-amber-600" />
              <span>Item Colecionável Especial — Não disponível para compra</span>
            </div>
            <p className="font-body-sm text-xs leading-relaxed text-amber-900/90">
              {carta.descricaoExibicao}
            </p>
            <div className="pt-1">
              <a
                href={carta.youtubeUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1 font-label-sm text-xs font-semibold text-ocean-blue no-underline hover:underline"
              >
                <Icon nome="open_in_new" className="text-[14px]" />
                <span>Ouvir tema Overtaken no YouTube</span>
              </a>
            </div>
          </div>
        </div>
      </section>

      {ampliada && (
        <div
          role="dialog"
          aria-modal="true"
          aria-label={`Visualização ampliada da carta ${carta.nome}`}
          onClick={() => definirAmpliada(false)}
          className="fixed inset-0 z-50 flex items-center justify-center bg-deep-navy/85 p-4 backdrop-blur-sm"
        >
          <div
            onClick={(evento) => evento.stopPropagation()}
            className="relative max-h-[92vh] max-w-md overflow-hidden rounded-2xl bg-deep-navy shadow-2xl ring-2 ring-amber-400/80"
          >
            <button
              type="button"
              onClick={() => definirAmpliada(false)}
              aria-label="Fechar visualização ampliada"
              className="absolute top-3 right-3 z-10 flex h-9 w-9 items-center justify-center rounded-full bg-deep-navy/85 text-pure-white shadow-md hover:bg-ocean-blue"
            >
              <Icon nome="close" className="text-[20px]" />
            </button>
            <img
              src={carta.imagem}
              alt={`${carta.nome} — ${carta.subtitulo}`}
              className="max-h-[88vh] w-auto object-contain"
            />
          </div>
        </div>
      )}
    </div>
  );
}
