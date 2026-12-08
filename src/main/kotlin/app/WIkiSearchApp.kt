package app

import api.SearchResponseParser
import api.WikiSearchException
import api.WikipediaClient
import browser.BrowserOpener
import model.Article
import ui.ConsoleInput
import ui.ResultPrinter

/**
 * Связывает все части программы между собой и задаёт порядок работы:
 * ввод запроса -> запрос к серверу -> разбор ответа -> вывод -> выбор -> браузер
 *
 * Сам класс только вызывает нужные объекты в нужном порядке
 */
class WikiSearchApp(
    private val input: ConsoleInput,
    private val client: WikipediaClient,
    private val parser: SearchResponseParser,
    private val printer: ResultPrinter,
    private val browser: BrowserOpener
) {

    fun run() {
        println("=== Поиск по Википедии ===")
        while (true) {
            // этап 1: считываем запрос
            val query = input.readQuery() ?: break

            // этапы 2 и 3: запрос к серверу и разбор ответа
            val articles = findArticles(query) ?: continue
            if (articles.isEmpty()) {
                printer.printNoResults(query)
                continue
            }

            // этап 4: выводим результаты
            printer.printResults(query, articles)

            // этап 5: открываем выбранную статью
            val keepGoing = chooseAndOpen(articles)
            if (!keepGoing) break
        }
        println("Работа завершена. До свидания!")
    }

    /** Возвращает найденные статьи или null, если произошла ошибка (она уже выведена) */
    private fun findArticles(query: String): List<Article>? {
        println("Ищу...")
        return try {
            val json = client.search(query)
            parser.parse(json)
        } catch (e: WikiSearchException) {
            printer.printError(e.message ?: "неизвестная ошибка")
            null
        }
    }

    /**
     * Даёт выбрать статьи из списка, пока пользователь не попросит новый поиск
     * @return false, если ввод закрыт и программу пора завершать
     */
    private fun chooseAndOpen(articles: List<Article>): Boolean {
        while (true) {
            val choice = input.readChoice(articles.size) ?: return false
            if (choice == 0) return true

            val article = articles[choice - 1]
            printer.printOpening(article)
            if (!browser.open(article.url)) {
                printer.printCannotOpen(article)
            }
            if (!input.readYesNo("Открыть ещё одну статью из этого списка?")) return true
        }
    }
}
