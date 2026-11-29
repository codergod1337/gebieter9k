package de.gebiter.file.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.gebiter.file.service.FileDocumentResolveService;
import de.gebiter.file.service.FileDownloadService;
import de.gebiter.util.Helper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Dateien zum Lesen und Herunterladen, OHNE Token (Pfad {@code /api/share/**}), z. B. ein Python-Skript oder ein
 * Notebook, das an einer Seite der Wissensdatenbank hängt (Nutzer 2026-11-29: „ich würde unsere python scripte die wir
 * erstellen und hochladen nicht an eine anmeldung knüpfen. sprich die fileclass sollte auch anonym lesen dürfen“).
 * <p>
 * Ein Besucher bekommt genau die Dateien, die jeder lesen darf: An ihrer FileClass liest „jeder, auch ohne Anmeldung“
 * ({@code readerAccessRoleKeys} enthält {@code gebiter.solr.reader-any-key}), UND die Datei ist für alle sichtbar
 * ({@code visibility} = {@code ANY}). Das entscheidet die eine Lesegrenze im {@link FileDocumentResolveService}; dieser
 * Controller prüft nichts selbst. Jede andere Datei gilt hier als nicht vorhanden (404), auch wenn es sie gibt. Wer
 * angemeldet ist, bekommt hier dasselbe wie über den {@link FileDocumentController}.
 * <p>
 * Doku: {@code docu/solr-cores/FILE.md}, {@code docu/konzept-lesezugriff.md}.
 */
@RestController
@RequestMapping("/api/share/file-document")
public class FileDocumentShareController {

	private final FileDocumentResolveService fileDocumentResolveService;

	private final FileDownloadService fileDownloadService;

	public FileDocumentShareController(FileDocumentResolveService fileDocumentResolveService,
			FileDownloadService fileDownloadService) {
		this.fileDocumentResolveService = fileDocumentResolveService;
		this.fileDownloadService = fileDownloadService;
	}

	/**
	 * READ: Das Dokument einer Datei als Feld-Map über ihre id (SHA-256 der Bytes), z. B. um ihren Namen und ihre Größe
	 * neben dem Link zum Herunterladen zu zeigen. Ein Besucher ohne Anmeldung bekommt die Felder, deren „Wer liest“ in
	 * der Feldtabelle des Kerns auf „jeder“ steht (SolrManager). 404, wenn es die Datei nicht gibt oder er sie nicht
	 * lesen darf.
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Map<String, Object>> getFileDocument(@PathVariable String id) {
		Helper.requireSha256Hex(id);
		Map<String, Object> readableFileDocument = fileDocumentResolveService.resolveFileDocumentById(id);
		if (readableFileDocument == null) {
			throw new EntityNotFoundException("Die Datei gibt es nicht.");
		}
		return ResponseEntity.ok(readableFileDocument);
	}

	/**
	 * READ: Die Datei als Download (Anhang). Byte-Bereiche (Range) gehen. 404, wenn es sie nicht gibt oder der Leser sie
	 * nicht lesen darf.
	 */
	@GetMapping("/download/{id}")
	public void downloadFileDocument(@PathVariable String id,
			@RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader,
			HttpServletResponse response) {
		Helper.requireSha256Hex(id);
		fileDownloadService.streamFileDocument(id, true, rangeHeader, response);
	}
}
