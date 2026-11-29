# Solr-Kern KNOWLEDGE

> Von Hand geschrieben am 2026-11-27, zusammen mit dem Code (noch kein Export; der Kern hat seit dem 2026-11-27 eine Seite). Die Felder stehen in Postgres (`solr_field`, Solr-Manager). Nach dem ersten Export mit `docu/tools/generate_entity_docs.py` in einer KOPIE des Projekts abgleichen, nie im Projekt selbst laufen lassen.

Die Seiten der Wissensdatenbank („Mini-Wikipedia“: nur der Admin schreibt, alle dürfen lesen, auch ohne Anmeldung). **Ein Dokument = eine Seite in einer Sprache.** Die Gliederung (Rubrik, Kapitel, Unterkapitel mit Namen und Reihenfolge) steht in Postgres ([`KnowledgeSection`](../entities/KnowledgeSection.md)); im Dokument stehen nur die Keys. Konzept: [`konzept-wissensdatenbank.md`](../konzept-wissensdatenbank.md).

- **Kern:** `KNOWLEDGE` (`gebiter.knowledge.solr-core-key`, steht in `gebiter.solr.core-keys`; auf dem Pi in `SOLR_CORES` der `.env`, angelegt am 2026-11-27)
- **Feldnamen im Backend:** [`KnowledgeSolrFieldNames`](../../code/backend/src/main/java/de/gebiter/knowledge/KnowledgeSolrFieldNames.java) aus `gebiter.knowledge.field.*`
- **Service:** [`KnowledgePageService`](../../code/backend/src/main/java/de/gebiter/knowledge/service/KnowledgePageService.java), bei einer Key-Änderung der Gliederung [`KnowledgePageSectionKeyService`](../../code/backend/src/main/java/de/gebiter/knowledge/service/KnowledgePageSectionKeyService.java)
- **Frontend:** [`code/frontend/src/knowledge/`](../../code/frontend/src/knowledge/) (Modul `/wissen`)

## Keine Sonderlösung: Die Felder führt der Solr-Manager

Wie beim Kern FILE geht eine Seite als **Feld-Map** zum Client (jedes Feld unter seinem Solr-Namen) und kommt als Feld-Map zurück ([`SolrDocumentFieldService`](../../code/backend/src/main/java/de/gebiter/solr/service/SolrDocumentFieldService.java)):

- **Lesen:** Ein Leser bekommt die Felder, deren „Wer liest“ zu seinen Rechten passt. Ein Besucher **ohne Anmeldung** bekommt genau die Felder, deren „Wer liest“ auf **`ANY`** steht („Alle, auch ohne Anmeldung“, `gebiter.solr.reader-any-key`; kein Recht, sondern ein fester Wert, neu seit 2026-11-27).
- **Schreiben:** Übernommen werden nur Felder mit „vom Client“; alle anderen und unbekannte fallen still weg.
- Ein neues Feld im Solr-Manager geht damit ohne Änderung am Code mit. Der Service kennt nur die Felder, an denen Regeln hängen (siehe unten), und die, die das Backend selbst setzt: `id`, `pageGuid`, `contentFormatVersion`, `authorUsersGuid`, `createdAt`, `lastChangedAt`; die setzt der Client nie, gleich was bei „vom Client“ steht. `language` setzt er nur beim Anlegen. Auch `listingPosition` geht nie über die allgemeine Übernahme; nennt der Client beim Ändern einen Platz, nimmt ihn der Service selbst an (siehe „Reihenfolge“ unter den Regeln).

## Felder

Stand 2026-11-27 (`solr_field` ids 44–61 und 62 für `equationGuids`, dazu die Referenz `wtf`; `equationGuids` am 2026-11-27, 16:24, auf dem Pi angelegt über `POST /api/admin/solr-field`).

| Pos. | Feld | Typ | indexiert | gespeichert | mehrwertig | docValues | Pflicht | Suggest | NGram | vom Client | Suchgewicht | lesen ab | Anzeigename | Beschreibung |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | `id` | STRING | ja | ja |  | ja | ja |  |  |  | -1 | ANY | ID | Schlüssel des Dokuments: pageGuid, Unterstrich, Sprache (z. B. 3f2a…_de). Setzt das Backend. |
| 1 | `wtf` | STRING | ja | ja | ja | ja |  | ja |  | ja | 2 | (nur Backend) | WTF | Referenz, in jedem Kern von selbst: beliebige Markierungen an einem Dokument. |
| 2 | `pageGuid` | STRING | ja | ja |  | ja | ja |  |  |  | -1 | ANY | Seiten-GUID | Die Seite über alle Sprachen hinweg; ändert sich nie, auch nicht beim Verschieben. Setzt das Backend. |
| 3 | `language` | STRING | ja | ja |  | ja | ja |  |  | ja | -1 | ANY | Sprache | Sprache dieser Fassung der Seite, eine der aktiven Sprachen der Plattform, z. B. de. |
| 4 | `rubricKey` | STRING | ja | ja |  | ja | ja |  |  | ja | -1 | ANY | Rubrik | Key der Rubrik (Postgres, Tabelle knowledge_section), z. B. MATHE. |
| 5 | `chapterKey` | STRING | ja | ja |  | ja | ja |  |  | ja | -1 | ANY | Kapitel | Key des Kapitels in der Rubrik, z. B. GRUNDLAGEN. |
| 6 | `subChapterKey` | STRING | ja | ja |  | ja |  |  |  | ja | -1 | ANY | Unterkapitel | Key des Unterkapitels im Kapitel; fehlt, wenn die Seite direkt im Kapitel steht. |
| 7 | `pageKey` | STRING | ja | ja |  | ja | ja |  |  | ja | -1 | ANY | Seiten-Key | Die Seite in ihrer Adresse, z. B. KOORDINATENTRANSFORMATION für /wissen/mathe/grundlagen/koordinatentransformation. Eindeutig je Kapitel und Sprache. |
| 8 | `listingPosition` | LONG | ja | ja |  | ja |  |  |  |  | -1 | ANY | Platz | Platz der Seite unter ihren Geschwistern (Seiten derselben Sprache im selben Kapitel und Unterkapitel), ab 1. Beim Anlegen vergibt ihn das Backend (hinter dem höchsten); beim Ändern einer Seite nimmt der Service einen genannten Platz selbst an, dann rücken die Geschwister auf. Lesen darf ihn jeder. |
| 9 | `title` | TEXT_EDGE | ja | ja |  |  | ja |  | ja | ja | 5 | ANY | Titel | Überschrift der Seite, wird beim Tippen gefunden. |
| 10 | `summary` | TEXT_SUCHE | ja | ja |  |  |  |  |  | ja | 3 | ANY | Zusammenfassung | Ein Satz für die Übersicht des Kapitels und für Treffer der Suche. |
| 11 | `content` | STRING |  | ja |  |  | ja |  |  | ja | -1 | ANY | Inhalt | Die ganze Seite als ein langer JSON-Text: Elemente (ContentBoxen, Text, Gleichungen, Figuren) und Animationen. Nur gespeichert, wird nie durchsucht. |
| 12 | `contentFormatVersion` | LONG | ja | ja |  | ja |  |  |  |  | -1 | ANY | Format-Fassung | In welcher Fassung des Formats der Inhalt geschrieben ist. Setzt das Backend. |
| 13 | `tags` | STRING | ja | ja | ja | ja |  | ja |  | ja | 4 | ANY | Tags | Schlagwörter von Hand, ohne Raute, je Tag ein Wert. |
| 14 | `status` | STRING | ja | ja |  | ja | ja |  |  | ja | -1 | ADMIN | Status | DRAFT (Entwurf, nur der Admin sieht die Seite), PUBLISHED (veröffentlicht, alle sehen sie) oder DELETED (weich gelöscht). |
| 15 | `relatedPageGuids` | STRING | ja | ja | ja | ja |  |  |  | ja | -1 | ANY | Verweise | Siehe auch und baut auf: andere Seiten über ihre pageGuid. |
| 16 | `authorUsersGuid` | STRING | ja | ja |  | ja |  |  |  |  | -1 | ADMIN | Autor | GUID des Users, der die Seite angelegt hat. Setzt das Backend. |
| 17 | `createdAt` | DATE | ja | ja |  | ja |  |  |  |  | -1 | ANY | Angelegt am | Zeitpunkt des Anlegens. Setzt das Backend. |
| 18 | `lastChangedAt` | DATE | ja | ja |  | ja |  |  |  |  | -1 | ANY | Zuletzt geändert | Zeitpunkt der letzten Änderung. Setzt das Backend. |
| 19 | `equationGuids` | STRING | ja | ja | ja | ja |  |  |  |  | -1 | ANY | Gleichungen | Die GUIDs der Gleichungen im Inhalt der Seite, je Gleichung ein Wert. Setzt das Backend aus dem Inhalt, bei jedem Anlegen und bei jeder Änderung des Inhalts. Damit löst man zu einer Gleichung ihre Seite auf. |

Später, eigener Gang (Nutzer): die aus `content` aufbereiteten Schlagwörter für die Suche als eigenes Feld, das nur das Backend setzt.

## Beispiel-Dokument

So liefert `GET /api/share/knowledge-page/{id}` die Seite an einen Besucher ohne Anmeldung (ohne `status` und `authorUsersGuid`, die stehen auf ADMIN); Werte erfunden, `content` gekürzt:

```json
{
  "id": "01a21c9e-c15c-7f15-a81d-37160dbcaf16_de",
  "pageGuid": "01a21c9e-c15c-7f15-a81d-37160dbcaf16",
  "language": "de",
  "rubricKey": "MATHE",
  "chapterKey": "GRUNDLAGEN",
  "pageKey": "KOORDINATENTRANSFORMATION",
  "listingPosition": 1,
  "title": "Koordinatentransformation",
  "summary": "Kartesische Koordinaten und Polarkoordinaten ineinander umrechnen, jede Umformung einzeln.",
  "content": "{\"elements\":[{\"type\":\"CONTENT_BOX\",\"title\":\"x aus r und φ\",\"elements\":[…]}],\"animations\":[…]}",
  "contentFormatVersion": 2,
  "tags": ["polarkoordinaten", "pythagoras"],
  "createdAt": "2026-11-27T11:00:00Z",
  "lastChangedAt": "2026-11-27T11:00:00Z"
}
```

## Regeln

- **id** = `pageGuid` + `_` + `language`. Die englische Fassung einer Seite wäre ein zweites Dokument mit derselben `pageGuid`; das Anlegen einer zweiten Sprache ist noch nicht gebaut (aktiv ist nur `de`).
- **Platz in der Gliederung:** `rubricKey` und `chapterKey` sind Pflicht, `subChapterKey` freiwillig; den Punkt muss es in `knowledge_section` geben (400 sonst).
- **`pageKey`:** Key-Regel; eindeutig je Kapitel und Sprache (409 sonst), denn er steht in der Adresse. Eine weich gelöschte Seite hält ihren Key nicht fest.
- **Status:** `DRAFT`, `PUBLISHED`, `DELETED`; ohne Angabe `DRAFT`. Besucher sehen nur `PUBLISHED`. Ein endgültiges Löschen gibt es nicht.
- **`content`:** Pflicht, höchstens `gebiter.knowledge.content-max-characters` Zeichen, ein JSON-Objekt. Mehr prüft das Backend nicht; das Format liest das Frontend (unten).
- **Schlagwörter:** ohne Raute, ohne Doppelte. **Verweise:** müssen GUIDs sein; ob es die Seiten gibt, wird nicht geprüft.
- **Ändern:** nur die genannten Felder, ein leerer Wert nimmt das Feld heraus; geprüft wird der Stand, der sich ergibt. Wechselt die Seite das Kapitel oder das Unterkapitel, kommt sie dort hinter die letzte ihrer neuen Geschwister. Mit dem Inhalt wird `contentFormatVersion` neu gesetzt.
- **Reihenfolge (Nutzer 2026-11-29: „per drag and drop das ordnen können und dann in den jeweiligen solr dokumenten speichern“):** `listingPosition` ist der Platz unter den Geschwistern. Geschwister sind die Seiten EINER Sprache im selben Kapitel und im selben Unterkapitel (ohne Unterkapitel: die Seiten direkt im Kapitel), in jedem Status; auch eine weich gelöschte Seite behält ihren Platz. Eine neue Seite bekommt den höchsten Platz ihrer Geschwister + 1 (nicht „Anzahl + 1“: Wo eine Seite weggezogen ist, fehlt ein Platz, und der letzte wäre sonst doppelt). **Den Platz ändert man über denselben Endpunkt wie jede andere Änderung an der Seite** (Nutzer 2026-11-29: „die nummer ändern machst du hoffentlich über den selben endpunkt wie den edit, denn das ist ja nichts anderes“): `PUT /api/admin/knowledge-page` mit `{"id": "…_de", "fieldValuesByFieldName": {"listingPosition": 3}}`. Die Seite rückt an diesen Platz, ihre Geschwister rücken auf, und ALLE Seiten des Orts werden von 1 an durchgezählt (danach gibt es weder Lücken noch doppelte Plätze). Ein Platz hinter dem letzten heißt „ans Ende“; ein leerer Wert oder ein Platz kleiner als 1 wird abgelehnt (400). Die Seite und ihre Geschwister gehen in EINER Anfrage mit einem Commit zu Solr; bricht es ab, stellt derselbe Aufruf die Reihenfolge her. Wie bei jeder Änderung bekommt die geänderte Seite ein neues `lastChangedAt`, die Geschwister nicht. Nennt eine Änderung einen neuen Ort UND einen Platz, gilt der Platz am neuen Ort. **Der Platz hängt nicht an der Feldtabelle des SolrManagers** (Nutzer 2026-11-29: „der solr manager sollte recht wenig mit der seitennummerierung also der positionierung zu tun haben. das feld kann wie jedes andere JEDER lesen in seiner response“): Der Service liest ihn direkt aus dem JSON des Clients (ganze Zahl ab 1), gleich was am Feld bei „vom Client“ steht; gelesen wird das Feld wie jedes andere nach „lesen ab“ (jeder). Die Reihenfolge der Kapitel und Unterkapitel steht NICHT in den Seiten, sondern in Postgres ([`KnowledgeSection`](../entities/KnowledgeSection.md)): Die Seiten tragen nur die Keys.
- **Keys sind änderbar:** Ändert sich der Key einer Rubrik, eines Kapitels oder eines Unterkapitels (`KnowledgeSectionService.changeKnowledgeSectionKey`), bekommen ZUERST alle Seiten darunter den neuen Key (Cursor durch den Kern, Pakete von `gebiter.knowledge.key-change-batch-size`), Postgres zuletzt. Bricht es ab, zieht derselbe Aufruf den Rest nach.

## Gleichungen serverweit finden (`equationGuids`)

Vorgabe des Nutzers (2026-11-27): „stelle dann auch sicher dass eine seite also das solr doc ein eigenes multivalued feld hat mit den gleichungs-guids dann können wir eine gleichung serverweit referenzieren. also für die suche. sprich wenn ich eine gleichung habe, kann ich die seite mit der gleichungsguid auflösen und dann direkt zu der jeweiligen gleichung springen […] das bietet sich dann auch für code snippet sehr gut an“.

- Das Backend liest beim Anlegen und bei jeder Änderung des Inhalts die GUIDs aller Elemente der Art `EQUATION` aus dem JSON, auch aus ContentBoxen und Aufklappern ([`KnowledgeContentReader`](../../code/backend/src/main/java/de/gebiter/knowledge/KnowledgeContentReader.java); wie die Stücke im JSON heißen, steht in `gebiter.knowledge.content.*`), und schreibt sie in `equationGuids`. Hat der Inhalt keine Gleichung, fehlt das Feld. Der Client kann das Feld nicht setzen.
- Auflösen: `POST /api/share/knowledge-page/resolve` (bzw. `/api/admin/…`) mit `{"equationGuid": "<guid>"}` liefert die Seite(n), in deren Inhalt die Gleichung steht; ein Wert, der keine GUID ist, wird abgelehnt (400).
- Frontend: `/wissen/gleichung/<guid>` ([`KnowledgeEquationPage.tsx`](../../code/frontend/src/knowledge/KnowledgeEquationPage.tsx)) löst so auf und geht zur Seite mit dem Anker `#eq-<guid>`; dort klappt auf, was die Gleichung verbirgt. Ein Verweis im Text auf eine Gleichung einer anderen Seite führt über diese Adresse.
- Für Code-Schnipsel (später) ist derselbe Weg gedacht: eigene GUID je Schnipsel, eigenes mehrwertiges Feld.

## Endpunkte

| Methode | Pfad | Controller | überträgt |
|---|---|---|---|
| POST | `/api/admin/knowledge-page` | [`KnowledgePageAdminController.createKnowledgePage`](../../code/backend/src/main/java/de/gebiter/knowledge/controller/KnowledgePageAdminController.java) | `NewKnowledgePage` (`{"fieldValuesByFieldName": {…}}`), zurück die Seite als Feld-Map |
| GET | `/api/admin/knowledge-page/{knowledgePageId}` | `KnowledgePageAdminController.getKnowledgePage` | die Seite samt Inhalt, in jedem Status |
| POST | `/api/admin/knowledge-page/resolve` | `KnowledgePageAdminController.resolveKnowledgePages` | `KnowledgePageResolveRequest`, Liste der Seiten ohne Inhalt, in jedem Status |
| PUT | `/api/admin/knowledge-page` | `KnowledgePageAdminController.changeKnowledgePage` | `KnowledgePageChangeRequest` (`{"id": "…", "fieldValuesByFieldName": {…}}`), zurück die Seite; auch der Platz: `{"listingPosition": 3}` |
| GET | `/api/share/knowledge-page/field-name-set` | [`KnowledgePageShareController.getKnowledgeSolrFieldNameSet`](../../code/backend/src/main/java/de/gebiter/knowledge/controller/KnowledgePageShareController.java) | `KnowledgeSolrFieldNameSet`: wie die Felder heißen |
| GET | `/api/share/knowledge-page/{knowledgePageId}` | `KnowledgePageShareController.getPublishedKnowledgePage` | eine veröffentlichte Seite samt Inhalt |
| POST | `/api/share/knowledge-page/resolve` | `KnowledgePageShareController.resolvePublishedKnowledgePages` | `KnowledgePageResolveRequest`, Liste der veröffentlichten Seiten ohne Inhalt |

`/api/admin/**` nur für ADMIN, `/api/share/**` ohne Token. Auflösen: exakte Sollwerte (`language`, `rubricKey`, `chapterKey`, `subChapterKey`, `pageKey`, `equationGuid`), ein fehlender Wert filtert nicht; sortiert nach `listingPosition` (der Platz zählt je Kapitel und Unterkapitel; eine Liste über mehrere davon ordnet der Client nach der Gliederung), höchstens `gebiter.knowledge.resolve-max-rows`. Platz leer oder kleiner als 1: 400. Antworten bei Fehlern: fehlender oder unpassender Wert, unbekanntes Kapitel, kein JSON 400; unbekannte id bzw. für Besucher nicht veröffentlicht 404; `pageKey` im Kapitel vergeben 409; Solr nicht erreichbar 503.

Beispiele: Anlegen `{"fieldValuesByFieldName": {"language": "de", "rubricKey": "MATHE", "chapterKey": "GRUNDLAGEN", "pageKey": "KOORDINATENTRANSFORMATION", "title": "Koordinatentransformation", "content": "{\"blocks\":[]}", "status": "PUBLISHED"}}`. Veröffentlichen `{"id": "…_de", "fieldValuesByFieldName": {"status": "PUBLISHED"}}`. Weich löschen `{"status": "DELETED"}`. Zusammenfassung herausnehmen `{"summary": ""}`. Alle Seiten eines Kapitels auflösen `{"language": "de", "rubricKey": "MATHE", "chapterKey": "GRUNDLAGEN"}`.

## Verwendung im Backend

- [`knowledge/KnowledgeSolrFieldNames.java`](../../code/backend/src/main/java/de/gebiter/knowledge/KnowledgeSolrFieldNames.java): die Feldnamen aus der YAML, `toKnowledgeSolrFieldNameSet`
- [`knowledge/service/KnowledgePageService.java`](../../code/backend/src/main/java/de/gebiter/knowledge/service/KnowledgePageService.java): `createKnowledgePage`, `getKnowledgeSolrFieldNameSet`, `getKnowledgePage`, `getPublishedKnowledgePage`, `resolveKnowledgePages`, `resolvePublishedKnowledgePages`, `changeKnowledgePage` (privat für den Platz: `readRequestedListingPosition`, `createListingPositionsWithPageAt`, `findNextListingPositionAmongSiblings`, `querySiblingSolrDocuments`)
- [`knowledge/service/KnowledgePageSectionKeyService.java`](../../code/backend/src/main/java/de/gebiter/knowledge/service/KnowledgePageSectionKeyService.java): `changeSectionKeyOfKnowledgePages` (ruft nur der `KnowledgeSectionService`)
- [`knowledge/model/KnowledgePageStatus.java`](../../code/backend/src/main/java/de/gebiter/knowledge/model/KnowledgePageStatus.java), DTOs [`NewKnowledgePage`](../../code/backend/src/main/java/de/gebiter/knowledge/dto/NewKnowledgePage.java), [`KnowledgePageChangeRequest`](../../code/backend/src/main/java/de/gebiter/knowledge/dto/KnowledgePageChangeRequest.java), [`KnowledgePageResolveRequest`](../../code/backend/src/main/java/de/gebiter/knowledge/dto/KnowledgePageResolveRequest.java), [`KnowledgeSolrFieldNameSet`](../../code/backend/src/main/java/de/gebiter/knowledge/dto/KnowledgeSolrFieldNameSet.java)
- `application.yaml`: `gebiter.knowledge.*` (Kern, Fassung des Formats, Grenzen, Feldnamen), `gebiter.solr.reader-any-key`

## Verwendung im Frontend

- [`knowledge/page/KnowledgePageDocument.ts`](../../code/frontend/src/knowledge/page/KnowledgePageDocument.ts): `KnowledgePageDocument` (die Feld-Map), `KnowledgeSolrFieldNameSet`, `KnowledgePageResolveRequest`, `getKnowledgePageText`
- [`knowledge/page/useKnowledgePage.ts`](../../code/frontend/src/knowledge/page/useKnowledgePage.ts): `getKnowledgeSolrFieldNameSet`, `getPublishedKnowledgePage`, `resolvePublishedKnowledgePages`
- [`knowledge/Knowledge.tsx`](../../code/frontend/src/knowledge/Knowledge.tsx): lädt einmal Gliederung, Feldnamen und die Liste der veröffentlichten Seiten ohne Inhalt ([`KnowledgeBase.ts`](../../code/frontend/src/knowledge/KnowledgeBase.ts)); Reiter je Rubrik
- [`KnowledgeRubricPage.tsx`](../../code/frontend/src/knowledge/KnowledgeRubricPage.tsx), [`KnowledgeChapterPage.tsx`](../../code/frontend/src/knowledge/KnowledgeChapterPage.tsx), [`KnowledgeChapterBox.tsx`](../../code/frontend/src/knowledge/KnowledgeChapterBox.tsx): die Übersichten; [`KnowledgePageView.tsx`](../../code/frontend/src/knowledge/KnowledgePageView.tsx): holt die Seite und zeichnet ihren Inhalt
- [`blockcontent/`](../../code/frontend/src/blockcontent/) (global): Leser, Anzeige und Editor des Inhalts, siehe [`docu/blockcontent.md`](../blockcontent.md)
- [`knowledge/page/useKnowledgePage.ts`](../../code/frontend/src/knowledge/page/useKnowledgePage.ts) auch für die Pflege (nur ADMIN): `getKnowledgePage`, `resolveKnowledgePages`, `changeKnowledgePage` (auch für den Platz)
- Wissensmanager, Reiter „Seiten“ (seit 2026-11-27, [`code/frontend/src/knowledgemanager/page/`](../../code/frontend/src/knowledgemanager/page/)): [`KnowledgePageTab.tsx`](../../code/frontend/src/knowledgemanager/page/KnowledgePageTab.tsx) (alle Seiten in jedem Status: Titel, wo sie steht, Key, Status, geändert), [`KnowledgePageEditorPage.tsx`](../../code/frontend/src/knowledgemanager/page/KnowledgePageEditorPage.tsx) (`/knowledge-manager/page/<id>`) mit [`KnowledgePageFieldsBox.tsx`](../../code/frontend/src/knowledgemanager/page/KnowledgePageFieldsBox.tsx) (Titel, Zusammenfassung, Key, Schlagwörter per Klick im Popup, Status per Knopf, „Seite ansehen“) und [`KnowledgePageContentEditor.tsx`](../../code/frontend/src/knowledgemanager/page/KnowledgePageContentEditor.tsx) (der allgemeine Editor `BlockContentEditor`: Bausteine als Karten oder JSON, daneben sofort die Vorschau; lässt sich der Inhalt nicht lesen, steht dort die Stelle und Speichern ist gesperrt). Jede Änderung ist ein `PUT` mit nur dem einen Feld.
- Auf jeder Wissensseite sieht der Admin über dem Inhalt „Seite bearbeiten“ ([`KnowledgePageView.tsx`](../../code/frontend/src/knowledge/KnowledgePageView.tsx), seit 2026-11-27; Nutzer: „auf jeder seite will ich die verlinkt haben“): führt in den Editor der Seite, von dort „Zurück zu <Titel>“; im Editor führt „Seite ansehen“ zur Seite („Zurück zu Editor“). Besucher und andere User sehen den Link nicht.
- Neue Seite anlegen (seit 2026-11-27): Knopf „neue Seite“ im Reiter „Seiten“, geführt in [`NewKnowledgePagePopup.tsx`](../../code/frontend/src/knowledgemanager/page/NewKnowledgePagePopup.tsx): Rubrik → Kapitel → (Unterkapitel, wenn das Kapitel welche hat) → Titel und Key (Vorschlag aus dem Titel, z. B. „Was ist eine Metrik? (Übung 2)“ → `WAS_IST_EINE_METRIK_UEBUNG`). Die Seite entsteht als Entwurf ohne Inhalt (`POST /api/admin/knowledge-page`), danach öffnet sich ihr Editor. `useKnowledgePage.createKnowledgePage`.
- Reihenfolge der Seiten (seit 2026-11-29): Wissensmanager, Reiter „Gliederung“, vierte Box [`KnowledgeSectionPageBox.tsx`](../../code/frontend/src/knowledgemanager/section/KnowledgeSectionPageBox.tsx) unter Rubriken, Kapiteln und Unterkapiteln: die Seiten des gewählten Unterkapitels bzw. die Seiten direkt im gewählten Kapitel (`?rubric=MATHE&chapter=LINEARE_ALGEBRA_EINS&subChapter=EIGENWERTE`), mit Griff zum Ziehen, Spalte „Nr.“ (der Platz in der Liste), Titel (öffnet den Editor, „Zurück zu Gliederung“), Status und Key (`TABLE_KNOWLEDGE_SECTION_PAGE`). Geladen werden alle Seiten der Sprache einmal im Reiter ([`KnowledgeSectionTab.tsx`](../../code/frontend/src/knowledgemanager/section/KnowledgeSectionTab.tsx), `getKnowledgePagesOfPlace`, `countPagesOfSubChapter`); nach dem Loslassen sucht `saveKnowledgePageOrder` die EINE gezogene Seite ([`findMovedItem`](../../code/frontend/src/components/findMovedItem.ts), global) und ändert sie mit ihrem neuen Platz über `changeKnowledgePage`; die Anzeige während des Speicherns macht [`useListingOrder`](../../code/frontend/src/components/useListingOrder.ts).
- Noch NICHT gebaut: eine Seite in ein anderes Kapitel verschieben (das Backend kann es, im Editor fehlt das Feld). Der Reiter „Seiten“ zeigt alle Seiten weiter in EINER Liste nach ihrem Platz, also nicht nach der Gliederung geordnet.

## Format des Inhalts (`content`, Fassung 2)

Der Inhalt ist das allgemeine Format der Plattform für Inhalte aus Elementen (nicht nur für Wissensseiten): `elements` (ContentBoxen, Abschnitte dazwischen, Absätze, nummerierte Gleichungen als LaTeX, Aufklapper, Figuren) und getrennt davon `animations` (je Gleichung der Übergang zur nächsten). Format, Formeln, Animationen und Editor stehen in [`docu/blockcontent.md`](../blockcontent.md). `contentFormatVersion` trägt das Backend beim Anlegen und bei jeder Änderung des Inhalts ein (`gebiter.knowledge.content-format-version`, seit 2026-11-27 `2`); eine Seite mit einer älteren Fassung zeigt statt ihres Inhalts den Hinweis, dass sie neu geschrieben werden muss.

## Getestet

2026-11-29, Reihenfolge der Seiten, auf dem Laptop: Backend übersetzt (`./mvnw -o compile`), Typprüfung und Bau des Frontends ohne Fehler; `findMovedItem` an sechs Fällen (nach hinten, nach vorn, Nachbarn, nichts, mehr als eines, zwei nach oben). Oberfläche im Firefox ohne Fenster gegen ein nachgestelltes Backend (Gliederung und die 32 Seiten als Kopie vom Pi, der Platz nach derselben Regel): Reiter „Gliederung“ mit `?rubric=MATHE&chapter=LINEARE_ALGEBRA_EINS&subChapter=EIGENWERTE` zeigt vier Boxen mit „Nr.“, an den Unterkapiteln „8 Seiten“, „1 Seite“; die letzte der acht Seiten mit der Tastatur am Griff zwei Plätze nach oben gezogen (Leertaste, zweimal Pfeil hoch, Leertaste): EIN `PUT /api/admin/knowledge-page` für diese Seite mit `listingPosition` 6, danach Plätze 1 bis 8 in der neuen Reihenfolge, Toast „Reihenfolge gespeichert“; `?chapter=GRUNDLAGEN` ohne Unterkapitel zeigt „Seiten direkt in Grundlagen“ mit der einen Seite ohne Unterkapitel. NICHT geprüft: Ziehen mit der Maus, Handy, Chrome.

2026-11-29, 15:47, auf dem Pi (Stand `1c37ff5`, gebaut 15:46), unter dem Konto des Nutzers über HTTP: `PUT /api/admin/knowledge-page` mit `{"listingPosition": 1}` für „Figuren (Testseite)“ → 200, die Seite bleibt auf Platz 2, `lastChangedAt` unverändert. In diesem Stand fiel der Platz still weg, weil das Feld nicht „vom Client“ trägt. Danach geändert: Der Service nimmt den Platz selbst an (dieser Stand ist auf dem Pi noch NICHT gebaut).

2026-11-27, Backend gegen das echte Solr des Pi (Wegwerf-Test in einer Wegwerf-Rubrik `ZZWEGWERF`, Postgres mit Rollback, die Dokumente danach gelöscht; nachgezählt: Kern wieder leer):

- anlegen: ohne Status ein Entwurf; Schlagwörter `#polar, polar, " pythagoras "` → `polar, pythagoras`; Autor, Zeitpunkte, Platz 1, 2, 3; `id`, `pageGuid`, Autor und Platz lassen sich vom Client nicht setzen, ein unbekanntes Feld fällt weg;
- abgelehnt: derselbe `pageKey` im Kapitel (409), kein JSON, eine JSON-Liste, unbekanntes Kapitel oder Unterkapitel, ungültiger Key, leerer Titel, Sprache `en`, Verweis ohne GUID, unbekannter Status, falscher Typ, unbekannte id (404);
- Besucher ohne Anmeldung: nur Veröffentlichtes, Titel und Inhalt ja, `status` und `authorUsersGuid` nein, Listen ohne Inhalt; im Kern FILE ist ohne Anmeldung weiter kein Feld lesbar;
- ändern: nur genannte Felder (veröffentlichen, Titel, Inhalt), leer nimmt heraus (`summary`, `tags`), Sprache und Autor bleiben; ein Stand ohne Titel, mit kaputtem Inhalt oder fremdem Kapitel wird abgelehnt; umbenennen auf einen vergebenen `pageKey` 409; verschieben in ein anderes Kapitel → dort Platz 1;
- Key-Änderung: Kapitel zieht 2 Seiten nach, Unterkapitel 1, Rubrik 3;
- weich löschen: für Besucher weg, der `pageKey` ist wieder frei;
- Rechte: ohne Anmeldung und mit Rolle USER kein Schreiben und kein Admin-Lesen.

2026-11-27, Wissensmanager (Typprüfung und Bau ohne Fehler; im Firefox ohne Fenster gegen ein nachgestelltes Backend): Reiter „Seiten“ mit zwei Seiten (veröffentlicht, Entwurf), Klick auf den Titel öffnet den Editor („Zurück zu Seiten“ im Kopf); Inhalt 23 014 Zeichen eingerückt, Vorschau 6 ContentBoxen; Text ändern → Vorschau folgt, „Geändert, noch nicht gespeichert“; unbekannter Baustein und abgeschnittenes JSON → Stelle wird genannt, Speichern gesperrt; verwerfen; speichern (`PUT` nur `content`); Titel ändern; ungültiger Key → Meldung bleibt im Popup; Schlagwörter `polar, kartesisch ,, trigonometrie` → drei; Zusammenfassung leeren; Status auf Entwurf → „Seite ansehen“ verschwindet. Am 2026-11-27 auch auf dem Pi (Stand `b972d64`) im Firefox ohne Fenster, angemeldet unter dem Konto des Nutzers, nur angesehen: Reiter „Seiten“ mit der Seite, Editor mit Feldern, 23 014 Zeichen JSON und Vorschau; Solr-Manager mit dem Kern `KNOWLEDGE` und „Alle, auch ohne Anmeldung“. Der Link „Seite bearbeiten“ auf der Seite: gegen das nachgestellte Backend geprüft (Admin sieht ihn und kommt zurück, Besucher sieht ihn nicht).

2026-11-27, Frontend: Typprüfung und Bau ohne Fehler; im Firefox ohne Fenster gegen ein nachgestelltes Backend: `/wissen` → erste Rubrik, Reiter je Rubrik, Kapitel mit Seiten (Unterkapitel als Zwischenüberschrift), die Seite „Koordinatentransformation“ aus ihrem Dokument (Skizze, vier Rechnungen, Zusammenfassung), leere und unbekannte Rubrik, unbekannte Seite, eine Seite mit kaputtem Inhalt.

2026-11-27, auf dem Pi (Stand `a8f5df2`), über HTTP: angemeldet unter dem Konto des Nutzers `POST /api/admin/knowledge-page/resolve` 200 (leer), `POST /api/admin/knowledge-page` 201 (die Seite „Koordinatentransformation“, `01a21cbe-11d0-7889-ad8d-b0bb58994255_de`, Rubrik `MATHE`, Kapitel `GRUNDLAGEN`, veröffentlicht, Inhalt 10 386 Zeichen), dieselbe Seite noch einmal 409, `GET /api/admin/knowledge-page/{id}` 200 mit `status` und `authorUsersGuid`; ohne Anmeldung `GET /api/share/knowledge-page/{id}` 200 ohne diese beiden Felder, Inhalt Zeichen für Zeichen gleich, `POST /api/share/knowledge-page/resolve` 200 mit der Seite ohne Inhalt, `GET …/field-name-set` 200, `PUT` und `POST` unter `/api/admin/knowledge-page` ohne Anmeldung 401. Im Firefox ohne Fenster, ohne Anmeldung: Login-Seite → Kachel „Wissensdatenbank“ → `/wissen/mathe` (Reiter „Mathe“, ContentBox „Grundlagen“ mit der Seite) → `/wissen/mathe/grundlagen/koordinatentransformation` aus dem Dokument: 6 ContentBoxen, Skizze mit 0, 1, 1, drei Punkten, Winkel und rechtem Winkel, 4 Rechnungen; Rechenweg einblenden, nach „√“ kein Strich, nach „hebt sich auf“ zwei; keine Fehler.

2026-11-27, 13:12, auf dem Pi: `PUT /api/admin/knowledge-page` nur mit `content` → 200 (Inhalt ohne die Wörter „kürzen“, „Seiten tauschen“, „hebt sich auf“; Titel, Status, Platz und `createdAt` unverändert, `lastChangedAt` neu); kaputter Inhalt 400, leerer Titel 400, unbekannte id 404.

2026-11-27, 15:00, Fassung 2 des Inhalts: Seite, Abspielen, Editor und Popup „Animationen“ im Firefox ohne Fenster gegen ein nachgestelltes Backend geprüft; Einzelheiten in [`docu/blockcontent.md`](../blockcontent.md), Abschnitt „Getestet“.

2026-11-27, 16:26, auf dem Pi (Stand `4eab8e0`), über HTTP: das Feld `equationGuids` angelegt, der Abgleich meldet es als neu in Solr (23 Felder, kein Fehler); beim Schreiben trägt das Backend die GUIDs ein (Demoseite 18, „Figuren (Testseite)“ 2, „Vierervektoren“ 27); ohne Anmeldung: `POST /api/share/knowledge-page/resolve` mit `equationGuid` liefert die richtige Seite (drei Gleichungen aus drei Seiten), eine unbekannte GUID eine leere Liste, ein Wert, der keine GUID ist, 400.
