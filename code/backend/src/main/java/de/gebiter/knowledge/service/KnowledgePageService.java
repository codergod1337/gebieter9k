package de.gebiter.knowledge.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.params.CommonParams;
import org.apache.solr.common.params.ModifiableSolrParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import de.gebiter.knowledge.KnowledgeContentReader;
import de.gebiter.knowledge.KnowledgeSolrFieldNames;
import de.gebiter.knowledge.dto.KnowledgePageResolveRequest;
import de.gebiter.knowledge.dto.KnowledgePageSearchHit;
import de.gebiter.knowledge.dto.KnowledgePageSearchRequest;
import de.gebiter.knowledge.dto.KnowledgePageSearchResult;
import de.gebiter.knowledge.dto.KnowledgeSolrFieldNameSet;
import de.gebiter.knowledge.model.KnowledgePageKind;
import de.gebiter.knowledge.model.KnowledgePageStatus;
import de.gebiter.security.CurrentUsersProvider;
import de.gebiter.solr.service.SolrDocumentFieldService;
import de.gebiter.solr.service.SolrDocumentService;
import de.gebiter.solr.service.SolrSearchService;
import de.gebiter.solr.dto.SolrSearchPage;
import de.gebiter.util.Helper;
import jakarta.persistence.EntityNotFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Die Seiten der Wissensdatenbank: je Seite und Sprache ein Dokument im Solr-Kern {@code KNOWLEDGE}
 * ({@code gebiter.knowledge.solr-core-key}). „Mini-Wikipedia“ (Nutzer 2026-11-27): Nur der Admin schreibt, alle dürfen
 * lesen, auch ohne Anmeldung, aber nur veröffentlichte Seiten.
 * <p>
 * Keine Sonderlösung neben dem Kern FILE (Nutzer 2026-11-27): Die Felder des Dokuments führt der SolrManager. Eine Seite
 * geht als Feld-Map zum Client und kommt als Feld-Map zurück; welche Felder ein Leser bekommt, entscheidet „Wer liest“
 * je Feld, welche der Admin setzen darf, „vom Client“ ({@link SolrDocumentFieldService}). Ein Besucher ohne Anmeldung
 * bekommt genau die Felder, deren „Wer liest“ auf „jeder“ steht. Ein neues Feld im SolrManager geht damit ohne Änderung
 * am Code mit.
 * <p>
 * Dieser Service kennt nur die Felder, an denen Regeln hängen: Platz in der Gliederung
 * ({@link KnowledgeSectionService}), {@code pageKey} (eindeutig je Kapitel und Sprache), Titel, Inhalt (ein JSON-Objekt,
 * das nie durchsucht wird), Status, Art der Seite ({@link KnowledgePageKind}: Theorie oder Übung; ohne Angabe Theorie),
 * Schlagwörter, Verweise und was das Backend selbst setzt. Dazu gehört
 * {@code equationGuids}: die GUIDs der Gleichungen im Inhalt ({@link KnowledgeContentReader}), damit sich zu einer
 * Gleichung ihre Seite auflösen lässt, und {@code searchText}: der lesbare Text des Inhalts für die Suche.
 * <p>
 * Die Reihenfolge der Seiten (Nutzer 2026-11-29: „per drag and drop das ordnen können und dann in den jeweiligen solr
 * dokumenten speichern“): Jede Seite trägt in {@code listingPosition} ihren Platz unter ihren Geschwistern, ab 1.
 * Geschwister sind die Seiten derselben Sprache im selben Kapitel und im selben Unterkapitel (ohne Unterkapitel: die
 * Seiten direkt im Kapitel). Eine neue oder an einen anderen Ort verschobene Seite kommt hinter die letzte. Den Platz
 * ändert man wie jedes andere Feld über {@link #changeKnowledgePage} (Nutzer 2026-11-29: „die nummer ändern … über den
 * selben endpunkt wie den edit, denn das ist ja nichts anderes“): Die Seite rückt an den genannten Platz, ihre
 * Geschwister rücken auf, und alle werden von 1 an durchgezählt. Der Platz hängt dabei nicht an der Feldtabelle des
 * SolrManagers (Nutzer 2026-11-29: „der solr manager sollte recht wenig mit der seitennummerierung also der
 * positionierung zu tun haben“): Diesen einen Wert nimmt der Service selbst an, gleich was am Feld bei „vom Client“
 * steht. Gelesen wird das Feld wie jedes andere nach „Wer liest“.
 * <p>
 * Doku: {@code docu/solr-cores/KNOWLEDGE.md}.
 */
@Service
public class KnowledgePageService {

	private final SolrDocumentService solrDocumentService;

	private final SolrDocumentFieldService solrDocumentFieldService;

	private final SolrSearchService solrSearchService;

	private final KnowledgeSolrFieldNames knowledgeSolrFieldNames;

	private final KnowledgeContentReader knowledgeContentReader;

	private final KnowledgeSectionService knowledgeSectionService;

	private final CurrentUsersProvider currentUsersProvider;

	private final ObjectMapper objectMapper;

	private final String solrCoreKey;

	/** In dieser Fassung des Formats gilt der Inhalt als geschrieben ({@code gebiter.knowledge.content-format-version}). */
	private final long contentFormatVersion;

	private final int contentMaxCharacters;

	private final int resolveMaxRows;

	/** Die Sprachen, in denen es Seiten geben darf ({@code gebiter.language.active-codes}). */
	private final List<String> activeLanguageCodes;

	public KnowledgePageService(SolrDocumentService solrDocumentService,
			SolrDocumentFieldService solrDocumentFieldService, SolrSearchService solrSearchService,
			KnowledgeSolrFieldNames knowledgeSolrFieldNames,
			KnowledgeContentReader knowledgeContentReader, KnowledgeSectionService knowledgeSectionService, CurrentUsersProvider currentUsersProvider,
			ObjectMapper objectMapper, @Value("${gebiter.knowledge.solr-core-key}") String solrCoreKey,
			@Value("${gebiter.knowledge.content-format-version}") long contentFormatVersion,
			@Value("${gebiter.knowledge.content-max-characters}") int contentMaxCharacters,
			@Value("${gebiter.knowledge.resolve-max-rows}") int resolveMaxRows,
			@Value("${gebiter.language.active-codes}") List<String> activeLanguageCodes) {
		this.solrDocumentService = solrDocumentService;
		this.solrDocumentFieldService = solrDocumentFieldService;
		this.solrSearchService = solrSearchService;
		this.knowledgeSolrFieldNames = knowledgeSolrFieldNames;
		this.knowledgeContentReader = knowledgeContentReader;
		this.knowledgeSectionService = knowledgeSectionService;
		this.currentUsersProvider = currentUsersProvider;
		this.objectMapper = objectMapper;
		this.solrCoreKey = solrCoreKey;
		this.contentFormatVersion = contentFormatVersion;
		this.contentMaxCharacters = contentMaxCharacters;
		this.resolveMaxRows = resolveMaxRows;
		this.activeLanguageCodes = activeLanguageCodes;
	}

	/**
	 * CREATE: Legt eine Seite an, hinter der letzten ihrer Geschwister (der Seiten desselben Kapitels und
	 * Unterkapitels). Übernommen werden die Felder mit „vom Client“. Das Backend
	 * vergibt {@code pageGuid} und {@code id}, trägt den angemeldeten Admin als Autor ein und setzt die Zeitpunkte. Ohne
	 * Status ist die Seite ein Entwurf.
	 *
	 * @param rawClientFieldValues das JSON des Clients, jedes Feld unter seinem Solr-Namen
	 * @return die Seite, so wie der Admin sie lesen darf
	 * @throws IllegalArgumentException wenn ein Wert fehlt oder nicht passt oder es das Kapitel bzw. Unterkapitel nicht gibt
	 * @throws DuplicateKeyException wenn das Kapitel in dieser Sprache schon eine Seite mit dem {@code pageKey} hat
	 */
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, Object> createKnowledgePage(Map<String, Object> rawClientFieldValues) {
		Helper.requireNotNull(rawClientFieldValues, "fieldValuesByFieldName");
		Map<String, Object> convertedFieldValues = solrDocumentFieldService.convertClientFieldValues(solrCoreKey,
				rawClientFieldValues);
		Map<String, Object> checkedFieldValues = createCheckedFieldValues(convertedFieldValues);
		requireFreePageKey(checkedFieldValues, null);

		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String language = readText(checkedFieldValues, languageFieldName);
		UUID pageGuid = Helper.createUuidVersion7();
		String pageGuidText = pageGuid.toString();
		String id = pageGuidText + "_" + language;
		long listingPosition = findNextListingPositionAmongSiblings(checkedFieldValues);
		UUID authorUsersGuid = currentUsersProvider.currentUsersGuid();
		String authorUsersGuidText = authorUsersGuid.toString();
		Date now = new Date();

		// Ein neues Dokument bekommt nur die Felder, die einen Wert haben; was das Backend setzt, gilt immer
		Map<String, Object> fieldValuesByFieldName = new LinkedHashMap<>();
		for (Map.Entry<String, Object> checkedFieldValue : checkedFieldValues.entrySet()) {
			Object fieldValue = checkedFieldValue.getValue();
			if (fieldValue != null) {
				String fieldName = checkedFieldValue.getKey();
				fieldValuesByFieldName.put(fieldName, fieldValue);
			}
		}
		String idFieldName = knowledgeSolrFieldNames.getId();
		String pageGuidFieldName = knowledgeSolrFieldNames.getPageGuid();
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		String contentFormatVersionFieldName = knowledgeSolrFieldNames.getContentFormatVersion();
		String authorUsersGuidFieldName = knowledgeSolrFieldNames.getAuthorUsersGuid();
		String createdAtFieldName = knowledgeSolrFieldNames.getCreatedAt();
		String lastChangedAtFieldName = knowledgeSolrFieldNames.getLastChangedAt();
		fieldValuesByFieldName.put(idFieldName, id);
		fieldValuesByFieldName.put(pageGuidFieldName, pageGuidText);
		fieldValuesByFieldName.put(listingPositionFieldName, listingPosition);
		fieldValuesByFieldName.put(contentFormatVersionFieldName, contentFormatVersion);
		fieldValuesByFieldName.put(authorUsersGuidFieldName, authorUsersGuidText);
		fieldValuesByFieldName.put(createdAtFieldName, now);
		fieldValuesByFieldName.put(lastChangedAtFieldName, now);
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		String content = readText(checkedFieldValues, contentFieldName);
		List<String> equationGuids = knowledgeContentReader.readEquationGuids(content);
		if (!equationGuids.isEmpty()) {
			String equationGuidsFieldName = knowledgeSolrFieldNames.getEquationGuids();
			fieldValuesByFieldName.put(equationGuidsFieldName, equationGuids);
		}
		String searchText = knowledgeContentReader.readSearchText(content);
		if (!searchText.isEmpty()) {
			String searchTextFieldName = knowledgeSolrFieldNames.getSearchText();
			fieldValuesByFieldName.put(searchTextFieldName, searchText);
		}
		solrDocumentService.createSolrDocument(solrCoreKey, fieldValuesByFieldName);

		SolrDocument createdSolrDocument = doGetSolrDocument(id);
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		return toClientDocument(createdSolrDocument, readableFieldNames);
	}

	/** READ: Wie die Felder einer Seite im Kern heißen, für das Frontend. Für jeden, auch ohne Anmeldung. */
	public KnowledgeSolrFieldNameSet getKnowledgeSolrFieldNameSet() {
		return knowledgeSolrFieldNames.toKnowledgeSolrFieldNameSet();
	}

	/**
	 * READ: Eine Seite samt Inhalt über ihre id ({@code pageGuid_language}), in jedem Status, mit den Feldern, die der
	 * Admin lesen darf.
	 *
	 * @throws EntityNotFoundException wenn es sie nicht gibt
	 */
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, Object> getKnowledgePage(String knowledgePageId) {
		Helper.requireNotBlank(knowledgePageId, "knowledgePageId");
		SolrDocument foundSolrDocument = doGetSolrDocument(knowledgePageId);
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		return toClientDocument(foundSolrDocument, readableFieldNames);
	}

	/**
	 * READ: Eine veröffentlichte Seite samt Inhalt über ihre id, für jeden, auch ohne Anmeldung, mit den Feldern, die der
	 * Leser lesen darf (ohne Anmeldung: „Wer liest“ = jeder). Ein Entwurf und eine gelöschte Seite gelten hier als nicht
	 * vorhanden.
	 *
	 * @throws EntityNotFoundException wenn es sie nicht gibt oder sie nicht veröffentlicht ist
	 */
	public Map<String, Object> getPublishedKnowledgePage(String knowledgePageId) {
		Helper.requireNotBlank(knowledgePageId, "knowledgePageId");
		SolrDocument foundSolrDocument = doGetSolrDocument(knowledgePageId);
		String statusFieldName = knowledgeSolrFieldNames.getStatus();
		String statusName = readText(foundSolrDocument, statusFieldName);
		String publishedStatusName = KnowledgePageStatus.PUBLISHED.name();
		boolean published = publishedStatusName.equals(statusName);
		if (!published) {
			throw createKnowledgePageNotFoundException(knowledgePageId);
		}
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		return toClientDocument(foundSolrDocument, readableFieldNames);
	}

	/**
	 * READ: Löst Seiten auf: alle, die auf die genannten Werte passen (auch: in deren Inhalt die Gleichung mit der
	 * genannten GUID steht), in jedem Status, nach ihrem Platz sortiert, mit
	 * den Feldern, die der Admin lesen darf, aber ohne den Inhalt. Für die Liste im Wissensmanager.
	 *
	 * @throws IllegalArgumentException wenn ein genannter Wert kein Key bzw. keine aktive Sprache ist
	 */
	@PreAuthorize("hasRole('ADMIN')")
	public List<Map<String, Object>> resolveKnowledgePages(KnowledgePageResolveRequest resolveRequest) {
		return doResolveKnowledgePages(resolveRequest, false);
	}

	/**
	 * READ: Löst veröffentlichte Seiten auf, für jeden, auch ohne Anmeldung: alle, die auf die genannten Werte passen,
	 * nach ihrem Platz sortiert, mit den Feldern, die der Leser lesen darf, aber ohne den Inhalt. Für die Übersicht der
	 * Wissensdatenbank und um eine Seite über ihre Adresse zu finden; den Inhalt holt danach
	 * {@link #getPublishedKnowledgePage}.
	 *
	 * @throws IllegalArgumentException wenn ein genannter Wert kein Key bzw. keine aktive Sprache ist
	 */
	public List<Map<String, Object>> resolvePublishedKnowledgePages(KnowledgePageResolveRequest resolveRequest) {
		return doResolveKnowledgePages(resolveRequest, true);
	}

	/**
	 * READ: Sucht in den veröffentlichten Seiten einer Sprache, für jeden, auch ohne Anmeldung (Nutzer 2026-12-02: „wir
	 * brauchen ein suchmodul auf der wissens hauptseite“). Durchsucht werden die Felder mit Suchgewicht im SolrManager
	 * (Titel, Schlagwörter, Zusammenfassung, Text der Seite); alle Wörter müssen treffen. Die Treffer kommen ohne Inhalt,
	 * beste zuerst, mit den Feldern, die der Leser lesen darf, und je Feld mit Fundstelle einem Ausschnitt aus Titel,
	 * Zusammenfassung oder Text der Seite.
	 *
	 * @throws IllegalArgumentException wenn die Sprache nicht aktiv ist oder der Suchtext leer oder zu lang
	 */
	public KnowledgePageSearchResult searchPublishedKnowledgePages(KnowledgePageSearchRequest searchRequest) {
		Helper.requireNotNull(searchRequest, "searchRequest");
		String language = searchRequest.language();
		Helper.requireNotBlank(language, "language");
		boolean languageActive = activeLanguageCodes.contains(language);
		if (!languageActive) {
			throw new IllegalArgumentException("Die Sprache " + language + " ist nicht aktiv.");
		}
		String titleFieldName = knowledgeSolrFieldNames.getTitle();
		String summaryFieldName = knowledgeSolrFieldNames.getSummary();
		String searchTextFieldName = knowledgeSolrFieldNames.getSearchText();
		List<String> highlightFieldNames = List.of(titleFieldName, summaryFieldName, searchTextFieldName);
		String searchText = searchRequest.searchText();
		ModifiableSolrParams searchQueryParams = solrSearchService.createSearchQueryParams(solrCoreKey, searchText,
				highlightFieldNames);

		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String statusFieldName = knowledgeSolrFieldNames.getStatus();
		String publishedStatusName = KnowledgePageStatus.PUBLISHED.name();
		String languageFilterQuery = createTermFilterQuery(languageFieldName, language);
		String publishedFilterQuery = createTermFilterQuery(statusFieldName, publishedStatusName);
		searchQueryParams.add(CommonParams.FQ, languageFilterQuery);
		searchQueryParams.add(CommonParams.FQ, publishedFilterQuery);
		// die Felder, die der Leser lesen darf, aber ohne den Inhalt; die id kommt immer mit (wie beim Auflösen)
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		List<String> listedFieldNames = new ArrayList<>(readableFieldNames);
		listedFieldNames.remove(contentFieldName);
		String idFieldName = knowledgeSolrFieldNames.getId();
		List<String> requestedFieldNames = new ArrayList<>(listedFieldNames);
		requestedFieldNames.add(idFieldName);
		String fieldList = String.join(",", requestedFieldNames);
		searchQueryParams.set(CommonParams.FL, fieldList);
		SolrSearchPage searchPage = solrSearchService.searchSolrDocuments(solrCoreKey, searchQueryParams);

		SolrDocumentList foundSolrDocuments = searchPage.documents();
		Map<String, Map<String, List<String>>> highlightsById = searchPage.highlightsById();
		List<KnowledgePageSearchHit> hits = new ArrayList<>();
		for (SolrDocument foundSolrDocument : foundSolrDocuments) {
			Map<String, Object> foundKnowledgePage = toClientDocument(foundSolrDocument, listedFieldNames);
			String id = readText(foundSolrDocument, idFieldName);
			Map<String, List<String>> highlightsOfPage = highlightsById.get(id);
			Map<String, String> highlightsByFieldName = createHighlightsByFieldName(highlightsOfPage,
					highlightFieldNames);
			KnowledgePageSearchHit hit = new KnowledgePageSearchHit(foundKnowledgePage, highlightsByFieldName);
			hits.add(hit);
		}
		long foundCount = foundSolrDocuments.getNumFound();
		return new KnowledgePageSearchResult(foundCount, hits);
	}

	/** Je Feld mit Fundstelle der erste Ausschnitt; nur aus den Feldern, für die die Suche Ausschnitte bestellt hat. */
	private static Map<String, String> createHighlightsByFieldName(Map<String, List<String>> highlightsOfPage,
			List<String> highlightFieldNames) {
		Map<String, String> highlightsByFieldName = new LinkedHashMap<>();
		if (highlightsOfPage == null) {
			return highlightsByFieldName;
		}
		for (String highlightFieldName : highlightFieldNames) {
			List<String> highlights = highlightsOfPage.get(highlightFieldName);
			boolean hasHighlight = highlights != null && !highlights.isEmpty();
			if (hasHighlight) {
				String firstHighlight = highlights.get(0);
				highlightsByFieldName.put(highlightFieldName, firstHighlight);
			}
		}
		return highlightsByFieldName;
	}

	/**
	 * UPDATE: Ändert eine Seite. Nur die genannten Felder, soweit sie „vom Client“ tragen; ein leerer Wert nimmt das
	 * Feld heraus. So lässt sich eine Seite veröffentlichen, weich löschen ({@code status}), umbenennen ({@code pageKey})
	 * oder verschieben (Keys der Gliederung; in einem anderen Kapitel oder Unterkapitel kommt sie hinter die letzte
	 * ihrer neuen Geschwister). Auch der Platz in der Reihenfolge ist so ein Feld ({@code listingPosition}): Die Seite
	 * rückt an den genannten Platz, ihre Geschwister rücken auf, alle werden von 1 an durchgezählt; ein Platz hinter dem
	 * letzten heißt „ans Ende“. Die Seite und ihre Geschwister gehen in EINER Anfrage zu Solr; bricht es ab, stellt
	 * derselbe Aufruf die Reihenfolge her. {@code pageGuid} und Sprache
	 * bleiben, sie bestimmen die id. Geprüft wird der Stand, der sich ergibt: Eine Seite ohne Titel oder mit einem
	 * {@code pageKey}, den das Kapitel schon hat, entsteht auch durch Ändern nicht.
	 *
	 * @return die Seite, so wie der Admin sie lesen darf
	 * @throws IllegalArgumentException wenn die id fehlt, ein Wert nicht passt (auch: der Platz ist leer oder kleiner als
	 *         1) oder es das Kapitel bzw. Unterkapitel nicht gibt
	 * @throws EntityNotFoundException wenn es die Seite nicht gibt
	 * @throws DuplicateKeyException wenn das Kapitel in dieser Sprache schon eine andere Seite mit dem {@code pageKey} hat
	 */
	@PreAuthorize("hasRole('ADMIN')")
	public Map<String, Object> changeKnowledgePage(String knowledgePageId, Map<String, Object> rawClientFieldValues) {
		Helper.requireNotBlank(knowledgePageId, "id");
		Helper.requireNotNull(rawClientFieldValues, "fieldValuesByFieldName");
		SolrDocument existingSolrDocument = doGetSolrDocument(knowledgePageId);

		// änderbar ist, was „vom Client“ trägt, außer dem, was das Backend setzt oder was die id bestimmt
		Set<String> clientValueAcceptedFieldNames = solrDocumentFieldService
				.getClientValueAcceptedSolrFieldNames(solrCoreKey);
		Set<String> changeableFieldNames = new LinkedHashSet<>(clientValueAcceptedFieldNames);
		Set<String> backendOwnedFieldNames = getBackendOwnedFieldNames();
		changeableFieldNames.removeAll(backendOwnedFieldNames);
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		changeableFieldNames.remove(languageFieldName);

		Map<String, Object> convertedFieldValues = solrDocumentFieldService.convertClientFieldValues(solrCoreKey,
				rawClientFieldValues);
		Set<String> changedFieldNames = new LinkedHashSet<>();
		for (String rawFieldName : rawClientFieldValues.keySet()) {
			boolean changeable = changeableFieldNames.contains(rawFieldName);
			if (changeable) {
				changedFieldNames.add(rawFieldName);
			}
		}
		// den Platz nimmt der Service selbst an, nicht über die Feldtabelle: Er gehört zur Ordnung der Seiten, nicht zum Kern
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		boolean listingPositionRequested = rawClientFieldValues.containsKey(listingPositionFieldName);
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		if (changedFieldNames.isEmpty() && !listingPositionRequested) {
			return toClientDocument(existingSolrDocument, readableFieldNames);
		}

		// der Stand, der sich ergibt: die Seite, wie sie ist, darüber die genannten Felder (ohne Wert: heraus)
		Map<String, Object> resultingFieldValues = createFieldValuesWithRules(existingSolrDocument);
		for (String changedFieldName : changedFieldNames) {
			Object convertedFieldValue = convertedFieldValues.get(changedFieldName);
			resultingFieldValues.put(changedFieldName, convertedFieldValue);
		}
		Map<String, Object> checkedFieldValues = createCheckedFieldValues(resultingFieldValues);
		requireFreePageKey(checkedFieldValues, knowledgePageId);

		Map<String, Object> newValuesByFieldName = new LinkedHashMap<>();
		for (String changedFieldName : changedFieldNames) {
			Object checkedFieldValue = checkedFieldValues.get(changedFieldName);
			newValuesByFieldName.put(changedFieldName, checkedFieldValue);
		}
		// steht die Seite danach an einem anderen Ort, kommt sie dort hinter die letzte ihrer neuen Geschwister
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String existingRubricKey = readText(existingSolrDocument, rubricKeyFieldName);
		String existingChapterKey = readText(existingSolrDocument, chapterKeyFieldName);
		String existingSubChapterKey = readText(existingSolrDocument, subChapterKeyFieldName);
		String resultingRubricKey = readText(checkedFieldValues, rubricKeyFieldName);
		String resultingChapterKey = readText(checkedFieldValues, chapterKeyFieldName);
		String resultingSubChapterKey = readText(checkedFieldValues, subChapterKeyFieldName);
		boolean sameRubric = Objects.equals(resultingRubricKey, existingRubricKey);
		boolean sameChapter = Objects.equals(resultingChapterKey, existingChapterKey);
		boolean sameSubChapter = Objects.equals(resultingSubChapterKey, existingSubChapterKey);
		boolean placeChanged = !sameRubric || !sameChapter || !sameSubChapter;
		// der Platz: Nennt der Client einen, rückt die Seite dorthin und ihre Geschwister rücken auf (auch an einem neuen
		// Ort); sonst kommt sie an einem neuen Ort hinter die letzte
		Map<String, Map<String, Object>> newValuesByFieldNameById = new LinkedHashMap<>();
		if (listingPositionRequested) {
			long requestedListingPosition = readRequestedListingPosition(rawClientFieldValues);
			Map<String, Long> listingPositionsById = createListingPositionsWithPageAt(knowledgePageId, checkedFieldValues,
					requestedListingPosition);
			for (Map.Entry<String, Long> listingPositionEntry : listingPositionsById.entrySet()) {
				String siblingOrOwnId = listingPositionEntry.getKey();
				Long listingPosition = listingPositionEntry.getValue();
				boolean ownPage = siblingOrOwnId.equals(knowledgePageId);
				if (ownPage) {
					newValuesByFieldName.put(listingPositionFieldName, listingPosition);
				} else {
					Map<String, Object> newValuesOfSibling = Map.of(listingPositionFieldName, listingPosition);
					newValuesByFieldNameById.put(siblingOrOwnId, newValuesOfSibling);
				}
			}
		} else if (placeChanged) {
			long listingPosition = findNextListingPositionAmongSiblings(checkedFieldValues);
			newValuesByFieldName.put(listingPositionFieldName, listingPosition);
		}
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		boolean contentChanged = changedFieldNames.contains(contentFieldName);
		if (contentChanged) {
			String contentFormatVersionFieldName = knowledgeSolrFieldNames.getContentFormatVersion();
			newValuesByFieldName.put(contentFormatVersionFieldName, contentFormatVersion);
			// die Gleichungen des neuen Inhalts; hat er keine mehr, fällt das Feld weg (ein Wert null nimmt es heraus)
			String changedContent = readText(checkedFieldValues, contentFieldName);
			List<String> equationGuids = knowledgeContentReader.readEquationGuids(changedContent);
			String equationGuidsFieldName = knowledgeSolrFieldNames.getEquationGuids();
			if (equationGuids.isEmpty()) {
				newValuesByFieldName.put(equationGuidsFieldName, null);
			} else {
				newValuesByFieldName.put(equationGuidsFieldName, equationGuids);
			}
			// ebenso der Text für die Suche
			String searchText = knowledgeContentReader.readSearchText(changedContent);
			String searchTextFieldName = knowledgeSolrFieldNames.getSearchText();
			if (searchText.isEmpty()) {
				newValuesByFieldName.put(searchTextFieldName, null);
			} else {
				newValuesByFieldName.put(searchTextFieldName, searchText);
			}
		}
		Date now = new Date();
		String lastChangedAtFieldName = knowledgeSolrFieldNames.getLastChangedAt();
		newValuesByFieldName.put(lastChangedAtFieldName, now);
		// die Seite selbst zuletzt, davor die Geschwister, deren Platz sich mit ihr ändert: alle in einer Anfrage
		String idFieldName = knowledgeSolrFieldNames.getId();
		newValuesByFieldNameById.put(knowledgePageId, newValuesByFieldName);
		solrDocumentService.setFieldValuesOfSolrDocuments(solrCoreKey, idFieldName, newValuesByFieldNameById);

		SolrDocument changedSolrDocument = doGetSolrDocument(knowledgePageId);
		return toClientDocument(changedSolrDocument, readableFieldNames);
	}

	/**
	 * Die Felder, die über die allgemeine Übernahme der Werte des Clients nie gesetzt werden, gleich was in der
	 * Feldtabelle bei „vom Client“ steht. Auch der Platz ({@code listingPosition}) steht hier: Nennt ihn der Client beim
	 * Ändern, nimmt ihn {@link #changeKnowledgePage} selbst an und lässt die Geschwister aufrücken.
	 */
	private Set<String> getBackendOwnedFieldNames() {
		String idFieldName = knowledgeSolrFieldNames.getId();
		String pageGuidFieldName = knowledgeSolrFieldNames.getPageGuid();
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		String contentFormatVersionFieldName = knowledgeSolrFieldNames.getContentFormatVersion();
		String authorUsersGuidFieldName = knowledgeSolrFieldNames.getAuthorUsersGuid();
		String createdAtFieldName = knowledgeSolrFieldNames.getCreatedAt();
		String lastChangedAtFieldName = knowledgeSolrFieldNames.getLastChangedAt();
		String equationGuidsFieldName = knowledgeSolrFieldNames.getEquationGuids();
		String searchTextFieldName = knowledgeSolrFieldNames.getSearchText();
		Set<String> backendOwnedFieldNames = new LinkedHashSet<>();
		backendOwnedFieldNames.add(idFieldName);
		backendOwnedFieldNames.add(pageGuidFieldName);
		backendOwnedFieldNames.add(listingPositionFieldName);
		backendOwnedFieldNames.add(contentFormatVersionFieldName);
		backendOwnedFieldNames.add(authorUsersGuidFieldName);
		backendOwnedFieldNames.add(createdAtFieldName);
		backendOwnedFieldNames.add(lastChangedAtFieldName);
		backendOwnedFieldNames.add(equationGuidsFieldName);
		backendOwnedFieldNames.add(searchTextFieldName);
		return backendOwnedFieldNames;
	}

	/** Die Werte der Felder einer vorhandenen Seite, an denen Regeln hängen: der Ausgang, wenn eine Seite geändert wird. */
	private Map<String, Object> createFieldValuesWithRules(SolrDocument solrDocument) {
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String pageKeyFieldName = knowledgeSolrFieldNames.getPageKey();
		String titleFieldName = knowledgeSolrFieldNames.getTitle();
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		String statusFieldName = knowledgeSolrFieldNames.getStatus();
		String pageKindFieldName = knowledgeSolrFieldNames.getPageKind();
		String tagsFieldName = knowledgeSolrFieldNames.getTags();
		String relatedPageGuidsFieldName = knowledgeSolrFieldNames.getRelatedPageGuids();
		String language = readText(solrDocument, languageFieldName);
		String rubricKey = readText(solrDocument, rubricKeyFieldName);
		String chapterKey = readText(solrDocument, chapterKeyFieldName);
		String subChapterKey = readText(solrDocument, subChapterKeyFieldName);
		String pageKey = readText(solrDocument, pageKeyFieldName);
		String title = readText(solrDocument, titleFieldName);
		String content = readText(solrDocument, contentFieldName);
		String statusName = readText(solrDocument, statusFieldName);
		String pageKindName = readText(solrDocument, pageKindFieldName);
		List<String> tags = readTexts(solrDocument, tagsFieldName);
		List<String> relatedPageGuids = readTexts(solrDocument, relatedPageGuidsFieldName);

		Map<String, Object> fieldValuesWithRules = new LinkedHashMap<>();
		fieldValuesWithRules.put(languageFieldName, language);
		fieldValuesWithRules.put(rubricKeyFieldName, rubricKey);
		fieldValuesWithRules.put(chapterKeyFieldName, chapterKey);
		fieldValuesWithRules.put(subChapterKeyFieldName, subChapterKey);
		fieldValuesWithRules.put(pageKeyFieldName, pageKey);
		fieldValuesWithRules.put(titleFieldName, title);
		fieldValuesWithRules.put(contentFieldName, content);
		fieldValuesWithRules.put(statusFieldName, statusName);
		fieldValuesWithRules.put(pageKindFieldName, pageKindName);
		fieldValuesWithRules.put(tagsFieldName, tags);
		fieldValuesWithRules.put(relatedPageGuidsFieldName, relatedPageGuids);
		return fieldValuesWithRules;
	}

	/**
	 * Prüft den Stand einer Seite an den Feldern, an denen Regeln hängen, und liefert ihn bereinigt zurück (Schlagwörter
	 * ohne Raute und ohne Doppelte, ohne Status ein Entwurf, ohne Art eine Theorieseite). Alle anderen Felder gehen
	 * unverändert durch.
	 *
	 * @param fieldValues der Stand der Seite, jedes Feld unter seinem Solr-Namen; ein Feld ohne Wert fehlt oder ist {@code null}
	 */
	private Map<String, Object> createCheckedFieldValues(Map<String, Object> fieldValues) {
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String pageKeyFieldName = knowledgeSolrFieldNames.getPageKey();
		String titleFieldName = knowledgeSolrFieldNames.getTitle();
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		String statusFieldName = knowledgeSolrFieldNames.getStatus();
		String pageKindFieldName = knowledgeSolrFieldNames.getPageKind();
		String tagsFieldName = knowledgeSolrFieldNames.getTags();
		String relatedPageGuidsFieldName = knowledgeSolrFieldNames.getRelatedPageGuids();

		String language = readText(fieldValues, languageFieldName);
		Helper.requireNotBlank(language, languageFieldName);
		boolean languageActive = activeLanguageCodes.contains(language);
		if (!languageActive) {
			throw new IllegalArgumentException("Die Sprache " + language + " ist nicht aktiv.");
		}
		String rubricKey = readText(fieldValues, rubricKeyFieldName);
		String chapterKey = readText(fieldValues, chapterKeyFieldName);
		String subChapterKey = readText(fieldValues, subChapterKeyFieldName);
		String pageKey = readText(fieldValues, pageKeyFieldName);
		Helper.requireNotNull(rubricKey, rubricKeyFieldName);
		Helper.requireNotNull(chapterKey, chapterKeyFieldName);
		Helper.requireNotNull(pageKey, pageKeyFieldName);
		Helper.requireValidKey(rubricKey);
		Helper.requireValidKey(chapterKey);
		if (subChapterKey != null) {
			Helper.requireValidKey(subChapterKey);
		}
		Helper.requireValidKey(pageKey);
		knowledgeSectionService.requireExistingKnowledgeSection(rubricKey, chapterKey, subChapterKey);

		String title = readText(fieldValues, titleFieldName);
		Helper.requireNotBlank(title, titleFieldName);
		String content = readText(fieldValues, contentFieldName);
		requireValidContent(content);

		String statusName = readText(fieldValues, statusFieldName);
		KnowledgePageStatus status = KnowledgePageStatus.DRAFT;
		if (statusName != null) {
			status = parseKnowledgePageStatus(statusName);
		}
		String checkedStatusName = status.name();
		String pageKindName = readText(fieldValues, pageKindFieldName);
		KnowledgePageKind pageKind = KnowledgePageKind.THEORY;
		if (pageKindName != null) {
			pageKind = parseKnowledgePageKind(pageKindName);
		}
		String checkedPageKindName = pageKind.name();
		List<String> givenTags = readTexts(fieldValues, tagsFieldName);
		List<String> tags = createNormalizedTags(givenTags);
		List<String> givenRelatedPageGuids = readTexts(fieldValues, relatedPageGuidsFieldName);
		List<String> relatedPageGuids = createCheckedRelatedPageGuids(givenRelatedPageGuids);

		Map<String, Object> checkedFieldValues = new LinkedHashMap<>(fieldValues);
		checkedFieldValues.put(statusFieldName, checkedStatusName);
		checkedFieldValues.put(pageKindFieldName, checkedPageKindName);
		// eine leere Liste heißt wie ein fehlender Wert: Das Feld hat nichts
		Object tagsValue = null;
		if (!tags.isEmpty()) {
			tagsValue = tags;
		}
		checkedFieldValues.put(tagsFieldName, tagsValue);
		Object relatedPageGuidsValue = null;
		if (!relatedPageGuids.isEmpty()) {
			relatedPageGuidsValue = relatedPageGuids;
		}
		checkedFieldValues.put(relatedPageGuidsFieldName, relatedPageGuidsValue);
		return checkedFieldValues;
	}

	private static KnowledgePageStatus parseKnowledgePageStatus(String statusName) {
		for (KnowledgePageStatus knowledgePageStatus : KnowledgePageStatus.values()) {
			String knownStatusName = knowledgePageStatus.name();
			if (knownStatusName.equals(statusName)) {
				return knowledgePageStatus;
			}
		}
		throw new IllegalArgumentException("Den Status " + statusName + " gibt es nicht.");
	}

	private static KnowledgePageKind parseKnowledgePageKind(String pageKindName) {
		for (KnowledgePageKind knowledgePageKind : KnowledgePageKind.values()) {
			String knownPageKindName = knowledgePageKind.name();
			if (knownPageKindName.equals(pageKindName)) {
				return knowledgePageKind;
			}
		}
		throw new IllegalArgumentException("Die Art " + pageKindName + " einer Seite gibt es nicht.");
	}

	/** Der Inhalt muss da sein, darf nicht zu lang sein und muss ein JSON-Objekt sein; mehr prüft das Backend nicht. */
	private void requireValidContent(String content) {
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		Helper.requireNotBlank(content, contentFieldName);
		boolean contentTooLong = content.length() > contentMaxCharacters;
		if (contentTooLong) {
			throw new IllegalArgumentException(contentFieldName + " ist zu lang: höchstens " + contentMaxCharacters
					+ " Zeichen.");
		}
		JsonNode contentJson;
		try {
			contentJson = objectMapper.readTree(content);
		} catch (JacksonException jacksonException) {
			String parserMessage = jacksonException.getOriginalMessage();
			throw new IllegalArgumentException(contentFieldName + " ist kein gültiges JSON: " + parserMessage);
		}
		boolean contentIsObject = contentJson != null && contentJson.isObject();
		if (!contentIsObject) {
			throw new IllegalArgumentException(contentFieldName + " muss ein JSON-Objekt sein.");
		}
	}

	/** Schlagwörter ohne Raute, ohne Leere und ohne Doppelte, in ihrer Reihenfolge. */
	private static List<String> createNormalizedTags(List<String> tags) {
		Set<String> normalizedTags = new LinkedHashSet<>();
		for (String tag : tags) {
			String normalizedTag = Helper.normalizeTag(tag);
			if (!normalizedTag.isEmpty()) {
				normalizedTags.add(normalizedTag);
			}
		}
		return new ArrayList<>(normalizedTags);
	}

	/** Die Verweise müssen GUIDs sein; ob es die Seiten gibt, prüft das Backend nicht. */
	private List<String> createCheckedRelatedPageGuids(List<String> relatedPageGuids) {
		String relatedPageGuidsFieldName = knowledgeSolrFieldNames.getRelatedPageGuids();
		Set<String> checkedRelatedPageGuids = new LinkedHashSet<>();
		for (String relatedPageGuid : relatedPageGuids) {
			String strippedRelatedPageGuid = relatedPageGuid.strip();
			UUID parsedRelatedPageGuid;
			try {
				parsedRelatedPageGuid = UUID.fromString(strippedRelatedPageGuid);
			} catch (IllegalArgumentException illegalArgumentException) {
				throw new IllegalArgumentException(relatedPageGuidsFieldName + ": " + relatedPageGuid + " ist keine GUID.");
			}
			String checkedRelatedPageGuid = parsedRelatedPageGuid.toString();
			checkedRelatedPageGuids.add(checkedRelatedPageGuid);
		}
		return new ArrayList<>(checkedRelatedPageGuids);
	}

	/**
	 * Der {@code pageKey} ist je Kapitel und Sprache eindeutig, denn er steht in der Adresse der Seite. Weich gelöschte
	 * Seiten halten ihren Key nicht fest.
	 *
	 * @param ownId die id der Seite, die gerade geändert wird (sie selbst zählt nicht); {@code null} beim Anlegen
	 * @throws DuplicateKeyException wenn eine andere Seite den Key trägt
	 */
	private void requireFreePageKey(Map<String, Object> checkedFieldValues, String ownId) {
		String idFieldName = knowledgeSolrFieldNames.getId();
		String statusFieldName = knowledgeSolrFieldNames.getStatus();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String pageKeyFieldName = knowledgeSolrFieldNames.getPageKey();
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKey = readText(checkedFieldValues, rubricKeyFieldName);
		String chapterKey = readText(checkedFieldValues, chapterKeyFieldName);
		String pageKey = readText(checkedFieldValues, pageKeyFieldName);
		String language = readText(checkedFieldValues, languageFieldName);
		String rubricFilterQuery = createTermFilterQuery(rubricKeyFieldName, rubricKey);
		String chapterFilterQuery = createTermFilterQuery(chapterKeyFieldName, chapterKey);
		String pageKeyFilterQuery = createTermFilterQuery(pageKeyFieldName, pageKey);
		String languageFilterQuery = createTermFilterQuery(languageFieldName, language);
		// Das Minus davor ist Solrs Schreibweise für „nicht“; der Wert ist der Name eines Enums, also ohne Sonderzeichen
		String deletedStatusName = KnowledgePageStatus.DELETED.name();
		String notDeletedFilterQuery = "-" + statusFieldName + ":" + deletedStatusName;

		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		queryParams.add(CommonParams.FQ, rubricFilterQuery);
		queryParams.add(CommonParams.FQ, chapterFilterQuery);
		queryParams.add(CommonParams.FQ, pageKeyFilterQuery);
		queryParams.add(CommonParams.FQ, languageFilterQuery);
		queryParams.add(CommonParams.FQ, notDeletedFilterQuery);
		queryParams.set(CommonParams.FL, idFieldName);
		queryParams.set(CommonParams.ROWS, resolveMaxRows);
		SolrDocumentList pagesWithSameKey = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
		for (SolrDocument pageWithSameKey : pagesWithSameKey) {
			String idOfPageWithSameKey = readText(pageWithSameKey, idFieldName);
			boolean otherPage = !Objects.equals(idOfPageWithSameKey, ownId);
			if (otherPage) {
				throw new DuplicateKeyException("Das Kapitel " + chapterKey + " der Rubrik " + rubricKey
						+ " hat schon eine Seite " + pageKey + ".");
			}
		}
	}

	/**
	 * Der Platz, den der Client für eine Seite nennt: eine ganze Zahl ab 1, direkt aus seinem JSON (nicht über die
	 * Feldtabelle des SolrManagers).
	 *
	 * @param rawClientFieldValues das JSON des Clients, jedes Feld unter seinem Solr-Namen
	 * @throws IllegalArgumentException wenn der Wert fehlt (ein Platz lässt sich nicht herausnehmen), keine ganze Zahl
	 *         oder kleiner als 1 ist
	 */
	private long readRequestedListingPosition(Map<String, Object> rawClientFieldValues) {
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		Object requestedValue = rawClientFieldValues.get(listingPositionFieldName);
		if (!(requestedValue instanceof Number requestedNumber)) {
			throw new IllegalArgumentException(listingPositionFieldName + " muss eine ganze Zahl ab 1 sein: Der Platz "
					+ "einer Seite lässt sich ändern, aber nicht herausnehmen.");
		}
		long requestedListingPosition = requestedNumber.longValue();
		double requestedValueWithFraction = requestedNumber.doubleValue();
		boolean wholeNumber = requestedValueWithFraction == requestedListingPosition;
		if (!wholeNumber || requestedListingPosition < 1) {
			throw new IllegalArgumentException(listingPositionFieldName + " muss eine ganze Zahl ab 1 sein.");
		}
		return requestedListingPosition;
	}

	/**
	 * Die Plätze, die sich ergeben, wenn eine Seite an ihrem Ort auf einen bestimmten Platz rückt: ihre Geschwister in
	 * ihrer Reihenfolge, die Seite an der gewünschten Stelle dazwischen, alle von 1 an durchgezählt. Ein Platz hinter
	 * dem letzten heißt „ans Ende“. Weil immer alle durchgezählt werden, sind Lücken und doppelte Plätze danach weg.
	 *
	 * @param checkedFieldValues der geprüfte Stand der Seite mit Sprache und den Keys der Gliederung: ihr Ort NACH der Änderung
	 * @return je id der neue Platz: für die Seite selbst und für alle ihre Geschwister an diesem Ort, von oben nach unten
	 */
	private Map<String, Long> createListingPositionsWithPageAt(String knowledgePageId,
			Map<String, Object> checkedFieldValues, long requestedListingPosition) {
		String idFieldName = knowledgeSolrFieldNames.getId();
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String language = readText(checkedFieldValues, languageFieldName);
		String rubricKey = readText(checkedFieldValues, rubricKeyFieldName);
		String chapterKey = readText(checkedFieldValues, chapterKeyFieldName);
		String subChapterKey = readText(checkedFieldValues, subChapterKeyFieldName);
		SolrDocumentList siblings = querySiblingSolrDocuments(language, rubricKey, chapterKey, subChapterKey, idFieldName);

		// die anderen Seiten des Orts in ihrer Reihenfolge; die Seite selbst (steht sie schon hier) kommt neu hinein
		List<String> knowledgePageIdsInOrder = new ArrayList<>();
		for (SolrDocument sibling : siblings) {
			String siblingId = readText(sibling, idFieldName);
			boolean ownPage = knowledgePageId.equals(siblingId);
			if (!ownPage) {
				knowledgePageIdsInOrder.add(siblingId);
			}
		}
		long lastListingPosition = knowledgePageIdsInOrder.size() + 1;
		long targetListingPosition = requestedListingPosition;
		if (targetListingPosition > lastListingPosition) {
			targetListingPosition = lastListingPosition;
		}
		int targetIndex = (int) (targetListingPosition - 1);
		knowledgePageIdsInOrder.add(targetIndex, knowledgePageId);

		Map<String, Long> listingPositionsById = new LinkedHashMap<>();
		long listingPosition = 0;
		for (String knowledgePageIdInOrder : knowledgePageIdsInOrder) {
			listingPosition = listingPosition + 1;
			listingPositionsById.put(knowledgePageIdInOrder, listingPosition);
		}
		return listingPositionsById;
	}

	/**
	 * Der Platz hinter der letzten Seite an dem Ort, an dem die Seite steht bzw. stehen soll: der höchste Platz ihrer
	 * Geschwister + 1, ohne Geschwister 1. Gezählt wird nicht: Wo eine Seite weggezogen ist, fehlt ein Platz, und mit
	 * „Anzahl + 1“ gäbe es den letzten dann doppelt.
	 *
	 * @param checkedFieldValues der geprüfte Stand der Seite mit Sprache und den Keys der Gliederung
	 */
	private long findNextListingPositionAmongSiblings(Map<String, Object> checkedFieldValues) {
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		String language = readText(checkedFieldValues, languageFieldName);
		String rubricKey = readText(checkedFieldValues, rubricKeyFieldName);
		String chapterKey = readText(checkedFieldValues, chapterKeyFieldName);
		String subChapterKey = readText(checkedFieldValues, subChapterKeyFieldName);
		SolrDocumentList siblings = querySiblingSolrDocuments(language, rubricKey, chapterKey, subChapterKey,
				listingPositionFieldName);
		long highestListingPosition = 0;
		for (SolrDocument sibling : siblings) {
			Object rawListingPosition = sibling.getFirstValue(listingPositionFieldName);
			if (rawListingPosition instanceof Number listingPositionNumber) {
				long siblingListingPosition = listingPositionNumber.longValue();
				if (siblingListingPosition > highestListingPosition) {
					highestListingPosition = siblingListingPosition;
				}
			}
		}
		return highestListingPosition + 1;
	}

	/**
	 * Geschwister: alle Seiten einer Sprache im selben Kapitel und im selben Unterkapitel, in jedem Status (auch weich
	 * gelöschte: Sie behalten ihren Platz), nach ihrem Platz sortiert.
	 *
	 * @param subChapterKey {@code null} für die Seiten, die direkt im Kapitel stehen
	 * @param fieldList die Felder, die Solr liefern soll, durch Komma getrennt
	 */
	private SolrDocumentList querySiblingSolrDocuments(String language, String rubricKey, String chapterKey,
			String subChapterKey, String fieldList) {
		String idFieldName = knowledgeSolrFieldNames.getId();
		String languageFieldName = knowledgeSolrFieldNames.getLanguage();
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		String languageFilterQuery = createTermFilterQuery(languageFieldName, language);
		String rubricFilterQuery = createTermFilterQuery(rubricKeyFieldName, rubricKey);
		String chapterFilterQuery = createTermFilterQuery(chapterKeyFieldName, chapterKey);
		// Ohne Unterkapitel: Das Minus ist Solrs Schreibweise für „nicht“, [* TO *] heißt „hat irgendeinen Wert“
		String subChapterFilterQuery = "-" + subChapterKeyFieldName + ":[* TO *]";
		if (subChapterKey != null) {
			subChapterFilterQuery = createTermFilterQuery(subChapterKeyFieldName, subChapterKey);
		}
		// " asc" ist Solrs Schreibweise für aufsteigend; die id dahinter macht die Reihenfolge eindeutig
		String listingOrderSort = listingPositionFieldName + " asc," + idFieldName + " asc";

		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		queryParams.add(CommonParams.FQ, languageFilterQuery);
		queryParams.add(CommonParams.FQ, rubricFilterQuery);
		queryParams.add(CommonParams.FQ, chapterFilterQuery);
		queryParams.add(CommonParams.FQ, subChapterFilterQuery);
		queryParams.set(CommonParams.FL, fieldList);
		queryParams.set(CommonParams.SORT, listingOrderSort);
		queryParams.set(CommonParams.ROWS, resolveMaxRows);
		return solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
	}

	private List<Map<String, Object>> doResolveKnowledgePages(KnowledgePageResolveRequest resolveRequest,
			boolean publishedOnly) {
		Helper.requireNotNull(resolveRequest, "resolveRequest");
		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		String language = resolveRequest.language();
		if (language != null) {
			boolean languageActive = activeLanguageCodes.contains(language);
			if (!languageActive) {
				throw new IllegalArgumentException("Die Sprache " + language + " ist nicht aktiv.");
			}
			String languageFieldName = knowledgeSolrFieldNames.getLanguage();
			String languageFilterQuery = createTermFilterQuery(languageFieldName, language);
			queryParams.add(CommonParams.FQ, languageFilterQuery);
		}
		String rubricKeyFieldName = knowledgeSolrFieldNames.getRubricKey();
		String chapterKeyFieldName = knowledgeSolrFieldNames.getChapterKey();
		String subChapterKeyFieldName = knowledgeSolrFieldNames.getSubChapterKey();
		String pageKeyFieldName = knowledgeSolrFieldNames.getPageKey();
		String rubricKey = resolveRequest.rubricKey();
		String chapterKey = resolveRequest.chapterKey();
		String subChapterKey = resolveRequest.subChapterKey();
		String pageKey = resolveRequest.pageKey();
		addKeyFilterQuery(queryParams, rubricKeyFieldName, rubricKey);
		addKeyFilterQuery(queryParams, chapterKeyFieldName, chapterKey);
		addKeyFilterQuery(queryParams, subChapterKeyFieldName, subChapterKey);
		addKeyFilterQuery(queryParams, pageKeyFieldName, pageKey);
		String equationGuid = resolveRequest.equationGuid();
		if (equationGuid != null) {
			requireGuid(equationGuid, "equationGuid");
			String equationGuidsFieldName = knowledgeSolrFieldNames.getEquationGuids();
			String equationGuidFilterQuery = createTermFilterQuery(equationGuidsFieldName, equationGuid);
			queryParams.add(CommonParams.FQ, equationGuidFilterQuery);
		}
		if (publishedOnly) {
			String statusFieldName = knowledgeSolrFieldNames.getStatus();
			String publishedStatusName = KnowledgePageStatus.PUBLISHED.name();
			String publishedFilterQuery = createTermFilterQuery(statusFieldName, publishedStatusName);
			queryParams.add(CommonParams.FQ, publishedFilterQuery);
		}

		// die Felder, die der Leser lesen darf, aber ohne den Inhalt: Den langen Text braucht keine Liste
		List<String> readableFieldNames = getReadableFieldNamesForCurrentUsers();
		String contentFieldName = knowledgeSolrFieldNames.getContent();
		List<String> listedFieldNames = new ArrayList<>(readableFieldNames);
		listedFieldNames.remove(contentFieldName);
		String idFieldName = knowledgeSolrFieldNames.getId();
		String listingPositionFieldName = knowledgeSolrFieldNames.getListingPosition();
		// Die id kommt immer mit aus Solr (ohne Felder lieferte Solr sonst alle); der Client bekommt nur, was er lesen darf
		List<String> requestedFieldNames = new ArrayList<>(listedFieldNames);
		requestedFieldNames.add(idFieldName);
		String fieldList = String.join(",", requestedFieldNames);
		// " asc" ist Solrs Schreibweise für aufsteigend; die id dahinter macht die Reihenfolge eindeutig
		String listingOrderSort = listingPositionFieldName + " asc," + idFieldName + " asc";
		queryParams.set(CommonParams.FL, fieldList);
		queryParams.set(CommonParams.SORT, listingOrderSort);
		queryParams.set(CommonParams.ROWS, resolveMaxRows);
		SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);

		List<Map<String, Object>> foundKnowledgePages = new ArrayList<>();
		for (SolrDocument foundSolrDocument : foundSolrDocuments) {
			Map<String, Object> foundKnowledgePage = toClientDocument(foundSolrDocument, listedFieldNames);
			foundKnowledgePages.add(foundKnowledgePage);
		}
		return foundKnowledgePages;
	}

	/** Der Text muss eine GUID sein; sonst lehnt das Backend die Anfrage ab, statt mit Unsinn zu suchen. */
	private void requireGuid(String text, String name) {
		try {
			UUID.fromString(text);
		} catch (IllegalArgumentException illegalArgumentException) {
			throw new IllegalArgumentException(name + " ist keine GUID.");
		}
	}

	/** Nimmt einen Filter auf einen Key in die Abfrage, wenn der Key genannt ist. */
	private void addKeyFilterQuery(ModifiableSolrParams queryParams, String fieldName, String key) {
		if (key == null) {
			return;
		}
		Helper.requireValidKey(key);
		String keyFilterQuery = createTermFilterQuery(fieldName, key);
		queryParams.add(CommonParams.FQ, keyFilterQuery);
	}

	/**
	 * Die Felder des Kerns, die der Leser dieser Anfrage lesen darf: mit Anmeldung nach seinen Rechten, ohne Anmeldung
	 * nur die Felder, deren „Wer liest“ auf „jeder“ steht.
	 */
	private List<String> getReadableFieldNamesForCurrentUsers() {
		List<String> accessRoleKeys = List.of();
		boolean authenticated = currentUsersProvider.isAuthenticated();
		if (authenticated) {
			accessRoleKeys = currentUsersProvider.currentUsersAccessRoleKeys();
		}
		return solrDocumentFieldService.getReadableSolrFieldNames(solrCoreKey, accessRoleKeys);
	}

	/** Das ganze Dokument einer Seite, für das Backend selbst (mit allen Feldern, auch denen, die kein Leser bekommt). */
	private SolrDocument doGetSolrDocument(String knowledgePageId) {
		String idFieldName = knowledgeSolrFieldNames.getId();
		String idFilterQuery = createTermFilterQuery(idFieldName, knowledgePageId);
		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		queryParams.add(CommonParams.FQ, idFilterQuery);
		queryParams.set(CommonParams.ROWS, 1);
		SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
		if (foundSolrDocuments.isEmpty()) {
			throw createKnowledgePageNotFoundException(knowledgePageId);
		}
		return foundSolrDocuments.get(0);
	}

	private static EntityNotFoundException createKnowledgePageNotFoundException(String knowledgePageId) {
		return new EntityNotFoundException("Die Wissensseite " + knowledgePageId + " gibt es nicht.");
	}

	/**
	 * Ein Dokument für die Antwort: nur die genannten Felder, soweit das Dokument sie hat; Zeitpunkte als ISO-Text (UTC),
	 * Listen als Listen, alles andere unverändert.
	 */
	private static Map<String, Object> toClientDocument(SolrDocument solrDocument, List<String> readableFieldNames) {
		Map<String, Object> clientDocument = new LinkedHashMap<>();
		for (String readableFieldName : readableFieldNames) {
			Object fieldValue = solrDocument.getFieldValue(readableFieldName);
			if (fieldValue == null) {
				continue;
			}
			Object clientFieldValue = toClientFieldValue(fieldValue);
			clientDocument.put(readableFieldName, clientFieldValue);
		}
		return clientDocument;
	}

	private static Object toClientFieldValue(Object fieldValue) {
		if (fieldValue instanceof Date dateValue) {
			Instant instantValue = dateValue.toInstant();
			return instantValue.toString();
		}
		if (fieldValue instanceof Collection<?> fieldValues) {
			List<Object> clientFieldValues = new ArrayList<>();
			for (Object singleFieldValue : fieldValues) {
				Object clientSingleFieldValue = toClientFieldValue(singleFieldValue);
				clientFieldValues.add(clientSingleFieldValue);
			}
			return clientFieldValues;
		}
		return fieldValue;
	}

	private static String readText(SolrDocument solrDocument, String fieldName) {
		Object fieldValue = solrDocument.getFirstValue(fieldName);
		if (fieldValue == null) {
			return null;
		}
		return fieldValue.toString();
	}

	/** Die Werte eines mehrwertigen Feldes, leer, wenn das Dokument das Feld nicht hat. */
	private static List<String> readTexts(SolrDocument solrDocument, String fieldName) {
		Collection<Object> fieldValues = solrDocument.getFieldValues(fieldName);
		List<String> texts = new ArrayList<>();
		if (fieldValues == null) {
			return texts;
		}
		for (Object fieldValue : fieldValues) {
			String text = fieldValue.toString();
			texts.add(text);
		}
		return texts;
	}

	/** Der Wert eines Textfeldes aus einer Feld-Map, {@code null}, wenn es keinen hat. */
	private static String readText(Map<String, Object> fieldValues, String fieldName) {
		Object fieldValue = fieldValues.get(fieldName);
		if (fieldValue == null) {
			return null;
		}
		return fieldValue.toString();
	}

	/** Die Werte eines mehrwertigen Feldes aus einer Feld-Map, leer, wenn es keinen hat. */
	private static List<String> readTexts(Map<String, Object> fieldValues, String fieldName) {
		Object fieldValue = fieldValues.get(fieldName);
		List<String> texts = new ArrayList<>();
		if (fieldValue instanceof Collection<?> singleFieldValues) {
			for (Object singleFieldValue : singleFieldValues) {
				String text = singleFieldValue.toString();
				texts.add(text);
			}
		} else if (fieldValue != null) {
			String text = fieldValue.toString();
			texts.add(text);
		}
		return texts;
	}

	/**
	 * Filter „Feld hat genau diesen Wert“ über den term-Parser: Der Wert geht wörtlich hinein, ohne Escaping und ohne dass
	 * er als Abfrage gelesen wird. So kann kein Wert die Filter aushebeln.
	 */
	private static String createTermFilterQuery(String fieldName, String value) {
		return "{!term f=" + fieldName + "}" + value;
	}
}
