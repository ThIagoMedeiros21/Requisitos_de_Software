import { useEffect, useState } from 'react';
import { Icon } from '../../../../components/ui/Icon';
import { mensagemErro } from '../../../../lib/api';
import { useStoreUiStore } from '../../../../stores/storeUiStore';
import { simularFrete } from '../api/storeApi';
import type { ModalidadeFrete, OpcaoFreteDto, SimulacaoFreteDto } from '../types/store.types';
import { formatarCep, formatarMoedaBrl, limparCep } from '../utils/storeFormatters';

export function ShippingSimulatorCard({
  modo,
  produtoId,
  quantidade = 1,
  pesoTotalGramas,
  cepInicial = '',
  modalidadeSelecionada = 'PAC',
  aoSelecionarModalidade,
  aoSimularComSucesso,
}: {
  modo: 'simulacao' | 'selecao';
  produtoId?: string;
  quantidade?: number;
  pesoTotalGramas?: number;
  cepInicial?: string;
  modalidadeSelecionada?: ModalidadeFrete;
  aoSelecionarModalidade?: (modalidade: ModalidadeFrete, opcao: OpcaoFreteDto) => void;
  aoSimularComSucesso?: (simulacao: SimulacaoFreteDto) => void;
}) {
  const cepSimulacao = useStoreUiStore((s) => s.cepSimulacao);
  const definirCepSimulacao = useStoreUiStore((s) => s.definirCepSimulacao);

  const [cepDigitado, definirCepDigitado] = useState(
    formatarCep(cepInicial || cepSimulacao || ''),
  );
  const [simulacao, definirSimulacao] = useState<SimulacaoFreteDto | null>(null);
  const [erroSimulacao, definirErroSimulacao] = useState<string | null>(null);
  const [carregando, definirCarregando] = useState(false);

  async function executarSimulacao(cepAlvo: string) {
    const digitos = limparCep(cepAlvo);
    if (digitos.length !== 8) {
      definirErroSimulacao('Informe um CEP válido com 8 dígitos (ex: 01310-100).');
      definirSimulacao(null);
      return;
    }

    definirCarregando(true);
    definirErroSimulacao(null);
    try {
      const resultado = await simularFrete({
        cep: formatarCep(digitos),
        produtoId,
        quantidade: produtoId ? quantidade : undefined,
      });
      definirSimulacao(resultado);
      definirCepSimulacao(resultado.cep);
      aoSimularComSucesso?.(resultado);
    } catch (erro) {
      definirSimulacao(null);
      definirErroSimulacao(mensagemErro(erro));
    } finally {
      definirCarregando(false);
    }
  }

  useEffect(() => {
    const cepFormatado = formatarCep(cepInicial);
    if (limparCep(cepFormatado).length === 8) {
      definirCepDigitado(cepFormatado);
      void executarSimulacao(cepFormatado);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [cepInicial, produtoId, quantidade, pesoTotalGramas]);

  return (
    <section className="space-y-4 rounded-xl border border-ice-border bg-pure-white p-space-md shadow-level-1">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <Icon nome="local_shipping" className="text-[20px] text-ocean-blue" />
          <h3 className="font-headline-sm text-headline-sm text-deep-navy">
            {modo === 'selecao' ? 'Cálculo de Frete & Envio' : 'Simulação de Envio'}
          </h3>
        </div>
        {(simulacao?.pesoTotalGramas ?? pesoTotalGramas) !== undefined && (
          <span className="font-label-sm text-xs text-text-muted">
            Peso estimado total:{' '}
            <strong className="font-tabular-stat text-deep-navy">
              {simulacao?.pesoTotalGramas ?? pesoTotalGramas}g
            </strong>
          </span>
        )}
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          void executarSimulacao(cepDigitado);
        }}
        className="flex flex-wrap items-center gap-2"
      >
        <label htmlFor="simulador-frete-cep" className="sr-only">
          CEP de entrega
        </label>
        <input
          id="simulador-frete-cep"
          type="text"
          inputMode="numeric"
          maxLength={9}
          value={cepDigitado}
          onChange={(e) => definirCepDigitado(formatarCep(e.target.value))}
          placeholder="00000-000"
          aria-label="CEP para cálculo de frete"
          className="w-44 rounded-lg bg-surface-container-low px-3 py-2 font-tabular-stat text-sm text-deep-navy ring-1 ring-steel-border outline-none focus:bg-pure-white focus:ring-2 focus:ring-ocean-blue"
        />
        <button
          type="submit"
          disabled={carregando}
          className="rounded-lg bg-sky-tint px-4 py-2 font-label-sm text-xs font-semibold text-ocean-blue transition-colors hover:bg-ocean-blue hover:text-pure-white disabled:opacity-50"
        >
          {carregando ? 'Calculando...' : 'Calcular'}
        </button>
      </form>

      {erroSimulacao && (
        <div
          role="alert"
          className="flex items-start gap-2 rounded-xl bg-error-container p-3 font-body-sm text-xs font-semibold text-on-error-container"
        >
          <Icon nome="error" className="mt-0.5 flex-shrink-0 text-[18px]" />
          <span>{erroSimulacao}</span>
        </div>
      )}

      {simulacao && simulacao.opcoes.length > 0 && (
        <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
          {simulacao.opcoes.map((opcao) => {
            const mod = opcao.modalidade.toUpperCase() as ModalidadeFrete;
            const selecionada = modo === 'selecao' && modalidadeSelecionada === mod;
            const rotulo =
              mod === 'SEDEX' ? 'Expresso (SEDEX)' : 'Envio Econômico (PAC)';

            if (modo === 'selecao') {
              return (
                <label
                  key={opcao.modalidade}
                  className={`flex cursor-pointer items-center justify-between gap-3 rounded-xl border p-3 transition-colors ${
                    selecionada
                      ? 'border-2 border-ocean-blue bg-status-positive-bg/40'
                      : 'border-ice-border bg-surface-container-low/50 hover:border-ocean-blue/50'
                  }`}
                >
                  <div className="flex items-center gap-2.5">
                    <input
                      type="radio"
                      name="modalidade-frete"
                      value={mod}
                      checked={selecionada}
                      onChange={() => aoSelecionarModalidade?.(mod, opcao)}
                      className="h-4 w-4 accent-ocean-blue"
                    />
                    <div>
                      <span className="block font-headline-sm text-xs font-bold text-deep-navy">
                        {rotulo}
                      </span>
                      <span className="block font-body-sm text-[11px] text-text-muted">
                        Entrega em até {opcao.prazoDias}{' '}
                        {opcao.prazoDias === 1 ? 'dia útil' : 'dias úteis'}
                      </span>
                    </div>
                  </div>
                  <span className="font-tabular-price text-sm font-bold text-deep-navy">
                    {formatarMoedaBrl(opcao.valor)}
                  </span>
                </label>
              );
            }

            return (
              <div
                key={opcao.modalidade}
                className="flex items-center justify-between rounded-xl border border-ice-border bg-surface-container-low/60 p-3"
              >
                <div>
                  <span className="block font-headline-sm text-xs font-bold text-deep-navy">
                    Correios {opcao.modalidade}
                  </span>
                  <span className="block font-body-sm text-[11px] text-text-muted">
                    {opcao.prazoDias} {opcao.prazoDias === 1 ? 'dia útil' : 'dias úteis'}
                  </span>
                </div>
                <span className="font-tabular-price text-sm font-bold text-ocean-blue">
                  {formatarMoedaBrl(opcao.valor)}
                </span>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
