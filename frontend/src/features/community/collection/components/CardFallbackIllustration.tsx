export function CardFallbackIllustration({
  codigo,
  nome,
}: {
  codigo: string;
  nome: string;
}) {
  return (
    <div className="flex h-full w-full flex-col items-center justify-center bg-gradient-to-br from-deep-navy via-primary to-ocean-blue p-4 text-center text-pure-white">
      <svg
        viewBox="0 0 80 100"
        className="mb-2 h-20 w-16 opacity-90"
        fill="none"
        aria-hidden="true"
      >
        <rect
          x="6"
          y="6"
          width="68"
          height="88"
          rx="8"
          stroke="#A0C9FF"
          strokeWidth="2.5"
          fill="rgba(255,255,255,0.06)"
        />
        <circle cx="40" cy="38" r="14" stroke="#E0ECF8" strokeWidth="2" />
        <path
          d="M40 28v20M31 38h18M30 48c3 4 6 6 10 6s7-2 10-6"
          stroke="#FFFFFF"
          strokeWidth="2"
          strokeLinecap="round"
        />
        <rect x="18" y="68" width="44" height="6" rx="3" fill="#2563EB" />
        <rect x="24" y="78" width="32" height="4" rx="2" fill="#8EBDF9" />
      </svg>
      <span className="font-headline-sm text-xs font-bold tracking-wider text-sky-tint uppercase">
        {codigo}
      </span>
      <span className="mt-0.5 line-clamp-2 font-body-sm text-[11px] text-pure-white/85">
        {nome}
      </span>
    </div>
  );
}
