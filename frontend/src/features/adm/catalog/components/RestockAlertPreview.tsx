import { useQuery } from '@tanstack/react-query';
import { Icon } from '../../../../components/ui/Icon';
import { consultaPrevia } from '../../aviseme/api/adminAviseMeQueries';

/**
 * Tela T-P25: prévia da reposição no painel de edição do catálogo (RN003). Aparece só quando a
 * quantidade digitada aumenta o estoque e há clientes na fila do Avise-me.
 */
export function RestockAlertPreview({ sku, acrescimo }: { sku: string; acrescimo: number }) {
  const ativo = acrescimo > 0;
  const { data: previa } = useQuery({ ...consultaPrevia(sku, Math.max(acrescimo, 1)), enabled: ativo });

  if (!ativo || !previa) return null;
  const naFila = previa.atendidos.length + previa.restantes;
  if (naFila === 0) return null;

  return (
    <p
      role="status"
      aria-label="Prévia do Avise-me"
      className="flex items-start gap-2 rounded-lg bg-sky-tint px-3 py-2 font-body-sm text-[12px] text-ocean-blue"
    >
      <Icon nome="notifications_active" className="mt-0.5 text-[16px]" />
      <span>
        {naFila} {naFila === 1 ? 'cliente na fila' : 'clientes na fila'}; {previa.atendidos.length}{' '}
        {previa.atendidos.length === 1 ? 'será avisado' : 'serão avisados'}
        {previa.atendidos.length > 0 && ` (${previa.atendidos.join(', ')})`}, {previa.restantes}{' '}
        {previa.restantes === 1 ? 'continua' : 'continuam'} na fila, {previa.livres}{' '}
        {previa.livres === 1 ? 'unidade fica livre' : 'unidades ficam livres'}.
      </span>
    </p>
  );
}
