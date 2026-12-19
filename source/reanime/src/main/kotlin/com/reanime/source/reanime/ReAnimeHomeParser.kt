package com.reanime.source.reanime

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result

internal class ReAnimeHomeParser {
    fun parse(html: String, mirror: CatalogueMirror): Result<ReAnimeHome, ReAnimeSourceError> {
        val document = Ksoup.parse(html)
        if (document.isAccessChallenge()) {
            return Result.Failure(ReAnimeSourceError.ACCESS_BLOCKED)
        }
        val sections = document.select("main section").mapNotNull { section ->
            val kind = sectionKind(section.selectFirst("h2")?.text()) ?: return@mapNotNull null
            val anime = section.select("a[href]").mapNotNull { card -> parseCard(card, mirror) }
                .distinctBy { it.id }
            if (anime.isEmpty()) null else ReAnimeSection(kind, anime)
        }.distinctBy { it.kind }
        return if (sections.isEmpty()) {
            Result.Failure(ReAnimeSourceError.LAYOUT_CHANGED)
        } else {
            Result.Success(ReAnimeHome(sections))
        }
    }

    private fun parseCard(card: Element, mirror: CatalogueMirror): ReAnimeCard? {
        val id = ReAnimeLinks.animeId(card.attr("href"), mirror)
        val title = card.selectFirst("h3")?.text()?.trim()
        if (id == null || title.isNullOrBlank()) return null
        val poster = card.selectFirst("img[src]")?.attr("src")?.let(ReAnimeLinks::posterUrl)
        return ReAnimeCard(id = id, title = title, posterUrl = poster)
    }

    private fun sectionKind(heading: String?): ReAnimeSectionKind? = when (heading) {
        "Latest Episodes" -> ReAnimeSectionKind.LATEST_EPISODES
        "New on Site" -> ReAnimeSectionKind.NEW_ON_SITE
        "Upcoming" -> ReAnimeSectionKind.UPCOMING
        else -> null
    }
}
