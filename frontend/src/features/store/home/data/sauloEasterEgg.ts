export interface EfeitoCartaEspecial {
  tag: string;
  estiloTag: 'rush' | 'when-attacking';
  texto: string;
}

export interface CartaEasterEgg {
  id: string;
  rotaDetalhes: string;
  codigo: string;
  nome: string;
  subtitulo: string;
  raridade: string;
  condicao: string;
  tipo: string;
  cor: string;
  poder: string;
  custo: string;
  afiliacao: string;
  colecao: string;
  imagem: string;
  audioUrl: string;
  audioTitulo: string;
  youtubeUrl: string;
  efeitos: EfeitoCartaEspecial[];
  descricaoExibicao: string;
}

export const CARTA_SAULO_EASTER_EGG: CartaEasterEgg = {
  id: 'easter-egg-saulo',
  rotaDetalhes: '/carta-especial/saulo',
  codigo: 'OP01-121',
  nome: 'Saulo',
  subtitulo: 'The Coconut Pirates / East Blue',
  raridade: 'SEC',
  condicao: 'Near Mint',
  tipo: 'Character',
  cor: 'Java',
  poder: '10000',
  custo: '9',
  afiliacao: 'The Coconut Pirates / East Blue',
  colecao: 'OP-01 • Edição Secreta TCGHub',
  imagem: '/easter-eggs/saulo-op01-121.jpg',
  audioUrl: '/audio/overtaken.mp3',
  audioTitulo: 'One Piece OST — Overtaken',
  youtubeUrl: 'https://www.youtube.com/watch?v=daFi4MScfl8',
  efeitos: [
    {
      tag: 'Context Mapper',
      estiloTag: 'rush',
      texto:
        'Mapeia todos os Bounded Contexts em CML e expõe instantaneamente qualquer acoplamento indevido ou vazamento de domínio no campo adversário.',
    },
    {
      tag: 'DDD • Linguagem Onipresente',
      estiloTag: 'when-attacking',
      texto:
        'Ao atacar, impõe rigorosamente os limites de Agregado: o oponente não pode ativar nenhum [Blocker] ou modelo anêmico com poder igual ou inferior a 2000 durante esta batalha.',
    },
  ],
  descricaoExibicao: '',
};
