package de.amklee.monomovie.components

import de.amklee.monomovie.R
import de.amklee.monomovie.Route
import de.amklee.monomovie.dto.JsCall
import de.amklee.monomovie.util.HtmlElement
import de.amklee.monomovie.util.href
import io.ktor.resources.serialization.ResourcesFormat
import kotlin.uuid.Uuid
import kotlinx.html.*

@HtmlElement
context(resourcesFormat: ResourcesFormat)
inline fun HTML.HtmlTemplate(title: String, route: Route, body: FlowContent.() -> Unit) {
    val title: String = if (title.endsWith("Monomovie")) title else "$title - Monomovie"
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "color-scheme", content = "dark light")
        title(title)

        meta(content = title) { property = "og:title" }
        meta(content = "website") { property = "og:type" }
        meta(content = "https://mmv.amklee.de/") { property = "og:url" }
        meta(content = "Monomovie") { property = "og:site_name" }
        meta(content = "Discover, bookmark and select movies for playback.") {
            property = "og:description"
        }
        meta(content = "https://mmv.amklee.de/og-image.png") { property = "og:image" }

        link(rel = "manifest", href = "/static/site.webmanifest")
        link(rel = "apple-touch-icon", href = "/static/apple-touch-icon.png")
        link(rel = "icon", type = "image/png", href = "/static/favicon-96x96.png") {
            sizes = "96x96"
        }

        link(rel = "stylesheet", href = "/client/bulma.min.css")
        style {
            unsafe { +R.styleCss }
        }

        LoadMmvClient()
    }
    body {
        JsCall(JsCall.InjectTopButton)
        NavBar(route = route)

        main(classes = "section") {
            id = "main"
            IncludeSvgTemplates()
            div(classes = "container") {
                body()
            }
        }
    }
}

@HtmlElement
context(resourcesFormat: ResourcesFormat)
fun FlowContent.NavBar(route: Route) = NavBar(selected = route, brand = { classes ->
    a(classes = classes, href = href(Route.Home())) {
        unsafe { +R.static.MonomovieLogoSvg }
    }
}) {
    Start {
        Link(Route.Home(), "Home")
        Link(Route.Watched, "Watched")

        Dropdown("More") {
            Link("https://jellyfin.amklee.de", "Jellyfin")
            Link("https://recipes.amklee.de", "Recipes")
        }
    }

    End {
        CustomItem("navbar-search-item") {
            SearchBar(if (route is Route.Search) route.title else "", route.shareId)
        }
    }
}

@HtmlElement
context(resourcesFormat: ResourcesFormat)
fun FlowContent.SearchBar(title: String, shareId: Uuid? = null) {
    getForm(action = href(Route.Search(shareId = shareId)), classes = "control has-icons-left navbar-search") {
        if (shareId != null) {
            input(type = InputType.hidden, name = "shareId") {
                value = shareId.toString()
            }
        }
        textInput(name = "title", classes = "input") {
            autoFocus = true
            placeholder = "Search for a movie…"
            value = title
            attributes["aria-label"] = "Search for a movie"
        }
        button(classes = "icon is-small is-left", type = ButtonType.submit) {
            attributes["aria-label"] = "Search"
            SearchIconSvg()
        }
    }
}

@HtmlElement
fun HEAD.LoadMmvClient() {
    script {
        type = "module"
        unsafe {
            +"""
            import { entrypoint } from "/client/monomovie-web.mjs";
            window.monomovie = entrypoint;
            """.trimIndent()
        }
    }
}

@HtmlElement
fun FlowContent.JsCall(call: JsCall) {
    script {
        type = "module"
        unsafe {
            +call.toJsString()
        }
    }
}

@HtmlElement
fun FlowContent.IncludeSvgTemplates() {
    consumer.onTagContentUnsafe {
        for (resource in R.graphics.svgTemplates.index.values) {
            val resource by resource
            +resource
        }
    }
}
