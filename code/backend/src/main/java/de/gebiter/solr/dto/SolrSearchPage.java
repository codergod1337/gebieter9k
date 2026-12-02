package de.gebiter.solr.dto;

import java.util.List;
import java.util.Map;

import org.apache.solr.common.SolrDocumentList;

/**
 * Eine Seite einer Freitextsuche: die Dokumente (beste zuerst, samt Gesamtzahl) und je Dokument-id die Ausschnitte mit
 * der Fundstelle je Feld ({@code highlightsById.get(id).get(feldname)}); ein Dokument oder Feld ohne Ausschnitt fehlt.
 */
public record SolrSearchPage(SolrDocumentList documents, Map<String, Map<String, List<String>>> highlightsById) {
}
