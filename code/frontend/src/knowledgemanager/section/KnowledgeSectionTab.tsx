import { useCallback } from 'react'
import { useLoadedData } from '../../api/useLoadedData.ts'
import { getKnowledgePageText, type KnowledgePageDocument } from '../../knowledge/page/KnowledgePageDocument.ts'
import { useKnowledgePage } from '../../knowledge/page/useKnowledgePage.ts'
import type { KnowledgeSection } from '../../knowledge/section/KnowledgeSection.ts'
import { getKnowledgeChapters, getKnowledgeRubrics, getKnowledgeSubChapters } from '../../knowledge/section/knowledgeSectionTree.ts'
import { DEFAULT_LANGUAGE } from '../../language/activeLanguages.ts'
import { getTextInCurrentLanguage } from '../../language/getTextInCurrentLanguage.ts'
import { useMasterData } from '../../masterdata/useMasterData.ts'
import { useUrlParam, useUrlParamsChanger } from '../../navigation/useUrlParam.ts'
import { KnowledgeSectionLevelBox } from './KnowledgeSectionLevelBox.tsx'
import { KnowledgeSectionPageBox } from './KnowledgeSectionPageBox.tsx'
import {
  KNOWLEDGE_CHAPTER_TEXTS,
  KNOWLEDGE_RUBRIC_TEXTS,
  KNOWLEDGE_SECTION_TEXTS,
  KNOWLEDGE_SUB_CHAPTER_TEXTS,
} from './knowledgeSectionTexts.ts'

/** Die Parameter der Adresse: die gewählte Rubrik, das gewählte Kapitel und das gewählte Unterkapitel, je mit ihrem Key. */
const RUBRIC_URL_PARAM = 'rubric'
const CHAPTER_URL_PARAM = 'chapter'
const SUB_CHAPTER_URL_PARAM = 'subChapter'

/** Die Kennungen der drei Tabellen für die Spalteneinstellungen des Users. */
const RUBRIC_TABLE_SETTING_KEY = 'KNOWLEDGE_RUBRIC'
const CHAPTER_TABLE_SETTING_KEY = 'KNOWLEDGE_CHAPTER'
const SUB_CHAPTER_TABLE_SETTING_KEY = 'KNOWLEDGE_SUB_CHAPTER'

/**
 * Reiter „Gliederung“ im Wissensmanager (Nutzer 2026-11-27: „das mapping der ganzen keys zum anzeigetext“ pflegen):
 * vier Boxen untereinander. Oben alle Rubriken, darunter die Kapitel der gewählten Rubrik, darunter die Unterkapitel
 * des gewählten Kapitels ({@link KnowledgeSectionLevelBox}), zuunterst die Seiten des gewählten Unterkapitels bzw. die
 * Seiten direkt im gewählten Kapitel ({@link KnowledgeSectionPageBox}). Gewählt wird über den Knopf „Darin“ einer
 * Zeile; die Wahl steht in der Adresse (`?rubric=MATHE&chapter=GRUNDLAGEN&subChapter=VEKTOREN`). In jeder Box ändert
 * sich die Reihenfolge am Griff links, die Spalte „Nr.“ zeigt den Platz (Nutzer 2026-11-29: „die kapitel wie auch die
 * untrekapitel nummerieren! sprich per drag and drop das ordnen können“). Die Gliederung kommt aus den Stammdaten
 * (Postgres), die Seiten aus dem Kern; beides wird nach jeder Änderung neu geladen. Auch die Keys lassen sich ändern
 * (Klick auf den Key). Löschen gibt es noch nicht.
 */
export function KnowledgeSectionTab() {
  const masterData = useMasterData()
  const knowledgePageHook = useKnowledgePage()
  const rubricUrlParam = useUrlParam(RUBRIC_URL_PARAM)
  const chapterUrlParam = useUrlParam(CHAPTER_URL_PARAM)
  const subChapterUrlParam = useUrlParam(SUB_CHAPTER_URL_PARAM)
  const changeUrlParams = useUrlParamsChanger()
  const allKnowledgeSections = masterData.knowledgeSections
  const reloadMasterData = masterData.reload
  // alle Seiten der Sprache, in jedem Status, ohne Inhalt, nach ihrem Platz sortiert: für die Zahlen an den
  // Unterkapiteln und für die Box „Seiten“
  const resolveKnowledgePages = knowledgePageHook.resolveKnowledgePages
  const resolveKnowledgePagesOfLanguage = useCallback(() => {
    return resolveKnowledgePages({ language: DEFAULT_LANGUAGE.code })
  }, [resolveKnowledgePages])
  const loadedFieldNames = useLoadedData(knowledgePageHook.getKnowledgeSolrFieldNameSet)
  const loadedKnowledgePages = useLoadedData(resolveKnowledgePagesOfLanguage)
  const fieldNames = loadedFieldNames.data
  const allKnowledgePages = loadedKnowledgePages.data
  const reloadKnowledgePages = loadedKnowledgePages.reload

  // die drei Ebenen aus der einen Liste: Rubriken; Kapitel der gewählten Rubrik; Unterkapitel des gewählten Kapitels
  let rubrics: KnowledgeSection[] | null = null
  let chapters: KnowledgeSection[] | null = null
  let subChapters: KnowledgeSection[] | null = null
  let selectedRubric: KnowledgeSection | null = null
  let selectedChapter: KnowledgeSection | null = null
  let selectedSubChapter: KnowledgeSection | null = null
  if (allKnowledgeSections !== null) {
    rubrics = getKnowledgeRubrics(allKnowledgeSections)
    chapters = []
    subChapters = []
    const foundRubric = rubrics.find((rubric) => rubric.rubricKey === rubricUrlParam.value)
    if (foundRubric !== undefined) {
      selectedRubric = foundRubric
      chapters = getKnowledgeChapters(allKnowledgeSections, foundRubric.rubricKey)
      const foundChapter = chapters.find((chapter) => chapter.chapterKey === chapterUrlParam.value)
      if (foundChapter !== undefined && foundChapter.chapterKey !== null) {
        selectedChapter = foundChapter
        subChapters = getKnowledgeSubChapters(allKnowledgeSections, foundRubric.rubricKey, foundChapter.chapterKey)
        const foundSubChapter = subChapters.find((subChapter) => subChapter.subChapterKey === subChapterUrlParam.value)
        if (foundSubChapter !== undefined) {
          selectedSubChapter = foundSubChapter
        }
      }
    }
  }

  /**
   * Die Seiten eines Orts in ihrer Reihenfolge: eines Unterkapitels oder, mit `subChapterKey` `null`, die Seiten direkt
   * im Kapitel. Leer, solange die Seiten laden.
   */
  function getKnowledgePagesOfPlace(rubricKey: string, chapterKey: string, subChapterKey: string | null): KnowledgePageDocument[] {
    if (allKnowledgePages === null || fieldNames === null) {
      return []
    }
    return allKnowledgePages.filter((knowledgePage) => {
      const pageRubricKey = getKnowledgePageText(knowledgePage, fieldNames.rubricKey)
      const pageChapterKey = getKnowledgePageText(knowledgePage, fieldNames.chapterKey)
      const pageSubChapterKey = getKnowledgePageText(knowledgePage, fieldNames.subChapterKey)
      return pageRubricKey === rubricKey && pageChapterKey === chapterKey && pageSubChapterKey === subChapterKey
    })
  }

  /** Nach einer Änderung an der Gliederung: Gliederung und Seiten neu laden (ein neuer Key steht auch in den Seiten). */
  async function reloadOutline() {
    await reloadMasterData()
    await reloadKnowledgePages()
  }

  /** Eine Rubrik wählen: ihre Kapitel stehen darunter, was in der alten Rubrik gewählt war, fällt weg. */
  function selectRubric(rubric: KnowledgeSection) {
    changeUrlParams({ [RUBRIC_URL_PARAM]: rubric.rubricKey, [CHAPTER_URL_PARAM]: null, [SUB_CHAPTER_URL_PARAM]: null }, 'PUSH')
  }

  /**
   * Ein Kapitel wählen: seine Unterkapitel stehen darunter und zuunterst die Seiten direkt im Kapitel; ein gewähltes
   * Unterkapitel fällt weg (auch beim erneuten Klick auf dasselbe Kapitel: so kommt man zu dessen eigenen Seiten zurück).
   */
  function selectChapter(chapter: KnowledgeSection) {
    changeUrlParams({ [CHAPTER_URL_PARAM]: chapter.chapterKey, [SUB_CHAPTER_URL_PARAM]: null }, 'PUSH')
  }

  /** Ein Unterkapitel wählen: zuunterst stehen seine Seiten. */
  function selectSubChapter(subChapter: KnowledgeSection) {
    subChapterUrlParam.changeValue(subChapter.subChapterKey, 'PUSH')
  }

  /**
   * Der Key einer Rubrik hat sich geändert: War sie die gewählte, nennt die Adresse noch den alten Key. Sie bekommt
   * den neuen (REPLACE, es ist dieselbe Ansicht), sonst wäre nach dem Ändern plötzlich nichts mehr gewählt.
   */
  function followChangedRubricKey(rubricBefore: KnowledgeSection, changedKey: string) {
    const wasSelected = rubricBefore.rubricKey === rubricUrlParam.value
    if (wasSelected) {
      rubricUrlParam.changeValue(changedKey, 'REPLACE')
    }
  }

  /** Dasselbe für das gewählte Kapitel. */
  function followChangedChapterKey(chapterBefore: KnowledgeSection, changedKey: string) {
    const wasSelected = chapterBefore.chapterKey === chapterUrlParam.value
    if (wasSelected) {
      chapterUrlParam.changeValue(changedKey, 'REPLACE')
    }
  }

  /** Dasselbe für das gewählte Unterkapitel. */
  function followChangedSubChapterKey(subChapterBefore: KnowledgeSection, changedKey: string) {
    const wasSelected = subChapterBefore.subChapterKey === subChapterUrlParam.value
    if (wasSelected) {
      subChapterUrlParam.changeValue(changedKey, 'REPLACE')
    }
  }

  function countChaptersOfRubric(rubric: KnowledgeSection): number {
    if (allKnowledgeSections === null) {
      return 0
    }
    const chaptersOfRubric = getKnowledgeChapters(allKnowledgeSections, rubric.rubricKey)
    return chaptersOfRubric.length
  }

  function countSubChaptersOfChapter(chapter: KnowledgeSection): number {
    if (allKnowledgeSections === null || chapter.chapterKey === null) {
      return 0
    }
    const subChaptersOfChapter = getKnowledgeSubChapters(allKnowledgeSections, chapter.rubricKey, chapter.chapterKey)
    return subChaptersOfChapter.length
  }

  function countPagesOfSubChapter(subChapter: KnowledgeSection): number {
    if (subChapter.chapterKey === null) {
      return 0
    }
    const pagesOfSubChapter = getKnowledgePagesOfPlace(subChapter.rubricKey, subChapter.chapterKey, subChapter.subChapterKey)
    return pagesOfSubChapter.length
  }

  // die Seiten für die Box zuunterst: die des gewählten Unterkapitels, sonst die direkt im gewählten Kapitel
  let knowledgePagesOfSelectedPlace: KnowledgePageDocument[] | null = null
  const knowledgePagesLoaded = allKnowledgePages !== null && fieldNames !== null
  if (knowledgePagesLoaded && selectedChapter !== null && selectedChapter.chapterKey !== null) {
    let selectedSubChapterKey: string | null = null
    if (selectedSubChapter !== null) {
      selectedSubChapterKey = selectedSubChapter.subChapterKey
    }
    knowledgePagesOfSelectedPlace = getKnowledgePagesOfPlace(
      selectedChapter.rubricKey,
      selectedChapter.chapterKey,
      selectedSubChapterKey,
    )
  }
  let knowledgePagesLoadErrorMessage: string | null = null
  if (knowledgePageHook.error !== null) {
    knowledgePagesLoadErrorMessage = knowledgePageHook.error.detail
  }

  let loadErrorMessage: string | null = null
  if (masterData.error !== null) {
    loadErrorMessage = masterData.error.detail
  }
  let selectedRubricId: number | null = null
  if (selectedRubric !== null) {
    selectedRubricId = selectedRubric.id
  }
  let selectedChapterId: number | null = null
  if (selectedChapter !== null) {
    selectedChapterId = selectedChapter.id
  }
  let selectedSubChapterId: number | null = null
  if (selectedSubChapter !== null) {
    selectedSubChapterId = selectedSubChapter.id
  }

  return (
    <>
      <p className="knowledge-section-intro">{getTextInCurrentLanguage(KNOWLEDGE_SECTION_TEXTS.intro)}</p>
      <KnowledgeSectionLevelBox
        level="RUBRIC"
        levelTexts={KNOWLEDGE_RUBRIC_TEXTS}
        settingKey={RUBRIC_TABLE_SETTING_KEY}
        parentKnowledgeSection={null}
        knowledgeSections={rubrics}
        loadErrorMessage={loadErrorMessage}
        countChildren={countChaptersOfRubric}
        selectedKnowledgeSectionId={selectedRubricId}
        onSelect={selectRubric}
        onChanged={reloadOutline}
        onKeyChanged={followChangedRubricKey}
      />
      <KnowledgeSectionLevelBox
        level="CHAPTER"
        levelTexts={KNOWLEDGE_CHAPTER_TEXTS}
        settingKey={CHAPTER_TABLE_SETTING_KEY}
        parentKnowledgeSection={selectedRubric}
        knowledgeSections={chapters}
        loadErrorMessage={null}
        countChildren={countSubChaptersOfChapter}
        selectedKnowledgeSectionId={selectedChapterId}
        onSelect={selectChapter}
        onChanged={reloadOutline}
        onKeyChanged={followChangedChapterKey}
      />
      <KnowledgeSectionLevelBox
        level="SUB_CHAPTER"
        levelTexts={KNOWLEDGE_SUB_CHAPTER_TEXTS}
        settingKey={SUB_CHAPTER_TABLE_SETTING_KEY}
        parentKnowledgeSection={selectedChapter}
        knowledgeSections={subChapters}
        loadErrorMessage={null}
        countChildren={countPagesOfSubChapter}
        selectedKnowledgeSectionId={selectedSubChapterId}
        onSelect={selectSubChapter}
        onChanged={reloadOutline}
        onKeyChanged={followChangedSubChapterKey}
      />
      <KnowledgeSectionPageBox
        knowledgeChapter={selectedChapter}
        knowledgeSubChapter={selectedSubChapter}
        knowledgePages={knowledgePagesOfSelectedPlace}
        fieldNames={fieldNames}
        loadErrorMessage={knowledgePagesLoadErrorMessage}
        onChanged={reloadKnowledgePages}
      />
    </>
  )
}
