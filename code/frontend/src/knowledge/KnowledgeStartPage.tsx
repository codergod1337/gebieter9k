import { useCallback } from 'react'
import Form from 'react-bootstrap/Form'
import InputGroup from 'react-bootstrap/InputGroup'
import Row from 'react-bootstrap/Row'
import Col from 'react-bootstrap/Col'
import { LoadStatus } from '../components/LoadStatus.tsx'
import { Tile } from '../components/Tile.tsx'
import { DEFAULT_LANGUAGE } from '../language/activeLanguages.ts'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import { getTextInCurrentLanguageWithValues } from '../language/getTextInCurrentLanguageWithValues.ts'
import { useCachedLoadedData } from '../navigation/useCachedLoadedData.ts'
import { useUrlTextParam } from '../navigation/useUrlTextParam.ts'
import { useKnowledgeContext } from './Knowledge.tsx'
import { KnowledgeSearchHitList } from './KnowledgeSearchHitList.tsx'
import { getKnowledgeRubricPath, KNOWLEDGE_SEARCH_PARAM } from './knowledgePaths.ts'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import type { KnowledgePageSearchResult } from './page/KnowledgePageDocument.ts'
import { useKnowledgePage } from './page/useKnowledgePage.ts'
import { getKnowledgeRubrics } from './section/knowledgeSectionTree.ts'

/** Der Bereich des Ansichts-Caches für die Treffer der Suche (`navigation/viewCache.ts`). */
const KNOWLEDGE_SEARCH_CACHE_SCOPE = 'KNOWLEDGE_SEARCH'

/**
 * Die Hauptseite der Wissensdatenbank unter `/wissen` (Nutzer 2026-12-02: „wir brauchen ein suchmodul auf der wissens
 * hauptseite“): oben das Suchfeld, der Suchtext steht in der Adresse (`?q=…`, ersetzt den Eintrag nach der Tipp-Pause).
 * Ohne Suchtext stehen darunter die Rubriken als Kacheln, mit Suchtext die Treffer, beste zuerst. Gesucht wird im
 * Backend über Titel, Schlagwörter, Zusammenfassung und den Text der Seiten; alle Wörter müssen treffen.
 */
export function KnowledgeStartPage() {
  const knowledgeContext = useKnowledgeContext()
  const knowledgeBase = knowledgeContext.knowledgeBase
  const searchParam = useUrlTextParam(KNOWLEDGE_SEARCH_PARAM)
  const knowledgePageHook = useKnowledgePage()
  const searchPublishedKnowledgePages = knowledgePageHook.searchPublishedKnowledgePages
  const searchText = searchParam.urlText.trim()
  const searchRequest = { language: DEFAULT_LANGUAGE.code, searchText }
  const loadSearchResult = useCallback((): Promise<KnowledgePageSearchResult | null> => {
    if (searchText === '') {
      const emptySearchResult: KnowledgePageSearchResult = { foundCount: 0, hits: [] }
      return Promise.resolve(emptySearchResult)
    }
    return searchPublishedKnowledgePages({ language: DEFAULT_LANGUAGE.code, searchText })
  }, [searchPublishedKnowledgePages, searchText])
  const loadedSearchResult = useCachedLoadedData(KNOWLEDGE_SEARCH_CACHE_SCOPE, searchRequest, loadSearchResult)
  const searchResult = loadedSearchResult.data

  if (knowledgeBase === null) {
    return <LoadStatus errorMessage={knowledgeContext.errorMessage} isLoading={knowledgeContext.errorMessage === null} />
  }
  const knowledgeRubrics = getKnowledgeRubrics(knowledgeBase.knowledgeSections)
  if (knowledgeRubrics.length === 0) {
    return <p className="text-body-secondary">{getTextInCurrentLanguage(KNOWLEDGE_TEXTS.noRubric)}</p>
  }

  let searchArea = (
    <Row xs={1} sm={2} md={3} className="g-3">
      {knowledgeRubrics.map((knowledgeRubric) => {
        const rubricTitle = getTextInCurrentLanguage(knowledgeRubric.displayName)
        const rubricPath = getKnowledgeRubricPath(knowledgeRubric.rubricKey)
        return (
          <Col key={knowledgeRubric.rubricKey}>
            <Tile iconClassName="bi bi-journal-text" title={rubricTitle} to={rubricPath} />
          </Col>
        )
      })}
    </Row>
  )
  if (searchText !== '') {
    let searchErrorMessage: string | null = null
    if (knowledgePageHook.error !== null) {
      searchErrorMessage = knowledgePageHook.error.detail
    }
    if (searchResult === null) {
      searchArea = <LoadStatus errorMessage={searchErrorMessage} isLoading={searchErrorMessage === null} />
    } else if (searchResult.hits.length === 0) {
      searchArea = <p className="text-body-secondary">{getTextInCurrentLanguage(KNOWLEDGE_TEXTS.noSearchHit)}</p>
    } else {
      let hitCountText = getTextInCurrentLanguageWithValues(KNOWLEDGE_TEXTS.searchHitCountMany, {
        hitCount: String(searchResult.foundCount),
      })
      if (searchResult.foundCount === 1) {
        hitCountText = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.searchHitCountOne)
      }
      const moreFoundThanShown = searchResult.foundCount > searchResult.hits.length
      if (moreFoundThanShown) {
        const shownCountText = getTextInCurrentLanguageWithValues(KNOWLEDGE_TEXTS.searchHitCountShown, {
          shownCount: String(searchResult.hits.length),
        })
        hitCountText = hitCountText + ', ' + shownCountText
      }
      searchArea = (
        <>
          <p className="text-body-secondary knowledge-search-hit-count">{hitCountText}</p>
          <KnowledgeSearchHitList knowledgeBase={knowledgeBase} hits={searchResult.hits} />
        </>
      )
    }
  }

  const searchPlaceholder = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.searchPlaceholder)
  const searchLabel = getTextInCurrentLanguage(KNOWLEDGE_TEXTS.searchLabel)
  return (
    <div className="knowledge-start">
      <InputGroup className="knowledge-search-input">
        <InputGroup.Text>
          <i className="bi bi-search"></i>
        </InputGroup.Text>
        <Form.Control
          type="search"
          value={searchParam.text}
          placeholder={searchPlaceholder}
          aria-label={searchLabel}
          onChange={(changeEvent) => searchParam.changeText(changeEvent.target.value)}
        />
      </InputGroup>
      {searchArea}
    </div>
  )
}
