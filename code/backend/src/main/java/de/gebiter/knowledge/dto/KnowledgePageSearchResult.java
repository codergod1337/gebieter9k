package de.gebiter.knowledge.dto;

import java.util.List;

/**
 * Die Antwort der Suche in den Wissensseiten: wie viele Seiten insgesamt treffen und die besten davon, beste zuerst
 * (höchstens {@code gebiter.solr.search.max-rows}).
 *
 * @param foundCount wie viele Seiten insgesamt treffen
 * @param hits die Treffer, beste zuerst
 */
public record KnowledgePageSearchResult(long foundCount, List<KnowledgePageSearchHit> hits) {
}
