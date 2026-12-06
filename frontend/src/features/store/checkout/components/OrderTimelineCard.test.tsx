import { render, screen } from '@testing-library/react';
import type { PedidoDetalheDto } from '../types/store.types';
import { OrderTimelineCard } from './OrderTimelineCard';

function pedidoComEnvio(statusEnvio: string): PedidoDetalheDto {
  return {
    status: 'PAGO',
    envio: { status: statusEnvio, codigoRastreio: 'BR555666777BR' },
    frete: { modalidade: 'PAC', prazoDias: 5 },
    conciliacoes: [],
    eventos: [],
  } as unknown as PedidoDetalheDto;
}

describe('OrderTimelineCard', () => {
  it('mostra "Enviado" quando o administrador despacha o pedido (StatusEnvio POSTADO)', () => {
    render(<OrderTimelineCard pedido={pedidoComEnvio('POSTADO')} />);

    expect(screen.getByText(/Status atual:/)).toHaveTextContent('Status atual: Enviado');
    const etapa = screen.getByText('Enviado', { selector: 'li span' }).closest('li');
    expect(etapa).toHaveClass('border-ocean-blue');
    const transporte = screen.getByText('Em Transporte').closest('li');
    expect(transporte).not.toHaveClass('border-ocean-blue');
  });
});
