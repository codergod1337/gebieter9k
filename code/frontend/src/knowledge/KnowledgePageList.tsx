import ListGroup from 'react-bootstrap/ListGroup'
import { SortableArea } from '../components/SortableArea.tsx'
import { useListingOrder } from '../components/useListingOrder.ts'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import { useOrigin } from '../navigation/useOrigin.ts'
import { useKnowledgeContext } from './Knowledge.tsx'
import type { KnowledgeBase } from './KnowledgeBase.ts'
import { formatNumberedTitle } from './knowledgeNumbers.ts'
import { KnowledgePageEntry } from './KnowledgePageEntry.tsx'
import { getKnowledgePagePath } from './knowledgePaths.ts'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import { getKnowledgePageText, type KnowledgePageDocument } from './page/KnowledgePageDocument.ts'
import { getKnowledgePageKind } from './page/knowledgePageKinds.ts'
import { useKnowledgePage } from './page/useKnowledgePage.ts'

type KnowledgePageListProps = {
  knowledgeBase: KnowledgeBase
  rubricKey: string
  chapterKey: string
  /**
   * Die veröffentlichten Seiten EINES Orts in ihrer Reihenfolge: eines Unterkapitels oder direkt im Kapitel. Nur unter
   * ihnen lässt sich eine Seite verschieben.
   */
  knowledgePages: KnowledgePageDocument[]
  /** Die Teile der Nummer ihres Orts, z. B. `[4, 7]` für das Unterkapitel 4.7. */
  placeNumberParts: number[]
  /** Wie die Seite heißt, auf der die Liste steht: Dorthin führt „Zurück zu …“ von einer geöffneten Seite. */
  originLabel: string
}

/**
 * Die Seiten eines Orts als Liste, je Seite ein {@link KnowledgePageEntry}. Der Admin ordnet sie hier per Drag and Drop
 * am Griff (Nutzer 2026-11-29). Gespeichert wird wie jede andere Änderung an einer Seite: Die gezogene Seite bekommt
 * den Platz der Seite, an deren Stelle sie gezogen wurde, ihre Geschwister rücken im Backend auf.
 */
export function KnowledgePageList({
  knowledgeBase,
  rubricKey,
  chapterKey,
  knowledgePages,
  placeNumberParts,
  originLabel,
}: KnowledgePageListProps) {
  const knowledgeContext = useKnowledgeContext()
  const orderKnowledgePageHook = useKnowledgePage()
  const originNavigation = useOrigin()
  const changeKnowledgePage = orderKnowledgePageHook.changeKnowledgePage
  const reloadKnowledgeBase = knowledgeContext.reloadKnowledgeBase
  const mayReorder = knowledgeContext.mayReorder
  const fieldNames = knowledgeBase.fieldNames
  const originState = originNavigation.createOriginStateHere(originLabel)

  function getKnowledgePageId(knowledgePage: KnowledgePageDocument): string {
    return getKnowledgePageText(knowledgePage, fieldNames.id) ?? ''
  }

  /**
   * Speichert das Verschieben: Die gezogene Seite bekommt den Platz der Seite, die vorher an ihrer neuen Stelle stand.
   * Das ist der gespeicherte Platz unter ALLEN Seiten des Orts; Entwürfe, die hier nicht zu sehen sind, zählen dabei mit.
   */
  async function saveKnowledgePageOrder(knowledgePageIdsInOrder: string[], movedKnowledgePageId: string): Promise<boolean> {
    const movedIndex = knowledgePageIdsInOrder.indexOf(movedKnowledgePageId)
    if (movedIndex < 0 || movedIndex >= knowledgePages.length) {
      return false
    }
    const knowledgePageAtTarget = knowledgePages[movedIndex]
    const targetListingPosition = knowledgePageAtTarget[fieldNames.listingPosition]
    if (typeof targetListingPosition !== 'number') {
      return false
    }
    const changedFieldValues = { [fieldNames.listingPosition]: targetListingPosition }
    const changedKnowledgePage = await changeKnowledgePage(movedKnowledgePageId, changedFieldValues)
    await reloadKnowledgeBase()
    return changedKnowledgePage !== null
  }

  const listLabel = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.orderLabelPages)
  const listingOrder = useListingOrder(knowledgePages, getKnowledgePageId, saveKnowledgePageOrder, listLabel)
  const shownKnowledgePages = listingOrder.shownItems ?? knowledgePages

  return (
    <SortableArea items={shownKnowledgePages} itemKey={getKnowledgePageId} onReorder={listingOrder.reorder}>
      <ListGroup variant="flush">
        {shownKnowledgePages.map((knowledgePage, pageIndex) => {
          const knowledgePageId = getKnowledgePageId(knowledgePage)
          const pageKey = getKnowledgePageText(knowledgePage, fieldNames.pageKey) ?? ''
          const pageTitleText = getKnowledgePageText(knowledgePage, fieldNames.title) ?? ''
          const pageNumberParts = [...placeNumberParts, pageIndex + 1]
          const pageTitle = formatNumberedTitle(pageNumberParts, pageTitleText)
          const pageSummary = getKnowledgePageText(knowledgePage, fieldNames.summary)
          const pageKind = getKnowledgePageKind(knowledgePage, fieldNames)
          const pagePath = getKnowledgePagePath(rubricKey, chapterKey, pageKey)
          return (
            <KnowledgePageEntry
              key={knowledgePageId}
              knowledgePageId={knowledgePageId}
              pagePath={pagePath}
              originState={originState}
              title={pageTitle}
              pageKind={pageKind}
              summary={pageSummary}
              sortable={mayReorder}
              sortingDisabled={listingOrder.isSaving}
            />
          )
        })}
      </ListGroup>
    </SortableArea>
  )
}
