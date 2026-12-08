import api.SearchResponseParser
import api.WikipediaClient
import app.WikiSearchApp
import browser.BrowserOpener
import ui.ConsoleInput
import ui.ResultPrinter

/**
 * мэйн)
 */
fun main() {
    val app = WikiSearchApp(
        input = ConsoleInput(),
        client = WikipediaClient(),
        parser = SearchResponseParser(),
        printer = ResultPrinter(),
        browser = BrowserOpener()
    )
    app.run()
}
