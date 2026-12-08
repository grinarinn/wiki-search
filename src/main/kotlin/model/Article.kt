package model

/**
 * Одна найденная статья Википедии
 *
 * Это уже "чистые" данные для программы: заголовок, номер страницы
 * и короткий фрагмент текста без HTML-тегов
 */
data class Article(
    val title: String,
    val pageId: Long,
    val snippet: String
) {
    /** Ссылка на статью. По pageid Википедия сама найдёт нужную страницу */
    val url: String
        get() = "https://ru.wikipedia.org/w/index.php?curid=$pageId"
}
