package de.gebiter.solr.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.apache.solr.common.params.CommonParams;
import org.apache.solr.common.params.DisMaxParams;
import org.apache.solr.common.params.HighlightParams;
import org.apache.solr.common.params.ModifiableSolrParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import de.gebiter.solr.dto.SolrSearchPage;
import de.gebiter.util.Helper;

/**
 * Die Freitextsuche, für jeden Kern gleich: Welche Felder durchsucht werden und wie stark sie zählen, steht in den
 * Felddefinitionen des SolrManagers (Suchgewicht je Feld, {@link SolrDocumentFieldService#getSearchFieldWeights}); ein
 * Kern-Service baut hier die Abfrage, ergänzt seine Filter ({@code fq}), Felder ({@code fl}) und Anzahl ({@code rows})
 * und lässt sie über {@link #searchSolrDocuments} laufen. Getroffen wird nach dem Feldtyp: ganze Wörter samt Wortstamm
 * in {@code text_suche}, Wortanfänge in {@code text_edge}, jedes Stück ab drei Zeichen in einem Ngram-Zwilling.
 * <p>
 * Highlighting wie in der Vorlage ({@code docu/konzept-file-kern.md}, Abschnitt 14): Methode unified, die Fundstelle steht
 * im Ausschnitt zwischen zwei Markierzeichen ({@code gebiter.solr.search.highlight-start/-end}), das Frontend färbt sie
 * ein. Solr baut den Ausschnitt aus dem gespeicherten Text; das Feld selbst muss dafür nicht in {@code fl} stehen.
 */
@Service
public class SolrSearchService {

	private final SolrDocumentFieldService solrDocumentFieldService;

	private final SolrDocumentService solrDocumentService;

	private final String queryParser;

	private final String highlightMethod;

	private final int maxSearchTextCharacters;

	private final int maxRows;

	private final String tie;

	private final String minimumMatch;

	private final String highlightStart;

	private final String highlightEnd;

	private final int highlightFragmentCharacters;

	public SolrSearchService(SolrDocumentFieldService solrDocumentFieldService, SolrDocumentService solrDocumentService,
			@Value("${gebiter.solr.search.query-parser}") String queryParser,
			@Value("${gebiter.solr.search.highlight-method}") String highlightMethod,
			@Value("${gebiter.solr.search.max-search-text-characters}") int maxSearchTextCharacters,
			@Value("${gebiter.solr.search.max-rows}") int maxRows,
			@Value("${gebiter.solr.search.tie}") String tie,
			@Value("${gebiter.solr.search.minimum-match}") String minimumMatch,
			@Value("${gebiter.solr.search.highlight-start}") String highlightStart,
			@Value("${gebiter.solr.search.highlight-end}") String highlightEnd,
			@Value("${gebiter.solr.search.highlight-fragment-characters}") int highlightFragmentCharacters) {
		this.solrDocumentFieldService = solrDocumentFieldService;
		this.solrDocumentService = solrDocumentService;
		this.queryParser = Helper.requireNotBlank(queryParser, "gebiter.solr.search.query-parser");
		this.highlightMethod = Helper.requireNotBlank(highlightMethod, "gebiter.solr.search.highlight-method");
		this.maxSearchTextCharacters = maxSearchTextCharacters;
		this.maxRows = maxRows;
		this.tie = Helper.requireNotBlank(tie, "gebiter.solr.search.tie");
		this.minimumMatch = Helper.requireNotBlank(minimumMatch, "gebiter.solr.search.minimum-match");
		this.highlightStart = Helper.requireNotNull(highlightStart, "gebiter.solr.search.highlight-start");
		this.highlightEnd = Helper.requireNotNull(highlightEnd, "gebiter.solr.search.highlight-end");
		this.highlightFragmentCharacters = highlightFragmentCharacters;
	}

	/**
	 * READ: Die Parameter einer Freitextsuche im Kern: der Suchtext über alle Felder mit Suchgewicht, jedes mit seinem
	 * Gewicht, alle Suchwörter müssen treffen ({@code gebiter.solr.search.minimum-match}); dazu Highlighting über die
	 * genannten Felder, je Feld ein Ausschnitt. Höchstens {@code gebiter.solr.search.max-rows} Treffer. Der Aufrufer
	 * ergänzt {@code fq}, {@code fl} und, wenn er weniger will, {@code rows}.
	 *
	 * @param searchText was der User eingetippt hat
	 * @param highlightFieldNames die Felder, aus denen ein Ausschnitt mit der Fundstelle kommen soll (leer: keiner)
	 * @throws IllegalArgumentException wenn der Suchtext leer oder zu lang ist oder der Kern kein durchsuchtes Feld hat
	 */
	public ModifiableSolrParams createSearchQueryParams(String solrCoreKey, String searchText,
			Collection<String> highlightFieldNames) {
		Helper.requireNotBlank(searchText, "searchText");
		String trimmedSearchText = searchText.trim();
		boolean tooLong = trimmedSearchText.length() > maxSearchTextCharacters;
		if (tooLong) {
			throw new IllegalArgumentException(
					"Der Suchtext darf höchstens " + maxSearchTextCharacters + " Zeichen haben.");
		}
		Map<String, Integer> searchFieldWeights = solrDocumentFieldService.getSearchFieldWeights(solrCoreKey);
		if (searchFieldWeights.isEmpty()) {
			throw new IllegalArgumentException("Im Kern " + solrCoreKey + " hat kein Feld ein Suchgewicht.");
		}
		List<String> weightedFieldNames = new ArrayList<>();
		for (Map.Entry<String, Integer> searchFieldWeight : searchFieldWeights.entrySet()) {
			String searchFieldName = searchFieldWeight.getKey();
			Integer searchWeight = searchFieldWeight.getValue();
			// Solrs Schreibweise für das Gewicht eines Feldes in qf: name^gewicht
			String weightedFieldName = searchFieldName + "^" + searchWeight;
			weightedFieldNames.add(weightedFieldName);
		}
		String queryFields = String.join(" ", weightedFieldNames);

		ModifiableSolrParams searchQueryParams = new ModifiableSolrParams();
		// "defType" ist Solrs fester Name des Parameters für den Abfrage-Parser, Teil der Abfragesprache, keine Einstellung
		searchQueryParams.set("defType", queryParser);
		searchQueryParams.set(CommonParams.Q, trimmedSearchText);
		searchQueryParams.set(DisMaxParams.QF, queryFields);
		searchQueryParams.set(DisMaxParams.TIE, tie);
		searchQueryParams.set(DisMaxParams.MM, minimumMatch);
		searchQueryParams.set(CommonParams.ROWS, maxRows);
		if (highlightFieldNames != null && !highlightFieldNames.isEmpty()) {
			String joinedHighlightFieldNames = String.join(",", highlightFieldNames);
			searchQueryParams.set(HighlightParams.HIGHLIGHT, true);
			searchQueryParams.set(HighlightParams.METHOD, highlightMethod);
			searchQueryParams.set(HighlightParams.FIELDS, joinedHighlightFieldNames);
			searchQueryParams.set(HighlightParams.SNIPPETS, 1);
			searchQueryParams.set(HighlightParams.FRAGSIZE, highlightFragmentCharacters);
			searchQueryParams.set(HighlightParams.TAG_PRE, highlightStart);
			searchQueryParams.set(HighlightParams.TAG_POST, highlightEnd);
		}
		return searchQueryParams;
	}

	/**
	 * READ: Lässt eine Suche laufen, deren Parameter {@link #createSearchQueryParams} gebaut hat: die Dokumente, beste
	 * zuerst, und je Dokument-id die Ausschnitte mit der Fundstelle je Feld.
	 */
	public SolrSearchPage searchSolrDocuments(String solrCoreKey, ModifiableSolrParams searchQueryParams) {
		return solrDocumentService.searchSolrDocuments(solrCoreKey, searchQueryParams);
	}
}
