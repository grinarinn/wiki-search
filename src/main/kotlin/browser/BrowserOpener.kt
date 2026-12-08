package browser

import java.awt.Desktop
import java.io.IOException
import java.net.URI

/**
 * Открывает ссылку в браузере по умолчанию
 *
 * Сначала пробуем стандартный Java-класс Desktop, запасной
 * вариант — системная команда для Window macOS Linux.
 */
class BrowserOpener {

    /** @return true, если браузер удалось открыть */
    fun open(url: String): Boolean =
        openWithDesktop(url) || openWithSystemCommand(url)

    private fun openWithDesktop(url: String): Boolean {
        return try {
            if (!Desktop.isDesktopSupported()) return false
            val desktop = Desktop.getDesktop()
            if (!desktop.isSupported(Desktop.Action.BROWSE)) return false
            desktop.browse(URI(url))
            true
        } catch (e: Exception) {
            // любые проблемы с Desktop — не повод падать, пробуем другой способ
            false
        }
    }

    private fun openWithSystemCommand(url: String): Boolean {
        val os = System.getProperty("os.name").lowercase()
        val command = when {
            "win" in os -> listOf("rundll32", "url.dll,FileProtocolHandler", url)
            "mac" in os -> listOf("open", url)
            else -> listOf("xdg-open", url)
        }
        return try {
            ProcessBuilder(command).start()
            true
        } catch (e: IOException) {
            false
        }
    }
}
