/**
 * Eine Wissensseite, so wie das Backend sie liefert: die Felder ihres Solr-Dokuments, die der Leser lesen darf, je
 * Feld unter seinem Namen im Kern `KNOWLEDGE`. Welche Felder kommen, bestimmt „Wer liest“ in der Feldtabelle des Kerns
 * (SolrManager); wie sie heißen, sagt {@link KnowledgeSolrFieldNameSet}.
 */
export type KnowledgePageDocument = Record<string, unknown>

/** Wie die Felder einer Wissensseite im Kern heißen, vom Backend (`gebiter.knowledge.field.*`). */
export type KnowledgeSolrFieldNameSet = {
  id: string
  pageGuid: string
  language: string
  rubricKey: string
  chapterKey: string
  subChapterKey: string
  pageKey: string
  listingPosition: string
  title: string
  summary: string
  content: string
  contentFormatVersion: string
  tags: string
  status: string
  relatedPageGuids: string
  authorUsersGuid: string
  createdAt: string
  lastChangedAt: string
  /** Mehrwertig: die GUIDs der Gleichungen im Inhalt der Seite; setzt das Backend. */
  equationGuids: string
  /** Die Art der Seite (`THEORY`, `EXERCISE`); ohne Wert gilt sie als Theorie (`knowledgePageKinds.ts`). */
  pageKind: string
  /**
   * Der Text der Seite für die Suche; setzt das Backend, kein Leser bekommt ihn. Unter diesem Namen steht in einem
   * Treffer der Suche der Ausschnitt aus dem Text.
   */
  searchText: string
}

/** Exakte Sollwerte zum Auflösen von Seiten; ein Wert, der fehlt, filtert nicht. */
export type KnowledgePageResolveRequest = {
  language?: string
  rubricKey?: string
  chapterKey?: string
  subChapterKey?: string
  pageKey?: string
  /** Die GUID einer Gleichung: die Seite, in deren Inhalt sie steht. */
  equationGuid?: string
}

/** Die Anfrage der Suche in den veröffentlichten Seiten: Freitext, alle Wörter müssen treffen. */
export type KnowledgePageSearchRequest = {
  language: string
  searchText: string
}

/**
 * Ein Treffer der Suche: die Seite ohne Inhalt und je Feld mit Fundstelle ein Ausschnitt (Titel, Zusammenfassung oder
 * `searchText`, der Text der Seite), die Fundstellen zwischen den Markierzeichen aus `solr/solrSearchHighlight.ts`.
 */
export type KnowledgePageSearchHit = {
  fieldValuesByFieldName: KnowledgePageDocument
  highlightsByFieldName: Record<string, string>
}

/** Die Antwort der Suche: wie viele Seiten insgesamt treffen und die besten davon, beste zuerst. */
export type KnowledgePageSearchResult = {
  foundCount: number
  hits: KnowledgePageSearchHit[]
}

/** Die Texte eines mehrwertigen Feldes einer Seite, z. B. ihre Schlagwörter; leer, wenn das Dokument das Feld nicht hat. */
export function getKnowledgePageTexts(knowledgePageDocument: KnowledgePageDocument, fieldName: string): string[] {
  const fieldValue = knowledgePageDocument[fieldName]
  if (!Array.isArray(fieldValue)) {
    return []
  }
  return fieldValue.filter((singleValue): singleValue is string => typeof singleValue === 'string')
}

/** Der Text eines Feldes einer Seite; `null`, wenn das Dokument das Feld nicht hat oder es kein Text ist. */
export function getKnowledgePageText(knowledgePageDocument: KnowledgePageDocument, fieldName: string): string | null {
  const fieldValue = knowledgePageDocument[fieldName]
  if (typeof fieldValue !== 'string') {
    return null
  }
  return fieldValue
}
