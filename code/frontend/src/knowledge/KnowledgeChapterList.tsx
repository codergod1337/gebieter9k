import { SortableArea } from '../components/SortableArea.tsx'
import { useListingOrder } from '../components/useListingOrder.ts'
import { useSortableItem } from '../components/useSortableItem.tsx'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import { useKnowledgeContext } from './Knowledge.tsx'
import type { KnowledgeBase } from './KnowledgeBase.ts'
import { KnowledgeChapterBox } from './KnowledgeChapterBox.tsx'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import type { KnowledgeSection } from './section/KnowledgeSection.ts'
import { useKnowledgeSection } from './section/useKnowledgeSection.ts'

function getKnowledgeChapterKeyText(knowledgeChapter: KnowledgeSection): string {
  return String(knowledgeChapter.id)
}

type KnowledgeSortableChapterBoxProps = {
  knowledgeBase: KnowledgeBase
  knowledgeChapter: KnowledgeSection
  originLabel: string
  sortable: boolean
  sortingDisabled: boolean
}

/** Ein Kapitel in der Liste einer Rubrik: seine ContentBox, für den Admin mit dem Griff vor dem Titel. */
function KnowledgeSortableChapterBox({
  knowledgeBase,
  knowledgeChapter,
  originLabel,
  sortable,
  sortingDisabled,
}: KnowledgeSortableChapterBoxProps) {
  const chapterKeyText = getKnowledgeChapterKeyText(knowledgeChapter)
  const sortableItem = useSortableItem(chapterKeyText, !sortable || sortingDisabled)
  let chapterClassName = 'knowledge-chapter'
  if (sortableItem.isDragging) {
    chapterClassName = chapterClassName + ' knowledge-sortable-dragging'
  }
  let chapterDragHandle = null
  if (sortable) {
    chapterDragHandle = sortableItem.dragHandle
  }
  return (
    <div ref={sortableItem.ref} style={sortableItem.style} className={chapterClassName}>
      <KnowledgeChapterBox
        knowledgeBase={knowledgeBase}
        knowledgeChapter={knowledgeChapter}
        originLabel={originLabel}
        dragHandle={chapterDragHandle}
      />
    </div>
  )
}

type KnowledgeChapterListProps = {
  knowledgeBase: KnowledgeBase
  /** Die Kapitel einer Rubrik in ihrer Reihenfolge. */
  knowledgeChapters: KnowledgeSection[]
  /** Wie die Seite heißt, auf der die Liste steht: Dorthin führt „Zurück zu …“ von einer geöffneten Seite. */
  originLabel: string
}

/**
 * Die Kapitel einer Rubrik untereinander, je Kapitel eine ContentBox. Der Admin ordnet sie hier per Drag and Drop am
 * Griff vor dem Titel (Nutzer 2026-11-29); gespeichert wird die neue Reihenfolge der Kapitel der Rubrik.
 */
export function KnowledgeChapterList({ knowledgeBase, knowledgeChapters, originLabel }: KnowledgeChapterListProps) {
  const knowledgeContext = useKnowledgeContext()
  const orderKnowledgeSectionHook = useKnowledgeSection()
  const changeKnowledgeSectionListingPositions = orderKnowledgeSectionHook.changeKnowledgeSectionListingPositions
  const reloadKnowledgeBase = knowledgeContext.reloadKnowledgeBase
  const mayReorder = knowledgeContext.mayReorder

  async function saveKnowledgeChapterOrder(chapterKeyTextsInOrder: string[]): Promise<boolean> {
    const knowledgeSectionIdsInOrder = chapterKeyTextsInOrder.map(Number)
    const reorderedKnowledgeSections = await changeKnowledgeSectionListingPositions(knowledgeSectionIdsInOrder)
    await reloadKnowledgeBase()
    return reorderedKnowledgeSections !== null
  }

  const listLabel = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.orderLabelChapters)
  const listingOrder = useListingOrder(knowledgeChapters, getKnowledgeChapterKeyText, saveKnowledgeChapterOrder, listLabel)
  const shownKnowledgeChapters = listingOrder.shownItems ?? knowledgeChapters

  return (
    <SortableArea items={shownKnowledgeChapters} itemKey={getKnowledgeChapterKeyText} onReorder={listingOrder.reorder}>
      {shownKnowledgeChapters.map((knowledgeChapter) => (
        <KnowledgeSortableChapterBox
          key={knowledgeChapter.id}
          knowledgeBase={knowledgeBase}
          knowledgeChapter={knowledgeChapter}
          originLabel={originLabel}
          sortable={mayReorder}
          sortingDisabled={listingOrder.isSaving}
        />
      ))}
    </SortableArea>
  )
}
