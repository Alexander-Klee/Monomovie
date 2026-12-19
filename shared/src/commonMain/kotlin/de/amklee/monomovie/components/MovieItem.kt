package de.amklee.monomovie.components

import de.amklee.monomovie.dto.JsCall
import de.amklee.monomovie.dto.MovieItemUI
import de.amklee.monomovie.util.HtmlElement
import kotlinx.html.*
import kotlinx.html.impl.dataset

@OptIn(ExperimentalKotlinxHtmlApi::class)
@HtmlElement
fun FlowContent.MovieItem(movie: MovieItemUI, showOffers: Boolean = true, extraElements: FlowContent.() -> Unit = {}) {
    div(classes = "movie-item bookmark-container card") {
        id = "movie-item-${movie.id}"
        BookmarkSquareIconSvg("bookmark-icon") {
            id = "bookmark-${movie.id}"
            dataset["checked"] = movie.isBookmarked.toString()
        }

        MoviePoster(
            movie = movie,
            containerClasses = "movie-poster",
            imageClasses = "movie-poster-img",
            placeholderClasses = "movie-poster-placeholder",
        )
        div(classes = "movie-action-container hidden-movie-action-bar-element") {
            div(classes = "movie-action-bar hidden-movie-action-bar-element") {
                CustomToggleButton(
                    classes = "hidden-movie-action-bar-element eye-button",
                    initialState = movie.isWatched,
                    checkedBody = { EyeIconSvg() },
                    checkAction = JsCall.SetWatched(movie.id!!, false),
                    uncheckedBody = { EyePlusIconSvg() },
                    uncheckAction = JsCall.SetWatched(movie.id, true),
                ) {
                    id = "watched-${movie.id}"
                }
                CustomToggleButton(
                    classes = "hidden-movie-action-bar-element eye-button",
                    initialState = movie.isBookmarked,
                    checkedBody = { BookmarkIconSvg(classes = "") },
                    checkAction = JsCall.SetBookmarked(movie.id, false),
                    uncheckedBody = { BookmarkPlusIconSvg(classes = "") },
                    uncheckAction = JsCall.SetBookmarked(movie.id, true),
                ) {
                    id = "bookmark-${movie.id}"
                }
            }
        }

        div(classes = "movie-details") {
            div(classes = "movie-title-bar") {
                p(classes = "movie-title") { +movie.title }
                div(classes = "movie-rating-container") {
                    Ratings(movie)
                }
            }

            YearDurationInfo(movie)

            p(classes = "movie-short-description") {
                onClick = "dataset.expanded = true"
                +(movie.shortDescription ?: "No description available.")
            }
        }

        if (showOffers) {
            div(classes = "movie-offers") {
                OfferList(movie.offers) {
                    div(classes = "more-offers-box") {
                        MoreOffersButton(movie)
                    }
                }
            }
        }
        extraElements()
    }
}

@HtmlElement
fun UL.MovieListItem(movie: MovieItemUI) {
    li(classes = "movie-list-item") {
        MovieItem(movie)
    }
}

@HtmlElement
fun UL.WatchedMovieListItem(movie: MovieItemUI, dateLabel: String? = null) {
    li(classes = "watched-movie") {
        MoviePoster(
            movie = movie,
            containerClasses = "watched-movie-poster",
            imageClasses = "watched-movie-poster-img",
            placeholderClasses = "watched-movie-poster-placeholder",
        )

        div(classes = "watched-movie-details") {
            span(classes = "watched-movie-title") { +movie.title }
            movie.originalReleaseYear?.let { span(classes = "watched-movie-year") { +it.toString() } }
        }

        if (dateLabel != null) {
            time(classes = "watched-movie-date") { +dateLabel }
        }

        val movieId = movie.id ?: return@li
        CustomToggleButton(
            classes = "watched-movie-unwatch",
            initialState = true,
            checkedBody = { EyeIconSvg() },
            checkAction = JsCall.SetWatched(movieId, false),
            uncheckedBody = { EyePlusIconSvg() },
            uncheckAction = JsCall.SetWatched(movieId, true),
        ) {
            id = "watched-$movieId"
            title = "Toggle watched"
            attributes["aria-label"] = "Toggle watched status for ${movie.title}"
        }
    }
}

@HtmlElement
fun UL.MovieListSentinel() {
    li(classes = "movie-list-item") {
        id = "infinite-sentinel"
        div(classes = "movie-item bookmark-container") {
            MoviePoster(
                movie = MovieItemUI(
                    id = null,
                    isBookmarked = false,
                    isWatched = false,
                    title = "Loading",
                    shortDescription = null,
                    posterUrl = null,
                    scoring = null,
                    imdbLink = null,
                    tmdbLink = null,
                ),
                containerClasses = "movie-poster",
                imageClasses = "movie-poster-img",
                placeholderClasses = "movie-poster-placeholder",
            )

            div(classes = "movie-details") {
                div(classes = "movie-title-bar") {
                    p(classes = "movie-title") { +"Loading" }
                }

                p(classes = "movie-short-description") {
                    onClick = "dataset.expanded = true"
                    +"Loading..."
                }
            }
        }
    }
}

@OptIn(ExperimentalKotlinxHtmlApi::class)
@HtmlElement
fun UL.SelectableMovieListItem(movie: MovieItemUI) {
    li(classes = "movie-list-item") {
        val name = movie.id ?: ""
        label {
            htmlFor = name
            checkBoxInput(classes = "movie-checkbox", name = "selected[]") {
                value = name
                id = name
                dataset["poster"] = movie.posterUrl ?: ""
                dataset["title"] = movie.title
                onClick = JsCall.UpdateMovieSelectionCount.toJsString()
            }
            MovieItem(movie)
        }
    }
}
