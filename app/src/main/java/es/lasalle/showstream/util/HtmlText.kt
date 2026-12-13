package es.lasalle.showstream.util

/**
 * El campo `summary` de TV Maze trae etiquetas HTML ("<p><b>Under the Dome</b> is...</p>").
 * Se eliminan las etiquetas y se decodifican las entidades más comunes para
 * mostrar texto limpio (y que el lector de pantalla no lea "p", "b"...).
 */
object HtmlText {

    private val BLOCK_TAGS = Regex("(?i)</p>|<br\\s*/?>|</li>")
    private val TAGS = Regex("<[^>]*>")
    private val SPACES = Regex("[ \\t]+")
    private val BLANK_LINES = Regex("\\n\\s*\\n+")

    private val ENTITIES = mapOf(
        "&amp;" to "&", "&quot;" to "\"", "&#39;" to "'", "&apos;" to "'",
        "&lt;" to "<", "&gt;" to ">", "&nbsp;" to " ", "&hellip;" to "…",
        "&mdash;" to "—", "&ndash;" to "–", "&rsquo;" to "’", "&lsquo;" to "‘",
        "&ldquo;" to "“", "&rdquo;" to "”",
    )

    fun toPlainText(html: String?): String {
        if (html.isNullOrBlank()) return ""
        var text = html.replace(BLOCK_TAGS, "\n").replace(TAGS, "")
        ENTITIES.forEach { (entity, value) -> text = text.replace(entity, value) }
        return text
            .replace(SPACES, " ")
            .lines().joinToString("\n") { it.trim() }
            .replace(BLANK_LINES, "\n\n")
            .trim()
    }
}
