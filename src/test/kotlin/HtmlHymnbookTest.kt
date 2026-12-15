import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import sk.ivankohut.HtmlHymnbook
import sk.ivankohut.HymnbookSong
import java.util.Map.entry

class HtmlHymnbookTest {

    @Test
    fun `contains given songs and index page sorted by song title`() {
        val song1 = SimpleHymnbookSong("Second Song", 1, "file1.html", "content1")
        val song2 = SimpleHymnbookSong("First Song", 2, "file2.html", "content2")
        val song3 = SimpleHymnbookSong("Čas", 3, "file3.html", "content3")
        val sut = HtmlHymnbook("name", listOf(song1, song2, song3), "all-html")
        // exercise & verify
        assertThat(sut).containsExactlyInAnyOrder(
            entry(song1.filename, song1.content),
            entry(song2.filename, song2.content),
            entry(song3.filename, song3.content),
            entry("all.html", "all-html"),
            entry(
                "index.html", """
                <!DOCTYPE html>
                <html lang="sk">
                <head>
                  <meta charset="utf-8">
                  <title>Spevník „name“</title>
                  <link rel="stylesheet" href="song.css">
                </head>
                <body>

                <h1>Spevník „name“</h1>
                <p><a href="all.html">Všetky piesne</a></p>
                <ul>
                  <li><a href="file3.html">Čas (3)</a></li>
                  <li><a href="file2.html">First Song (2)</a></li>
                  <li><a href="file1.html">Second Song (1)</a></li>
                </ul>

                </body>
                </html>
            """.trimIndent()
            )
        )
    }

    @Test
    fun `breaks equal song titles by hymn number`() {
        val later = SimpleHymnbookSong("Same Song", 2, "file2.html", "content2")
        val earlier = SimpleHymnbookSong("same song", 1, "file1.html", "content1")
        val sut = HtmlHymnbook("name", listOf(later, earlier), "all-html")
        // exercise & verify
        val index = sut.first { it.key == "index.html" }.value
        assertThat(index.indexOf("same song (1)")).isLessThan(index.indexOf("Same Song (2)"))
    }
}

class SimpleHymnbookSong(
    override val name: String,
    override val number: Int,
    override val filename: String,
    override val content: String
) : HymnbookSong
