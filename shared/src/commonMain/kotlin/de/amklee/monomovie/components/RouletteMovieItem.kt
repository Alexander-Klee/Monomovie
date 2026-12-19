package de.amklee.monomovie.components

import de.amklee.monomovie.dto.JsCall
import de.amklee.monomovie.dto.MovieItemUI
import de.amklee.monomovie.util.HtmlElement
import kotlinx.html.*
import kotlinx.html.impl.dataset
import kotlinx.html.title

@OptIn(ExperimentalKotlinxHtmlApi::class)
@HtmlElement
fun UL.RouletteMovieListItem(movie: MovieItemUI, count: Int = 1) {
    val movieId = movie.id ?: return
    li(classes = "roulette-vote-item") {
        id = "roulette-$movieId"

        MoviePoster(
            movie = movie,
            containerClasses = "roulette-vote-poster",
            imageClasses = "roulette-vote-poster-img",
            placeholderClasses = "roulette-vote-poster-placeholder",
        )

        div(classes = "roulette-vote-body") {
            div(classes = "roulette-vote-heading") {
                p(classes = "roulette-vote-title") { +movie.title }
                div(classes = "roulette-vote-actions") {
                    CustomToggleButton(
                        classes = "movie-icon-button",
                        initialState = movie.isWatched,
                        checkedBody = { EyeIconSvg() },
                        checkAction = JsCall.SetWatched(movieId, false),
                        uncheckedBody = { EyePlusIconSvg() },
                        uncheckAction = JsCall.SetWatched(movieId, true),
                    ) {
                        id = "watched-$movieId"
                        title = "Toggle watched"
                        attributes["aria-label"] = "Toggle watched status for ${movie.title}"
                    }
                    CustomToggleButton(
                        classes = "movie-icon-button",
                        initialState = movie.isBookmarked,
                        checkedBody = { BookmarkIconSvg(classes = "") },
                        checkAction = JsCall.SetBookmarked(movieId, false),
                        uncheckedBody = { BookmarkPlusIconSvg(classes = "") },
                        uncheckAction = JsCall.SetBookmarked(movieId, true),
                    ) {
                        id = "bookmark-$movieId"
                        title = "Toggle bookmark"
                        attributes["aria-label"] = "Toggle bookmark for ${movie.title}"
                    }
                }
            }

            div(classes = "movie-meta") {
                YearDurationInfo(movie)
                div(classes = "movie-ratings") {
                    Ratings(movie)
                }
            }

            p(classes = "movie-short-description roulette-vote-description") {
                onClick = "dataset.expanded = true"
                +(movie.shortDescription ?: "No description available.")
            }

            OfferOverview(movie)
        }

        div(classes = "roulette-vote-weight") {
            div(classes = "roulette-weight-container") {
                button(
                    type = ButtonType.button,
                    classes = "roulette-weight-button roulette-weight-decrease",
                ) {
                    dataset["movie"] = movieId
                    title = "One vote fewer"
                    attributes["aria-label"] = "Remove a vote for ${movie.title}"
                    onClick = "const el = document.getElementById(dataset.movie); el.stepDown(); el.dispatchEvent(new Event('change'));"
                    +"−"
                }
                numberInput(name = movieId, classes = "roulette-weight-input") {
                    id = movieId
                    min = "0"
                    value = count.toString()
                    title = "Votes for ${movie.title}"
                    attributes["aria-label"] = "Votes for ${movie.title}"
                }
                button(
                    type = ButtonType.button,
                    classes = "roulette-weight-button roulette-weight-increase",
                ) {
                    dataset["movie"] = movieId
                    title = "One vote more"
                    attributes["aria-label"] = "Add a vote for ${movie.title}"
                    onClick = "const el = document.getElementById(dataset.movie); el.stepUp(); el.dispatchEvent(new Event('change'));"
                    +"+"
                }
            }
            span(classes = "roulette-vote-weight-label") { +"votes" }
        }
    }
}
