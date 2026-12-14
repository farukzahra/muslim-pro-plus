package com.farukzahra.muslimplus.ui.screens.quran

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.farukzahra.muslimplus.ServiceLocator
import com.farukzahra.muslimplus.quran.Bookmarks
import com.farukzahra.muslimplus.quran.VerseRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Uma linha da tela de marcadores, com o texto ja resolvido. */
data class BookmarkItem(
    val ref: VerseRef,
    val surahName: String,
    val arabic: String,
)

class BookmarksViewModel(application: Application) : AndroidViewModel(application) {
    private val readerState = ServiceLocator.readerState
    private val repository = ServiceLocator.quran

    val items: StateFlow<List<BookmarkItem>> = readerState.bookmarks
        .map { refs ->
            // Le o asset fora da main: cada verso e uma linha do arquivo.
            withContext(Dispatchers.IO) {
                Bookmarks.sorted(refs).map { ref ->
                    BookmarkItem(
                        ref = ref,
                        surahName = repository.surah(ref.surah)?.nameLatin.orEmpty(),
                        arabic = repository.verse(ref.surah, ref.ayah)?.text.orEmpty(),
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun remove(ref: VerseRef) {
        viewModelScope.launch { readerState.toggleBookmark(ref.surah, ref.ayah) }
    }
}
