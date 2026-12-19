package de.amklee.monomovie.pages

import de.amklee.monomovie.components.BookmarkIconSvg
import de.amklee.monomovie.components.BookmarkPlusIconSvg
import de.amklee.monomovie.components.CustomToggleButton
import de.amklee.monomovie.components.EyeIconSvg
import de.amklee.monomovie.components.EyePlusIconSvg
import de.amklee.monomovie.components.MoviePoster
import de.amklee.monomovie.components.OfferItem
import de.amklee.monomovie.components.OfferList
import de.amklee.monomovie.components.Ratings
import de.amklee.monomovie.components.YearDurationInfo
import de.amklee.monomovie.components.invoke
import de.amklee.monomovie.dto.*
import de.amklee.monomovie.dto.JsCall.SetupSse
import de.amklee.monomovie.util.HtmlElement
import java.util.*
import kotlinx.html.*

private fun FlowContent.offerTable(offers: List<Offer>) {
    div(classes = "table-container") {
        table(classes = "table is-fullwidth is-striped is-hoverable") {
            tbody {
                for (type in MonetizationTypes.entries) {
                    val typeOffers = offers.filter {
                        it.monetizationType.equals(type.name, ignoreCase = true)
                    }
                    if (typeOffers.isNotEmpty()) {
                        tr {
                            th(classes = "offerType-td") { +type.type }
                            td(classes = "offer-td") {
                                OfferList(
                                    typeOffers
                                        .sortedBy { it.`package`?.clearName }
                                        .map(::OfferItemUI),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getCountryName(countryCode: String): String = try {
    val locale =
        Locale
            .Builder()
            .setRegion(countryCode)
            .build()
    locale.getDisplayCountry(Locale.ENGLISH)
} catch (e: Exception) {
    countryCode
}

@HtmlElement
private fun FlowContent.OfferHeader(movie: MovieItemUI) {
    val movieId = movie.id ?: return
    article(classes = "offer-movie-header card") {
        id = "movie-item-$movieId"

        MoviePoster(
            movie = movie,
            containerClasses = "offer-movie-poster",
            imageClasses = "offer-movie-poster-img",
            placeholderClasses = "offer-movie-poster-placeholder",
        )

        div(classes = "offer-movie-body") {
            div(classes = "offer-movie-heading") {
                h1(classes = "title is-4 offer-movie-title") { +movie.title }

                div(classes = "offer-movie-actions") {
                    CustomToggleButton(
                        classes = "movie-icon-button offer-movie-action offer-movie-watched",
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
                        classes = "movie-icon-button offer-movie-action offer-movie-bookmark",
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

            p(classes = "movie-short-description offer-movie-description") {
                onClick = "dataset.expanded = true"
                +(movie.shortDescription ?: "No description available.")
            }
        }
    }
}

@HtmlElement
context(jellyfinItems: JellyfinItems)
private fun FlowContent.JellyfinTable(movie: Movie) {
    val jellyfinLink = jellyfinItems[movie] ?: return
    h2(classes = "title is-4") { +"Jellyfin" }
    div(classes = "table-container") {
        table(classes = "table is-fullwidth is-striped is-hoverable") {
            tbody {
                tr {
                    th(classes = "offerType-td") { +"Jellyfin" }
                    td(classes = "offer-td") {
                        ul(classes = "offer-list") {
                            OfferItem(OfferItemUI.fromJellyfinLink(jellyfinLink, jellyfinItems.logoLink)!!)
                        }
                    }
                }
            }
        }
    }
}

@HtmlElement
context(jellyfinItems: JellyfinItems)
fun FlowContent.OfferPage(movie: Movie, offers: Map<String, List<Offer>>, mainCountry: String = "DE") {
    div {
        script {
            type = "module"
            unsafe {
                +SetupSse(SseEvent.Mode.OFFERS).toJsString()
            }
        }
        OfferHeader(MovieItemUI(movie))

        JellyfinTable(movie)

        // sort countries by number of flatrate offers descending, prioritize main country
        val sortedOffers =
            offers
                .toList()
                .sortedByDescending { [_, offers] ->
                    offers
                        .filter {
                            it.monetizationType.equals("Flatrate", ignoreCase = true)
                        }.size
                }.sortedBy { [country, _] ->
                    if (country == mainCountry) 0 else 1
                }

        // countries with offers
        for ([country, offers] in sortedOffers.filter { it.second.isNotEmpty() }) {
            h2(classes = "title is-4") {
                +country
                +" - "
                +getCountryName(country)
            }
            offerTable(offers)
        }

        val countriesWithoutOffers = offers.filter { it.value.isEmpty() }.keys.sorted()
        if (countriesWithoutOffers.isNotEmpty()) {
            h2(classes = "title is-4") { +"No offers for:" }
            p { +countriesWithoutOffers.joinToString(", ") }
        }
    }
}
