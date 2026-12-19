package de.amklee.monomovie.pages

import de.amklee.monomovie.Route
import de.amklee.monomovie.components.ActionDock
import de.amklee.monomovie.components.ActionDockSpacer
import de.amklee.monomovie.components.RouletteSelectionButton
import de.amklee.monomovie.components.SearchMovieList
import de.amklee.monomovie.components.invoke
import de.amklee.monomovie.dto.JellyfinItems
import de.amklee.monomovie.dto.MoreSearchResultsResponse
import de.amklee.monomovie.dto.MovieItemUI
import de.amklee.monomovie.service.CachedMovies
import de.amklee.monomovie.util.HtmlElement
import de.amklee.monomovie.util.href
import io.ktor.resources.serialization.ResourcesFormat
import kotlin.uuid.Uuid
import kotlinx.html.*

@HtmlElement
context(resourcesFormat: ResourcesFormat)
fun FlowContent.EmptySearchPage() {
    p(classes = "notification") { +"Please enter a title to search for." }
}

@HtmlElement
context(resourcesFormat: ResourcesFormat)
fun FlowContent.SearchPage(title: String, shareId: Uuid? = null) {
    h4(classes = "title is-4") {
        +"Search Results:"
    }
    if (shareId == null) {
        SearchMovieList(title)
    } else {
        postForm(action = href(Route.Roulette.Voting(shareId = shareId)), classes = "roulette-form") {
            ActionDock(selection = true) {
                RouletteSelectionButton(label = "Add to Roulette", minSelection = 1, classes = "button is-primary")
            }
            SearchMovieList(title, shareId)
            ActionDockSpacer()
        }
    }
}

@HtmlElement
context(jellyfinItems: JellyfinItems)
fun MoreSearchResults(searchResults: CachedMovies.SearchResults): MoreSearchResultsResponse {
    if (searchResults.movies.isEmpty()) return MoreSearchResultsResponse("", mapOf(), false)

    return MoreSearchResultsResponse(
        searchResults.pageInfo.endCursor,
        searchResults.movies.associate {
            (it.mediaEntry.id ?: "null") to MovieItemUI(it)
        },
        searchResults.pageInfo.hasNextPage,
    )
}
