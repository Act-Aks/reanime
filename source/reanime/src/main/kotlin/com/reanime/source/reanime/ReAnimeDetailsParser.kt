package com.reanime.source.reanime

import com.fleeksoft.ksoup.Ksoup
import com.reanime.core.domain.result.Result

internal class ReAnimeDetailsParser {
    fun parse(html: String, request: ReAnimeRequest): Result<ReAnimeDetails, ReAnimeSourceError> {
        val document = Ksoup.parse(html)
        val title = document.selectFirst("main h1[data-anime-title]")
        val canonical = document.selectFirst("link[rel=canonical]")?.attr("href")
        return when {
            document.isAccessChallenge() -> Result.Failure(ReAnimeSourceError.ACCESS_BLOCKED)

            title == null || title.text().isBlank() || canonical == null -> Result.Failure(
                ReAnimeSourceError.LAYOUT_CHANGED
            )

            ReAnimeLinks.animeId(canonical, request.mirror) != request.animeId ->
                Result.Failure(ReAnimeSourceError.IDENTITY_MISMATCH)

            else -> {
                val facts = document.select("main p").mapNotNull { label ->
                    val name = label.text()
                    val value = label.parent()?.children()?.firstOrNull { it.tagName() == "span" }?.text()
                    if (name in FACT_LABELS && !value.isNullOrBlank()) ReAnimeFact(name, value) else null
                }.distinctBy { it.label }
                val genres = document.select("main a[href]")
                    .filter { it.attr("href").startsWith("/search?genre=") }
                    .map { it.text() }.filter(String::isNotBlank).distinct()
                val poster = document.selectFirst("meta[property=og:image]")?.attr("content")
                    ?.let(ReAnimeLinks::posterUrl)
                Result.Success(
                    ReAnimeDetails(
                        anime = ReAnimeCard(request.animeId, title.text(), poster),
                        alternativeTitle = document.selectFirst("main h2[data-anime-title]")?.text(),
                        synopsis = title.parent()?.parent()?.takeIf { it.closest("main") != null }
                            ?.selectFirst("p")?.text()?.takeIf(String::isNotBlank),
                        facts = facts,
                        genres = genres
                    )
                )
            }
        }
    }

    private companion object {
        val FACT_LABELS = setOf("Type", "Episodes", "Duration", "Status", "Start Date", "Season")
    }
}
