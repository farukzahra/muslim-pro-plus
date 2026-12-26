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
4. Se a próxima surata **não** estiver baixada para a voz atual, o app pergunta
   "Baixar a próxima surata?" (Baixar / Agora não). O áudio já continua tocando
   em streaming; "Baixar" dispara o download normal pelo `QuranAudioLibrary`.
   Se já estiver baixada, continua sem perguntar.

## Implementação

- `SettingsRepository`: chave `quran_continue_surah` (padrão `false`).
- `QuranAutoAdvance`: `nextSurah` puro + `StateFlow` do pedido de download.
- `QuranPlaybackService`: ouve `STATE_ENDED` e emenda a próxima surata.
- `MuslimPlusApp`: diálogo global do pedido de download.

## Testes

- `QuranAutoAdvanceTest` (JVM): próxima surata e fim em 114.
- E2E `QuranContinueSurahTest`: liga/desliga nas duas telas e persiste.
