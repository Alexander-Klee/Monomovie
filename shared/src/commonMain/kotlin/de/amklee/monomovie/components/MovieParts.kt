package de.amklee.monomovie.components

import de.amklee.monomovie.dto.*
import de.amklee.monomovie.util.*
import kotlin.time.Duration
import kotlinx.html.*
import kotlinx.html.a
import kotlinx.html.img
import kotlinx.html.impl.dataset
import kotlinx.html.li
import kotlinx.html.title

@HtmlTagMarker
fun UL.OfferItem(offer: OfferItemUI) {
    val offerName = offer.name ?: "Unknown Title"
    li(classes = "offer-item") {
        a(href = offer.webUrl ?: "", classes = "offer-link") {
            title = offerName

            img(
                src = offer.iconUrl ?: "",
                alt = offerName,
                classes = "offer-icon",
            )
        }
    }
}

@HtmlTagMarker
fun FlowContent.OfferList(offers: List<OfferItemUI>, extraElements: FlowContent.() -> Unit = {}) {
    ul(classes = "offer-list") {
        for (offer in offers) OfferItem(offer)

        extraElements()
    }
}

@HtmlTagMarker
internal fun FlowContent.MoreOffersButton(movie: MovieItemUI) {
    val movieId = movie.id ?: return
    val offersLink = "/offers/$movieId"

    SimpleLink(offersLink, classes = "more-offers-link") {
        +"More Offers"
    }
}

@HtmlTagMarker
fun FlowContent.OfferOverview(movie: MovieItemUI, maxOffers: Int = 5) {
    val movieId = movie.id ?: return
    div(classes = "offer-overview") {
        ul(classes = "offer-list") {
            for (offer in movie.offers.take(maxOffers)) OfferItem(offer)
            if (movie.offers.size > maxOffers) {
                li(classes = "offer-item offer-overflow") {
                    +"+${movie.offers.size - maxOffers}"
                }
            }
        }
        a(href = "/offers/$movieId", classes = "offer-overview-link") {
            +"Offers"
        }
    }
}

@HtmlTagMarker
private fun FlowContent.SimpleLink(target: String?, classes: String = "no-link-style", content: FlowContent.() -> Unit) {
    if (target.isNullOrBlank()) return
    a(href = target, classes = classes) { content() }
}

@HtmlTagMarker
private fun FlowContent.SimpleLinkNewTab(target: String?, classes: String = "no-link-style", content: FlowContent.() -> Unit) {
    if (target.isNullOrBlank()) return
    a(href = target, target = "_blank", classes = classes) {
        rel = "noopener noreferrer"
        content()
    }
}

@OptIn(ExperimentalKotlinxHtmlApi::class)
@HtmlTagMarker
fun FlowContent.MoviePoster(movie: MovieItemUI, containerClasses: String, imageClasses: String, placeholderClasses: String) {
    span(classes = "$containerClasses movie-thumb") {
        if (movie.posterUrl.isNullOrBlank()) dataset["error"] = true.toString()
        div(classes = "$placeholderClasses movie-thumb-placeholder") {
            ImagePlaceholderSvg()
        }
        if (movie.posterUrl.isNullOrBlank()) return@span
        img(classes = "$imageClasses movie-thumb-img img-fallback-placeholder", src = movie.posterUrl, alt = "") {
        }
    }
}

@HtmlTagMarker
fun FlowContent.Ratings(movie: MovieItemUI) {
    fun formatScore(score: Float): String = score.toString(precision = 1)

    movie.scoring?.tomatoMeter?.let { score ->
        div(classes = "movie-rating") {
            RottenTomatoesSvg()
            p { +"$score%" }
        }
    }

    val imdbLink = movie.imdbLink
    movie.scoring?.imdbScore?.let { score ->
        SimpleLinkNewTab(imdbLink) {
            div(classes = "movie-rating") {
                ImdbSvg()
                p { +formatScore(score) }
            }
        }
    }

    val tmdbLink = movie.tmdbLink
    movie.scoring?.tmdbScore?.let { score ->
        SimpleLinkNewTab(tmdbLink) {
            div(classes = "movie-rating") {
                TmdbSvg()
                p { +formatScore(score) }
            }
        }
    }
}

fun formatTime(duration: Duration): String {
    val minutes = duration.inWholeMinutes
    val m = minutes % 60
    val h = minutes / 60

    return if (h > 0) {
        "${h}h ${m}m"
    } else {
        "${m}m"
    }
}

@HtmlTagMarker
fun FlowContent.YearDurationInfo(movie: MovieItemUI) {
    val releaseYear = movie.originalReleaseYear
    val runtime = movie.runtime

    if (releaseYear != null && runtime != null) {
        p(classes = "movie-info-line") {
            +releaseYear.toString()
            +" • "
            +formatTime(runtime)
        }
    } else if (releaseYear != null) {
        p(classes = "movie-info-line") {
            +releaseYear.toString()
        }
    } else if (runtime != null) {
        p(classes = "movie-info-line") {
            +runtime.toString()
        }
    }
}
