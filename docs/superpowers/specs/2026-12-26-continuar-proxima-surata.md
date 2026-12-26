# Reprodução contínua entre suratas

Data: 26/12/2026
Autorização: pedido explícito do usuário ("tem que colocar uma opção na configuração para continuar").

## Comportamento

1. **Padrão continua igual:** ao terminar a surata, o áudio para.
2. **Opção "Continuar na próxima surata"** (padrão desligada), em dois lugares:
   - folha de exibição do leitor (ao lado de "Manter tela ligada");
   - Configurações → exibição do Alcorão (`QuranDisplayScreen`).
3. Com a opção ligada, quando a fila da surata termina, o service de áudio monta a
   fila da próxima surata (sura + 1) na mesma voz, começa do versículo 1 e toca.
   Em An-Nas (114) para, porque não há próxima.
4. **O áudio ouvido fica guardado por voz.** Ao começar a tocar uma surata (play
   manual ou avanço automático), o app baixa a surata inteira para a voz atual
   em segundo plano, sem diálogo. Enquanto o download não termina, a surata
   não conta como baixada; só com todos os versos salvos ela aparece como
   baixada (selo na lista de suratas e "Baixado" no leitor). O "Baixar todo o
   Alcorão" continua em Configurações → áudio e armazenamento.

## Implementação

- `SettingsRepository`: chave `quran_continue_surah` (padrão `false`).
- `QuranAutoAdvance`: `nextSurah` puro.
- `QuranPlaybackService`: ouve `STATE_ENDED`, emenda a próxima surata e chama
  `QuranAudioLibrary.keep` para guardar o áudio na voz atual.
- `QuranAudioLibrary.keep`: baixa a surata inteira se ainda não estiver completa.
- `QuranViewModel.savedSurahs`: selo de baixada na lista só com todos os versos.
- `QuranReaderViewModel.onVerseAudio`: chama `keep` ao iniciar a reprodução.

## Testes

- `QuranAutoAdvanceTest` (JVM): próxima surata e fim em 114.
- E2E `QuranContinueSurahTest`: liga/desliga nas duas telas e persiste.
