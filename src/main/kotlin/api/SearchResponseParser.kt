package api

import com.google.gson.Gson
import com.google.gson.JsonParseException
import model.Article

/**
 * Разбирает JSON-ответ Википедии с помощью библиотеки Gson
 * и превращает его в список [Article]
 */
class SearchResponseParser(private val gson: Gson = Gson()) {

    /**
     * @throws WikiSearchException если ответ не похож на ответ поиска
     */
    fun parse(json: String): List<Article> {
        val response = try {
            gson.fromJson(json, SearchResponse::class.java)
        } catch (e: JsonParseException) {
            throw WikiSearchException("Не удалось разобрать ответ сервера.", e)
        } ?: throw WikiSearchException("Сервер прислал пустой ответ.")

        // Википедия может ответить {"error": {...}} — например, если запрос слишком длинный
        response.error?.let {
            throw WikiSearchException("Википедия вернула ошибку: ${it.info ?: it.code}")
        }

        val items = response.query?.search
            ?: throw WikiSearchException("В ответе сервера нет результатов поиска.")

        // mapNotNull пропускает элементы, у которых нет заголовка или номера страницы
        return items.mapNotNull { item ->
            val title = item.title ?: return@mapNotNull null
            val pageId = item.pageid ?: return@mapNotNull null
            Article(title, pageId, cleanSnippet(item.snippet.orEmpty()))
        }
    }

    /**
     * В snippet приходят HTML-теги (<span class="searchmatch">) и коды вроде &quot
     * Для консоли убираем теги и заменяем коды на обычные символы
     */
    internal fun cleanSnippet(raw: String): String =
        raw.replace(TAG_REGEX, "")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&amp;", "&")
            .replace(SPACES_REGEX, " ")
            .trim()

    private companion object {
        val TAG_REGEX = Regex("<[^>]*>")
        val SPACES_REGEX = Regex("\\s+")
    }
}

/*
 * Классы ниже повторяют структуру JSON-ответа, Gson заполняет их сам.
 * Все поля nullable: если сервер чего-то не пришлёт, будет null, а не падение.
 * Пример ответа: {"query": {"search": [{"title": "...", "pageid": 11099, "snippet": "..."}]}}
 */
internal data class SearchResponse(
    val query: QueryPart? = null,
    val error: ErrorPart? = null
)

internal data class QueryPart(val search: List<SearchItem>? = null)

internal data class SearchItem(
    val title: String? = null,
    val pageid: Long? = null,
    val snippet: String? = null
)

internal data class ErrorPart(val code: String? = null, val info: String? = null)
