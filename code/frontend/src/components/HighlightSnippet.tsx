import { splitSolrHighlight } from '../solr/solrSearchHighlight.ts'

type HighlightSnippetProps = {
  /** Ein Ausschnitt aus der Freitextsuche des Backends, jede Fundstelle zwischen den Markierzeichen. */
  highlightedText: string
}

/**
 * Ein Ausschnitt eines Treffers der Freitextsuche, in dem jede Fundstelle markiert ist (`<mark>`). Die Fundstellen hat
 * das Backend bestimmt (Solr, ganze Wörter samt Wortstamm); zum Markieren im Browser nach eigener Zeichenfolge gibt es
 * {@link HighlightedText}.
 */
export function HighlightSnippet({ highlightedText }: HighlightSnippetProps) {
  const highlightParts = splitSolrHighlight(highlightedText)
  return (
    <>
      {highlightParts.map((highlightPart, partIndex) => {
        if (highlightPart.matches) {
          return <mark key={partIndex}>{highlightPart.content}</mark>
        }
        return <span key={partIndex}>{highlightPart.content}</span>
      })}
    </>
  )
}
