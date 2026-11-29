import { Link } from 'react-router'
import { getFirstErrorDetail } from '../../api/getFirstErrorDetail.ts'
import { ContentBox } from '../../components/ContentBox.tsx'
import { LoadStatus } from '../../components/LoadStatus.tsx'
import { StatusMark } from '../../components/StatusMark.tsx'
import { Table, type TableColumn } from '../../components/Table.tsx'
import { useListingOrder } from '../../components/useListingOrder.ts'
import {
  getKnowledgePageText,
  type KnowledgePageDocument,
  type KnowledgeSolrFieldNameSet,
} from '../../knowledge/page/KnowledgePageDocument.ts'
import { KnowledgePageKindMark } from '../../knowledge/page/KnowledgePageKindMark.tsx'
import { getKnowledgePageKind } from '../../knowledge/page/knowledgePageKinds.ts'
import { useKnowledgePage } from '../../knowledge/page/useKnowledgePage.ts'
import type { KnowledgeSection } from '../../knowledge/section/KnowledgeSection.ts'
import { getTextInCurrentLanguage } from '../../language/getTextInCurrentLanguage.ts'
import { getTextInCurrentLanguageWithValues } from '../../language/getTextInCurrentLanguageWithValues.ts'
import { useOrigin } from '../../navigation/useOrigin.ts'
import { getKnowledgePageEditorPath } from '../knowledgeManagerPaths.ts'
import { getKnowledgePageStatusLook } from '../page/knowledgePageStatusLooks.ts'
import { KNOWLEDGE_PAGE_TEXTS } from '../page/knowledgePageTexts.ts'
import { KNOWLEDGE_SECTION_PAGE_TEXTS, KNOWLEDGE_SECTION_TEXTS } from './knowledgeSectionTexts.ts'

/** Die Kennung der Tabelle für die Spalteneinstellungen des Users. */
const PAGE_TABLE_SETTING_KEY = 'KNOWLEDGE_SECTION_PAGE'

type KnowledgeSectionPageBoxProps = {
  /** Das gewählte Kapitel; `null`, solange keines gewählt ist: Dann steht statt der Tabelle ein Hinweis. */
  knowledgeChapter: KnowledgeSection | null
  /** Das gewählte Unterkapitel; `null`: Die Box zeigt die Seiten, die direkt im Kapitel stehen. */
  knowledgeSubChapter: KnowledgeSection | null
  /**
   * Die Seiten dieses Orts in ihrer Reihenfolge, in jedem Status. Sie sind Geschwister: Nur unter ihnen lässt sich
   * eine Seite verschieben. `null`, solange sie laden oder kein Kapitel gewählt ist.
   */
  knowledgePages: KnowledgePageDocument[] | null
  /** Wie die Felder einer Seite heißen; `null`, solange sie laden. */
  fieldNames: KnowledgeSolrFieldNameSet | null
  /** Fehler beim Laden der Seiten, `null` wenn keiner. */
  loadErrorMessage: string | null
  /** Nach dem Umsortieren: die Seiten neu laden. */
  onChanged: () => Promise<void>
}

/**
 * Die Seiten eines Unterkapitels (oder die Seiten direkt in einem Kapitel) im Reiter „Gliederung“ des Wissensmanagers,
 * als ContentBox mit der zentralen Tabelle, unter den drei Boxen der Gliederung (Nutzer 2026-11-29: „per drag and drop
 * das ordnen können und dann in den jeweiligen solr dokumenten speichern“). Die Reihenfolge ändert sich am Griff links,
 * die Spalte „Nr.“ zeigt den Platz; er steht im Solr-Dokument jeder Seite. Gespeichert wird das Verschieben wie jede
 * andere Änderung an einer Seite (Nutzer 2026-11-29: „die nummer ändern … über den selben endpunkt wie den edit, denn
 * das ist ja nichts anderes“): Die gezogene Seite bekommt ihren neuen Platz, die anderen rücken im Backend auf. Ein
 * Klick auf den Titel öffnet den Editor der Seite („Zurück zu Gliederung“). Angelegt werden Seiten im Reiter „Seiten“.
 */
export function KnowledgeSectionPageBox({
  knowledgeChapter,
  knowledgeSubChapter,
  knowledgePages,
  fieldNames,
  loadErrorMessage,
  onChanged,
}: KnowledgeSectionPageBoxProps) {
  const orderKnowledgePageHook = useKnowledgePage()
  const changeKnowledgePage = orderKnowledgePageHook.changeKnowledgePage
  const originNavigation = useOrigin()
  const tabLabel = getTextInCurrentLanguage(KNOWLEDGE_SECTION_TEXTS.tabLabel)
  const originState = originNavigation.createOriginStateHere(tabLabel)

  function getKnowledgePageId(knowledgePage: KnowledgePageDocument): string {
    if (fieldNames === null) {
      return ''
    }
    return getKnowledgePageText(knowledgePage, fieldNames.id) ?? ''
  }

  function getTitle(knowledgePage: KnowledgePageDocument): string {
    if (fieldNames === null) {
      return ''
    }
    return getKnowledgePageText(knowledgePage, fieldNames.title) ?? ''
  }

  /**
   * Speichert die neue Reihenfolge: Die gezogene Seite wird mit ihrem neuen Platz geändert, wie jedes andere Feld
   * einer Seite. Die anderen Seiten rücken im Backend auf. So trägt auch genau die gezogene Seite die Änderung
   * („zuletzt geändert“), nicht eine Nachbarin.
   */
  async function saveKnowledgePageOrder(knowledgePageIdsInOrder: string[], movedKnowledgePageId: string): Promise<boolean> {
    if (fieldNames === null) {
      return false
    }
    const movedIndex = knowledgePageIdsInOrder.indexOf(movedKnowledgePageId)
    if (movedIndex < 0) {
      return false
    }
    const changedFieldValues = { [fieldNames.listingPosition]: movedIndex + 1 }
    const changedKnowledgePage = await changeKnowledgePage(movedKnowledgePageId, changedFieldValues)
    await onChanged()
    return changedKnowledgePage !== null
  }

  const listLabel = getTextInCurrentLanguage(KNOWLEDGE_SECTION_PAGE_TEXTS.listLabel)
  const listingOrder = useListingOrder(knowledgePages, getKnowledgePageId, saveKnowledgePageOrder, listLabel)
  const shownKnowledgePages = listingOrder.shownItems

  // der Ort der Seiten: ein Unterkapitel, sonst das Kapitel selbst; ohne Kapitel nur der Hinweis
  const chapterMissing = knowledgeChapter === null
  let boxTitle = getTextInCurrentLanguage(KNOWLEDGE_SECTION_PAGE_TEXTS.boxTitleWithoutParent)
  let emptyText = ''
  if (knowledgeSubChapter !== null) {
    const subChapterDisplayNameText = getTextInCurrentLanguage(knowledgeSubChapter.displayName)
    boxTitle = getTextInCurrentLanguageWithValues(KNOWLEDGE_SECTION_PAGE_TEXTS.boxTitleInSubChapter, {
      parent: subChapterDisplayNameText,
    })
    emptyText = getTextInCurrentLanguage(KNOWLEDGE_SECTION_PAGE_TEXTS.emptyInSubChapter)
  } else if (knowledgeChapter !== null) {
    const chapterDisplayNameText = getTextInCurrentLanguage(knowledgeChapter.displayName)
    boxTitle = getTextInCurrentLanguageWithValues(KNOWLEDGE_SECTION_PAGE_TEXTS.boxTitleInChapter, {
      parent: chapterDisplayNameText,
    })
    emptyText = getTextInCurrentLanguage(KNOWLEDGE_SECTION_PAGE_TEXTS.emptyInChapter)
  }

  /** Die Nummer einer Zeile: ihr Platz in der Liste, so wie sie gerade dasteht. */
  function renderNumberCell(knowledgePage: KnowledgePageDocument) {
    if (shownKnowledgePages === null) {
      return null
    }
    const rowIndex = shownKnowledgePages.indexOf(knowledgePage)
    return rowIndex + 1
  }

  function renderTitleCell(knowledgePage: KnowledgePageDocument) {
    if (fieldNames === null) {
      return null
    }
    const knowledgePageId = getKnowledgePageId(knowledgePage)
    const editorPath = getKnowledgePageEditorPath(knowledgePageId)
    const pageKind = getKnowledgePageKind(knowledgePage, fieldNames)
    return (
      <>
        <KnowledgePageKindMark pageKind={pageKind} />
        <Link to={editorPath} state={originState}>
          {getTitle(knowledgePage)}
        </Link>
      </>
    )
  }

  function renderStatusCell(knowledgePage: KnowledgePageDocument) {
    if (fieldNames === null) {
      return null
    }
    const status = getKnowledgePageText(knowledgePage, fieldNames.status)
    const statusLook = getKnowledgePageStatusLook(status)
    return <StatusMark look={statusLook} />
  }

  function renderPageKeyCell(knowledgePage: KnowledgePageDocument) {
    if (fieldNames === null) {
      return null
    }
    const pageKey = getKnowledgePageText(knowledgePage, fieldNames.pageKey)
    return <code>{pageKey}</code>
  }

  const columns: TableColumn<KnowledgePageDocument>[] = [
    {
      header: getTextInCurrentLanguage(KNOWLEDGE_SECTION_TEXTS.numberHeader),
      key: 'NUMBER',
      headerHint: getTextInCurrentLanguage(KNOWLEDGE_SECTION_TEXTS.numberHeaderHint),
      width: '6rem',
      cell: renderNumberCell,
    },
    {
      header: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnTitle),
      key: 'TITLE',
      headerHint: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnTitleHint),
      cell: renderTitleCell,
    },
    {
      header: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnStatus),
      key: 'STATUS',
      headerHint: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnStatusHint),
      width: '14rem',
      cell: renderStatusCell,
    },
    {
      header: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnPageKey),
      key: 'PAGE_KEY',
      headerHint: getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.columnPageKeyHint),
      width: '18rem',
      unimportant: true,
      cell: renderPageKeyCell,
    },
  ]

  const orderErrorMessage = getFirstErrorDetail([orderKnowledgePageHook.error])
  let footerErrorMessage = loadErrorMessage
  if (footerErrorMessage === null) {
    footerErrorMessage = orderErrorMessage
  }
  let footerCountText = ''
  if (shownKnowledgePages !== null && !chapterMissing) {
    const knowledgePagesCount = shownKnowledgePages.length
    footerCountText = getTextInCurrentLanguageWithValues(KNOWLEDGE_PAGE_TEXTS.pageCountMany, {
      pageCount: knowledgePagesCount.toLocaleString('de-DE'),
    })
    if (knowledgePagesCount === 1) {
      footerCountText = getTextInCurrentLanguage(KNOWLEDGE_PAGE_TEXTS.pageCountOne)
    }
  }
  const isLoading = !chapterMissing && shownKnowledgePages === null
  const footer = (
    <LoadStatus errorMessage={footerErrorMessage} isLoading={isLoading}>
      {footerCountText}
    </LoadStatus>
  )

  return (
    <ContentBox title={boxTitle} footer={footer}>
      {chapterMissing && (
        <p className="text-body-secondary mb-0">{getTextInCurrentLanguage(KNOWLEDGE_SECTION_PAGE_TEXTS.parentMissing)}</p>
      )}
      {!chapterMissing && shownKnowledgePages !== null && (
        <Table
          columns={columns}
          rows={shownKnowledgePages}
          rowKey={getKnowledgePageId}
          detailTitle={getTitle}
          emptyText={emptyText}
          onReorder={listingOrder.reorder}
          reorderDisabled={listingOrder.isSaving}
          settingKey={PAGE_TABLE_SETTING_KEY}
        />
      )}
    </ContentBox>
  )
}
