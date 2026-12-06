import { useEffect, useRef } from 'react';
import { Icon } from '../../../../components/ui/Icon';

/**
 * Quadro de assinatura digital (decisão D4): o recebedor assina com o mouse ou o
 * dedo, e a assinatura sai como PNG em data URL. `aoAlterar('')` quando limpo.
 */
export function SignaturePad({ aoAlterar }: { aoAlterar: (assinatura: string) => void }) {
  const quadro = useRef<HTMLCanvasElement>(null);
  const desenhando = useRef(false);

  useEffect(() => {
    const contexto = quadro.current?.getContext('2d');
    if (contexto) {
      contexto.lineWidth = 2.5;
      contexto.lineCap = 'round';
      contexto.strokeStyle = '#0b1f3a';
    }
  }, []);

  function ponto(evento: React.PointerEvent<HTMLCanvasElement>) {
    const canvas = evento.currentTarget;
    const caixa = canvas.getBoundingClientRect();
    return {
      x: ((evento.clientX - caixa.left) * canvas.width) / caixa.width,
      y: ((evento.clientY - caixa.top) * canvas.height) / caixa.height,
    };
  }

  function iniciar(evento: React.PointerEvent<HTMLCanvasElement>) {
    const contexto = evento.currentTarget.getContext('2d');
    if (!contexto) return;
    evento.currentTarget.setPointerCapture?.(evento.pointerId);
    desenhando.current = true;
    const { x, y } = ponto(evento);
    contexto.beginPath();
    contexto.moveTo(x, y);
  }

  function mover(evento: React.PointerEvent<HTMLCanvasElement>) {
    const contexto = evento.currentTarget.getContext('2d');
    if (!desenhando.current || !contexto) return;
    const { x, y } = ponto(evento);
    contexto.lineTo(x, y);
    contexto.stroke();
  }

  function terminar(evento: React.PointerEvent<HTMLCanvasElement>) {
    if (!desenhando.current) return;
    desenhando.current = false;
    aoAlterar(evento.currentTarget.toDataURL('image/png'));
  }

  function limpar() {
    const canvas = quadro.current;
    canvas?.getContext('2d')?.clearRect(0, 0, canvas.width, canvas.height);
    aoAlterar('');
  }

  return (
    <div className="space-y-1.5">
      <canvas
        ref={quadro}
        width={440}
        height={140}
        aria-label="Quadro de assinatura do recebedor"
        onPointerDown={iniciar}
        onPointerMove={mover}
        onPointerUp={terminar}
        onPointerLeave={terminar}
        className="h-[140px] w-full touch-none rounded-xl border border-dashed border-steel-border bg-surface-container-low"
      />
      <div className="flex items-center justify-between font-body-sm text-[12px] text-text-muted">
        <span>Assine dentro do quadro</span>
        <button
          type="button"
          onClick={limpar}
          className="inline-flex items-center gap-1 rounded-lg px-2 py-1 font-label-sm text-label-sm font-semibold text-ocean-blue hover:bg-sky-tint/40"
        >
          <Icon nome="ink_eraser" className="text-[16px]" />
          Limpar
        </button>
      </div>
    </div>
  );
}
