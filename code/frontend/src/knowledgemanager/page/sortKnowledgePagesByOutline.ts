import { getKnowledgePageText, type KnowledgePageDocument, type KnowledgeSolrFieldNameSet } from '../../knowledge/page/KnowledgePageDocument.ts'
import type { KnowledgeSection } from '../../knowledge/section/KnowledgeSection.ts'

/** Für einen Ort, den die Gliederung nicht kennt: hinter allen bekannten. */
const UNKNOWN_PLACE = Number.MAX_SAFE_INTEGER

/** Seiten direkt im Kapitel stehen vor allen Unterkapiteln. */
const DIRECTLY_IN_CHAPTER = -1

/** Der Platz eines Punkts der Gliederung in der Liste des Backends (sie ist nach dem Platz unter den Geschwistern sortiert). */
function findSectionIndex(
  knowledgeSections: KnowledgeSection[],
  rubricKey: string | null,
  chapterKey: string | null,
  subChapterKey: string | null,
): number {
  const sectionIndex = knowledgeSections.findIndex((knowledgeSection) => {
    return (
      knowledgeSection.rubricKey === rubricKey &&
      knowledgeSection.chapterKey === chapterKey &&
      knowledgeSection.subChapterKey === subChapterKey
    )
  })
  if (sectionIndex < 0) {
    return UNKNOWN_PLACE
  }
  return sectionIndex
}

/**
 * Ordnet Seiten so, wie sie in der Gliederung stehen: erst nach ihrer Rubrik, dann nach ihrem Kapitel, dann nach ihrem
 * Unterkapitel (Seiten direkt im Kapitel zuerst), zuletzt nach ihrem eigenen Platz (`listingPosition`). Der Platz einer
 * Seite zählt nur unter den Seiten desselben Kapitels und Unterkapitels; eine Liste über mehrere davon stünde sonst
 * durcheinander (alle ersten Seiten, dann alle zweiten). Die übergebene Liste bleibt, wie sie ist.
 */
export function sortKnowledgePagesByOutline(
  knowledgeSections: KnowledgeSection[],
  fieldNames: KnowledgeSolrFieldNameSet,
  knowledgePages: KnowledgePageDocument[],
): KnowledgePageDocument[] {
  /** Woran eine Seite einsortiert wird: Rubrik, Kapitel, Unterkapitel, eigener Platz. */
  function getOutlinePlace(knowledgePage: KnowledgePageDocument): number[] {
    const rubricKey = getKnowledgePageText(knowledgePage, fieldNames.rubricKey)
    const chapterKey = getKnowledgePageText(knowledgePage, fieldNames.chapterKey)
    const subChapterKey = getKnowledgePageText(knowledgePage, fieldNames.subChapterKey)
    const rubricIndex = findSectionIndex(knowledgeSections, rubricKey, null, null)
    const chapterIndex = findSectionIndex(knowledgeSections, rubricKey, chapterKey, null)
    let subChapterIndex = DIRECTLY_IN_CHAPTER
    if (subChapterKey !== null) {
      subChapterIndex = findSectionIndex(knowledgeSections, rubricKey, chapterKey, subChapterKey)
    }
    const listingPositionValue = knowledgePage[fieldNames.listingPosition]
    let listingPosition = 0
    if (typeof listingPositionValue === 'number') {
      listingPosition = listingPositionValue
    }
    return [rubricIndex, chapterIndex, subChapterIndex, listingPosition]
  }

  const sortedKnowledgePages = [...knowledgePages]
  sortedKnowledgePages.sort((firstKnowledgePage, secondKnowledgePage) => {
    const firstOutlinePlace = getOutlinePlace(firstKnowledgePage)
    const secondOutlinePlace = getOutlinePlace(secondKnowledgePage)
    for (let level = 0; level < firstOutlinePlace.length; level = level + 1) {
      const difference = firstOutlinePlace[level] - secondOutlinePlace[level]
      if (difference !== 0) {
        return difference
      }
    }
    return 0
  })
  return sortedKnowledgePages
}
