import { useCallback, useEffect, useRef, useState } from 'react';

interface OpcoesHoverAudio {
  src: string;
  volume?: number;
  loop?: boolean;
  reiniciarAoPausar?: boolean;
}

export function useHoverAudio({
  src,
  volume = 0.65,
  loop = true,
  reiniciarAoPausar = true,
}: OpcoesHoverAudio) {
  const audioRef = useRef<HTMLAudioElement | null>(null);
  const emHoverRef = useRef(false);
  const [tocando, definirTocando] = useState(false);
  const [bloqueadoAutoplay, definirBloqueadoAutoplay] = useState(false);

  const obterAudio = useCallback(() => {
    if (audioRef.current) {
      return audioRef.current;
    }
    if (typeof Audio === 'undefined') {
      return null;
    }
    const audio = new Audio(src);
    audio.loop = loop;
    audio.preload = 'auto';
    audio.volume = volume;
    audioRef.current = audio;
    return audio;
  }, [src, loop, volume]);

  const tentarTocar = useCallback(async () => {
    const audio = obterAudio();
    if (!audio) {
      return;
    }
    try {
      const resultado = audio.play();
      if (resultado && typeof resultado.then === 'function') {
        await resultado;
      }
      definirTocando(true);
      definirBloqueadoAutoplay(false);
    } catch {
      definirTocando(false);
      definirBloqueadoAutoplay(true);
    }
  }, [obterAudio]);

  const parar = useCallback(() => {
    const audio = audioRef.current;
    if (audio) {
      try {
        audio.pause();
        if (reiniciarAoPausar) {
          audio.currentTime = 0;
        }
      } catch {
        // Ignora ambientes de teste sem suporte completo a HTMLMediaElement
      }
    }
    definirTocando(false);
    definirBloqueadoAutoplay(false);
  }, [reiniciarAoPausar]);

  const aoEntrarHover = useCallback(() => {
    emHoverRef.current = true;
    void tentarTocar();
  }, [tentarTocar]);

  const aoSairHover = useCallback(() => {
    emHoverRef.current = false;
    parar();
  }, [parar]);

  const alternarManual = useCallback(() => {
    if (tocando) {
      parar();
    } else {
      void tentarTocar();
    }
  }, [tocando, parar, tentarTocar]);

  // Se o navegador bloqueou o som no hover antes do primeiro gesto na página,
  // desbloqueia automaticamente assim que o usuário interagir enquanto o mouse ainda estiver sobre a carta.
  useEffect(() => {
    if (!bloqueadoAutoplay) {
      return;
    }
    function aoInteragirNaPagina() {
      if (emHoverRef.current) {
        void tentarTocar();
      }
    }
    window.addEventListener('pointerdown', aoInteragirNaPagina, { once: true });
    window.addEventListener('keydown', aoInteragirNaPagina, { once: true });
    return () => {
      window.removeEventListener('pointerdown', aoInteragirNaPagina);
      window.removeEventListener('keydown', aoInteragirNaPagina);
    };
  }, [bloqueadoAutoplay, tentarTocar]);

  useEffect(() => {
    return () => {
      emHoverRef.current = false;
      const audio = audioRef.current;
      if (audio) {
        try {
          audio.pause();
          audio.currentTime = 0;
        } catch {
          // Ignora em ambientes de teste
        }
        audioRef.current = null;
      }
    };
  }, []);

  return {
    tocando,
    bloqueadoAutoplay,
    aoEntrarHover,
    aoSairHover,
    tocar: tentarTocar,
    alternarManual,
    parar,
  };
}
