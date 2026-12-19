package de.amklee.monomovie.components

import de.amklee.monomovie.util.HtmlElement
import kotlinx.html.*

@HtmlElement
fun FlowContent.ActionDock(selection: Boolean = false, actions: DIV.() -> Unit) {
    div(classes = "action-dock") {
        attributes["role"] = "toolbar"
        attributes["aria-label"] = "Actions"

        if (selection) {
            div(classes = "action-dock-selection") {
                div(classes = "action-dock-thumbs") {
                    id = "selection-preview"
                    attributes["aria-hidden"] = "true"
                }
                p(classes = "action-dock-count") {
                    attributes["aria-live"] = "polite"
                    span(classes = "action-dock-count-number") {
                        id = "selection-count"
                        +"0"
                    }
                    +" selected"
                }
            }
        }

        div(classes = "action-dock-actions") {
            actions()
        }
    }
}

@HtmlElement
fun FlowContent.ActionDockSpacer() {
    div(classes = "action-dock-spacer")
}
