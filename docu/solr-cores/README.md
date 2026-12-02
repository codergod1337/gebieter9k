# Solr-Kerne

Je Kern eine Doku mit allen Feldern (Regel des Nutzers vom 2026-11-09), erzeugt aus einem Export des Kerns:

- [FILE](FILE.md): die Dateien (Upload, Galerie, File-Manager).
- [KNOWLEDGE](KNOWLEDGE.md): die Seiten der Wissensdatenbank, je Seite und Sprache ein Dokument (seit 2026-11-27).

Die Kerne selbst stehen in der `application.yaml` (`gebiter.solr.core-keys`), ihre Felder in Postgres (`solr_field`,
gepflegt im Solr-Manager). Solr baut sein Schema daraus (`SolrSchemaSyncService`).

## Wer liest ein Feld, wer setzt es

Für jeden Kern gleich ([`SolrDocumentFieldService`](../../code/backend/src/main/java/de/gebiter/solr/service/SolrDocumentFieldService.java)), eingestellt je Feld im Solr-Manager:

- **Wer liest** (`readerAccessRoleKey`): der Key des einen Rechts, mit dem man das Feld in einer Antwort bekommt; leer = kein User, nur das Backend. Seit 2026-11-27 dazu der feste Wert **`ANY`** („Alle, auch ohne Anmeldung“, `gebiter.solr.reader-any-key`): kein Recht, sondern jeder Leser bekommt das Feld, auch ein Besucher ohne Konto. Im Kern KNOWLEDGE steht fast jedes Feld so, im Kern FILE keins. Ein Recht mit dem Key `ANY` darf es nicht geben.
- **vom Client** (`clientValueAccepted`): Nur solche Felder übernimmt das Backend aus dem JSON des Clients, alle anderen fallen still weg.

Einen neuen Kern legt man an über `gebiter.solr.core-keys` (YAML), `SOLR_CORES` in der `.env` auf dem Pi (die Startkette des Solr-Containers legt den Ordner an, vorhandene Kerne bleiben unberührt) und seine Felder im Solr-Manager.

## Freitextsuche (für jeden Kern gleich)

Seit 2026-12-02 ([`SolrSearchService`](../../code/backend/src/main/java/de/gebiter/solr/service/SolrSearchService.java),
zuerst für die Wissensdatenbank; die Dateisuche soll denselben Weg nehmen, `docu/konzept-file-kern.md` Abschnitt 14):

- Durchsucht werden die indexierten Felder mit **Suchgewicht** ab 0, jedes mit seinem Gewicht als Faktor (edismax `qf`,
  `SolrDocumentFieldService.getSearchFieldWeights`); ein Ngram-Zwilling zählt mit demselben Gewicht. −1 heißt nicht
  durchsucht. Gesucht wird über das Feld, nicht über sein Leserecht: Was ein Leser sehen darf, regeln die Filter des
  Kern-Services.
- `gebiter.solr.search.*`: höchstens 200 Zeichen Suchtext und 50 Treffer, `tie` 0,1, `mm` 100 % (alle Wörter),
  Highlighting „unified“ mit Ausschnitten von 180 Zeichen, die Fundstelle zwischen U+0002 und U+0003 (das Frontend färbt
  sie ein: `solr/solrSearchHighlight.ts`, `components/HighlightSnippet.tsx`).
- Ein Kern-Service baut die Abfrage mit `createSearchQueryParams(kern, suchtext, felderFürAusschnitte)`, ergänzt `fq`
  und `fl` und lässt sie mit `searchSolrDocuments` laufen (zurück `SolrSearchPage`: Dokumente und Ausschnitte je id).

## Abgleich des Schemas

Solr baut sein Schema aus `solr_field`. Der Abgleich läuft beim Start des Backends; der Admin kann ihn auch von
Hand anstoßen (Solr-Manager). Beide Endpunkte nur für ADMIN
([`SolrSyncAdminController`](../../code/backend/src/main/java/de/gebiter/solr/controller/SolrSyncAdminController.java),
[`SolrSchemaSyncService`](../../code/backend/src/main/java/de/gebiter/solr/service/SolrSchemaSyncService.java)):

- `GET /api/admin/solr-sync`: die letzten Berichte je Kern. Fehlt ein Kern, lief sein Abgleich noch nicht.
- `POST /api/admin/solr-sync`: jetzt abgleichen. Body `{"solrCoreKey": "FILE"}` für einen Kern, `{}` für alle;
  zurück kommen alle Berichte.

## Export (Backup)

- **Endpunkt:** `GET /api/admin/solr-core/export/<KERN>`, nur ADMIN
  ([`SolrCoreAdminController.exportSolrCore`](../../code/backend/src/main/java/de/gebiter/solr/controller/SolrCoreAdminController.java),
  [`SolrCoreExportService`](../../code/backend/src/main/java/de/gebiter/solr/service/SolrCoreExportService.java)).
  Im Solr-Manager der Knopf „Exportieren“ am Kern.
- **Datei:** `solr-core-<KERN>-<Zeitpunkt>.json`:

```json
{
  "formatVersion": 1,
  "solrCoreKey": "FILE",
  "exportedAt": "2026-11-09T15:39:15.027Z",
  "solrFields": [ { "name": "id", "type": "STRING", "indexed": true, "...": "..." } ],
  "solrReferences": [ { "key": "wtf", "...": "..." } ],
  "documents": [ { "id": "dd1c42…", "fileName": "DSC09158.jpg", "tags": ["beach", "sky"], "...": "..." } ]
}
```

- Die Dokumente kommen mit allen Feldern, die eine Definition haben, ohne Zwillinge und `_version_` (die baut Solr
  beim Einspielen selbst). Zeitpunkte als ISO-Text. Gelesen wird seitenweise mit Cursor
  (`gebiter.solr.export.batch-size`), der Speicher hängt nicht an der Größe des Kerns.
- **Einspielen (Recovery):** kommt später; das Format trägt dafür `formatVersion`
  (`gebiter.solr.export.format-version`).

## Doku neu erzeugen

Export herunterladen, dann:

```
python3 docu/tools/generate_entity_docs.py --solr-export FILE=/pfad/zum/solr-core-FILE-….json
```
