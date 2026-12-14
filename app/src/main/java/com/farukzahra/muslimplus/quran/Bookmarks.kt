package com.farukzahra.muslimplus.quran

/** Regras da lista "Meus marcadores", testaveis sem Android. */
object Bookmarks {
    /** Ordem de leitura: sura crescente e, dentro dela, versiculo crescente. */
    fun sorted(refs: Collection<VerseRef>): List<VerseRef> =
        refs.sortedWith(compareBy({ it.surah }, { it.ayah }))
}
