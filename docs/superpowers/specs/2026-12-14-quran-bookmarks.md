# Tela de marcadores do Alcorão (Q12)

Data: 14/12/2026
Autorização: pedido explícito do usuário ("pode fazer tb ja e subir").

## Problema

O marcador do leitor grava o versículo no aparelho, mas o app só mostra
contadores: um selo por sura na lista e o total na aba Progresso. Não existe
lugar para abrir o que foi marcado.

## Comportamento

1. **Entrada na aba Leitura**: ícone de marcador à direita do campo de busca,
   com a contagem total. Abre a tela de marcadores.
2. **Entrada na aba Progresso**: o texto "X marcadores no total" vira botão e
   abre a mesma tela.
3. **Tela "Meus marcadores"**:
   - lista ordenada por sura e versículo;
   - cada linha mostra nome da sura, referência `sura:verso` e o texto árabe
     do versículo em até duas linhas;
   - toque na linha abre o leitor naquele versículo;
   - ícone de marcador preenchido remove aquele marcador na hora;
   - lista vazia mostra uma frase explicando como marcar.
4. Tudo local (DataStore), sem backend e sem novo asset.

## Fora de escopo

- Editar ou reordenar marcadores.
- Sincronizar entre aparelhos.
- Marcador de página (só versículo).

## Testes

- `BookmarksTest` (JVM): ordenação por sura/versículo.
- E2E `QuranBookmarksTest`: abre a tela pelo ícone, confere a linha, abre o
  leitor no ponto e remove o marcador.
