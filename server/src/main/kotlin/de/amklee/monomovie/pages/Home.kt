package de.amklee.monomovie.pages

import de.amklee.monomovie.Route
import de.amklee.monomovie.components.ActionDock
import de.amklee.monomovie.components.ActionDockSpacer
import de.amklee.monomovie.components.RouletteSelectionButton
import de.amklee.monomovie.components.SelectableMovieList
import de.amklee.monomovie.dto.JellyfinItems
import de.amklee.monomovie.dto.Movie
import de.amklee.monomovie.util.HtmlElement
import de.amklee.monomovie.util.href
import io.ktor.resources.serialization.ResourcesFormat
import kotlinx.html.*

@HtmlElement
context(jellyfinItems: JellyfinItems, resourcesFormat: ResourcesFormat)
fun FlowContent.HomePage(movies: List<Movie>) {
    h1(classes = "title is-3") { +"Bookmarked Movies" }
    if (movies.isEmpty()) {
        p(classes = "notification") { +"No bookmarked movies found" }
        return
    }
    postForm(action = href(Route.Roulette.Voting()), classes = "roulette-form") {
        ActionDock(selection = true) {
            RouletteSelectionButton(classes = "button is-primary")
            submitInput(classes = "button") {
                value = "Shared Roulette"
                formAction = href(Route.Roulette.Shared())
            }
        }
        SelectableMovieList(movies)
        ActionDockSpacer()
    }
}
