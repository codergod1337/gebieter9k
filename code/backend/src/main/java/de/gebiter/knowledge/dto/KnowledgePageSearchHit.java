package de.gebiter.knowledge.dto;

import java.util.Map;

/**
 * Ein Treffer der Suche in den Wissensseiten: die Seite ohne Inhalt, mit den Feldern, die der Leser lesen darf, und je
 * Feld, in dem das Suchwort steht, ein Ausschnitt um die Fundstelle. Im Ausschnitt steht jede Fundstelle zwischen den
 * beiden Markierzeichen aus {@code gebiter.solr.search.highlight-start/-end}; das Frontend färbt sie ein. Der Ausschnitt
 * aus dem Text der Seite steht unter {@code searchText}, obwohl das Feld selbst nie mitkommt.
 *
 * @param fieldValuesByFieldName die Seite, jedes Feld unter seinem Solr-Namen
 * @param highlightsByFieldName je Feldname der Ausschnitt; ein Feld ohne Fundstelle fehlt
 */
public record KnowledgePageSearchHit(Map<String, Object> fieldValuesByFieldName,
		Map<String, String> highlightsByFieldName) {
}
