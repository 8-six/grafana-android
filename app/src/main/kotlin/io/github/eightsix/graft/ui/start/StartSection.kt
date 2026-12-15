package io.github.eightsix.graft.ui.start

import androidx.annotation.StringRes
import io.github.eightsix.graft.R

enum class StartSection(
    @param:StringRes val title: Int,
) {
    Dashboards(R.string.start_section_dashboards),
    Explore(R.string.start_section_explore),
    Alerting(R.string.start_section_alerting),
    Servers(R.string.start_section_servers),
}
