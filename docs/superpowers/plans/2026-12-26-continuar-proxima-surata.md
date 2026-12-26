# Plano — continuar na próxima surata

Spec: [2026-12-26-continuar-proxima-surata.md](../specs/2026-12-26-continuar-proxima-surata.md)

1. Preferência `quranContinueSurah` em `SettingsRepository` (padrão desligada).
2. `QuranAutoAdvance` com `nextSurah` e estado do pedido de download.
3. `QuranPlaybackService`: ao receber `STATE_ENDED`, emenda a próxima surata na
   mesma voz; pergunta download se não estiver salva.
4. Switch na folha do leitor e em Configurações → exibição do Alcorão.
5. `QuranAudioLibrary.keep` baixa a surata inteira ao começar a tocar, por voz;
   selo de baixada na lista só com todos os versos salvos.
6. Strings nos três idiomas; testes JVM + E2E; `test`, `lint`, `install-local`.
