import { useCallback } from 'react'
import { Link, Outlet, useOutletContext } from 'react-router'
import { useLoadedData } from '../api/useLoadedData.ts'
import { adminAccessRoleKey } from '../auth/access/adminAccessRoleKey.ts'
import { useCurrentSession } from '../auth/login/useCurrentSession.ts'
import { Subheader, type SubheaderTab } from '../components/Subheader.tsx'
import { DEFAULT_LANGUAGE } from '../language/activeLanguages.ts'
import { getTextInCurrentLanguage } from '../language/getTextInCurrentLanguage.ts'
import type { KnowledgeBase } from './KnowledgeBase.ts'
import { KNOWLEDGE_ICON_CLASS_NAME } from './knowledgeIcon.ts'
import { getKnowledgeRubricPath, KNOWLEDGE_PATH } from './knowledgePaths.ts'
import { KNOWLEDGE_TEXTS } from './knowledgeTexts.ts'
import { useKnowledgePage } from './page/useKnowledgePage.ts'
import { getKnowledgeRubrics } from './section/knowledgeSectionTree.ts'
import { useKnowledgeSection } from './section/useKnowledgeSection.ts'

/** Was die Wissensdatenbank ihren Seiten mitgibt. */
export type KnowledgeContext = {
  /** Gliederung, Feldnamen und die Liste der Seiten; `null`, solange sie laden oder nach einem Fehler. */
  knowledgeBase: KnowledgeBase | null
  /** Fehler beim Laden, `null` wenn keiner. */
  errorMessage: string | null
  /**
   * Ob der Leser die Reihenfolge ändern darf (nur der Admin): Dann haben Kapitel, Unterkapitel und Seiten in den
   * Übersichten einen Griff zum Verschieben.
   */
  mayReorder: boolean
  /** Lädt Gliederung und Seiten neu, z. B. nachdem die Reihenfolge geändert wurde. */
  reloadKnowledgeBase: () => Promise<void>
}

/** Für die Seiten der Wissensdatenbank: was das Modul geladen hat. */
export function useKnowledgeContext(): KnowledgeContext {
  return useOutletContext<KnowledgeContext>()
}

/**
 * Das Modul „Wissensdatenbank“ (Konzept `docu/konzept-wissensdatenbank.md`): ein interaktives Lernskript, OHNE
 * Anmeldung erreichbar unter `/wissen`. Im Subheader führt „Wissensdatenbank“ zur Hauptseite mit der Suche, daneben
 * steht je Rubrik ein Reiter (Mathe, Physik, …); darunter die Hauptseite, die Übersicht der Rubrik, eines Kapitels oder
 * eine Seite. Hinein führt die Kachel „Wissensdatenbank“: auf der Startseite
 * und, für Besucher ohne Konto, auf der Login-Seite (`home/homeTiles.ts`).
 *
 * Alles kommt vom Backend, ohne Token: die Gliederung aus Postgres (`/api/share/knowledge-section`) und die Seiten aus
 * dem Solr-Kern `KNOWLEDGE` (`/api/share/knowledge-page/…`), je Seite ein Dokument. Das Modul lädt einmal die
 * Gliederung, die Namen der Felder und die Liste der veröffentlichten Seiten ohne Inhalt.
 *
 * Der Admin ordnet die Wissensdatenbank gleich hier (Nutzer 2026-11-29: „ich kann aber immer noch keine seiten bzw
 * kapitel in der wissensdantenbank erschieben“): In den Übersichten haben Kapitel, Unterkapitel und Seiten für ihn einen
 * Griff zum Verschieben. Besucher und andere User sehen keinen.
 */
export function Knowledge() {
  const knowledgeSectionHook = useKnowledgeSection()
  const knowledgePageHook = useKnowledgePage()
  const currentSession = useCurrentSession()
  const resolvePublishedKnowledgePages = knowledgePageHook.resolvePublishedKnowledgePages
  const resolveAllPublishedKnowledgePages = useCallback(() => {
    return resolvePublishedKnowledgePages({ language: DEFAULT_LANGUAGE.code })
  }, [resolvePublishedKnowledgePages])
  const loadedKnowledgeSections = useLoadedData(knowledgeSectionHook.getAllKnowledgeSection)
  const loadedFieldNames = useLoadedData(knowledgePageHook.getKnowledgeSolrFieldNameSet)
  const loadedKnowledgePages = useLoadedData(resolveAllPublishedKnowledgePages)
  const knowledgeSections = loadedKnowledgeSections.data
  const fieldNames = loadedFieldNames.data
  const knowledgePages = loadedKnowledgePages.data
  const reloadKnowledgeSections = loadedKnowledgeSections.reload
  const reloadKnowledgePages = loadedKnowledgePages.reload
  const reloadKnowledgeBase = useCallback(async () => {
    await reloadKnowledgeSections()
    await reloadKnowledgePages()
  }, [reloadKnowledgeSections, reloadKnowledgePages])
  const mayReorder = currentSession.hasAccessRole(adminAccessRoleKey)

  let knowledgeBase: KnowledgeBase | null = null
  if (knowledgeSections !== null && fieldNames !== null && knowledgePages !== null) {
    knowledgeBase = { knowledgeSections, fieldNames, knowledgePages }
  }
  let errorMessage: string | null = null
  if (knowledgeSectionHook.error !== null) {
    errorMessage = knowledgeSectionHook.error.detail
  } else if (knowledgePageHook.error !== null) {
    errorMessage = knowledgePageHook.error.detail
  }

  const tabs: SubheaderTab[] = []
  const knowledgeRubrics = getKnowledgeRubrics(knowledgeSections ?? [])
  for (const knowledgeRubric of knowledgeRubrics) {
    const rubricLabel = getTextInCurrentLanguage(knowledgeRubric.displayName)
    const rubricPath = getKnowledgeRubricPath(knowledgeRubric.rubricKey)
    tabs.push({ label: rubricLabel, iconClassName: 'bi bi-journal-text', to: rubricPath })
  }
  const subheaderIconClasses = KNOWLEDGE_ICON_CLASS_NAME + ' me-2'
  // „Wissensdatenbank“ führt zur Hauptseite mit der Suche (Nutzer 2026-12-02: „im frontend musst du wissensdatenbank
  // noch verlinken, denn wir brauchen ein suchmodul auf der wissens hauptseite“)
  const subheaderStatus = (
    <Link to={KNOWLEDGE_PATH} className="knowledge-home-link">
      <i className={subheaderIconClasses}></i>
      {getTextInCurrentLanguage(KNOWLEDGE_TEXTS.moduleTitle)}
    </Link>
  )
  const knowledgeContext: KnowledgeContext = { knowledgeBase, errorMessage, mayReorder, reloadKnowledgeBase }
  return (
    <>
      <Subheader status={subheaderStatus} tabs={tabs} />
      <div className="main-content">
        <Outlet context={knowledgeContext} />
      </div>
    </>
  )
}
