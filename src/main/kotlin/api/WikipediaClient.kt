package api

import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpTimeoutException
import java.nio.charset.StandardCharsets
import java.time.Duration

/**
 * Отвечает только за обращение к API Википедии:
 * собирает адрес запроса, отправляет его и возвращает ответ сервера как строку
 * Разбором JSON занимается другой класс — [SearchResponseParser]
 */
class WikipediaClient(
    private val baseUrl: String = "https://ru.wikipedia.org/w/api.php",
    private val resultLimit: Int = 10
) {

    // HttpClient встроен в Java начиная с 11 версии, сторонние библиотеки не нужны
    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    /** Собирает адрес поискового запроса. Вынесено отдельно, чтобы было видно, как кодируется текст */
    fun buildSearchUrl(query: String): String {
        // URL Encoding: пробелы, кириллица и спецсимволы превращаются в %D0%9B... и т.п.
        val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8)
        return "$baseUrl?action=query&list=search&utf8=&format=json" +
                "&srlimit=$resultLimit&srsearch=$encoded"
    }

    /**
     * Выполняет поиск и возвращает JSON-ответ сервера
     * @throws WikiSearchException если нет сети или сервер ответил ошибкой
     */
    fun search(query: String): String {
        val request = HttpRequest.newBuilder(URI.create(buildSearchUrl(query)))
            .timeout(Duration.ofSeconds(15))
            // Википедия просит указывать, кто к ней обращается
            .header("User-Agent", USER_AGENT)
            .GET()
            .build()

        val response = try {
            http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
        } catch (e: HttpTimeoutException) {
            throw WikiSearchException("Сервер слишком долго не отвечает. Попробуйте позже.", e)
        } catch (e: IOException) {
            // сюда попадаем, если нет интернета или сайт недоступен
            throw WikiSearchException("Не удалось подключиться к Википедии. Проверьте интернет.", e)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw WikiSearchException("Запрос был прерван.", e)
        }

        if (response.statusCode() != 200) {
            throw WikiSearchException("Сервер вернул ошибку (код ${response.statusCode()}).")
        }
        return response.body()
    }

    private companion object {
        const val USER_AGENT = "WikiSearchConsole/1.0 (study project)"
    }
}
