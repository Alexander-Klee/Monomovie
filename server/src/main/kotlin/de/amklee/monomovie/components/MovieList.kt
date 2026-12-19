package de.amklee.monomovie.components

import de.amklee.monomovie.Environment
import de.amklee.monomovie.db.Watched
import de.amklee.monomovie.dto.*
import de.amklee.monomovie.pages.RouletteCachedMovie
import de.amklee.monomovie.util.HtmlElement
import java.time.format.DateTimeFormatter
import kotlin.uuid.Uuid
import kotlinx.datetime.*
import kotlinx.html.*

context(jellyfinItems: JellyfinItems)
operator fun MovieItemUI.Companion.invoke(movie: Movie) = MovieItemUI(
    movie = movie,
    jellyfinLink = jellyfinItems[movie],
    jellyfinLogoLink = jellyfinItems.logoLink,
)

@HtmlElement
inline fun FlowContent.MovieList(vararg calls: JsCall, classes: String = "movie-list", body: UL.() -> Unit) {
    script {
        type = "module"
        unsafe {
            for (call in calls) +call.toJsString()
        }
    }
    ul(classes = classes) {
        id = "movie-list"
        body()
    }
}

@HtmlElement
fun FlowContent.SearchMovieList(title: String, shareId: Uuid? = null) = MovieList(
    JsCall.SetupSse(SseEvent.Mode.SEARCH),
    JsCall.SetupSearchInfiniteScroll(title, shareId),
) {
    id = "infinite-list"
    MovieListSentinel()
}

private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
private val watchedDateFormatter = DateTimeFormatter.ofPattern("d. MMM")

private data class Moat(val year: Int, val month: Month) : Comparable<Moat> {
    override fun compareTo(other: Moat): Int = compareValuesBy(this, other, { it.year }, { it.month })

    fun toJava() = java.time.YearMonth.of(year, month.toJavaMonth())
}

private val LocalDateTime.moat get() = Moat(year, month)

@HtmlElement
context(jellyfinItems: JellyfinItems)
fun FlowContent.WatchedMovieList(movies: List<Watched.Item>) = MovieList(
    JsCall.SetupSse(SseEvent.Mode.WATCHED),
    classes = "movie-list watched-list",
) {
    val items = movies
        .groupBy { it.watchedAt.toLocalDateTime(Environment.timezone).moat }
        .entries
        .sortedByDescending { it.key }

    for ((month, monthMovies) in items) {
        li(classes = "watched-month") {
            h2(classes = "watched-month-title") {
                +month.toJava().format(monthFormatter)
            }
            ul(classes = "watched-movies") {
                for (movie in monthMovies) {
                    val watchedAt = movie.watchedAt.toLocalDateTime(Environment.timezone)
                    WatchedMovieListItem(
                        movie = MovieItemUI(movie.item),
                        dateLabel = watchedAt.toJavaLocalDateTime().format(watchedDateFormatter),
                    )
                }
            }
        }
    }
}

@HtmlElement
context(jellyfinItems: JellyfinItems)
fun FlowContent.SelectableMovieList(movies: List<Movie>) = MovieList(
    JsCall.SetupSse(SseEvent.Mode.OVERVIEW),
    JsCall.UpdateMovieSelectionCount,
    classes = "movie-list movie-grid grid is-auto-fill",
) {
    for (movie in movies) {
        SelectableMovieGridItem(MovieItemUI(movie))
    }
}

@HtmlElement
context(jellyfinItems: JellyfinItems)
fun FlowContent.RouletteMovieList(movies: Collection<RouletteCachedMovie>, shareId: Uuid?) = MovieList(
    if (shareId == null) {
        JsCall.SetupSse(SseEvent.Mode.ROULETTE)
    } else {
        JsCall.SetupRouletteVoting(shareId)
    },
    classes = "movie-list roulette-vote-list",
) {
    for (movie in movies) {
        RouletteMovieListItem(MovieItemUI(movie.movie), movie.votes)
    }
}
