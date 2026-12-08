package ui

import model.Article

/**
 * Вывод результатов поиска на экран
 * Все println про результаты собраны здесь, чтобы оформление менялось в одном месте
 */
class ResultPrinter {

    fun printResults(query: String, articles: List<Article>) {
        println()
        println("Результаты по запросу \"$query\":")
        articles.forEachIndexed { index, article ->
            println("${index + 1}. ${article.title}")
            if (article.snippet.isNotEmpty()) {
                println("   ${shorten(article.snippet)}")
            }
        }
        println()
    }

    fun printNoResults(query: String) {
        println("По запросу \"$query\" ничего не найдено. Попробуйте другие слова.")
    }

    fun printError(message: String) {
        println("Ошибка: $message")
    }

    fun printOpening(article: Article) {
        println("Открываю статью \"${article.title}\"...")
    }

    fun printCannotOpen(article: Article) {
        println("Не получилось открыть браузер. Откройте ссылку вручную:")
        println(article.url)
    }

    /** Обрезает длинный фрагмент, чтобы список читался на одном экране */
    private fun shorten(text: String): String =
        if (text.length <= MAX_SNIPPET) text else text.take(MAX_SNIPPET).trimEnd() + "..."

    private companion object {
        const val MAX_SNIPPET = 100
    }
}
