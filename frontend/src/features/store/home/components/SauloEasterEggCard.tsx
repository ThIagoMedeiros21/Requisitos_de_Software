import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { CARTA_SAULO_EASTER_EGG } from '../data/sauloEasterEgg';
import { useHoverAudio } from '../hooks/useHoverAudio';

export function SauloEasterEggCard() {
  const carta = CARTA_SAULO_EASTER_EGG;
  const { tocando, bloqueadoAutoplay, aoEntrarHover, aoSairHover, tocar } = useHoverAudio({
    src: carta.audioUrl,
    volume: 0.65,
    loop: true,
    reiniciarAoPausar: true,
  });

  return (
    <article
      data-testid="card-easter-egg-saulo"
      onMouseEnter={aoEntrarHover}
      onMouseLeave={aoSairHover}
      className={`group flex flex-col overflow-hidden rounded-xl border bg-pure-white p-space-sm transition-all duration-200 ${
        tocando
          ? 'border-amber-400 shadow-lg ring-2 ring-amber-300/60'
          : 'border-amber-300/80 shadow-level-1 hover:-translate-y-0.5 hover:border-amber-400 hover:shadow-level-2'
      }`}
    >
      <Link
        to={carta.rotaDetalhes}
        className="relative block aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-deep-navy no-underline"
        aria-label={`Ver detalhes da carta especial ${carta.nome} (${carta.codigo})`}
      >
        <img
          src={carta.imagem}
          alt={`${carta.nome} — ${carta.subtitulo}`}
          className="h-full w-full object-cover transition-transform duration-300 group-hover:scale-[1.03]"
        />

        {tocando && (
          <span
            role="status"
            className="absolute right-2 bottom-2 left-2 inline-flex items-center justify-center gap-1.5 rounded-full bg-deep-navy/90 px-2.5 py-1 font-label-sm text-[11px] font-bold text-amber-300 shadow-md backdrop-blur-sm"
          >
            <Icon nome="graphic_eq" className="animate-pulse text-[15px]" />
            <span>Tocando: Overtaken</span>
          </span>
        )}

        {bloqueadoAutoplay && !tocando && (
          <button
            type="button"
            onClick={(evento) => {
              evento.preventDefault();
              evento.stopPropagation();
              void tocar();
            }}
            className="absolute right-2 bottom-2 left-2 inline-flex items-center justify-center gap-1.5 rounded-full bg-deep-navy/90 px-2.5 py-1 font-label-sm text-[11px] font-semibold text-pure-white shadow-md backdrop-blur-sm transition-colors hover:bg-ocean-blue"
          >
            <Icon nome="volume_up" className="text-[15px] text-amber-300" />
            <span>Clique para ouvir Overtaken</span>
          </button>
        )}
      </Link>

      <div className="mt-3 flex flex-1 flex-col justify-between gap-2">
        <div>
          <p className="truncate font-label-sm text-[11px] font-semibold text-ocean-blue">
            {carta.codigo} • {carta.cor} • {carta.raridade}
          </p>
          <Link
            to={carta.rotaDetalhes}
            className="mt-0.5 line-clamp-2 block font-headline-sm text-sm font-semibold text-deep-navy no-underline hover:text-ocean-blue"
          >
            {carta.nome}
          </Link>
          <p className="mt-1 truncate font-body-sm text-xs text-text-muted">{carta.afiliacao}</p>
          <p className="mt-1 inline-flex items-center gap-1 font-body-sm text-xs text-amber-700">
            <Icon nome="music_note" className="text-[14px]" />
            <span>Passe o mouse para ouvir o tema</span>
          </p>
        </div>

        <div className="flex items-center justify-between gap-2 border-t border-ice-border pt-2.5">
          <span className="inline-flex items-center gap-1 rounded-md bg-amber-50 px-2 py-1 font-label-sm text-[11px] font-bold text-amber-800 ring-1 ring-amber-200">
            <Icon nome="auto_awesome" className="text-[13px]" />
            <span>Exibição</span>
          </span>

          <Link
            to={carta.rotaDetalhes}
            className="inline-flex items-center gap-1 rounded-lg bg-sky-tint px-3 py-1.5 font-label-sm text-xs font-semibold text-ocean-blue no-underline transition-colors hover:bg-ocean-blue hover:text-pure-white"
          >
            <Icon nome="visibility" className="text-[15px]" />
            <span>Ver detalhes</span>
          </Link>
        </div>
      </div>
    </article>
  );
}
