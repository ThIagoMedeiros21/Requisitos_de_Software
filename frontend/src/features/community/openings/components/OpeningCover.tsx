import { useEffect, useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';

const IMAGEM_FALLBACK_ONE_PIECE =
  'https://s4.anilist.co/file/anilistcdn/media/anime/banner/21-wf37VakJmZqs.jpg';

interface OpeningCoverProps {
  numero: number;
  nome: string;
  imagem?: string | null;
  className?: string;
}

export function OpeningCover({
  numero,
  nome,
  imagem,
  className = 'aspect-video w-full',
}: OpeningCoverProps) {
  const [falhouPrincipal, definirFalhouPrincipal] = useState(false);
  const [falhouFallback, definirFalhouFallback] = useState(false);
  const codigoOp = `OP ${String(numero).padStart(2, '0')}`;

  useEffect(() => {
    definirFalhouPrincipal(false);
    definirFalhouFallback(false);
  }, [imagem]);

  const urlPrincipal = imagem?.trim() ?? '';

  if (urlPrincipal && !falhouPrincipal) {
    return (
      <div className={`overflow-hidden bg-deep-navy ${className}`}>
        <img
          src={urlPrincipal}
          alt={`Capa da abertura ${nome}`}
          onError={() => definirFalhouPrincipal(true)}
          className="h-full w-full object-cover"
        />
      </div>
    );
  }

  if (!falhouFallback && urlPrincipal !== IMAGEM_FALLBACK_ONE_PIECE) {
    return (
      <div className={`overflow-hidden bg-deep-navy ${className}`}>
        <img
          src={IMAGEM_FALLBACK_ONE_PIECE}
          alt={`Capa da abertura ${nome}`}
          onError={() => definirFalhouFallback(true)}
          className="h-full w-full object-cover"
        />
      </div>
    );
  }

  return (
    <div
      className={`flex flex-col items-center justify-center bg-gradient-to-br from-deep-navy via-primary to-ocean-blue p-3 text-center text-pure-white ${className}`}
    >
      <Icon nome="library_music" className="text-[28px] text-sky-tint" />
      <span className="mt-1 font-label-sm text-[11px] font-bold tracking-wider text-sky-tint uppercase">
        {codigoOp}
      </span>
      <span className="line-clamp-1 font-headline-sm text-xs text-pure-white">{nome}</span>
    </div>
  );
}
