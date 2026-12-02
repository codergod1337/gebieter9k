/**
 * Die beiden Markierzeichen, zwischen denen das Backend in einem Ausschnitt der Freitextsuche jede Fundstelle liefert:
 * dieselben Werte wie `gebiter.solr.search.highlight-start` und `-end` in der `application.yaml` (Steuerzeichen, die in
 * keinem Text vorkommen). Gilt für jeden Kern, der über den `SolrSearchService` sucht.
 */
export const SOLR_HIGHLIGHT_START = '\u0002'
export const SOLR_HIGHLIGHT_END = '\u0003'

/** Ein Stück eines Ausschnitts: Text, und ob er eine Fundstelle ist. */
export type SolrHighlightPart = {
  content: string
  matches: boolean
}

/**
 * Zerlegt einen Ausschnitt der Suche in Stücke mit und ohne Fundstelle, in ihrer Reihenfolge. Ein Markierzeichen ohne
 * Gegenstück wird übergangen; leere Stücke fallen weg.
 */
export function splitSolrHighlight(highlightedText: string): SolrHighlightPart[] {
  const highlightParts: SolrHighlightPart[] = []
  let position = 0
  while (position < highlightedText.length) {
    const startIndex = highlightedText.indexOf(SOLR_HIGHLIGHT_START, position)
    if (startIndex < 0) {
      highlightParts.push({ content: highlightedText.slice(position), matches: false })
      break
    }
    const endIndex = highlightedText.indexOf(SOLR_HIGHLIGHT_END, startIndex + 1)
    if (endIndex < 0) {
      const restWithoutStart = highlightedText.slice(position).replaceAll(SOLR_HIGHLIGHT_START, '')
      highlightParts.push({ content: restWithoutStart, matches: false })
      break
    }
    if (startIndex > position) {
      highlightParts.push({ content: highlightedText.slice(position, startIndex), matches: false })
    }
    highlightParts.push({ content: highlightedText.slice(startIndex + 1, endIndex), matches: true })
    position = endIndex + 1
  }
  return highlightParts.filter((highlightPart) => highlightPart.content !== '')
}
