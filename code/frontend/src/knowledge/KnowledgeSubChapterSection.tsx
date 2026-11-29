import type { ReactNode } from 'react'
import { useSortableItem } from '../components/useSortableItem.tsx'

type KnowledgeSubChapterSectionProps = {
  /** Die id des Unterkapitels als Text: sein Key im Sortier-Bereich des Kapitels. */
  subChapterKeyText: string
  /** Die Überschrift samt Nummer, z. B. „4.7 Eigenwerte“. */
  title: string
  /** Ob der Leser die Reihenfolge ändern darf: Dann steht vor der Überschrift ein Griff. */
  sortable: boolean
  /** Sperrt den Griff, solange eine neue Reihenfolge gespeichert wird. */
  sortingDisabled: boolean
  /** Die Seiten des Unterkapitels. */
  children: ReactNode
}

/**
 * Ein Unterkapitel in der Übersicht eines Kapitels: seine Überschrift mit Nummer über seinen Seiten. Für den Admin
 * steht vor der Überschrift der Griff, an dem sich das ganze Unterkapitel samt seinen Seiten unter den Unterkapiteln
 * des Kapitels verschieben lässt (globaler Baustein {@link useSortableItem}).
 */
export function KnowledgeSubChapterSection({
  subChapterKeyText,
  title,
  sortable,
  sortingDisabled,
  children,
}: KnowledgeSubChapterSectionProps) {
  const sortableItem = useSortableItem(subChapterKeyText, !sortable || sortingDisabled)
  let sectionClassName = 'knowledge-sub-chapter'
  if (sortableItem.isDragging) {
    sectionClassName = sectionClassName + ' knowledge-sortable-dragging'
  }
  return (
    <section ref={sortableItem.ref} style={sortableItem.style} className={sectionClassName}>
      <h3 className="knowledge-sub-chapter-heading">
        {sortable && sortableItem.dragHandle}
        {title}
      </h3>
      {children}
    </section>
  )
}
