import { Link } from 'react-router';
import { Icon } from '../../../../components/ui/Icon';
import { CARTA_SAULO_EASTER_EGG } from '../data/sauloEasterEgg';
import { useHoverAudio } from '../hooks/useHoverAudio';

export function SauloEasterEggCard() {
  const carta = CARTA_SAULO_EASTER_EGG;
  const { aoEntrarHover, aoSairHover } = useHoverAudio({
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
      className="flex flex-col overflow-hidden rounded-xl border border-ice-border bg-pure-white p-space-sm shadow-level-1 transition-shadow hover:shadow-level-2"
    >
      <Link
        to={carta.rotaDetalhes}
        className="relative block aspect-[2.5/3.5] w-full overflow-hidden rounded-lg bg-surface-container-low no-underline"
        aria-label={`Ver detalhes da carta especial ${carta.nome} (${carta.codigo})`}
      >
        <img
          src={carta.imagem}
          alt={`${carta.nome} — ${carta.subtitulo}`}
          className="h-full w-full object-cover transition-transform duration-200 hover:scale-[1.02]"
        />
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
        </div>

        <div className="flex items-center justify-end gap-2 border-t border-ice-border pt-2.5">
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
