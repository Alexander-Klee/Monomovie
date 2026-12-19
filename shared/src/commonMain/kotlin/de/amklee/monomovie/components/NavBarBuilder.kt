package de.amklee.monomovie.components

import de.amklee.monomovie.Route
import de.amklee.monomovie.util.HtmlElement
import de.amklee.monomovie.util.href
import io.ktor.resources.serialization.*
import kotlinx.html.*

@HtmlElement
fun FlowContent.NavBar(selected: Route? = null, brand: DIV.(classes: String) -> Unit, content: NavRoot.() -> Unit) {
    nav(classes = "navbar") {
        role = "navigation"
        attributes["aria-label"] = "main navigation"

        div(classes = "navbar-brand") {
            brand("navbar-item")

            label(classes = "navbar-burger") {
                role = "button"
                htmlFor = "menu-toggle"
                span { attributes["aria-hidden"] = "true" }
                span { attributes["aria-hidden"] = "true" }
                span { attributes["aria-hidden"] = "true" }
                span { attributes["aria-hidden"] = "true" }
            }

            checkBoxInput {
                id = "menu-toggle"
                attributes["aria-label"] = "Open menu"
                style = "display:none"
            }
        }

        div(classes = "navbar-menu") {
            NavRoot(target = this, selected = selected).apply(content)
        }
    }

    label(classes = "menu-overlay") {
        htmlFor = "menu-toggle"
    }
}

@HtmlTagMarker
data class NavRoot(private val target: FlowContent, private val selected: Route?) {
    @HtmlElement
    fun Start(content: NavSection.Primary.Start.() -> Unit) {
        target.div(classes = "navbar-start") {
            NavSection.Primary.Start(target = this, selected = this@NavRoot.selected).apply(content)
        }
    }

    @HtmlElement
    fun End(content: NavSection.Primary.End.() -> Unit) {
        target.div(classes = "navbar-end") {
            NavSection.Primary.End(target = this, selected = this@NavRoot.selected).apply(content)
        }
    }
}

@HtmlTagMarker
sealed class NavSection {
    protected abstract val target: FlowContent
    protected abstract val selected: Route?

    sealed class Primary : NavSection() {
        data class Start(override val target: FlowContent, override val selected: Route?) : Primary()

        data class End(override val target: FlowContent, override val selected: Route?) : Primary()

        @HtmlElement
        fun Dropdown(text: String, content: Dropdown.() -> Unit) = CustomItem("has-dropdown is-hoverable") {
            a(classes = "navbar-link") { +text }
            div(classes = "navbar-dropdown") {
                Dropdown(target = this, selected = this@Primary.selected).apply(content)
            }
        }
    }

    data class Dropdown(override val target: FlowContent, override val selected: Route?) : NavSection()

    fun isSelected(route: Route): Boolean = selected == route

    @HtmlElement
    context(resourcesFormat: ResourcesFormat)
    inline fun <reified T : Route> Link(route: T, text: String) =
        Link(href = href(route), text = text, isSelected = isSelected(route), isExternal = false)

    @HtmlElement
    fun Link(href: String, text: String, isSelected: Boolean = false, isExternal: Boolean = true) = target.a(
        classes = buildString {
            append("navbar-item")
            if (isSelected) append(" is-active")
            if (isExternal) append(" external")
        },
        href = href,
    ) {
        if (isExternal) attributes["target"] = "_blank"
        +text
    }

    @HtmlElement
    fun CustomItem(classes: String = "", content: FlowContent.() -> Unit) = target.div(classes = "navbar-item $classes") {
        content()
    }
}
