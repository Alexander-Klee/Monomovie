package de.amklee.monomovie

import io.ktor.resources.*
import kotlin.uuid.Uuid

interface Route {
    val shareId: Uuid? get() = null

    @Resource("/")
    data class Home(val hidden: Boolean = false, val watched: Boolean = false) : Route

    @Resource("/sse-stream")
    data object SseStream : Route

    @Resource("/search")
    data class Search(val title: String = "", override val shareId: Uuid? = null) : Route {
        @Resource("results")
        data class Results(val parent: Search, val cursor: String = "") : Route
    }

    @Resource("/bookmarks")
    data object Bookmarks : Route {
        @Resource("{movieId}")
        data class One(val parent: Bookmarks = Bookmarks, val movieId: String = "") : Route
    }

    @Resource("/watched")
    data object Watched : Route {
        @Resource("{movieId}")
        data class One(val parent: Watched = Watched, val movieId: String = "") : Route
    }

    @Resource("/offers/{movieId}")
    data class Offers(val movieId: String = "") : Route

    @Resource("/roulette")
    data object Roulette : Route {
        @Resource("/roulette")
        data class Voting(val parent: Roulette = Roulette, override val shareId: Uuid? = null) : Route

        @Resource("shared")
        data class Shared(val parent: Roulette = Roulette) : Route {
            @Resource("{shareId}")
            data class Selection(
                val parent: Shared = Shared(),
                override val shareId: Uuid,
                val hidden: Boolean = false,
                val watched: Boolean = false,
            ) : Route

            @Resource("{shareId}/movies/{movieId}")
            data class Movie(val parent: Shared = Shared(), override val shareId: Uuid, val movieId: String) : Route

            @Resource("{shareId}/sse")
            data class Sse(val parent: Shared = Shared(), override val shareId: Uuid) : Route
        }

        @Resource("submit")
        data class Submit(val parent: Shared = Shared(), override val shareId: Uuid? = null) : Route
    }

    @Resource("/CachedMovies.json")
    data object CachedMovies : Route

    @Resource("/jellyfinItems")
    data object JellyfinItems : Route

    @Resource("/qr.svg")
    data class QrSvg(val data: String = "") : Route

    @Resource("/placeholder.svg")
    data object PlaceholderSvg : Route
}
