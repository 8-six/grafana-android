package io.github.eightsix.graft.ui.start

sealed interface StartEvent {
    data class SectionClicked(
        val section: StartSection,
    ) : StartEvent
}
