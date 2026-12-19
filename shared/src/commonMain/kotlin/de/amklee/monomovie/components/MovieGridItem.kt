package de.amklee.monomovie.components

import de.amklee.monomovie.dto.JsCall
import de.amklee.monomovie.dto.MovieItemUI
import de.amklee.monomovie.util.HtmlElement
import kotlinx.html.*
import kotlinx.html.impl.dataset
import kotlinx.html.title

@OptIn(ExperimentalKotlinxHtmlApi::class)
@HtmlElement
fun UL.SelectableMovieGridItem(movie: MovieItemUI) {
    val movieId = movie.id ?: return
    li(classes = "movie-grid-item") {
        checkBoxInput(classes = "movie-checkbox", name = "selected[]") {
            value = movieId
            id = movieId
            attributes["aria-label"] = "Select ${movie.title}"
            dataset["poster"] = movie.posterUrl ?: ""
            dataset["title"] = movie.title
            onClick = JsCall.UpdateMovieSelectionCount.toJsString()
        }

        article(classes = "movie-card card") {
            id = "movie-item-$movieId"

            div(classes = "movie-card-art") {
                MoviePoster(
                    movie = movie,
                    containerClasses = "movie-card-poster",
                    imageClasses = "movie-card-poster-img",
                    placeholderClasses = "movie-card-poster-placeholder",
                )

                span(classes = "movie-card-check") {
                    attributes["aria-hidden"] = "true"
                }

                div(classes = "movie-card-actions") {
                    CustomToggleButton(
                        classes = "movie-icon-button movie-card-action movie-card-watched",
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
                        classes = "movie-icon-button movie-card-action movie-card-bookmark",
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

            div(classes = "movie-card-content") {
                p(classes = "movie-card-title") { +movie.title }
                YearDurationInfo(movie)
                div(classes = "movie-ratings") {
                    Ratings(movie)
                }
            }

            div(classes = "movie-card-offers") {
                OfferOverview(movie)
            }

            label(classes = "movie-card-select") {
                htmlFor = movieId
            }
        }
    }
}
