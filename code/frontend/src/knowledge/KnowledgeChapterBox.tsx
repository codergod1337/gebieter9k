import type { ReactNode } from 'react'
import { ContentBox } from '../components/ContentBox.tsx'
import { SortableArea } from '../components/SortableArea.tsx'
import { useListingOrder } from '../components/useListingOrder.ts'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import { getTextInCurrentLanguageWithValues } from '../language/getTextInCurrentLanguageWithValues.ts'
import { useKnowledgeContext } from './Knowledge.tsx'
import { getKnowledgePagesOfChapter, type KnowledgeBase } from './KnowledgeBase.ts'
import { formatNumberedTitle, getKnowledgeChapterNumber, getNumberPartsDirectlyInChapter } from './knowledgeNumbers.ts'
import { KnowledgePageList } from './KnowledgePageList.tsx'
import { KnowledgeSubChapterSection } from './KnowledgeSubChapterSection.tsx'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import { getKnowledgePageText } from './page/KnowledgePageDocument.ts'
import type { KnowledgeSection } from './section/KnowledgeSection.ts'
import { getKnowledgeSubChapters } from './section/knowledgeSectionTree.ts'
import { useKnowledgeSection } from './section/useKnowledgeSection.ts'

type KnowledgeChapterBoxProps = {
  knowledgeBase: KnowledgeBase
  /** Das Kapitel (ein Punkt der Gliederung mit `chapterKey`). */
  knowledgeChapter: KnowledgeSection
  /** Wie die Seite heißt, auf der die ContentBox steht: Dorthin führt „Zurück zu …“ von einer geöffneten Seite. */
  originLabel: string
  /** Der Griff, an dem sich das ganze Kapitel verschieben lässt (in der Liste einer Rubrik, nur für den Admin). */
  dragHandle?: ReactNode
}

function getKnowledgeSubChapterKeyText(knowledgeSubChapter: KnowledgeSection): string {
  return String(knowledgeSubChapter.id)
}

/**
 * Ein Kapitel der Wissensdatenbank als ContentBox: seine veröffentlichten Seiten als Liste, je Seite der Titel und ein
 * Satz, worum es geht. Zuerst die Seiten, die direkt im Kapitel stehen, dann je Unterkapitel seine Seiten unter seinem
 * Namen. Ein Klick öffnet die Seite. Vor jeder Überschrift steht ihre Nummer („4 Lineare Algebra 1“, „4.7 Eigenwerte“,
 * „4.7.6 Jordan-Normalform“); wie sie entsteht, steht in `knowledgeNumbers.ts`.
 *
 * Der Admin ordnet hier per Drag and Drop am Griff (Nutzer 2026-11-29): die Unterkapitel des Kapitels untereinander
 * und in jeder Liste die Seiten ({@link KnowledgePageList}). Zwischen zwei Listen lässt sich eine Seite nicht ziehen.
 */
export function KnowledgeChapterBox({ knowledgeBase, knowledgeChapter, originLabel, dragHandle }: KnowledgeChapterBoxProps) {
  const knowledgeContext = useKnowledgeContext()
  const orderKnowledgeSectionHook = useKnowledgeSection()
  const changeKnowledgeSectionListingPositions = orderKnowledgeSectionHook.changeKnowledgeSectionListingPositions
  const reloadKnowledgeBase = knowledgeContext.reloadKnowledgeBase
  const mayReorder = knowledgeContext.mayReorder
  const fieldNames = knowledgeBase.fieldNames
  const rubricKey = knowledgeChapter.rubricKey
  const chapterKey = knowledgeChapter.chapterKey ?? ''
  const knowledgePagesOfChapter = getKnowledgePagesOfChapter(knowledgeBase, rubricKey, chapterKey)
  const knowledgeSubChapters = getKnowledgeSubChapters(knowledgeBase.knowledgeSections, rubricKey, chapterKey)
  const knownSubChapterKeys = knowledgeSubChapters.map((knowledgeSubChapter) => knowledgeSubChapter.subChapterKey)
  const chapterNumber = getKnowledgeChapterNumber(knowledgeBase.knowledgeSections, knowledgeChapter)
  const chapterDisplayNameText = getTextInCurrentLanguage(knowledgeChapter.displayName)
  const chapterTitle = formatNumberedTitle([chapterNumber], chapterDisplayNameText)

  // direkt im Kapitel: Seiten ohne Unterkapitel (und solche, deren Unterkapitel die Gliederung nicht kennt)
  const pagesDirectlyInChapter = knowledgePagesOfChapter.filter((knowledgePage) => {
    const subChapterKey = getKnowledgePageText(knowledgePage, fieldNames.subChapterKey)
    return subChapterKey === null || !knownSubChapterKeys.includes(subChapterKey)
  })
  // zu sehen sind nur die Unterkapitel, die eine veröffentlichte Seite haben
  const knowledgeSubChaptersWithPages = knowledgeSubChapters.filter((knowledgeSubChapter) => {
    return knowledgePagesOfChapter.some((knowledgePage) => {
      const subChapterKey = getKnowledgePageText(knowledgePage, fieldNames.subChapterKey)
      return subChapterKey === knowledgeSubChapter.subChapterKey
    })
  })

  /**
   * Speichert das Verschieben eines Unterkapitels. Das Backend will ALLE Unterkapitel des Kapitels in ihrer neuen
   * Reihenfolge, auch die, die hier fehlen, weil sie noch keine Seite haben: Das gezogene kommt deshalb in der ganzen
   * Liste hinter das Unterkapitel, das jetzt sichtbar vor ihm steht (oder, ganz oben, vor das, das jetzt nach ihm steht).
   */
  async function saveKnowledgeSubChapterOrder(shownKeyTextsInOrder: string[], movedKeyText: string): Promise<boolean> {
    const allKeyTexts = knowledgeSubChapters.map(getKnowledgeSubChapterKeyText)
    const keyTextsInOrder = allKeyTexts.filter((keyText) => keyText !== movedKeyText)
    const movedShownIndex = shownKeyTextsInOrder.indexOf(movedKeyText)
    if (movedShownIndex < 0) {
      return false
    }
    let insertIndex = 0
    if (movedShownIndex > 0) {
      const keyTextBefore = shownKeyTextsInOrder[movedShownIndex - 1]
      insertIndex = keyTextsInOrder.indexOf(keyTextBefore) + 1
    } else if (shownKeyTextsInOrder.length > 1) {
      const keyTextAfter = shownKeyTextsInOrder[1]
      insertIndex = keyTextsInOrder.indexOf(keyTextAfter)
    }
    keyTextsInOrder.splice(insertIndex, 0, movedKeyText)
    const knowledgeSectionIdsInOrder = keyTextsInOrder.map(Number)
    const reorderedKnowledgeSections = await changeKnowledgeSectionListingPositions(knowledgeSectionIdsInOrder)
    await reloadKnowledgeBase()
    return reorderedKnowledgeSections !== null
  }

  const subChapterListLabel = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.orderLabelSubChapters)
  const subChapterListingOrder = useListingOrder(
    knowledgeSubChaptersWithPages,
    getKnowledgeSubChapterKeyText,
    saveKnowledgeSubChapterOrder,
    subChapterListLabel,
  )
  const shownKnowledgeSubChapters = subChapterListingOrder.shownItems ?? knowledgeSubChaptersWithPages

  const chapterHasSubChapters = knowledgeSubChapters.length > 0
  const numberPartsDirectlyInChapter = getNumberPartsDirectlyInChapter(chapterNumber, chapterHasSubChapters)
  const pageCount = knowledgePagesOfChapter.length
  let pageCountText = getTextInCurrentLanguageWithValues(KNOWLEDGE_TEXTS.pageCountMany, { pageCount: String(pageCount) })
  if (pageCount === 1) {
    pageCountText = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.pageCountOne)
  }
  return (
    <ContentBox title={chapterTitle} titlePrefix={dragHandle} footer={pageCountText}>
      {pageCount === 0 && <p className="text-body-secondary mb-0">{getTextInCurrentLanguage(KNOWLEDGE_TEXTS.noPage)}</p>}
      {pagesDirectlyInChapter.length > 0 && (
        <KnowledgePageList
          knowledgeBase={knowledgeBase}
          rubricKey={rubricKey}
          chapterKey={chapterKey}
          knowledgePages={pagesDirectlyInChapter}
          placeNumberParts={numberPartsDirectlyInChapter}
          originLabel={originLabel}
        />
      )}
      <SortableArea
        items={shownKnowledgeSubChapters}
        itemKey={getKnowledgeSubChapterKeyText}
        onReorder={subChapterListingOrder.reorder}>
        {shownKnowledgeSubChapters.map((knowledgeSubChapter) => {
          // die Nummer zählt ALLE Unterkapitel des Kapitels, auch die, die noch keine Seite haben und hier fehlen
          const subChapterIndex = knowledgeSubChapters.findIndex((subChapter) => subChapter.id === knowledgeSubChapter.id)
          const subChapterNumberParts = [chapterNumber, subChapterIndex + 1]
          const subChapterDisplayNameText = getTextInCurrentLanguage(knowledgeSubChapter.displayName)
          const subChapterTitle = formatNumberedTitle(subChapterNumberParts, subChapterDisplayNameText)
          const pagesOfSubChapter = knowledgePagesOfChapter.filter((knowledgePage) => {
            const subChapterKey = getKnowledgePageText(knowledgePage, fieldNames.subChapterKey)
            return subChapterKey === knowledgeSubChapter.subChapterKey
          })
          return (
            <KnowledgeSubChapterSection
              key={knowledgeSubChapter.id}
              subChapterKeyText={getKnowledgeSubChapterKeyText(knowledgeSubChapter)}
              title={subChapterTitle}
              sortable={mayReorder}
              sortingDisabled={subChapterListingOrder.isSaving}>
              <KnowledgePageList
                knowledgeBase={knowledgeBase}
                rubricKey={rubricKey}
                chapterKey={chapterKey}
                knowledgePages={pagesOfSubChapter}
                placeNumberParts={subChapterNumberParts}
                originLabel={originLabel}
              />
            </KnowledgeSubChapterSection>
          )
        })}
      </SortableArea>
    </ContentBox>
  )
}
