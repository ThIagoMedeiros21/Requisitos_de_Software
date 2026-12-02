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
  cor: 'Red',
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
      tag: 'Rush',
      estiloTag: 'rush',
      texto: '(This card can attack on the turn in which it is played.)',
    },
    {
      tag: 'When Attacking',
      estiloTag: 'when-attacking',
      texto:
        'Your opponent cannot activate a [Blocker] Character that has 2000 or less power during this battle.',
    },
  ],
  descricaoExibicao:
    'Carta colecionável secreta em exibição especial na vitrine Mais Famosas. Este item é apenas um easter egg comemorativo para visualização e consulta de detalhes — não possui preço, estoque ou opção de compra/carrinho.',
};
