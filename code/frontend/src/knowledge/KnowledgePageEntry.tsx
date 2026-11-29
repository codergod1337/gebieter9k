import ListGroup from 'react-bootstrap/ListGroup'
import { Link } from 'react-router'
import { useSortableItem } from '../components/useSortableItem.tsx'
import { KnowledgePageKindMark } from './page/KnowledgePageKindMark.tsx'

type KnowledgePageEntryProps = {
  /** Die id der Seite: ihr Key im Sortier-Bereich der Liste. */
  knowledgePageId: string
  /** Wohin ein Klick führt, und was als Origin mitgeht („Zurück zu …“). */
  pagePath: string
  originState: unknown
  /** Der Titel samt Nummer, z. B. „4.7.6 Jordan-Normalform“. */
  title: string
  /** Die Art der Seite (Theorie oder Übung): Ihr Symbol steht vor dem Titel. */
  pageKind: string
  summary: string | null
  /** Ob der Leser die Reihenfolge ändern darf: Dann steht links ein Griff. */
  sortable: boolean
  /** Sperrt den Griff, solange eine neue Reihenfolge gespeichert wird. */
  sortingDisabled: boolean
}

/**
 * Der Eintrag einer Seite in der Übersicht eines Kapitels: das Symbol ihrer Art (Theorie oder Übung), ihr Titel mit
 * Nummer und ein Satz, worum es geht; ein Klick öffnet die Seite. Für den Admin steht links der Griff zum Verschieben innerhalb der Liste (globaler Baustein
 * {@link useSortableItem}); beim Ziehen rücken die anderen Einträge beiseite. Für alle anderen sieht der Eintrag aus
 * wie immer: die ganze Zeile ist der Link.
 */
export function KnowledgePageEntry({
  knowledgePageId,
  pagePath,
  originState,
  title,
  pageKind,
  summary,
  sortable,
  sortingDisabled,
}: KnowledgePageEntryProps) {
  const sortableItem = useSortableItem(knowledgePageId, !sortable || sortingDisabled)

  const entryContent = (
    <>
      <div className="knowledge-page-entry-title">
        <KnowledgePageKindMark pageKind={pageKind} />
        {title}
      </div>
      {summary !== null && <div className="knowledge-page-entry-summary">{summary}</div>}
    </>
  )
  if (!sortable) {
    return (
      <ListGroup.Item action as={Link} to={pagePath} state={originState}>
        {entryContent}
      </ListGroup.Item>
    )
  }
  let entryClassName = 'knowledge-page-entry-sortable'
  if (sortableItem.isDragging) {
    entryClassName = entryClassName + ' knowledge-sortable-dragging'
  }
  return (
    <ListGroup.Item ref={sortableItem.ref} style={sortableItem.style} className={entryClassName}>
      {sortableItem.dragHandle}
      <Link to={pagePath} state={originState} className="knowledge-page-entry-link">
        {entryContent}
      </Link>
    </ListGroup.Item>
  )
}
