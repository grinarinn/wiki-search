package api

/**
 * Ошибка при поиске: нет интернета, сервер ответил ошибкой
 * или прислал что-то непонятное
 *
 * Своё исключение - меню ловит только его
 * и показывает пользователю понятный текст из [message]
 */
class WikiSearchException(message: String, cause: Throwable? = null) : Exception(message, cause)
