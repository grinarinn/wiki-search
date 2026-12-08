package ui

/**
 * Чтение данных с клавиатуры
 * Сам ничего не ищет и не выводит результаты — только спрашивает и проверяет ввод
 */
class ConsoleInput {

    /**
     * Спрашивает поисковый запрос
     * @return текст запроса или null, если пользователь хочет выйти
     */
    fun readQuery(): String? {
        while (true) {
            print("Введите запрос (или \"выход\"): ")
            val line = readlnOrNull() ?: return null   // ввод закрыт — выходим
            val query = line.trim()
            when {
                query.isEmpty() -> println("  Запрос не может быть пустым.")
                query.lowercase() in EXIT_WORDS -> return null
                query.length > MAX_QUERY_LENGTH ->
                    println("  Слишком длинный запрос, максимум $MAX_QUERY_LENGTH символов.")
                else -> return query
            }
        }
    }

    /**
     * Спрашивает номер статьи
     * @return номер от 1 до [max], 0  если нужен новый поиск, null  если ввод закрыт
     */
    fun readChoice(max: Int): Int? {
        while (true) {
            print("Номер статьи (1-$max, 0 - новый поиск): ")
            val line = readlnOrNull() ?: return null
            // toIntOrNull вернёт null для букв, дробей и пустой строки
            val number = line.trim().toIntOrNull()
            if (number != null && number in 0..max) return number
            println("  Введите целое число от 0 до $max.")
        }
    }

    /** Вопрос да/нет. При закрытом вводе считаем, что ответ "нет" */
    fun readYesNo(prompt: String): Boolean {
        while (true) {
            print("$prompt (д/н): ")
            val answer = readlnOrNull()?.trim()?.lowercase() ?: return false
            when (answer) {
                "д", "да", "y", "yes" -> return true
                "н", "нет", "n", "no" -> return false
                else -> println("  Ответьте \"д\" или \"н\".")
            }
        }
    }

    private companion object {
        val EXIT_WORDS = setOf("выход", "exit", "quit")
        const val MAX_QUERY_LENGTH = 300
    }
}
