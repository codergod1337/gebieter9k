import { useMemo } from 'react'
import { getTextInCurrentLanguage } from '../../language/getTextInCurrentLanguage.ts'
import { highlightCode } from '../code/codeHighlighter.ts'
import { findCodeLanguage } from '../code/codeLanguages.ts'
import type { ElementViewProps } from './ElementViewProps.ts'

/**
 * Ein Code-Block: oben der Titel (z. B. der Pfad der Datei) und die Sprache, darunter der Quelltext, gefärbt nach seiner
 * Sprache. Lange Zeilen brechen um, statt in einem eigenen Feld zu rollen: Gerollt wird nur die Seite. Ohne Code (im
 * Editor noch nicht gefüllt) wird er nicht gezeichnet.
 */
export function CodeElementView({ element }: ElementViewProps<'CODE'>) {
  const highlightedHtml = useMemo(() => highlightCode(element.code, element.language), [element.code, element.language])
  if (element.code.trim() === '') {
    return null
  }
  const codeLanguage = findCodeLanguage(element.language)
  let languageLabel = element.language
  if (codeLanguage !== null) {
    languageLabel = getTextInCurrentLanguage(codeLanguage.label)
  }
  return (
    <figure className="blockcontent-code">
      <figcaption className="blockcontent-code-caption">
        <span className="blockcontent-code-title">{element.title}</span>
        <span className="blockcontent-code-language">{languageLabel}</span>
      </figcaption>
      {/* highlight.js maskiert jedes Zeichen des Codes und liefert nur span-Elemente mit Farbklassen */}
      <pre className="blockcontent-code-text">
        <code className="hljs" dangerouslySetInnerHTML={{ __html: highlightedHtml }} />
      </pre>
    </figure>
  )
}
