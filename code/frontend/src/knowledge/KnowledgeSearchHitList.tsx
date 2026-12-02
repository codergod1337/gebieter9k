import ListGroup from 'react-bootstrap/ListGroup'
import { Link } from 'react-router'
import { HighlightSnippet } from '../components/HighlightSnippet.tsx'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import { useOrigin } from '../navigation/useOrigin.ts'
import type { KnowledgeBase } from './KnowledgeBase.ts'
import { getKnowledgePagePath } from './knowledgePaths.ts'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import type { KnowledgePageSearchHit } from './page/KnowledgePageDocument.ts'
import { getKnowledgePageText } from './page/KnowledgePageDocument.ts'
import { KnowledgePageKindMark } from './page/KnowledgePageKindMark.tsx'
import { getKnowledgePageKind } from './page/knowledgePageKinds.ts'

type KnowledgeSearchHitListProps = {
  knowledgeBase: KnowledgeBase
  /** Die Treffer, beste zuerst. */
  hits: KnowledgePageSearchHit[]
}

/**
 * Die Treffer der Suche auf der Hauptseite der Wissensdatenbank: je Seite das Symbol ihrer Art, ihr Titel (die Fundstelle
 * markiert), wo sie steht (Rubrik › Kapitel) und ein Ausschnitt um die Fundstelle, aus dem Text der Seite oder sonst aus
 * der Zusammenfassung. Ein Klick öffnet die Seite; „Zurück zu Suche“ im Header führt zu denselben Treffern.
 */
export function KnowledgeSearchHitList({ knowledgeBase, hits }: KnowledgeSearchHitListProps) {
  const originNavigation = useOrigin()
  const originLabel = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.searchOriginLabel)
  const originState = originNavigation.createOriginStateHere(originLabel)
  const fieldNames = knowledgeBase.fieldNames
  return (
    <ListGroup className="knowledge-search-hits">
      {hits.map((hit) => {
        const knowledgePage = hit.fieldValuesByFieldName
        const knowledgePageId = getKnowledgePageText(knowledgePage, fieldNames.id) ?? ''
        const rubricKey = getKnowledgePageText(knowledgePage, fieldNames.rubricKey) ?? ''
        const chapterKey = getKnowledgePageText(knowledgePage, fieldNames.chapterKey) ?? ''
        const pageKey = getKnowledgePageText(knowledgePage, fieldNames.pageKey) ?? ''
        const title = getKnowledgePageText(knowledgePage, fieldNames.title) ?? ''
        const summary = getKnowledgePageText(knowledgePage, fieldNames.summary)
        const pageKind = getKnowledgePageKind(knowledgePage, fieldNames)
        const pagePath = getKnowledgePagePath(rubricKey, chapterKey, pageKey)
        const placeText = getPlaceText(knowledgeBase, rubricKey, chapterKey)
        const highlightedTitle = hit.highlightsByFieldName[fieldNames.title] ?? title
        const highlightedText = hit.highlightsByFieldName[fieldNames.searchText] ?? hit.highlightsByFieldName[fieldNames.summary] ?? summary
        return (
          <ListGroup.Item key={knowledgePageId} action as={Link} to={pagePath} state={originState}>
            <div className="knowledge-page-entry-title">
              <KnowledgePageKindMark pageKind={pageKind} />
              <HighlightSnippet highlightedText={highlightedTitle} />
            </div>
            <div className="knowledge-search-hit-place">{placeText}</div>
            {highlightedText !== null && (
              <div className="knowledge-search-hit-snippet">
                <HighlightSnippet highlightedText={highlightedText} />
              </div>
            )}
          </ListGroup.Item>
        )
      })}
    </ListGroup>
  )
}

/** Wo eine Seite steht, mit den Anzeigenamen: „Physik › Wellen und Optik“. */
function getPlaceText(knowledgeBase: KnowledgeBase, rubricKey: string, chapterKey: string): string {
  let rubricName = rubricKey
  let chapterName = chapterKey
  for (const knowledgeSection of knowledgeBase.knowledgeSections) {
    const sameRubric = knowledgeSection.rubricKey === rubricKey
    const isRubric = knowledgeSection.chapterKey === null
    const isChapter = knowledgeSection.chapterKey === chapterKey && knowledgeSection.subChapterKey === null
    if (sameRubric && isRubric) {
      rubricName = getTextInCurrentLanguage(knowledgeSection.displayName)
    }
    if (sameRubric && isChapter) {
      chapterName = getTextInCurrentLanguage(knowledgeSection.displayName)
    }
  }
  return rubricName + ' › ' + chapterName
}
