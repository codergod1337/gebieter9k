package de.gebiter.knowledge.dto;

/**
 * Request Body der Suche in den Wissensseiten ({@code POST /api/share/knowledge-page/search}): Freitext, getroffen werden
 * Titel, Schlagwörter, Zusammenfassung und der Text der Seite. Beispiel: {@code {"language": "de", "searchText":
 * "Brewster"}}.
 *
 * @param language die Sprache, z. B. {@code de}, eine der aktiven Sprachen
 * @param searchText was der User eingetippt hat; alle Wörter müssen treffen
 */
public record KnowledgePageSearchRequest(String language, String searchText) {
}
