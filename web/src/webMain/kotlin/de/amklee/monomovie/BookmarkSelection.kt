package de.amklee.monomovie

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.HTMLSpanElement
import org.w3c.dom.NodeList
import org.w3c.dom.get

object BookmarkSelection {
    fun update() {
        val selected = document.querySelectorAll(".movie-checkbox:checked")

        document.querySelectorAll(".require-min-selection").forEach {
            if (it !is HTMLInputElement) return@forEach
            val minSelection = it.dataset["minSelection"]?.toIntOrNull()
            if (minSelection == null) {
                console.error("Invalid min-selection value")
                return@forEach
            }
            it.disabled = selected.length < minSelection
        }

        updateSelectionDock(selected)
    }

    private fun updateSelectionDock(selected: NodeList) {
        document.getElementById("selection-count")?.textContent = selected.length.toString()

        val preview = document.getElementById("selection-preview") ?: return
        preview.textContent = ""

        val visible = minOf(selected.length, 5)
        for (i in 0 until visible) {
            val element = selected[i] as? HTMLElement ?: continue
            val poster = element.dataset["poster"].orEmpty()

            val thumb = document.createElement("span") as HTMLSpanElement
            thumb.className = if (poster.isBlank()) {
                "action-dock-thumb action-dock-thumb-empty"
            } else {
                "action-dock-thumb"
            }

            if (poster.isNotBlank()) {
                val image = document.createElement("img") as HTMLImageElement
                image.src = poster
                image.alt = ""
                thumb.appendChild(image)
            }

            preview.appendChild(thumb)
        }

        if (selected.length > visible) {
            val more = document.createElement("span") as HTMLSpanElement
            more.className = "action-dock-more"
            more.textContent = "+${selected.length - visible}"
            preview.appendChild(more)
        }
    }
}
