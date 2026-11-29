import { Hoverlay } from '../../components/Hoverlay.tsx'
import { getKnowledgePageKindLook } from './knowledgePageKinds.ts'

type KnowledgePageKindMarkProps = {
  /** Die Art der Seite, z. B. `EXERCISE` (aus {@link getKnowledgePageKind}). */
  pageKind: string
}

/**
 * Das Symbol der Art einer Wissensseite, vor ihrem Titel: Buch für Theorie, Klemmbrett mit Haken für Übung. Überall
 * dasselbe, wo eine Seite genannt wird (Übersicht beim Lesen, Listen im Wissensmanager). Beim Zeigen sagt ein Hinweis
 * in Worten, was es heißt; für Screenreader steht derselbe Text unsichtbar dabei.
 */
export function KnowledgePageKindMark({ pageKind }: KnowledgePageKindMarkProps) {
  const pageKindLook = getKnowledgePageKindLook(pageKind)
  return (
    <Hoverlay text={pageKindLook.hint}>
      <span className={pageKindLook.markClassName}>
        <i className={pageKindLook.iconClassName} aria-hidden="true"></i>
        <span className="visually-hidden">{pageKindLook.hint}</span>
      </span>
    </Hoverlay>
  )
}
