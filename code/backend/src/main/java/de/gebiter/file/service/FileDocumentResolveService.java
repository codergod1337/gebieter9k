package de.gebiter.file.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.params.CommonParams;
import org.apache.solr.common.params.ModifiableSolrParams;
import org.springframework.stereotype.Service;

import de.gebiter.file.FileConfig;
import de.gebiter.file.FileSolrFieldNames;
import de.gebiter.file.dto.FileAnalysisStatusValueSet;
import de.gebiter.file.dto.FileStatusValueSet;
import de.gebiter.file.dto.FileDocumentBackendFacts;
import de.gebiter.file.dto.FileDocumentForClient;
import de.gebiter.file.dto.FileDocumentPage;
import de.gebiter.file.dto.FileDocumentZipSource;
import de.gebiter.file.dto.FileSolrFieldNameSet;
import de.gebiter.security.CurrentUsersProvider;
import de.gebiter.solr.SolrConfig;
import de.gebiter.solr.service.SolrDocumentFieldService;
import de.gebiter.solr.service.SolrDocumentService;
import de.gebiter.status.model.Visibility;
import de.gebiter.util.Helper;
import jakarta.persistence.EntityNotFoundException;

/**
 * Lesen im Solr-Kern der Dateien, nach dem Wording des Konzepts „Auflösen“: exakte Sollwerte, Ergebnis ein Dokument, eine
 * Liste oder nichts. Suchen (Freitext) kommt später in einen eigenen Service.
 * <p>
 * Jede Abfrage für einen User trägt fest die Lesegrenze, die kein Aufrufer weglassen kann
 * ({@link #createReadFilterQueriesForCurrentUsers()}, Konzept {@code docu/konzept-lesezugriff.md}): {@code status} ist
 * ACTIVE; ADMIN und FILE_MANAGER sehen damit jede Datei. Alle anderen brauchen dazu eine Leserolle der FileClass in
 * {@code readerAccessRoleKeys} und einen der Wege Autor, Sichtbarkeit für Angemeldete oder alle, Freund des Autors,
 * Bild in einer eigenen Galerie oder in einer Galerie, in die er hochladen darf. Zurück kommen nur die Felder, die er
 * lesen darf. „Gibt es
 * nicht“ und „darfst du nicht“ sehen gleich aus. Ohne Leseprüfung laufen nur der Existenzcheck (ja oder nein), das Zählen
 * für die Grenze und die Fakten fürs Backend vor Ändern und Löschen; die prüfen ihre Rechte selbst.
 * <p>
 * Ein Besucher ohne Anmeldung (Nutzer 2026-11-29: „die fileclass sollte auch anonym lesen dürfen“) läuft durch dieselbe
 * Lesegrenze: Er bekommt genau die Dateien, deren FileClass „jeder, auch ohne Anmeldung“ lesen darf
 * ({@code readerAccessRoleKeys} enthält {@code gebiter.solr.reader-any-key}) UND die für alle sichtbar sind
 * ({@code visibility} = {@code ANY}), und davon die Felder, deren „Wer liest“ auf „jeder“ steht. Erreichbar ist das nur
 * über den {@code FileDocumentShareController}.
 */
@Service
public class FileDocumentResolveService {

	private final SolrDocumentService solrDocumentService;

	private final SolrDocumentFieldService solrDocumentFieldService;

	private final CurrentUsersProvider currentUsersProvider;

	private final FileDocumentAccessService fileDocumentAccessService;

	private final FileConfig fileConfig;

	private final FileSolrFieldNames fileSolrFieldNames;

	private final SolrConfig solrConfig;

	public FileDocumentResolveService(SolrDocumentService solrDocumentService,
			SolrDocumentFieldService solrDocumentFieldService, CurrentUsersProvider currentUsersProvider,
			FileDocumentAccessService fileDocumentAccessService, FileConfig fileConfig,
			FileSolrFieldNames fileSolrFieldNames, SolrConfig solrConfig) {
		this.solrDocumentService = solrDocumentService;
		this.solrDocumentFieldService = solrDocumentFieldService;
		this.currentUsersProvider = currentUsersProvider;
		this.fileDocumentAccessService = fileDocumentAccessService;
		this.fileConfig = fileConfig;
		this.fileSolrFieldNames = fileSolrFieldNames;
		this.solrConfig = solrConfig;
	}

	/** READ: Die Werte des Auswertungs-Stands (Stammdaten des Frontends). */
	public FileAnalysisStatusValueSet getFileAnalysisStatusValueSet() {
		String pendingStatus = fileConfig.analysisStatusPending();
		String doneStatus = fileConfig.analysisStatusDone();
		String failedStatus = fileConfig.analysisStatusFailed();
		return new FileAnalysisStatusValueSet(pendingStatus, doneStatus, failedStatus);
	}

	/** READ: Die Werte des Status einer Datei (Stammdaten des Frontends). */
	public FileStatusValueSet getFileStatusValueSet() {
		String activeStatus = fileConfig.statusActive();
		String deactivatedStatus = fileConfig.statusDeactivated();
		String archivedStatus = fileConfig.statusArchived();
		String deletedStatus = fileConfig.statusDeleted();
		return new FileStatusValueSet(activeStatus, deactivatedStatus, archivedStatus, deletedStatus);
	}

	/** READ: Die Namen der Felder des Kerns, mit denen das Frontend rechnet (Stammdaten). */
	public FileSolrFieldNameSet getFileSolrFieldNameSet() {
		return fileSolrFieldNames.toFileSolrFieldNameSet();
	}

	/**
	 * READ: Die Seite einer Datei: das Dokument, wie der User es lesen darf, und ob er es ändern darf (nur Anzeige, geprüft
	 * wird beim Ändern erneut). Ändern geht nur bei aktiven Dateien; deaktivierte und archivierte sind lesbar, aber
	 * gesperrt.
	 *
	 * @throws EntityNotFoundException wenn es die Datei nicht gibt, sie gelöscht ist oder er sie nicht lesen darf
	 */
	public FileDocumentForClient getFileDocumentForClient(String id) {
		Map<String, Object> readableDocument = resolveFileDocumentById(id);
		if (readableDocument == null) {
			throw new EntityNotFoundException("Die Datei gibt es nicht.");
		}
		String activeStatus = fileConfig.statusActive();
		FileDocumentBackendFacts fileDocumentBackendFacts = resolveFileDocumentBackendFactsByStatus(id, activeStatus);
		boolean changeable = false;
		boolean manageable = false;
		boolean deletable = false;
		if (fileDocumentBackendFacts != null) {
			changeable = fileDocumentAccessService.isChangeableByCurrentUsers(fileDocumentBackendFacts);
			manageable = fileDocumentAccessService.isManageableByCurrentUsers(fileDocumentBackendFacts);
			deletable = fileDocumentAccessService.isDeletableByCurrentUsers(fileDocumentBackendFacts);
		}
		return new FileDocumentForClient(readableDocument, changeable, manageable, deletable);
	}

	/** READ: Gibt es ein Dokument mit dieser id, egal mit welchem Status? Ohne Rechteprüfung, nur ja oder nein. */
	public boolean existsFileDocument(String id) {
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		List<String> filterQueries = List.of(idFilterQuery);
		String solrCoreKey = fileConfig.solrCoreKey();
		long matchingDocumentCount = solrDocumentService.countSolrDocuments(solrCoreKey, filterQueries);
		return matchingDocumentCount > 0;
	}

	/**
	 * READ: Das Dokument mit dieser id, so wie der Leser dieser Anfrage es lesen darf (ein angemeldeter User nach seinen
	 * Rechten, ein Besucher ohne Anmeldung nur, was jeder lesen darf). {@code null}, wenn es das Dokument nicht gibt, es
	 * gelöscht ist oder er es nicht lesen darf.
	 */
	public Map<String, Object> resolveFileDocumentById(String id) {
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		List<String> conditionFilterQueries = List.of(idFilterQuery);
		String uploadedAtFieldName = fileSolrFieldNames.uploadedAt();
		String newestFirstSort = uploadedAtFieldName + " desc";
		Map<String, String> noReferencedQueryParams = Map.of();
		FileDocumentPage foundPage = doResolveReadableFileDocuments(conditionFilterQueries, noReferencedQueryParams, 0, 1,
				newestFirstSort);
		List<Map<String, Object>> foundDocuments = foundPage.documents();
		if (foundDocuments.isEmpty()) {
			return null;
		}
		return foundDocuments.get(0);
	}

	/**
	 * READ: Auflösen nach Sollwerten, z. B. alle Dateien einer FileClass: je Feld genau ein Wert, alle Felder müssen passen.
	 * Neueste zuerst, seitenweise ({@code gebiter.file.resolve-page-size}).
	 *
	 * @throws IllegalArgumentException ohne Bedingung, mit negativer Seite oder mit einem Feld, nach dem der User nicht
	 *         auflösen darf (lesbar und indexiert)
	 */
	public FileDocumentPage resolveFileDocuments(Map<String, String> exactValueByFieldName, int page) {
		if (exactValueByFieldName == null || exactValueByFieldName.isEmpty()) {
			throw new IllegalArgumentException("Auflösen braucht mindestens eine Bedingung.");
		}
		if (page < 0) {
			throw new IllegalArgumentException("page darf nicht negativ sein.");
		}
		List<String> currentUsersAccessRoleKeys = currentUsersProvider.currentUsersAccessRoleKeys();
		String solrCoreKey = fileConfig.solrCoreKey();
		Set<String> resolvableFieldNames = solrDocumentFieldService.getResolvableSolrFieldNames(solrCoreKey,
				currentUsersAccessRoleKeys);
		List<String> conditionFilterQueries = new ArrayList<>();
		for (Map.Entry<String, String> exactValueEntry : exactValueByFieldName.entrySet()) {
			String fieldName = exactValueEntry.getKey();
			String exactValue = exactValueEntry.getValue();
			boolean resolvable = resolvableFieldNames.contains(fieldName);
			if (!resolvable) {
				throw new IllegalArgumentException("Nach dem Feld " + fieldName + " lässt sich nicht auflösen.");
			}
			Helper.requireNotBlank(exactValue, fieldName);
			String conditionFilterQuery = createTermFilterQuery(fieldName, exactValue);
			conditionFilterQueries.add(conditionFilterQuery);
		}
		int pageSize = fileConfig.resolvePageSize();
		int start = page * pageSize;
		String uploadedAtFieldName = fileSolrFieldNames.uploadedAt();
		String newestFirstSort = uploadedAtFieldName + " desc";
		Map<String, String> noReferencedQueryParams = Map.of();
		return doResolveReadableFileDocuments(conditionFilterQueries, noReferencedQueryParams, start, pageSize,
				newestFirstSort);
	}

	/**
	 * READ: Die Dateien einer Galerie, die der User lesen darf (derselbe Lesefilter wie überall), in der Reihenfolge der
	 * Galerie: nach Platz, bei gleichem Platz nach Upload. Seitenweise ab 0.
	 * <p>
	 * Mit {@code tags} nur die Dateien, die mindestens einen dieser Tags tragen (Filter nach Hashtags in der Galerie,
	 * Nutzer 2026-11-20). Beispiel: {@code ["strand", "safari"]} liefert jedes Bild mit {@code #strand} oder
	 * {@code #safari}. Eine leere Liste filtert nicht. Die Tags müssen schon in ihrer einheitlichen Form stehen
	 * ({@link Helper#normalizeTag(String)}), das macht der Aufrufer.
	 *
	 * @throws IllegalArgumentException ohne Galerie, ohne Liste der Tags, mit negativer Seite oder Seitengröße unter 1
	 */
	public FileDocumentPage resolveFileDocumentsOfGallery(Long galleryId, List<String> tags, int page, int pageSize) {
		Helper.requireNotNull(galleryId, "galleryId");
		Helper.requireNotNull(tags, "tags");
		if (page < 0 || pageSize < 1) {
			throw new IllegalArgumentException("page darf nicht negativ und pageSize nicht kleiner als 1 sein.");
		}
		String galleryFilterQuery = createGalleryFilterQuery(galleryId);
		List<String> conditionFilterQueries = new ArrayList<>();
		conditionFilterQueries.add(galleryFilterQuery);
		Map<String, String> tagFilterQueryParams = createTagFilterQueryParams(tags);
		if (!tagFilterQueryParams.isEmpty()) {
			Set<String> tagFilterQueryParamNames = tagFilterQueryParams.keySet();
			String anyTagFilterQuery = createAnyOfReferencedFilterQuery(tagFilterQueryParamNames);
			conditionFilterQueries.add(anyTagFilterQuery);
		}
		String galleryOrderSort = createGalleryOrderSort();
		int start = page * pageSize;
		return doResolveReadableFileDocuments(conditionFilterQueries, tagFilterQueryParams, start, pageSize,
				galleryOrderSort);
	}

	/**
	 * READ: Wann zuletzt eine Datei in die Galerie hochgeladen wurde, unter den Dateien, die der User lesen darf
	 * (derselbe Lesefilter wie überall). Für die Liste der Galerien (Nutzer 2026-11-20: „wann das letzte“). Eine Abfrage
	 * mit einer Zeile, die neueste zuerst.
	 *
	 * @return der Zeitpunkt des neuesten Uploads; {@code null}, wenn der User in der Galerie keine Datei lesen darf, sie
	 *         leer ist oder er das Feld {@code uploadedAt} nicht lesen darf
	 * @throws IllegalArgumentException ohne Galerie
	 */
	public Instant resolveLastUploadedAtOfGallery(Long galleryId) {
		Helper.requireNotNull(galleryId, "galleryId");
		String galleryFilterQuery = createGalleryFilterQuery(galleryId);
		List<String> conditionFilterQueries = List.of(galleryFilterQuery);
		Map<String, String> noReferencedQueryParams = Map.of();
		String uploadedAtFieldName = fileSolrFieldNames.uploadedAt();
		String newestFirstSort = uploadedAtFieldName + " desc";
		int firstRow = 0;
		int oneRow = 1;
		FileDocumentPage newestFilePage = doResolveReadableFileDocuments(conditionFilterQueries,
				noReferencedQueryParams, firstRow, oneRow, newestFirstSort);
		List<Map<String, Object>> newestFiles = newestFilePage.documents();
		if (newestFiles.isEmpty()) {
			return null;
		}
		Map<String, Object> newestFile = newestFiles.get(0);
		Object rawUploadedAt = newestFile.get(uploadedAtFieldName);
		if (rawUploadedAt == null) {
			return null;
		}
		String uploadedAtText = rawUploadedAt.toString();
		return Instant.parse(uploadedAtText);
	}

	/**
	 * READ: Die Tags der Dateien einer Galerie, die der User lesen darf (derselbe Lesefilter wie überall), je mit der
	 * Zahl dieser Dateien, häufigste zuerst, höchstens {@code maxTagCount}. Für die Schalter über den Kacheln einer
	 * Galerie (Filter nach Hashtags, Nutzer 2026-11-20). Eine Facette in Solr über die ganze Galerie, nicht nur über
	 * eine Seite; es werden keine Dokumente geladen. Darf der User das Feld {@code tags} nicht lesen, eine leere Map.
	 *
	 * @return Tag → Zahl der lesbaren Dateien der Galerie mit diesem Tag
	 * @throws IllegalArgumentException ohne Galerie oder mit {@code maxTagCount} unter 1
	 */
	public Map<String, Long> resolveTagFileCountsOfGallery(Long galleryId, int maxTagCount) {
		Helper.requireNotNull(galleryId, "galleryId");
		if (maxTagCount < 1) {
			throw new IllegalArgumentException("maxTagCount darf nicht kleiner als 1 sein.");
		}
		List<String> currentUsersAccessRoleKeys = currentUsersProvider.currentUsersAccessRoleKeys();
		String solrCoreKey = fileConfig.solrCoreKey();
		List<String> readableFieldNames = solrDocumentFieldService.getReadableSolrFieldNames(solrCoreKey,
				currentUsersAccessRoleKeys);
		String tagsFieldName = fileSolrFieldNames.tags();
		boolean tagsReadable = readableFieldNames.contains(tagsFieldName);
		if (currentUsersAccessRoleKeys.isEmpty() || !tagsReadable) {
			return new LinkedHashMap<>();
		}
		String galleryFilterQuery = createGalleryFilterQuery(galleryId);
		List<String> readFilterQueries = createReadFilterQueriesForCurrentUsers();
		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		queryParams.add(CommonParams.FQ, galleryFilterQuery);
		for (String readFilterQuery : readFilterQueries) {
			queryParams.add(CommonParams.FQ, readFilterQuery);
		}
		return solrDocumentService.countSolrFieldValues(solrCoreKey, queryParams, tagsFieldName, maxTagCount);
	}

	/**
	 * READ (Backend): Die ids aller aktiven Dateien einer Galerie in ihrer Reihenfolge, ohne Lesefilter. Für Vorgänge des
	 * Besitzers (Sichtbarkeit übertragen, sortieren, Galerie löschen); die Rechte prüft der Aufrufer.
	 */
	public List<String> resolveActiveFileDocumentIdsOfGallery(Long galleryId) {
		Map<String, Long> listingPositionsByFileDocumentId = resolveActiveFileDocumentListingPositionsOfGallery(
				galleryId);
		Set<String> fileDocumentIds = listingPositionsByFileDocumentId.keySet();
		return new ArrayList<>(fileDocumentIds);
	}

	/**
	 * READ (Backend): Je aktiver Datei einer Galerie ihr gespeicherter Platz ({@code galleryListingPosition}), in der
	 * Reihenfolge der Galerie (nach Platz, bei gleichem Platz nach Upload), ohne Lesefilter. Damit prüft der
	 * {@code GalleryService}, ob die Plätze lückenlos 1 bis n sind. Eine Datei ohne Platz hat den Wert {@code null}. Nur
	 * die ids und der Platz werden gelesen, keine weiteren Felder; die Rechte prüft der Aufrufer.
	 *
	 * @return id der Datei → gespeicherter Platz; die Einträge stehen in der Reihenfolge der Galerie
	 */
	public Map<String, Long> resolveActiveFileDocumentListingPositionsOfGallery(Long galleryId) {
		Helper.requireNotNull(galleryId, "galleryId");
		String galleryFilterQuery = createGalleryFilterQuery(galleryId);
		String statusFieldName = fileSolrFieldNames.status();
		String activeStatus = fileConfig.statusActive();
		String activeFilterQuery = createTermFilterQuery(statusFieldName, activeStatus);
		String idFieldName = fileSolrFieldNames.id();
		String galleryListingPositionFieldName = fileSolrFieldNames.galleryListingPosition();
		String fieldList = idFieldName + "," + galleryListingPositionFieldName;
		String galleryOrderSort = createGalleryOrderSort();
		String solrCoreKey = fileConfig.solrCoreKey();
		int batchSize = fileConfig.resolvePageSize();
		// LinkedHashMap: behält die Reihenfolge, in der Solr die Dateien liefert
		Map<String, Long> listingPositionsByFileDocumentId = new LinkedHashMap<>();
		long foundCount = Long.MAX_VALUE;
		int start = 0;
		while (start < foundCount) {
			ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
			queryParams.add(CommonParams.FQ, galleryFilterQuery);
			queryParams.add(CommonParams.FQ, activeFilterQuery);
			queryParams.set(CommonParams.FL, fieldList);
			queryParams.set(CommonParams.SORT, galleryOrderSort);
			queryParams.set(CommonParams.START, start);
			queryParams.set(CommonParams.ROWS, batchSize);
			SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
			foundCount = foundSolrDocuments.getNumFound();
			if (foundSolrDocuments.isEmpty()) {
				break;
			}
			for (SolrDocument foundSolrDocument : foundSolrDocuments) {
				String fileDocumentId = readText(foundSolrDocument, idFieldName);
				Long listingPosition = readLong(foundSolrDocument, galleryListingPositionFieldName);
				listingPositionsByFileDocumentId.put(fileDocumentId, listingPosition);
			}
			start = start + foundSolrDocuments.size();
		}
		return listingPositionsByFileDocumentId;
	}

	/**
	 * READ (Backend): Die ids der nicht gelöschten Dateien, deren Auswertung noch offen ist (PENDING), obwohl sie vor
	 * {@code uploadedBefore} hochgeladen wurden; die älteste zuerst, ohne Lesefilter. Für den täglichen Lauf des
	 * {@code FileAnalysisService}, der hängende Auswertungen ein zweites Mal versucht. Beispiel: Der Lauf um 05:00 fragt
	 * nach allem vor 00:00; ein Bild von gestern 14:10, das noch auf PENDING steht, kommt zurück, ein Upload von 03:00
	 * nicht.
	 */
	public List<String> resolvePendingFileDocumentIdsUploadedBefore(Instant uploadedBefore) {
		Helper.requireNotNull(uploadedBefore, "uploadedBefore");
		String analysisStatusFieldName = fileSolrFieldNames.analysisStatus();
		String pendingStatus = fileConfig.analysisStatusPending();
		String pendingFilterQuery = createTermFilterQuery(analysisStatusFieldName, pendingStatus);
		String activeStatus = fileConfig.statusActive();
		String deactivatedStatus = fileConfig.statusDeactivated();
		String archivedStatus = fileConfig.statusArchived();
		String statusFieldName = fileSolrFieldNames.status();
		List<String> notDeletedStatuses = List.of(activeStatus, deactivatedStatus, archivedStatus);
		String notDeletedFilterQuery = createTermsFilterQuery(statusFieldName, notDeletedStatuses);
		// Bereich „bis ausschließlich“: Solr liest den Zeitpunkt als ISO-Text in UTC, auf Sekunden genau reicht
		String uploadedAtFieldName = fileSolrFieldNames.uploadedAt();
		Instant uploadedBeforeSecond = uploadedBefore.truncatedTo(ChronoUnit.SECONDS);
		String uploadedBeforeText = uploadedBeforeSecond.toString();
		String uploadedBeforeFilterQuery = uploadedAtFieldName + ":[* TO " + uploadedBeforeText + "}";
		String idFieldName = fileSolrFieldNames.id();
		String oldestFirstSort = uploadedAtFieldName + " asc";
		String solrCoreKey = fileConfig.solrCoreKey();
		int batchSize = fileConfig.resolvePageSize();
		List<String> pendingFileDocumentIds = new ArrayList<>();
		long foundCount = Long.MAX_VALUE;
		int start = 0;
		while (start < foundCount) {
			ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
			queryParams.add(CommonParams.FQ, pendingFilterQuery);
			queryParams.add(CommonParams.FQ, notDeletedFilterQuery);
			queryParams.add(CommonParams.FQ, uploadedBeforeFilterQuery);
			queryParams.set(CommonParams.FL, idFieldName);
			queryParams.set(CommonParams.SORT, oldestFirstSort);
			queryParams.set(CommonParams.START, start);
			queryParams.set(CommonParams.ROWS, batchSize);
			SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
			foundCount = foundSolrDocuments.getNumFound();
			if (foundSolrDocuments.isEmpty()) {
				break;
			}
			for (SolrDocument foundSolrDocument : foundSolrDocuments) {
				String pendingFileDocumentId = readText(foundSolrDocument, idFieldName);
				pendingFileDocumentIds.add(pendingFileDocumentId);
			}
			start = start + foundSolrDocuments.size();
		}
		return pendingFileDocumentIds;
	}

	/**
	 * READ: Die Fakten fürs Ausliefern (Viewer, Download), nur wenn der Leser dieser Anfrage die Datei lesen darf (ein
	 * angemeldeter User nach seinen Rechten, ein Besucher ohne Anmeldung nur, was jeder lesen darf) und sie nicht gelöscht
	 * ist. Sonst {@code null}: „gibt es nicht“ und „darfst du nicht“ sehen gleich aus.
	 */
	public FileDocumentBackendFacts resolveReadableFileDocumentBackendFacts(String id) {
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		List<String> readFilterQueries = createReadFilterQueriesForCurrentUsers();
		List<String> filterQueries = new ArrayList<>(readFilterQueries);
		filterQueries.add(idFilterQuery);
		return doResolveFileDocumentBackendFacts(filterQueries);
	}

	/**
	 * READ: Die Fakten fürs Ändern und Löschen, ohne Leseprüfung: Wer was darf, prüft der aufrufende Vorgang selbst (eigene
	 * Datei mit Schreibrolle, File-Manager, Admin). {@code null}, wenn es keine Datei mit dieser id und diesem Status gibt.
	 */
	public FileDocumentBackendFacts resolveFileDocumentBackendFactsByStatus(String id, String status) {
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		String statusFilterQuery = createStatusFilterQuery(status);
		List<String> filterQueries = List.of(idFilterQuery, statusFilterQuery);
		return doResolveFileDocumentBackendFacts(filterQueries);
	}

	/**
	 * READ: Die Fakten einer Datei in jedem Status (aktiv oder weich gelöscht), ohne Leseprüfung. Für den Hintergrund-Thread,
	 * der eine Datei aus dem Upload-Puffer auf den SFTP bringt und auswertet: Er läuft ohne User. {@code null} ohne Datei.
	 */
	public FileDocumentBackendFacts resolveFileDocumentBackendFacts(String id) {
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		List<String> filterQueries = List.of(idFilterQuery);
		return doResolveFileDocumentBackendFacts(filterQueries);
	}

	/** READ: Wie viele aktive Dateien hat dieser User hochgeladen? Für die Grenze je User, ohne Leseprüfung. */
	public long countActiveFileDocumentsOfAuthor(UUID authorUsersGuid) {
		Helper.requireNotNull(authorUsersGuid, "authorUsersGuid");
		String authorUsersGuidText = authorUsersGuid.toString();
		String authorUsersGuidFieldName = fileSolrFieldNames.authorUsersGuid();
		String authorFilterQuery = createTermFilterQuery(authorUsersGuidFieldName, authorUsersGuidText);
		String activeStatus = fileConfig.statusActive();
		String activeStatusFilterQuery = createStatusFilterQuery(activeStatus);
		List<String> filterQueries = List.of(authorFilterQuery, activeStatusFilterQuery);
		String solrCoreKey = fileConfig.solrCoreKey();
		return solrDocumentService.countSolrDocuments(solrCoreKey, filterQueries);
	}

	/**
	 * READ (Backend): In wie vielen aktiven Dateien steht der Hash dieser Galerie-Freigabe ({@code galleryShareTokenHashes})?
	 * Ohne Lesefilter, für die Kontrolle einer Freigabe: Die Zahl muss zu der passen, die die Freigabe in Postgres
	 * mitführt. Die Rechte prüft der Aufrufer (der {@code GalleryShareService}, nur für den Besitzer der Galerie).
	 *
	 * @param galleryShareTokenHash der SHA-256 des Tokens der Freigabe als Hex-Text
	 */
	public long countActiveFileDocumentsWithGalleryShareTokenHash(String galleryShareTokenHash) {
		String checkedGalleryShareTokenHash = Helper.requireSha256Hex(galleryShareTokenHash);
		String galleryShareTokenHashesFieldName = fileSolrFieldNames.galleryShareTokenHashes();
		String galleryShareFilterQuery = createTermFilterQuery(galleryShareTokenHashesFieldName,
				checkedGalleryShareTokenHash);
		String activeStatus = fileConfig.statusActive();
		String activeStatusFilterQuery = createStatusFilterQuery(activeStatus);
		List<String> filterQueries = List.of(galleryShareFilterQuery, activeStatusFilterQuery);
		String solrCoreKey = fileConfig.solrCoreKey();
		return solrDocumentService.countSolrDocuments(solrCoreKey, filterQueries);
	}

	/**
	 * READ (Backend): Die ids ALLER Dateien, in denen der Hash dieser Galerie-Freigabe steht
	 * ({@code galleryShareTokenHashes}), in jedem Status, auch weich gelöschte, ohne Lesefilter. Für das Löschen einer
	 * Freigabe: Der Hash muss aus jedem Dokument heraus, das ihn trägt. Die Rechte prüft der Aufrufer (der
	 * {@code GalleryShareService}, nur für den Besitzer der Galerie).
	 *
	 * @param galleryShareTokenHash der SHA-256 des Tokens der Freigabe als Hex-Text
	 */
	public List<String> resolveFileDocumentIdsWithGalleryShareTokenHash(String galleryShareTokenHash) {
		String checkedGalleryShareTokenHash = Helper.requireSha256Hex(galleryShareTokenHash);
		String galleryShareTokenHashesFieldName = fileSolrFieldNames.galleryShareTokenHashes();
		String galleryShareFilterQuery = createTermFilterQuery(galleryShareTokenHashesFieldName,
				checkedGalleryShareTokenHash);
		String idFieldName = fileSolrFieldNames.id();
		// feste Reihenfolge: So lässt das Lesen in Blöcken keine Datei aus und liefert keine doppelt
		String idSort = idFieldName + " asc";
		String solrCoreKey = fileConfig.solrCoreKey();
		int batchSize = fileConfig.resolvePageSize();
		List<String> sharedFileDocumentIds = new ArrayList<>();
		long foundCount = Long.MAX_VALUE;
		int start = 0;
		while (start < foundCount) {
			ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
			queryParams.add(CommonParams.FQ, galleryShareFilterQuery);
			queryParams.set(CommonParams.FL, idFieldName);
			queryParams.set(CommonParams.SORT, idSort);
			queryParams.set(CommonParams.START, start);
			queryParams.set(CommonParams.ROWS, batchSize);
			SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
			foundCount = foundSolrDocuments.getNumFound();
			if (foundSolrDocuments.isEmpty()) {
				break;
			}
			for (SolrDocument foundSolrDocument : foundSolrDocuments) {
				String sharedFileDocumentId = readText(foundSolrDocument, idFieldName);
				sharedFileDocumentIds.add(sharedFileDocumentId);
			}
			start = start + foundSolrDocuments.size();
		}
		return sharedFileDocumentIds;
	}

	/**
	 * READ (Besucher einer Galerie-Freigabe): Eine Seite der Bilder, die diese Freigabe zeigt, in der Reihenfolge der
	 * Galerie. Ohne angemeldeten User und ohne dessen Lesefilter: Die Lesegrenze ist hier allein die Freigabe
	 * ({@link #createGalleryShareFilterQueries}). Dass sie gilt, hat der Aufrufer geprüft (der
	 * {@code GalleryShareVisitorService}).
	 * <p>
	 * Felder: Ein Besucher ohne Anmeldung bekommt nur {@code visitorFieldNames}. Schaut ein angemeldeter User über den
	 * Link, bekommt er die Felder, die er nach seinen Rechten ohnehin lesen darf (der Admin also alle).
	 *
	 * @param galleryId die Galerie der Freigabe, aus Postgres, nie vom Besucher
	 * @param galleryShareTokenHash der SHA-256 des Tokens der Freigabe als Hex-Text
	 * @param visitorFieldNames die Felder für einen Besucher ohne Anmeldung
	 */
	public FileDocumentPage resolveFileDocumentsOfGalleryShare(Long galleryId, String galleryShareTokenHash, int page,
			int pageSize, List<String> visitorFieldNames) {
		Helper.requireNotNull(visitorFieldNames, "visitorFieldNames");
		if (page < 0) {
			throw new IllegalArgumentException("page darf nicht negativ sein.");
		}
		List<String> galleryShareFilterQueries = createGalleryShareFilterQueries(galleryId, galleryShareTokenHash);
		String solrCoreKey = fileConfig.solrCoreKey();
		List<String> fieldNames = visitorFieldNames;
		boolean usersLoggedIn = currentUsersProvider.isAuthenticated();
		if (usersLoggedIn) {
			List<String> currentUsersAccessRoleKeys = currentUsersProvider.currentUsersAccessRoleKeys();
			List<String> readableFieldNames = solrDocumentFieldService.getReadableSolrFieldNames(solrCoreKey,
					currentUsersAccessRoleKeys);
			if (!readableFieldNames.isEmpty()) {
				fieldNames = readableFieldNames;
			}
		}
		if (fieldNames.isEmpty()) {
			return new FileDocumentPage(List.of(), 0, page, pageSize);
		}
		String fieldList = String.join(",", fieldNames);
		String galleryOrderSort = createGalleryOrderSort();
		// als long gerechnet: Eine absurd große Seitenzahl eines Besuchers läuft so nicht über
		long startAsLong = (long) page * pageSize;
		if (startAsLong > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("Diese Seite gibt es nicht.");
		}
		int start = (int) startAsLong;

		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		for (String galleryShareFilterQuery : galleryShareFilterQueries) {
			queryParams.add(CommonParams.FQ, galleryShareFilterQuery);
		}
		queryParams.set(CommonParams.FL, fieldList);
		queryParams.set(CommonParams.SORT, galleryOrderSort);
		queryParams.set(CommonParams.START, start);
		queryParams.set(CommonParams.ROWS, pageSize);
		SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
		List<Map<String, Object>> clientDocuments = new ArrayList<>();
		for (SolrDocument foundSolrDocument : foundSolrDocuments) {
			Map<String, Object> clientDocument = toClientDocument(foundSolrDocument);
			clientDocuments.add(clientDocument);
		}
		long totalCount = foundSolrDocuments.getNumFound();
		return new FileDocumentPage(clientDocuments, totalCount, page, pageSize);
	}

	/**
	 * READ (Besucher einer Galerie-Freigabe): Die Fakten fürs Ausliefern EINES Bildes (Viewer, Download), nur wenn genau
	 * diese Freigabe es zeigt ({@link #createGalleryShareFilterQueries}). Sonst {@code null}: „gibt es nicht“ und „gehört
	 * nicht zu dieser Freigabe“ sehen gleich aus. Ohne angemeldeten User; dass die Freigabe gilt, hat der Aufrufer geprüft.
	 *
	 * @param id die id der Datei, wie der Besucher sie schickt; eine falsche Form ergibt {@code null}
	 */
	public FileDocumentBackendFacts resolveFileDocumentBackendFactsOfGalleryShare(String id, Long galleryId,
			String galleryShareTokenHash) {
		boolean idWellFormed = Helper.isSha256Hex(id);
		if (!idWellFormed) {
			return null;
		}
		String sha256Hex = Helper.requireSha256Hex(id);
		String idFilterQuery = createIdFilterQuery(sha256Hex);
		List<String> galleryShareFilterQueries = createGalleryShareFilterQueries(galleryId, galleryShareTokenHash);
		List<String> filterQueries = new ArrayList<>(galleryShareFilterQueries);
		filterQueries.add(idFilterQuery);
		return doResolveFileDocumentBackendFacts(filterQueries);
	}

	/**
	 * READ (Besucher einer Galerie-Freigabe): Was ein ZIP-Download braucht, je Bild id, Pfad, Name und Größe, in der
	 * Reihenfolge der Galerie. Nur Bilder, die genau diese Freigabe zeigt ({@link #createGalleryShareFilterQueries}).
	 * Gelesen wird in Blöcken und nur diese wenigen Felder: Auch bei vielen tausend Bildern bleibt es klein. Immer ALLE
	 * Bilder der Freigabe: Eine Auswahl sucht sich der Aufrufer daraus heraus. So geht nie eine lange Liste von ids als
	 * Filter an Solr (2000 ids wären zu lang für eine Adresse), und die Reihenfolge der Galerie bleibt erhalten.
	 */
	public List<FileDocumentZipSource> resolveFileDocumentZipSourcesOfGalleryShare(Long galleryId,
			String galleryShareTokenHash) {
		List<String> filterQueries = createGalleryShareFilterQueries(galleryId, galleryShareTokenHash);
		String idFieldName = fileSolrFieldNames.id();
		String sftpPathFieldName = fileSolrFieldNames.sftpPath();
		String fileNameFieldName = fileSolrFieldNames.fileName();
		String fileExtensionFieldName = fileSolrFieldNames.fileExtension();
		String fileSizeBytesFieldName = fileSolrFieldNames.fileSizeBytes();
		List<String> zipSourceFieldNames = List.of(idFieldName, sftpPathFieldName, fileNameFieldName,
				fileExtensionFieldName, fileSizeBytesFieldName);
		String fieldList = String.join(",", zipSourceFieldNames);
		// Reihenfolge der Galerie; die id am Ende macht sie eindeutig, damit das Lesen in Blöcken nichts auslässt
		String galleryOrderSort = createGalleryOrderSort() + "," + idFieldName + " asc";
		String solrCoreKey = fileConfig.solrCoreKey();
		int batchSize = fileConfig.resolvePageSize();
		List<FileDocumentZipSource> zipSources = new ArrayList<>();
		long foundCount = Long.MAX_VALUE;
		int start = 0;
		while (start < foundCount) {
			ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
			for (String filterQuery : filterQueries) {
				queryParams.add(CommonParams.FQ, filterQuery);
			}
			queryParams.set(CommonParams.FL, fieldList);
			queryParams.set(CommonParams.SORT, galleryOrderSort);
			queryParams.set(CommonParams.START, start);
			queryParams.set(CommonParams.ROWS, batchSize);
			SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
			foundCount = foundSolrDocuments.getNumFound();
			if (foundSolrDocuments.isEmpty()) {
				break;
			}
			for (SolrDocument foundSolrDocument : foundSolrDocuments) {
				String fileDocumentId = readText(foundSolrDocument, idFieldName);
				String sftpPath = readText(foundSolrDocument, sftpPathFieldName);
				String fileName = readText(foundSolrDocument, fileNameFieldName);
				String fileExtension = readText(foundSolrDocument, fileExtensionFieldName);
				Long storedFileSizeBytes = readLong(foundSolrDocument, fileSizeBytesFieldName);
				long fileSizeBytes = 0;
				if (storedFileSizeBytes != null) {
					fileSizeBytes = storedFileSizeBytes;
				}
				FileDocumentZipSource zipSource = new FileDocumentZipSource(fileDocumentId, sftpPath, fileName,
						fileExtension, fileSizeBytes);
				zipSources.add(zipSource);
			}
			start = start + foundSolrDocuments.size();
		}
		return zipSources;
	}

	/**
	 * Die Lesegrenze eines Besuchers einer Galerie-Freigabe, an genau dieser Stelle: Jeder Leseweg für Besucher nutzt sie.
	 * Ein Bild gehört nur dazu, wenn alle drei Bedingungen stimmen:
	 * <ul>
	 * <li>es trägt den Hash genau dieser Freigabe im Feld {@code galleryShareTokenHashes};</li>
	 * <li>es steht in der Galerie der Freigabe (die id kommt aus Postgres): Ein Hash, der an einem Bild hängen geblieben
	 * ist, das die Galerie verlassen hat, öffnet nichts;</li>
	 * <li>es ist aktiv: Gelöschte, deaktivierte und archivierte Bilder bekommt ein Besucher nie.</li>
	 * </ul>
	 * Die Leserollen der FileClass und die Sichtbarkeit gelten hier bewusst nicht: Die Freigabe ist ein eigener Weg, den
	 * der Besitzer der Galerie ausdrücklich geöffnet hat. Alle Werte gehen über den term-Parser hinein.
	 */
	private List<String> createGalleryShareFilterQueries(Long galleryId, String galleryShareTokenHash) {
		Helper.requireNotNull(galleryId, "galleryId");
		String checkedGalleryShareTokenHash = Helper.requireSha256Hex(galleryShareTokenHash);
		String galleryShareTokenHashesFieldName = fileSolrFieldNames.galleryShareTokenHashes();
		String galleryShareFilterQuery = createTermFilterQuery(galleryShareTokenHashesFieldName,
				checkedGalleryShareTokenHash);
		String galleryFilterQuery = createGalleryFilterQuery(galleryId);
		String activeStatus = fileConfig.statusActive();
		String activeStatusFilterQuery = createStatusFilterQuery(activeStatus);
		return List.of(galleryShareFilterQuery, galleryFilterQuery, activeStatusFilterQuery);
	}

	/** Der Filter auf die Dateien einer Galerie. */
	private String createGalleryFilterQuery(Long galleryId) {
		String galleryIdsFieldName = fileSolrFieldNames.galleryIds();
		String galleryIdText = String.valueOf(galleryId);
		return createTermFilterQuery(galleryIdsFieldName, galleryIdText);
	}

	/** Die Reihenfolge einer Galerie: nach Platz, bei gleichem Platz nach Upload. */
	private String createGalleryOrderSort() {
		String galleryListingPositionFieldName = fileSolrFieldNames.galleryListingPosition();
		String uploadedAtFieldName = fileSolrFieldNames.uploadedAt();
		return galleryListingPositionFieldName + " asc," + uploadedAtFieldName + " asc";
	}

	/**
	 * Der Kern jedes Auflösens für einen Leser (angemeldeter User oder Besucher ohne Anmeldung): die Bedingungen des
	 * Aufrufers plus die Lesegrenze, nur die Felder, die er lesen darf. {@code referencedQueryParams} sind Parameter der Abfrage, auf die eine Bedingung mit {@code $name}
	 * verweist (siehe {@link #createTagFilterQueryParams}); ohne solche eine leere Map.
	 */
	private FileDocumentPage doResolveReadableFileDocuments(List<String> conditionFilterQueries,
			Map<String, String> referencedQueryParams, int start, int rows, String sort) {
		int page = 0;
		if (rows > 0) {
			page = start / rows;
		}
		List<String> currentUsersAccessRoleKeys = getAccessRoleKeysOfCurrentUsers();
		String solrCoreKey = fileConfig.solrCoreKey();
		List<String> readableFieldNames = solrDocumentFieldService.getReadableSolrFieldNames(solrCoreKey,
				currentUsersAccessRoleKeys);
		if (readableFieldNames.isEmpty()) {
			return new FileDocumentPage(List.of(), 0, page, rows);
		}
		List<String> readFilterQueries = createReadFilterQueriesForCurrentUsers();

		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		for (String conditionFilterQuery : conditionFilterQueries) {
			queryParams.add(CommonParams.FQ, conditionFilterQuery);
		}
		for (String readFilterQuery : readFilterQueries) {
			queryParams.add(CommonParams.FQ, readFilterQuery);
		}
		for (Map.Entry<String, String> referencedQueryParam : referencedQueryParams.entrySet()) {
			String referencedParamName = referencedQueryParam.getKey();
			String referencedParamValue = referencedQueryParam.getValue();
			queryParams.set(referencedParamName, referencedParamValue);
		}
		String fieldList = String.join(",", readableFieldNames);
		queryParams.set(CommonParams.FL, fieldList);
		queryParams.set(CommonParams.SORT, sort);
		queryParams.set(CommonParams.START, start);
		queryParams.set(CommonParams.ROWS, rows);

		SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
		List<Map<String, Object>> clientDocuments = new ArrayList<>();
		for (SolrDocument foundSolrDocument : foundSolrDocuments) {
			Map<String, Object> clientDocument = toClientDocument(foundSolrDocument);
			clientDocuments.add(clientDocument);
		}
		long totalCount = foundSolrDocuments.getNumFound();
		return new FileDocumentPage(clientDocuments, totalCount, page, rows);
	}

	/** Die Fakten fürs Backend aus dem ersten Treffer der Filter, {@code null} ohne Treffer. */
	private FileDocumentBackendFacts doResolveFileDocumentBackendFacts(List<String> filterQueries) {
		String sftpPathFieldName = fileSolrFieldNames.sftpPath();
		String fileNameFieldName = fileSolrFieldNames.fileName();
		String fileExtensionFieldName = fileSolrFieldNames.fileExtension();
		String mimeTypeFieldName = fileSolrFieldNames.mimeType();
		String fileSizeBytesFieldName = fileSolrFieldNames.fileSizeBytes();
		String authorUsersGuidFieldName = fileSolrFieldNames.authorUsersGuid();
		String writerAccessRoleKeysFieldName = fileSolrFieldNames.writerAccessRoleKeys();
		String statusFieldName = fileSolrFieldNames.status();
		String analysisStatusFieldName = fileSolrFieldNames.analysisStatus();
		String editorUsersGuidsFieldName = fileSolrFieldNames.editorUsersGuids();
		String galleryIdsFieldName = fileSolrFieldNames.galleryIds();
		List<String> backendFieldNames = List.of(sftpPathFieldName, fileNameFieldName, fileExtensionFieldName,
				mimeTypeFieldName, fileSizeBytesFieldName, authorUsersGuidFieldName, writerAccessRoleKeysFieldName,
				statusFieldName, analysisStatusFieldName, editorUsersGuidsFieldName, galleryIdsFieldName);

		ModifiableSolrParams queryParams = solrDocumentService.createFilterOnlyQueryParams();
		for (String filterQuery : filterQueries) {
			queryParams.add(CommonParams.FQ, filterQuery);
		}
		String fieldList = String.join(",", backendFieldNames);
		queryParams.set(CommonParams.FL, fieldList);
		queryParams.set(CommonParams.ROWS, 1);
		String solrCoreKey = fileConfig.solrCoreKey();
		SolrDocumentList foundSolrDocuments = solrDocumentService.querySolrDocuments(solrCoreKey, queryParams);
		if (foundSolrDocuments.isEmpty()) {
			return null;
		}
		SolrDocument foundSolrDocument = foundSolrDocuments.get(0);
		String sftpPath = readText(foundSolrDocument, sftpPathFieldName);
		String fileName = readText(foundSolrDocument, fileNameFieldName);
		String fileExtension = readText(foundSolrDocument, fileExtensionFieldName);
		String mimeType = readText(foundSolrDocument, mimeTypeFieldName);
		Object rawFileSizeBytes = foundSolrDocument.getFieldValue(fileSizeBytesFieldName);
		long fileSizeBytes = 0;
		if (rawFileSizeBytes instanceof Number fileSizeBytesNumber) {
			fileSizeBytes = fileSizeBytesNumber.longValue();
		}
		String authorUsersGuid = readText(foundSolrDocument, authorUsersGuidFieldName);
		List<String> writerAccessRoleKeys = readTexts(foundSolrDocument, writerAccessRoleKeysFieldName);
		String status = readText(foundSolrDocument, statusFieldName);
		String analysisStatus = readText(foundSolrDocument, analysisStatusFieldName);
		List<String> editorUsersGuids = readTexts(foundSolrDocument, editorUsersGuidsFieldName);
		List<Long> galleryIds = readLongs(foundSolrDocument, galleryIdsFieldName);
		return new FileDocumentBackendFacts(sftpPath, fileName, fileExtension, mimeType, fileSizeBytes, authorUsersGuid,
				writerAccessRoleKeys, status, analysisStatus, editorUsersGuids, galleryIds);
	}

	private static String readText(SolrDocument solrDocument, String fieldName) {
		Object fieldValue = solrDocument.getFirstValue(fieldName);
		if (fieldValue == null) {
			return null;
		}
		return fieldValue.toString();
	}

	/** Der Wert eines Zahlenfeldes, {@code null}, wenn das Dokument das Feld nicht hat. */
	private static Long readLong(SolrDocument solrDocument, String fieldName) {
		Object fieldValue = solrDocument.getFirstValue(fieldName);
		if (fieldValue instanceof Number numberValue) {
			return numberValue.longValue();
		}
		return null;
	}

	/** Die Werte eines mehrwertigen Zahlenfeldes, leer, wenn das Dokument das Feld nicht hat. */
	private static List<Long> readLongs(SolrDocument solrDocument, String fieldName) {
		Collection<Object> fieldValues = solrDocument.getFieldValues(fieldName);
		List<Long> longValues = new ArrayList<>();
		if (fieldValues == null) {
			return longValues;
		}
		for (Object fieldValue : fieldValues) {
			if (fieldValue instanceof Number numberValue) {
				long longValue = numberValue.longValue();
				longValues.add(longValue);
			}
		}
		return longValues;
	}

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

	/** Ein Dokument für die Antwort: Zeitpunkte als ISO-Text (UTC), Listen als Listen, alles andere unverändert. */
	private Map<String, Object> toClientDocument(SolrDocument solrDocument) {
		Map<String, Object> clientDocument = new LinkedHashMap<>();
		for (String fieldName : solrDocument.getFieldNames()) {
			Object fieldValue = solrDocument.getFieldValue(fieldName);
			Object clientFieldValue = toClientFieldValue(fieldValue);
			clientDocument.put(fieldName, clientFieldValue);
		}
		return clientDocument;
	}

	private Object toClientFieldValue(Object fieldValue) {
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

	private String createIdFilterQuery(String sha256Hex) {
		String idFieldName = fileSolrFieldNames.id();
		return createTermFilterQuery(idFieldName, sha256Hex);
	}

	/** Filter „status hat diesen Wert“, z. B. nur aktive Dateien für Vorgänge, die etwas ändern. */
	private String createStatusFilterQuery(String status) {
		String statusFieldName = fileSolrFieldNames.status();
		return createTermFilterQuery(statusFieldName, status);
	}

	/**
	 * Die Rechte des Lesers dieser Anfrage: mit Anmeldung die aus seinem Token, ohne Anmeldung keine (ein Besucher
	 * bekommt nur, was jeder lesen darf).
	 */
	private List<String> getAccessRoleKeysOfCurrentUsers() {
		boolean authenticated = currentUsersProvider.isAuthenticated();
		if (!authenticated) {
			return List.of();
		}
		return currentUsersProvider.currentUsersAccessRoleKeys();
	}

	/**
	 * Die Lesegrenze des Lesers dieser Anfrage, an genau dieser Stelle: Jeder Leseweg nutzt sie. ADMIN und
	 * FILE_MANAGER sehen jede nicht gelöschte Datei, die Sichtbarkeit gilt für sie nicht. Alle anderen brauchen eine Leserolle der
	 * FileClass (die Obergrenze) und dazu einen der Wege aus {@link #createVisibilityFilterQuery()}. Alles kommt aus Token,
	 * Dokument und Hauptspeicher, ohne Postgres.
	 * <p>
	 * Als Leserolle zählt für jeden auch der feste Wert „jeder, auch ohne Anmeldung“
	 * ({@code gebiter.solr.reader-any-key}): Was ein Besucher lesen darf, darf ein angemeldeter User erst recht. Ein
	 * Besucher ohne Anmeldung hat nur diesen einen Wert und nur einen Weg: Die Datei ist für alle sichtbar
	 * ({@code visibility} = {@code ANY}). Beispiel: Ein Skript der FileClass {@code PROGRAMM} (dort darf jeder lesen)
	 * mit {@code visibility} {@code ANY} bekommt er; dasselbe Skript mit {@code visibility} {@code NONE} nicht, und ein
	 * Urlaubsfoto mit {@code visibility} {@code ANY} auch nicht, solange an seiner FileClass nur {@code USER} liest.
	 */
	private List<String> createReadFilterQueriesForCurrentUsers() {
		// Lesen dürfen User alles außer gelöscht (Nutzer 2026-11-09): aktiv, deaktiviert, archiviert
		String activeStatus = fileConfig.statusActive();
		String deactivatedStatus = fileConfig.statusDeactivated();
		String archivedStatus = fileConfig.statusArchived();
		String statusFieldName = fileSolrFieldNames.status();
		List<String> readableStatuses = List.of(activeStatus, deactivatedStatus, archivedStatus);
		String activeStatusFilterQuery = createTermsFilterQuery(statusFieldName, readableStatuses);
		boolean authenticated = currentUsersProvider.isAuthenticated();
		if (authenticated) {
			boolean fileManagerOrAdmin = fileDocumentAccessService.isCurrentUsersFileManagerOrAdmin();
			if (fileManagerOrAdmin) {
				return List.of(activeStatusFilterQuery);
			}
		}
		List<String> currentUsersAccessRoleKeys = getAccessRoleKeysOfCurrentUsers();
		String readerAnyKey = solrConfig.readerAnyKey();
		List<String> readerKeys = new ArrayList<>(currentUsersAccessRoleKeys);
		readerKeys.add(readerAnyKey);
		String readerFilterQuery = createReaderFilterQuery(readerKeys);
		String visibilityFilterQuery = createVisibleForAnyoneFilterQuery();
		if (authenticated) {
			visibilityFilterQuery = createVisibilityFilterQuery();
		}
		return List.of(activeStatusFilterQuery, readerFilterQuery, visibilityFilterQuery);
	}

	/** Filter „die Datei ist für alle sichtbar“ ({@code visibility} = {@code ANY}): der einzige Weg eines Besuchers ohne Anmeldung. */
	private String createVisibleForAnyoneFilterQuery() {
		String visibilityFieldName = fileSolrFieldNames.visibility();
		String anyVisibilityName = Visibility.ANY.name();
		return createTermFilterQuery(visibilityFieldName, anyVisibilityName);
	}

	/**
	 * Filter „ich bin der Autor ODER die Datei ist für Angemeldete oder alle sichtbar ODER bei FRIENDS steht im Feld
	 * {@code readableForFriendsOfUsersGuid} einer meiner Freunde ODER die Datei liegt in einer meiner Galerien ODER in
	 * einer Galerie, in die ich hochladen darf“, als ein bool-Filter aus term-Teilen. Die Freundesliste und die beiden
	 * Listen der Galerien kommen aus dem Hauptspeicher ({@link CurrentUsersProvider#currentUsersFriendUsersGuids()},
	 * {@link CurrentUsersProvider#currentUsersOwnGalleryIds()},
	 * {@link CurrentUsersProvider#currentUsersUploaderGalleryIds()}), ohne Postgres. Die Teile tragen nur Feldnamen,
	 * GUIDs, ids von Galerien und Namen aus {@link Visibility}, nie ein Hochkomma: Das Einschließen in Hochkommas ist
	 * sicher.
	 * <p>
	 * Die Galerien (Nutzer 2026-11-22, gemeinsame Galerie): Der Besitzer sieht jedes Bild seiner Galerien, auch das eines
	 * anderen Uploaders; ein Uploadberechtigter sieht die ganze Galerie, egal wie sie eingestellt ist. Beispiel: Alice hat
	 * die Galerie 7 auf „Nur ich“ und Bob eingetragen. Für Bob steht 7 in der Liste der Galerien, in die er hochladen
	 * darf, für Alice in der Liste ihrer eigenen: Beide bekommen jedes Dokument mit {@code galleryIds} = 7.
	 */
	private String createVisibilityFilterQuery() {
		UUID currentUsersGuid = currentUsersProvider.currentUsersGuid();
		String currentUsersGuidText = currentUsersGuid.toString();
		String authorUsersGuidFieldName = fileSolrFieldNames.authorUsersGuid();
		String authorFilterQuery = createTermFilterQuery(authorUsersGuidFieldName, currentUsersGuidText);
		String visibilityFieldName = fileSolrFieldNames.visibility();
		String authenticatedVisibilityName = Visibility.AUTHENTICATED.name();
		String anyVisibilityName = Visibility.ANY.name();
		List<String> visibleForAuthenticatedNames = List.of(authenticatedVisibilityName, anyVisibilityName);
		String openVisibilityFilterQuery = createTermsFilterQuery(visibilityFieldName, visibleForAuthenticatedNames);
		// Wen der Autor zum Bearbeiten freigegeben hat, der darf die Datei auch lesen
		String editorUsersGuidsFieldName = fileSolrFieldNames.editorUsersGuids();
		String editorFilterQuery = createTermFilterQuery(editorUsersGuidsFieldName, currentUsersGuidText);
		List<String> shouldFilterQueries = new ArrayList<>();
		shouldFilterQueries.add(authorFilterQuery);
		shouldFilterQueries.add(openVisibilityFilterQuery);
		shouldFilterQueries.add(editorFilterQuery);
		List<UUID> friendUsersGuids = currentUsersProvider.currentUsersFriendUsersGuids();
		if (!friendUsersGuids.isEmpty()) {
			List<String> friendUsersGuidTexts = new ArrayList<>();
			for (UUID friendUsersGuid : friendUsersGuids) {
				String friendUsersGuidText = friendUsersGuid.toString();
				friendUsersGuidTexts.add(friendUsersGuidText);
			}
			String readableForFriendsFieldName = fileSolrFieldNames.readableForFriendsOfUsersGuid();
			String friendsFilterQuery = createTermsFilterQuery(readableForFriendsFieldName, friendUsersGuidTexts);
			shouldFilterQueries.add(friendsFilterQuery);
		}
		// Bilder in eigenen Galerien und in Galerien, in die der User hochladen darf
		List<Long> ownGalleryIds = currentUsersProvider.currentUsersOwnGalleryIds();
		List<Long> uploaderGalleryIds = currentUsersProvider.currentUsersUploaderGalleryIds();
		List<String> wholeReadableGalleryIdTexts = new ArrayList<>();
		for (Long ownGalleryId : ownGalleryIds) {
			String ownGalleryIdText = String.valueOf(ownGalleryId);
			wholeReadableGalleryIdTexts.add(ownGalleryIdText);
		}
		for (Long uploaderGalleryId : uploaderGalleryIds) {
			String uploaderGalleryIdText = String.valueOf(uploaderGalleryId);
			wholeReadableGalleryIdTexts.add(uploaderGalleryIdText);
		}
		if (!wholeReadableGalleryIdTexts.isEmpty()) {
			String galleryIdsFieldName = fileSolrFieldNames.galleryIds();
			String galleriesFilterQuery = createTermsFilterQuery(galleryIdsFieldName, wholeReadableGalleryIdTexts);
			shouldFilterQueries.add(galleriesFilterQuery);
		}
		StringBuilder boolFilterQuery = new StringBuilder("{!bool");
		for (String shouldFilterQuery : shouldFilterQueries) {
			boolFilterQuery.append(" should='").append(shouldFilterQuery).append("'");
		}
		boolFilterQuery.append("}");
		return boolFilterQuery.toString();
	}

	/** Filter „readerAccessRoleKeys enthält einen dieser Werte“ (die Rechte des Lesers und „jeder, auch ohne Anmeldung“). */
	private String createReaderFilterQuery(List<String> readerKeys) {
		String readerAccessRoleKeysFieldName = fileSolrFieldNames.readerAccessRoleKeys();
		return createTermsFilterQuery(readerAccessRoleKeysFieldName, readerKeys);
	}

	/**
	 * Filter „Feld hat genau diesen Wert“ über den term-Parser: Der Wert geht wörtlich hinein, ohne Escaping und ohne dass
	 * er als Abfrage gelesen wird. So kann kein Wert die Filter aushebeln.
	 */
	private static String createTermFilterQuery(String fieldName, String value) {
		return "{!term f=" + fieldName + "}" + value;
	}

	/**
	 * Filter „Feld hat einen dieser Werte“ über den terms-Parser. Nur für Werte ohne Komma: Keys, GUIDs, Enum-Namen, ids.
	 */
	private static String createTermsFilterQuery(String fieldName, Collection<String> values) {
		String joinedValues = String.join(",", values);
		return "{!terms f=" + fieldName + "}" + joinedValues;
	}

	/**
	 * Je Tag ein eigener Parameter der Abfrage mit dem Filter „das Feld {@code tags} hat genau diesen Wert“ (term-Parser,
	 * der Tag geht wörtlich hinein). Ein Tag darf jedes Zeichen enthalten, auch Komma und Hochkomma: Deshalb steht er nie
	 * in einem zusammengesetzten Filter (der terms-Parser trennt am Komma, der bool-Filter schließt in Hochkommas ein),
	 * sondern allein in seinem Parameter. Der Filter selbst verweist nur auf die Namen
	 * ({@link #createAnyOfReferencedFilterQuery}). Ohne Tags eine leere Map.
	 *
	 * @return Name des Parameters → sein Filter, z. B. {@code tagFilter0} → {@code {!term f=tags}strand}
	 */
	private Map<String, String> createTagFilterQueryParams(List<String> tags) {
		String tagsFieldName = fileSolrFieldNames.tags();
		// Nur ein Name innerhalb dieser einen Abfrage, keine Einstellung: Solr kennt keinen Parameter, der so beginnt
		String tagFilterParamNamePrefix = "tagFilter";
		Map<String, String> tagFilterQueryParams = new LinkedHashMap<>();
		int tagNumber = 0;
		for (String tag : tags) {
			String tagFilterParamName = tagFilterParamNamePrefix + tagNumber;
			String tagFilterQuery = createTermFilterQuery(tagsFieldName, tag);
			tagFilterQueryParams.put(tagFilterParamName, tagFilterQuery);
			tagNumber = tagNumber + 1;
		}
		return tagFilterQueryParams;
	}

	/**
	 * Filter „mindestens einer dieser Filter passt“ als bool-Filter, der auf Parameter der Abfrage verweist
	 * ({@code should=$name}): Solr liest jeden Teil aus seinem Parameter, kein Wert steht hier im Text. Die Namen vergibt
	 * allein das Backend.
	 */
	private static String createAnyOfReferencedFilterQuery(Collection<String> referencedParamNames) {
		StringBuilder boolFilterQuery = new StringBuilder("{!bool");
		for (String referencedParamName : referencedParamNames) {
			boolFilterQuery.append(" should=$").append(referencedParamName);
		}
		boolFilterQuery.append("}");
		return boolFilterQuery.toString();
	}
}
