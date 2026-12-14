# Plano — tela de marcadores (Q12)

Spec: [2026-12-14-quran-bookmarks.md](../specs/2026-12-14-quran-bookmarks.md)

1. Helper `Bookmarks` com ordenação e item de lista (teste JVM).
2. `BookmarksViewModel`: lê `readerState.bookmarks`, resolve sura e texto em
   `Dispatchers.IO`, expõe `items` e `remove`.
3. `BookmarksScreen`: topo com voltar, estado vazio, lista clicável e remoção.
4. Rota `bookmarks` em `MuslimPlusApp`.
5. Entradas: ícone no campo de busca e botão no cartão de Progresso.
6. Strings nos três idiomas.
7. Testes JVM + E2E, `test`, `lint`, `install-local`.
